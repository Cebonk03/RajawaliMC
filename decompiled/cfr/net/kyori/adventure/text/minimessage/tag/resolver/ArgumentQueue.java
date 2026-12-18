/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.minimessage.tag.resolver;

import java.util.function.Supplier;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.NonExtendable
public interface ArgumentQueue {
    public  @NotNull Tag.Argument pop();

    public  @NotNull Tag.Argument popOr(@NotNull String var1);

    public  @NotNull Tag.Argument popOr(@NotNull Supplier<String> var1);

    public  @Nullable Tag.Argument peek();

    public boolean hasNext();

    public void reset();
}

