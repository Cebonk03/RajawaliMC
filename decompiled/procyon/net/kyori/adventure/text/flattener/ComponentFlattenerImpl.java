// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.flattener;

import java.util.function.Consumer;
import java.util.function.BiConsumer;
import net.kyori.adventure.internal.properties.AdventureProperties;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.SelectorComponent;
import net.kyori.adventure.text.KeybindComponent;
import net.kyori.adventure.text.ScoreComponent;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.PlayerHeadObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import net.kyori.adventure.text.ObjectComponent;
import net.kyori.adventure.util.Buildable;
import java.util.List;
import java.util.Deque;
import net.kyori.adventure.text.format.Style;
import java.util.ArrayDeque;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.util.InheritanceAwareMap;

final class ComponentFlattenerImpl implements ComponentFlattener
{
    static final ComponentFlattener BASIC;
    static final ComponentFlattener TEXT_ONLY;
    private static final int MAX_DEPTH = 512;
    private final InheritanceAwareMap<Component, Handler> flatteners;
    private final Function<Component, String> unknownHandler;
    private final int maxNestedDepth;
    
    ComponentFlattenerImpl(final InheritanceAwareMap<Component, Handler> flatteners, @Nullable final Function<Component, String> unknownHandler, final int maxNestedDepth) {
        this.flatteners = flatteners;
        this.unknownHandler = unknownHandler;
        this.maxNestedDepth = maxNestedDepth;
    }
    
    @Override
    public void flatten(@NotNull final Component input, @NotNull final FlattenerListener listener) {
        this.flatten0(input, listener, 0, 0);
    }
    
    private void flatten0(@NotNull final Component input, @NotNull final FlattenerListener listener, final int depth, final int nestedDepth) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(listener, "listener");
        if (input == Component.empty()) {
            return;
        }
        if (this.maxNestedDepth != -1 && nestedDepth > this.maxNestedDepth) {
            throw new IllegalStateException("Exceeded maximum nesting depth of " + this.maxNestedDepth + " while attempting to flatten components!");
        }
        final Deque<StackEntry> componentStack = new ArrayDeque<StackEntry>();
        final Deque<Style> styleStack = new ArrayDeque<Style>();
        componentStack.push(new StackEntry(input, depth, 1));
        while (!componentStack.isEmpty()) {
            final StackEntry entry = componentStack.pop();
            final int currentDepth = entry.depth;
            if (currentDepth > 512) {
                throw new IllegalStateException("Exceeded maximum depth of 512 while attempting to flatten components!");
            }
            final Component component = entry.component;
            final Handler flattener = this.flattener(component);
            final Style componentStyle = component.style();
            listener.pushStyle(componentStyle);
            styleStack.push(componentStyle);
            if (flattener != null) {
                flattener.handle(this, component, listener, currentDepth, nestedDepth);
            }
            if (!component.children().isEmpty() && listener.shouldContinue()) {
                final List<Component> children = component.children();
                for (int i = children.size() - 1; i >= 0; --i) {
                    if (i == children.size() - 1) {
                        componentStack.push(new StackEntry(children.get(i), currentDepth + 1, entry.stylesToPop + 1));
                    }
                    else {
                        componentStack.push(new StackEntry(children.get(i), currentDepth + 1, 1));
                    }
                }
            }
            else {
                for (int j = entry.stylesToPop; j > 0; --j) {
                    final Style style = styleStack.pop();
                    listener.popStyle(style);
                }
            }
        }
        while (!styleStack.isEmpty()) {
            final Style style2 = styleStack.pop();
            listener.popStyle(style2);
        }
    }
    
    @Nullable
    private <T extends Component> Handler flattener(final T test) {
        final Handler flattener = this.flatteners.get(test.getClass());
        if (flattener == null && this.unknownHandler != null) {
            return (self, component, listener, depth, nestedDepth) -> listener.component(this.unknownHandler.apply(component));
        }
        return flattener;
    }
    
    @Override
    public Builder toBuilder() {
        return new BuilderImpl(this.flatteners, this.unknownHandler, this.maxNestedDepth);
    }
    
    static {
        BASIC = new BuilderImpl().mapper(KeybindComponent.class, component -> component.keybind()).mapper(ScoreComponent.class, component -> {
            final String value = component.value();
            return (value != null) ? value : "";
        }).mapper(SelectorComponent.class, SelectorComponent::pattern).mapper(TextComponent.class, TextComponent::content).mapper(TranslatableComponent.class, component -> {
            final String fallback = component.fallback();
            return (fallback != null) ? fallback : component.key();
        }).mapper(ObjectComponent.class, component -> {
            final ObjectContents contents = component.contents();
            if (contents instanceof SpriteObjectContents) {
                final SpriteObjectContents spriteContents = (SpriteObjectContents)contents;
                final Key atlas = spriteContents.atlas();
                new StringBuilder().append("[").append(spriteContents.sprite().asMinimalString());
                String string;
                if (!atlas.equals(SpriteObjectContents.DEFAULT_ATLAS)) {
                    string = "@" + atlas.asMinimalString();
                }
                else {
                    string = "";
                }
                final StringBuilder sb;
                return sb.append(string).append("]").toString();
            }
            else if (contents instanceof PlayerHeadObjectContents) {
                final PlayerHeadObjectContents playerHeadContents = (PlayerHeadObjectContents)contents;
                return "[" + ((playerHeadContents.name() != null) ? playerHeadContents.name() : "unknown player") + " head]";
            }
            else {
                return "";
            }
        }).build();
        TEXT_ONLY = new BuilderImpl().mapper(TextComponent.class, TextComponent::content).build();
    }
    
    private static final class StackEntry
    {
        final Component component;
        final int depth;
        final int stylesToPop;
        
        StackEntry(final Component component, final int depth, final int stylesToPop) {
            this.component = component;
            this.depth = depth;
            this.stylesToPop = stylesToPop;
        }
    }
    
    static final class BuilderImpl implements Builder
    {
        private final InheritanceAwareMap.Builder<Component, Handler> flatteners;
        @Nullable
        private Function<Component, String> unknownHandler;
        private int maxNestedDepth;
        
        BuilderImpl() {
            this.maxNestedDepth = AdventureProperties.DEFAULT_FLATTENER_NESTING_LIMIT.valueOr(-1);
            this.flatteners = InheritanceAwareMap.builder().strict(true);
        }
        
        BuilderImpl(final InheritanceAwareMap<Component, Handler> flatteners, @Nullable final Function<Component, String> unknownHandler, final int maxNestedDepth) {
            this.maxNestedDepth = AdventureProperties.DEFAULT_FLATTENER_NESTING_LIMIT.valueOr(-1);
            this.flatteners = InheritanceAwareMap.builder((InheritanceAwareMap<? extends Component, ? extends Handler>)flatteners).strict(true);
            this.unknownHandler = unknownHandler;
            this.maxNestedDepth = maxNestedDepth;
        }
        
        @NotNull
        @Override
        public ComponentFlattener build() {
            return new ComponentFlattenerImpl(this.flatteners.build(), this.unknownHandler, this.maxNestedDepth);
        }
        
        @Override
        public <T extends Component> Builder mapper(@NotNull final Class<T> type, @NotNull final Function<T, String> converter) {
            this.flatteners.put(type, (self, component, listener, depth, nestedDepth) -> listener.component(converter.apply(component)));
            return this;
        }
        
        @Override
        public <T extends Component> Builder complexMapper(@NotNull final Class<T> type, @NotNull final BiConsumer<T, Consumer<Component>> converter) {
            this.flatteners.put(type, (self, component, listener, depth, nestedDepth) -> converter.accept(component, c -> self.flatten0(c, listener, depth, nestedDepth + 1)));
            return this;
        }
        
        @Override
        public Builder unknownMapper(@Nullable final Function<Component, String> converter) {
            this.unknownHandler = converter;
            return this;
        }
        
        @NotNull
        @Override
        public Builder nestingLimit(final int limit) {
            if (limit != -1 && limit < 1) {
                throw new IllegalArgumentException("limit must be positive or ComponentFlattener.NO_NESTING_LIMIT");
            }
            this.maxNestedDepth = limit;
            return this;
        }
    }
    
    @FunctionalInterface
    interface Handler
    {
        void handle(final ComponentFlattenerImpl self, final Component input, final FlattenerListener listener, final int depth, final int nestedDepth);
    }
}
