// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.NullMarked;
import org.bukkit.Fluid;
import io.papermc.paper.util.OldEnumHolderable;

@NullMarked
public class CraftFluid extends OldEnumHolderable<Fluid, net.minecraft.world.level.material.Fluid> implements Fluid
{
    private static int count;
    
    public static Fluid minecraftToBukkit(final net.minecraft.world.level.material.Fluid minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.FLUID);
    }
    
    public static net.minecraft.world.level.material.Fluid bukkitToMinecraft(final Fluid bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public CraftFluid(final Holder<net.minecraft.world.level.material.Fluid> holder) {
        super(holder, CraftFluid.count++);
    }
    
    static {
        CraftFluid.count = 0;
    }
}
