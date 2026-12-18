// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

public interface EntityTypeTest<B, T extends B>
{
    default <B, T extends B> EntityTypeTest<B, T> forClass(final Class<T> clazz) {
        return new EntityTypeTest<B, T>() {
            @Override
            public T tryCast(final B entity) {
                return clazz.isInstance(entity) ? entity : null;
            }
            
            @Override
            public Class<? extends B> getBaseClass() {
                return (Class<? extends B>)clazz;
            }
        };
    }
    
    default <B, T extends B> EntityTypeTest<B, T> forExactClass(final Class<T> clazz) {
        return new EntityTypeTest<B, T>() {
            @Override
            public T tryCast(final B entity) {
                return clazz.equals(entity.getClass()) ? entity : null;
            }
            
            @Override
            public Class<? extends B> getBaseClass() {
                return (Class<? extends B>)clazz;
            }
        };
    }
    
    T tryCast(final B p0);
    
    Class<? extends B> getBaseClass();
}
