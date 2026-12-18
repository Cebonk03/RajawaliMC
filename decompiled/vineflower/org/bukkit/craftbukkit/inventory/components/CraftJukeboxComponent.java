package org.bukkit.craftbukkit.inventory.components;

import com.google.common.base.Preconditions;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.item.JukeboxSong;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.serialization.SerializableAs;
import org.bukkit.craftbukkit.CraftJukeboxSong;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;

@SerializableAs("JukeboxPlayable")
public final class CraftJukeboxComponent implements JukeboxPlayableComponent {
   private JukeboxPlayable handle;

   public CraftJukeboxComponent(JukeboxPlayable jukebox) {
      this.handle = jukebox;
   }

   public CraftJukeboxComponent(CraftJukeboxComponent jukebox) {
      this.handle = jukebox.handle;
   }

   public CraftJukeboxComponent(Map<String, Object> map) {
      String song = SerializableMeta.getObject(String.class, map, "song", false);
      this.handle = new JukeboxPlayable(new EitherHolder<>(ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.parse(song))));
   }

   @Override
   public Map<String, Object> serialize() {
      Map<String, Object> result = new LinkedHashMap<>();
      result.put("song", this.getSongKey().toString());
      return result;
   }

   public JukeboxPlayable getHandle() {
      return this.handle;
   }

   @Override
   public org.bukkit.JukeboxSong getSong() {
      Optional<Holder<JukeboxSong>> song = this.handle.song().unwrap(CraftRegistry.getMinecraftRegistry());
      return song.map(CraftJukeboxSong::minecraftHolderToBukkit).orElse(null);
   }

   @Override
   public NamespacedKey getSongKey() {
      return CraftNamespacedKey.fromMinecraft(this.handle.song().key().orElseThrow().identifier());
   }

   @Override
   public void setSong(org.bukkit.JukeboxSong song) {
      Preconditions.checkArgument(song != null, "song cannot be null");
      this.handle = new JukeboxPlayable(new EitherHolder<>(CraftJukeboxSong.bukkitToMinecraftHolder(song)));
   }

   @Override
   public void setSongKey(NamespacedKey song) {
      Preconditions.checkArgument(song != null, "song cannot be null");
      this.handle = new JukeboxPlayable(new EitherHolder<>(ResourceKey.create(Registries.JUKEBOX_SONG, CraftNamespacedKey.toMinecraft(song))));
   }

   @Override
   public int hashCode() {
      int hash = 7;
      return 73 * hash + this.handle.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         CraftJukeboxComponent other = (CraftJukeboxComponent)obj;
         return this.handle.equals(other.handle);
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return "CraftJukeboxComponent{component=" + this.handle + "}";
   }
}
