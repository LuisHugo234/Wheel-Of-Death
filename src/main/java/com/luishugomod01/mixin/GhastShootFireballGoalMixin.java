package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.entity.monster.Ghast$GhastShootFireballGoal")
public abstract class GhastShootFireballGoalMixin {

    @Shadow
    @Final
    private Ghast ghast;

    @Shadow
    public int chargeTime;

    @Unique
    private int ruleta$shotCounter = 0;

    @Inject(method = "tick", at = @At("TAIL"))
    private void ruleta$acelerarEnderGhast(CallbackInfo ci) {
        if (!CursosActivos.isEnderGhast()) return;

        if (this.chargeTime == -40) {
            this.chargeTime = -10;
            this.ruleta$shotCounter++;
            if (this.ruleta$shotCounter % 3 == 0) {
                LivingEntity target = this.ghast.getTarget();
                Level level = this.ghast.level();
                if (target != null && target.isAlive() && !level.isClientSide()) {
                    Vec3 view = this.ghast.getViewVector(1.0F);
                    double centerSx = this.ghast.getX() + view.x * 4.8;
                    double sy = this.ghast.getY(0.5) + 0.5;
                    double centerSz = this.ghast.getZ() + view.z * 4.8;

                    Vec3 toTarget = new Vec3(
                            target.getX() - centerSx,
                            target.getY(0.5) - sy,
                            target.getZ() - centerSz
                    );
                    if (toTarget.lengthSqr() < 1.0E-4) {
                        toTarget = view;
                    }
                    Vec3 baseDir = toTarget.normalize();

                    // Vector perpendicular horizontal para separar físicamente las bolas laterales y evitar que choquen entre sí o con el Ghast
                    Vec3 horizRight = new Vec3(-baseDir.z, 0.0, baseDir.x);
                    if (horizRight.lengthSqr() < 1.0E-4) {
                        horizRight = new Vec3(1.0, 0.0, 0.0);
                    } else {
                        horizRight = horizRight.normalize();
                    }

                    double[] sides = { -1.0, 1.0 };
                    for (double side : sides) {
                        double ang = Math.toRadians(16.0 * side);
                        double cos = Math.cos(ang);
                        double sin = Math.sin(ang);
                        Vec3 dir = new Vec3(
                                baseDir.x * cos - baseDir.z * sin,
                                baseDir.y,
                                baseDir.x * sin + baseDir.z * cos
                        ).normalize();

                        double sx = centerSx + horizRight.x * (2.6 * side);
                        double sz = centerSz + horizRight.z * (2.6 * side);

                        LargeFireball fb = new LargeFireball(level, this.ghast, dir, this.ghast.getExplosionPower());
                        fb.setPos(sx, sy, sz);
                        level.addFreshEntity(fb);
                    }
                }
            }
        } else if (this.chargeTime > 0 && this.chargeTime < 19) {
            this.chargeTime++;
        }
    }
}
