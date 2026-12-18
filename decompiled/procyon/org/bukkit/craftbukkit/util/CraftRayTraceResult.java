// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import org.bukkit.block.Block;
import net.minecraft.core.BlockPos;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.block.BlockFace;
import net.minecraft.world.phys.EntityHitResult;
import org.bukkit.util.RayTraceResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.LevelAccessor;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class CraftRayTraceResult
{
    private CraftRayTraceResult() {
    }
    
    public static RayTraceResult convertFromInternal(final LevelAccessor world, final HitResult hitResult) {
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            return null;
        }
        final Vector hitPos = CraftVector.toBukkit(hitResult.getLocation());
        BlockFace hitBlockFace = null;
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            final Entity hitEntity = ((EntityHitResult)hitResult).getEntity().getBukkitEntity();
            return new RayTraceResult(hitPos, hitEntity, null);
        }
        BlockPos pos = null;
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            final BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            hitBlockFace = CraftBlock.notchToBlockFace(blockHitResult.getDirection());
            pos = blockHitResult.getBlockPos();
        }
        Block hitBlock = null;
        if (pos != null) {
            hitBlock = CraftBlock.at(world, pos);
        }
        return new RayTraceResult(hitPos, hitBlock, hitBlockFace);
    }
}
