/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.border;

import com.google.common.collect.Lists;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent;
import io.papermc.paper.event.world.border.WorldBorderBoundsChangeFinishEvent;
import io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.border.BorderChangeListener;
import net.minecraft.world.level.border.BorderStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.Location;
import org.jspecify.annotations.Nullable;

public class WorldBorder
extends SavedData {
    public static final double MAX_SIZE = 5.9999968E7;
    public static final double MAX_CENTER_COORDINATE = 2.9999984E7;
    public static final Codec<WorldBorder> CODEC = Settings.CODEC.xmap(WorldBorder::new, Settings::new);
    public static final SavedDataType<WorldBorder> TYPE = new SavedDataType<WorldBorder>("world_border", WorldBorder::new, CODEC, DataFixTypes.SAVED_DATA_WORLD_BORDER);
    private final Settings settings;
    private boolean initialized;
    private final List<BorderChangeListener> listeners = Lists.newArrayList();
    double damagePerBlock = 0.2;
    double safeZone = 5.0;
    int warningTime = 15;
    int warningBlocks = 5;
    double centerX;
    double centerZ;
    int absoluteMaxSize = 29999984;
    public BorderExtent extent = new StaticBorderExtent(5.9999968E7);
    public @Nullable ServerLevel world;
    private int lastTick = -1;
    private final BlockPos.MutableBlockPos mutPos = new BlockPos.MutableBlockPos();
    private static transient /* synthetic */ String zkivyZgwgT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public WorldBorder() {
        this(Settings.DEFAULT);
    }

    public WorldBorder(Settings settings) {
        this.settings = settings;
    }

    public boolean isWithinBounds(int minBlockX, int minBlockZ, int maxBlockX, int maxBlockZ) {
        return this.isWithinBounds(minBlockX, minBlockZ) && this.isWithinBounds(maxBlockX, maxBlockZ);
    }

    public boolean isWithinBounds(BlockPos pos) {
        return this.isWithinBounds(pos.getX(), pos.getZ());
    }

    public boolean isWithinBounds(Vec3 pos) {
        return this.isWithinBounds(pos.x, pos.z);
    }

    public boolean isWithinBounds(ChunkAccess chunkPos) {
        return this.isWithinBounds(chunkPos.minBlockX, chunkPos.minBlockZ) && this.isWithinBounds(chunkPos.maxBlockX, chunkPos.maxBlockZ);
    }

    public boolean isWithinBounds(ChunkPos chunkPos) {
        return this.isWithinBounds(chunkPos.getMinBlockX(), chunkPos.getMinBlockZ()) && this.isWithinBounds(chunkPos.getMaxBlockX(), chunkPos.getMaxBlockZ());
    }

    public boolean isBlockInBounds(int x, int z) {
        this.mutPos.set(x, 64, z);
        return this.isWithinBounds(this.mutPos);
    }

    public boolean isChunkInBounds(int chunkX, int chunkZ) {
        this.mutPos.set((chunkX << 4) + 15, 64, (chunkZ << 4) + 15);
        return this.isWithinBounds(this.mutPos);
    }

    public boolean isWithinBounds(AABB box) {
        return this.isWithinBounds(box.minX, box.minZ, box.maxX - (double)1.0E-5f, box.maxZ - (double)1.0E-5f);
    }

    private boolean isWithinBounds(double x1, double z1, double x2, double z2) {
        return this.isWithinBounds(x1, z1) && this.isWithinBounds(x2, z2);
    }

    public boolean isWithinBounds(double x, double z) {
        return x >= this.getMinX() && x < this.getMaxX() && z >= this.getMinZ() && z < this.getMaxZ();
    }

    public boolean isWithinBounds(double x, double z, double offset) {
        return x >= this.getMinX() - offset && x < this.getMaxX() + offset && z >= this.getMinZ() - offset && z < this.getMaxZ() + offset;
    }

    public BlockPos clampToBounds(BlockPos pos) {
        return this.clampToBounds(pos.getX(), pos.getY(), pos.getZ());
    }

    public BlockPos clampToBounds(Vec3 pos) {
        return this.clampToBounds(pos.x(), pos.y(), pos.z());
    }

    public BlockPos clampToBounds(double x, double y, double z) {
        return BlockPos.containing(this.clampVec3ToBound(x, y, z));
    }

    public Vec3 clampVec3ToBound(Vec3 vec3) {
        return this.clampVec3ToBound(vec3.x, vec3.y, vec3.z);
    }

    public Vec3 clampVec3ToBound(double x, double y, double z) {
        return new Vec3(Mth.clamp(x, this.getMinX(), this.getMaxX() - (double)1.0E-5f), y, Mth.clamp(z, this.getMinZ(), this.getMaxZ() - (double)1.0E-5f));
    }

    public double getDistanceToBorder(Entity entity) {
        return this.getDistanceToBorder(entity.getX(), entity.getZ());
    }

    public VoxelShape getCollisionShape() {
        return this.extent.getCollisionShape();
    }

    public double getDistanceToBorder(double x, double z) {
        double d = z - this.getMinZ();
        double d1 = this.getMaxZ() - z;
        double d2 = x - this.getMinX();
        double d3 = this.getMaxX() - x;
        double min = Math.min(d2, d3);
        min = Math.min(min, d);
        return Math.min(min, d1);
    }

    public boolean isInsideCloseToBorder(Entity entity, AABB bounds) {
        double max = Math.max(Mth.absMax(bounds.getXsize(), bounds.getZsize()), 1.0);
        return this.getDistanceToBorder(entity) < max * 2.0 && this.isWithinBounds(entity.getX(), entity.getZ(), max);
    }

    public BorderStatus getStatus() {
        return this.extent.getStatus();
    }

    public double getMinX() {
        return this.getMinX(0.0f);
    }

    public double getMinX(float partialTick) {
        return this.extent.getMinX(partialTick);
    }

    public double getMinZ() {
        return this.getMinZ(0.0f);
    }

    public double getMinZ(float partialTick) {
        return this.extent.getMinZ(partialTick);
    }

    public double getMaxX() {
        return this.getMaxX(0.0f);
    }

    public double getMaxX(float partialTick) {
        return this.extent.getMaxX(partialTick);
    }

    public double getMaxZ() {
        return this.getMaxZ(0.0f);
    }

    public double getMaxZ(float partialTick) {
        return this.extent.getMaxZ(partialTick);
    }

    public double getCenterX() {
        return this.centerX;
    }

    public double getCenterZ() {
        return this.centerZ;
    }

    public void setCenter(double x, double z) {
        if (this.world != null) {
            WorldBorderCenterChangeEvent event = new WorldBorderCenterChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), new Location(this.world.getWorld(), this.getCenterX(), 0.0, this.getCenterZ()), new Location(this.world.getWorld(), x, 0.0, z));
            if (!event.callEvent()) {
                return;
            }
            x = event.getNewCenter().getX();
            z = event.getNewCenter().getZ();
        }
        this.centerX = x;
        this.centerZ = z;
        this.extent.onCenterChange();
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetCenter(this, x, z);
        }
    }

    public double getSize() {
        return this.extent.getSize();
    }

    public long getLerpTime() {
        return this.extent.getLerpTime();
    }

    public double getLerpTarget() {
        return this.extent.getLerpTarget();
    }

    public void setSize(double size) {
        if (this.world != null) {
            WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE, this.getSize(), size, 0L);
            if (!event.callEvent()) {
                return;
            }
            if (event.getType() == WorldBorderBoundsChangeEvent.Type.STARTED_MOVE && event.getDurationTicks() > 0L) {
                this.lerpSizeBetween(event.getOldSize(), event.getNewSize(), event.getDurationTicks(), this.world.getGameTime());
                return;
            }
            size = event.getNewSize();
        }
        this.extent = new StaticBorderExtent(size);
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetSize(this, size);
        }
    }

    public void lerpSizeBetween(double oldSize, double newSize, long time, long startTime) {
        if (this.world != null) {
            WorldBorderBoundsChangeEvent.Type type = oldSize == newSize ? WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE : WorldBorderBoundsChangeEvent.Type.STARTED_MOVE;
            WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), type, oldSize, newSize, time);
            if (!event.callEvent()) {
                return;
            }
            newSize = event.getNewSize();
            time = event.getDurationTicks();
        }
        this.extent = oldSize == newSize ? new StaticBorderExtent(newSize) : new MovingBorderExtent(oldSize, newSize, time, startTime);
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onLerpSize(this, oldSize, newSize, time, startTime);
        }
    }

    protected List<BorderChangeListener> getListeners() {
        return Lists.newArrayList(this.listeners);
    }

    public void addListener(BorderChangeListener listener) {
        if (this.listeners.contains(listener)) {
            return;
        }
        this.listeners.add(listener);
    }

    public void removeListener(BorderChangeListener listener) {
        this.listeners.remove(listener);
    }

    public void setAbsoluteMaxSize(int size) {
        this.absoluteMaxSize = size;
        this.extent.onAbsoluteMaxSizeChange();
    }

    public int getAbsoluteMaxSize() {
        return this.absoluteMaxSize;
    }

    public double getSafeZone() {
        return this.safeZone;
    }

    public void setSafeZone(double safeZone) {
        this.safeZone = safeZone;
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetSafeZone(this, safeZone);
        }
    }

    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }

    public void setDamagePerBlock(double damagePerBlock) {
        this.damagePerBlock = damagePerBlock;
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetDamagePerBlock(this, damagePerBlock);
        }
    }

    public double getLerpSpeed() {
        return this.extent.getLerpSpeed();
    }

    public int getWarningTime() {
        return this.warningTime;
    }

    public void setWarningTime(int warningTime) {
        this.warningTime = warningTime;
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetWarningTime(this, warningTime);
        }
    }

    public int getWarningBlocks() {
        return this.warningBlocks;
    }

    public void setWarningBlocks(int warningBlocks) {
        this.warningBlocks = warningBlocks;
        this.setDirty();
        for (BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetWarningBlocks(this, warningBlocks);
        }
    }

    public void tick() {
        if (this.lastTick == MinecraftServer.currentTick) {
            return;
        }
        this.lastTick = MinecraftServer.currentTick;
        this.extent = this.extent.update();
    }

    public void applyInitialSettings(long lerpBegin) {
        if (!this.initialized) {
            this.setCenter(this.settings.centerX(), this.settings.centerZ());
            this.setDamagePerBlock(this.settings.damagePerBlock());
            this.setSafeZone(this.settings.safeZone());
            this.setWarningBlocks(this.settings.warningBlocks());
            this.setWarningTime(this.settings.warningTime());
            if (this.settings.lerpTime() > 0L) {
                this.lerpSizeBetween(this.settings.size(), this.settings.lerpTarget(), this.settings.lerpTime(), lerpBegin);
            } else {
                this.setSize(this.settings.size());
            }
            this.initialized = true;
        }
    }

    public void applySettings(Settings settings) {
        this.setCenter(settings.centerX(), settings.centerZ());
        this.setDamagePerBlock(settings.damagePerBlock());
        this.setSafeZone(settings.safeZone());
        this.setWarningBlocks(settings.warningBlocks());
        this.setWarningTime(settings.warningTime());
        if (settings.lerpTime() > 0L) {
            long startTime = this.world != null ? this.world.getGameTime() : 0L;
            this.lerpSizeBetween(settings.size(), settings.lerpTarget(), settings.lerpTime(), startTime);
        } else {
            this.setSize(settings.size());
        }
    }

    public record Settings(double centerX, double centerZ, double damagePerBlock, double safeZone, int warningBlocks, int warningTime, double size, long lerpTime, double lerpTarget) {
        public static final Settings DEFAULT = new Settings(0.0, 0.0, 0.2, 5.0, 5, 300, 5.9999968E7, 0L, 0.0);
        public static final Codec<Settings> CODEC = RecordCodecBuilder.create(instance -> instance.group(((MapCodec)Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_x")).forGetter(Settings::centerX), ((MapCodec)Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_z")).forGetter(Settings::centerZ), ((MapCodec)Codec.DOUBLE.fieldOf("damage_per_block")).forGetter(Settings::damagePerBlock), ((MapCodec)Codec.DOUBLE.fieldOf("safe_zone")).forGetter(Settings::safeZone), ((MapCodec)Codec.INT.fieldOf("warning_blocks")).forGetter(Settings::warningBlocks), ((MapCodec)Codec.INT.fieldOf("warning_time")).forGetter(Settings::warningTime), ((MapCodec)Codec.DOUBLE.fieldOf("size")).forGetter(Settings::size), ((MapCodec)Codec.LONG.fieldOf("lerp_time")).forGetter(Settings::lerpTime), ((MapCodec)Codec.DOUBLE.fieldOf("lerp_target")).forGetter(Settings::lerpTarget)).apply((Applicative<Settings, ?>)instance, Settings::new));
        private static transient /* synthetic */ String PgWzIZEjgV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Settings(WorldBorder border) {
            this(border.centerX, border.centerZ, border.damagePerBlock, border.safeZone, border.warningBlocks, border.warningTime, border.extent.getSize(), border.extent.getLerpTime(), border.extent.getLerpTarget());
        }
    }

    class StaticBorderExtent
    implements BorderExtent {
        private final double size;
        private double minX;
        private double minZ;
        private double maxX;
        private double maxZ;
        private VoxelShape shape;
        private long identifier;
        private static transient /* synthetic */ String VMfbBtoliD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public StaticBorderExtent(double size) {
            this.size = size;
            this.updateBox();
        }

        @Override
        public double getMinX(float partialTick) {
            return this.minX;
        }

        @Override
        public double getMaxX(float partialTick) {
            return this.maxX;
        }

        @Override
        public double getMinZ(float partialTick) {
            return this.minZ;
        }

        @Override
        public double getMaxZ(float partialTick) {
            return this.maxZ;
        }

        @Override
        public double getSize() {
            return this.size;
        }

        @Override
        public BorderStatus getStatus() {
            return BorderStatus.STATIONARY;
        }

        @Override
        public double getLerpSpeed() {
            return 0.0;
        }

        @Override
        public long getLerpTime() {
            return 0L;
        }

        @Override
        public double getLerpTarget() {
            return this.size;
        }

        private void updateBox() {
            this.minX = Mth.clamp(WorldBorder.this.getCenterX() - this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.minZ = Mth.clamp(WorldBorder.this.getCenterZ() - this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.maxX = Mth.clamp(WorldBorder.this.getCenterX() + this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.maxZ = Mth.clamp(WorldBorder.this.getCenterZ() + this.size / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
            this.shape = Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ(0.0f)), Math.ceil(this.getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
            this.identifier = StaticBorderExtent.computeIdentifier(this.size, WorldBorder.this.centerX, WorldBorder.this.centerZ);
        }

        private static long computeIdentifier(double size, double centerX, double centerZ) {
            long hash = 1469598103934665603L;
            hash ^= Double.doubleToRawLongBits(size);
            hash *= 1099511628211L;
            hash ^= Double.doubleToRawLongBits(centerX);
            hash *= 1099511628211L;
            hash ^= Double.doubleToRawLongBits(centerZ);
            return hash *= 1099511628211L;
        }

        @Override
        public long getIdentifier() {
            return this.identifier;
        }

        @Override
        public boolean isMoving() {
            return false;
        }

        @Override
        public void onAbsoluteMaxSizeChange() {
            this.updateBox();
        }

        @Override
        public void onCenterChange() {
            this.updateBox();
        }

        @Override
        public BorderExtent update() {
            return this;
        }

        @Override
        public VoxelShape getCollisionShape() {
            return this.shape;
        }
    }

    public static interface BorderExtent {
        public double getMinX(float var1);

        public double getMaxX(float var1);

        public double getMinZ(float var1);

        public double getMaxZ(float var1);

        public double getSize();

        public double getLerpSpeed();

        public long getLerpTime();

        public double getLerpTarget();

        public BorderStatus getStatus();

        public void onAbsoluteMaxSizeChange();

        public void onCenterChange();

        public BorderExtent update();

        public VoxelShape getCollisionShape();

        default public long getIdentifier() {
            return Long.MIN_VALUE;
        }

        default public boolean isMoving() {
            return true;
        }
    }

    class MovingBorderExtent
    implements BorderExtent {
        private final double from;
        private final double to;
        private final long lerpEnd;
        private final long lerpBegin;
        private final double lerpDuration;
        private long lerpProgress;
        private double size;
        private double previousSize;
        private static transient /* synthetic */ String UjkWYUrlns = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        MovingBorderExtent(double from, double to, long lerpDuration, long lerpBegin) {
            double d;
            this.from = from;
            this.to = to;
            this.lerpDuration = lerpDuration;
            this.lerpProgress = lerpDuration;
            this.lerpBegin = lerpBegin;
            this.lerpEnd = this.lerpBegin + lerpDuration;
            this.size = d = this.calculateSize();
            this.previousSize = d;
        }

        @Override
        public double getMinX(float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterX() - Mth.lerp((double)partialTick, this.getPreviousSize(), this.getSize()) / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        @Override
        public double getMinZ(float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterZ() - Mth.lerp((double)partialTick, this.getPreviousSize(), this.getSize()) / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        @Override
        public double getMaxX(float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterX() + Mth.lerp((double)partialTick, this.getPreviousSize(), this.getSize()) / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        @Override
        public double getMaxZ(float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterZ() + Mth.lerp((double)partialTick, this.getPreviousSize(), this.getSize()) / 2.0, (double)(-WorldBorder.this.absoluteMaxSize), (double)WorldBorder.this.absoluteMaxSize);
        }

        @Override
        public double getSize() {
            return this.size;
        }

        public double getPreviousSize() {
            return this.previousSize;
        }

        private double calculateSize() {
            double d = (this.lerpDuration - (double)this.lerpProgress) / this.lerpDuration;
            return d < 1.0 ? Mth.lerp(d, this.from, this.to) : this.to;
        }

        @Override
        public double getLerpSpeed() {
            return Math.abs(this.from - this.to) / (double)(this.lerpEnd - this.lerpBegin);
        }

        @Override
        public long getLerpTime() {
            return this.lerpProgress;
        }

        @Override
        public double getLerpTarget() {
            return this.to;
        }

        @Override
        public BorderStatus getStatus() {
            return this.to < this.from ? BorderStatus.SHRINKING : BorderStatus.GROWING;
        }

        @Override
        public void onCenterChange() {
        }

        @Override
        public void onAbsoluteMaxSizeChange() {
        }

        @Override
        public BorderExtent update() {
            --this.lerpProgress;
            this.previousSize = this.size;
            this.size = this.calculateSize();
            if (this.lerpProgress <= 0L) {
                if (WorldBorder.this.world != null) {
                    new WorldBorderBoundsChangeFinishEvent(WorldBorder.this.world.getWorld(), WorldBorder.this.world.getWorld().getWorldBorder(), this.from, this.to, this.lerpDuration).callEvent();
                }
                WorldBorder.this.setDirty();
                WorldBorder worldBorder = WorldBorder.this;
                Objects.requireNonNull(worldBorder);
                return worldBorder.new StaticBorderExtent(this.to);
            }
            return this;
        }

        @Override
        public VoxelShape getCollisionShape() {
            return Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ(0.0f)), Math.ceil(this.getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
        }
    }
}

