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
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.block.AbstractTreasureChestBlock;
import mod.gottsch.neoforge.treasure2.core.block.TreasureBlocks;
import mod.gottsch.neoforge.treasure2.core.block.entity.AbstractTreasureChestBlockEntity;
import mod.gottsch.neoforge.treasure2.core.block.entity.ProximityMobSetSpawnerBlockEntity;
import mod.gottsch.neoforge.treasure2.core.block.entity.TreasureBlockEntities;
import mod.gottsch.neoforge.treasure2.core.cache.TreasureChestCache;
import mod.gottsch.neoforge.treasure2.core.cache.data.TreasureChestCacheData;
import mod.gottsch.neoforge.treasure2.core.component.TreasureComponents;
import mod.gottsch.neoforge.treasure2.core.entity.TreasureEntities;
import mod.gottsch.neoforge.treasure2.core.entity.monster.Mimic;
import mod.gottsch.neoforge.treasure2.core.generator.chest.ChestGenerationHelper;
import mod.gottsch.neoforge.treasure2.core.item.KeyItem;
import mod.gottsch.neoforge.treasure2.core.item.KeyRingItem;
import mod.gottsch.neoforge.treasure2.core.item.LockItem;
import mod.gottsch.neoforge.treasure2.core.item.TreasureItems;
import mod.gottsch.neoforge.treasure2.core.lock.LockState;
import mod.gottsch.neoforge.treasure2.core.persistence.TreasureSavedData;
import mod.gottsch.neoforge.treasure2.core.rarity.TreasureRarities;
import mod.gottsch.neoforge.treasure2.core.wishable.TreasureWishableHandlers;
import mod.gottsch.neoforge.treasure2.core.world.feature.TreasureFeatureTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.items.ComponentItemHandler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * In-game tests for the bugs fixed in 5.2.1. Run with {@code ./gradlew runGameTestServer}. They aren't in the jar.
 *
 * @author Mark Gottschling on 12/13/2026
 */
@EventBusSubscriber(modid = Treasure.MODID, bus = EventBusSubscriber.Bus.MOD)
public class TreasureGameTests {

    private static final BlockPos POS = new BlockPos(1, 2, 1);

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        event.register(TreasureGameTests.class);
    }

    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        List<TestFunction> tests = new ArrayList<>();
        tests.add(test("chest_cache_survives_a_reload", TreasureGameTests::cache));
        tests.add(test("hoppers_leave_closed_chests_alone", TreasureGameTests::hoppers));
        tests.add(test("a_used_up_key_is_gone", TreasureGameTests::keyWear));
        tests.add(test("a_mimic_remembers_its_loot", TreasureGameTests::mimicLoot));
        tests.add(test("vanilla_chests_get_treasure", TreasureGameTests::vanillaChests));
        tests.add(test("a_bare_mob_set_spawner_is_harmless", TreasureGameTests::bareSpawner));
        tests.add(test("a_hanging_sign_is_a_hanging_sign", TreasureGameTests::hangingSign));
        tests.add(test("desert_wells_have_rooms", TreasureGameTests::desertWells));
        tests.add(test("keys_do_not_stack_in_chests", TreasureGameTests::stackLimits));
        tests.add(test("keys_do_not_stack_from_wells", TreasureGameTests::wellStackLimits));
        tests.add(test("clovers_grow_at_wells", TreasureGameTests::clovers));
        tests.add(test("treasure_maps_tell_the_truth", TreasureGameTests::treasureMaps));
        tests.add(test("loot_folders_match_their_rarity", TreasureGameTests::lootFolders));
        return tests;
    }

    private static TestFunction test(String name, Consumer<GameTestHelper> test) {
        return new TestFunction("treasure2", "treasure2." + name, "treasure2:test/empty", Rotation.NONE, 400, 0, true, helper -> {
            test.accept(helper);
            helper.succeed();
        });
    }

    private static void cache(GameTestHelper h) {
        TreasureChestCacheData data = new TreasureChestCacheData();
        data.setChestName(id("wood_chest"));
        data.setDimensionName(ResourceLocation.withDefaultNamespace("overworld"));
        data.setCoords(new Coords(123, 45, -678));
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
        HopperBlockEntity hopper = h.getBlockEntity(pos);
        runHopper(h, pos, hopper);
        int taken = hopper.countItem(Items.DIRT);
        hopper.clearContent();
        h.setBlock(pos, before);
        return taken;
    }

    private static int hopperAbove(GameTestHelper h) {
        BlockPos pos = POS.above();
        h.setBlock(pos, Blocks.HOPPER);
        HopperBlockEntity hopper = h.getBlockEntity(pos);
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
        new ComponentItemHandler(ring, TreasureComponents.KEY_RING_INVENTORY.get(), KeyRingItem.INVENTORY_SIZE).setStackInSlot(0, key.copy());
        player.setItemInHand(InteractionHand.MAIN_HAND, ring);
        useOnLockedChest(h, player);
        check(h, new ComponentItemHandler(ring, TreasureComponents.KEY_RING_INVENTORY.get(), KeyRingItem.INVENTORY_SIZE).getStackInSlot(0).isEmpty(),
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
        Mimic mimic = (Mimic) TreasureEntities.WOOD_CHEST_MIMIC_ENTITY_TYPE.get().create(h.getLevel());
        mimic.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/igloo_chest")));
        CompoundTag saved = mimic.saveWithoutId(new CompoundTag());
        Mimic loaded = (Mimic) TreasureEntities.WOOD_CHEST_MIMIC_ENTITY_TYPE.get().create(h.getLevel());
        loaded.load(saved);
        h.assertValueEqual(loaded.saveWithoutId(new CompoundTag()).getString("chestLootTable"), "minecraft:chests/igloo_chest", "loot table");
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
                    ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/" + name)));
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
        ProximityMobSetSpawnerBlockEntity spawner = h.getBlockEntity(POS);
        spawner.saveWithFullMetadata(h.getLevel().registryAccess());
        Coords coords = new Coords(h.absolutePos(POS));
        spawner.execute(h.getLevel(), h.getLevel().getRandom(), coords, coords);
        check(h, h.getBlockState(POS).isAir(), "the spawner is still there");
    }

    private static void hangingSign(GameTestHelper h) {
        h.setBlock(POS, TreasureBlocks.WITHERWOOD_HANGING_SIGN.get());
        check(h, h.getBlockEntity(POS) instanceof HangingSignBlockEntity, "a plain sign");
        BlockEntity sign = h.getBlockEntity(POS);
        check(h, sign.getType() == TreasureBlockEntities.TREASURE_HANGING_SIGN.get(), "wrong block entity type");
    }

    private static void lock(AbstractTreasureChestBlockEntity chest) {
        LockState state = new LockState();
        state.setSlot(((AbstractTreasureChestBlock) chest.getBlockState().getBlock()).getLockLayout().getSlots()[0]);
        state.setLock((LockItem) TreasureItems.WOOD_LOCK.get());
        chest.setLockStates(List.of(state));
    }

    private static void desertWells(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        FlatLevelSource flat = (FlatLevelSource) level.getChunkSource().getGenerator();
        ChunkGenerator generator = new FlatLevelSource(flat.settings().withBiomeAndLayers(
                List.of(new FlatLayerInfo(130, Blocks.STONE)), Optional.empty(), flat.settings().getBiome()));
        Holder.Reference<Structure> well = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
                .getOrThrow(ResourceKey.create(Registries.STRUCTURE, id("well/desert/wishing_well")));
        int wells = 0;
        int chests = 0;
        for (int i = 0; i < 24 && wells < 8; i++) {
            ChunkPos chunk = new ChunkPos(1_000 + i * 32, 1_000);
            StructureStart start = well.value().generate(level.registryAccess(), generator, generator.getBiomeSource(),
                    level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), chunk, 0, level, biome -> true);
            if (!start.isValid()) {
                continue;
            }
            wells++;
            BoundingBox box = start.getBoundingBox();
            ChunkPos.rangeClosed(new ChunkPos(box.minX() >> 4, box.minZ() >> 4), new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4)).forEach(pos -> {
                level.getChunk(pos.x, pos.z);
                start.placeInChunk(level, level.structureManager(), generator, level.getRandom(),
                        new BoundingBox(pos.getMinBlockX(), level.getMinBuildHeight(), pos.getMinBlockZ(), pos.getMaxBlockX(), level.getMaxBuildHeight(), pos.getMaxBlockZ()), pos);
            });
            for (BlockPos pos : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                if (level.getBlockEntity(pos) instanceof AbstractTreasureChestBlockEntity) {
                    chests++;
                }
            }
        }
        Treasure.LOGGER.info("TEST {} desert wells, {} chests", wells, chests);
        check(h, wells > 0 && chests > 0, "no chests in the desert wells");
    }

    private static AbstractTreasureChestBlockEntity placeChest(GameTestHelper h) {
        h.setBlock(POS, TreasureBlocks.WOOD_CHEST.get());
        return h.getBlockEntity(POS);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(Treasure.MODID, name);
    }

    private static void check(GameTestHelper h, boolean ok, String message) {
        h.assertTrue(ok, message);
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
        data.setDimensionName(h.getLevel().dimension().location());
        data.setCoords(Coords.of(pos));
        data.setFeatureType(TreasureFeatureTypes.TERRANEAN.get());
        data.setRarity(rarity);
        TreasureChestCache.cache(data);
        return data;
    }

    /** Tries to add a map. Returns the chest it leads to, having checked the map's name, or null if there's no map. */
    private static TreasureChestCacheData map(GameTestHelper h, net.neoforged.neoforge.items.ItemStackHandler inventory, BlockPos pos) {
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
