/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.Fluid;
import org.bukkit.craftbukkit.CraftRegistry;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftFluid
extends OldEnumHolderable<Fluid, net.minecraft.world.level.material.Fluid>
implements Fluid {
    private static int count = 0;
    private static transient /* synthetic */ String PKbeixFbuM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Fluid minecraftToBukkit(net.minecraft.world.level.material.Fluid minecraft) {
        return (Fluid)CraftRegistry.minecraftToBukkit(minecraft, Registries.FLUID);
    }

    public static net.minecraft.world.level.material.Fluid bukkitToMinecraft(Fluid bukkit) {
        return (net.minecraft.world.level.material.Fluid)CraftRegistry.bukkitToMinecraft(bukkit);
    }

    public CraftFluid(Holder<net.minecraft.world.level.material.Fluid> holder) {
        super(holder, count++);
    }
}

