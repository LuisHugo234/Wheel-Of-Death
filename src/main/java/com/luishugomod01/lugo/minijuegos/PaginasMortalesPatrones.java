package com.luishugomod01.lugo.minijuegos;

import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class PaginasMortalesPatrones {

    public static final int BASE_GRID_SIZE = 11;

    public record Patron(
            int id,
            int tier,
            String nombre,
            int pageSize,
            long mask0,
            long mask1,
            long mask2,
            long mask3,
            int celdasSeguras
    ) {
    }

    private static final List<Patron> TIER_1 = new ArrayList<>();
    private static final List<Patron> TIER_2 = new ArrayList<>();
    private static final List<Patron> TIER_3 = new ArrayList<>();
    private static final List<Patron> TIER_4 = new ArrayList<>();

    static {
        registrar(1, 1, "Cuatro Ventanas",
                "###########",
                "#...###...#",
                "#...###...#",
                "#...###...#",
                "###########",
                "###########",
                "###########",
                "#...###...#",
                "#...###...#",
                "#...###...#",
                "###########");

        registrar(2, 1, "Pasillos Gemelos",
                "###########",
                "#....#....#",
                "#....#....#",
                "#....#....#",
                "###########",
                "###########",
                "###########",
                "#...###...#",
                "#...###...#",
                "#...###...#",
                "###########");

        registrar(3, 1, "Tres Portales",
                "###########",
                "####...####",
                "####...####",
                "####...####",
                "###########",
                "#...###...#",
                "#...###...#",
                "#...###...#",
                "###########",
                "###########",
                "###########");

        registrar(4, 1, "Cruz Abierta",
                "###########",
                "#..#####..#",
                "#..#####..#",
                "#..#####..#",
                "####...####",
                "####...####",
                "####...####",
                "#..#####..#",
                "#..#####..#",
                "###########",
                "###########");

        registrar(5, 1, "Galerias Laterales",
                "###########",
                "###########",
                "#...###...#",
                "#...###...#",
                "#...###...#",
                "###########",
                "#...###...#",
                "#...###...#",
                "###########",
                "###########",
                "###########");

        registrar(6, 1, "Arcos del Lomo",
                "###########",
                "...#####...",
                "...#####...",
                "...#####...",
                "###########",
                "###########",
                "###########",
                "###.....###",
                "###.....###",
                "###########",
                "###########");

        registrar(7, 1, "Tres Salas Amplias",
                "###########",
                "#...#######",
                "#...#######",
                "#...#######",
                "######...##",
                "######...##",
                "######...##",
                "#...#######",
                "#...#######",
                "###########",
                "###########");

        registrar(8, 2, "Diagonales Dobles",
                "###########",
                "#..########",
                "#..########",
                "#..########",
                "###########",
                "####...####",
                "####...####",
                "###########",
                "#######..##",
                "#######..##",
                "###########");

        registrar(9, 2, "Escuadra y Bloque",
                "###########",
                "#...#######",
                "#..########",
                "#..########",
                "###########",
                "###########",
                "######...##",
                "######...##",
                "######...##",
                "###########",
                "###########");

        registrar(10, 2, "Te Central",
                "###########",
                "###.....###",
                "#####.#####",
                "#####.#####",
                "###########",
                "###########",
                "###########",
                "#..#####..#",
                "#..#####..#",
                "###########",
                "###########");

        registrar(11, 2, "Tres Islotes",
                "###########",
                "#..########",
                "#..########",
                "###########",
                "####..#####",
                "####..#####",
                "###########",
                "#######..##",
                "#######..##",
                "#######..##",
                "###########");

        registrar(12, 2, "Puertas Opuestas",
                "###########",
                "###########",
                "#..#####..#",
                "#..#####..#",
                "#..#####..#",
                "###########",
                "###########",
                "####...####",
                "####...####",
                "###########",
                "###########");

        registrar(13, 2, "Marcos Desfasados",
                "###########",
                "##...######",
                "##...######",
                "###########",
                "###########",
                "######...##",
                "######...##",
                "###########",
                "###..######",
                "###..######",
                "###########");

        registrar(14, 2, "Bolsillos Cruzados",
                "###########",
                "#######..##",
                "#######..##",
                "#######..##",
                "###########",
                "###...#####",
                "###...#####",
                "###########",
                "#..########",
                "#..########",
                "###########");

        registrar(15, 3, "Esquinas Opuestas",
                "###########",
                "#..########",
                "#..########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "########..#",
                "########..#",
                "###########");

        registrar(16, 3, "Borde y Centro",
                "###########",
                "###########",
                "..#########",
                "..#########",
                "###########",
                "###########",
                "#####...###",
                "#####...###",
                "###########",
                "###########",
                "###########");

        registrar(17, 3, "Dos Ventanas Cortas",
                "###########",
                "###...#####",
                "###...#####",
                "###########",
                "###########",
                "###########",
                "###########",
                "######..###",
                "######..###",
                "###########",
                "###########");

        registrar(18, 3, "Salto Norte Sur",
                "###########",
                "######...##",
                "######...##",
                "###########",
                "###########",
                "###########",
                "###########",
                "#..########",
                "#..########",
                "#..########",
                "###########");

        registrar(19, 3, "Lomo y Margen",
                "###########",
                "###########",
                "#..########",
                "#..########",
                "###########",
                "###########",
                "###########",
                "########..#",
                "########..#",
                "########..#",
                "###########");

        registrar(20, 3, "Par Asimetrico",
                "###########",
                "####..#####",
                "####..#####",
                "####..#####",
                "###########",
                "###########",
                "###########",
                "##..#######",
                "##..#######",
                "###########",
                "###########");

        registrar(21, 3, "Corte Diagonal",
                "###########",
                "#######..##",
                "#######..##",
                "###########",
                "###########",
                "###########",
                "###########",
                "##...######",
                "##...######",
                "###########",
                "###########");

        registrar(22, 4, "Unico Refugio Centro",
                "###########",
                "###########",
                "###########",
                "###########",
                "####..#####",
                "####..#####",
                "####..#####",
                "###########",
                "###########",
                "###########",
                "###########");

        registrar(23, 4, "Bolsillo Lomo",
                "###########",
                "###########",
                "#..########",
                "#..########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########");

        registrar(24, 4, "Bolsillo Exterior",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "#######...#",
                "#######...#",
                "###########",
                "###########");

        registrar(25, 4, "Cuadrado Norte",
                "###########",
                "#####..####",
                "#####..####",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########");

        registrar(26, 4, "Cuadrado Sur",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###..######",
                "###..######",
                "###########",
                "###########");

        registrar(27, 4, "Caja Esquina",
                "###########",
                "###########",
                "########..#",
                "########..#",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########");

        registrar(28, 4, "Caja Interior",
                "###########",
                "###########",
                "###########",
                "###########",
                "###########",
                "##...######",
                "##...######",
                "###########",
                "###########",
                "###########",
                "###########");
    }

    private PaginasMortalesPatrones() {
    }

    private static void registrar(int id, int tier, String nombre, String... filas) {
        long m0 = 0L;
        long m1 = 0L;
        int seguras = 0;
        for (int z = 0; z < BASE_GRID_SIZE; z++) {
            String fila = filas[z];
            for (int x = 0; x < BASE_GRID_SIZE; x++) {
                if (fila.charAt(x) == '.') {
                    int idx = z * BASE_GRID_SIZE + x;
                    if (idx < 64) {
                        m0 |= (1L << idx);
                    } else {
                        m1 |= (1L << (idx - 64));
                    }
                    seguras++;
                }
            }
        }
        Patron p = new Patron(id, tier, nombre, BASE_GRID_SIZE, m0, m1, 0L, 0L, seguras);
        switch (tier) {
            case 1 -> TIER_1.add(p);
            case 2 -> TIER_2.add(p);
            case 3 -> TIER_3.add(p);
            default -> TIER_4.add(p);
        }
    }

    public static Patron elegirPatron(int tier, int targetSize, int ultimoId, Set<Integer> usadosRecientes, RandomSource random) {
        List<Patron> pool = switch (tier) {
            case 1 -> TIER_1;
            case 2 -> TIER_2;
            case 3 -> TIER_3;
            default -> TIER_4;
        };
        List<Patron> candidatos = new ArrayList<>();
        for (Patron p : pool) {
            if (p.id() != ultimoId && (usadosRecientes == null || !usadosRecientes.contains(p.id()))) {
                candidatos.add(p);
            }
        }
        if (candidatos.isEmpty()) {
            for (Patron p : pool) {
                if (p.id() != ultimoId) {
                    candidatos.add(p);
                }
            }
        }
        if (candidatos.isEmpty()) {
            candidatos.addAll(pool);
        }
        Patron base = candidatos.get(random.nextInt(candidatos.size()));
        return proyectar(base, targetSize, random.nextBoolean());
    }

    public static Patron proyectar(Patron base, int targetSize, boolean espejoZ) {
        int safeSize = Math.max(BASE_GRID_SIZE, Math.min(15, targetSize));
        long m0 = 0L;
        long m1 = 0L;
        long m2 = 0L;
        long m3 = 0L;
        int seguras = 0;
        for (int gz = 0; gz < safeSize; gz++) {
            int rawSrcZ = (gz * BASE_GRID_SIZE) / safeSize;
            int srcZ = espejoZ ? (BASE_GRID_SIZE - 1 - rawSrcZ) : rawSrcZ;
            for (int gx = 0; gx < safeSize; gx++) {
                int srcX = (gx * BASE_GRID_SIZE) / safeSize;
                if (esHueco(base.mask0(), base.mask1(), base.mask2(), base.mask3(), BASE_GRID_SIZE, srcX, srcZ)) {
                    int idx = gz * safeSize + gx;
                    int word = idx >>> 6;
                    long bit = 1L << (idx & 63);
                    switch (word) {
                        case 0 -> m0 |= bit;
                        case 1 -> m1 |= bit;
                        case 2 -> m2 |= bit;
                        default -> m3 |= bit;
                    }
                    seguras++;
                }
            }
        }
        return new Patron(base.id(), base.tier(), base.nombre(), safeSize, m0, m1, m2, m3, seguras);
    }

    public static boolean esHueco(long m0, long m1, long m2, long m3, int size, int gx, int gz) {
        if (gx < 0 || gx >= size || gz < 0 || gz >= size) {
            return false;
        }
        int idx = gz * size + gx;
        int word = idx >>> 6;
        int bit = idx & 63;
        return switch (word) {
            case 0 -> (m0 & (1L << bit)) != 0L;
            case 1 -> (m1 & (1L << bit)) != 0L;
            case 2 -> (m2 & (1L << bit)) != 0L;
            case 3 -> (m3 & (1L << bit)) != 0L;
            default -> false;
        };
    }
}
