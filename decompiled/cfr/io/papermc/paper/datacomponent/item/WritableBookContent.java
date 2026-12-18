/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import io.papermc.paper.text.Filtered;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface WritableBookContent {
    @Contract(value="-> new", pure=true)
    public static Builder writeableBookContent() {
        return ItemComponentTypesBridge.bridge().writeableBookContent();
    }

    @Contract(pure=true)
    public @Unmodifiable List<Filtered<String>> pages();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<WritableBookContent> {
        @Contract(value="_ -> this", mutates="this")
        public Builder addPage(String var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addPages(List<String> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addFilteredPage(Filtered<String> var1);

        @Contract(value="_ -> this", mutates="this")
        public Builder addFilteredPages(List<Filtered<String>> var1);
    }
}

