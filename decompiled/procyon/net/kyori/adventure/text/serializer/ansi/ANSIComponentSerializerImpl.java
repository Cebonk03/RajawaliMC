// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.serializer.ansi;

import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextColor;
import java.util.function.Function;
import net.kyori.adventure.util.Services;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import net.kyori.ansi.StyleOps;
import net.kyori.ansi.ANSIComponentRenderer;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.ansi.ColorLevel;
import java.util.function.Consumer;
import java.util.Optional;

final class ANSIComponentSerializerImpl implements ANSIComponentSerializer
{
    private static final Optional<Provider> SERVICE;
    static final Consumer<Builder> BUILDER;
    final ColorLevel colorLevel;
    final ComponentFlattener flattener;
    
    ANSIComponentSerializerImpl(final ColorLevel colorLevel, final ComponentFlattener flattener) {
        this.colorLevel = colorLevel;
        this.flattener = flattener;
    }
    
    @NotNull
    @Override
    public String serialize(@NotNull final Component component) {
        final ANSIComponentRenderer.ToString<Style> renderer = ANSIComponentRenderer.toString((StyleOps<Style>)ComponentStyleOps.INSTANCE, this.colorLevel);
        this.flattener.flatten(component, new ANSIFlattenerListener(renderer));
        renderer.complete();
        return renderer.asString();
    }
    
    static StyleOps.State mapState(final TextDecoration.State state) {
        switch (state) {
            case NOT_SET: {
                return StyleOps.State.UNSET;
            }
            case FALSE: {
                return StyleOps.State.FALSE;
            }
            case TRUE: {
                return StyleOps.State.TRUE;
            }
            default: {
                throw new IllegalStateException("Decoration state is not valid");
            }
        }
    }
    
    static {
        SERVICE = Services.service(Provider.class);
        BUILDER = ANSIComponentSerializerImpl.SERVICE.map((Function<? super Provider, ? extends Consumer<Builder>>)Provider::builder).orElseGet(() -> builder -> {});
    }
    
    static class ComponentStyleOps implements StyleOps<Style>
    {
        static final ComponentStyleOps INSTANCE;
        
        @Override
        public State bold(@NotNull final Style style) {
            return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.BOLD));
        }
        
        @Override
        public State italics(@NotNull final Style style) {
            return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.ITALIC));
        }
        
        @Override
        public State underlined(@NotNull final Style style) {
            return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.UNDERLINED));
        }
        
        @Override
        public State strikethrough(@NotNull final Style style) {
            return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.STRIKETHROUGH));
        }
        
        @Override
        public State obfuscated(@NotNull final Style style) {
            return ANSIComponentSerializerImpl.mapState(style.decoration(TextDecoration.OBFUSCATED));
        }
        
        @Override
        public int color(@NotNull final Style style) {
            final TextColor color = style.color();
            return (color == null) ? -1 : color.value();
        }
        
        @Nullable
        @Override
        public String font(@NotNull final Style style) {
            final Key font = style.font();
            return (font == null) ? null : font.asString();
        }
        
        static {
            INSTANCE = new ComponentStyleOps();
        }
    }
    
    static class ANSIFlattenerListener implements FlattenerListener
    {
        private final ANSIComponentRenderer<Style> renderer;
        
        ANSIFlattenerListener(final ANSIComponentRenderer<Style> renderer) {
            this.renderer = renderer;
        }
        
        @Override
        public void pushStyle(@NotNull final Style style) {
            this.renderer.pushStyle(style);
        }
        
        @Override
        public void component(@NotNull final String text) {
            this.renderer.text(text);
        }
        
        @Override
        public void popStyle(@NotNull final Style style) {
            this.renderer.popStyle(style);
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private ColorLevel colorLevel;
        private ComponentFlattener flattener;
        
        BuilderImpl() {
            this.colorLevel = ColorLevel.compute();
            this.flattener = ComponentFlattener.basic();
            ANSIComponentSerializerImpl.BUILDER.accept(this);
        }
        
        @NotNull
        @Override
        public Builder colorLevel(@NotNull final ColorLevel colorLevel) {
            this.colorLevel = colorLevel;
            return this;
        }
        
        @NotNull
        @Override
        public Builder flattener(@NotNull final ComponentFlattener componentFlattener) {
            this.flattener = componentFlattener;
            return this;
        }
        
        @NotNull
        @Override
        public ANSIComponentSerializer build() {
            return new ANSIComponentSerializerImpl(this.colorLevel, this.flattener);
        }
    }
}
