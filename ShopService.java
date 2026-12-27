package dev.zeyn.souls;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** All purchases are validated and executed here, on the server thread. */
public final class ShopService {
    public static final int MAX_ORE_QUANTITY = 36 * 64;

    private static final class Session {
        final int id = ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
        int lastSeq;
        int lastTick = -100;
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    static void init() {
        ServerPlayNetworking.registerGlobalReceiver(Net.OpenRequest.TYPE, (payload, context) -> open(context.player()));
        ServerPlayNetworking.registerGlobalReceiver(Net.Buy.TYPE, (payload, context) -> buy(context.player(), payload));
    }

    static void forget(UUID uuid) {
        SESSIONS.remove(uuid);
    }

    static boolean open(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()
                || !ServerPlayNetworking.canSend(player, Net.OpenShop.TYPE)) return false;
        Session session = new Session();
        SESSIONS.put(player.getUUID(), session);
        ServerPlayNetworking.send(player, new Net.OpenShop(SoulBank.get(player), session.id));
        return true;
    }

    private static void buy(ServerPlayer player, Net.Buy request) {
        Session session = SESSIONS.get(player.getUUID());
        if (session == null || session.id != request.session()) {
            reply(player, false, "Reopen the shop");
            return;
        }
        if (request.seq() <= session.lastSeq) return; // duplicated or replayed packet
        session.lastSeq = request.seq();

        if (!player.isAlive() || player.isSpectator()) {
            reply(player, false, "You cannot buy right now");
            return;
        }
        int now = player.level().getServer().getTickCount();
        if (now - session.lastTick < 4) {
            reply(player, false, "Please wait");
            return;
        }
        ShopCatalog.Entry entry = ShopCatalog.ENTRIES.get(request.entry());
        Item item = entry == null ? null : entry.item();
        if (item == null) {
            reply(player, false, "Item unavailable");
            return;
        }
        int units = entry.category() == ShopCatalog.Category.ORES ? request.quantity() : 1;
        if (units < 1 || units > MAX_ORE_QUANTITY) {
            reply(player, false, "Invalid quantity");
            return;
        }
        long cost = (long) entry.price() * units;
        int balance = SoulBank.get(player);
        if (balance < cost) {
            reply(player, false, "Not enough Soul!");
            return;
        }
        int count = entry.quantity() * units;
        if (capacity(player.getInventory(), new ItemStack(item)) < count) {
            reply(player, false, "Inventory full!");
            return;
        }

        session.lastTick = now;
        SoulBank.set(player, balance - cost);
        while (count > 0) {
            ItemStack stack = new ItemStack(item);
            int amount = Math.min(count, stack.getMaxStackSize());
            stack.setCount(amount);
            player.getInventory().add(stack);
            if (!stack.isEmpty()) player.drop(stack, false); // safety net, never voids items
            count -= amount;
        }
        player.containerMenu.broadcastChanges();
        reply(player, true, "Purchased!");
    }

    /** Free room for this item in the 36 main slots (armor and offhand are ignored). */
    private static int capacity(Inventory inventory, ItemStack sample) {
        int room = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack slot = inventory.getItem(i);
            if (slot.isEmpty()) room += sample.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(slot, sample)) {
                room += Math.max(0, slot.getMaxStackSize() - slot.getCount());
            }
        }
        return room;
    }

    private static void reply(ServerPlayer player, boolean ok, String message) {
        ServerPlayNetworking.send(player, new Net.BuyResult(SoulBank.get(player), ok, message));
    }
}
