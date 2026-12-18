/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.item.JukeboxPlayable;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.JukeboxSong;
import org.bukkit.craftbukkit.CraftJukeboxSong;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.Handleable;

public record PaperJukeboxPlayable(net.minecraft.world.item.JukeboxPlayable impl) implements JukeboxPlayable,
Handleable<net.minecraft.world.item.JukeboxPlayable>
{
    private static transient /* synthetic */ String OCIlpPUpyf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public net.minecraft.world.item.JukeboxPlayable getHandle() {
        return this.impl;
    }

    @Override
    public org.bukkit.JukeboxSong jukeboxSong() {
        return this.impl.song().unwrap(CraftRegistry.getMinecraftRegistry()).map(CraftJukeboxSong::minecraftHolderToBukkit).orElseThrow();
    }

    static final class BuilderImpl
    implements JukeboxPlayable.Builder {
        private org.bukkit.JukeboxSong song;
        private static transient /* synthetic */ String LVdbghzFEP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        BuilderImpl(org.bukkit.JukeboxSong song) {
            this.song = song;
        }

        @Override
        public JukeboxPlayable.Builder jukeboxSong(org.bukkit.JukeboxSong song) {
            this.song = song;
            return this;
        }

        @Override
        public JukeboxPlayable build() {
            return new PaperJukeboxPlayable(new net.minecraft.world.item.JukeboxPlayable(new EitherHolder<JukeboxSong>(CraftJukeboxSong.bukkitToMinecraftHolder(this.song))));
        }
    }
}

