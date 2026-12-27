package dev.zeyn.souls;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;

/** Server-authoritative balances, stored in each player's own data file (per UUID). */
public final class SoulBank {
    public static final String ICON = "\uE5A0";
    private static AttachmentType<Integer> balance;

    static void init() {
        balance = AttachmentRegistry.<Integer>create(ZeynSouls.id("balance"),
                b -> b.persistent(Codec.INT).copyOnDeath());
    }

    public static int get(ServerPlayer player) {
        return Math.max(0, player.getAttachedOrElse(balance, 0));
    }

    public static void set(ServerPlayer player, long value) {
        player.setAttached(balance, (int) Math.max(0, Math.min(Integer.MAX_VALUE, value)));
        sync(player, false);
    }

    static void sync(ServerPlayer player, boolean earned) {
        if (ServerPlayNetworking.canSend(player, Net.SoulSync.TYPE)) {
            ServerPlayNetworking.send(player, new Net.SoulSync(get(player), earned));
        }
    }

    static void award(ServerPlayer player) {
        player.setAttached(balance, (int) Math.min(Integer.MAX_VALUE, get(player) + 1L));
        boolean hasMod = ServerPlayNetworking.canSend(player, Net.SoulSync.TYPE);
        var text = Component.literal("+1 Soul").withStyle(ChatFormatting.LIGHT_PURPLE);
        if (hasMod) text.append(Component.literal(" " + ICON).withStyle(ChatFormatting.WHITE));
        player.connection.send(new ClientboundSetActionBarTextPacket(text));
        sync(player, true);
    }
}
