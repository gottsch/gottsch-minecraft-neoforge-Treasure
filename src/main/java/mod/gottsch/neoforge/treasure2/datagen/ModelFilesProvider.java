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

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

/**
 * Writes blockstates, item models, and the files in assets/treasure2/items that tell the game which model each item
 * uses. An item without one of those shows as a missing model.
 *
 * @author Mark Gottschling on 12/13/2026
 */
public abstract class ModelFilesProvider implements DataProvider {
    private final Path assets;
    private final Map<String, JsonObject> files = new TreeMap<>();

    protected ModelFilesProvider(PackOutput output) {
        this.assets = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(Treasure.MODID);
    }

    protected abstract void registerModels();

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        registerModels();
        List<CompletableFuture<?>> writes = new ArrayList<>();
        files.forEach((path, json) -> writes.add(DataProvider.saveStable(cache, json, assets.resolve(path + ".json"))));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    protected static Identifier modLoc(String path) {
        return Identifier.fromNamespaceAndPath(Treasure.MODID, path);
    }

    protected static Identifier mcLoc(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    /** an item drawn by another model as it is */
    protected void withExistingParent(String item, Identifier parent, int... tints) {
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent.toString());
        item(item, model, constantTints(tints));
    }

    /** an item drawn from one texture */
    protected void singleTexture(String item, Identifier parent, String key, Identifier texture) {
        JsonObject textures = new JsonObject();
        textures.addProperty(key, texture.toString());
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent.toString());
        model.add("textures", textures);
        item(item, model, new JsonArray());
    }

    /**
     * @param tints colours for the model's faces, by tint index; empty for none
     */
    protected void item(String item, JsonObject model, JsonArray tints) {
        add("models/item/" + item, model);
        JsonObject use = new JsonObject();
        use.addProperty("type", "minecraft:model");
        use.addProperty("model", modLoc("item/" + item).toString());
        if (!tints.isEmpty()) {
            use.add("tints", tints);
        }
        JsonObject definition = new JsonObject();
        definition.add("model", use);
        add("items/" + item, definition);
    }

    /** a block that always looks the same */
    protected void simpleBlock(String block, Identifier blockModel) {
        JsonObject model = new JsonObject();
        model.addProperty("model", blockModel.toString());
        JsonObject variants = new JsonObject();
        variants.add("", model);
        JsonObject state = new JsonObject();
        state.add("variants", variants);
        add("blockstates/" + block, state);
    }

    private static JsonArray constantTints(int... colors) {
        JsonArray tints = new JsonArray();
        for (int color : colors) {
            JsonObject tint = new JsonObject();
            tint.addProperty("type", "minecraft:constant");
            tint.addProperty("value", color);
            tints.add(tint);
        }
        return tints;
    }

    private void add(String path, JsonObject json) {
        if (files.put(path, json) != null) {
            throw new IllegalStateException(path + " is written twice");
        }
    }
}
