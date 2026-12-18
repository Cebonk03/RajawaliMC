// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.tag;

import org.bukkit.Keyed;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import java.util.function.Function;
import java.util.Set;
import org.bukkit.craftbukkit.damage.CraftDamageType;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.world.damagesource.DamageType;

public class CraftDamageTag extends CraftTag<DamageType, org.bukkit.damage.DamageType>
{
    public CraftDamageTag(final Registry<DamageType> registry, final TagKey<DamageType> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(final org.bukkit.damage.DamageType type) {
        return CraftDamageType.bukkitToMinecraftHolder(type).is(super.tag);
    }
    
    @Override
    public Set<org.bukkit.damage.DamageType> getValues() {
        return this.getHandle().stream().map((Function<? super Holder<Object>, ?>)CraftDamageType::minecraftHolderToBukkit).collect((Collector<? super Object, ?, Set<org.bukkit.damage.DamageType>>)Collectors.toUnmodifiableSet());
    }
}
