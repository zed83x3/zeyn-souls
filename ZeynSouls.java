package dev.zeyn.souls;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZeynSouls implements ModInitializer {
    public static final String MOD_ID = "zeynsouls";
    public static final Logger LOG = LoggerFactory.getLogger("Zeyn Souls");

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        SoulBank.init();
        DropRules.init();
        Net.init();
        ShopService.init();
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            DropRules.trackDragonHit(entity, source);
            return true;
        });
        ServerLivingEntityEvents.AFTER_DEATH.register(DropRules::onDeath);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SoulBank.sync(handler.player, false));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ShopService.forget(handler.player.getUUID()));
        CommandRegistrationCallback.EVENT.register((dispatcher, access, environment) -> SoulCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (System.getenv("ZEYN_SMOKETEST") != null) SelfTest.run(server);
        });
    }
}
