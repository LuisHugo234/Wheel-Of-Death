package com.luishugomod01.lugo;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum TipoMomentoLugo {
    CUATRO_CAMARAS("cuatro_camaras", "Las 4 Cámaras", 1, 20, true),
    PISO_COLORES("piso_colores", "Piso de Colores", 1, 24, true),
    TNT_RUN("tnt_run", "Suelo Quebradizo", 1, 20, true),
    LUZ_ROJA("luz_roja", "Luz Roja, Luz Verde", 1, 24, true),
    LLUVIA_CIELO("lluvia_cielo", "Lluvia del Cielo", 1, 24, 1, true),
    ASCENSO_LAVA("ascenso_lava", "Ascenso de Lava", 1, 16, 1, true),
    PAPA_CALIENTE("papa_caliente", "Papa Caliente", 2, 20, false),
    SPLEEF("spleef", "Spleef", 2, 20, false),
    PUENTE_CRISTAL("puente_cristal", "Puente de Cristal", 1, 16, 4, true),
    REY_COLINA("rey_colina", "Rey de la Colina", 2, 20, false);

    private final String id;
    private final String nombreVisible;
    private final int minJugadores;
    private final int maxJugadores;
    private final int minJugadoresSorpresa;
    private final boolean implementado;

    TipoMomentoLugo(String id, String nombreVisible, int minJugadores, int maxJugadores, boolean implementado) {
        this(id, nombreVisible, minJugadores, maxJugadores, minJugadores, implementado);
    }

    TipoMomentoLugo(String id, String nombreVisible, int minJugadores, int maxJugadores, int minJugadoresSorpresa, boolean implementado) {
        this.id = id;
        this.nombreVisible = nombreVisible;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.minJugadoresSorpresa = minJugadoresSorpresa;
        this.implementado = implementado;
    }

    public String getId() {
        return this.id;
    }

    public String getNombreVisible() {
        return this.nombreVisible;
    }

    public int getMinJugadores() {
        return this.minJugadores;
    }

    public int getMaxJugadores() {
        return this.maxJugadores;
    }

    public int getMinJugadoresSorpresa() {
        return this.minJugadoresSorpresa;
    }

    public boolean isImplementado() {
        return this.implementado;
    }

    public static Optional<TipoMomentoLugo> porId(String rawId) {
        if (rawId == null) {
            return Optional.empty();
        }
        String norm = rawId.trim().toLowerCase(Locale.ROOT);
        if (norm.startsWith("#")) {
            norm = norm.substring(1).trim();
        }
        for (TipoMomentoLugo tipo : values()) {
            if (tipo.id.equals(norm)) {
                return Optional.of(tipo);
            }
        }
        return Optional.empty();
    }

    public static Optional<TipoMomentoLugo> elegirAleatorioCompatible(int inscritos, RandomSource random) {
        List<TipoMomentoLugo> compatibles = new ArrayList<>();
        for (TipoMomentoLugo tipo : values()) {
            if (tipo.implementado && inscritos >= tipo.minJugadoresSorpresa && inscritos <= tipo.maxJugadores) {
                compatibles.add(tipo);
            }
        }
        if (compatibles.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(compatibles.get(random.nextInt(compatibles.size())));
    }
}
