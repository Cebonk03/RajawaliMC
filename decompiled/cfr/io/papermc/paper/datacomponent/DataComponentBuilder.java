/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DataComponentBuilder<C> {
    @Contract(value="-> new", pure=true)
    public C build();
}

