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

import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.minecraft.world.item.ItemInstance;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;

/**
 * A sword with an optional power attack. There is no vanilla sword class to extend any more: what
 * makes an item a sword is set on its properties by {@code Item.Properties.sword()}.
 *
 * @author Mark Gottschling May 8, 2023
 */
public class Sword extends Item implements IWeapon {
	private float criticalChance;
	private float criticalDamage;

	public Sword(ToolMaterial tier, float damageModifier, float speedModifier, Item.Properties properties) {
		this(tier, damageModifier, speedModifier, 0f, 0f, properties);
	}

	public Sword(ToolMaterial tier, float damageModifier, float speedModifier, float criticalChance, float criticalDamage, Item.Properties properties) {
		super(properties.sword(tier, damageModifier, speedModifier));
		this.criticalChance = criticalChance;
		this.criticalDamage = criticalDamage;
	}

	@Override
	public Component getName(ItemStack itemStack) {
		if (isUnique()) {
			return Component.translatable(this.getDescriptionId()).withStyle(ChatFormatting.YELLOW);
		} else {
			return Component.translatable(this.getDescriptionId());
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		appendStats(stack, context.level(), tooltip, flag);
		appendHoverExtras(stack, context.level(), tooltip, flag);
	}

	/**
	 * Sweeping now goes by the {@code minecraft:swords} item tag, which Treasure2's weapons aren't in.
	 */
	@Override
	public boolean canPerformAction(ItemInstance stack, ItemAbility itemAbility) {
		return itemAbility == ItemAbilities.SWORD_SWEEP || super.canPerformAction(stack, itemAbility);
	}

	public float getCriticalChance() {
		return criticalChance;
	}

	public void setCriticalChance(float criticalChance) {
		this.criticalChance = criticalChance;
	}

	public float getCriticalDamage() {
		return criticalDamage;
	}

	public void setCriticalDamage(float criticalDamage) {
		this.criticalDamage = criticalDamage;
	}
}
