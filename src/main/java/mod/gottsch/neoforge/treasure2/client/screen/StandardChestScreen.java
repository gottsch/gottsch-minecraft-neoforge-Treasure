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
package mod.gottsch.neoforge.treasure2.client.screen;

import mod.gottsch.neoforge.treasure2.Treasure;
import mod.gottsch.neoforge.treasure2.core.config.Config;
import mod.gottsch.neoforge.treasure2.core.inventory.StandardChestContainerMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.awt.*;

/**
 *
 * @author Mark Gottschling on Nov 18, 2022
 *
 */
public class StandardChestScreen extends AbstractChestScreen<StandardChestContainerMenu> {
	// the resource locations for the background images of the GUI
	private static final Identifier BG_TEXTURE = Identifier.fromNamespaceAndPath(Treasure.MODID, "textures/gui/screen/wood_chest.png");
	private static final Color CHEST_LIGHT_BROWN = new Color(188, 168, 142);//161, 142, 116);
	private static final Color CHEST_DARK_BROWN = new Color(38, 30, 14);

	/**
	 * 
	 * @param containerMenu
	 * @param inventory
	 * @param name
	 */
	public StandardChestScreen(StandardChestContainerMenu containerMenu, Inventory inventory, Component name) {
		super(containerMenu, inventory, name, DEFAULT_IMAGE_WIDTH, Config.CLIENT.gui.enableCustomChestInventoryGui.get() ? 176 : DEFAULT_CHEST_HEIGHT);
		
		if (Config.CLIENT.gui.enableCustomChestInventoryGui.get()) {
			this.titleLabelY =+8;
			this.inventoryLabelY = this.imageHeight - 102;
			setBgTexture(BG_TEXTURE);
		}
	}
	
    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
    	if (Config.CLIENT.gui.enableCustomChestInventoryGui.get()) {
    		extractCustomLabels(guiGraphics, mouseX, mouseY);
    	}
    	else {
    		// vanilla
    		super.extractLabels(guiGraphics, mouseX, mouseY);
    	}
    }
    
	@Override
	public int getCustomColor() {
		return CHEST_LIGHT_BROWN.getRGB();
	}
	
	@Override
	public int getCustomShadowColor() {
		return CHEST_DARK_BROWN.getRGB();
	}
}
