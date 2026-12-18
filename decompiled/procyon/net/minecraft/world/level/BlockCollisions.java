// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.entity.Entity;
import java.util.function.BiFunction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Cursor3D;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.AABB;
import com.google.common.collect.AbstractIterator;

public class BlockCollisions<T> extends AbstractIterator<T>
{
    private final AABB box;
    private final CollisionContext context;
    private final Cursor3D cursor;
    private final BlockPos.MutableBlockPos pos;
    private final VoxelShape entityShape;
    private final CollisionGetter collisionGetter;
    private final boolean onlySuffocatingBlocks;
    private BlockGetter cachedBlockGetter;
    private long cachedBlockGetterPos;
    private final BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider;
    
    public BlockCollisions(final CollisionGetter collisionGetter, final Entity entity, final AABB box, final boolean onlySuffocatingBlocks, final BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider) {
        this(collisionGetter, (entity == null) ? CollisionContext.empty() : CollisionContext.of(entity), box, onlySuffocatingBlocks, resultProvider);
    }
    
    public BlockCollisions(final CollisionGetter collisionGetter, final CollisionContext context, final AABB box, final boolean onlySuffocatingBlocks, final BiFunction<BlockPos.MutableBlockPos, VoxelShape, T> resultProvider) {
        this.context = context;
        this.pos = new BlockPos.MutableBlockPos();
        this.entityShape = Shapes.create(box);
        this.collisionGetter = collisionGetter;
        this.box = box;
        this.onlySuffocatingBlocks = onlySuffocatingBlocks;
        this.resultProvider = resultProvider;
        final int i = Mth.floor(box.minX - 1.0E-7) - 1;
        final int i2 = Mth.floor(box.maxX + 1.0E-7) + 1;
        final int i3 = Mth.floor(box.minY - 1.0E-7) - 1;
        final int i4 = Mth.floor(box.maxY + 1.0E-7) + 1;
        final int i5 = Mth.floor(box.minZ - 1.0E-7) - 1;
        final int i6 = Mth.floor(box.maxZ + 1.0E-7) + 1;
        this.cursor = new Cursor3D(i, i3, i5, i2, i4, i6);
    }
    
    private BlockGetter getChunk(final int x, final int z) {
        final int sectionPosX = SectionPos.blockToSectionCoord(x);
        final int sectionPosZ = SectionPos.blockToSectionCoord(z);
        final long packedChunkPos = ChunkPos.asLong(sectionPosX, sectionPosZ);
        if (this.cachedBlockGetter != null && this.cachedBlockGetterPos == packedChunkPos) {
            return this.cachedBlockGetter;
        }
        final BlockGetter chunkForCollisions = this.collisionGetter.getChunkForCollisions(sectionPosX, sectionPosZ);
        this.cachedBlockGetter = chunkForCollisions;
        this.cachedBlockGetterPos = packedChunkPos;
        return chunkForCollisions;
    }
    
    @Override
    protected T computeNext() {
        while (this.cursor.advance()) {
            final int i = this.cursor.nextX();
            final int i2 = this.cursor.nextY();
            final int i3 = this.cursor.nextZ();
            final int nextType = this.cursor.getNextType();
            if (nextType != 3) {
                final BlockGetter chunk = this.getChunk(i, i3);
                if (chunk == null) {
                    continue;
                }
                this.pos.set(i, i2, i3);
                final BlockState blockState = chunk.getBlockState(this.pos);
                if ((this.onlySuffocatingBlocks && !blockState.isSuffocating(chunk, this.pos)) || (nextType == 1 && !blockState.hasLargeCollisionShape()) || (nextType == 2 && !blockState.is(Blocks.MOVING_PISTON))) {
                    continue;
                }
                final VoxelShape collisionShape = this.context.getCollisionShape(blockState, this.collisionGetter, this.pos);
                if (collisionShape == Shapes.block()) {
                    if (this.box.intersects(i, i2, i3, i + 1.0, i2 + 1.0, i3 + 1.0)) {
                        return this.resultProvider.apply(this.pos, collisionShape.move(this.pos));
                    }
                    continue;
                }
                else {
                    final VoxelShape voxelShape = collisionShape.move(this.pos);
                    if (!voxelShape.isEmpty() && Shapes.joinIsNotEmpty(voxelShape, this.entityShape, BooleanOp.AND)) {
                        return this.resultProvider.apply(this.pos, voxelShape);
                    }
                    continue;
                }
            }
        }
        return this.endOfData();
    }
}
