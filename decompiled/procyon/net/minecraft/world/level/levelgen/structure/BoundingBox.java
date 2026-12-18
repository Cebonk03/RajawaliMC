// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import java.util.stream.IntStream;
import com.google.common.base.MoreObjects;
import java.util.Iterator;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import org.slf4j.Logger;

public class BoundingBox
{
    private static final Logger LOGGER;
    public static final Codec<BoundingBox> CODEC;
    public static final StreamCodec<ByteBuf, BoundingBox> STREAM_CODEC;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;
    
    public BoundingBox(final BlockPos pos) {
        this(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
    }
    
    public BoundingBox(final int minX, final int minY, final int minZ, final int maxX, final int maxY, final int maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
        if (maxX < minX || maxY < minY || maxZ < minZ) {
            Util.logAndPauseIfInIde("Invalid bounding box data, inverted bounds for: " + String.valueOf(this));
            this.minX = Math.min(minX, maxX);
            this.minY = Math.min(minY, maxY);
            this.minZ = Math.min(minZ, maxZ);
            this.maxX = Math.max(minX, maxX);
            this.maxY = Math.max(minY, maxY);
            this.maxZ = Math.max(minZ, maxZ);
        }
    }
    
    public static BoundingBox fromCorners(final Vec3i first, final Vec3i second) {
        return new BoundingBox(Math.min(first.getX(), second.getX()), Math.min(first.getY(), second.getY()), Math.min(first.getZ(), second.getZ()), Math.max(first.getX(), second.getX()), Math.max(first.getY(), second.getY()), Math.max(first.getZ(), second.getZ()));
    }
    
    public static BoundingBox infinite() {
        return new BoundingBox(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);
    }
    
    public static BoundingBox orientBox(final int structureMinX, final int structureMinY, final int structureMinZ, final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final Direction facing) {
        switch (facing) {
            default: {
                return new BoundingBox(structureMinX + xMin, structureMinY + yMin, structureMinZ + zMin, structureMinX + xMax - 1 + xMin, structureMinY + yMax - 1 + yMin, structureMinZ + zMax - 1 + zMin);
            }
            case NORTH: {
                return new BoundingBox(structureMinX + xMin, structureMinY + yMin, structureMinZ - zMax + 1 + zMin, structureMinX + xMax - 1 + xMin, structureMinY + yMax - 1 + yMin, structureMinZ + zMin);
            }
            case WEST: {
                return new BoundingBox(structureMinX - zMax + 1 + zMin, structureMinY + yMin, structureMinZ + xMin, structureMinX + zMin, structureMinY + yMax - 1 + yMin, structureMinZ + xMax - 1 + xMin);
            }
            case EAST: {
                return new BoundingBox(structureMinX + zMin, structureMinY + yMin, structureMinZ + xMin, structureMinX + zMax - 1 + zMin, structureMinY + yMax - 1 + yMin, structureMinZ + xMax - 1 + xMin);
            }
        }
    }
    
    public Stream<ChunkPos> intersectingChunks() {
        final int sectionPosMinX = SectionPos.blockToSectionCoord(this.minX());
        final int sectionPosMinZ = SectionPos.blockToSectionCoord(this.minZ());
        final int sectionPosMaxX = SectionPos.blockToSectionCoord(this.maxX());
        final int sectionPosMaxZ = SectionPos.blockToSectionCoord(this.maxZ());
        return ChunkPos.rangeClosed(new ChunkPos(sectionPosMinX, sectionPosMinZ), new ChunkPos(sectionPosMaxX, sectionPosMaxZ));
    }
    
    public boolean intersects(final BoundingBox box) {
        return this.maxX >= box.minX && this.minX <= box.maxX && this.maxZ >= box.minZ && this.minZ <= box.maxZ && this.maxY >= box.minY && this.minY <= box.maxY;
    }
    
    public boolean intersects(final int minX, final int minZ, final int maxX, final int maxZ) {
        return this.maxX >= minX && this.minX <= maxX && this.maxZ >= minZ && this.minZ <= maxZ;
    }
    
    public static Optional<BoundingBox> encapsulatingPositions(final Iterable<BlockPos> positions) {
        final Iterator<BlockPos> iterator = positions.iterator();
        if (!iterator.hasNext()) {
            return Optional.empty();
        }
        final BoundingBox boundingBox = new BoundingBox(iterator.next());
        final Iterator<BlockPos> iterator2 = iterator;
        final BoundingBox obj = boundingBox;
        Objects.requireNonNull(obj);
        iterator2.forEachRemaining(obj::encapsulate);
        return Optional.of(boundingBox);
    }
    
    public static Optional<BoundingBox> encapsulatingBoxes(final Iterable<BoundingBox> boxes) {
        final Iterator<BoundingBox> iterator = boxes.iterator();
        if (!iterator.hasNext()) {
            return Optional.empty();
        }
        final BoundingBox boundingBox = iterator.next();
        final BoundingBox boundingBox2 = new BoundingBox(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
        final Iterator<BoundingBox> iterator2 = iterator;
        final BoundingBox obj = boundingBox2;
        Objects.requireNonNull(obj);
        iterator2.forEachRemaining(obj::encapsulate);
        return Optional.of(boundingBox2);
    }
    
    @Deprecated
    public BoundingBox encapsulate(final BoundingBox box) {
        this.minX = Math.min(this.minX, box.minX);
        this.minY = Math.min(this.minY, box.minY);
        this.minZ = Math.min(this.minZ, box.minZ);
        this.maxX = Math.max(this.maxX, box.maxX);
        this.maxY = Math.max(this.maxY, box.maxY);
        this.maxZ = Math.max(this.maxZ, box.maxZ);
        return this;
    }
    
    public static BoundingBox encapsulating(final BoundingBox box1, final BoundingBox box2) {
        return new BoundingBox(Math.min(box1.minX, box2.minX), Math.min(box1.minY, box2.minY), Math.min(box1.minZ, box2.minZ), Math.max(box1.maxX, box2.maxX), Math.max(box1.maxY, box2.maxY), Math.max(box1.maxZ, box2.maxZ));
    }
    
    @Deprecated
    public BoundingBox encapsulate(final BlockPos pos) {
        this.minX = Math.min(this.minX, pos.getX());
        this.minY = Math.min(this.minY, pos.getY());
        this.minZ = Math.min(this.minZ, pos.getZ());
        this.maxX = Math.max(this.maxX, pos.getX());
        this.maxY = Math.max(this.maxY, pos.getY());
        this.maxZ = Math.max(this.maxZ, pos.getZ());
        return this;
    }
    
    @Deprecated
    public BoundingBox move(final int x, final int y, final int z) {
        this.minX += x;
        this.minY += y;
        this.minZ += z;
        this.maxX += x;
        this.maxY += y;
        this.maxZ += z;
        return this;
    }
    
    @Deprecated
    public BoundingBox move(final Vec3i vector) {
        return this.move(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public BoundingBox moved(final int x, final int y, final int z) {
        return new BoundingBox(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }
    
    public BoundingBox inflatedBy(final int value) {
        return this.inflatedBy(value, value, value);
    }
    
    public BoundingBox inflatedBy(final int x, final int y, final int z) {
        return new BoundingBox(this.minX() - x, this.minY() - y, this.minZ() - z, this.maxX() + x, this.maxY() + y, this.maxZ() + z);
    }
    
    public boolean isInside(final Vec3i vector) {
        return this.isInside(vector.getX(), vector.getY(), vector.getZ());
    }
    
    public boolean isInside(final int x, final int y, final int z) {
        return x >= this.minX && x <= this.maxX && z >= this.minZ && z <= this.maxZ && y >= this.minY && y <= this.maxY;
    }
    
    public Vec3i getLength() {
        return new Vec3i(this.maxX - this.minX, this.maxY - this.minY, this.maxZ - this.minZ);
    }
    
    public int getXSpan() {
        return this.maxX - this.minX + 1;
    }
    
    public int getYSpan() {
        return this.maxY - this.minY + 1;
    }
    
    public int getZSpan() {
        return this.maxZ - this.minZ + 1;
    }
    
    public BlockPos getCenter() {
        return new BlockPos(this.minX + (this.maxX - this.minX + 1) / 2, this.minY + (this.maxY - this.minY + 1) / 2, this.minZ + (this.maxZ - this.minZ + 1) / 2);
    }
    
    public void forAllCorners(final Consumer<BlockPos> pos) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        pos.accept(mutableBlockPos.set(this.maxX, this.maxY, this.maxZ));
        pos.accept(mutableBlockPos.set(this.minX, this.maxY, this.maxZ));
        pos.accept(mutableBlockPos.set(this.maxX, this.minY, this.maxZ));
        pos.accept(mutableBlockPos.set(this.minX, this.minY, this.maxZ));
        pos.accept(mutableBlockPos.set(this.maxX, this.maxY, this.minZ));
        pos.accept(mutableBlockPos.set(this.minX, this.maxY, this.minZ));
        pos.accept(mutableBlockPos.set(this.maxX, this.minY, this.minZ));
        pos.accept(mutableBlockPos.set(this.minX, this.minY, this.minZ));
    }
    
    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("minX", this.minX).add("minY", this.minY).add("minZ", this.minZ).add("maxX", this.maxX).add("maxY", this.maxY).add("maxZ", this.maxZ).toString();
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final BoundingBox boundingBox) {
                if (this.minX == boundingBox.minX && this.minY == boundingBox.minY && this.minZ == boundingBox.minZ && this.maxX == boundingBox.maxX && this.maxY == boundingBox.maxY && this.maxZ == boundingBox.maxZ) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
    
    public int minX() {
        return this.minX;
    }
    
    public int minY() {
        return this.minY;
    }
    
    public int minZ() {
        return this.minZ;
    }
    
    public int maxX() {
        return this.maxX;
    }
    
    public int maxY() {
        return this.maxY;
    }
    
    public int maxZ() {
        return this.maxZ;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = Codec.INT_STREAM.comapFlatMap(stream -> Util.fixedSize(stream, 6).map(ints -> new BoundingBox(ints[0], ints[1], ints[2], ints[3], ints[4], ints[5])), boundingBox -> IntStream.of(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ)).stable();
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, boundingBox -> new BlockPos(boundingBox.minX, boundingBox.minY, boundingBox.minZ), (StreamCodec<? super ByteBuf, BlockPos>)BlockPos.STREAM_CODEC, boundingBox -> new BlockPos(boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ), (blockPos, blockPos1) -> new BoundingBox(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos1.getX(), blockPos1.getY(), blockPos1.getZ()));
    }
}
