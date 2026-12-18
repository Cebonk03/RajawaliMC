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
import org.bukkit.craftbukkit.CraftFluid;
import net.minecraft.tags.TagKey;
import net.minecraft.core.Registry;
import net.minecraft.world.level.material.Fluid;

public class CraftFluidTag extends CraftTag<Fluid, org.bukkit.Fluid>
{
    public CraftFluidTag(final Registry<Fluid> registry, final TagKey<Fluid> tag) {
        super(registry, tag);
    }
    
    @Override
    public boolean isTagged(final org.bukkit.Fluid fluid) {
        return CraftFluid.bukkitToMinecraft(fluid).is(super.tag);
    }
    
    @Override
    public Set<org.bukkit.Fluid> getValues() {
        return this.getHandle().stream().map((Function<? super Holder<Object>, ?>)Holder::value).map((Function<? super Object, ?>)CraftFluid::minecraftToBukkit).collect((Collector<? super Object, ?, Set<org.bukkit.Fluid>>)Collectors.toUnmodifiableSet());
    }
}
