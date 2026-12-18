/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm;

import io.papermc.asm.ClassInfoImpl;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ClassInfo {
    public String name();

    public boolean isEnum();

    public @Nullable String superClassName();

    public static ClassInfo create(String name, boolean isEnum, @Nullable String superClassName) {
        return new ClassInfoImpl(name, isEnum, superClassName);
    }
}

