// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import net.minecraft.world.item.EitherHolder;
import net.minecraft.core.Holder;
import java.util.function.Function;
import org.bukkit.craftbukkit.CraftJukeboxSong;
import net.minecraft.core.HolderLookup;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.JukeboxSong;
import org.bukkit.craftbukkit.util.Handleable;

record PaperJukeboxPlayable(net.minecraft.world.item.JukeboxPlayable impl) implements JukeboxPlayable, Handleable<net.minecraft.world.item.JukeboxPlayable> {
    @Override
    public net.minecraft.world.item.JukeboxPlayable getHandle() {
        return this.impl;
    }
    
    @Override
    public JukeboxSong jukeboxSong() {
        return this.impl.song().unwrap(CraftRegistry.getMinecraftRegistry()).map((Function<? super Holder<net.minecraft.world.item.JukeboxSong>, ? extends JukeboxSong>)CraftJukeboxSong::minecraftHolderToBukkit).orElseThrow();
    }
    
    static final class BuilderImpl implements Builder
    {
        private JukeboxSong song;
        
        BuilderImpl(final JukeboxSong song) {
            this.song = song;
        }
        
        @Override
        public Builder jukeboxSong(final JukeboxSong song) {
            this.song = song;
            return this;
        }
        
        @Override
        public JukeboxPlayable build() {
            return new PaperJukeboxPlayable(new net.minecraft.world.item.JukeboxPlayable(new EitherHolder<net.minecraft.world.item.JukeboxSong>(CraftJukeboxSong.bukkitToMinecraftHolder(this.song))));
        }
    }
}
