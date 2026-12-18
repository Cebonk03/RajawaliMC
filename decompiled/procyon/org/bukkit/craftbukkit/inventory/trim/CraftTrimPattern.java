// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.trim;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import net.minecraft.network.chat.contents.TranslatableContents;
import io.papermc.paper.util.Holderable;
import io.papermc.paper.registry.RegistryKey;
import com.mojang.serialization.Codec;
import com.google.common.base.Preconditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import io.papermc.paper.registry.HolderableBase;

public class CraftTrimPattern extends HolderableBase<net.minecraft.world.item.equipment.trim.TrimPattern> implements TrimPattern
{
    public static TrimPattern minecraftHolderToBukkit(final Holder<net.minecraft.world.item.equipment.trim.TrimPattern> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.TRIM_PATTERN);
    }
    
    public static Holder<net.minecraft.world.item.equipment.trim.TrimPattern> bukkitToMinecraftHolder(final TrimPattern bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public static Object bukkitToObject(final TrimPattern bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return ((CraftTrimPattern)bukkit).toBukkitSerializationObject(net.minecraft.world.item.equipment.trim.TrimPattern.DIRECT_CODEC);
    }
    
    public static TrimPattern objectToBukkit(final Object object) {
        Preconditions.checkArgument(object != null);
        return Holderable.fromBukkitSerializationObject(object, net.minecraft.world.item.equipment.trim.TrimPattern.CODEC, RegistryKey.TRIM_PATTERN);
    }
    
    public CraftTrimPattern(final Holder<net.minecraft.world.item.equipment.trim.TrimPattern> handle) {
        super(handle);
    }
    
    @NotNull
    @Override
    public String getTranslationKey() {
        if (!(this.getHandle().description().getContents() instanceof TranslatableContents)) {
            throw new UnsupportedOperationException("Description isn't translatable!");
        }
        return ((TranslatableContents)this.getHandle().description().getContents()).getKey();
    }
    
    @Override
    public Component description() {
        return PaperAdventure.asAdventure(this.getHandle().description());
    }
}
