/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.trim;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.HolderableBase;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.Holderable;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.jetbrains.annotations.NotNull;

public class CraftTrimPattern
extends HolderableBase<net.minecraft.world.item.equipment.trim.TrimPattern>
implements TrimPattern {
    private static transient /* synthetic */ String YcvHpEaQni = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static TrimPattern minecraftHolderToBukkit(Holder<net.minecraft.world.item.equipment.trim.TrimPattern> minecraft) {
        return (TrimPattern)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.TRIM_PATTERN);
    }

    public static Holder<net.minecraft.world.item.equipment.trim.TrimPattern> bukkitToMinecraftHolder(TrimPattern bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public static Object bukkitToObject(TrimPattern bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return ((CraftTrimPattern)bukkit).toBukkitSerializationObject(net.minecraft.world.item.equipment.trim.TrimPattern.DIRECT_CODEC);
    }

    public static TrimPattern objectToBukkit(Object object) {
        Preconditions.checkArgument(object != null);
        return Holderable.fromBukkitSerializationObject(object, net.minecraft.world.item.equipment.trim.TrimPattern.CODEC, RegistryKey.TRIM_PATTERN);
    }

    public CraftTrimPattern(Holder<net.minecraft.world.item.equipment.trim.TrimPattern> handle) {
        super(handle);
    }

    @Override
    @NotNull
    public String getTranslationKey() {
        if (!(((net.minecraft.world.item.equipment.trim.TrimPattern)this.getHandle()).description().getContents() instanceof TranslatableContents)) {
            throw new UnsupportedOperationException("Description isn't translatable!");
        }
        return ((TranslatableContents)((net.minecraft.world.item.equipment.trim.TrimPattern)this.getHandle()).description().getContents()).getKey();
    }

    @Override
    public Component description() {
        return PaperAdventure.asAdventure(((net.minecraft.world.item.equipment.trim.TrimPattern)this.getHandle()).description());
    }
}

