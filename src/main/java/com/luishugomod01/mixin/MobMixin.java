package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.ruleta.CampeonCaosAccessor;
import com.luishugomod01.ruleta.CursosActivos;
import com.luishugomod01.ruleta.EscudoReflejanteAccessor;
import com.luishugomod01.ruleta.GhastDemoniacoAccessor;
import com.luishugomod01.ruleta.NigromanteAccessor;
import com.luishugomod01.ruleta.PhantomRaptorAccessor;
import com.luishugomod01.ruleta.WallClimberAccessor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin implements WallClimberAccessor, NigromanteAccessor, PhantomRaptorAccessor, EscudoReflejanteAccessor, GhastDemoniacoAccessor, CampeonCaosAccessor {

    @Shadow
    protected PathNavigation navigation;

    @Unique
    private static final EntityDataAccessor<Boolean> RULETA$DATA_NIGROMANTE =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final EntityDataAccessor<Boolean> RULETA$DATA_PHANTOM_RAPTOR =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final EntityDataAccessor<Boolean> RULETA$DATA_ESCUDO_REFLEJANTE =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final EntityDataAccessor<Boolean> RULETA$DATA_GHAST_DEMONIACO =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private static final EntityDataAccessor<Byte> RULETA$DATA_CAMPEON_TIER =
            SynchedEntityData.defineId(Mob.class, EntityDataSerializers.BYTE);

    @Unique
    private boolean ruleta$doradoRevivido = false;

    @Unique
    private long ruleta$faseIntangibleHastaTick = 0L;

    @Unique
    private long ruleta$ultimoHabilidadCampeonTick = 0L;

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void ruleta$defineMobSyncData(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(RULETA$DATA_NIGROMANTE, false);
        builder.define(RULETA$DATA_PHANTOM_RAPTOR, false);
        builder.define(RULETA$DATA_ESCUDO_REFLEJANTE, false);
        builder.define(RULETA$DATA_GHAST_DEMONIACO, false);
        builder.define(RULETA$DATA_CAMPEON_TIER, (byte) 0);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void ruleta$guardarCampeonNbt(ValueOutput output, CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        byte tier = self.getEntityData().get(RULETA$DATA_CAMPEON_TIER);
        if (tier > 0) {
            output.putInt("PermaRuletaCampeonTier", tier);
            output.putBoolean("PermaRuletaDoradoRevivido", this.ruleta$doradoRevivido);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void ruleta$cargarCampeonNbt(ValueInput input, CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        int tier = input.getIntOr("PermaRuletaCampeonTier", 0);
        if (tier > 0 && tier <= 5) {
            self.getEntityData().set(RULETA$DATA_CAMPEON_TIER, (byte) tier);
        }
        this.ruleta$doradoRevivido = input.getBooleanOr("PermaRuletaDoradoRevivido", false);
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void ruleta$sortearCampeonAlSpawnear(
            ServerLevelAccessor levelAccessor,
            DifficultyInstance difficulty,
            EntitySpawnReason reason,
            SpawnGroupData spawnData,
            CallbackInfoReturnable<SpawnGroupData> cir
    ) {
        Mob self = (Mob) (Object) this;
        if ((reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION)
                && CursosActivos.isCarceleroDeCadenas()
                && self.level() instanceof ServerLevel sLvl
                && !(self instanceof com.luishugomod01.entity.CarceleroCadenasEntity)) {
            Ruleta_Hardcore.intentarSpawnearCarcelero(sLvl, self);
        }
        if ((reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION)
                && CursosActivos.isZoglinDemoledor()
                && self.level() instanceof ServerLevel sLvl
                && !(self instanceof com.luishugomod01.entity.ZoglinDemoledorEntity)) {
            Ruleta_Hardcore.intentarSpawnearZoglinDemoledor(sLvl, self);
        }
        if ((reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION)
                && CursosActivos.isParasitoSculk()
                && self.level() instanceof ServerLevel sLvl
                && !(self instanceof com.luishugomod01.entity.ParasitoSculkEntity)) {
            Ruleta_Hardcore.intentarSpawnearParasitoSculk(sLvl, self);
        }
        if (!CursosActivos.isCampeonesDelCaos()) {
            return;
        }
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) {
            return;
        }
        if (self.getEntityData().get(RULETA$DATA_CAMPEON_TIER) > 0) {
            return;
        }
        if (!Ruleta_Hardcore.esElegibleCampeonCaos(self)) {
            return;
        }
        if (java.util.concurrent.ThreadLocalRandom.current().nextFloat() < 0.06f) {
            byte tier = Ruleta_Hardcore.sortearTierCampeonCaos();
            Ruleta_Hardcore.configurarCampeonCaos(self, tier);
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void ruleta$syncNigromanteTag(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (!self.level().isClientSide()) {
            if (self instanceof Stray
                    && !self.getEntityData().get(RULETA$DATA_NIGROMANTE)
                    && self.entityTags().contains("nigromante_criptas")) {
                self.getEntityData().set(RULETA$DATA_NIGROMANTE, true);
            } else if (self instanceof Phantom
                    && !self.getEntityData().get(RULETA$DATA_PHANTOM_RAPTOR)
                    && self.entityTags().contains("phantom_raptor")) {
                self.getEntityData().set(RULETA$DATA_PHANTOM_RAPTOR, true);
            } else if (self instanceof Ghast
                    && !self.getEntityData().get(RULETA$DATA_GHAST_DEMONIACO)
                    && self.entityTags().contains("ghast_demoniaco")) {
                self.getEntityData().set(RULETA$DATA_GHAST_DEMONIACO, true);
            }

            if (self instanceof Witch) {
                boolean wantShield = CursosActivos.isBrujaReflejante();
                if (self.getEntityData().get(RULETA$DATA_ESCUDO_REFLEJANTE) != wantShield) {
                    self.getEntityData().set(RULETA$DATA_ESCUDO_REFLEJANTE, wantShield);
                }
            } else if (self instanceof net.minecraft.world.entity.monster.Enemy && self.level() instanceof ServerLevel sLvl
                    && (self.tickCount + self.getId()) % 10 == 0) {
                boolean wantShield = CursosActivos.isBrujaReflejante() && Ruleta_Hardcore.tieneEscudoReflejante(self, sLvl);
                if (self.getEntityData().get(RULETA$DATA_ESCUDO_REFLEJANTE) != wantShield) {
                    self.getEntityData().set(RULETA$DATA_ESCUDO_REFLEJANTE, wantShield);
                }
            }
            byte campeonTier = self.getEntityData().get(RULETA$DATA_CAMPEON_TIER);
            if (campeonTier > 0 && self.level() instanceof ServerLevel sLvl) {
                if (!Ruleta_Hardcore.esElegibleCampeonCaos(self)) {
                    self.getEntityData().set(RULETA$DATA_CAMPEON_TIER, (byte) 0);
                } else {
                    Ruleta_Hardcore.tickCampeonCaos(self, sLvl, campeonTier);
                }
            }
        }
    }

    @Override
    public boolean ruleta$hasEscudoReflejante() {
        Mob self = (Mob) (Object) this;
        return self.getEntityData().get(RULETA$DATA_ESCUDO_REFLEJANTE);
    }

    @Override
    public void ruleta$setEscudoReflejante(boolean active) {
        Mob self = (Mob) (Object) this;
        self.getEntityData().set(RULETA$DATA_ESCUDO_REFLEJANTE, active);
    }

    @Override
    public boolean ruleta$isPhantomRaptor() {
        Mob self = (Mob) (Object) this;
        return self.getEntityData().get(RULETA$DATA_PHANTOM_RAPTOR) || self.entityTags().contains("phantom_raptor");
    }

    @Override
    public void ruleta$setPhantomRaptor(boolean raptor) {
        Mob self = (Mob) (Object) this;
        self.getEntityData().set(RULETA$DATA_PHANTOM_RAPTOR, raptor);
        if (raptor) {
            self.addTag("phantom_raptor");
        } else {
            self.removeTag("phantom_raptor");
        }
    }

    @Override
    public boolean ruleta$isNigromante() {
        Mob self = (Mob) (Object) this;
        return self.getEntityData().get(RULETA$DATA_NIGROMANTE) || self.entityTags().contains("nigromante_criptas");
    }

    @Override
    public void ruleta$setNigromante(boolean nigromante) {
        Mob self = (Mob) (Object) this;
        self.getEntityData().set(RULETA$DATA_NIGROMANTE, nigromante);
        if (nigromante) {
            self.addTag("nigromante_criptas");
        } else {
            self.removeTag("nigromante_criptas");
        }
    }

    @Inject(method = "isSunBurnTick", at = @At("HEAD"), cancellable = true)
    private void ruleta$inmuneAlSol(CallbackInfoReturnable<Boolean> cir) {
        Mob self = (Mob) (Object) this;
        if (self.entityTags().contains("apoc_mutante")
                || self.entityTags().contains("eclipse_inmune_sol")
                || self.entityTags().contains("plaga_fungica")
                || CursosActivos.isEclipseActive()
                || this.ruleta$getCampeonTier() > 0) {
            cir.setReturnValue(false);
        }
    }

    @Override
    public boolean ruleta$isGhastDemoniaco() {
        Mob self = (Mob) (Object) this;
        return self.getEntityData().get(RULETA$DATA_GHAST_DEMONIACO) || self.entityTags().contains("ghast_demoniaco");
    }

    @Override
    public void ruleta$setGhastDemoniaco(boolean demoniaco) {
        Mob self = (Mob) (Object) this;
        self.getEntityData().set(RULETA$DATA_GHAST_DEMONIACO, demoniaco);
        if (demoniaco) {
            self.addTag("ghast_demoniaco");
        } else {
            self.removeTag("ghast_demoniaco");
        }
    }

    @Override
    public void ruleta$setWallClimberNavigation() {
        Mob self = (Mob) (Object) this;
        this.navigation = new WallClimberNavigation(self, self.level());
    }

    @Override
    public byte ruleta$getCampeonTier() {
        Mob self = (Mob) (Object) this;
        return self.getEntityData().get(RULETA$DATA_CAMPEON_TIER);
    }

    @Override
    public void ruleta$setCampeonTier(byte tier) {
        Mob self = (Mob) (Object) this;
        self.getEntityData().set(RULETA$DATA_CAMPEON_TIER, tier);
    }

    @Override
    public boolean ruleta$isDoradoRevivido() {
        return this.ruleta$doradoRevivido;
    }

    @Override
    public void ruleta$setDoradoRevivido(boolean revivido) {
        this.ruleta$doradoRevivido = revivido;
    }

    @Override
    public long ruleta$getFaseIntangibleHastaTick() {
        return this.ruleta$faseIntangibleHastaTick;
    }

    @Override
    public void ruleta$setFaseIntangibleHastaTick(long tick) {
        this.ruleta$faseIntangibleHastaTick = tick;
    }

    @Override
    public long ruleta$getUltimoHabilidadCampeonTick() {
        return this.ruleta$ultimoHabilidadCampeonTick;
    }

    @Override
    public void ruleta$setUltimoHabilidadCampeonTick(long tick) {
        this.ruleta$ultimoHabilidadCampeonTick = tick;
    }
}
