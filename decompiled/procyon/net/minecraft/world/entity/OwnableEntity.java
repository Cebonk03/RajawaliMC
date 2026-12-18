// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.Set;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.world.level.Level;

public interface OwnableEntity
{
    EntityReference<LivingEntity> getOwnerReference();
    
    Level level();
    
    default LivingEntity getOwner() {
        return EntityReference.getLivingEntity(this.getOwnerReference(), this.level());
    }
    
    default LivingEntity getRootOwner() {
        final Set<Object> set = new ObjectArraySet<Object>();
        LivingEntity owner = this.getOwner();
        set.add(this);
        while (owner instanceof OwnableEntity) {
            final OwnableEntity ownableEntity = (OwnableEntity)owner;
            final LivingEntity owner2 = ownableEntity.getOwner();
            if (set.contains(owner2)) {
                return null;
            }
            set.add(owner);
            owner = ownableEntity.getOwner();
        }
        return owner;
    }
}
