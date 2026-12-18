// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.util.OldEnum;
import java.util.Objects;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.ApiStatus;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import org.jspecify.annotations.NullMarked;
import org.bukkit.block.Biome;
import io.papermc.paper.util.OldEnumHolderable;

@NullMarked
public class CraftBiome extends OldEnumHolderable<Biome, net.minecraft.world.level.biome.Biome> implements Biome
{
    private static int count;
    
    public static Biome minecraftHolderToBukkit(final Holder<net.minecraft.world.level.biome.Biome> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.BIOME);
    }
    
    public static Holder<net.minecraft.world.level.biome.Biome> bukkitToMinecraftHolder(final Biome bukkit) {
        if (bukkit == Biome.CUSTOM) {
            return null;
        }
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public CraftBiome(final Holder<net.minecraft.world.level.biome.Biome> holder) {
        super(holder, CraftBiome.count++);
    }
    
    static {
        CraftBiome.count = 0;
    }
    
    @Deprecated(forRemoval = true, since = "1.21.5")
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    public static class LegacyCustomBiomeImpl implements Biome
    {
        private static final NamespacedKey LEGACY_CUSTOM_KEY;
        private final int ordinal;
        
        public LegacyCustomBiomeImpl() {
            this.ordinal = CraftBiome.count++;
        }
        
        @Override
        public NamespacedKey getKey() {
            return LegacyCustomBiomeImpl.LEGACY_CUSTOM_KEY;
        }
        
        @Override
        public int compareTo(final Biome other) {
            return this.ordinal - other.ordinal();
        }
        
        @Override
        public String name() {
            return "CUSTOM";
        }
        
        @Override
        public int ordinal() {
            return this.ordinal;
        }
        
        @Override
        public boolean equals(final Object object) {
            if (object == null || this.getClass() != object.getClass()) {
                return false;
            }
            final LegacyCustomBiomeImpl that = (LegacyCustomBiomeImpl)object;
            return this.ordinal == that.ordinal;
        }
        
        @Override
        public int hashCode() {
            return Objects.hashCode(this.ordinal);
        }
        
        @Override
        public String toString() {
            return "CUSTOM";
        }
        
        static {
            LEGACY_CUSTOM_KEY = new NamespacedKey("minecraft", "custom");
        }
    }
}
