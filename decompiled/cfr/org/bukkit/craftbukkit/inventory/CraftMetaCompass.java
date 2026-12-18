/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.inventory.CraftMetaItem;
import org.bukkit.craftbukkit.inventory.SerializableMeta;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.inventory.meta.CompassMeta;

@DelegateDeserialization(value=SerializableMeta.class)
public class CraftMetaCompass
extends CraftMetaItem
implements CompassMeta {
    static final CraftMetaItem.ItemMetaKeyType<LodestoneTracker> LODESTONE_TARGET = new CraftMetaItem.ItemMetaKeyType<LodestoneTracker>(DataComponents.LODESTONE_TRACKER, "LodestoneDimension");
    static final CraftMetaItem.ItemMetaKey LODESTONE_POS = new CraftMetaItem.ItemMetaKey("lodestone");
    static final CraftMetaItem.ItemMetaKey LODESTONE_POS_WORLD = new CraftMetaItem.ItemMetaKey("LodestonePosWorld");
    static final CraftMetaItem.ItemMetaKey LODESTONE_POS_X = new CraftMetaItem.ItemMetaKey("LodestonePosX");
    static final CraftMetaItem.ItemMetaKey LODESTONE_POS_Y = new CraftMetaItem.ItemMetaKey("LodestonePosY");
    static final CraftMetaItem.ItemMetaKey LODESTONE_POS_Z = new CraftMetaItem.ItemMetaKey("LodestonePosZ");
    static final CraftMetaItem.ItemMetaKey LODESTONE_TRACKED = new CraftMetaItem.ItemMetaKey("LodestoneTracked");
    private LodestoneTracker tracker;
    private static transient /* synthetic */ String dSWRktKbcQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    CraftMetaCompass(CraftMetaItem meta) {
        super(meta);
        if (!(meta instanceof CraftMetaCompass)) {
            return;
        }
        CraftMetaCompass compassMeta = (CraftMetaCompass)meta;
        this.tracker = compassMeta.tracker;
    }

    CraftMetaCompass(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
        super(tag, extraHandledDcts);
        CraftMetaCompass.getOrEmpty(tag, LODESTONE_TARGET).ifPresent(lodestoneTarget -> {
            this.tracker = lodestoneTarget;
        });
    }

    CraftMetaCompass(Map<String, Object> map) {
        super(map);
        String lodestoneWorldKey = SerializableMeta.getString(map, CraftMetaCompass.LODESTONE_POS_WORLD.BUKKIT, true);
        if (lodestoneWorldKey != null) {
            ResourceKey<Level> lodestoneWorld = ResourceKey.create(Registries.DIMENSION, Identifier.tryParse(lodestoneWorldKey));
            int lodestoneX = (Integer)map.get(CraftMetaCompass.LODESTONE_POS_X.BUKKIT);
            int lodestoneY = (Integer)map.get(CraftMetaCompass.LODESTONE_POS_Y.BUKKIT);
            int lodestoneZ = (Integer)map.get(CraftMetaCompass.LODESTONE_POS_Z.BUKKIT);
            this.tracker = new LodestoneTracker(Optional.of(new GlobalPos(lodestoneWorld, new BlockPos(lodestoneX, lodestoneY, lodestoneZ))), true);
        } else {
            Location lodestone = SerializableMeta.getObject(Location.class, map, CraftMetaCompass.LODESTONE_POS.BUKKIT, true);
            if (lodestone != null && lodestone.getWorld() != null) {
                this.setLodestone(lodestone);
            }
        }
        Optional<Boolean> tracked = SerializableMeta.getObjectOptionally(Boolean.class, map, CraftMetaCompass.LODESTONE_TRACKED.BUKKIT, true);
        Optional trackedPos = this.tracker != null ? this.tracker.target() : Optional.empty();
        tracked.ifPresent(isTracked -> {
            this.tracker = new LodestoneTracker(trackedPos, (boolean)isTracked);
        });
    }

    @Override
    void applyToItem(CraftMetaItem.Applicator tag) {
        super.applyToItem(tag);
        if (this.tracker != null) {
            tag.put(LODESTONE_TARGET, this.tracker);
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
        CraftMetaCompass clone = (CraftMetaCompass)super.clone();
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
        ServerLevel level = MinecraftServer.getServer().getLevel(this.tracker.target().get().dimension());
        CraftWorld world = level != null ? level.getWorld() : null;
        return CraftLocation.toBukkit((Vec3i)this.tracker.target().get().pos(), (World)world);
    }

    @Override
    public void setLodestone(Location lodestone) {
        Preconditions.checkArgument(lodestone == null || lodestone.getWorld() != null, "world is null");
        if (lodestone == null) {
            if (this.tracker != null) {
                this.tracker = new LodestoneTracker(Optional.empty(), this.tracker.tracked());
            }
        } else {
            GlobalPos pos = GlobalPos.of(((CraftWorld)lodestone.getWorld()).getHandle().dimension(), CraftLocation.toBlockPosition(lodestone));
            boolean tracked = this.tracker == null || this.tracker.tracked();
            this.tracker = new LodestoneTracker(Optional.of(pos), tracked);
        }
    }

    @Override
    public boolean isLodestoneTracked() {
        return this.tracker != null && this.tracker.tracked();
    }

    @Override
    public void setLodestoneTracked(boolean tracked) {
        Optional<GlobalPos> trackedPos = this.tracker != null ? this.tracker.target() : Optional.empty();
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
        int original;
        int hash = original = super.applyHash();
        if (this.isLodestoneCompass()) {
            hash = 73 * hash + this.tracker.hashCode();
        }
        return original != hash ? CraftMetaCompass.class.hashCode() ^ hash : hash;
    }

    @Override
    boolean equalsCommon(CraftMetaItem meta) {
        if (!super.equalsCommon(meta)) {
            return false;
        }
        if (meta instanceof CraftMetaCompass) {
            CraftMetaCompass other = (CraftMetaCompass)meta;
            return Objects.equals(this.tracker, other.tracker);
        }
        return true;
    }

    @Override
    boolean notUncommon(CraftMetaItem meta) {
        return super.notUncommon(meta) && (meta instanceof CraftMetaCompass || this.isCompassEmpty());
    }

    @Override
    ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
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
}

