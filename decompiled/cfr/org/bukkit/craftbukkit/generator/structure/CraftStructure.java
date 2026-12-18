/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.generator.structure;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.generator.structure.CraftStructureType;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.StructureType;

public class CraftStructure
extends Structure
implements Holderable<net.minecraft.world.level.levelgen.structure.Structure> {
    private final Holder<net.minecraft.world.level.levelgen.structure.Structure> holder;
    private static transient /* synthetic */ String bkNKMjyATf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Structure minecraftToBukkit(net.minecraft.world.level.levelgen.structure.Structure minecraft) {
        return (Structure)CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE);
    }

    public static net.minecraft.world.level.levelgen.structure.Structure bukkitToMinecraft(Structure bukkit) {
        return (net.minecraft.world.level.levelgen.structure.Structure)CraftRegistry.bukkitToMinecraft(bukkit);
    }

    public static Structure minecraftHolderToBukkit(Holder<net.minecraft.world.level.levelgen.structure.Structure> minecraft) {
        return (Structure)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.STRUCTURE);
    }

    public static Holder<net.minecraft.world.level.levelgen.structure.Structure> bukkitToMinecraftHolder(Structure bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public CraftStructure(Holder<net.minecraft.world.level.levelgen.structure.Structure> holder) {
        this.holder = holder;
    }

    @Override
    public Holder<net.minecraft.world.level.levelgen.structure.Structure> getHolder() {
        return this.holder;
    }

    @Override
    public StructureType getStructureType() {
        return CraftStructureType.minecraftToBukkit(((net.minecraft.world.level.levelgen.structure.Structure)this.getHandle()).type());
    }

    @Override
    public NamespacedKey getKey() {
        return Holderable.super.getKey();
    }

    public int hashCode() {
        return Holderable.super.implHashCode();
    }

    public boolean equals(Object obj) {
        return Holderable.super.implEquals(obj);
    }

    public String toString() {
        return Holderable.super.implToString();
    }
}

