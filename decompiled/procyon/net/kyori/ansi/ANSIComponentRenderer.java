// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.ansi;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface ANSIComponentRenderer<S>
{
    @NotNull
    default <T> ToString<T> toString(@NotNull final StyleOps<T> ops) {
        return toString(ops, ColorLevel.compute());
    }
    
    @NotNull
    default <T> ToString<T> toString(@NotNull final StyleOps<T> ops, @NotNull final ColorLevel colorLevel) {
        return new ANSIComponentRendererImpl.ToString<T>(ops, colorLevel);
    }
    
    @NotNull
    default <T> ToStringBuilder<T> toStringBuilder(@NotNull final StyleOps<T> ops) {
        return toStringBuilder(ops, ColorLevel.compute());
    }
    
    @NotNull
    default <T> ToStringBuilder<T> toStringBuilder(@NotNull final StyleOps<T> ops, @NotNull final ColorLevel colorLevel) {
        return (ToStringBuilder<T>)new ANSIComponentRendererImpl.ToStringBuilder((StyleOps)ops, colorLevel);
    }
    
    @NotNull
    ANSIComponentRenderer<S> pushStyle(@NotNull final S style);
    
    @NotNull
    ANSIComponentRenderer<S> text(@NotNull final String text);
    
    @NotNull
    ANSIComponentRenderer<S> popStyle(@NotNull final S style);
    
    @NotNull
    ANSIComponentRenderer<S> complete();
    
    public interface ToString<S> extends ANSIComponentRenderer<S>
    {
        @Contract(pure = false)
        @NotNull
        String asString();
    }
    
    public interface ToStringBuilder<S> extends ANSIComponentRenderer<S>
    {
        void builder(@NotNull final StringBuilder builder);
        
        @Contract(pure = true)
        @NotNull
        StringBuilder builder();
    }
}
