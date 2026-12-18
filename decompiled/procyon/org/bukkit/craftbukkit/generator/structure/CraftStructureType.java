// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator.structure;

import org.bukkit.NamespacedKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import io.papermc.paper.util.Holderable;
import org.bukkit.generator.structure.StructureType;

public class CraftStructureType extends StructureType implements Holderable<net.minecraft.world.level.levelgen.structure.StructureType<?>>
{
    private final Holder<net.minecraft.world.level.levelgen.structure.StructureType<?>> holder;
    
    public static StructureType minecraftToBukkit(final net.minecraft.world.level.levelgen.structure.StructureType<?> minecraft) {
        return CraftRegistry.minecraftToBukkit(minecraft, Registries.STRUCTURE_TYPE);
    }
    
    public static net.minecraft.world.level.levelgen.structure.StructureType<?> bukkitToMinecraft(final StructureType bukkit) {
        return CraftRegistry.bukkitToMinecraft(bukkit);
    }
    
    public CraftStructureType(final Holder<net.minecraft.world.level.levelgen.structure.StructureType<?>> holder) {
        this.holder = holder;
    }
    
    @Override
    public Holder<net.minecraft.world.level.levelgen.structure.StructureType<?>> getHolder() {
        return this.holder;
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
