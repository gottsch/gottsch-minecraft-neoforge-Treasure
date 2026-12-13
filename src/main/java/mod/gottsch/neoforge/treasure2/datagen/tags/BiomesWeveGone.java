/*
 * This file is part of Treasure2.
 * Copyright (c) 2025 Mark Gottschling (gottsch)
 *
 * Treasure2 is free software: you can redistribute it and/or modify
 * it under the terms of the Open Software Licence 3.0.
 *
 * Treasure2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * Open Software Licence 3.0 for more details.
 *
 * You should have received a copy of the Open Software Licence
 * along with Treasure2. If not, see <https://www.tldrlegal.com/license/open-software-licence-3-0>.
 */
package mod.gottsch.neoforge.treasure2.datagen.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

/**
 * @author by Mark Gottschling on 8/17/2025
 */
public class BiomesWeveGone {
    public static final String BWG = "biomeswevegone";

    public static final ResourceKey<Biome> OVERWORLD = key("overworld");
    public static final ResourceKey<Biome> ALLIUM_SHRUBLAND = key("allium_shrubland");
    public static final ResourceKey<Biome> AMARANTH_GRASSLAND = key("amaranth_grassland");
    public static final ResourceKey<Biome> ARAUCARIA_SAVANNA = key("araucaria_savanna");
    public static final ResourceKey<Biome> ASPEN_BOREAL = key("aspen_boreal");
    public static final ResourceKey<Biome> ATACAMA_OUTBACK = key("atacama_outback");
    public static final ResourceKey<Biome> BAOBAB_SAVANNA = key("baobab_savanna");
    public static final ResourceKey<Biome> BASALT_BARRERA = key("basalt_barrera");
    public static final ResourceKey<Biome> BAYOU = key("bayou");
    public static final ResourceKey<Biome> BLACK_FOREST = key("black_forest");
    public static final ResourceKey<Biome> CANADIAN_SHIELD = key("canadian_shield");
    public static final ResourceKey<Biome> CIKA_WOODS = key("cika_woods");
    public static final ResourceKey<Biome> COCONINO_MEADOW = key("coconino_meadow");
    public static final ResourceKey<Biome> CONIFEROUS_FOREST = key("coniferous_forest");
    public static final ResourceKey<Biome> CRAG_GARDENS = key("crag_gardens");
    public static final ResourceKey<Biome> CRIMSON_TUNDRA = key("crimson_tundra");
    public static final ResourceKey<Biome> CYPRESS_SWAMPLANDS = key("cyress_swamplands");
    public static final ResourceKey<Biome> CYPRESS_WETLANDS = key("cypress_wetlands");
    public static final ResourceKey<Biome> DACITE_RIDGES = key("dacite_ridges");
    public static final ResourceKey<Biome> DACITE_SHORE = key("dacite_shore");
    public static final ResourceKey<Biome> DEAD_SEA = key("dead_sea");
    public static final ResourceKey<Biome> EBONY_WOODS = key("ebony_woods");
    public static final ResourceKey<Biome> ENCHANTED_TANGLE = key("enchanted_tangle");
    public static final ResourceKey<Biome> ERODED_BOREALIS = key("eroded_borealis");
    public static final ResourceKey<Biome> FIRECRACKER_CHAPARRAL = key("firecracker_chaparral");
    public static final ResourceKey<Biome> FORGOTTON_FOREST = key("forgotton_forest");
    public static final ResourceKey<Biome> FRAGMENT_JUNGLE = key("fragment_jungle");
    public static final ResourceKey<Biome> FROSTED_CONIFEROUS_FOREST = key("frosted_coniferous_forest");
    public static final ResourceKey<Biome> FROSTED_TAIGA = key("frosted_taiga");
    public static final ResourceKey<Biome> HOWLING_PEAKS = key("howling_peaks");
    public static final ResourceKey<Biome> IRONWOOD_GOUR = key("ironwood_gour");
    public static final ResourceKey<Biome> JACARANDA_JUNGLE = key("jacaranda_jungle");
    public static final ResourceKey<Biome> LUSH_STACKS = key("lush_stacks");
    public static final ResourceKey<Biome> MAPLE_TAIGA = key("maple_taiga");
    public static final ResourceKey<Biome> MOJAVE_DESERT = key("mojave_desert");
    public static final ResourceKey<Biome> ORCHARD = key("orchard");
    public static final ResourceKey<Biome> OVERGROWTH_WOODLANDS = key("overgrowth_woodlands");
    public static final ResourceKey<Biome> PALE_BOG = key("pale_bog");
    public static final ResourceKey<Biome> PRAIRIE = key("prairie");
    public static final ResourceKey<Biome> PUMPKIN_VALLEY = key("pumpkin_valley");
    public static final ResourceKey<Biome> RAINBOW_BEACH = key("rainbow_beach");
    public static final ResourceKey<Biome> RED_ROCK_PEAKS = key("red_rock_peaks");
    public static final ResourceKey<Biome> RED_ROCK_VALLEY = key("red_rock_valley");
    public static final ResourceKey<Biome> REDWOOD_THICKET = key("redwood_thicket");
    public static final ResourceKey<Biome> ROSE_FIELDS = key("rose_fields");
    public static final ResourceKey<Biome> RUGGED_BADLANDS = key("rugged_badlands");
    public static final ResourceKey<Biome> SAKURA_GROVE = key("sakura_grove");
    public static final ResourceKey<Biome> SHATTERED_GLACIER = key("shattered_glacier");
    public static final ResourceKey<Biome> SIERRA_BADLANDS = key("sierra_badlands");
    public static final ResourceKey<Biome> SKYRISE_VALE = key("skyrise_vale");
    public static final ResourceKey<Biome> TEMPERATE_GROVE = key("temperate_grove");
    public static final ResourceKey<Biome> TROPICAL_RAINFOREST = key("tropical_rainforest");
    public static final ResourceKey<Biome> WEEPING_WITCH_FOREST = key("weeping_witch_forest");
    public static final ResourceKey<Biome> WHITE_MANGROVE_MARSHES = key("white_mangrove_marshes");
    public static final ResourceKey<Biome> WINDSWEPT_DESERT = key("windswept_desert");
    public static final ResourceKey<Biome> ZELKOVA_FOREST = key("zelkova_forest");

    private static ResourceKey<Biome> key(String path) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(BWG, path));
    }
}
