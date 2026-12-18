/*
 * Decompiled with CFR 0.152.
 */
package net.kyori.ansi;

import net.kyori.ansi.ANSIComponentRendererImpl;
import net.kyori.ansi.ColorLevel;
import net.kyori.ansi.StyleOps;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

@ApiStatus.NonExtendable
public interface ANSIComponentRenderer<S> {
    @NotNull
    public static <T> ToString<T> toString(@NotNull StyleOps<T> ops) {
        return ANSIComponentRenderer.toString(ops, ColorLevel.compute());
    }

    @NotNull
    public static <T> ToString<T> toString(@NotNull StyleOps<T> ops, @NotNull ColorLevel colorLevel) {
        return new ANSIComponentRendererImpl.ToString<T>(ops, colorLevel);
    }

    @NotNull
    public static <T> ToStringBuilder<T> toStringBuilder(@NotNull StyleOps<T> ops) {
        return ANSIComponentRenderer.toStringBuilder(ops, ColorLevel.compute());
    }

    @NotNull
    public static <T> ToStringBuilder<T> toStringBuilder(@NotNull StyleOps<T> ops, @NotNull ColorLevel colorLevel) {
        return new ANSIComponentRendererImpl.ToStringBuilder<T>(ops, colorLevel);
    }

    @NotNull
    public ANSIComponentRenderer<S> pushStyle(@NotNull S var1);

    @NotNull
    public ANSIComponentRenderer<S> text(@NotNull String var1);

    @NotNull
    public ANSIComponentRenderer<S> popStyle(@NotNull S var1);

    @NotNull
    public ANSIComponentRenderer<S> complete();

    public static interface ToString<S>
    extends ANSIComponentRenderer<S> {
        @Contract(pure=false)
        @NotNull
        public String asString();
    }

    public static interface ToStringBuilder<S>
    extends ANSIComponentRenderer<S> {
        public void builder(@NotNull StringBuilder var1);

        @Contract(pure=true)
        @NotNull
        public StringBuilder builder();
    }
}

