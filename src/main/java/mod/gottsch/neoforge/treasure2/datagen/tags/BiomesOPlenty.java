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
 * @author by Mark Gottschling on 8/21/2025
 */
public class BiomesOPlenty {
    public static final String BOP = "biomesoplenty";

    public static final ResourceKey<Biome> ASPEN_GLADE = key("aspen_glade");
    public static final ResourceKey<Biome> AURORAL_GARDEN = key("auroral_garden");
    public static final ResourceKey<Biome> BAYOU = key("bayou");
    public static final ResourceKey<Biome> BOG = key("bog");
    public static final ResourceKey<Biome> CLOVER_PATCH = key("clover_patch");
    public static final ResourceKey<Biome> COLD_DESERT = key("cold_desert");
    public static final ResourceKey<Biome> CONIFEROUS_FOREST = key("coniferous_forest");
    public static final ResourceKey<Biome> CRAG = key("crag");
    public static final ResourceKey<Biome> CRYSTALLINE_CHASM = key("crystalline_chasm");
    public static final ResourceKey<Biome> DEAD_FOREST = key("dead_forest");
    // NOTE dryland is a desert biome
    public static final ResourceKey<Biome> DRYLAND = key("dryland");

    public static final ResourceKey<Biome> DUNE_BEACH = key("dune_beach");
    public static final ResourceKey<Biome> END_WILDS = key("end_wilds");
    public static final ResourceKey<Biome> END_REEF = key("end_reef");
    public static final ResourceKey<Biome> END_CORRUPTION = key("end_corruption");
    public static final ResourceKey<Biome> ERUPTING_INFERNO = key("erupting_inferno");
    public static final ResourceKey<Biome> FIELD = key("field");
    public static final ResourceKey<Biome> FIR_CLEARING = key("fir_clearing");
    public static final ResourceKey<Biome> FLOODPLAIN = key("floodplain");
    public static final ResourceKey<Biome> FORESTED_FIELD = key("forested_field");
    public static final ResourceKey<Biome> FUNGAL_JUNGLE = key("fungal_jungle");
    public static final ResourceKey<Biome> GLOWING_GROTTO = key("glowing_grotto");
    public static final ResourceKey<Biome> GRASSLAND = key("grassland");
    public static final ResourceKey<Biome> GRAVEL_BEACH = key("gravel_beach");
    public static final ResourceKey<Biome> HIGHLAND = key("highland");
    public static final ResourceKey<Biome> HOT_SPRINGS = key("hot_springs");
    public static final ResourceKey<Biome> JACARANDA_GLADE = key("jacaranda_glade");
    public static final ResourceKey<Biome> JADE_CLIFFS = key("jade_cliffs");
    public static final ResourceKey<Biome> LAVENDER_FIELD = key("lavender_field");
    public static final ResourceKey<Biome> LUSH_DESERT = key("lush_desert");
    public static final ResourceKey<Biome> LUSH_SAVANNA = key("lush_savanna");

    public static final ResourceKey<Biome> MAPLE_WOODS = key("maple_woods");
    public static final ResourceKey<Biome> MARSH = key("marsh");
    public static final ResourceKey<Biome> MEDITERRANEAN_FOREST = key("mediterranean_forest");
    public static final ResourceKey<Biome> MOOR = key("moor");
    public static final ResourceKey<Biome> MUSKEG = key("muskeg");
    public static final ResourceKey<Biome> MYSTIC_GROVE = key("mystic_grove");
    public static final ResourceKey<Biome> OLD_GROWTH_DEAD_FOREST = key("old_growth_dead_forest");
    public static final ResourceKey<Biome> OLD_GROWTH_WOODLAND = key("old_growth_woodland");
    public static final ResourceKey<Biome> OMINOUS_WOODS = key("ominous_woods");
    public static final ResourceKey<Biome> ORCHARD = key("orchard");
    public static final ResourceKey<Biome> ORIGIN_VALLEY = key("origin_valley");
    public static final ResourceKey<Biome> OVERGROWN_GREENS = key("overgrown_greens");
    public static final ResourceKey<Biome> PASTURE = key("pasture");
    public static final ResourceKey<Biome> PRAIRIE = key("prairie");
    public static final ResourceKey<Biome> PUMPKIN_PATCH = key("pumpkin_patch");

    public static final ResourceKey<Biome> RAINFOREST = key("rainforest");
    public static final ResourceKey<Biome> REDWOOD_FOREST = key("redwood_forest");
    public static final ResourceKey<Biome> ROCKY_RAINFOREST = key("rocky_rainforest");
    public static final ResourceKey<Biome> ROCKY_SHRUBLAND = key("rocky_shrubland");
    public static final ResourceKey<Biome> SCRUBLAND = key("scrubland");
    public static final ResourceKey<Biome> SEASONAL_FOREST = key("seasonal_forest");
    public static final ResourceKey<Biome> SHRUBLAND = key("shrubland");
    public static final ResourceKey<Biome> SNOWBLOSSOM_GROVE = key("snowblossom_grove");
    public static final ResourceKey<Biome> SNOWY_CONIFEROUS_FOREST = key("snowy_coniferous_forest");
    public static final ResourceKey<Biome> SNOWY_FIR_CLEARING = key("snowy_fir_clearing");
    public static final ResourceKey<Biome> SNOWY_MAPLE_WOODS = key("snowy_maple_woods");
    public static final ResourceKey<Biome> SPIDER_NEST = key("spider_nest");
    public static final ResourceKey<Biome> TROPICS = key("tropics");
    public static final ResourceKey<Biome> TUNDRA = key("tundra");
    public static final ResourceKey<Biome> UNDERGROWTH = key("undergrowth");
    public static final ResourceKey<Biome> VISCERAL_HEAP = key("visceral_heap");
    public static final ResourceKey<Biome> VOLCANO = key("volcano");
    public static final ResourceKey<Biome> VOLCANIC_PLAINS = key("volcanic_plains");
    public static final ResourceKey<Biome> WASTELAND = key("wasteland");
    public static final ResourceKey<Biome> WASTELAND_STEPPE = key("wasteland_steppe");
    public static final ResourceKey<Biome> WETLAND = key("wetland");
    public static final ResourceKey<Biome> WINTRY_ORIGIN_VALLEY = key("wintry_origin_valley");
    public static final ResourceKey<Biome> WITHERED_ABYSS = key("withered_abyss");
    public static final ResourceKey<Biome> WOODLAND = key("woodland");

    private static ResourceKey<Biome> key(String path) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(BOP, path));
    }
}
