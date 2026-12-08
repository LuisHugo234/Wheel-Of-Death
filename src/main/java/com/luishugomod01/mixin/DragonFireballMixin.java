package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(DragonFireball.class)
public abstract class DragonFireballMixin {

    @Inject(method = "onHit", at = @At("TAIL"))
    private void ruleta$onHitAbismo(HitResult hitResult, CallbackInfo ci) {
        DragonFireball self = (DragonFireball) (Object) this;
        if (!CursosActivos.isElDragonDelAbismo()
                || !(self.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        List<AreaEffectCloud> clouds = serverLevel.getEntitiesOfClass(
                AreaEffectCloud.class,
                self.getBoundingBox().inflate(2.5),
                c -> c.isAlive() && !c.entityTags().contains("ruleta_abismo_wither_cloud")
        );
        for (AreaEffectCloud cloud : clouds) {
            cloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            cloud.addTag("ruleta_abismo_wither_cloud");
        }
    }
}
