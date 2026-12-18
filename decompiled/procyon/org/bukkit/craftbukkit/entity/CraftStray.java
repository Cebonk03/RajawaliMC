// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.entity.Skeleton;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Stray;

public class CraftStray extends CraftAbstractSkeleton implements Stray
{
    public CraftStray(final CraftServer server, final net.minecraft.world.entity.monster.skeleton.Stray entity) {
        super(server, entity);
    }
    
    @Override
    public Skeleton.SkeletonType getSkeletonType() {
        return Skeleton.SkeletonType.STRAY;
    }
}
