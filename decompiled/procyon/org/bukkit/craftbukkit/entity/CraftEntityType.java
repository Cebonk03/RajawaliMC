// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import java.util.Collections;
import java.util.EnumMap;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import java.util.Locale;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.Registry;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import com.google.common.base.Preconditions;
import net.minecraft.resources.ResourceKey;
import org.bukkit.entity.EntityType;
import java.util.Map;

public class CraftEntityType
{
    private static final Map<EntityType, ResourceKey<net.minecraft.world.entity.EntityType<?>>> KEY_CACHE;
    
    public static EntityType minecraftToBukkit(final net.minecraft.world.entity.EntityType<?> minecraft) {
        Preconditions.checkArgument(minecraft != null);
        final Registry<net.minecraft.world.entity.EntityType<?>> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.entity.EntityType<?>>>)Registries.ENTITY_TYPE);
        final EntityType bukkit = org.bukkit.Registry.ENTITY_TYPE.get(CraftNamespacedKey.fromMinecraft(registry.getResourceKey(minecraft).orElseThrow().identifier()));
        Preconditions.checkArgument(bukkit != null);
        return bukkit;
    }
    
    public static net.minecraft.world.entity.EntityType<?> bukkitToMinecraft(final EntityType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.entity.EntityType<?>>>)Registries.ENTITY_TYPE).getOptional(CraftEntityType.KEY_CACHE.computeIfAbsent(bukkit, type -> ResourceKey.create((ResourceKey<? extends Registry<Object>>)Registries.ENTITY_TYPE, CraftNamespacedKey.toMinecraft(type.getKey())))).orElseThrow();
    }
    
    public static Holder<net.minecraft.world.entity.EntityType<?>> bukkitToMinecraftHolder(final EntityType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        final Registry<net.minecraft.world.entity.EntityType<?>> registry = CraftRegistry.getMinecraftRegistry((ResourceKey<? extends Registry<net.minecraft.world.entity.EntityType<?>>>)Registries.ENTITY_TYPE);
        final Holder<net.minecraft.world.entity.EntityType<?>> wrapAsHolder = registry.wrapAsHolder(bukkitToMinecraft(bukkit));
        if (wrapAsHolder instanceof Holder.Reference) {
            final Holder.Reference<net.minecraft.world.entity.EntityType<?>> holder = (Holder.Reference<net.minecraft.world.entity.EntityType<?>>)wrapAsHolder;
            return holder;
        }
        throw new IllegalArgumentException("No Reference holder found for " + String.valueOf(bukkit) + ", this can happen if a plugin creates its own sound effect with out properly registering it.");
    }
    
    public static String bukkitToString(final EntityType bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.getKey().toString();
    }
    
    public static EntityType stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertEntityTypeName(ApiVersion.CURRENT, string);
        string = string.toLowerCase(Locale.ROOT);
        final NamespacedKey key = NamespacedKey.fromString(string);
        return CraftRegistry.get(RegistryKey.ENTITY_TYPE, key, ApiVersion.CURRENT);
    }
    
    static {
        KEY_CACHE = Collections.synchronizedMap(new EnumMap<EntityType, ResourceKey<net.minecraft.world.entity.EntityType<?>>>(EntityType.class));
    }
}
