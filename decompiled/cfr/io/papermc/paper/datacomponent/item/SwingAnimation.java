/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.checkerframework.checker.index.qual.Positive;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SwingAnimation {
    @Contract(value="-> new", pure=true)
    public static Builder swingAnimation() {
        return ItemComponentTypesBridge.bridge().swingAnimation();
    }

    @Contract(pure=true)
    public Animation type();

    @Contract(pure=true)
    public @Positive int duration();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<SwingAnimation> {
        @Contract(value="_ -> this", mutates="this")
        public Builder type(Animation var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder duration(@Positive int var1);
    }

    public static enum Animation {
        NONE,
        WHACK,
        STAB;

    }
}

