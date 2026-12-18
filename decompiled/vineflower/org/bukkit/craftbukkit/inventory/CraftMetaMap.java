package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaMap extends CraftMetaItem implements MapMeta {
   static final CraftMetaItem.ItemMetaKeyType<MapPostProcessing> MAP_POST_PROCESSING = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.MAP_POST_PROCESSING);
   static final CraftMetaItem.ItemMetaKey MAP_SCALING = new CraftMetaItem.ItemMetaKey("scaling");
   @Deprecated
   static final CraftMetaItem.ItemMetaKey MAP_LOC_NAME = new CraftMetaItem.ItemMetaKey("display-loc-name");
   static final CraftMetaItem.ItemMetaKeyType<MapItemColor> MAP_COLOR = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.MAP_COLOR, "display-map-color");
   static final CraftMetaItem.ItemMetaKeyType<MapId> MAP_ID = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.MAP_ID, "map-id");
   static final byte SCALING_EMPTY = 0;
   static final byte SCALING_TRUE = 1;
   static final byte SCALING_FALSE = 2;
   private Integer mapId;
   private byte scaling = 0;
   private Integer color;

   CraftMetaMap(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaMap mapMeta) {
         this.mapId = mapMeta.mapId;
         this.scaling = mapMeta.scaling;
         this.color = mapMeta.color;
      }
   }

   CraftMetaMap(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, MAP_ID).ifPresent(mapId -> this.mapId = mapId.id());
      getOrEmpty(tag, MAP_POST_PROCESSING).ifPresent(mapPostProcessing -> this.scaling = (byte)(mapPostProcessing == MapPostProcessing.SCALE ? 1 : 2));
      getOrEmpty(tag, MAP_COLOR).ifPresent(mapColor -> {
         try {
            this.color = mapColor.rgb();
         } catch (IllegalArgumentException var3) {
         }
      });
   }

   CraftMetaMap(Map<String, Object> map) {
      super(map);
      Integer id = SerializableMeta.getObject(Integer.class, map, MAP_ID.BUKKIT, true);
      if (id != null) {
         this.setMapId(id);
      }

      Boolean scaling = SerializableMeta.getObject(Boolean.class, map, MAP_SCALING.BUKKIT, true);
      if (scaling != null) {
         this.setScaling(scaling);
      }

      String locName = SerializableMeta.getString(map, MAP_LOC_NAME.BUKKIT, true);
      if (locName != null) {
         this.setLocationName(locName);
      }

      Color color = SerializableMeta.getObject(Color.class, map, MAP_COLOR.BUKKIT, true);
      if (color != null) {
         this.setColor(color);
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasMapId()) {
         tag.put(MAP_ID, new MapId(this.getMapId()));
      }

      if (this.hasScaling()) {
         tag.put(MAP_POST_PROCESSING, this.isScaling() ? MapPostProcessing.SCALE : MapPostProcessing.LOCK);
      }

      if (this.hasColor()) {
         tag.put(MAP_COLOR, new MapItemColor(this.color));
      }
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isMapEmpty();
   }

   boolean isMapEmpty() {
      return !this.hasMapId() && !(this.hasScaling() | this.hasLocationName()) && !this.hasColor();
   }

   @Override
   public boolean hasMapId() {
      return this.mapId != null;
   }

   @Override
   public int getMapId() {
      Preconditions.checkState(this.hasMapId(), "Item does not have map associated - check hasMapId() first!");
      return this.mapId;
   }

   @Override
   public void setMapId(int id) {
      this.mapId = id;
   }

   @Override
   public boolean hasMapView() {
      return this.mapId != null;
   }

   @Override
   public MapView getMapView() {
      Preconditions.checkState(this.hasMapView(), "Item does not have map associated - check hasMapView() first!");
      return Bukkit.getMap(this.mapId);
   }

   @Override
   public void setMapView(MapView map) {
      this.mapId = map != null ? map.getId() : null;
   }

   boolean hasScaling() {
      return this.scaling != 0;
   }

   @Override
   public boolean isScaling() {
      return this.scaling == 1;
   }

   @Override
   public void setScaling(boolean scaling) {
      this.scaling = (byte)(scaling ? 1 : 2);
   }

   @Override
   public boolean hasLocationName() {
      return this.hasLocalizedName();
   }

   @Override
   public String getLocationName() {
      return this.getLocalizedName();
   }

   @Override
   public void setLocationName(String name) {
      this.setLocalizedName(name);
   }

   @Override
   public boolean hasColor() {
      return this.color != null;
   }

   @Override
   public Color getColor() {
      return this.color == null ? null : Color.fromRGB(this.color & 16777215);
   }

   @Override
   public void setColor(Color color) {
      this.color = color == null ? null : color.asRGB();
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return !(meta instanceof CraftMetaMap other)
            ? true
            : this.scaling == other.scaling && Objects.equals(this.mapId, other.mapId) && Objects.equals(this.color, other.color);
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaMap || this.isMapEmpty());
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasMapId()) {
         hash = 61 * hash + this.mapId.hashCode();
      }

      if (this.hasScaling()) {
         hash ^= 572662306 << (this.isScaling() ? 1 : -1);
      }

      if (this.hasColor()) {
         hash = 61 * hash + this.color.hashCode();
      }

      return original != hash ? CraftMetaMap.class.hashCode() ^ hash : hash;
   }

   public CraftMetaMap clone() {
      return (CraftMetaMap)super.clone();
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasMapId()) {
         builder.put(MAP_ID.BUKKIT, this.getMapId());
      }

      if (this.hasScaling()) {
         builder.put(MAP_SCALING.BUKKIT, this.isScaling());
      }

      if (this.hasColor()) {
         builder.put(MAP_COLOR.BUKKIT, this.getColor());
      }

      return builder;
   }
}
