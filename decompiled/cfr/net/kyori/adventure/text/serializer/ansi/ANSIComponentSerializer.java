/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.adventure.text.serializer.ansi;

import java.util.function.Consumer;
import net.kyori.adventure.builder.AbstractBuilder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.serializer.ComponentEncoder;
import net.kyori.adventure.text.serializer.ansi.ANSIComponentSerializerImpl;
import net.kyori.adventure.util.PlatformAPI;
import net.kyori.ansi.ColorLevel;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface ANSIComponentSerializer
extends ComponentEncoder<Component, String> {
    @NotNull
    public static ANSIComponentSerializer ansi() {
        return ANSIComponentSerializerImpl.Instances.INSTANCE;
    }

    public static @NotNull Builder builder() {
        return new ANSIComponentSerializerImpl.BuilderImpl();
    }

    @PlatformAPI
    @ApiStatus.Internal
    public static interface Provider {
        @PlatformAPI
        @ApiStatus.Internal
        @NotNull
        public ANSIComponentSerializer ansi();

        @PlatformAPI
        @ApiStatus.Internal
        @NotNull
        public Consumer<Builder> builder();
    }

    public static interface Builder
    extends AbstractBuilder<ANSIComponentSerializer> {
        @NotNull
        public Builder colorLevel(@NotNull ColorLevel var1);

        @NotNull
        public Builder flattener(@NotNull ComponentFlattener var1);

        @Override
        @NotNull
        public ANSIComponentSerializer build();
    }
}

