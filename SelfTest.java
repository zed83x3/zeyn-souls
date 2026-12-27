package dev.zeyn.souls;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;

import java.util.ArrayList;
import java.util.List;

/** Boot test used by CI (env ZEYN_SMOKETEST). Stops the server when done. */
final class SelfTest {
    static void run(MinecraftServer server) {
        List<String> errors = new ArrayList<>();
        try {
            for (ShopCatalog.Entry e : ShopCatalog.ENTRIES.values()) {
                if (e.item() == null) errors.add("unknown item id: " + e.id());
            }
            check(errors, ShopCatalog.ENTRIES.get("netherrack").price() == 2, "netherrack price");
            check(errors, ShopCatalog.ENTRIES.get("diamond").price() == 15, "diamond price");
            check(errors, !ShopCatalog.ENTRIES.containsKey("ender_pearl"), "forbidden item sold");
            check(errors, DropRules.baseChance("zombie", true, false, false) == 2, "zombie chance");
            check(errors, DropRules.baseChance("enderman", true, false, true) == 10, "End chance");
            check(errors, DropRules.baseChance("cow", false, false, false) == 0, "passive chance");
            check(errors, DropRules.applyCaveOverride(0, true) == 5, "cave override for normally excluded mob");
            check(errors, DropRules.applyCaveOverride(2, true) == 5, "cave override for ordinary hostile");
            check(errors, DropRules.applyCaveOverride(100, true) == 100, "cave override preserves guaranteed bosses");
            check(errors, DropRules.applyCaveOverride(15, false) == 15, "non-cave chance unchanged");
            // Loading the classes applies the mixins; a bad target fails here.
            ZeynSouls.LOG.info("Mixin targets loaded: {} {}", Mob.class.getName(), EnderDragon.class.getName());
        } catch (Throwable t) {
            errors.add(t.toString());
        }
        if (errors.isEmpty()) ZeynSouls.LOG.info("ZEYN SELFTEST PASSED ({} shop entries)", ShopCatalog.ENTRIES.size());
        else ZeynSouls.LOG.error("ZEYN SELFTEST FAILED: {}", errors);
        server.halt(false);
    }

    private static void check(List<String> errors, boolean ok, String what) {
        if (!ok) errors.add(what);
    }
}
