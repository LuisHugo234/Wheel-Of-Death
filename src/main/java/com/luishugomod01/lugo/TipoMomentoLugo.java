package com.luishugomod01.lugo;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum TipoMomentoLugo {
    CUATRO_CAMARAS("cuatro_camaras", "Las 4 Cámaras", 1, 20, true,
            "Sobrevive eligiendo una cámara segura en cada ronda.",
            List.of(
                    "5s visibles para leer o engañar a los demás.",
                    "6s totalmente invisibles para cambiar de cámara en secreto.",
                    "Las puertas se sellan y la ruleta abre el piso al vacío.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    PISO_COLORES("piso_colores", "Piso de Colores", 1, 24, true,
            "Párate en el color seguro antes de que desaparezca el piso.",
            List.of(
                    "Tu hotbar y pantalla muestran el color seguro cada ronda.",
                    "El resto del tablero colapsa al vacío tras la cuenta regresiva.",
                    "Cada ronda reduce el tiempo y los bloques seguros.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    TNT_RUN("tnt_run", "Suelo Quebradizo", 1, 20, true,
            "Corre y salta sin parar sobre 3 pisos que se desmoronan.",
            List.of(
                    "Cada bloque que pisas desaparece 0.4 segundos después.",
                    "Sin PvP: gestiona el espacio y controla tus saltos entre pisos.",
                    "En muerte súbita el suelo cae al doble de velocidad.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    LUZ_ROJA("luz_roja", "Luz Roja, Luz Verde", 1, 24, true,
            "Cruza la meta al final de la pista de 115 bloques.",
            List.of(
                    "Corre en Luz Verde, frena en Amarilla y quédate inmóvil en Roja.",
                    "No muevas pies ni cámara en Luz Roja o serás eliminado.",
                    "Cuidado con el derrape en hielo y los fosos abiertos.",
                    "Solo ganan quienes logren cruzar la meta a tiempo."
            )),
    LLUVIA_CIELO("lluvia_cielo", "Lluvia del Cielo", 1, 24, 1, true,
            "Esquiva los ataques del cielo durante oleadas cada vez más rápidas.",
            List.of(
                    "Rojo = Yunque, Naranja = Flecha explosiva, Amarillo = Rayo.",
                    "Sal por completo del área pintada en el suelo antes del impacto.",
                    "Las oleadas se aceleran cada 15s hasta Tormenta Extrema.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    ASCENSO_LAVA("ascenso_lava", "Ascenso de Lava", 1, 16, 1, true,
            "Escala la torre de parkour y alcanza la cima dorada antes que la lava.",
            List.of(
                    "Elige entre la ruta Cian o la ruta Naranja y usa puentes para cambiar.",
                    "La lava sube sin parar desde abajo y acelera a mitad de torre.",
                    "Tocar la lava te elimina al instante (sin perder vidas reales).",
                    "Solo ganan quienes logren pisar la cima dorada."
            )),
    PAPA_CALIENTE("papa_caliente", "Papa Caliente", 1, 20, 3, true,
            "Evita explotar cuando la mecha de 20 segundos llegue a cero.",
            List.of(
                    "Los portadores llevan TNT brillante en la cabeza y Velocidad II.",
                    "Pasa la TNT golpeando a otro jugador (sin daño real).",
                    "Al llegar a 0s explotan todos los portadores actuales.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    SPLEEF("spleef", "Spleef de Nieve", 1, 16, 3, true,
            "Rompe la nieve bajo tus rivales con tu Pala de Spleef.",
            List.of(
                    "Cada 2 bloques picados obtienes 1 Bola Rompe-Nieve para pisos altos.",
                    "Los pisos colapsan de arriba hacia abajo (30s, 60s y 90s).",
                    "Quedarte quieto 3.5s rompe la nieve bajo tus pies.",
                    "Último sobreviviente en pie gana el 1.er lugar."
            )),
    PUENTE_CRISTAL("puente_cristal", "Puente de Cristal", 1, 16, 4, true,
            "Atraviesa los 14 pares de cristales hasta la plataforma de meta.",
            List.of(
                    "En cada fila un cristal es sólido y el otro se rompe al pisarlo.",
                    "Los cristales sólidos se iluminan en verde al descubrirlos.",
                    "Si caes al vacío quedas eliminado y observas al resto.",
                    "Solo ganan quienes logren cruzar la meta a tiempo."
            )),
    REY_COLINA("rey_colina", "Rey de la Colina", 1, 16, 3, true,
            "Domina la colina dorada central y acumula 30 puntos.",
            List.of(
                    "Permanecer dentro de la colina suma +1 punto por segundo.",
                    "Empuja rivales al vacío con la Vara del Rey (sin daño real).",
                    "Si caes al vacío no mueres: reapareces tras 3 segundos.",
                    "Gana quien llegue a 30 pts o lidere al acabar 90s (Gol de Oro en empate)."
            )),
    GUERRA_BOMBAS("guerra_bombas", "Guerra de Bombas", 1, 20, 2, true,
            "Destruye la isla rival lanzando bombas TNT y derriba al equipo contrario.",
            List.of(
                    "Divididos en Equipo Rojo y Equipo Azul sobre dos fortalezas flotantes.",
                    "Usa clic derecho con tu TNT para lanzar bombas (recarga automática hasta 3).",
                    "Las explosiones abren cráteres y empujan únicamente a la isla y equipo rival.",
                    "Gana el último equipo en pie o quien tenga más sobrevivientes al acabar 90s."
            )),
    TIC_TAC_BOOM("tic_tac_boom", "¡Tic-Tac Boom!", 1, 20, 2, true,
            "Elige un detonador de color en tu turno y evita activar la Mega-Bomba.",
            List.of(
                    "En tu turno haz clic derecho sobre un émbolo antes de que acabe el tiempo.",
                    "Solo 1 émbolo es la trampa secreta; los demás son seguros y se apagan.",
                    "Con más de 5 jugadores se juega en salas paralelas hasta la Gran Final central.",
                    "Si solo queda la trampa, la bomba se reinicia. ¡Último sobreviviente gana!"
            )),
    SPLASHTOON("splashtoon", "SplashToon", 1, 20, 2, true,
            "Pinta el mayor porcentaje de la arena con el color de tu equipo en 90 segundos.",
            List.of(
                    "Equipo Naranja vs Equipo Cian: camina para pintar 1×1 y corre para pintar en cruz (+).",
                    "Pisar tinta de tu equipo te da Velocidad I; la tinta rival te ralentiza.",
                    "Usa tu Bomba de Tinta (clic derecho, 6s CD) para pintar en radio 3.5.",
                    "Cada 20s aparece un bloque dorado central que activa el Modo Rodillo (3×3)."
            )),
    CONSTRUIR_MEMORIA("construir_memoria", "Construir de Memoria", 1, 20, 2, true,
            "Memoriza la figura 5x5x6 y reconstrúyela igual antes de que acabe el tiempo.",
            List.of(
                    "Observa la figura en tu isla flotante antes de que el láser la desintegre.",
                    "Recibes los bloques exactos; usa clic izquierdo para quitar y recuperar bloques.",
                    "Al lograr 100% se valida automáticamente como Copia Perfecta.",
                    "El escáner 3D evalúa cada obra y el Juez elimina las islas de menor puntaje."
            )),
    PAGINAS_MORTALES("paginas_mortales", "Paginas Mortales", 1, 20, 1, true,
            "Colocate en un hueco recortado antes de que caiga la pagina gigante del libro.",
            List.of(
                    "Cada ronda se levanta una pagina gigante con huecos seguros recortados.",
                    "Muevete rapido hacia cualquier hueco antes de que la pagina se cierre de golpe.",
                    "Ronda 1 muestra una guia sutil en el suelo; desde Ronda 2 deberas leer el aire.",
                    "Cada pagina acelera la caida y reduce los huecos. Ultimo sobreviviente gana."
            )),
    LUGO_DICE("lugo_dice", "Lugo Dice", 1, 20, 1, true,
            "Imita la bandera gigante que levanta el Capitan Lugo desde la proa de su barco.",
            List.of(
                    "Parate en tu balsa flotante mirando al frente hacia el Capitan Lugo.",
                    "Clic Izquierdo levanta Bandera Blanca; Clic Derecho levanta Bandera Roja.",
                    "Cuidado con los amagues falsos: si pulsas en un amague, tu balsa cae al mar.",
                    "Con mas de 5 jugadores hay salas paralelas que se unen en la Gran Final."
            ));

    private final String id;
    private final String nombreVisible;
    private final int minJugadores;
    private final int maxJugadores;
    private final int minJugadoresSorpresa;
    private final boolean implementado;
    private final String objetivo;
    private final List<String> reglas;

    TipoMomentoLugo(String id, String nombreVisible, int minJugadores, int maxJugadores, boolean implementado,
                    String objetivo, List<String> reglas) {
        this(id, nombreVisible, minJugadores, maxJugadores, minJugadores, implementado, objetivo, reglas);
    }

    TipoMomentoLugo(String id, String nombreVisible, int minJugadores, int maxJugadores, int minJugadoresSorpresa, boolean implementado,
                    String objetivo, List<String> reglas) {
        this.id = id;
        this.nombreVisible = nombreVisible;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.minJugadoresSorpresa = minJugadoresSorpresa;
        this.implementado = implementado;
        this.objetivo = objetivo;
        this.reglas = reglas;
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

    public String getObjetivo() {
        return this.objetivo;
    }

    public List<String> getReglas() {
        return this.reglas;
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
