/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent;

import io.papermc.paper.datacomponent.DataComponentType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
@ApiStatus.NonExtendable
public interface DataComponentView {
    @Contract(pure=true)
    @ApiStatus.Experimental
    public <T> @Nullable T getData(DataComponentType.Valued<T> var1);

    @Contract(value="_, !null -> !null", pure=true)
    @ApiStatus.Experimental
    public <T> @Nullable T getDataOrDefault(DataComponentType.Valued<? extends T> var1, @Nullable T var2);

    @Contract(pure=true)
    @ApiStatus.Experimental
    public boolean hasData(DataComponentType var1);
}

