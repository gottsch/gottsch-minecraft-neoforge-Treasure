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
package mod.gottsch.neoforge.treasure2.core.item;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemInstance;
import java.util.function.Consumer;
import net.minecraft.world.item.component.TooltipDisplay;

import mod.gottsch.neoforge.treasure2.core.util.LangUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The crafting "tool" required (but not consumed) by most Treasure2 recipes.
 *
 * @author Mark Gottschling on Jul 29, 2018
 */
public class TreasureToolItem extends Item {

	public TreasureToolItem(Item.Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, tooltip, flag);
		tooltip.accept(Component.translatable(LangUtil.tooltip("treasure_tool")));
	}

	/**
	 * The tool is used, not consumed: it comes back from the recipe as it was.
	 */
	@Override
	public ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
		return new ItemStackTemplate(instance.typeHolder(), 1,
				instance instanceof ItemStack stack ? stack.getComponentsPatch() : DataComponentPatch.EMPTY);
	}

}
