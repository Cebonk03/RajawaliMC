/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.tag;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.tag.CraftTag;

public class CraftBlockTag
extends CraftTag<Block, Material> {
    private static transient /* synthetic */ String PSWtAEThQU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBlockTag(Registry<Block> registry, TagKey<Block> tag) {
        super(registry, tag);
    }

    @Override
    public boolean isTagged(Material item) {
        Block block = CraftBlockType.bukkitToMinecraft(item);
        if (block == null) {
            return false;
        }
        return block.builtInRegistryHolder().is(this.tag);
    }

    @Override
    public Set<Material> getValues() {
        return this.getHandle().stream().map(block -> CraftBlockType.minecraftToBukkit((Block)block.value())).collect(Collectors.toUnmodifiableSet());
    }
}

