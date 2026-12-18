// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.network.FriendlyByteBuf;
import java.util.Iterator;
import net.minecraft.world.phys.AABB;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

record BlockBox(BlockPos min, BlockPos max) implements Iterable<BlockPos> {
    public static final StreamCodec<ByteBuf, BlockBox> STREAM_CODEC;
    
    public BlockBox(final BlockPos min, final BlockPos max) {
        this.min = BlockPos.min(min, max);
        this.max = BlockPos.max(min, max);
    }
    
    public static BlockBox of(final BlockPos pos) {
        return new BlockBox(pos, pos);
    }
    
    public static BlockBox of(final BlockPos pos1, final BlockPos pos2) {
        return new BlockBox(pos1, pos2);
    }
    
    public BlockBox include(final BlockPos pos) {
        return new BlockBox(BlockPos.min(this.min, pos), BlockPos.max(this.max, pos));
    }
    
    public boolean isBlock() {
        return this.min.equals(this.max);
    }
    
    public boolean contains(final BlockPos pos) {
        return pos.getX() >= this.min.getX() && pos.getY() >= this.min.getY() && pos.getZ() >= this.min.getZ() && pos.getX() <= this.max.getX() && pos.getY() <= this.max.getY() && pos.getZ() <= this.max.getZ();
    }
    
    public AABB aabb() {
        return AABB.encapsulatingFullBlocks(this.min, this.max);
    }
    
    @Override
    public Iterator<BlockPos> iterator() {
        return BlockPos.betweenClosed(this.min, this.max).iterator();
    }
    
    public int sizeX() {
        return this.max.getX() - this.min.getX() + 1;
    }
    
    public int sizeY() {
        return this.max.getY() - this.min.getY() + 1;
    }
    
    public int sizeZ() {
        return this.max.getZ() - this.min.getZ() + 1;
    }
    
    public BlockBox extend(final Direction direction, final int amount) {
        if (amount == 0) {
            return this;
        }
        return (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) ? of(this.min, BlockPos.max(this.min, this.max.relative(direction, amount))) : of(BlockPos.min(this.min.relative(direction, amount), this.max), this.max);
    }
    
    public BlockBox move(final Direction direction, final int amount) {
        return (amount == 0) ? this : new BlockBox(this.min.relative(direction, amount), this.max.relative(direction, amount));
    }
    
    public BlockBox offset(final Vec3i vector) {
        return new BlockBox(this.min.offset(vector), this.max.offset(vector));
    }
    
    static {
        STREAM_CODEC = new StreamCodec<ByteBuf, BlockBox>() {
            @Override
            public BlockBox decode(final ByteBuf buffer) {
                return new BlockBox(FriendlyByteBuf.readBlockPos(buffer), FriendlyByteBuf.readBlockPos(buffer));
            }
            
            @Override
            public void encode(final ByteBuf buffer, final BlockBox value) {
                FriendlyByteBuf.writeBlockPos(buffer, value.min());
                FriendlyByteBuf.writeBlockPos(buffer, value.max());
            }
        };
    }
}
