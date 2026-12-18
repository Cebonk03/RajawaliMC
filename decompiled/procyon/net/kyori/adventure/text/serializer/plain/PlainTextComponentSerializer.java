// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.serializer.plain;

import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.util.PlatformAPI;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.builder.AbstractBuilder;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.Buildable;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ComponentSerializer;

public interface PlainTextComponentSerializer extends ComponentSerializer<Component, TextComponent, String>, Buildable<PlainTextComponentSerializer, Builder>
{
    @NotNull
    default PlainTextComponentSerializer plainText() {
        return PlainTextComponentSerializerImpl.Instances.INSTANCE;
    }
    
    default Builder builder() {
        return new PlainTextComponentSerializerImpl.BuilderImpl();
    }
    
    @NotNull
    default TextComponent deserialize(@NotNull final String input) {
        return Component.text(input);
    }
    
    @NotNull
    default String serialize(@NotNull final Component component) {
        final StringBuilder sb = new StringBuilder();
        this.serialize(sb, component);
        return sb.toString();
    }
    
    void serialize(@NotNull final StringBuilder sb, @NotNull final Component component);
    
    public interface Builder extends AbstractBuilder<PlainTextComponentSerializer>, Buildable.Builder<PlainTextComponentSerializer>
    {
        @NotNull
        Builder flattener(@NotNull final ComponentFlattener flattener);
    }
    
    @PlatformAPI
    @ApiStatus.Internal
    public interface Provider
    {
        @PlatformAPI
        @ApiStatus.Internal
        @NotNull
        PlainTextComponentSerializer plainTextSimple();
        
        @PlatformAPI
        @ApiStatus.Internal
        @NotNull
        Consumer<Builder> plainText();
    }
}
