package com.luishugomod01.oguh;

import java.util.Locale;
import java.util.Optional;

public enum TipoMomentoOguh {

    MIASMA_ABISAL(
            "miasma_abisal",
            "Miasma Abisal",
            "Antes de 00:00 todos deben subir por encima de la capa Y = 220 y resistir ahí 15s los cabezazos de Oguh.",
            "Miasma Abisal: Oguh inunda el suelo con miasma carmesí. Tienes 3:00 minutos para subir por encima de la capa Y = 220 (pausando temporalmente ¿Contaminación? de Nivel 4) y mantenerte ahí 15 segundos mientras los cabezazos de Oguh empujan ligeramente. Quien esté debajo pierde 1 vida."
    ),
    ENTIERRO_EN_VIDA(
            "entierro_en_vida",
            "Entierro en Vida",
            "El cielo es letal: excava y desciende a la capa Y <= -10 en el Overworld antes de que termine el reloj.",
            "Entierro en Vida: El cielo se vuelve radiactivo durante 3:00 minutos; todos deben excavar y descender a la capa Y <= -10 en el Overworld antes de que termine el tiempo (en sinergia con Cuevas Tenebrosas). Al llegar a 00:00, un rayo carmesí desde la grieta calcina a quien siga arriba quitándole 1 vida."
    ),
    AHOGO_RITUAL(
            "ahogo_ritual",
            "Ahogo Ritual",
            "Encuentra agua antes de 00:00 y mantén todo el cuerpo sumergido (pies y cabeza) durante 20 segundos seguidos.",
            "Ahogo Ritual: Tienes 2:30 minutos para encontrar agua. Al terminar la cuenta atrás, todo jugador debe mantener el cuerpo entero sumergido bajo el agua (cabeza incluida) durante 20 segundos seguidos sin salir a respirar. Quien asome la cabeza o no esté sumergido pierde 1 vida."
    ),
    SANTUARIO_EFIMERO(
            "santuario_efimero",
            "Santuario Efímero",
            "Llega al Círculo Ritual seguro (coordenadas en HUD, portales al Nether/End bloqueados) antes del cabezazo final.",
            "Santuario Efímero: Se genera un círculo ritual de partículas moradas y carmesíes a 250–380 bloques (mostrando coordenadas X/Y/Z en el HUD y bloqueando la huida por portales) con 3:00 minutos en el reloj. Dentro del círculo es Zona Segura total (no entran mobs hostiles ni dañan proyectiles o explosiones externas). Quien quede fuera al llegar a 00:00 pierde 1 vida."
    ),
    MIRADA_PROHIBIDA(
            "mirada_prohibida",
            "Mirada Prohibida",
            "Tras 5s de aviso, prohibido mirar por encima del horizonte (pitch < -15°) durante 1:30 min pese a ruidos y Phantoms.",
            "Mirada Prohibida: Tras 5 segundos de advertencia, durante 1:30 minutos ningún jugador puede levantar la vista por encima del horizonte (pitch < -15°) hacia el cielo o la grieta mientras Oguh emite sonidos falsos e invoca Phantoms para tentarte. Mirar hacia arriba drena rápidamente la vida hasta morir."
    ),
    RULETA_ESPACIAL(
            "ruleta_espacial",
            "Ruleta Espacial",
            "Oguh los teletransporta varias veces para desorientarlos: busca al jugador asignado en tu HUD y reúnanse a <= 12 bloques.",
            "Ruleta Espacial: Al abrirse la grieta, Oguh teletransporta varias veces a todos los jugadores para desorientarlos y asigna a cada uno un compañero al azar (mostrando en el HUD la cabeza del jugador, su nombre arriba y sus coordenadas exactas X/Y/Z abajo). Tienen 2:30 minutos para encontrarse y mantenerse juntos a <= 12 bloques antes de 00:00 o perderán 1 vida."
    ),
    EL_SUELO_TE_RECLAMA(
            "el_suelo_te_reclama",
            "El Suelo te Reclama",
            "30s de aviso; luego por 1:00 min pisar terreno natural quema 3 corazones/s. Usa bloques procesados, hojas o monturas.",
            "El Suelo te Reclama: Tienes 30 segundos de preparación. Durante el siguiente 1:00 minuto, pisar bloques naturales (césped, tierra, piedra, pizarra profunda, arena, grava o netherrack) quema 3 corazones por segundo ignorando armadura. Solo estás a salvo sobre bloques procesados/construidos (madera refinada, ladrillos, losas, lana, hojas) o en barco/montura."
    ),
    PORTADOR_DE_LA_MARCA(
            "portador_de_la_marca",
            "El Portador de la Marca",
            "Oguh marca a un jugador durante 1:30 min e invoca oleadas de cazadores encantados. Si el Portador muere, todos pierden 1 vida.",
            "El Portador de la Marca: Oguh elige a un jugador al azar durante 1:30 minutos y lanza oleadas de cazadores (zombis y esqueletos modificados con pociones, armaduras protegidas y espadas/arcos encantados). Si el Portador sobrevive todos se salvan; si muere antes de 00:00, todos los jugadores pierden 1 vida."
    ),
    CARNE_EXPUESTA(
            "carne_expuesta",
            "Carne Expuesta",
            "Tienes 20s para quitarte las 4 piezas de armadura y sobrevivir 1:00 min sin equipar ninguna mientras acechan enemigos.",
            "Carne Expuesta: Oguh maldice toda protección metálica y mágica. Tienes 20 segundos para quitarte las 4 piezas de armadura y sobrevivir durante 60 segundos con las ranuras de armadura completamente vacías mientras aparecen hordas menores alrededor. Llevar o equipar cualquier pieza provoca una implosión letal inmediata."
    ),
    LLUVIA_CARMESI(
            "lluvia_carmesi",
            "Lluvia Carmesí",
            "Por 2:00 min caen meteoros con círculos rojos 2s antes de impactar y dejan fuego morado. ¡Esquiva sin parar!",
            "Lluvia Carmesí: Durante 2:00 minutos la grieta bombardea constantemente a los jugadores con meteoros de energía que rastrean su posición, marcando círculos rojos brillantes en el suelo 2 segundos antes de impactar y dejando fuego morado temporal. Los impactos hacen daño fuerte y obligan a esquivar sin parar por todo el mapa."
    ),
    RITUAL_DE_SILENCIO(
            "ritual_de_silencio",
            "Ritual de Silencio",
            "Por 1:45 min Oguh escucha todo: camina agachado (Shift) o sobre lana. Llenar el Ruido al 100% desata el destierro (-1 vida).",
            "Ritual de Silencio: Durante 1:45 minutos Oguh escucha todo el mundo y aparece un medidor de Ruido en el HUD. Correr, saltar, picar bloques, abrir cofres o atacar sube el medidor rápidamente; solo caminar agachado (Shift) o sobre lana te mantiene en silencio. Si llenas el medidor al 100%, se dispara una animación de destierro donde Oguh te arrastra al abismo y pierdes 1 vida al instante."
    ),
    SUPERNOVA_OGUH(
            "supernova_oguh",
            "Supernova de Oguh",
            "Llega al Bunker Efimero (coordenadas en HUD, portales sellados) antes de 00:00. La compuerta se sella y la supernova detona durante 15s.",
            "Supernova de Oguh: Una estrella moribunda crece sobre el mundo durante 3:00 minutos. Corre hacia el Bunker Efimero en una zona natural nueva antes de que la compuerta se selle en 00:00. Durante los 15 segundos de detonacion, solo quienes esten dentro del bunker sobreviviran."
    ),
    CALIZ_SANGRE(
            "caliz_sangre",
            "El Caliz de Sangre",
            "Inflige daño en corazones a mobs hostiles reales en 3:00 min para llenar el caliz global. Si no se llena, todos pierden 1 corazon maximo.",
            "El Caliz de Sangre: Durante 3:00 minutos todo el servidor debe cooperar infligiendo daño en corazones a mobs hostiles reales para colmar el caliz compartido (50 corazones en solitario, o 45 x N con minimo personal de 15 en multijugador). Si no se llena a tiempo, todos pierden 1 corazon de vida maxima persistente."
    ),
    TORNADOS_ABISMO(
            "tornados_abismo",
            "Tornados del Abismo",
            "Refugiate en el Bunker Efimero esquivando los tornados antes de 00:00. Quien quede fuera pierde 1 vida.",
            "Tornados del Abismo: Tornados colosales del abismo recorren el Overworld con succion espiral y relampagos mientras corres hacia el Bunker Efimero antes de 00:00. Al sellarse la compuerta, el Mega-Ciclon castiga con -1 vida a quien quede fuera."
    ),
    FIEBRE_DIAMANTE(
            "fiebre_diamante",
            "Fiebre del Diamante",
            "Pica 1 mena natural de diamante antes de 00:00. Quien no lo logre pierde 1 vida.",
            "Fiebre del Diamante: Tienes 5:00 minutos para bajar a minar al menos 1 mena natural de diamante. Las menas colocadas por jugadores no cuentan. Quien no lo logre antes de 00:00 pierde 1 vida."
    ),
    FORJA_OGUH(
            "forja_oguh",
            "Forja de Oguh",
            "Craftea tu objetivo antes de 00:00. Quien no lo logre pierde 1 vida.",
            "Forja de Oguh: Tienes 5:00 minutos para craftear desde cero el objeto elegido por Oguh antes de 00:00. Sacarlo de cofres, recogerlo del suelo, comerciar o renombrar items no cuenta. Quien no lo craftee a tiempo pierde 1 vida."
    );

    private final String id;
    private final String nombreVisible;
    private final String descripcionHud;
    private final String descripcionCompleta;

    TipoMomentoOguh(String id, String nombreVisible, String descripcionHud, String descripcionCompleta) {
        this.id = id;
        this.nombreVisible = nombreVisible;
        this.descripcionHud = descripcionHud;
        this.descripcionCompleta = descripcionCompleta;
    }

    public String getId() {
        return id;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public String getDescripcionHud() {
        return descripcionHud;
    }

    public String getDescripcionCompleta() {
        return descripcionCompleta;
    }

    public static Optional<TipoMomentoOguh> porId(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        if (clean.startsWith("#")) {
            clean = clean.substring(1).trim();
        }
        for (TipoMomentoOguh tipo : values()) {
            if (tipo.id.equals(clean)) {
                return Optional.of(tipo);
            }
        }
        return Optional.empty();
    }
}
