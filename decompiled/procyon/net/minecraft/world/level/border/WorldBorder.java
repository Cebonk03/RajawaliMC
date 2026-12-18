// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.border;

import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import io.papermc.paper.event.world.border.WorldBorderBoundsChangeFinishEvent;
import net.minecraft.util.datafix.DataFixTypes;
import java.util.function.Function;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.event.world.border.WorldBorderBoundsChangeEvent;
import java.util.Iterator;
import io.papermc.paper.event.world.border.WorldBorderCenterChangeEvent;
import org.bukkit.World;
import org.bukkit.Location;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.Vec3;
import com.google.common.collect.Lists;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.List;
import net.minecraft.world.level.saveddata.SavedDataType;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.saveddata.SavedData;

public class WorldBorder extends SavedData
{
    public static final double MAX_SIZE = 5.9999968E7;
    public static final double MAX_CENTER_COORDINATE = 2.9999984E7;
    public static final Codec<WorldBorder> CODEC;
    public static final SavedDataType<WorldBorder> TYPE;
    private final Settings settings;
    private boolean initialized;
    private final List<BorderChangeListener> listeners;
    double damagePerBlock;
    double safeZone;
    int warningTime;
    int warningBlocks;
    double centerX;
    double centerZ;
    int absoluteMaxSize;
    public BorderExtent extent;
    public ServerLevel world;
    private int lastTick;
    private final BlockPos.MutableBlockPos mutPos;
    
    public WorldBorder() {
        this(Settings.DEFAULT);
    }
    
    public WorldBorder(final Settings settings) {
        this.listeners = (List<BorderChangeListener>)Lists.newArrayList();
        this.damagePerBlock = 0.2;
        this.safeZone = 5.0;
        this.warningTime = 15;
        this.warningBlocks = 5;
        this.absoluteMaxSize = 29999984;
        this.extent = new StaticBorderExtent(5.9999968E7);
        this.lastTick = -1;
        this.mutPos = new BlockPos.MutableBlockPos();
        this.settings = settings;
    }
    
    public boolean isWithinBounds(final int minBlockX, final int minBlockZ, final int maxBlockX, final int maxBlockZ) {
        return this.isWithinBounds(minBlockX, minBlockZ) && this.isWithinBounds(maxBlockX, maxBlockZ);
    }
    
    public boolean isWithinBounds(final BlockPos pos) {
        return this.isWithinBounds(pos.getX(), pos.getZ());
    }
    
    public boolean isWithinBounds(final Vec3 pos) {
        return this.isWithinBounds(pos.x, pos.z);
    }
    
    public boolean isWithinBounds(final ChunkAccess chunkPos) {
        return this.isWithinBounds(chunkPos.minBlockX, chunkPos.minBlockZ) && this.isWithinBounds(chunkPos.maxBlockX, chunkPos.maxBlockZ);
    }
    
    public boolean isWithinBounds(final ChunkPos chunkPos) {
        return this.isWithinBounds(chunkPos.getMinBlockX(), chunkPos.getMinBlockZ()) && this.isWithinBounds(chunkPos.getMaxBlockX(), chunkPos.getMaxBlockZ());
    }
    
    public boolean isBlockInBounds(final int x, final int z) {
        this.mutPos.set(x, 64, z);
        return this.isWithinBounds(this.mutPos);
    }
    
    public boolean isChunkInBounds(final int chunkX, final int chunkZ) {
        this.mutPos.set((chunkX << 4) + 15, 64, (chunkZ << 4) + 15);
        return this.isWithinBounds(this.mutPos);
    }
    
    public boolean isWithinBounds(final AABB box) {
        return this.isWithinBounds(box.minX, box.minZ, box.maxX - 9.999999747378752E-6, box.maxZ - 9.999999747378752E-6);
    }
    
    private boolean isWithinBounds(final double x1, final double z1, final double x2, final double z2) {
        return this.isWithinBounds(x1, z1) && this.isWithinBounds(x2, z2);
    }
    
    public boolean isWithinBounds(final double x, final double z) {
        return x >= this.getMinX() && x < this.getMaxX() && z >= this.getMinZ() && z < this.getMaxZ();
    }
    
    public boolean isWithinBounds(final double x, final double z, final double offset) {
        return x >= this.getMinX() - offset && x < this.getMaxX() + offset && z >= this.getMinZ() - offset && z < this.getMaxZ() + offset;
    }
    
    public BlockPos clampToBounds(final BlockPos pos) {
        return this.clampToBounds(pos.getX(), pos.getY(), pos.getZ());
    }
    
    public BlockPos clampToBounds(final Vec3 pos) {
        return this.clampToBounds(pos.x(), pos.y(), pos.z());
    }
    
    public BlockPos clampToBounds(final double x, final double y, final double z) {
        return BlockPos.containing(this.clampVec3ToBound(x, y, z));
    }
    
    public Vec3 clampVec3ToBound(final Vec3 vec3) {
        return this.clampVec3ToBound(vec3.x, vec3.y, vec3.z);
    }
    
    public Vec3 clampVec3ToBound(final double x, final double y, final double z) {
        return new Vec3(Mth.clamp(x, this.getMinX(), this.getMaxX() - 9.999999747378752E-6), y, Mth.clamp(z, this.getMinZ(), this.getMaxZ() - 9.999999747378752E-6));
    }
    
    public double getDistanceToBorder(final Entity entity) {
        return this.getDistanceToBorder(entity.getX(), entity.getZ());
    }
    
    public VoxelShape getCollisionShape() {
        return this.extent.getCollisionShape();
    }
    
    public double getDistanceToBorder(final double x, final double z) {
        final double d = z - this.getMinZ();
        final double d2 = this.getMaxZ() - z;
        final double d3 = x - this.getMinX();
        final double d4 = this.getMaxX() - x;
        double min = Math.min(d3, d4);
        min = Math.min(min, d);
        return Math.min(min, d2);
    }
    
    public boolean isInsideCloseToBorder(final Entity entity, final AABB bounds) {
        final double max = Math.max(Mth.absMax(bounds.getXsize(), bounds.getZsize()), 1.0);
        return this.getDistanceToBorder(entity) < max * 2.0 && this.isWithinBounds(entity.getX(), entity.getZ(), max);
    }
    
    public BorderStatus getStatus() {
        return this.extent.getStatus();
    }
    
    public double getMinX() {
        return this.getMinX(0.0f);
    }
    
    public double getMinX(final float partialTick) {
        return this.extent.getMinX(partialTick);
    }
    
    public double getMinZ() {
        return this.getMinZ(0.0f);
    }
    
    public double getMinZ(final float partialTick) {
        return this.extent.getMinZ(partialTick);
    }
    
    public double getMaxX() {
        return this.getMaxX(0.0f);
    }
    
    public double getMaxX(final float partialTick) {
        return this.extent.getMaxX(partialTick);
    }
    
    public double getMaxZ() {
        return this.getMaxZ(0.0f);
    }
    
    public double getMaxZ(final float partialTick) {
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
            final WorldBorderCenterChangeEvent event = new WorldBorderCenterChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), new Location(this.world.getWorld(), this.getCenterX(), 0.0, this.getCenterZ()), new Location(this.world.getWorld(), x, 0.0, z));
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
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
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
            final WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE, this.getSize(), size, 0L);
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
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetSize(this, size);
        }
    }
    
    public void lerpSizeBetween(final double oldSize, double newSize, long time, final long startTime) {
        if (this.world != null) {
            WorldBorderBoundsChangeEvent.Type type;
            if (oldSize == newSize) {
                type = WorldBorderBoundsChangeEvent.Type.INSTANT_MOVE;
            }
            else {
                type = WorldBorderBoundsChangeEvent.Type.STARTED_MOVE;
            }
            final WorldBorderBoundsChangeEvent event = new WorldBorderBoundsChangeEvent(this.world.getWorld(), this.world.getWorld().getWorldBorder(), type, oldSize, newSize, time);
            if (!event.callEvent()) {
                return;
            }
            newSize = event.getNewSize();
            time = event.getDurationTicks();
        }
        this.extent = ((oldSize == newSize) ? new StaticBorderExtent(newSize) : new MovingBorderExtent(oldSize, newSize, time, startTime));
        this.setDirty();
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onLerpSize(this, oldSize, newSize, time, startTime);
        }
    }
    
    protected List<BorderChangeListener> getListeners() {
        return (List<BorderChangeListener>)Lists.newArrayList((Iterable<?>)this.listeners);
    }
    
    public void addListener(final BorderChangeListener listener) {
        if (this.listeners.contains(listener)) {
            return;
        }
        this.listeners.add(listener);
    }
    
    public void removeListener(final BorderChangeListener listener) {
        this.listeners.remove(listener);
    }
    
    public void setAbsoluteMaxSize(final int size) {
        this.absoluteMaxSize = size;
        this.extent.onAbsoluteMaxSizeChange();
    }
    
    public int getAbsoluteMaxSize() {
        return this.absoluteMaxSize;
    }
    
    public double getSafeZone() {
        return this.safeZone;
    }
    
    public void setSafeZone(final double safeZone) {
        this.safeZone = safeZone;
        this.setDirty();
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetSafeZone(this, safeZone);
        }
    }
    
    public double getDamagePerBlock() {
        return this.damagePerBlock;
    }
    
    public void setDamagePerBlock(final double damagePerBlock) {
        this.damagePerBlock = damagePerBlock;
        this.setDirty();
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetDamagePerBlock(this, damagePerBlock);
        }
    }
    
    public double getLerpSpeed() {
        return this.extent.getLerpSpeed();
    }
    
    public int getWarningTime() {
        return this.warningTime;
    }
    
    public void setWarningTime(final int warningTime) {
        this.warningTime = warningTime;
        this.setDirty();
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
            borderChangeListener.onSetWarningTime(this, warningTime);
        }
    }
    
    public int getWarningBlocks() {
        return this.warningBlocks;
    }
    
    public void setWarningBlocks(final int warningBlocks) {
        this.warningBlocks = warningBlocks;
        this.setDirty();
        for (final BorderChangeListener borderChangeListener : this.getListeners()) {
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
    
    public void applyInitialSettings(final long lerpBegin) {
        if (!this.initialized) {
            this.setCenter(this.settings.centerX(), this.settings.centerZ());
            this.setDamagePerBlock(this.settings.damagePerBlock());
            this.setSafeZone(this.settings.safeZone());
            this.setWarningBlocks(this.settings.warningBlocks());
            this.setWarningTime(this.settings.warningTime());
            if (this.settings.lerpTime() > 0L) {
                this.lerpSizeBetween(this.settings.size(), this.settings.lerpTarget(), this.settings.lerpTime(), lerpBegin);
            }
            else {
                this.setSize(this.settings.size());
            }
            this.initialized = true;
        }
    }
    
    public void applySettings(final Settings settings) {
        this.setCenter(settings.centerX(), settings.centerZ());
        this.setDamagePerBlock(settings.damagePerBlock());
        this.setSafeZone(settings.safeZone());
        this.setWarningBlocks(settings.warningBlocks());
        this.setWarningTime(settings.warningTime());
        if (settings.lerpTime() > 0L) {
            final long startTime = (this.world != null) ? this.world.getGameTime() : 0L;
            this.lerpSizeBetween(settings.size(), settings.lerpTarget(), settings.lerpTime(), startTime);
        }
        else {
            this.setSize(settings.size());
        }
    }
    
    static {
        CODEC = Settings.CODEC.xmap((Function<? super Settings, ? extends WorldBorder>)WorldBorder::new, (Function<? super WorldBorder, ? extends Settings>)Settings::new);
        TYPE = new SavedDataType<WorldBorder>("world_border", WorldBorder::new, WorldBorder.CODEC, DataFixTypes.SAVED_DATA_WORLD_BORDER);
    }
    
    public interface BorderExtent
    {
        double getMinX(final float p0);
        
        double getMaxX(final float p0);
        
        double getMinZ(final float p0);
        
        double getMaxZ(final float p0);
        
        double getSize();
        
        double getLerpSpeed();
        
        long getLerpTime();
        
        double getLerpTarget();
        
        BorderStatus getStatus();
        
        void onAbsoluteMaxSizeChange();
        
        void onCenterChange();
        
        BorderExtent update();
        
        VoxelShape getCollisionShape();
        
        default long getIdentifier() {
            return Long.MIN_VALUE;
        }
        
        default boolean isMoving() {
            return true;
        }
    }
    
    class MovingBorderExtent implements BorderExtent
    {
        private final double from;
        private final double to;
        private final long lerpEnd;
        private final long lerpBegin;
        private final double lerpDuration;
        private long lerpProgress;
        private double size;
        private double previousSize;
        
        MovingBorderExtent(final double from, final double to, final long lerpDuration, final long lerpBegin) {
            this.from = from;
            this.to = to;
            this.lerpDuration = (double)lerpDuration;
            this.lerpProgress = lerpDuration;
            this.lerpBegin = lerpBegin;
            this.lerpEnd = this.lerpBegin + lerpDuration;
            final double d = this.calculateSize();
            this.size = d;
            this.previousSize = d;
        }
        
        @Override
        public double getMinX(final float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterX() - Mth.lerp(partialTick, this.getPreviousSize(), this.getSize()) / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
        }
        
        @Override
        public double getMinZ(final float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterZ() - Mth.lerp(partialTick, this.getPreviousSize(), this.getSize()) / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
        }
        
        @Override
        public double getMaxX(final float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterX() + Mth.lerp(partialTick, this.getPreviousSize(), this.getSize()) / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
        }
        
        @Override
        public double getMaxZ(final float partialTick) {
            return Mth.clamp(WorldBorder.this.getCenterZ() + Mth.lerp(partialTick, this.getPreviousSize(), this.getSize()) / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
        }
        
        @Override
        public double getSize() {
            return this.size;
        }
        
        public double getPreviousSize() {
            return this.previousSize;
        }
        
        private double calculateSize() {
            final double d = (this.lerpDuration - this.lerpProgress) / this.lerpDuration;
            return (d < 1.0) ? Mth.lerp(d, this.from, this.to) : this.to;
        }
        
        @Override
        public double getLerpSpeed() {
            return Math.abs(this.from - this.to) / (this.lerpEnd - this.lerpBegin);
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
            return (this.to < this.from) ? BorderStatus.SHRINKING : BorderStatus.GROWING;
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
                return new StaticBorderExtent(this.to);
            }
            return this;
        }
        
        @Override
        public VoxelShape getCollisionShape() {
            return Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ(0.0f)), Math.ceil(this.getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
        }
    }
    
    record Settings(double centerX, double centerZ, double damagePerBlock, double safeZone, int warningBlocks, int warningTime, double size, long lerpTime, double lerpTarget) {
        public static final Settings DEFAULT;
        public static final Codec<Settings> CODEC;
        
        public Settings(final WorldBorder border) {
            this(border.centerX, border.centerZ, border.damagePerBlock, border.safeZone, border.warningBlocks, border.warningTime, border.extent.getSize(), border.extent.getLerpTime(), border.extent.getLerpTarget());
        }
        
        static {
            DEFAULT = new Settings(0.0, 0.0, 0.2, 5.0, 5, 300, 5.9999968E7, 0L, 0.0);
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_x").forGetter(Settings::centerX), Codec.doubleRange(-2.9999984E7, 2.9999984E7).fieldOf("center_z").forGetter(Settings::centerZ), Codec.DOUBLE.fieldOf("damage_per_block").forGetter(Settings::damagePerBlock), Codec.DOUBLE.fieldOf("safe_zone").forGetter(Settings::safeZone), Codec.INT.fieldOf("warning_blocks").forGetter(Settings::warningBlocks), Codec.INT.fieldOf("warning_time").forGetter(Settings::warningTime), Codec.DOUBLE.fieldOf("size").forGetter(Settings::size), Codec.LONG.fieldOf("lerp_time").forGetter(Settings::lerpTime), Codec.DOUBLE.fieldOf("lerp_target").forGetter(Settings::lerpTarget)).apply(instance, Settings::new));
        }
    }
    
    class StaticBorderExtent implements BorderExtent
    {
        private final double size;
        private double minX;
        private double minZ;
        private double maxX;
        private double maxZ;
        private VoxelShape shape;
        private long identifier;
        
        public StaticBorderExtent(final double size) {
            this.size = size;
            this.updateBox();
        }
        
        @Override
        public double getMinX(final float partialTick) {
            return this.minX;
        }
        
        @Override
        public double getMaxX(final float partialTick) {
            return this.maxX;
        }
        
        @Override
        public double getMinZ(final float partialTick) {
            return this.minZ;
        }
        
        @Override
        public double getMaxZ(final float partialTick) {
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
            this.minX = Mth.clamp(WorldBorder.this.getCenterX() - this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
            this.minZ = Mth.clamp(WorldBorder.this.getCenterZ() - this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
            this.maxX = Mth.clamp(WorldBorder.this.getCenterX() + this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
            this.maxZ = Mth.clamp(WorldBorder.this.getCenterZ() + this.size / 2.0, -WorldBorder.this.absoluteMaxSize, WorldBorder.this.absoluteMaxSize);
            this.shape = Shapes.join(Shapes.INFINITY, Shapes.box(Math.floor(this.getMinX(0.0f)), Double.NEGATIVE_INFINITY, Math.floor(this.getMinZ(0.0f)), Math.ceil(this.getMaxX(0.0f)), Double.POSITIVE_INFINITY, Math.ceil(this.getMaxZ(0.0f))), BooleanOp.ONLY_FIRST);
            this.identifier = computeIdentifier(this.size, WorldBorder.this.centerX, WorldBorder.this.centerZ);
        }
        
        private static long computeIdentifier(final double size, final double centerX, final double centerZ) {
            long hash = 1469598103934665603L;
            hash ^= Double.doubleToRawLongBits(size);
            hash *= 1099511628211L;
            hash ^= Double.doubleToRawLongBits(centerX);
            hash *= 1099511628211L;
            hash ^= Double.doubleToRawLongBits(centerZ);
            hash *= 1099511628211L;
            return hash;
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
}
