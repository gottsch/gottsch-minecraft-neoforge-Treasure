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
package mod.gottsch.neoforge.treasure2.core.material;

import mod.gottsch.neoforge.treasure2.Treasure;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

import java.util.Map;

/**
 * Armor materials. The layers a material draws are in {@code assets/treasure2/equipment/<name>.json}.
 *
 * @author Mark Gottschling
 */
public class TreasureArmorMaterials {
    /**
     * Eye patch: a vanity helmet. Its look is in {@code assets/treasure2/equipment/eye_patch.json}.
     */
    public static final ArmorMaterial EYE_PATCH = new ArmorMaterial(
            5,
            Map.of(
                    ArmorType.BOOTS, 1,
                    ArmorType.LEGGINGS, 2,
                    ArmorType.CHESTPLATE, 3,
                    ArmorType.HELMET, 1),
            15,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            ItemTags.REPAIRS_IRON_ARMOR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(Treasure.MODID, "eye_patch")));
}
