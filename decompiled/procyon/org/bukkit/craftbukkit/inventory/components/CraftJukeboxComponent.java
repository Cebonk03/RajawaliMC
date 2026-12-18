// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.components;

import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import java.util.Optional;
import net.minecraft.core.Holder;
import java.util.function.Function;
import org.bukkit.craftbukkit.CraftJukeboxSong;
import net.minecraft.core.HolderLookup;
import org.bukkit.craftbukkit.CraftRegistry;
import java.util.LinkedHashMap;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import java.util.Map;
import net.minecraft.world.item.JukeboxPlayable;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;

@SerializableAs("JukeboxPlayable")
public final class CraftJukeboxComponent implements JukeboxPlayableComponent
{
    private JukeboxPlayable handle;
    
    public CraftJukeboxComponent(final JukeboxPlayable jukebox) {
        this.handle = jukebox;
    }
    
    public CraftJukeboxComponent(final CraftJukeboxComponent jukebox) {
        this.handle = jukebox.handle;
    }
    
    public CraftJukeboxComponent(final Map<String, Object> map) {
        final String song = SerializableMeta.getObject(String.class, map, "song", false);
        this.handle = new JukeboxPlayable(new EitherHolder<JukeboxSong>(ResourceKey.create((ResourceKey<? extends Registry<JukeboxSong>>)Registries.JUKEBOX_SONG, Identifier.parse(song))));
    }
    
    @Override
    public Map<String, Object> serialize() {
        final Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("song", this.getSongKey().toString());
        return result;
    }
    
    public JukeboxPlayable getHandle() {
        return this.handle;
    }
    
    @Override
    public org.bukkit.JukeboxSong getSong() {
        final Optional<Holder<JukeboxSong>> song = this.handle.song().unwrap(CraftRegistry.getMinecraftRegistry());
        return song.map((Function<? super Holder<JukeboxSong>, ? extends org.bukkit.JukeboxSong>)CraftJukeboxSong::minecraftHolderToBukkit).orElse(null);
    }
    
    @Override
    public NamespacedKey getSongKey() {
        return CraftNamespacedKey.fromMinecraft(this.handle.song().key().orElseThrow().identifier());
    }
    
    @Override
    public void setSong(final org.bukkit.JukeboxSong song) {
        Preconditions.checkArgument(song != null, (Object)"song cannot be null");
        this.handle = new JukeboxPlayable(new EitherHolder<JukeboxSong>(CraftJukeboxSong.bukkitToMinecraftHolder(song)));
    }
    
    @Override
    public void setSongKey(final NamespacedKey song) {
        Preconditions.checkArgument(song != null, (Object)"song cannot be null");
        this.handle = new JukeboxPlayable(new EitherHolder<JukeboxSong>(ResourceKey.create((ResourceKey<? extends Registry<JukeboxSong>>)Registries.JUKEBOX_SONG, CraftNamespacedKey.toMinecraft(song))));
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 73 * hash + this.handle.hashCode();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftJukeboxComponent other = (CraftJukeboxComponent)obj;
        return this.handle.equals(other.handle);
    }
    
    @Override
    public String toString() {
        return "CraftJukeboxComponent{component=" + String.valueOf(this.handle);
    }
}
