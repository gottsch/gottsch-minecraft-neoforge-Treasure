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
package mod.gottsch.neoforge.treasure2.core.attachment;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.attachment.AttachmentHolder;

/**
 * Reads the attachments of chests saved in Minecraft 1.21.1. Back then an attachment could be saved as a bare value or
 * list, such as a chest's loot table, its mimic and the way it faces. Now only compounds are read, so those would be
 * lost, with an error in the log for each one.
 *
 * @author Mark Gottschling on 12/12/2026
 */
public final class LegacyAttachments {
    /** the other thing NeoForge saves in a block entity */
    private static final String PERSISTENT_DATA_TAG = "NeoForgeData";

    private LegacyAttachments() {}

    /**
     * @param input what a block entity is loading from
     * @return the same input, or only what NeoForge reads from it, in the current layout, if it was saved in 1.21.1
     */
    public static ValueInput upgrade(ValueInput input) {
        CompoundTag attachments = input.read(AttachmentHolder.ATTACHMENTS_NBT_KEY, CompoundTag.CODEC).orElse(null);
        if (attachments == null || attachments.values().stream().allMatch(CompoundTag.class::isInstance)) {
            return input;
        }
        CompoundTag upgraded = new CompoundTag();
        attachments.forEach((name, saved) -> upgraded.put(name, saved instanceof CompoundTag ? saved : wrap(saved)));
        CompoundTag tag = new CompoundTag();
        tag.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, upgraded);
        input.read(PERSISTENT_DATA_TAG, CompoundTag.CODEC).ifPresent(data -> tag.put(PERSISTENT_DATA_TAG, data));
        return TagValueInput.create(ProblemReporter.DISCARDING, input.lookup(), tag);
    }

    private static CompoundTag wrap(Tag value) {
        CompoundTag tag = new CompoundTag();
        tag.put(TreasureAttachments.VALUE_TAG, value);
        return tag;
    }
}
