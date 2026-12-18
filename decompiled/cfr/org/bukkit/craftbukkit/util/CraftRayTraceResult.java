/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class CraftRayTraceResult {
    private static transient /* synthetic */ String RgjOzkrOTS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftRayTraceResult() {
    }

    public static @Nullable RayTraceResult convertFromInternal(LevelAccessor world, @Nullable HitResult hitResult) {
        if (hitResult == null || hitResult.getType() == HitResult.Type.MISS) {
            return null;
        }
        Vector hitPos = CraftVector.toBukkit(hitResult.getLocation());
        BlockFace hitBlockFace = null;
        if (hitResult.getType() == HitResult.Type.ENTITY) {
            CraftEntity hitEntity = ((EntityHitResult)hitResult).getEntity().getBukkitEntity();
            return new RayTraceResult(hitPos, hitEntity, null);
        }
        BlockPos pos = null;
        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHitResult = (BlockHitResult)hitResult;
            hitBlockFace = CraftBlock.notchToBlockFace(blockHitResult.getDirection());
            pos = blockHitResult.getBlockPos();
        }
        CraftBlock hitBlock = null;
        if (pos != null) {
            hitBlock = CraftBlock.at(world, pos);
        }
        return new RayTraceResult(hitPos, hitBlock, hitBlockFace);
    }
}

