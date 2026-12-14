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

import mod.gottsch.neo.gottschcore.spatial.Coords;
import mod.gottsch.neoforge.treasure2.core.block.entity.ProximityMobSetSpawnerBlockEntity;
import mod.gottsch.neoforge.treasure2.core.block.entity.TreasureBlockEntities;
import mod.gottsch.neoforge.treasure2.core.component.TreasureComponents;
import mod.gottsch.neoforge.treasure2.core.entity.TreasureEntities;
import mod.gottsch.neoforge.treasure2.core.entity.monster.Mimic;
import mod.gottsch.neoforge.treasure2.core.inventory.ItemInventory;
import mod.gottsch.neoforge.treasure2.core.item.KeyItem;
import mod.gottsch.neoforge.treasure2.core.item.KeyRingItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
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
import mod.gottsch.neoforge.treasure2.core.wishable.TreasureWishableHandlers;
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
import net.minecraft.world.level.block.Block;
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
        TESTS.put("hoppers_leave_closed_chests_alone", TreasureGameTests::hoppers);
        TESTS.put("a_used_up_key_is_gone", TreasureGameTests::keyWear);
        TESTS.put("a_mimic_remembers_its_loot", TreasureGameTests::mimicLoot);
        TESTS.put("vanilla_chests_get_treasure", TreasureGameTests::vanillaChests);
        TESTS.put("a_bare_mob_set_spawner_is_harmless", TreasureGameTests::bareSpawner);
        TESTS.put("a_hanging_sign_is_a_hanging_sign", TreasureGameTests::hangingSign);
        TESTS.put("keys_do_not_stack_in_chests", TreasureGameTests::stackLimits);
        TESTS.put("keys_do_not_stack_from_wells", TreasureGameTests::wellStackLimits);
        TESTS.put("chests_are_drawn_once", TreasureGameTests::chestModels);
        TESTS.put("clovers_grow_at_wells", TreasureGameTests::clovers);
        TESTS.put("treasure_maps_tell_the_truth", TreasureGameTests::treasureMaps);
        TESTS.put("loot_folders_match_their_rarity", TreasureGameTests::lootFolders);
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
        check(h, TreasureChestCache.getCache().stream().anyMatch(chest -> chest.getFeatureType() == TreasureFeatureTypes.TERRANEAN.get()), "the feature type was forgotten");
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
            if (placed == 0 || blocks == 0 || filled < chests || (name.startsWith("well/desert") && chests == 0)) {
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

    // -------------------------------------------------------------------------
    // Fixed in 5.2.1
    // -------------------------------------------------------------------------

    private static void hoppers(GameTestHelper h) {
        AbstractTreasureChestBlockEntity chest = placeChest(h);
        chest.itemHandler.setStackInSlot(0, new ItemStack(Items.DIRT, 5));
        lock(chest);
        h.assertValueEqual(hopperBelow(h), 0, "taken from a locked chest");
        h.assertValueEqual(hopperAbove(h), 0, "put in a locked chest");
        chest.setLockStates(List.of());
        chest.setSealed(true);
        h.assertValueEqual(hopperBelow(h), 0, "taken from a sealed chest");
        h.assertValueEqual(hopperAbove(h), 0, "put in a sealed chest");
        chest.setSealed(false);
        chest.setMimic(id("wood_chest_mimic"));
        h.assertValueEqual(hopperAbove(h), 0, "put in a mimic");
        h.setBlock(POS, Blocks.AIR);
        chest = placeChest(h);
        chest.itemHandler.setStackInSlot(0, new ItemStack(Items.DIRT, 5));
        check(h, hopperBelow(h) > 0, "a hopper can't empty an open chest");
        check(h, hopperAbove(h) > 0, "a hopper can't fill an open chest");
    }

    private static int hopperBelow(GameTestHelper h) {
        BlockPos pos = POS.below();
        BlockState before = h.getBlockState(pos);
        h.setBlock(pos, Blocks.HOPPER);
        HopperBlockEntity hopper = h.getBlockEntity(pos, HopperBlockEntity.class);
        runHopper(h, pos, hopper);
        int taken = hopper.countItem(Items.DIRT);
        hopper.clearContent();
        h.setBlock(pos, before);
        return taken;
    }

    private static int hopperAbove(GameTestHelper h) {
        BlockPos pos = POS.above();
        h.setBlock(pos, Blocks.HOPPER);
        HopperBlockEntity hopper = h.getBlockEntity(pos, HopperBlockEntity.class);
        hopper.setItem(0, new ItemStack(Items.STONE, 10));
        runHopper(h, pos, hopper);
        int left = hopper.countItem(Items.STONE);
        hopper.clearContent();
        h.setBlock(pos, Blocks.AIR);
        return 10 - left;
    }

    private static void runHopper(GameTestHelper h, BlockPos pos, HopperBlockEntity hopper) {
        for (int tick = 0; tick < 30; tick++) {
            HopperBlockEntity.pushItemsTick(h.getLevel(), h.absolutePos(pos), h.getBlockState(pos), hopper);
        }
    }

    private static void keyWear(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack key = new ItemStack(TreasureItems.WOOD_KEY.get());
        key.setDamageValue(key.getMaxDamage() - 1);

        player.setItemInHand(InteractionHand.MAIN_HAND, key.copy());
        useOnLockedChest(h, player);
        check(h, player.getMainHandItem().isEmpty(), "a used-up key is still in the hand");

        ItemStack ring = new ItemStack(TreasureItems.KEY_RING.get());
        new ItemInventory(ring, TreasureComponents.KEY_RING_INVENTORY.get(), KeyRingItem.INVENTORY_SIZE).setStackInSlot(0, key.copy());
        player.setItemInHand(InteractionHand.MAIN_HAND, ring);
        useOnLockedChest(h, player);
        check(h, new ItemInventory(ring, TreasureComponents.KEY_RING_INVENTORY.get(), KeyRingItem.INVENTORY_SIZE).getStackInSlot(0).isEmpty(),
                "a used-up key is still on the ring");

        // opening a lock doesn't cost a new key, though a key can break at random
        boolean kept = false;
        for (int i = 0; i < 50 && !kept; i++) {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TreasureItems.WOOD_KEY.get()));
            useOnLockedChest(h, player);
            kept = player.getMainHandItem().getDamageValue() == 1;
        }
        check(h, kept, "a new key never lasts");
    }

    private static void useOnLockedChest(GameTestHelper h, Player player) {
        lock(placeChest(h));
        BlockPos pos = h.absolutePos(POS);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false)));
    }

    private static void mimicLoot(GameTestHelper h) {
        Mimic mimic = (Mimic) TreasureEntities.WOOD_CHEST_MIMIC_ENTITY_TYPE.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
        mimic.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/igloo_chest")));
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        mimic.saveWithoutId(saved);
        Mimic loaded = (Mimic) TreasureEntities.WOOD_CHEST_MIMIC_ENTITY_TYPE.get().create(h.getLevel(), EntitySpawnReason.COMMAND);
        loaded.load(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), saved.buildResult()));
        TagValueOutput again = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, h.getLevel().registryAccess());
        loaded.saveWithoutId(again);
        h.assertValueEqual(again.buildResult().getStringOr("chestLootTable", ""), "minecraft:chests/igloo_chest", "loot table");
    }

    private static void vanillaChests(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        List<String> without = new ArrayList<>();
        for (String name : List.of("desert_pyramid", "igloo_chest", "jungle_temple", "shipwreck_treasure", "underwater_ruin_big",
                "bastion_treasure", "stronghold_library", "stronghold_crossing", "end_city_treasure", "woodland_mansion", "bastion_bridge",
                "bastion_other", "buried_treasure", "nether_bridge", "pillager_outpost", "simple_dungeon", "underwater_ruin_small",
                "abandoned_mineshaft", "village/village_armorer", "village/village_butcher", "village/village_cartographer",
                "village/village_desert_house", "village/village_fisher", "village/village_fletcher", "village/village_mason",
                "village/village_plains_house", "village/village_savanna_house", "village/village_shepherd", "village/village_snowy_house",
                "village/village_taiga_house", "village/village_tannery", "village/village_toolsmith", "village/village_weaponsmith")) {
            LootTable table = level.getServer().reloadableRegistries().getLootTable(
                    ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/" + name)));
            check(h, table != LootTable.EMPTY, "no loot table " + name);
            LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
            int treasure = 0;
            for (int i = 0; i < 400; i++) {
                if (table.getRandomItems(params).stream().anyMatch(stack ->
                        BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(Treasure.MODID))) {
                    treasure++;
                }
            }
            Treasure.LOGGER.info("TEST {}: {} of 400 chests had treasure", name, treasure);
            if (treasure == 0) {
                without.add(name);
            }
        }
        check(h, without.isEmpty(), "no treasure in " + without);
    }

    private static void bareSpawner(GameTestHelper h) {
        h.setBlock(POS, TreasureBlocks.PROXIMITY_MOBSET_SPAWNER.get());
        ProximityMobSetSpawnerBlockEntity spawner = h.getBlockEntity(POS, ProximityMobSetSpawnerBlockEntity.class);
        spawner.saveWithFullMetadata(h.getLevel().registryAccess());
        Coords coords = new Coords(h.absolutePos(POS));
        spawner.execute(h.getLevel(), h.getLevel().getRandom(), coords, coords);
        check(h, h.getBlockState(POS).isAir(), "the spawner is still there");
    }

    private static void hangingSign(GameTestHelper h) {
        h.setBlock(POS, TreasureBlocks.WITHERWOOD_HANGING_SIGN.get());
        HangingSignBlockEntity sign = h.getBlockEntity(POS, HangingSignBlockEntity.class);
        check(h, sign.getType() == TreasureBlockEntities.TREASURE_HANGING_SIGN.get(), "wrong block entity type");
    }

    private static void stackLimits(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        java.util.Set<String> tooBig = new java.util.TreeSet<>();
        int keys = 0;
        for (var rarity : List.of(TreasureRarities.COMMON.get(), TreasureRarities.UNCOMMON.get(), TreasureRarities.SCARCE.get(),
                TreasureRarities.RARE.get(), TreasureRarities.EPIC.get(), TreasureRarities.LEGENDARY.get(), TreasureRarities.MYTHICAL.get())) {
            for (int i = 0; i < 150; i++) {
                h.setBlock(POS, Blocks.AIR);
                AbstractTreasureChestBlockEntity chest = placeChest(h);
                ChestGenerationHelper.fillChest(level, level.getRandom(), chest, rarity, player);
                for (int slot = 0; slot < chest.itemHandler.getSlots(); slot++) {
                    ItemStack stack = chest.itemHandler.getStackInSlot(slot);
                    if (stack.getItem() instanceof KeyItem) {
                        keys++;
                    }
                    if (stack.getCount() > stack.getMaxStackSize()) {
                        tooBig.add(stack.toString());
                    }
                }
            }
        }
        // nothing is lost, only split
        List<ItemStack> pieces = new ArrayList<>();
        ChestGenerationHelper.splitToStackLimit(new ItemStack(TreasureItems.WOOD_KEY.get(), 3), pieces::add);
        Treasure.LOGGER.info("TEST {} keys in chests; over the limit: {}", keys, tooBig);
        check(h, keys > 0, "no keys in any chest");
        check(h, tooBig.isEmpty(), "over the stack limit: " + tooBig);
        check(h, pieces.size() == 3 && pieces.stream().allMatch(piece -> piece.getCount() == 1), "keys went missing");
    }

    /** A well drops the loot stack it picked, so a stack of two keys has to come up as two keys. */
    private static void wellStackLimits(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos pos = h.absolutePos(POS);
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(pos).inflate(3);
        java.util.Set<String> tooBig = new java.util.TreeSet<>();
        int keys = 0;
        for (int i = 0; i < 40; i++) {
            ItemEntity coins = new ItemEntity(level, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                    new ItemStack(TreasureItems.COPPER_COIN.get(), 64));
            TreasureWishableHandlers.DEFAULT_WISHABLE_HANDLER.doWishable(coins);
            for (ItemEntity drop : level.getEntitiesOfClass(ItemEntity.class, area)) {
                ItemStack stack = drop.getItem();
                if (stack.getItem() instanceof KeyItem) {
                    keys += stack.getCount();
                }
                if (stack.getCount() > stack.getMaxStackSize()) {
                    tooBig.add(stack.toString());
                }
                drop.discard();
            }
        }
        Treasure.LOGGER.info("TEST {} keys from wells; over the limit: {}", keys, tooBig);
        check(h, keys > 0, "no keys from any well");
        check(h, tooBig.isEmpty(), "over the stack limit: " + tooBig);
    }

    /**
     * The chest renderer draws the whole chest, and Minecraft draws the block's own model as well. So the model in the
     * world may only name the break particles, or the chest is drawn twice.
     */
    private static void chestModels(GameTestHelper h) {
        java.util.Set<String> drawnTwice = new java.util.TreeSet<>();
        int chests = 0;
        for (Block block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            if (!(block instanceof mod.gottsch.neoforge.treasure2.core.block.AbstractTreasureChestBlock)) {
                continue;
            }
            chests++;
            String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
            var models = java.util.regex.Pattern.compile("treasure2:(block/\\w+)").matcher(asset("blockstates/" + name));
            check(h, models.find(), "no model for " + name);
            do {
                String model = asset("models/" + models.group(1));
                check(h, model.contains("\"particle\""), "no particles for " + name);
                if (model.contains("\"elements\"") || model.contains("\"parent\"")) {
                    drawnTwice.add(name);
                }
            } while (models.find());
        }
        Treasure.LOGGER.info("TEST {} chests, drawn twice: {}", chests, drawnTwice);
        check(h, chests > 0 && drawnTwice.isEmpty(), "drawn twice: " + drawnTwice);
    }

    private static String asset(String path) {
        try (var in = Treasure.class.getResourceAsStream("/assets/treasure2/" + path + ".json")) {
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** Each flower around a wishing well has a small chance of being a clover (cloverProbability, 5%). */
    private static void clovers(GameTestHelper h) {
        h.setBlock(POS, Blocks.GRASS_BLOCK);
        BlockPos pos = h.absolutePos(POS.above());
        var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings().setRandom(h.getLevel().getRandom());
        var marker = new net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo(pos, Blocks.END_ROD.defaultBlockState(), null);
        var processor = new mod.gottsch.neoforge.treasure2.core.structure.templatesystem.WellFlowerProcessor();
        int clovers = 0;
        for (int i = 0; i < 2000; i++) {
            var plant = processor.processBlock(h.getLevel(), pos, pos, marker, marker, settings);
            check(h, plant != null, "nothing grew");
            if (plant.state().is(TreasureBlocks.CLOVER.get())) {
                clovers++;
            }
        }
        Treasure.LOGGER.info("TEST {} clovers in 2000 flowers", clovers);
        check(h, clovers > 50 && clovers < 160, clovers + " clovers in 2000 flowers");

        // and around real wells, on the test world's own grass
        ServerLevel level = h.getLevel();
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        Holder.Reference<Structure> well = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id("well/wishing_well")));
        int wells = 0;
        int flowers = 0;
        int grown = 0;
        for (int i = 0; i < 40; i++) {
            StructureStart start = place(level, well, new ChunkPos(2_000 + i * 8, 2_000), generator);
            if (start == null) {
                continue;
            }
            wells++;
            BoundingBox box = bounds(start);
            for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY() - 1, box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                Block block = level.getBlockState(p).getBlock();
                if (block == TreasureBlocks.CLOVER.get()) {
                    grown++;
                } else if (mod.gottsch.neoforge.treasure2.core.structure.templatesystem.WellFlowerProcessor.FLOWERS.contains(block) || mod.gottsch.neoforge.treasure2.core.structure.templatesystem.WellFlowerProcessor.TALL_PLANTS.contains(block)) {
                    flowers++;
                }
            }
        }
        Treasure.LOGGER.info("TEST {} wells with {} flowers and {} clovers", wells, flowers, grown);
        check(h, grown > 0, "no clovers around " + wells + " wells");
    }

    /** A map leads to a chest of a better rarity when there is one, and its name is always that chest's rarity. */
    private static void treasureMaps(GameTestHelper h) {
        var inventory = placeChest(h).itemHandler;
        BlockPos sourcePos = h.absolutePos(POS);
        List<TreasureChestCacheData> before = TreasureChestCache.getCache();
        try {
            var rarities = List.of(TreasureRarities.COMMON.get(), TreasureRarities.UNCOMMON.get(), TreasureRarities.SCARCE.get(),
                    TreasureRarities.RARE.get(), TreasureRarities.EPIC.get(), TreasureRarities.LEGENDARY.get(), TreasureRarities.MYTHICAL.get());
            int maps = 0;
            for (int i = 0; i < 300; i++) {
                TreasureChestCache.clear();
                rarities.forEach(rarity -> cacheChest(h, new BlockPos(1000 + rarities.indexOf(rarity) * 100, 64, 1000), rarity));
                TreasureChestCacheData source = cacheChest(h, sourcePos, TreasureRarities.COMMON.get());
                TreasureChestCacheData target = map(h, inventory, sourcePos);
                if (target == null) {
                    continue;
                }
                maps++;
                int rarity = rarities.indexOf(target.getRarity());
                check(h, rarity >= 1 && rarity <= 3, "a map in a Common chest led to " + target.getRarity().getName());
                check(h, source.isDiscovered(), "the chest that held the map isn't marked as found");
                check(h, TreasureChestCache.getCache().stream().filter(TreasureChestCacheData::isDiscovered).count() == 1, "another chest is marked as found");
            }
            Treasure.LOGGER.info("TEST {} maps from 300 chests", maps);
            check(h, maps > 25, "only " + maps + " maps");

            // no chest of a suitable rarity: any other chest will do, but the name has to say what it is
            int others = 0;
            for (int i = 0; i < 100; i++) {
                TreasureChestCache.clear();
                cacheChest(h, sourcePos, TreasureRarities.COMMON.get());
                cacheChest(h, new BlockPos(1000, 64, 1000), TreasureRarities.MYTHICAL.get());
                others += map(h, inventory, sourcePos) != null ? 1 : 0;
            }
            check(h, others > 5, "only " + others + " maps to the one chest there is");

            // a map never leads to the chest it's in
            for (int i = 0; i < 100; i++) {
                TreasureChestCache.clear();
                cacheChest(h, sourcePos, TreasureRarities.UNCOMMON.get());
                check(h, map(h, inventory, sourcePos) == null, "a map to its own chest");
            }
        } finally {
            TreasureChestCache.clear();
            before.forEach(TreasureChestCache::cache);
        }
    }

    private static TreasureChestCacheData cacheChest(GameTestHelper h, BlockPos pos, mod.gottsch.neoforge.treasure2.core.rarity.IRarity rarity) {
        TreasureChestCacheData data = new TreasureChestCacheData();
        data.setChestName(id("wood_chest"));
        data.setDimensionName(h.getLevel().dimension().identifier());
        data.setCoords(Coords.of(pos));
        data.setFeatureType(TreasureFeatureTypes.TERRANEAN.get());
        data.setRarity(rarity);
        TreasureChestCache.cache(data);
        return data;
    }

    /** Tries to add a map. Returns the chest it leads to, having checked the map's name, or null if there's no map. */
    private static TreasureChestCacheData map(GameTestHelper h, mod.gottsch.neoforge.treasure2.core.inventory.TreasureInventory inventory, BlockPos pos) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
        }
        ChestGenerationHelper.addTreasureMap(h.getLevel(), h.getLevel().getRandom(), inventory, Coords.of(pos), TreasureRarities.COMMON.get());
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                TreasureChestCacheData target = TreasureChestCache.getCache().stream().filter(TreasureChestCacheData::isCharted).findFirst().orElseThrow();
                String rarity = target.getRarity().getName();
                String wanted = rarity.substring(0, 1).toUpperCase(java.util.Locale.ROOT) + rarity.substring(1) + " Treasure Map";
                check(h, stack.getHoverName().getString().equals(wanted), "a map to a " + rarity + " chest is called " + stack.getHoverName().getString());
                return target;
            }
        }
        return null;
    }

    /** Every folder of loot tables belongs to the rarity it is named after. */
    private static void lootFolders(GameTestHelper h) {
        java.util.Set<String> wrong = new java.util.TreeSet<>();
        var associations = mod.gottsch.neoforge.treasure2.core.registry.RarityLootTableAssociationRegistry.getAssociations();
        associations.forEach(association -> {
            String path = association.lootTableId().getPath();
            if (!path.substring(path.lastIndexOf('/') + 1).equals(association.rarityId().getPath())) {
                wrong.add(path + " is " + association.rarityId());
            }
        });
        Treasure.LOGGER.info("TEST {} loot folders, wrong: {}", associations.size(), wrong);
        check(h, !associations.isEmpty() && wrong.isEmpty(), "wrong rarity: " + wrong);
    }
}
