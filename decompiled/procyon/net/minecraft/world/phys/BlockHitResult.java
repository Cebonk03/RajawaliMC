// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public class BlockHitResult extends HitResult
{
    private final Direction direction;
    private final BlockPos blockPos;
    private final boolean miss;
    private final boolean inside;
    private final boolean worldBorderHit;
    
    public static BlockHitResult miss(final Vec3 location, final Direction direction, final BlockPos blockPos) {
        return new BlockHitResult(true, location, direction, blockPos, false, false);
    }
    
    public BlockHitResult(final Vec3 location, final Direction direction, final BlockPos blockPos, final boolean inside) {
        this(false, location, direction, blockPos, inside, false);
    }
    
    public BlockHitResult(final Vec3 location, final Direction direction, final BlockPos blockPos, final boolean inside, final boolean worldBorderHit) {
        this(false, location, direction, blockPos, inside, worldBorderHit);
    }
    
    private BlockHitResult(final boolean miss, final Vec3 location, final Direction direction, final BlockPos blockPos, final boolean inside, final boolean worldBorderHit) {
        super(location);
        this.miss = miss;
        this.direction = direction;
        this.blockPos = blockPos;
        this.inside = inside;
        this.worldBorderHit = worldBorderHit;
    }
    
    public BlockHitResult withDirection(final Direction newFace) {
        return new BlockHitResult(this.miss, super.location, newFace, this.blockPos, this.inside, this.worldBorderHit);
    }
    
    public BlockHitResult withPosition(final BlockPos pos) {
        return new BlockHitResult(this.miss, super.location, this.direction, pos, this.inside, this.worldBorderHit);
    }
    
    public BlockHitResult hitBorder() {
        return new BlockHitResult(this.miss, super.location, this.direction, this.blockPos, this.inside, true);
    }
    
    public BlockPos getBlockPos() {
        return this.blockPos;
    }
    
    public Direction getDirection() {
        return this.direction;
    }
    
    @Override
    public Type getType() {
        return this.miss ? Type.MISS : Type.BLOCK;
    }
    
    public boolean isInside() {
        return this.inside;
    }
    
    public boolean isWorldBorderHit() {
        return this.worldBorderHit;
    }
}
