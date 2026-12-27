package dev.zeyn.souls.mixin;

import dev.zeyn.souls.DropRules;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {
    @Inject(method = "tickDeath", at = @At("HEAD"))
    private void zeynsouls$reward(CallbackInfo ci) {
        DropRules.onDragonDeath((EnderDragon) (Object) this);
    }
}
