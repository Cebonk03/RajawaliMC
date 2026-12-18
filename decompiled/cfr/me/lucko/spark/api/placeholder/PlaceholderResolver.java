/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.api.placeholder;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface PlaceholderResolver {
    public @Nullable String resolveLegacyFormatting(@NonNull String var1);

    public @Nullable String resolveComponentJson(@NonNull String var1);
}

