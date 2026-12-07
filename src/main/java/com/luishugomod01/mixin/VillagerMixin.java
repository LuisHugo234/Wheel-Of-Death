package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.gossip.GossipContainer;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.ai.village.ReputationEventType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(Villager.class)
public abstract class VillagerMixin {

    @Shadow
    public abstract VillagerData getVillagerData();

    @Shadow
    public abstract void setVillagerData(VillagerData data);

    @Shadow
    public abstract void refreshBrain(ServerLevel level);

    @Shadow
    public abstract GossipContainer getGossips();

    @Inject(method = "onReputationEventFrom", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearDescuentoCuracionAldeano(ReputationEventType type, Entity entity, CallbackInfo ci) {
        if (CursosActivos.isAdiosGranjas() && type == ReputationEventType.ZOMBIE_VILLAGER_CURED) {
            ci.cancel();
        }
    }

    @Inject(method = "getPlayerReputation", at = @At("HEAD"))
    private void ruleta$limpiarDescuentosCuracion(Player player, CallbackInfoReturnable<Integer> cir) {
        if (CursosActivos.isAdiosGranjas() && player != null) {
            GossipContainer container = this.getGossips();
            container.remove(player.getUUID(), GossipType.MAJOR_POSITIVE);
            container.remove(player.getUUID(), GossipType.MINOR_POSITIVE);
        }
    }

    @Inject(method = "ageBoundaryReached", at = @At("TAIL"))
    private void ruleta$webonesAldeanoNitwitAlCrecer(CallbackInfo ci) {
        if (!CursosActivos.isWebones()) {
            return;
        }
        Villager self = (Villager) (Object) this;
        if (!self.isBaby() && self.level() instanceof ServerLevel serverLevel) {
            if (ThreadLocalRandom.current().nextFloat() < 0.25f) {
                this.setVillagerData(this.getVillagerData().withProfession(serverLevel.registryAccess(), VillagerProfession.NITWIT));
                this.refreshBrain(serverLevel);
            }
        }
    }
}
