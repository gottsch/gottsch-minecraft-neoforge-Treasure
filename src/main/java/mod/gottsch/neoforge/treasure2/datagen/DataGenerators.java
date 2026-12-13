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
package mod.gottsch.neoforge.treasure2.datagen;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;


/**
 * @author by Mark Gottschling on 10/5/2025
 */
@EventBusSubscriber(modid = Treasure.MODID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        // server data
        event.createProvider(TreasureWorldGenProvider::new);
        event.createProvider(TreasureBlockTagsProvider::new);
        event.createProvider(TreasureItemTagsProvider::new);
        event.createProvider(TreasureEntityTypeTagsProvider::new);
        // TreasureRarityTagsProvider omitted — treasure2:rarities needs DataPackRegistryEvent.NewRegistry + IRarity codec first
        event.createProvider(TreasureLootTableProvider::create);
        event.createProvider(TreasureBiomeTagsProvider::new);
        event.createProvider(Recipes.Runner::new);

        // client assets
        event.createProvider(TreasureBlockStateProvider::new);
        event.createProvider(ItemModelsProvider::new);
        event.createProvider(output -> new LanguageGen(output, "en_us"));
        event.createProvider(output -> new JapaneseLanguageGen(output, "ja_jp"));
    }
}
