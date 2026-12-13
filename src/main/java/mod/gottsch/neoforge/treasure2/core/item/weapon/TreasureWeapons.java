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
package mod.gottsch.neoforge.treasure2.core.item.weapon;

import mod.gottsch.neoforge.treasure2.core.tag.TreasureTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.neoforge.common.Tags;

/**
 * The materials of Treasure2's weapons. What repairs a weapon is an item tag. The named weapons can't be repaired:
 * their tag is empty, unless a data pack fills it.
 *
 * @author Mark Gottschling May 24, 2023
 */
public class TreasureWeapons {
	public static final float HAMMER_BASE_DAMAGE = 8.0f;
	public static final float HAMMER_BASE_SPEED = -3.6f;

	public static final float AXE_BASE_DAMAGE = 6.0f;
	public static final float AXE_BASE_SPEED = -3.1f;

	// tiers
	public static final ToolMaterial COPPER = new ToolMaterial(BlockTags.INCORRECT_FOR_STONE_TOOL, 200, 5.0F, 1.0F, 10, ItemTags.COPPER_TOOL_MATERIALS);
	public static final ToolMaterial STEEL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 600, 6.5F, 2.5F, 15, ItemTags.IRON_TOOL_MATERIALS);
	public static final ToolMaterial BONE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 200, 6.25F, 2.0F, 16, Tags.Items.BONES);
	public static final ToolMaterial SHADOW = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1600, 9.0F, 4.0F, 15, ItemTags.NETHERITE_TOOL_MATERIALS);

	// special tiers
	public static final ToolMaterial SKULL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1800, 9.0F, 4.0F, 15, TreasureTags.Items.REPAIRS_SKULL_WEAPONS);
	public static final ToolMaterial RARE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1700, 9.5F, 3.0F, 18, TreasureTags.Items.REPAIRS_NAMED_WEAPONS);
	public static final ToolMaterial EPIC = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 1800, 9.5F, 4.5F, 18, TreasureTags.Items.REPAIRS_NAMED_WEAPONS);
	public static final ToolMaterial LEGENDARY = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 2200, 10.0F, 5.0F, 20, TreasureTags.Items.REPAIRS_NAMED_WEAPONS);
	public static final ToolMaterial MYTHICAL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 2400, 11.0F, 6.0F, 22, TreasureTags.Items.REPAIRS_NAMED_WEAPONS);
}
