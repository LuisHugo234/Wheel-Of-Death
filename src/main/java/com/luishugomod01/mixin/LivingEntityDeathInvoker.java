package com.luishugomod01.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityDeathInvoker {

    @Invoker("dropAllDeathLoot")
    void ruleta$invokeDropAllDeathLoot(ServerLevel level, DamageSource damageSource);

    @Invoker("createWitherRose")
    void ruleta$invokeCreateWitherRose(LivingEntity killer);
}
