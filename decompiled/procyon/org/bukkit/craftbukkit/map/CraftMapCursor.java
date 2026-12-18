// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.map;

import io.papermc.paper.registry.HolderableBase;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.bukkit.map.MapCursor;
import io.papermc.paper.util.OldEnumHolderable;

public final class CraftMapCursor
{
    public static final class CraftType extends OldEnumHolderable<MapCursor.Type, MapDecorationType> implements MapCursor.Type
    {
        private static int count;
        
        public static MapCursor.Type minecraftHolderToBukkit(final Holder<MapDecorationType> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.MAP_DECORATION_TYPE);
        }
        
        public static Holder<MapDecorationType> bukkitToMinecraftHolder(final MapCursor.Type bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftType(final Holder<MapDecorationType> holder) {
            super(holder, CraftType.count++);
        }
        
        @Override
        public byte getValue() {
            return (byte)CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<MapDecorationType>>)Registries.MAP_DECORATION_TYPE).getId(((HolderableBase<MapDecorationType>)this).getHandle());
        }
        
        static {
            CraftType.count = 0;
        }
    }
}
