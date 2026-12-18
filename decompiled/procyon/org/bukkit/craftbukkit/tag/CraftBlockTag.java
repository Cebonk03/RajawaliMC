// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.tag;

import net.minecraft.core.Holder;
import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import org.bukkit.craftbukkit.block.CraftBlockType;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import org.bukkit.Material;
import net.minecraft.world.level.block.Block;

public class CraftBlockTag extends CraftTag<Block, Material>
{
    public CraftBlockTag(final Registry<Block> registry, final TagKey<Block> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(final Material item) {
        final Block block = CraftBlockType.bukkitToMinecraft(item);
        return block != null && block.builtInRegistryHolder().is(super.tag);
    }
    
    @Override
    public Set<Material> getValues() {
        return this.getHandle().stream().map(block -> CraftBlockType.minecraftToBukkit(block.value())).collect((Collector<? super Object, ?, Set<Material>>)Collectors.toUnmodifiableSet());
    }
}
