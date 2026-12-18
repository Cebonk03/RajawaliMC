// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.component.DataComponents;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import com.google.common.collect.ImmutableMap;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.map.MapView;
import com.google.common.base.Preconditions;
import org.bukkit.Color;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.item.component.MapPostProcessing;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.MapMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaMap extends CraftMetaItem implements MapMeta
{
    static final ItemMetaKeyType<MapPostProcessing> MAP_POST_PROCESSING;
    static final ItemMetaKey MAP_SCALING;
    @Deprecated
    static final ItemMetaKey MAP_LOC_NAME;
    static final ItemMetaKeyType<MapItemColor> MAP_COLOR;
    static final ItemMetaKeyType<MapId> MAP_ID;
    static final byte SCALING_EMPTY = 0;
    static final byte SCALING_TRUE = 1;
    static final byte SCALING_FALSE = 2;
    private Integer mapId;
    private byte scaling;
    private Integer color;
    
    CraftMetaMap(final CraftMetaItem meta) {
        super(meta);
        this.scaling = 0;
        if (meta instanceof final CraftMetaMap mapMeta) {
            this.mapId = mapMeta.mapId;
            this.scaling = mapMeta.scaling;
            this.color = mapMeta.color;
        }
    }
    
    CraftMetaMap(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        this.scaling = 0;
        CraftMetaItem.getOrEmpty(tag, CraftMetaMap.MAP_ID).ifPresent(mapId -> this.mapId = mapId.id());
        CraftMetaItem.getOrEmpty(tag, CraftMetaMap.MAP_POST_PROCESSING).ifPresent(mapPostProcessing -> this.scaling = (byte)((mapPostProcessing == MapPostProcessing.SCALE) ? 1 : 2));
        CraftMetaItem.getOrEmpty(tag, CraftMetaMap.MAP_COLOR).ifPresent(mapColor -> {
            try {
                this.color = mapColor.rgb();
            }
            catch (final IllegalArgumentException ex) {}
        });
    }
    
    CraftMetaMap(final Map<String, Object> map) {
        super(map);
        this.scaling = 0;
        final Integer id = SerializableMeta.getObject(Integer.class, map, CraftMetaMap.MAP_ID.BUKKIT, true);
        if (id != null) {
            this.setMapId(id);
        }
        final Boolean scaling = SerializableMeta.getObject(Boolean.class, map, CraftMetaMap.MAP_SCALING.BUKKIT, true);
        if (scaling != null) {
            this.setScaling(scaling);
        }
        final String locName = SerializableMeta.getString(map, CraftMetaMap.MAP_LOC_NAME.BUKKIT, true);
        if (locName != null) {
            this.setLocationName(locName);
        }
        final Color color = SerializableMeta.getObject(Color.class, map, CraftMetaMap.MAP_COLOR.BUKKIT, true);
        if (color != null) {
            this.setColor(color);
        }
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.hasMapId()) {
            tag.put(CraftMetaMap.MAP_ID, new MapId(this.getMapId()));
        }
        if (this.hasScaling()) {
            tag.put(CraftMetaMap.MAP_POST_PROCESSING, this.isScaling() ? MapPostProcessing.SCALE : MapPostProcessing.LOCK);
        }
        if (this.hasColor()) {
            tag.put(CraftMetaMap.MAP_COLOR, new MapItemColor(this.color));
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
        Preconditions.checkState(this.hasMapId(), (Object)"Item does not have map associated - check hasMapId() first!");
        return this.mapId;
    }
    
    @Override
    public void setMapId(final int id) {
        this.mapId = id;
    }
    
    @Override
    public boolean hasMapView() {
        return this.mapId != null;
    }
    
    @Override
    public MapView getMapView() {
        Preconditions.checkState(this.hasMapView(), (Object)"Item does not have map associated - check hasMapView() first!");
        return Bukkit.getMap(this.mapId);
    }
    
    @Override
    public void setMapView(final MapView map) {
        this.mapId = ((map != null) ? Integer.valueOf(map.getId()) : null);
    }
    
    boolean hasScaling() {
        return this.scaling != 0;
    }
    
    @Override
    public boolean isScaling() {
        return this.scaling == 1;
    }
    
    @Override
    public void setScaling(final boolean scaling) {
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
    public void setLocationName(final String name) {
        this.setLocalizedName(name);
    }
    
    @Override
    public boolean hasColor() {
        return this.color != null;
    }
    
    @Override
    public Color getColor() {
        return (this.color == null) ? null : Color.fromRGB(this.color & 0xFFFFFF);
    }
    
    @Override
    public void setColor(final Color color) {
        this.color = ((color == null) ? null : Integer.valueOf(color.asRGB()));
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaMap other) {
            return this.scaling == other.scaling && Objects.equals(this.mapId, other.mapId) && Objects.equals(this.color, other.color);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaMap || this.isMapEmpty());
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.hasMapId()) {
            hash = 61 * hash + this.mapId.hashCode();
        }
        if (this.hasScaling()) {
            hash ^= 572662306 << (this.isScaling() ? 1 : -1);
        }
        if (this.hasColor()) {
            hash = 61 * hash + this.color.hashCode();
        }
        return (original != hash) ? (CraftMetaMap.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    public CraftMetaMap clone() {
        return (CraftMetaMap)super.clone();
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.hasMapId()) {
            builder.put(CraftMetaMap.MAP_ID.BUKKIT, this.getMapId());
        }
        if (this.hasScaling()) {
            builder.put(CraftMetaMap.MAP_SCALING.BUKKIT, this.isScaling());
        }
        if (this.hasColor()) {
            builder.put(CraftMetaMap.MAP_COLOR.BUKKIT, this.getColor());
        }
        return builder;
    }
    
    static {
        MAP_POST_PROCESSING = new ItemMetaKeyType<MapPostProcessing>(DataComponents.MAP_POST_PROCESSING);
        MAP_SCALING = new ItemMetaKey("scaling");
        MAP_LOC_NAME = new ItemMetaKey("display-loc-name");
        MAP_COLOR = new ItemMetaKeyType<MapItemColor>(DataComponents.MAP_COLOR, "display-map-color");
        MAP_ID = new ItemMetaKeyType<MapId>(DataComponents.MAP_ID, "map-id");
    }
}
