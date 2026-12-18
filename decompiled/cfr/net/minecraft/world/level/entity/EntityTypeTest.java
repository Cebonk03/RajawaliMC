/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.entity;

import org.jspecify.annotations.Nullable;

public interface EntityTypeTest<B, T extends B> {
    public static <B, T extends B> EntityTypeTest<B, T> forClass(final Class<T> clazz) {
        return new EntityTypeTest<B, T>(){
            private static transient /* synthetic */ String EANtbazEDv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public @Nullable T tryCast(B entity) {
                return clazz.isInstance(entity) ? entity : null;
            }

            @Override
            public Class<? extends B> getBaseClass() {
                return clazz;
            }
        };
    }

    public static <B, T extends B> EntityTypeTest<B, T> forExactClass(final Class<T> clazz) {
        return new EntityTypeTest<B, T>(){
            private static transient /* synthetic */ String QyOBrTpvjR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public @Nullable T tryCast(B entity) {
                return clazz.equals(entity.getClass()) ? entity : null;
            }

            @Override
            public Class<? extends B> getBaseClass() {
                return clazz;
            }
        };
    }

    public @Nullable T tryCast(B var1);

    public Class<? extends B> getBaseClass();
}

