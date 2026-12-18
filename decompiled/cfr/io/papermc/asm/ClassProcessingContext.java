/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm;

import io.papermc.asm.ClassInfoProvider;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ClassProcessingContext {
    public ClassInfoProvider classInfoProvider();

    public String processingClassName();

    public @Nullable String processingClassSuperClassName();
}

