// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.tag;

import net.minecraft.core.Holder;
import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import org.bukkit.Material;
import net.minecraft.world.item.Item;

public class CraftItemTag extends CraftTag<Item, Material>
{
    public CraftItemTag(final Registry<Item> registry, final TagKey<Item> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(final Material item) {
        final Item minecraft = CraftItemType.bukkitToMinecraft(item);
        return minecraft != null && minecraft.builtInRegistryHolder().is(super.tag);
    }
    
    @Override
    public Set<Material> getValues() {
        return this.getHandle().stream().map(item -> CraftItemType.minecraftToBukkit(item.value())).collect((Collector<? super Object, ?, Set<Material>>)Collectors.toUnmodifiableSet());
    }
}
