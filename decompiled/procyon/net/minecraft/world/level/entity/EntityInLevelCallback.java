// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import net.minecraft.world.entity.Entity;

public interface EntityInLevelCallback
{
    public static final EntityInLevelCallback NULL = new EntityInLevelCallback() {
        @Override
        public void onMove() {
        }
        
        @Override
        public void onRemove(final Entity.RemovalReason reason) {
        }
    };
    
    void onMove();
    
    void onRemove(final Entity.RemovalReason p0);
}
