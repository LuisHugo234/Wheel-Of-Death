package com.luishugomod01.lugo;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum TipoMomentoLugo {
    CUATRO_CAMARAS("cuatro_camaras", "Las 4 Cámaras", 1, 20, true,
            "Elige una camara segura antes de que se abra el suelo.",
            List.of(
                    "Mira donde van todos antes de volverte invisible.",
                    "Escondete en una camara y confunde a los demas.",
                    "Si te toca la camara mala, caes al vacio."
            )),
    PISO_COLORES("piso_colores", "Piso de Colores", 1, 24, true,
            "Parate sobre el color correcto antes de que desaparezca el piso.",
            List.of(
                    "Revisa el color seguro en tu barra y corre rapido.",
                    "Todos los demas bloques se caen al terminar la cuenta.",
                    "Cada ronda da menos tiempo y menos espacio seguro."
            )),
    TNT_RUN("tnt_run", "Suelo Quebradizo", 1, 20, true,
            "Corre y salta sin parar mientras el suelo desaparece.",
            List.of(
                    "Cada bloque que pisas se rompe detras de ti.",
                    "Si caes de un piso, intenta aterrizar en el siguiente.",
                    "El ultimo jugador en pie gana la partida."
            )),
    LUZ_ROJA("luz_roja", "Luz Roja, Luz Verde", 1, 24, true,
            "Avanza hacia la meta sin moverte en Luz Roja.",
            List.of(
                    "Corre en Luz Verde y frena en Luz Amarilla.",
                    "En Luz Roja no muevas ni pies ni camara.",
                    "Cruza la linea final antes de que acabe el reloj."
            )),
    LLUVIA_CIELO("lluvia_cielo", "Lluvia del Cielo", 1, 24, 1, true,
            "Esquiva los golpes que caen del cielo y sobrevive.",
            List.of(
                    "Sal rapido de las zonas marcadas en el suelo.",
                    "Cuidado con yunques, flechas explosivas y rayos.",
                    "La tormenta se vuelve mas rapida en cada oleada."
            )),
    ASCENSO_LAVA("ascenso_lava", "Ascenso de Lava", 1, 16, 1, true,
            "Sube la torre y llega a la cima antes que la lava.",
            List.of(
                    "Elige una ruta y salta entre plataformas sin caer.",
                    "La lava sube sin descanso desde abajo.",
                    "Solo ganan quienes logren pisar la cima dorada."
            )),
    PAPA_CALIENTE("papa_caliente", "Papa Caliente", 1, 20, 3, true,
            "Pasa la TNT antes de que la mecha explote.",
            List.of(
                    "Si llevas TNT en la cabeza, persigue a otro jugador.",
                    "Golpea a alguien para pasarle la bomba.",
                    "Cuando se apague la cuenta, explotan los portadores."
            )),
    SPLEEF("spleef", "Spleef de Nieve", 1, 16, 3, true,
            "Rompe la nieve bajo tus rivales y hazlos caer.",
            List.of(
                    "Usa tu pala para quitar la nieve alrededor de otros.",
                    "Si te quedas quieto demasiado rato, pierdes el piso.",
                    "Lanza bolas de nieve para abrir huecos a distancia."
            )),
    PUENTE_CRISTAL("puente_cristal", "Puente de Cristal", 1, 16, 4, true,
            "Cruza el puente eligiendo siempre el cristal firme.",
            List.of(
                    "En cada fila un cristal aguanta y el otro se rompe.",
                    "Recuerda los cristales firmes que ya descubriste.",
                    "Llega hasta la meta antes de que se acabe el tiempo."
            )),
    REY_COLINA("rey_colina", "Rey de la Colina", 1, 16, 3, true,
            "Controla la colina dorada y suma mas puntos que nadie.",
            List.of(
                    "Quedate en la cima para ganar puntos constantemente.",
                    "Empuja a los rivales fuera con tu vara.",
                    "Si caes al vacio, vuelves a aparecer tras unos segundos."
            )),
    GUERRA_BOMBAS("guerra_bombas", "Guerra de Bombas", 1, 20, 2, true,
            "Destruye la fortaleza rival y derriba al equipo contrario.",
            List.of(
                    "Lanza bombas a la isla enemiga para abrir huecos.",
                    "Esquiva las explosiones que llegan a tu lado.",
                    "Gana el equipo que mantenga mas jugadores en pie."
            )),
    TIC_TAC_BOOM("tic_tac_boom", "¡Tic-Tac Boom!", 1, 20, 2, true,
            "Activa un detonador seguro y evita la Mega-Bomba.",
            List.of(
                    "En tu turno elige un detonador antes de quedarte sin tiempo.",
                    "Solo uno es trampa; los demas se apagan a salvo.",
                    "Evita explotar y quedate como ultimo sobreviviente."
            )),
    SPLASHTOON("splashtoon", "SplashToon", 1, 20, 2, true,
            "Pinta mas territorio que el equipo rival.",
            List.of(
                    "Camina o corre para cubrir el suelo con tu color.",
                    "Tu tinta te da ventaja y la rival te frena.",
                    "Lanza bombas y recoge el poder dorado del centro."
            )),
    CONSTRUIR_MEMORIA("construir_memoria", "Construir de Memoria", 1, 20, 2, true,
            "Memoriza la figura y reconstruyela igual en tu isla.",
            List.of(
                    "Observa bien la figura antes de que desaparezca.",
                    "Coloca los bloques en su lugar exacto antes del cierre.",
                    "Las figuras con menor parecido quedan eliminadas."
            )),
    PAGINAS_MORTALES("paginas_mortales", "Paginas Mortales", 1, 20, 1, true,
            "Colocate en un hueco antes de que caiga la pagina.",
            List.of(
                    "Mira la pagina gigante y corre hacia un espacio libre.",
                    "La primera ronda te guia en el suelo; luego lee el aire.",
                    "Cada pagina cae mas rapido y deja menos huecos."
            )),
    LUGO_DICE("lugo_dice", "Lugo Dice", 1, 20, 1, true,
            "Imita la bandera que levante el Capitan Lugo.",
            List.of(
                    "Clic Izquierdo alza Blanca y Clic Derecho alza Roja.",
                    "No te dejes enganar por los amagues falsos.",
                    "Si te equivocas o dudas, tu balsa cae al mar."
            )),
    BARRIDO_INFERNAL("barrido_infernal", "Barrido Infernal", 1, 20, 1, true,
            "Esquiva las barras giratorias y sobrevive sobre la caldera.",
            List.of(
                    "Salta la barra de fuego antes de que te empuje.",
                    "No saltes cuando pase la barra superior sobre ti.",
                    "Cuidado: el suelo cae y las barras cambian de ritmo."
            )),
    CHOQUE_ESFERAS("choque_esferas", "Choque de Esferas", 1, 20, 1, true,
            "Choca a tus rivales con tu esfera y sacalos de la isla.",
            List.of(
                    "Choca contra otros jugadores para hacerlos rebotar.",
                    "Usa Clic Derecho para lanzar un embiste turbo.",
                    "Cuidado: los bordes de la isla caen poco a poco."
            )),
    SILLAS_LOCAS("sillas_locas", "Sillas Locas", 1, 20, 1, true,
            "Baila al ritmo de la musica y gana una silla al parar.",
            List.of(
                    "Muevete por la pista mientras suene la musica.",
                    "Al parar la musica, corre y da Clic Der. en una silla.",
                    "Puedes empujar con Clic Izq. Quien quede de pie pierde."
            )),
    PESCA_TESOROS("pesca_tesoros", "Pesca de Tesoros", 1, 20, 1, true,
            "Pesca tesoros en la laguna y suma mas puntos que nadie.",
            List.of(
                    "Manten Clic Der. para apuntar y suelta para lanzar.",
                    "Los carriles lejanos dan cofres y estrellas de mas puntos.",
                    "Evita las botas viejas y los peces globo."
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
