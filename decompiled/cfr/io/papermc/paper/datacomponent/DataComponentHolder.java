/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.datacomponent.DataComponentView;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface DataComponentHolder
extends DataComponentView {
    @ApiStatus.Experimental
    public <T> void setData(DataComponentType.Valued<T> var1, DataComponentBuilder<T> var2);

    @ApiStatus.Experimental
    public <T> void setData(DataComponentType.Valued<T> var1, T var2);

    @ApiStatus.Experimental
    public void setData(DataComponentType.NonValued var1);
}

