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
package mod.gottsch.neoforge.treasure2.test;

import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.block.TreasureBlocks;
import mod.gottsch.neoforge.treasure2.core.block.entity.AbstractTreasureChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.cache.TreasureChestCache;
import mod.gottsch.neoforge.treasure2.core.cache.data.TreasureChestCacheData;
import mod.gottsch.neoforge.treasure2.core.generator.chest.ChestGenerationHelper;
import mod.gottsch.neoforge.treasure2.core.item.LockItem;
import mod.gottsch.neoforge.treasure2.core.item.TreasureItems;
import mod.gottsch.neoforge.treasure2.core.lock.LockState;
import mod.gottsch.neoforge.treasure2.core.persistence.TreasureSavedData;
import mod.gottsch.neoforge.treasure2.core.rarity.TreasureRarities;
import mod.gottsch.neoforge.treasure2.core.registry.LootTableRegistry;
import mod.gottsch.neoforge.treasure2.core.world.feature.TreasureFeatureTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Chests, loot, mobs and structures in a real server. Run with {@code ./gradlew runGameTestServer}.
 *
 * @author Mark Gottschling on 12/12/2026
 */
@EventBusSubscriber(modid = Treasure.MODID)
public final class TreasureGameTests {

    private static final BlockPos POS = new BlockPos(0, 1, 0);
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("chest_survives_a_reload", TreasureGameTests::reload);
        TESTS.put("chest_from_1_21_1", TreasureGameTests::oldChest);
        TESTS.put("locked_chest_is_closed", TreasureGameTests::locked);
        TESTS.put("chest_cache_survives_a_reload", TreasureGameTests::cache);
        TESTS.put("every_loot_table_rolls", TreasureGameTests::lootTables);
        TESTS.put("every_template_loads", TreasureGameTests::templates);
        TESTS.put("every_structure_places", TreasureGameTests::structures);
        TESTS.put("every_mob_survives_a_reload", TreasureGameTests::mobs);
    }

    private TreasureGameTests() {}

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry -> TESTS.forEach((name, test) -> registry.register(id(name), helper -> {
            test.accept(helper);
            helper.succeed();
        })));
    }

    @SubscribeEvent
    public static void onRegisterTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id("default"));
        TESTS.keySet().forEach(name -> event.registerTest(id(name), new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id(name)),
                new TestData<>(environment, Identifier.withDefaultNamespace("empty"), 20, 5, true, Rotation.NONE, false, 1, 1, true, 4))));
    }

    // -------------------------------------------------------------------------
    // Chests
    // -------------------------------------------------------------------------

    private static void reload(GameTestHelper h) {
        AbstractTreasureChestBlockEntity chest = placeChest(h);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 5);
        chest.itemHandler.setStackInSlot(0, sword.copy());
        chest.itemHandler.setStackInSlot(3, new ItemStack(Items.DIRT, 12));
        chest.setFacing(Direction.EAST);
        chest.setSealed(true);
        chest.setLootTable(id("chests/test"));
        chest.setMimic(id("wood_chest_mimic"));
        chest.setCustomName("Bob");
        lock(chest);

        AbstractTreasureChestBlockEntity loaded = load(h, chest.saveWithFullMetadata(h.getLevel().registryAccess()));
        check(h, loaded.isLocked(), "the lock was lost");
        h.assertValueEqual(loaded.getFacing(), Direction.EAST, "facing");
        check(h, loaded.isSealed(), "the seal was lost");
        h.assertValueEqual(loaded.getLootTable(), id("chests/test"), "loot table");
        h.assertValueEqual(loaded.getMimic(), id("wood_chest_mimic"), "mimic");
        h.assertValueEqual(loaded.getName().getString(), "Bob", "name");
        loaded.setLockStates(List.of());
        check(h, ItemStack.matches(sword, loaded.itemHandler.getStackInSlot(0)), "the sword changed");
        check(h, ItemStack.matches(new ItemStack(Items.DIRT, 12), loaded.itemHandler.getStackInSlot(3)), "the dirt changed");
        // the client must not be told which chests are mimics
        check(h, !chest.getUpdateTag(h.getLevel().registryAccess()).toString().contains("mimic"), "the client was sent the mimic");
    }

    /** The layout 1.21.1 saved, where an attachment could be a bare value and items had their old components. */
    private static void oldChest(GameTestHelper h) {
        String sword = "{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'\"Old\"',"
                + "'minecraft:enchantments':{levels:{'minecraft:sharpness':4}}}";
        AbstractTreasureChestBlockEntity loaded = load(h, parse("{id:'treasure2:wood_chest_block_entity',x:0,y:1,z:0,"
                + "inventory:{Size:27,Items:[" + sword + ",Slot:2},{id:'minecraft:dirt',count:7,Slot:5}]},"
                + "'neoforge:attachments':{'treasure2:facing':'west','treasure2:loot_table':'treasure2:chests/test',"
                + "'treasure2:mimic':'treasure2:wood_chest_mimic','treasure2:sealed':{sealed:1b},"
                + "'treasure2:inventory':[{slot:2,item:" + sword + "}},{slot:5,item:{id:'minecraft:dirt',count:7}}]}}"));
        h.assertValueEqual(loaded.getFacing(), Direction.WEST, "facing");
        h.assertValueEqual(loaded.getLootTable(), id("chests/test"), "loot table");
        h.assertValueEqual(loaded.getMimic(), id("wood_chest_mimic"), "mimic");
        check(h, loaded.isSealed(), "the seal was lost");
        oldSword(h, loaded.itemHandler.getStackInSlot(2));
        h.assertValueEqual(loaded.itemHandler.getStackInSlot(5).getCount(), 7, "dirt");
        ItemStack attached = loaded.getInventory().allItemsCopyStream().toList().get(2);
        oldSword(h, attached);
    }

    private static void oldSword(GameTestHelper h, ItemStack sword) {
        check(h, sword.is(Items.DIAMOND_SWORD), "the sword was lost");
        h.assertValueEqual(sword.getHoverName().getString(), "Old", "name");
        h.assertValueEqual(sword.get(DataComponents.ENCHANTMENTS).getLevel(
                h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS)), 4, "sharpness");
    }

    private static void locked(GameTestHelper h) {
        AbstractTreasureChestBlockEntity chest = placeChest(h);
        ItemResource dirt = ItemResource.of(Items.DIRT);
        move(h, chest, dirt, 5, 5);
        lock(chest);
        check(h, chest.itemHandler.getStackInSlot(0).isEmpty(), "a locked chest should look empty");
        move(h, chest, dirt, 5, 0);
        chest.setLockStates(List.of());
        h.assertValueEqual(chest.itemHandler.getStackInSlot(0).getCount(), 5, "dirt");
        try (Transaction transaction = Transaction.openRoot()) {
            h.assertValueEqual(chest.getInventoryHandler().extract(dirt, 3, transaction), 3, "taken out");
            transaction.commit();
        }
        h.assertValueEqual(chest.itemHandler.getStackInSlot(0).getCount(), 2, "dirt left");
    }

    private static void move(GameTestHelper h, AbstractTreasureChestBlockEntity chest, ItemResource item, int count, int expected) {
        try (Transaction transaction = Transaction.openRoot()) {
            h.assertValueEqual(chest.getInventoryHandler().insert(item, count, transaction), expected, "put in");
            transaction.commit();
        }
    }

    private static void cache(GameTestHelper h) {
        TreasureChestCacheData data = new TreasureChestCacheData();
        data.setChestName(id("wood_chest"));
        data.setDimensionName(Identifier.withDefaultNamespace("overworld"));
        data.setCoords(mod.gottsch.neo.gottschcore.spatial.Coords.of(new BlockPos(123, 45, -678)));
        data.setFeatureType(TreasureFeatureTypes.TERRANEAN.get());
        data.setRarity(TreasureRarities.EPIC.get());
        data.setDiscovered(true);
        TreasureChestCache.cache(data);
        CompoundTag saved = new TreasureSavedData().save(new CompoundTag(), h.getLevel().registryAccess());
        TreasureSavedData.load(saved, h.getLevel().registryAccess());
        check(h, TreasureChestCache.getCache().stream().anyMatch(chest -> chest != data && chest.isDiscovered()
                && chest.getCoords().toPos().equals(new BlockPos(123, 45, -678)) && id("wood_chest").equals(chest.getChestName()) && chest.getRarity() == TreasureRarities.EPIC.get()), "the chest was forgotten");
    }

    // -------------------------------------------------------------------------
    // Data
    // -------------------------------------------------------------------------

    private static void lootTables(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        List<String> empty = new ArrayList<>();
        int rolled = 0;
        for (Identifier table : LootTableRegistry.getAllLootTableLocations(level.getServer())) {
            if (!table.getNamespace().equals(Treasure.MODID) || table.getPath().startsWith("blocks/")) {
                continue;
            }
            rolled++;
            LootTable loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, table));
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
            boolean any = false;
            for (int i = 0; i < 40; i++) {
                any |= !loot.getRandomItems(params).isEmpty();
            }
            if (!any) {
                empty.add(table.getPath());
            }
        }
        Treasure.LOGGER.info("TEST rolled {} loot tables; nothing from {}", rolled, empty);
        check(h, rolled > 50, "only found " + rolled + " loot tables");
    }

    private static void templates(GameTestHelper h) {
        int count = 0;
        for (Identifier name : h.getLevel().getStructureManager().listTemplates().filter(n -> n.getNamespace().equals(Treasure.MODID)).toList()) {
            StructureTemplate template = h.getLevel().getStructureManager().get(name).orElseThrow();
            check(h, template.getSize().getX() * template.getSize().getY() * template.getSize().getZ() > 0, name + " is empty");
            count++;
        }
        Treasure.LOGGER.info("TEST loaded {} templates", count);
        check(h, count > 150, "only found " + count + " templates");
    }

    /** Places every structure a few times, then fills the chests that came with them. */
    private static void structures(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        List<String> failed = new ArrayList<>();
        int x = 20_000;
        // the test world has only four layers of ground, and a dungeon reaches far below the surface
        FlatLevelSource flat = (FlatLevelSource) level.getChunkSource().getGenerator();
        ChunkGenerator generator = new FlatLevelSource(flat.settings().withBiomeAndLayers(
                List.of(new FlatLayerInfo(130, Blocks.STONE)), Optional.empty(), flat.settings().getBiome()));
        for (Holder.Reference<Structure> structure : level.registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
                .filter(s -> s.key().identifier().getNamespace().equals(Treasure.MODID)).toList()) {
            int placed = 0;
            int blocks = 0;
            int chests = 0;
            int filled = 0;
            for (int attempt = 0; attempt < 24 && placed < 8; attempt++) {
                x += 512;
                StructureStart start = place(level, structure, new ChunkPos(x >> 4, 1_000), generator);
                if (start == null) {
                    continue;
                }
                placed++;
                BoundingBox box = bounds(start);
                for (BlockPos pos : BlockPos.betweenClosed(box.minX(), Math.max(box.minY(), level.getMinY()), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                    if (!level.getBlockState(pos).isAir()) {
                        blocks++;
                    }
                    BlockEntity entity = level.getBlockEntity(pos);
                    if (entity instanceof AbstractTreasureChestBlockEntity chest) {
                        chests++;
                        chest.setLockStates(List.of());
                        if (chest.getGenerationContext() != null && chest.isSealed()
                                && ChestGenerationHelper.fillChest(level, level.getRandom(), chest, chest.getGenerationContext().getLootRarity(), h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL))
                                && chest.getFullInventoryContents().nonEmptyItems().iterator().hasNext()) {
                            filled++;
                        }
                    }
                }
            }
            String name = structure.key().identifier().getPath();
            Treasure.LOGGER.info("TEST {}: placed {}, {} blocks, {} chests, {} filled", name, placed, blocks, chests, filled);
            if (placed == 0 || blocks == 0 || filled < chests) {
                failed.add(name);
            }
        }
        check(h, failed.isEmpty(), "problems with " + failed);
    }

    private static StructureStart place(ServerLevel level, Holder.Reference<Structure> structure, ChunkPos chunk, ChunkGenerator generator) {
        StructureStart start = structure.value().generate(structure, level.dimension(), level.registryAccess(), generator, generator.getBiomeSource(),
                level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
        if (!start.isValid()) {
            return null;
        }
        BoundingBox box = bounds(start);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).toList();
        chunks.forEach(c -> level.getChunk(c.x(), c.z()));
        chunks.forEach(c -> start.placeInChunk(level, level.structureManager(), generator, level.getRandom(),
                new BoundingBox(c.getMinBlockX(), level.getMinY(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxY() + 1, c.getMaxBlockZ()), c));
        return start;
    }

    private static BoundingBox bounds(StructureStart start) {
        return BoundingBox.encapsulatingBoxes(start.getPieces().stream().map(StructurePiece::getBoundingBox).toList()).orElseThrow();
    }

    private static void mobs(GameTestHelper h) {
        int count = 0;
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (!EntityType.getKey(type).getNamespace().equals(Treasure.MODID)) {
                continue;
            }
            Entity mob = type.create(h.getLevel(), EntitySpawnReason.COMMAND);
            check(h, mob != null, EntityType.getKey(type) + " can't be made");
            TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
            check(h, mob.save(output), EntityType.getKey(type) + " can't be saved");
            Entity loaded = EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), output.buildResult()),
                    h.getLevel(), EntitySpawnReason.LOAD).orElse(null);
            check(h, loaded != null && loaded.getType() == type, EntityType.getKey(type) + " can't be loaded");
            count++;
        }
        h.assertValueEqual(count, 12, "kinds of mob");
    }

    // -------------------------------------------------------------------------

    private static AbstractTreasureChestBlockEntity placeChest(GameTestHelper h) {
        h.setBlock(POS, TreasureBlocks.WOOD_CHEST.get());
        return h.getBlockEntity(POS, AbstractTreasureChestBlockEntity.class);
    }

    private static void lock(AbstractTreasureChestBlockEntity chest) {
        LockState state = new LockState();
        state.setSlot(((mod.gottsch.neoforge.treasure2.core.block.AbstractTreasureChestBlock) chest.getBlockState().getBlock()).getLockLayout().getSlots()[0]);
        state.setLock((LockItem) TreasureItems.WOOD_LOCK.get());
        chest.setLockStates(List.of(state));
    }

    private static AbstractTreasureChestBlockEntity load(GameTestHelper h, CompoundTag tag) {
        return (AbstractTreasureChestBlockEntity) BlockEntity.loadStatic(h.absolutePos(POS), TreasureBlocks.WOOD_CHEST.get().defaultBlockState(), tag,
                h.getLevel().registryAccess());
    }

    private static CompoundTag parse(String snbt) {
        try {
            return TagParser.parseCompoundFully(snbt);
        } catch (Exception e) {
            throw new IllegalArgumentException(snbt, e);
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Treasure.MODID, path);
    }

    private static void check(GameTestHelper h, boolean ok, String message) {
        h.assertTrue(ok, message);
    }
}
