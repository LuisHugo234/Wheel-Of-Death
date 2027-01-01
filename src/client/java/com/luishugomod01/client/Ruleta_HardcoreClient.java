package com.luishugomod01.client;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.client.bloodmoon.BloodMoonClientState;
import com.luishugomod01.client.bloodmoon.SombraParpadeanteClientState;
import com.luishugomod01.client.gui.AdminConfigScreen;
import com.luishugomod01.client.gui.CalizSangreHudOverlay;
import com.luishugomod01.client.gui.ConejismoHudOverlay;
import com.luishugomod01.client.gui.EventCinematicOverlay;
import com.luishugomod01.client.gui.FantasmaMuerteHudOverlay;
import com.luishugomod01.client.gui.MomentoLugoHudOverlay;
import com.luishugomod01.client.gui.OguhChallengeHudOverlay;
import com.luishugomod01.client.gui.OguhCompletadoHudOverlay;
import com.luishugomod01.client.gui.OguhSilenceHudOverlay;
import com.luishugomod01.client.gui.ParasitoSculkMaskOverlay;
import com.luishugomod01.client.gui.SupernovaOguhHudOverlay;
import com.luishugomod01.client.gui.TornadosAbismoHudOverlay;
import com.luishugomod01.client.gui.RuletaEstadoScreen;
import com.luishugomod01.client.gui.RuletaHudOverlay;
import com.luishugomod01.client.gui.SombraParpadeanteHudOverlay;
import com.luishugomod01.client.gui.SorderaHudOverlay;
import com.luishugomod01.client.gui.SpectatorHudOverlay;
import com.luishugomod01.client.coloso.ColosoRuinaModel;
import com.luishugomod01.client.creeper.CreeperAntimateriaModel;
import com.luishugomod01.client.creeper.CreeperAtomicoDomeModel;
import com.luishugomod01.client.creeper.CreeperAtomicoModel;
import com.luishugomod01.client.creeper.CreeperCosmicoModel;
import com.luishugomod01.client.creeper.CreeperFantasmaModel;
import com.luishugomod01.client.creeper.CreeperTermonuclearModel;
import com.luishugomod01.client.elder.ReyProfundoModel;
import com.luishugomod01.client.ghast.GhastDemoniacoModel;
import com.luishugomod01.client.bleaze.BleazeModel;
import com.luishugomod01.client.bleaze.BleazeOrbeRenderer;
import com.luishugomod01.client.bleaze.BleazeRenderer;
import com.luishugomod01.client.carcelero.CarceleroCadenasModel;
import com.luishugomod01.client.carcelero.CarceleroCadenasRenderer;
import com.luishugomod01.client.delfin.DelfinTorpedoModel;
import com.luishugomod01.client.delfin.DelfinTorpedoRenderer;
import com.luishugomod01.client.zoglin.ZoglinDemoledorModel;
import com.luishugomod01.client.zoglin.ZoglinDemoledorRenderer;
import com.luishugomod01.client.pesadilla.PhantomPesadillaRenderer;
import com.luishugomod01.client.frogzilla.FrogzillaClientState;
import com.luishugomod01.client.frogzilla.FrogzillaModel;
import com.luishugomod01.client.frogzilla.FrogzillaRenderer;
import com.luishugomod01.client.frogzilla.RanaCamaraClientState;
import com.luishugomod01.client.gui.FrogzillaDevourHudOverlay;
import com.luishugomod01.client.gui.ParasitoSculkHudOverlay;
import com.luishugomod01.client.parasito.ParasitoSculkClientState;
import com.luishugomod01.client.parasito.ParasitoSculkModel;
import com.luishugomod01.client.parasito.ParasitoSculkMountTracker;
import com.luishugomod01.client.parasito.ParasitoSculkRenderer;
import com.luishugomod01.client.hombre.HombreRocaModel;
import com.luishugomod01.client.hombre.HombreRocaRenderer;
import com.luishugomod01.client.hombre.RocaProyectilRenderer;
import com.luishugomod01.client.mimic.MimicModel;
import com.luishugomod01.client.mimic.MimicRenderer;
import com.luishugomod01.client.nigromante.NigromanteModel;
import com.luishugomod01.client.lugo.LugoChibiScenePiPRenderer;
import com.luishugomod01.client.lugo.MomentoLugoAnuncioClientManager;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import com.luishugomod01.client.lugo.ConstruirMemoriaClientManager;
import com.luishugomod01.client.lugo.BarridoInfernalClientManager;
import com.luishugomod01.client.lugo.ChoqueEsferasClientManager;
import com.luishugomod01.client.lugo.SillasLocasClientManager;
import com.luishugomod01.client.lugo.PescaTesorosClientManager;
import com.luishugomod01.client.lugo.LugoDiceClientManager;
import com.luishugomod01.client.lugo.PaginasMortalesClientManager;
import com.luishugomod01.client.lugo.MomentoLugoClientState;
import com.luishugomod01.client.lugo.SplashToonClientManager;
import com.luishugomod01.client.lugo.TicTacBoomClientManager;
import com.luishugomod01.client.oguh.CalizSangreClientManager;
import com.luishugomod01.client.oguh.OguhCompletadoClientManager;
import com.luishugomod01.client.oguh.OguhExtraClientManager;
import com.luishugomod01.client.oguh.OguhMomentClientManager;
import com.luishugomod01.client.oguh.SupernovaOguhClientManager;
import com.luishugomod01.client.oguh.TornadosAbismoClientManager;
import com.luishugomod01.client.ritual.AngelRevivirModel;
import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.client.ritual.RitualRevivirVfxModel;
import com.luishugomod01.client.vfx.GroundShockwaveWorldRenderer;
import com.luishugomod01.client.vfx.ReflectShieldWorldRenderer;
import com.luishugomod01.client.vidas.ConejismoClientState;
import com.luishugomod01.client.vidas.ControlledSpectatorClientManager;
import com.luishugomod01.client.vidas.VidasClientState;
import com.luishugomod01.client.gui.RevivirJugadorScreen;
import com.luishugomod01.network.ConejismoInvertSyncPayload;
import com.luishugomod01.network.SpectatorSyncPayload;
import com.luishugomod01.network.AbrirMenuAdminPayload;
import com.luishugomod01.network.AbrirMenuEstadoPayload;
import com.luishugomod01.network.AbrirMenuRevivirPayload;
import com.luishugomod01.network.BloodMoonSyncPayload;
import com.luishugomod01.network.SombraParpadeanteSyncPayload;
import com.luishugomod01.network.FrogzillaDevourSyncPayload;
import com.luishugomod01.network.ImpactoEscudoPayload;
import com.luishugomod01.network.MomentoLugoAnuncioPayload;
import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.luishugomod01.network.SillasLocasSyncPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.luishugomod01.network.LugoDiceAccionPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import com.luishugomod01.network.SplashToonSyncPayload;
import com.luishugomod01.network.TicTacBoomSyncPayload;
import com.luishugomod01.network.MomentoOguhPayload;
import com.luishugomod01.network.MomentoOguhRetoSyncPayload;
import com.luishugomod01.network.MuerteFantasmaPayload;
import com.luishugomod01.network.OguhDestierroPayload;
import com.luishugomod01.network.OguhMeteoroPayload;
import com.luishugomod01.network.OguhSilencioSyncPayload;
import com.luishugomod01.network.CalizSangreOrbePayload;
import com.luishugomod01.network.CalizSangreSyncPayload;
import com.luishugomod01.client.gui.ForjaOguhClientState;
import com.luishugomod01.network.ForjaOguhSyncPayload;
import com.luishugomod01.network.OguhCompletadoFeedbackPayload;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import com.luishugomod01.network.TornadosAbismoSyncPayload;
import com.luishugomod01.network.OndaSueloPayload;
import com.luishugomod01.network.ParasitoSculkSyncPayload;
import com.luishugomod01.network.RanaCamaraRollPayload;
import com.luishugomod01.network.RitualRevivirPayload;
import com.luishugomod01.network.RuletaAnimacionPayload;
import com.luishugomod01.network.VidasJugadorPayload;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import com.luishugomod01.network.VidasSyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;

public class Ruleta_HardcoreClient implements ClientModInitializer {

    private static KeyMapping keyToggleAvisoOguh;

    public static String getNombreTeclaAvisoOguh() {
        return keyToggleAvisoOguh != null ? keyToggleAvisoOguh.getTranslatedKeyMessage().getString() : "H";
    }

    @Override
    public void onInitializeClient() {
        KeyMapping.Category catRuleta = KeyMapping.Category.register(Ruleta_Hardcore.id("ruleta_hardcore"));
        keyToggleAvisoOguh = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ruleta_hardcore.toggle_oguh_aviso_h",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                catRuleta
        ));
        ModelLayerRegistry.registerModelLayer(MimicModel.LAYER_LOCATION, MimicModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(NigromanteModel.LAYER_LOCATION, NigromanteModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperFantasmaModel.LAYER_LOCATION, CreeperFantasmaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperTermonuclearModel.LAYER_LOCATION, CreeperTermonuclearModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperAntimateriaModel.LAYER_LOCATION, CreeperAntimateriaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperCosmicoModel.LAYER_LOCATION, CreeperCosmicoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ColosoRuinaModel.LAYER_LOCATION, ColosoRuinaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ReyProfundoModel.LAYER_LOCATION, ReyProfundoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(HombreRocaModel.LAYER_LOCATION, HombreRocaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(FrogzillaModel.LAYER_LOCATION, FrogzillaModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CarceleroCadenasModel.LAYER_LOCATION, CarceleroCadenasModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(BleazeModel.LAYER_LOCATION, BleazeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(DelfinTorpedoModel.LAYER_LOCATION, DelfinTorpedoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ZoglinDemoledorModel.LAYER_LOCATION, ZoglinDemoledorModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ParasitoSculkModel.LAYER_LOCATION, ParasitoSculkModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(AngelRevivirModel.LAYER_LOCATION, AngelRevivirModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(RitualRevivirVfxModel.LAYER_LOCATION, RitualRevivirVfxModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperAtomicoModel.LAYER_LOCATION, CreeperAtomicoModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CreeperAtomicoDomeModel.LAYER_LOCATION, CreeperAtomicoDomeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(GhastDemoniacoModel.LAYER_LOCATION, GhastDemoniacoModel::createBodyLayer);
        EntityRendererRegistry.register(Ruleta_Hardcore.MIMIC, MimicRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.HOMBRE_ROCA, HombreRocaRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.ROCA_PROYECTIL, RocaProyectilRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.FROGZILLA, FrogzillaRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.CARCELERO_CADENAS, CarceleroCadenasRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.BLEAZE, BleazeRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.BLEAZE_ORBE, BleazeOrbeRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.DELFIN_TORPEDO, DelfinTorpedoRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.ZOGLIN_DEMOLEDOR, ZoglinDemoledorRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.PHANTOM_PESADILLA, PhantomPesadillaRenderer::new);
        EntityRendererRegistry.register(Ruleta_Hardcore.PARASITO_SCULK, ParasitoSculkRenderer::new);

        HudElementRegistry.addFirst(
                Ruleta_Hardcore.id("parasito_sculk_mask"),
                new ParasitoSculkMaskOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("frogzilla_devour_hud"),
                new FrogzillaDevourHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("ruleta_hud"),
                new RuletaHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("fantasma_muerte_hud"),
                new FantasmaMuerteHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("event_cinematic_hud"),
                new EventCinematicOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("oguh_challenge_hud"),
                new OguhChallengeHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("oguh_silence_hud"),
                new OguhSilenceHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("supernova_oguh_hud"),
                new SupernovaOguhHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("tornados_abismo_hud"),
                new TornadosAbismoHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("caliz_sangre_hud"),
                new CalizSangreHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("oguh_completado_hud"),
                new OguhCompletadoHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("spectator_hud"),
                new SpectatorHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("conejismo_hud"),
                new ConejismoHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("sordera_hud"),
                new SorderaHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("sombra_parpadeante_hud"),
                new SombraParpadeanteHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("parasito_sculk_hud"),
                new ParasitoSculkHudOverlay()
        );

        HudElementRegistry.addLast(
                Ruleta_Hardcore.id("momento_lugo_hud"),
                new MomentoLugoHudOverlay()
        );
        PictureInPictureRendererRegistry.register(ctx -> new LugoChibiScenePiPRenderer());

        ClientPlayNetworking.registerGlobalReceiver(RitualRevivirPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                ReviveRitualClientManager.iniciarRitual(payload);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(AbrirMenuRevivirPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreenAndShow(new RevivirJugadorScreen(
                        payload.manoPrincipal(),
                        payload.eliminados()
                ));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(MuerteFantasmaPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                FantasmaMuerteHudOverlay.iniciarAnimacion(payload);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(RuletaAnimacionPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                RuletaHudOverlay.iniciarAnimacion(payload);
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(BloodMoonSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                BloodMoonClientState.updateFromPayload(
                        payload.active(),
                        payload.eclipseActive(),
                        payload.contaminacionActive(),
                        payload.cuevasTenebrosasActive(),
                        payload.maresAcidosActive(),
                        payload.gritoPrimalActive(),
                        payload.sombraParpadeanteActive(),
                        payload.reyDeLoProfundoActive(),
                        payload.sorderaTicks()
                );
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(SombraParpadeanteSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                SombraParpadeanteClientState.updateFromPayload(
                        payload.targetEndermanId(),
                        payload.silencioSepulcral()
                );
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(VidasSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                VidasClientState.actualizar(
                        payload.vidasRestantes(),
                        payload.vidasMaximas(),
                        payload.insolacionPct(),
                        payload.congelacionPct(),
                        payload.corduraPct(),
                        payload.avisoRayoSegundos(),
                        payload.descansoPct()
                );
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(VidasJugadorPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                VidasClientState.actualizarOtroJugador(payload.playerUuid(), payload.vidasRestantes(), payload.vidasMaximas());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(AbrirMenuAdminPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreenAndShow(new AdminConfigScreen(
                        payload.ruletaAutomatica(),
                        payload.vidasIniciales(),
                        payload.mundoConfigurado(),
                        payload.bloodMoonActiva(),
                        payload.eclipseActivo()
                ));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(AbrirMenuEstadoPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                context.client().setScreenAndShow(new RuletaEstadoScreen(payload.maldiciones(), payload.bloodMoon(), payload.eclipse()));
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(FrogzillaDevourSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> FrogzillaClientState.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ParasitoSculkSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ParasitoSculkClientState.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(RanaCamaraRollPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> RanaCamaraClientState.aplicarRotacion(payload.targetRollDegrees(), payload.durationTicks()));
        });

        ClientPlayNetworking.registerGlobalReceiver(OndaSueloPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> GroundShockwaveWorldRenderer.addWave(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ImpactoEscudoPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ReflectShieldWorldRenderer.registrarImpacto(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(MomentoOguhPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> {
                if ("reset".equalsIgnoreCase(payload.accion())) {
                    OguhExtraClientManager.reset();
                }
                OguhMomentClientManager.manejarAccion(payload.accion());
            });
        });

        ClientPlayNetworking.registerGlobalReceiver(MomentoOguhRetoSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> OguhChallengeHudOverlay.actualizarDesdePayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(MomentoLugoHudPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> MomentoLugoClientState.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(MomentoLugoBriefingPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> MomentoLugoClientState.updateFromBriefingPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(MomentoLugoAnuncioPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> MomentoLugoAnuncioClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(TicTacBoomSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> TicTacBoomClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ConstruirMemoriaSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ConstruirMemoriaClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(SplashToonSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> SplashToonClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(PaginasMortalesSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> PaginasMortalesClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(LugoDiceSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> LugoDiceClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(BarridoInfernalSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> BarridoInfernalClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ChoqueEsferasSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ChoqueEsferasClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(SillasLocasSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> SillasLocasClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(PescaTesorosSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> PescaTesorosClientManager.updateFromPayload(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(OguhMeteoroPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> OguhExtraClientManager.manejarMeteoro(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(OguhSilencioSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> OguhExtraClientManager.manejarSilencioSync(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(OguhDestierroPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> OguhExtraClientManager.manejarDestierro(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(SupernovaOguhSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> SupernovaOguhClientManager.manejarSync(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(TornadosAbismoSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> TornadosAbismoClientManager.manejarSync(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(CalizSangreSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> CalizSangreClientManager.manejarSync(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(CalizSangreOrbePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> CalizSangreClientManager.manejarOrbe(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(OguhCompletadoFeedbackPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> OguhCompletadoClientManager.manejarFeedback(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ForjaOguhSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ForjaOguhClientState.actualizar(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(SpectatorSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ControlledSpectatorClientManager.onSync(payload));
        });

        ClientPlayNetworking.registerGlobalReceiver(ConejismoInvertSyncPayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ConejismoClientState.apply(payload.durationTicks()));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            BloodMoonClientState.tick(client);
            SombraParpadeanteClientState.tick(client);
            FrogzillaClientState.tick(client);
            RanaCamaraClientState.tick(client);
            OguhMomentClientManager.tick(client);
            OguhExtraClientManager.tick(client);
            SupernovaOguhClientManager.tick(client);
            TornadosAbismoClientManager.tick(client);
            CalizSangreClientManager.tick(client);
            if (keyToggleAvisoOguh != null) {
                while (keyToggleAvisoOguh.consumeClick()) {
                    if (OguhChallengeHudOverlay.getEstadoActual() != null && OguhChallengeHudOverlay.getEstadoActual().activo()) {
                        OguhChallengeHudOverlay.toggleAvisoOculto();
                    }
                }
            }
            ConejismoClientState.tick(client);
            ParasitoSculkClientState.tick(client);
            ParasitoSculkMountTracker.tick(client);
            MomentoLugoClientState.tick(client);
            MomentoLugoAnuncioClientManager.tick(client);
            ChoqueEsferasClientManager.tick(client);
            PescaTesorosClientManager.tick(client);
            if (PescaTesorosClientManager.isActive()
                    && client.mouseHandler.isMouseGrabbed()
                    && (client.gui == null || client.gui.screen() == null)) {
                while (client.options.keyUse.consumeClick()) {
                    if (PescaTesorosClientManager.isPlayingInputActive() && !PescaTesorosClientManager.isCharging()) {
                        PescaTesorosClientManager.onKeyUseFallbackPress();
                    }
                }
            }
            if (ChoqueEsferasClientManager.isPlayingInputActive()
                    && client.mouseHandler.isMouseGrabbed()
                    && (client.gui == null || client.gui.screen() == null)) {
                while (client.options.keyUse.consumeClick()) {
                    ChoqueEsferasClientManager.intentarEnviarTurbo();
                }
            }
            if (SillasLocasClientManager.isPlayingInputActive()
                    && client.mouseHandler.isMouseGrabbed()
                    && (client.gui == null || client.gui.screen() == null)) {
                while (client.options.keyUse.consumeClick()) {
                    SillasLocasClientManager.intentarSentarse();
                }
            }
            if (LugoDiceClientManager.isPlayingInputActive()
                    && client.mouseHandler.isMouseGrabbed()
                    && (client.gui == null || client.gui.screen() == null)) {
                while (client.options.keyAttack.consumeClick()) {
                    LugoDiceClientManager.enviarEleccion(LugoDiceAccionPayload.BANDERA_BLANCA);
                }
                while (client.options.keyUse.consumeClick()) {
                    LugoDiceClientManager.enviarEleccion(LugoDiceAccionPayload.BANDERA_ROJA);
                }
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            BloodMoonClientState.reset();
            SombraParpadeanteClientState.reset();
            VidasClientState.reset();
            ReviveRitualClientManager.reset();
            EventCinematicOverlay.reset();
            FrogzillaClientState.reset();
            RanaCamaraClientState.reset();
            GroundShockwaveWorldRenderer.reset();
            ReflectShieldWorldRenderer.reset();
            OguhMomentClientManager.reset();
            OguhChallengeHudOverlay.reset();
            MomentoLugoClientState.reset();
            MomentoLugoAnuncioClientManager.reset();
            TicTacBoomClientManager.reset();
            ConstruirMemoriaClientManager.reset();
            SplashToonClientManager.reset();
            PaginasMortalesClientManager.reset();
            LugoDiceClientManager.reset();
            BarridoInfernalClientManager.reset();
            ChoqueEsferasClientManager.reset();
            SillasLocasClientManager.reset();
            PescaTesorosClientManager.reset();
            OguhExtraClientManager.reset();
            SupernovaOguhClientManager.reset();
            TornadosAbismoClientManager.reset();
            CalizSangreClientManager.reset();
            OguhCompletadoClientManager.reset();
            ForjaOguhClientState.reset();
            ControlledSpectatorClientManager.reset();
            ConejismoClientState.reset();
            ParasitoSculkClientState.reset();
            ParasitoSculkMountTracker.reset();
        });
    }
}
