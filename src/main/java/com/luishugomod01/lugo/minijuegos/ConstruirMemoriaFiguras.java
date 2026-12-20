package com.luishugomod01.lugo.minijuegos;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class ConstruirMemoriaFiguras {

    public record BloqueFigura(int x, int y, int z, Block block) {
    }

    public record Figura(String id, String nombre, int tier, List<BloqueFigura> bloques, List<Block> paleta) {
    }

    private static final Block C_WHITE = Blocks.CONCRETE.white();
    private static final Block C_ORANGE = Blocks.CONCRETE.orange();
    private static final Block C_LIGHT_BLUE = Blocks.CONCRETE.lightBlue();
    private static final Block C_YELLOW = Blocks.CONCRETE.yellow();
    private static final Block C_LIME = Blocks.CONCRETE.lime();
    private static final Block C_PINK = Blocks.CONCRETE.pink();
    private static final Block C_BROWN = Blocks.CONCRETE.brown();
    private static final Block C_GREEN = Blocks.CONCRETE.green();
    private static final Block C_RED = Blocks.CONCRETE.red();
    private static final Block C_BLACK = Blocks.CONCRETE.black();
    private static final Block C_MAGENTA = Blocks.CONCRETE.magenta();
    private static final Block C_PURPLE = Blocks.CONCRETE.purple();
    private static final Block C_BLUE = Blocks.CONCRETE.blue();

    private static final Block W_RED = Blocks.WOOL.red();
    private static final Block W_WHITE = Blocks.WOOL.white();
    private static final Block G_LIGHT_BLUE = Blocks.STAINED_GLASS.lightBlue();
    private static final Block G_PURPLE = Blocks.STAINED_GLASS.purple();
    private static final Block T_ORANGE = Blocks.DYED_TERRACOTTA.orange();

    private static final List<Figura> TODAS = construirCatalogo();

    private ConstruirMemoriaFiguras() {
    }

    public static List<Figura> todas() {
        return TODAS;
    }

    public static List<Figura> porTier(int tier) {
        List<Figura> res = new ArrayList<>();
        for (Figura f : TODAS) {
            if (f.tier() == tier) {
                res.add(f);
            }
        }
        return res;
    }

    public static Figura elegirAleatoria(int tier, Set<String> usadas, Random random) {
        List<Figura> pool = porTier(tier);
        if (pool.isEmpty()) {
            pool = TODAS;
        }
        List<Figura> disponibles = new ArrayList<>();
        for (Figura f : pool) {
            if (usadas == null || !usadas.contains(f.id())) {
                disponibles.add(f);
            }
        }
        if (disponibles.isEmpty()) {
            disponibles = pool;
        }
        Figura elegida = disponibles.get(random.nextInt(disponibles.size()));
        if (usadas != null) {
            usadas.add(elegida.id());
        }
        return elegida;
    }

    public static int colorRgb(Block block) {
        if (block == C_WHITE) return 0xCFD5D6;
        if (block == C_ORANGE) return 0xE06101;
        if (block == C_LIGHT_BLUE) return 0x2489C7;
        if (block == C_YELLOW) return 0xF1AF15;
        if (block == C_LIME) return 0x5EA919;
        if (block == C_PINK) return 0xD5658F;
        if (block == C_BROWN) return 0x603B1F;
        if (block == C_GREEN) return 0x495B24;
        if (block == C_RED) return 0x8E2020;
        if (block == C_BLACK) return 0x0A0A0E;
        if (block == C_MAGENTA) return 0xA9309F;
        if (block == C_PURPLE) return 0x641F9C;
        if (block == C_BLUE) return 0x2D2F8F;
        if (block == W_RED) return 0xA12722;
        if (block == W_WHITE) return 0xE9ECEC;
        if (block == G_LIGHT_BLUE) return 0x6699D8;
        if (block == G_PURPLE) return 0x7F3FB2;
        if (block == T_ORANGE) return 0xA15325;
        if (block == Blocks.GLASS) return 0xC8F0FF;
        if (block == Blocks.OAK_PLANKS) return 0xA2824E;
        if (block == Blocks.DARK_OAK_PLANKS) return 0x422B14;
        if (block == Blocks.OAK_LEAVES) return 0x3F7A27;
        if (block == Blocks.OAK_FENCE) return 0x9C7D4B;
        if (block == Blocks.NETHER_BRICK_FENCE) return 0x2C161A;
        if (block == Blocks.COBBLESTONE_WALL) return 0x7E7E7E;
        if (block == Blocks.BRICKS) return 0x966153;
        if (block == Blocks.STONE_BRICKS) return 0x7A7A7A;
        if (block == Blocks.SNOW_BLOCK) return 0xF2F7F8;
        if (block == Blocks.SMOOTH_SANDSTONE) return 0xDDD0A0;
        if (block == Blocks.COAL_BLOCK) return 0x18181A;
        if (block == Blocks.POLISHED_BLACKSTONE) return 0x2A232E;
        if (block == Blocks.GOLD_BLOCK) return 0xF6D03D;
        if (block == Blocks.IRON_BLOCK) return 0xDCDCDC;
        if (block == Blocks.IRON_BARS) return 0x9A9A9A;
        if (block == Blocks.DIAMOND_BLOCK) return 0x62EDE4;
        if (block == Blocks.EMERALD_BLOCK) return 0x2BCD5A;
        if (block == Blocks.REDSTONE_BLOCK) return 0xAF1906;
        if (block == Blocks.AMETHYST_BLOCK) return 0x8561BF;
        if (block == Blocks.GLOWSTONE) return 0xE6C262;
        if (block == Blocks.SEA_LANTERN) return 0xB8D8D8;
        if (block == Blocks.MAGMA_BLOCK) return 0xA6441C;
        if (block == Blocks.MOSS_BLOCK) return 0x596E2D;
        return 0xFFCC44;
    }

    private static Figura crear(String id, String nombre, int tier, BloqueFigura... arr) {
        List<BloqueFigura> bloques = List.of(arr);
        Set<Block> paleta = new LinkedHashSet<>();
        for (BloqueFigura bf : bloques) {
            paleta.add(bf.block());
        }
        return new Figura(id, nombre, tier, bloques, List.copyOf(paleta));
    }

    private static BloqueFigura b(int x, int y, int z, Block block) {
        return new BloqueFigura(x, y, z, block);
    }

    private static List<Figura> construirCatalogo() {
        List<Figura> lista = new ArrayList<>();

        lista.add(crear("regalo_fiesta", "Regalo de Fiesta", 1,
                b(1, 0, 1, C_RED), b(2, 0, 1, C_YELLOW), b(3, 0, 1, C_RED),
                b(1, 0, 2, C_YELLOW), b(3, 0, 2, C_YELLOW),
                b(1, 0, 3, C_RED), b(2, 0, 3, C_YELLOW), b(3, 0, 3, C_RED),
                b(1, 1, 1, C_RED), b(2, 1, 1, C_YELLOW), b(3, 1, 1, C_RED),
                b(1, 1, 2, C_YELLOW), b(3, 1, 2, C_YELLOW),
                b(1, 1, 3, C_RED), b(2, 1, 3, C_YELLOW), b(3, 1, 3, C_RED),
                b(2, 2, 2, C_YELLOW), b(1, 2, 2, C_YELLOW), b(3, 2, 2, C_YELLOW),
                b(2, 2, 1, C_YELLOW), b(2, 2, 3, C_YELLOW)
        ));

        lista.add(crear("hongo_gigante", "Hongo Gigante", 1,
                b(2, 0, 2, Blocks.SMOOTH_SANDSTONE),
                b(2, 1, 2, Blocks.SMOOTH_SANDSTONE),
                b(1, 2, 1, C_WHITE), b(2, 2, 1, C_RED), b(3, 2, 1, C_WHITE),
                b(1, 2, 2, C_RED), b(2, 2, 2, C_WHITE), b(3, 2, 2, C_RED),
                b(1, 2, 3, C_WHITE), b(2, 2, 3, C_RED), b(3, 2, 3, C_WHITE)
        ));

        lista.add(crear("cactus_maceta", "Cactus en Maceta", 1,
                b(1, 0, 2, T_ORANGE), b(2, 0, 2, T_ORANGE), b(3, 0, 2, T_ORANGE),
                b(2, 1, 2, C_LIME),
                b(1, 2, 2, C_LIME), b(2, 2, 2, C_LIME),
                b(1, 3, 2, C_LIME), b(2, 3, 2, C_LIME), b(3, 3, 2, C_LIME),
                b(2, 4, 2, C_LIME), b(3, 4, 2, C_LIME),
                b(2, 5, 2, C_YELLOW)
        ));

        lista.add(crear("muneco_nieve", "Muñeco de Nieve", 1,
                b(1, 0, 2, Blocks.SNOW_BLOCK), b(2, 0, 2, Blocks.SNOW_BLOCK), b(3, 0, 2, Blocks.SNOW_BLOCK),
                b(1, 1, 2, Blocks.OAK_FENCE), b(2, 1, 2, Blocks.SNOW_BLOCK), b(3, 1, 2, Blocks.OAK_FENCE),
                b(2, 2, 2, Blocks.SNOW_BLOCK), b(2, 2, 3, C_ORANGE),
                b(1, 3, 2, Blocks.COAL_BLOCK), b(2, 3, 2, C_RED), b(3, 3, 2, Blocks.COAL_BLOCK),
                b(2, 4, 2, Blocks.COAL_BLOCK)
        ));

        lista.add(crear("patito_voxel", "Patito Voxel", 1,
                b(1, 0, 2, C_ORANGE), b(3, 0, 2, C_ORANGE),
                b(1, 1, 1, C_YELLOW), b(2, 1, 1, C_YELLOW), b(3, 1, 1, C_YELLOW),
                b(1, 1, 2, C_YELLOW), b(2, 1, 2, C_YELLOW), b(3, 1, 2, C_YELLOW),
                b(2, 2, 1, C_YELLOW), b(2, 2, 2, C_YELLOW), b(2, 2, 3, C_ORANGE),
                b(1, 3, 2, Blocks.COAL_BLOCK), b(2, 3, 2, C_YELLOW), b(3, 3, 2, Blocks.COAL_BLOCK)
        ));

        lista.add(crear("semaforo_urbano", "Semáforo Urbano", 1,
                b(2, 0, 2, Blocks.COAL_BLOCK),
                b(2, 1, 2, Blocks.NETHER_BRICK_FENCE),
                b(2, 2, 2, Blocks.COAL_BLOCK), b(2, 2, 3, C_LIME),
                b(2, 3, 2, Blocks.COAL_BLOCK), b(2, 3, 3, C_YELLOW),
                b(2, 4, 2, Blocks.COAL_BLOCK), b(2, 4, 3, C_RED),
                b(2, 5, 2, Blocks.COAL_BLOCK), b(2, 5, 3, Blocks.COAL_BLOCK)
        ));

        lista.add(crear("helado_cono", "Helado de Cono", 1,
                b(2, 0, 2, Blocks.SMOOTH_SANDSTONE),
                b(1, 1, 2, Blocks.SMOOTH_SANDSTONE), b(2, 1, 2, Blocks.SMOOTH_SANDSTONE), b(3, 1, 2, Blocks.SMOOTH_SANDSTONE),
                b(1, 2, 2, C_PINK), b(3, 2, 2, C_PINK), b(2, 2, 1, C_PINK), b(2, 2, 3, C_PINK),
                b(1, 3, 2, C_WHITE), b(3, 3, 2, C_WHITE), b(2, 3, 1, C_WHITE), b(2, 3, 3, C_WHITE),
                b(2, 3, 2, C_RED)
        ));

        lista.add(crear("arbol_manzano", "Mini Árbol de Manzano", 1,
                b(2, 0, 2, Blocks.DARK_OAK_PLANKS),
                b(2, 1, 2, Blocks.DARK_OAK_PLANKS),
                b(1, 2, 1, Blocks.OAK_LEAVES), b(2, 2, 1, Blocks.OAK_LEAVES), b(3, 2, 1, Blocks.OAK_LEAVES),
                b(1, 2, 2, Blocks.OAK_LEAVES), b(2, 2, 2, Blocks.OAK_LEAVES), b(3, 2, 2, Blocks.OAK_LEAVES),
                b(1, 2, 3, C_RED), b(2, 2, 3, Blocks.OAK_LEAVES), b(3, 2, 3, C_RED),
                b(1, 3, 2, Blocks.OAK_LEAVES), b(2, 3, 2, Blocks.OAK_LEAVES), b(3, 3, 2, Blocks.OAK_LEAVES)
        ));

        lista.add(crear("hamburguesa", "Hamburguesa Clásica", 2,
                b(1, 0, 2, Blocks.SMOOTH_SANDSTONE), b(3, 0, 2, Blocks.SMOOTH_SANDSTONE),
                b(2, 0, 1, Blocks.SMOOTH_SANDSTONE), b(2, 0, 3, Blocks.SMOOTH_SANDSTONE),
                b(1, 1, 2, C_BROWN), b(3, 1, 2, C_BROWN),
                b(2, 1, 1, C_BROWN), b(2, 1, 3, C_BROWN),
                b(1, 2, 2, C_YELLOW), b(3, 2, 2, C_YELLOW),
                b(2, 2, 1, C_LIME), b(2, 2, 3, C_LIME),
                b(1, 3, 2, C_RED), b(3, 3, 2, C_RED),
                b(2, 3, 1, C_RED), b(2, 3, 3, C_RED),
                b(2, 4, 2, Blocks.SMOOTH_SANDSTONE), b(1, 4, 2, Blocks.SMOOTH_SANDSTONE), b(3, 4, 2, Blocks.SMOOTH_SANDSTONE),
                b(2, 4, 1, Blocks.SMOOTH_SANDSTONE), b(2, 4, 3, Blocks.SMOOTH_SANDSTONE)
        ));

        lista.add(crear("pastel_cumpleanos", "Pastel de Cumpleaños", 2,
                b(1, 0, 1, C_BROWN), b(2, 0, 1, C_BROWN), b(3, 0, 1, C_BROWN),
                b(1, 0, 2, C_BROWN), b(3, 0, 2, C_BROWN),
                b(1, 0, 3, C_BROWN), b(2, 0, 3, C_BROWN), b(3, 0, 3, C_BROWN),
                b(1, 1, 1, C_RED), b(2, 1, 1, C_WHITE), b(3, 1, 1, C_RED),
                b(1, 1, 2, C_WHITE), b(2, 1, 2, C_WHITE), b(3, 1, 2, C_WHITE),
                b(1, 1, 3, C_RED), b(2, 1, 3, C_WHITE), b(3, 1, 3, C_RED),
                b(2, 2, 2, Blocks.OAK_FENCE),
                b(2, 3, 2, Blocks.GLOWSTONE)
        ));

        lista.add(crear("faro_costero", "Faro Costero", 2,
                b(1, 0, 2, C_RED), b(2, 0, 2, C_RED), b(3, 0, 2, C_RED),
                b(1, 1, 2, C_WHITE), b(2, 1, 2, C_WHITE), b(3, 1, 2, C_WHITE),
                b(1, 2, 2, C_RED), b(2, 2, 2, C_RED), b(3, 2, 2, C_RED),
                b(2, 3, 2, C_WHITE),
                b(2, 4, 2, Blocks.SEA_LANTERN),
                b(1, 4, 2, Blocks.GLASS), b(3, 4, 2, Blocks.GLASS),
                b(2, 4, 1, Blocks.GLASS), b(2, 4, 3, Blocks.GLASS),
                b(2, 5, 2, C_RED)
        ));

        lista.add(crear("cohete_espacial", "Cohete Espacial", 2,
                b(1, 0, 2, C_RED), b(3, 0, 2, C_RED), b(2, 0, 1, C_RED), b(2, 0, 3, C_RED),
                b(1, 1, 2, C_WHITE), b(3, 1, 2, C_WHITE),
                b(2, 1, 1, C_WHITE), b(2, 1, 3, C_WHITE),
                b(2, 2, 2, Blocks.GLOWSTONE), b(1, 2, 2, C_WHITE), b(3, 2, 2, C_WHITE),
                b(2, 2, 1, C_WHITE), b(2, 2, 3, G_LIGHT_BLUE),
                b(2, 3, 2, C_WHITE),
                b(2, 4, 2, C_RED),
                b(2, 5, 2, C_RED)
        ));

        lista.add(crear("pozo_agua", "Pozo de Agua", 2,
                b(1, 0, 1, Blocks.STONE_BRICKS), b(2, 0, 1, Blocks.STONE_BRICKS), b(3, 0, 1, Blocks.STONE_BRICKS),
                b(1, 0, 2, Blocks.STONE_BRICKS), b(2, 0, 2, G_LIGHT_BLUE), b(3, 0, 2, Blocks.STONE_BRICKS),
                b(1, 0, 3, Blocks.STONE_BRICKS), b(2, 0, 3, Blocks.STONE_BRICKS), b(3, 0, 3, Blocks.STONE_BRICKS),
                b(1, 1, 2, Blocks.OAK_FENCE), b(3, 1, 2, Blocks.OAK_FENCE),
                b(1, 2, 2, Blocks.OAK_FENCE), b(3, 2, 2, Blocks.OAK_FENCE),
                b(1, 3, 1, Blocks.OAK_PLANKS), b(3, 3, 1, Blocks.OAK_PLANKS),
                b(1, 3, 2, Blocks.OAK_PLANKS), b(2, 3, 2, Blocks.OAK_PLANKS), b(3, 3, 2, Blocks.OAK_PLANKS),
                b(1, 3, 3, Blocks.OAK_PLANKS), b(3, 3, 3, Blocks.OAK_PLANKS),
                b(2, 4, 2, Blocks.OAK_PLANKS)
        ));

        lista.add(crear("portal_nether", "Portal del Nether Mini", 2,
                b(0, 0, 2, Blocks.AMETHYST_BLOCK), b(1, 0, 2, Blocks.POLISHED_BLACKSTONE),
                b(2, 0, 2, Blocks.GLOWSTONE),
                b(3, 0, 2, Blocks.POLISHED_BLACKSTONE), b(4, 0, 2, Blocks.AMETHYST_BLOCK),
                b(0, 1, 2, Blocks.POLISHED_BLACKSTONE),
                b(1, 1, 2, G_PURPLE), b(2, 1, 2, G_PURPLE), b(3, 1, 2, G_PURPLE),
                b(4, 1, 2, Blocks.POLISHED_BLACKSTONE),
                b(0, 2, 2, Blocks.POLISHED_BLACKSTONE),
                b(1, 2, 2, G_PURPLE), b(2, 2, 2, G_PURPLE), b(3, 2, 2, G_PURPLE),
                b(4, 2, 2, Blocks.POLISHED_BLACKSTONE),
                b(0, 3, 2, Blocks.AMETHYST_BLOCK),
                b(1, 3, 2, Blocks.POLISHED_BLACKSTONE), b(2, 3, 2, Blocks.POLISHED_BLACKSTONE), b(3, 3, 2, Blocks.POLISHED_BLACKSTONE),
                b(4, 3, 2, Blocks.AMETHYST_BLOCK)
        ));

        lista.add(crear("sombrilla_playa", "Sombrilla de Playa", 2,
                b(2, 0, 2, Blocks.SMOOTH_SANDSTONE), b(1, 0, 2, Blocks.SMOOTH_SANDSTONE), b(3, 0, 2, Blocks.SMOOTH_SANDSTONE),
                b(2, 0, 1, Blocks.SMOOTH_SANDSTONE), b(2, 0, 3, Blocks.SMOOTH_SANDSTONE),
                b(2, 1, 2, Blocks.OAK_FENCE),
                b(2, 2, 2, Blocks.OAK_FENCE),
                b(1, 3, 1, C_WHITE), b(2, 3, 1, C_RED), b(3, 3, 1, C_WHITE),
                b(1, 3, 2, C_RED), b(2, 3, 2, C_WHITE), b(3, 3, 2, C_RED),
                b(1, 3, 3, C_WHITE), b(2, 3, 3, C_RED), b(3, 3, 3, C_WHITE)
        ));

        lista.add(crear("campamento", "Campamento", 2,
                b(2, 0, 2, Blocks.MAGMA_BLOCK),
                b(1, 0, 1, Blocks.COBBLESTONE_WALL), b(2, 0, 1, Blocks.COBBLESTONE_WALL), b(3, 0, 1, Blocks.COBBLESTONE_WALL),
                b(1, 0, 2, Blocks.COBBLESTONE_WALL), b(3, 0, 2, Blocks.COBBLESTONE_WALL),
                b(1, 0, 3, Blocks.COBBLESTONE_WALL), b(2, 0, 3, Blocks.COBBLESTONE_WALL), b(3, 0, 3, Blocks.COBBLESTONE_WALL),
                b(0, 0, 1, Blocks.OAK_PLANKS), b(0, 0, 2, Blocks.OAK_PLANKS), b(0, 0, 3, Blocks.OAK_PLANKS),
                b(4, 0, 1, Blocks.OAK_PLANKS), b(4, 0, 2, Blocks.OAK_PLANKS), b(4, 0, 3, Blocks.OAK_PLANKS),
                b(2, 1, 2, C_ORANGE),
                b(2, 2, 2, Blocks.GLOWSTONE)
        ));

        lista.add(crear("cabeza_creeper", "Cabeza de Creeper", 3,
                b(0, 0, 3, C_LIME), b(1, 0, 3, Blocks.COAL_BLOCK), b(2, 0, 3, C_LIME), b(3, 0, 3, Blocks.COAL_BLOCK), b(4, 0, 3, C_LIME),
                b(0, 1, 3, C_LIME), b(1, 1, 3, Blocks.COAL_BLOCK), b(2, 1, 3, Blocks.COAL_BLOCK), b(3, 1, 3, Blocks.COAL_BLOCK), b(4, 1, 3, C_LIME),
                b(0, 2, 3, C_LIME), b(1, 2, 3, C_LIME), b(2, 2, 3, Blocks.COAL_BLOCK), b(3, 2, 3, C_LIME), b(4, 2, 3, C_LIME),
                b(0, 3, 3, C_LIME), b(1, 3, 3, Blocks.COAL_BLOCK), b(2, 3, 3, C_LIME), b(3, 3, 3, Blocks.COAL_BLOCK), b(4, 3, 3, C_LIME),
                b(0, 4, 3, C_LIME), b(1, 4, 3, C_LIME), b(2, 4, 3, C_LIME), b(3, 4, 3, C_LIME), b(4, 4, 3, C_LIME),
                b(1, 0, 2, C_GREEN), b(2, 0, 2, C_GREEN), b(3, 0, 2, C_GREEN),
                b(2, 1, 2, C_GREEN), b(2, 2, 2, C_GREEN), b(2, 3, 2, C_GREEN)
        ));

        lista.add(crear("abeja_minecraft", "Abeja de Minecraft", 3,
                b(2, 0, 1, Blocks.OAK_FENCE), b(2, 0, 3, Blocks.OAK_FENCE),
                b(1, 1, 3, C_LIGHT_BLUE), b(2, 1, 3, C_YELLOW), b(3, 1, 3, C_LIGHT_BLUE),
                b(1, 1, 2, Blocks.COAL_BLOCK), b(3, 1, 2, Blocks.COAL_BLOCK),
                b(1, 1, 1, C_YELLOW), b(2, 1, 1, C_YELLOW), b(3, 1, 1, C_YELLOW),
                b(1, 2, 3, C_YELLOW), b(2, 2, 3, C_YELLOW), b(3, 2, 3, C_YELLOW),
                b(1, 2, 2, Blocks.COAL_BLOCK), b(2, 2, 2, Blocks.COAL_BLOCK), b(3, 2, 2, Blocks.COAL_BLOCK),
                b(1, 2, 1, C_YELLOW), b(2, 2, 1, C_YELLOW), b(3, 2, 1, C_YELLOW),
                b(0, 3, 2, C_WHITE), b(1, 3, 2, C_WHITE), b(3, 3, 2, C_WHITE), b(4, 3, 2, C_WHITE)
        ));

        lista.add(crear("casa_ladrillo", "Mini Casa de Ladrillo", 3,
                b(1, 0, 3, Blocks.BRICKS), b(2, 0, 3, Blocks.DARK_OAK_PLANKS), b(3, 0, 3, Blocks.BRICKS),
                b(1, 0, 2, Blocks.BRICKS), b(3, 0, 2, Blocks.BRICKS),
                b(1, 0, 1, Blocks.BRICKS), b(2, 0, 1, Blocks.BRICKS), b(3, 0, 1, Blocks.BRICKS),
                b(1, 1, 3, Blocks.BRICKS), b(2, 1, 3, Blocks.DARK_OAK_PLANKS), b(3, 1, 3, Blocks.BRICKS),
                b(1, 1, 2, Blocks.GLASS), b(3, 1, 2, Blocks.GLASS),
                b(1, 1, 1, Blocks.BRICKS), b(2, 1, 1, Blocks.GLASS), b(3, 1, 1, Blocks.BRICKS),
                b(1, 2, 1, Blocks.OAK_PLANKS), b(2, 2, 1, Blocks.OAK_PLANKS), b(3, 2, 1, Blocks.OAK_PLANKS),
                b(1, 2, 2, Blocks.OAK_PLANKS), b(3, 2, 2, Blocks.OAK_PLANKS),
                b(1, 2, 3, Blocks.OAK_PLANKS), b(2, 2, 3, Blocks.OAK_PLANKS), b(3, 2, 3, Blocks.OAK_PLANKS),
                b(2, 3, 1, Blocks.OAK_PLANKS), b(2, 3, 2, Blocks.OAK_PLANKS), b(2, 3, 3, Blocks.OAK_PLANKS),
                b(3, 3, 1, Blocks.STONE_BRICKS), b(3, 4, 1, Blocks.STONE_BRICKS)
        ));

        lista.add(crear("fuente_real", "Fuente Real", 3,
                b(1, 0, 0, Blocks.STONE_BRICKS), b(2, 0, 0, Blocks.STONE_BRICKS), b(3, 0, 0, Blocks.STONE_BRICKS),
                b(1, 0, 4, Blocks.STONE_BRICKS), b(2, 0, 4, Blocks.STONE_BRICKS), b(3, 0, 4, Blocks.STONE_BRICKS),
                b(0, 0, 1, Blocks.STONE_BRICKS), b(0, 0, 2, Blocks.STONE_BRICKS), b(0, 0, 3, Blocks.STONE_BRICKS),
                b(4, 0, 1, Blocks.STONE_BRICKS), b(4, 0, 2, Blocks.STONE_BRICKS), b(4, 0, 3, Blocks.STONE_BRICKS),
                b(1, 0, 1, G_LIGHT_BLUE), b(2, 0, 1, G_LIGHT_BLUE), b(3, 0, 1, G_LIGHT_BLUE),
                b(1, 0, 2, G_LIGHT_BLUE), b(2, 0, 2, Blocks.STONE_BRICKS), b(3, 0, 2, G_LIGHT_BLUE),
                b(1, 0, 3, G_LIGHT_BLUE), b(2, 0, 3, G_LIGHT_BLUE), b(3, 0, 3, G_LIGHT_BLUE),
                b(2, 1, 2, Blocks.STONE_BRICKS),
                b(2, 2, 2, Blocks.SEA_LANTERN),
                b(2, 3, 2, G_LIGHT_BLUE), b(1, 3, 2, G_LIGHT_BLUE), b(3, 3, 2, G_LIGHT_BLUE),
                b(2, 3, 1, G_LIGHT_BLUE), b(2, 3, 3, G_LIGHT_BLUE)
        ));

        lista.add(crear("espada_piedra", "Espada en la Piedra", 3,
                b(1, 0, 1, Blocks.MOSS_BLOCK), b(2, 0, 1, Blocks.STONE_BRICKS), b(3, 0, 1, Blocks.MOSS_BLOCK),
                b(1, 0, 2, Blocks.STONE_BRICKS), b(3, 0, 2, Blocks.STONE_BRICKS),
                b(1, 0, 3, Blocks.MOSS_BLOCK), b(2, 0, 3, Blocks.STONE_BRICKS), b(3, 0, 3, Blocks.MOSS_BLOCK),
                b(1, 1, 1, Blocks.MOSS_BLOCK), b(3, 1, 1, Blocks.MOSS_BLOCK),
                b(1, 1, 2, Blocks.STONE_BRICKS), b(3, 1, 2, Blocks.STONE_BRICKS),
                b(2, 1, 1, Blocks.STONE_BRICKS),
                b(2, 1, 2, Blocks.DIAMOND_BLOCK),
                b(2, 2, 2, Blocks.DIAMOND_BLOCK),
                b(2, 3, 2, Blocks.DIAMOND_BLOCK),
                b(0, 4, 2, Blocks.GOLD_BLOCK), b(1, 4, 2, Blocks.GOLD_BLOCK), b(2, 4, 2, Blocks.GOLD_BLOCK),
                b(3, 4, 2, Blocks.GOLD_BLOCK), b(4, 4, 2, Blocks.GOLD_BLOCK),
                b(2, 5, 2, Blocks.POLISHED_BLACKSTONE)
        ));

        lista.add(crear("corona_imperial", "Corona Imperial", 3,
                b(1, 0, 0, Blocks.GOLD_BLOCK), b(2, 0, 0, Blocks.GOLD_BLOCK), b(3, 0, 0, Blocks.GOLD_BLOCK),
                b(1, 0, 4, Blocks.GOLD_BLOCK), b(2, 0, 4, Blocks.GOLD_BLOCK), b(3, 0, 4, Blocks.GOLD_BLOCK),
                b(0, 0, 1, Blocks.GOLD_BLOCK), b(0, 0, 2, Blocks.GOLD_BLOCK), b(0, 0, 3, Blocks.GOLD_BLOCK),
                b(4, 0, 1, Blocks.GOLD_BLOCK), b(4, 0, 2, Blocks.GOLD_BLOCK), b(4, 0, 3, Blocks.GOLD_BLOCK),
                b(2, 0, 2, W_RED), b(1, 0, 2, W_RED), b(3, 0, 2, W_RED), b(2, 0, 1, W_RED), b(2, 0, 3, W_RED),
                b(2, 1, 4, Blocks.DIAMOND_BLOCK),
                b(0, 1, 2, Blocks.EMERALD_BLOCK), b(4, 1, 2, Blocks.EMERALD_BLOCK),
                b(2, 1, 0, Blocks.REDSTONE_BLOCK),
                b(2, 2, 4, Blocks.GOLD_BLOCK),
                b(0, 2, 2, Blocks.GOLD_BLOCK), b(4, 2, 2, Blocks.GOLD_BLOCK),
                b(2, 2, 0, Blocks.GOLD_BLOCK)
        ));

        lista.add(crear("trofeo_campeon", "Trofeo de Campeón", 3,
                b(1, 0, 1, Blocks.POLISHED_BLACKSTONE), b(3, 0, 1, Blocks.POLISHED_BLACKSTONE),
                b(1, 0, 2, Blocks.POLISHED_BLACKSTONE), b(2, 0, 2, Blocks.POLISHED_BLACKSTONE), b(3, 0, 2, Blocks.POLISHED_BLACKSTONE),
                b(1, 0, 3, Blocks.POLISHED_BLACKSTONE), b(3, 0, 3, Blocks.POLISHED_BLACKSTONE),
                b(2, 1, 2, Blocks.GOLD_BLOCK),
                b(0, 2, 2, Blocks.GOLD_BLOCK), b(1, 2, 2, Blocks.GOLD_BLOCK), b(2, 2, 2, Blocks.GOLD_BLOCK),
                b(3, 2, 2, Blocks.GOLD_BLOCK), b(4, 2, 2, Blocks.GOLD_BLOCK),
                b(0, 3, 2, Blocks.GOLD_BLOCK), b(1, 3, 2, Blocks.GOLD_BLOCK), b(2, 3, 2, Blocks.GLOWSTONE),
                b(3, 3, 2, Blocks.GOLD_BLOCK), b(4, 3, 2, Blocks.GOLD_BLOCK),
                b(2, 3, 1, Blocks.GOLD_BLOCK), b(2, 3, 3, Blocks.DIAMOND_BLOCK),
                b(0, 4, 2, Blocks.GOLD_BLOCK), b(4, 4, 2, Blocks.GOLD_BLOCK)
        ));

        lista.add(crear("castillo_medieval", "Mini Castillo Medieval", 3,
                b(1, 0, 3, Blocks.STONE_BRICKS), b(2, 0, 3, Blocks.COAL_BLOCK), b(3, 0, 3, Blocks.STONE_BRICKS),
                b(1, 0, 2, Blocks.STONE_BRICKS), b(3, 0, 2, Blocks.STONE_BRICKS),
                b(1, 0, 1, Blocks.STONE_BRICKS), b(2, 0, 1, Blocks.STONE_BRICKS), b(3, 0, 1, Blocks.STONE_BRICKS),
                b(1, 1, 3, Blocks.STONE_BRICKS), b(2, 1, 3, Blocks.COAL_BLOCK), b(3, 1, 3, Blocks.STONE_BRICKS),
                b(1, 1, 2, Blocks.STONE_BRICKS), b(3, 1, 2, Blocks.STONE_BRICKS),
                b(1, 1, 1, Blocks.STONE_BRICKS), b(2, 1, 1, Blocks.STONE_BRICKS), b(3, 1, 1, Blocks.STONE_BRICKS),
                b(1, 2, 1, Blocks.STONE_BRICKS), b(2, 2, 1, Blocks.STONE_BRICKS), b(3, 2, 1, Blocks.STONE_BRICKS),
                b(1, 2, 2, Blocks.STONE_BRICKS), b(2, 2, 2, Blocks.STONE_BRICKS), b(3, 2, 2, Blocks.STONE_BRICKS),
                b(1, 2, 3, Blocks.STONE_BRICKS), b(2, 2, 3, Blocks.STONE_BRICKS), b(3, 2, 3, Blocks.STONE_BRICKS),
                b(1, 3, 1, Blocks.STONE_BRICKS), b(3, 3, 1, Blocks.STONE_BRICKS),
                b(1, 3, 3, Blocks.STONE_BRICKS), b(3, 3, 3, Blocks.STONE_BRICKS),
                b(2, 3, 2, Blocks.OAK_FENCE),
                b(2, 4, 2, Blocks.OAK_FENCE), b(3, 4, 2, C_RED)
        ));

        lista.add(crear("corazon_pixel", "Corazón Pixel", 1,
                b(2, 0, 2, C_RED),
                b(1, 1, 2, C_RED), b(2, 1, 2, C_RED), b(3, 1, 2, C_RED),
                b(0, 2, 2, C_RED), b(1, 2, 2, C_RED), b(2, 2, 2, C_RED), b(3, 2, 2, C_RED), b(4, 2, 2, C_RED),
                b(0, 3, 2, C_RED), b(1, 3, 2, C_WHITE), b(3, 3, 2, C_RED), b(4, 3, 2, C_RED)
        ));

        lista.add(crear("pocion_magica", "Poción Mágica", 1,
                b(1, 0, 2, C_MAGENTA), b(2, 0, 2, C_MAGENTA), b(3, 0, 2, C_MAGENTA),
                b(1, 1, 2, Blocks.GLASS), b(2, 1, 2, C_MAGENTA), b(3, 1, 2, Blocks.GLASS),
                b(1, 2, 2, Blocks.GLASS), b(2, 2, 2, C_MAGENTA), b(3, 2, 2, Blocks.GLASS),
                b(2, 3, 2, Blocks.GLASS),
                b(2, 4, 2, Blocks.OAK_PLANKS)
        ));

        lista.add(crear("paleta_sandia", "Paleta de Sandía", 1,
                b(2, 0, 2, Blocks.OAK_FENCE),
                b(1, 1, 2, C_LIME), b(2, 1, 2, C_LIME), b(3, 1, 2, C_LIME),
                b(1, 2, 2, C_WHITE), b(2, 2, 2, C_WHITE), b(3, 2, 2, C_WHITE),
                b(1, 3, 2, C_RED), b(2, 3, 2, Blocks.COAL_BLOCK), b(3, 3, 2, C_RED),
                b(1, 4, 2, Blocks.COAL_BLOCK), b(2, 4, 2, C_RED), b(3, 4, 2, Blocks.COAL_BLOCK),
                b(2, 5, 2, C_RED)
        ));

        lista.add(crear("girasol_voxel", "Girasol Voxel", 1,
                b(2, 0, 2, C_LIME),
                b(1, 1, 2, C_LIME), b(2, 1, 2, C_LIME), b(3, 1, 2, C_LIME),
                b(2, 2, 2, C_LIME),
                b(1, 3, 2, C_YELLOW), b(2, 3, 2, C_YELLOW), b(3, 3, 2, C_YELLOW),
                b(1, 4, 2, C_YELLOW), b(2, 4, 2, C_BROWN), b(3, 4, 2, C_YELLOW),
                b(1, 5, 2, C_YELLOW), b(2, 5, 2, C_YELLOW), b(3, 5, 2, C_YELLOW)
        ));

        lista.add(crear("mini_pinguino", "Mini Pingüino", 1,
                b(1, 0, 2, C_ORANGE), b(3, 0, 2, C_ORANGE),
                b(0, 1, 2, C_BLACK), b(1, 1, 2, C_BLACK), b(2, 1, 2, C_WHITE), b(3, 1, 2, C_BLACK), b(4, 1, 2, C_BLACK),
                b(1, 2, 2, C_BLACK), b(2, 2, 2, C_WHITE), b(3, 2, 2, C_BLACK),
                b(1, 3, 2, C_BLACK), b(2, 3, 2, C_BLACK), b(3, 3, 2, C_BLACK),
                b(2, 3, 3, C_ORANGE)
        ));

        lista.add(crear("pez_payaso", "Pez Payaso", 2,
                b(2, 0, 2, C_ORANGE), b(3, 0, 2, C_ORANGE),
                b(0, 1, 2, C_ORANGE), b(1, 1, 2, C_ORANGE), b(2, 1, 2, C_WHITE), b(3, 1, 2, C_ORANGE), b(4, 1, 2, C_ORANGE),
                b(1, 2, 2, C_ORANGE), b(2, 2, 2, C_WHITE), b(3, 2, 2, C_ORANGE), b(4, 2, 2, C_BLACK),
                b(0, 3, 2, C_ORANGE), b(1, 3, 2, C_ORANGE), b(2, 3, 2, C_WHITE), b(3, 3, 2, C_ORANGE),
                b(2, 4, 2, C_ORANGE)
        ));

        lista.add(crear("auto_deportivo", "Auto Deportivo", 2,
                b(1, 0, 1, Blocks.COAL_BLOCK), b(3, 0, 1, Blocks.COAL_BLOCK),
                b(1, 0, 3, Blocks.COAL_BLOCK), b(3, 0, 3, Blocks.COAL_BLOCK),
                b(1, 1, 4, C_YELLOW), b(2, 1, 4, C_RED), b(3, 1, 4, C_YELLOW),
                b(1, 1, 3, C_RED), b(3, 1, 3, C_RED),
                b(1, 1, 2, C_RED), b(3, 1, 2, C_RED),
                b(1, 1, 1, C_RED), b(3, 1, 1, C_RED),
                b(1, 1, 0, C_RED), b(2, 1, 0, C_RED), b(3, 1, 0, C_RED),
                b(1, 2, 3, G_LIGHT_BLUE), b(2, 2, 3, G_LIGHT_BLUE), b(3, 2, 3, G_LIGHT_BLUE),
                b(1, 2, 0, C_RED), b(2, 2, 0, C_RED), b(3, 2, 0, C_RED)
        ));

        lista.add(crear("reloj_arena", "Reloj de Arena", 2,
                b(1, 0, 2, Blocks.GOLD_BLOCK), b(2, 0, 2, Blocks.GOLD_BLOCK), b(3, 0, 2, Blocks.GOLD_BLOCK),
                b(1, 1, 2, Blocks.GLASS), b(2, 1, 2, C_YELLOW), b(3, 1, 2, Blocks.GLASS),
                b(2, 1, 1, Blocks.GLASS), b(2, 1, 3, Blocks.GLASS),
                b(1, 2, 2, Blocks.GLASS), b(2, 2, 2, Blocks.GOLD_BLOCK), b(3, 2, 2, Blocks.GLASS),
                b(1, 3, 2, Blocks.GLASS), b(2, 3, 2, C_YELLOW), b(3, 3, 2, Blocks.GLASS),
                b(2, 3, 1, Blocks.GLASS), b(2, 3, 3, Blocks.GLASS),
                b(1, 4, 2, Blocks.GOLD_BLOCK), b(2, 4, 2, Blocks.GOLD_BLOCK), b(3, 4, 2, Blocks.GOLD_BLOCK)
        ));

        lista.add(crear("ancla_marina", "Ancla Marina", 2,
                b(1, 0, 2, Blocks.IRON_BLOCK), b(2, 0, 2, Blocks.IRON_BLOCK), b(3, 0, 2, Blocks.IRON_BLOCK),
                b(0, 1, 2, Blocks.IRON_BLOCK), b(1, 1, 2, Blocks.IRON_BLOCK), b(2, 1, 2, Blocks.IRON_BLOCK),
                b(3, 1, 2, Blocks.IRON_BLOCK), b(4, 1, 2, Blocks.IRON_BLOCK),
                b(0, 2, 2, Blocks.IRON_BLOCK), b(2, 2, 2, Blocks.IRON_BLOCK), b(4, 2, 2, Blocks.IRON_BLOCK),
                b(1, 3, 2, Blocks.IRON_BLOCK), b(2, 3, 2, Blocks.IRON_BLOCK), b(3, 3, 2, Blocks.IRON_BLOCK),
                b(2, 4, 2, Blocks.GOLD_BLOCK)
        ));

        lista.add(crear("puesto_limonada", "Puesto de Limonada", 2,
                b(0, 0, 3, Blocks.OAK_PLANKS), b(1, 0, 3, Blocks.OAK_PLANKS), b(2, 0, 3, Blocks.OAK_PLANKS),
                b(3, 0, 3, Blocks.OAK_PLANKS), b(4, 0, 3, Blocks.OAK_PLANKS),
                b(0, 1, 3, Blocks.OAK_FENCE), b(1, 1, 3, C_YELLOW), b(3, 1, 3, C_YELLOW), b(4, 1, 3, Blocks.OAK_FENCE),
                b(0, 2, 3, Blocks.OAK_FENCE), b(4, 2, 3, Blocks.OAK_FENCE),
                b(0, 3, 3, C_YELLOW), b(1, 3, 3, C_WHITE), b(2, 3, 3, C_YELLOW), b(3, 3, 3, C_WHITE), b(4, 3, 3, C_YELLOW),
                b(0, 3, 2, C_YELLOW), b(1, 3, 2, C_WHITE), b(2, 3, 2, C_YELLOW), b(3, 3, 2, C_WHITE), b(4, 3, 2, C_YELLOW)
        ));

        lista.add(crear("cabeza_enderman", "Cabeza de Enderman", 3,
                b(0, 0, 3, Blocks.POLISHED_BLACKSTONE), b(1, 0, 3, Blocks.POLISHED_BLACKSTONE), b(2, 0, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 0, 3, Blocks.POLISHED_BLACKSTONE), b(4, 0, 3, Blocks.POLISHED_BLACKSTONE),
                b(0, 1, 3, Blocks.POLISHED_BLACKSTONE), b(1, 1, 3, Blocks.POLISHED_BLACKSTONE), b(2, 1, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 1, 3, Blocks.POLISHED_BLACKSTONE), b(4, 1, 3, Blocks.POLISHED_BLACKSTONE),
                b(0, 2, 3, C_PURPLE), b(1, 2, 3, C_MAGENTA), b(2, 2, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 2, 3, C_MAGENTA), b(4, 2, 3, C_PURPLE),
                b(0, 3, 3, Blocks.POLISHED_BLACKSTONE), b(1, 3, 3, Blocks.POLISHED_BLACKSTONE), b(2, 3, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 3, 3, Blocks.POLISHED_BLACKSTONE), b(4, 3, 3, Blocks.POLISHED_BLACKSTONE),
                b(0, 4, 3, Blocks.POLISHED_BLACKSTONE), b(1, 4, 3, Blocks.POLISHED_BLACKSTONE), b(2, 4, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 4, 3, Blocks.POLISHED_BLACKSTONE), b(4, 4, 3, Blocks.POLISHED_BLACKSTONE),
                b(0, 0, 2, Blocks.POLISHED_BLACKSTONE), b(4, 0, 2, Blocks.POLISHED_BLACKSTONE),
                b(0, 1, 2, Blocks.POLISHED_BLACKSTONE), b(4, 1, 2, Blocks.POLISHED_BLACKSTONE)
        ));

        lista.add(crear("barco_pirata", "Barco Pirata Mini", 3,
                b(1, 0, 1, Blocks.DARK_OAK_PLANKS), b(2, 0, 1, Blocks.DARK_OAK_PLANKS), b(3, 0, 1, Blocks.DARK_OAK_PLANKS),
                b(1, 0, 2, Blocks.DARK_OAK_PLANKS), b(2, 0, 2, Blocks.OAK_FENCE), b(3, 0, 2, Blocks.DARK_OAK_PLANKS),
                b(1, 0, 3, Blocks.DARK_OAK_PLANKS), b(2, 0, 3, Blocks.DARK_OAK_PLANKS), b(3, 0, 3, Blocks.DARK_OAK_PLANKS),
                b(0, 1, 2, Blocks.DARK_OAK_PLANKS), b(1, 1, 2, Blocks.DARK_OAK_PLANKS), b(3, 1, 2, Blocks.DARK_OAK_PLANKS), b(4, 1, 2, Blocks.DARK_OAK_PLANKS),
                b(1, 1, 1, Blocks.DARK_OAK_PLANKS), b(3, 1, 1, Blocks.DARK_OAK_PLANKS),
                b(1, 1, 3, Blocks.DARK_OAK_PLANKS), b(3, 1, 3, Blocks.DARK_OAK_PLANKS),
                b(2, 1, 2, Blocks.OAK_FENCE),
                b(2, 2, 2, Blocks.OAK_FENCE),
                b(1, 2, 3, C_WHITE), b(2, 2, 3, C_BLACK), b(3, 2, 3, C_WHITE),
                b(1, 3, 3, C_BLACK), b(2, 3, 3, C_BLACK), b(3, 3, 3, C_BLACK),
                b(1, 4, 3, C_WHITE), b(2, 4, 3, C_BLACK), b(3, 4, 3, C_WHITE),
                b(2, 5, 3, C_RED), b(3, 5, 3, C_RED)
        ));

        lista.add(crear("robot_retro", "Robot Retro", 3,
                b(1, 0, 2, Blocks.IRON_BLOCK), b(3, 0, 2, Blocks.IRON_BLOCK),
                b(1, 1, 2, Blocks.IRON_BLOCK), b(3, 1, 2, Blocks.IRON_BLOCK),
                b(0, 2, 2, Blocks.IRON_BLOCK), b(1, 2, 2, C_BLUE), b(2, 2, 2, Blocks.SEA_LANTERN),
                b(3, 2, 2, C_BLUE), b(4, 2, 2, Blocks.IRON_BLOCK),
                b(0, 3, 2, Blocks.IRON_BLOCK), b(1, 3, 2, C_BLUE), b(2, 3, 2, C_BLUE),
                b(3, 3, 2, C_BLUE), b(4, 3, 2, Blocks.IRON_BLOCK),
                b(1, 4, 2, C_YELLOW), b(2, 4, 2, Blocks.IRON_BLOCK), b(3, 4, 2, C_YELLOW),
                b(1, 4, 1, Blocks.IRON_BLOCK), b(2, 4, 1, Blocks.IRON_BLOCK), b(3, 4, 1, Blocks.IRON_BLOCK),
                b(1, 5, 2, Blocks.IRON_BARS), b(2, 5, 2, Blocks.IRON_BARS), b(3, 5, 2, Blocks.IRON_BARS)
        ));

        lista.add(crear("molino_viento", "Molino de Viento", 3,
                b(1, 0, 3, Blocks.STONE_BRICKS), b(2, 0, 3, Blocks.COAL_BLOCK), b(3, 0, 3, Blocks.STONE_BRICKS),
                b(1, 0, 2, Blocks.STONE_BRICKS), b(3, 0, 2, Blocks.STONE_BRICKS),
                b(1, 0, 1, Blocks.STONE_BRICKS), b(2, 0, 1, Blocks.STONE_BRICKS), b(3, 0, 1, Blocks.STONE_BRICKS),
                b(1, 1, 3, Blocks.STONE_BRICKS), b(2, 1, 3, Blocks.COAL_BLOCK), b(3, 1, 3, Blocks.STONE_BRICKS),
                b(1, 1, 2, Blocks.STONE_BRICKS), b(3, 1, 2, Blocks.STONE_BRICKS),
                b(1, 1, 1, Blocks.STONE_BRICKS), b(2, 1, 1, Blocks.STONE_BRICKS), b(3, 1, 1, Blocks.STONE_BRICKS),
                b(1, 2, 2, Blocks.STONE_BRICKS), b(2, 2, 2, Blocks.STONE_BRICKS), b(3, 2, 2, Blocks.STONE_BRICKS),
                b(2, 2, 3, W_WHITE),
                b(2, 3, 2, Blocks.STONE_BRICKS), b(2, 3, 3, Blocks.OAK_PLANKS),
                b(0, 3, 3, W_WHITE), b(1, 3, 3, W_WHITE), b(3, 3, 3, W_WHITE), b(4, 3, 3, W_WHITE),
                b(2, 4, 3, W_WHITE), b(2, 5, 3, W_WHITE)
        ));

        lista.add(crear("arco_torii", "Arco Torii", 3,
                b(1, 0, 1, Blocks.POLISHED_BLACKSTONE), b(1, 0, 2, Blocks.POLISHED_BLACKSTONE), b(1, 0, 3, Blocks.POLISHED_BLACKSTONE),
                b(3, 0, 1, Blocks.POLISHED_BLACKSTONE), b(3, 0, 2, Blocks.POLISHED_BLACKSTONE), b(3, 0, 3, Blocks.POLISHED_BLACKSTONE),
                b(1, 1, 2, C_RED), b(3, 1, 2, C_RED),
                b(1, 2, 2, C_RED), b(3, 2, 2, C_RED),
                b(0, 3, 2, C_RED), b(1, 3, 2, C_RED), b(2, 3, 2, C_RED), b(3, 3, 2, C_RED), b(4, 3, 2, C_RED),
                b(1, 4, 2, C_RED), b(2, 4, 2, Blocks.GOLD_BLOCK), b(3, 4, 2, C_RED),
                b(0, 5, 2, Blocks.POLISHED_BLACKSTONE), b(1, 5, 2, Blocks.POLISHED_BLACKSTONE), b(2, 5, 2, Blocks.POLISHED_BLACKSTONE),
                b(3, 5, 2, Blocks.POLISHED_BLACKSTONE), b(4, 5, 2, Blocks.POLISHED_BLACKSTONE)
        ));

        return List.copyOf(lista);
    }
}
