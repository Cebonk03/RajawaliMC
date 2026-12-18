// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.tag;

import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import net.minecraft.core.Holder;
import java.util.Set;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;

public class CraftEntityTag extends CraftTag<EntityType<?>, org.bukkit.entity.EntityType>
{
    public CraftEntityTag(final Registry<EntityType<?>> registry, final TagKey<EntityType<?>> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(final org.bukkit.entity.EntityType entity) {
        return CraftEntityType.bukkitToMinecraft(entity).is(super.tag);
    }
    
    @Override
    public Set<org.bukkit.entity.EntityType> getValues() {
        return this.getHandle().stream().map((Function<? super Holder<Object>, ?>)Holder::value).map((Function<? super Object, ?>)CraftEntityType::minecraftToBukkit).collect((Collector<? super Object, ?, Set<org.bukkit.entity.EntityType>>)Collectors.toUnmodifiableSet());
    }
}
