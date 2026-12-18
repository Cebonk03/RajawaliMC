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
import org.bukkit.craftbukkit.CraftWorld;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Location;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.component.LodestoneTracker;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.CompassMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaCompass extends CraftMetaItem implements CompassMeta
{
    static final ItemMetaKeyType<LodestoneTracker> LODESTONE_TARGET;
    static final ItemMetaKey LODESTONE_POS;
    static final ItemMetaKey LODESTONE_POS_WORLD;
    static final ItemMetaKey LODESTONE_POS_X;
    static final ItemMetaKey LODESTONE_POS_Y;
    static final ItemMetaKey LODESTONE_POS_Z;
    static final ItemMetaKey LODESTONE_TRACKED;
    private LodestoneTracker tracker;
    
    CraftMetaCompass(final CraftMetaItem meta) {
        super(meta);
        if (meta instanceof final CraftMetaCompass compassMeta) {
            this.tracker = compassMeta.tracker;
        }
    }
    
    CraftMetaCompass(final DataComponentPatch tag, final Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaItem.getOrEmpty(tag, CraftMetaCompass.LODESTONE_TARGET).ifPresent(lodestoneTarget -> this.tracker = lodestoneTarget);
    }
    
    CraftMetaCompass(final Map<String, Object> map) {
        super(map);
        final String lodestoneWorldKey = SerializableMeta.getString(map, CraftMetaCompass.LODESTONE_POS_WORLD.BUKKIT, true);
        if (lodestoneWorldKey != null) {
            final ResourceKey<Level> lodestoneWorld = ResourceKey.create((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION, Identifier.tryParse(lodestoneWorldKey));
            final int lodestoneX = map.get(CraftMetaCompass.LODESTONE_POS_X.BUKKIT);
            final int lodestoneY = map.get(CraftMetaCompass.LODESTONE_POS_Y.BUKKIT);
            final int lodestoneZ = map.get(CraftMetaCompass.LODESTONE_POS_Z.BUKKIT);
            this.tracker = new LodestoneTracker(Optional.of(new GlobalPos(lodestoneWorld, new BlockPos(lodestoneX, lodestoneY, lodestoneZ))), true);
        }
        else {
            final Location lodestone = SerializableMeta.getObject(Location.class, map, CraftMetaCompass.LODESTONE_POS.BUKKIT, true);
            if (lodestone != null && lodestone.getWorld() != null) {
                this.setLodestone(lodestone);
            }
        }
        final Optional<Boolean> tracked = SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaCompass.LODESTONE_TRACKED.BUKKIT, true);
        final Optional<GlobalPos> trackedPos = (this.tracker != null) ? this.tracker.target() : Optional.empty();
        tracked.ifPresent(isTracked -> this.tracker = new LodestoneTracker(trackedPos, isTracked));
    }
    
    @Override
    void applyToItem(final Applicator tag) {
        super.applyToItem(tag);
        if (this.tracker != null) {
            tag.put(CraftMetaCompass.LODESTONE_TARGET, this.tracker);
        }
    }
    
    @Override
    boolean isEmpty() {
        return super.isEmpty() && this.isCompassEmpty();
    }
    
    boolean isCompassEmpty() {
        return this.tracker == null;
    }
    
    @Override
    public CraftMetaCompass clone() {
        final CraftMetaCompass clone = (CraftMetaCompass)super.clone();
        return clone;
    }
    
    @Override
    public boolean hasLodestone() {
        return this.tracker != null && this.tracker.target().isPresent();
    }
    
    @Override
    public Location getLodestone() {
        if (this.tracker == null || this.tracker.target().isEmpty()) {
            return null;
        }
        final ServerLevel level = MinecraftServer.getServer().getLevel(this.tracker.target().get().dimension());
        final World world = (level != null) ? level.getWorld() : null;
        return CraftLocation.toBukkit(this.tracker.target().get().pos(), world);
    }
    
    @Override
    public void setLodestone(final Location lodestone) {
        Preconditions.checkArgument(lodestone == null || lodestone.getWorld() != null, (Object)"world is null");
        if (lodestone == null) {
            if (this.tracker != null) {
                this.tracker = new LodestoneTracker(Optional.empty(), this.tracker.tracked());
            }
        }
        else {
            final GlobalPos pos = GlobalPos.of(((CraftWorld)lodestone.getWorld()).getHandle().dimension(), CraftLocation.toBlockPosition(lodestone));
            final boolean tracked = this.tracker == null || this.tracker.tracked();
            this.tracker = new LodestoneTracker(Optional.of(pos), tracked);
        }
    }
    
    @Override
    public boolean isLodestoneTracked() {
        return this.tracker != null && this.tracker.tracked();
    }
    
    @Override
    public void setLodestoneTracked(final boolean tracked) {
        final Optional<GlobalPos> trackedPos = (this.tracker != null) ? this.tracker.target() : Optional.empty();
        this.tracker = new LodestoneTracker(trackedPos, tracked);
    }
    
    @Override
    public boolean isLodestoneCompass() {
        return this.tracker != null;
    }
    
    @Override
    public void clearLodestone() {
        this.tracker = null;
    }
    
    @Override
    int applyHash() {
        int hash;
        final int original = hash = super.applyHash();
        if (this.isLodestoneCompass()) {
            hash = 73 * hash + this.tracker.hashCode();
        }
        return (original != hash) ? (CraftMetaCompass.class.hashCode() ^ hash) : hash;
    }
    
    @Override
    boolean equalsCommon(final CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof final CraftMetaCompass other) {
            return Objects.equals(this.tracker, other.tracker);
        }
        return true;
    }
    
    @Override
    boolean notUncommon(final CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaCompass || this.isCompassEmpty());
    }
    
    @Override
    ImmutableMap.Builder<String, Object> serialize(final ImmutableMap.Builder<String, Object> builder) {
        super.serialize(builder);
        if (this.isLodestoneCompass()) {
            if (this.tracker.target().isPresent()) {
                builder.put(CraftMetaCompass.LODESTONE_POS_WORLD.BUKKIT, this.tracker.target().get().dimension().identifier().toString());
                builder.put(CraftMetaCompass.LODESTONE_POS_X.BUKKIT, this.tracker.target().get().pos().getX());
                builder.put(CraftMetaCompass.LODESTONE_POS_Y.BUKKIT, this.tracker.target().get().pos().getY());
                builder.put(CraftMetaCompass.LODESTONE_POS_Z.BUKKIT, this.tracker.target().get().pos().getZ());
            }
            builder.put(CraftMetaCompass.LODESTONE_TRACKED.BUKKIT, this.tracker.tracked());
        }
        return builder;
    }
    
    static {
        LODESTONE_TARGET = new ItemMetaKeyType<LodestoneTracker>(DataComponents.LODESTONE_TRACKER, "LodestoneDimension");
        LODESTONE_POS = new ItemMetaKey("lodestone");
        LODESTONE_POS_WORLD = new ItemMetaKey("LodestonePosWorld");
        LODESTONE_POS_X = new ItemMetaKey("LodestonePosX");
        LODESTONE_POS_Y = new ItemMetaKey("LodestonePosY");
        LODESTONE_POS_Z = new ItemMetaKey("LodestonePosZ");
        LODESTONE_TRACKED = new ItemMetaKey("LodestoneTracked");
    }
}
