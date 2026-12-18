// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.syncher;

record EntityDataAccessor<T>(int id, EntityDataSerializer<T> serializer) {
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final EntityDataAccessor<?> entityDataAccessor = (EntityDataAccessor<?>)other;
            return this.id == entityDataAccessor.id;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.id;
    }
    
    @Override
    public String toString() {
        return "<entity data: " + this.id;
    }
}
