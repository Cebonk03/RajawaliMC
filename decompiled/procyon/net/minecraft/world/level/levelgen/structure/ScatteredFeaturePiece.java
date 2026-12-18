// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public abstract class ScatteredFeaturePiece extends StructurePiece
{
    protected final int width;
    protected final int height;
    protected final int depth;
    protected int heightPosition;
    
    protected ScatteredFeaturePiece(final StructurePieceType type, final int x, final int y, final int z, final int width, final int height, final int depth, final Direction orientation) {
        super(type, 0, StructurePiece.makeBoundingBox(x, y, z, orientation, width, height, depth));
        this.heightPosition = -1;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.setOrientation(orientation);
    }
    
    protected ScatteredFeaturePiece(final StructurePieceType type, final CompoundTag tag) {
        super(type, tag);
        this.heightPosition = -1;
        this.width = tag.getIntOr("Width", 0);
        this.height = tag.getIntOr("Height", 0);
        this.depth = tag.getIntOr("Depth", 0);
        this.heightPosition = tag.getIntOr("HPos", 0);
    }
    
    @Override
    protected void addAdditionalSaveData(final StructurePieceSerializationContext context, final CompoundTag tag) {
        tag.putInt("Width", this.width);
        tag.putInt("Height", this.height);
        tag.putInt("Depth", this.depth);
        tag.putInt("HPos", this.heightPosition);
    }
    
    protected boolean updateAverageGroundHeight(final LevelAccessor level, final BoundingBox bounds, final int height) {
        if (this.heightPosition >= 0) {
            return true;
        }
        int i = 0;
        int i2 = 0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int z = super.boundingBox.minZ(); z <= super.boundingBox.maxZ(); ++z) {
            for (int x = super.boundingBox.minX(); x <= super.boundingBox.maxX(); ++x) {
                mutableBlockPos.set(x, 64, z);
                if (bounds.isInside(mutableBlockPos)) {
                    i += level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY();
                    ++i2;
                }
            }
        }
        if (i2 == 0) {
            return false;
        }
        this.heightPosition = i / i2;
        super.boundingBox.move(0, this.heightPosition - super.boundingBox.minY() + height, 0);
        return true;
    }
    
    protected boolean updateHeightPositionToLowestGroundHeight(final LevelAccessor level, final int height) {
        if (this.heightPosition >= 0) {
            return true;
        }
        int i = level.getMaxY() + 1;
        boolean flag = false;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int z = super.boundingBox.minZ(); z <= super.boundingBox.maxZ(); ++z) {
            for (int x = super.boundingBox.minX(); x <= super.boundingBox.maxX(); ++x) {
                mutableBlockPos.set(x, 0, z);
                i = Math.min(i, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos).getY());
                flag = true;
            }
        }
        if (!flag) {
            return false;
        }
        this.heightPosition = i;
        super.boundingBox.move(0, this.heightPosition - super.boundingBox.minY() + height, 0);
        return true;
    }
}
