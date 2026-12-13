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
package mod.gottsch.neoforge.treasure2.core.block.entity;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import mod.gottsch.neo.gottschcore.block.entity.AbstractProximityBlockEntity;
import mod.gottsch.neo.gottschcore.random.RandomHelper;
import mod.gottsch.neo.gottschcore.random.WeightedCollection;
import mod.gottsch.neo.gottschcore.size.IntegerRange;
import mod.gottsch.neo.gottschcore.spatial.Coords;
import mod.gottsch.neo.gottschcore.spatial.ICoords;
import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.mobset.MobSetDataRegistry;
import mod.gottsch.neoforge.treasure2.core.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class ProximityMobSetSpawnerBlockEntity extends AbstractProximityBlockEntity {
    public static final String MOBSET_NAME = "mobSetName";
    public static final String MOBSET_NAMES = "mobSetNames";
    public static final String MIN_MOBS = "minMobs";
    public static final String MAX_MOBS = "maxMobs";

    private static final Identifier DEFAULT_MOB = ModUtil.asLocation("minecraft:zombie");

    private Identifier mobSetName;
    private List<Identifier> mobSetNames;
    private IntegerRange mobSizeRange = new IntegerRange(1, 1);

    /**
     * @param pos
     * @param state
     */
    public ProximityMobSetSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(TreasureBlockEntities.PROXIMITY_MOBSET_SPAWNER_ENTITY_TYPE.get(), pos, state);
    }

    public ProximityMobSetSpawnerBlockEntity(BlockPos pos, BlockState state, double proximity) {
        super(TreasureBlockEntities.PROXIMITY_MOBSET_SPAWNER_ENTITY_TYPE.get(), pos, state, proximity);
    }

    @Override
    public void loadAdditional(ValueInput tag) {
        super.loadAdditional(tag);

        try {
            tag.getString(MOBSET_NAME)
                    .filter(str -> !str.isEmpty())
                    .map(ModUtil::asLocation)
                    .ifPresent(this::setMobSetName);

            tag.listOrEmpty(MOBSET_NAMES, Codec.STRING).stream()
                    .filter(str -> !str.isEmpty())
                    .map(ModUtil::asLocation)
                    .forEach(this.getMobSetNames()::add);

            int min = tag.getIntOr(MIN_MOBS, 1);
            int max = tag.getIntOr(MAX_MOBS, 1);
            this.mobSizeRange = new IntegerRange(min, max);

        } catch (Exception e) {
            Treasure.LOGGER.error("error reading ProximityMobSetSpawnerBlockEntity properties from tag:", e);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        try {
            if (getMobSetName() != null) {
                tag.putString(MOBSET_NAME, getMobSetName().toString());
            }
            if (getMobSetNames() != null && !getMobSetNames().isEmpty()) {
                ValueOutput.TypedOutputList<String> list = tag.list(MOBSET_NAMES, Codec.STRING);
                getMobSetNames().forEach(name -> list.add(name.toString()));
            }
            tag.putInt(MIN_MOBS, this.getMobSizeRange().getMin());
            tag.putInt(MAX_MOBS, this.getMobSizeRange().getMax());

        } catch (Exception e) {
            Treasure.LOGGER.error("error saving ProximityMobSetSpawnerBlockEntity properties to tag:", e);
            throw e;
        }
    }

    private void defaultMobSpawnerSettings() {
        setMobSetName(Identifier.fromNamespaceAndPath("minecraft", "small_zombie_group"));
        this.setMobSizeRange(new IntegerRange(1, 1));
        this.setProximity(5.0);
    }

    /**
     *
     */
    public void tickServer() {
        if (!this.level.isClientSide()) {
            boolean isTriggered = false;
            double proximitySq = this.getProximity() * this.getProximity();
            if (proximitySq < 1.0) {
                proximitySq = 1.0;
            }

            Iterator<? extends Player> players = this.getLevel().players().iterator();

            while (players.hasNext()) {
                Player player = players.next();
                double distanceSq = player.distanceToSqr((double) this.getBlockPos().getX(), (double) this.getBlockPos().getY(), (double) this.getBlockPos().getZ());
                if (!isTriggered && !this.isDead() && distanceSq < proximitySq) {
                    Treasure.LOGGER.debug("proximity @ -> {} was met.", (new Coords(this.getBlockPos())).toShortString());
                    isTriggered = true;
                    Treasure.LOGGER.debug("proximity pos -> {}", this.getBlockPos());
                    this.execute(this.level, this.level.getRandom(), new Coords(this.getBlockPos()), new Coords(player.blockPosition()));
                }

                if (this.isDead()) {
                    break;
                }
            }
        }
    }

    @Override
    public void execute(Level world, RandomSource random, ICoords blockCoords, ICoords playerCoords) {
        if (world.isClientSide()) {
            return;
        }

        ServerLevel level = (ServerLevel) world;
        int numberOfMobs = RandomHelper.randomInt(random, this.getMobSizeRange().getMin(), this.getMobSizeRange().getMax());

        MobSetDataRegistry.get(getMobSetName()).ifPresent(data -> {
            WeightedCollection<Integer, Identifier> collection = new WeightedCollection<>();
            data.getMobs().forEach(weightedMob -> collection.add(weightedMob.weight(), weightedMob.id()));

            // for the number of mobs
            for (int i = 0; i < numberOfMobs; i++) {
                Identifier mobName = Optional.ofNullable(collection.next()).orElse(DEFAULT_MOB);

                BuiltInRegistries.ENTITY_TYPE.getOptional(mobName).ifPresentOrElse(entityType -> {
                            Entity mob = entityType.create(level, EntitySpawnReason.SPAWNER);
                            if (mob instanceof Mob) {
                                EventHooks.finalizeMobSpawn((Mob) mob, level, level.getCurrentDifficultyAt(getBlockPos()), EntitySpawnReason.EVENT, null);
                            }
                            ModUtil.SpawnEntityHelper.spawn(level, random, entityType, mob, blockCoords);
                        },
                        () -> {
                            Treasure.LOGGER.debug("unable to get entityType -> {}", mobName);
                            collection.remove(mobName);
                        });
            }
        });
        this.selfDestruct();
    }

    private void selfDestruct() {
        Treasure.LOGGER.debug("self-destructing @ {}", this.getBlockPos());
        this.setDead(true);
        this.getLevel().setBlock(this.getBlockPos(), Blocks.AIR.defaultBlockState(), 3);
        this.getLevel().removeBlockEntity(this.getBlockPos());
    }

    public Identifier getMobSetName() {
        return mobSetName;
    }

    public void setMobSetName(Identifier mobSetName) {
        this.mobSetName = mobSetName;
    }

    public List<Identifier> getMobSetNames() {
        return mobSetNames != null ? mobSetNames : (mobSetNames = new ArrayList<>());
    }

    public void setMobSetNames(List<Identifier> mobSetNames) {
        this.mobSetNames = mobSetNames;
    }

    public IntegerRange getMobSizeRange() {
        return mobSizeRange;
    }

    public void setMobSizeRange(IntegerRange mobSizeRange) {
        this.mobSizeRange = mobSizeRange;
    }
}
