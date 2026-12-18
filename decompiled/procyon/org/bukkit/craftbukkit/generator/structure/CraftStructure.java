// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator.structure;

import org.bukkit.NamespacedKey;
import org.bukkit.generator.structure.StructureType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import io.papermc.paper.util.Holderable;
import org.bukkit.generator.structure.Structure;

public class CraftStructure extends Structure implements Holderable<net.minecraft.world.level.levelgen.structure.Structure>
{
    private final Holder<net.minecraft.world.level.levelgen.structure.Structure> holder;
    
    public static Structure minecraftToBukkit(final net.minecraft.world.level.levelgen.structure.Structure minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE);
    }
    
    public static net.minecraft.world.level.levelgen.structure.Structure bukkitToMinecraft(final Structure bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public static Structure minecraftHolderToBukkit(final Holder<net.minecraft.world.level.levelgen.structure.Structure> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.STRUCTURE);
    }
    
    public static Holder<net.minecraft.world.level.levelgen.structure.Structure> bukkitToMinecraftHolder(final Structure bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftStructure(final Holder<net.minecraft.world.level.levelgen.structure.Structure> holder) {
        this.holder = holder;
    }
    
    @Override
    public Holder<net.minecraft.world.level.levelgen.structure.Structure> getHolder() {
        return this.holder;
    }
    
    @Override
    public StructureType getStructureType() {
        return CraftStructureType.minecraftToBukkit(this.getHandle().type());
    }
    
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @Override
    public int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return super.implEquals(obj);
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
}
