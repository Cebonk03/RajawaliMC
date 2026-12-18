/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.generator.structure;

import io.papermc.paper.util.Holderable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;

public class CraftStructureType
extends org.bukkit.generator.structure.StructureType
implements Holderable<StructureType<?>> {
    private final Holder<StructureType<?>> holder;
    private static transient /* synthetic */ String LGuMlmFVFe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static org.bukkit.generator.structure.StructureType minecraftToBukkit(StructureType<?> minecraft) {
        return (org.bukkit.generator.structure.StructureType)CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE_TYPE);
    }

    public static StructureType<?> bukkitToMinecraft(org.bukkit.generator.structure.StructureType bukkit) {
        return (StructureType)CraftRegistry.bukkitToMinecraft(bukkit);
    }

    public CraftStructureType(Holder<StructureType<?>> holder) {
        this.holder = holder;
    }

    @Override
    public Holder<StructureType<?>> getHolder() {
        return this.holder;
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

