/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit;

import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.HolderableBase;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.bukkit.JukeboxSong;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.CraftSound;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class CraftJukeboxSong
extends HolderableBase<net.minecraft.world.item.JukeboxSong>
implements JukeboxSong {
    private static transient /* synthetic */ String PSaMqAzMuK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static JukeboxSong minecraftHolderToBukkit(Holder<net.minecraft.world.item.JukeboxSong> minecraft) {
        return (JukeboxSong)CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.JUKEBOX_SONG);
    }

    public static Holder<net.minecraft.world.item.JukeboxSong> bukkitToMinecraftHolder(JukeboxSong bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }

    public CraftJukeboxSong(Holder<net.minecraft.world.item.JukeboxSong> holder) {
        super(holder);
    }

    @Override
    public String getTranslationKey() {
        if (!(((net.minecraft.world.item.JukeboxSong)this.getHandle()).description().getContents() instanceof TranslatableContents)) {
            throw new UnsupportedOperationException("Description isn't translatable!");
        }
        return ((TranslatableContents)((net.minecraft.world.item.JukeboxSong)this.getHandle()).description().getContents()).getKey();
    }

    @Override
    public Sound getSound() {
        return CraftSound.minecraftHolderToBukkit(((net.minecraft.world.item.JukeboxSong)this.getHandle()).soundEvent());
    }

    @Override
    public Component getDescription() {
        return PaperAdventure.asAdventure(((net.minecraft.world.item.JukeboxSong)this.getHandle()).description());
    }

    @Override
    public float getLengthInSeconds() {
        return ((net.minecraft.world.item.JukeboxSong)this.getHandle()).lengthInSeconds();
    }

    @Override
    public int getComparatorOutput() {
        return ((net.minecraft.world.item.JukeboxSong)this.getHandle()).comparatorOutput();
    }
}

