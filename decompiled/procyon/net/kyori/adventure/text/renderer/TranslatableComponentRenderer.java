// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.renderer;

import java.util.Collections;
import java.util.EnumSet;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.BuildableComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import java.text.AttributedCharacterIterator;
import java.text.FieldPosition;
import java.util.List;
import net.kyori.adventure.text.VirtualComponent;
import java.util.Collection;
import net.kyori.adventure.text.TranslationArgument;
import java.util.ArrayList;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.SelectorComponent;
import net.kyori.adventure.text.ScoreComponent;
import net.kyori.adventure.text.KeybindComponent;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.NBTComponentBuilder;
import net.kyori.adventure.text.NBTComponent;
import net.kyori.adventure.text.StorageNBTComponent;
import net.kyori.adventure.text.EntityNBTComponent;
import net.kyori.adventure.text.BlockNBTComponent;
import net.kyori.adventure.util.TriState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.jetbrains.annotations.Nullable;
import java.text.MessageFormat;
import java.util.Objects;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.translation.Translator;
import net.kyori.adventure.text.format.Style;
import java.util.Set;

public abstract class TranslatableComponentRenderer<C> extends AbstractComponentRenderer<C>
{
    private static final Set<Style.Merge> MERGES;
    
    @NotNull
    public static TranslatableComponentRenderer<Locale> usingTranslationSource(@NotNull final Translator source) {
        Objects.requireNonNull(source, "source");
        return new TranslatableComponentRenderer<Locale>() {
            @Nullable
            @Override
            protected MessageFormat translate(@NotNull final String key, @NotNull final Locale context) {
                return source.translate(key, context);
            }
            
            @NotNull
            @Override
            protected Component renderTranslatableInner(@NotNull final TranslatableComponent component, @NotNull final Locale context) {
                final TriState anyTranslations = source.hasAnyTranslations();
                if (anyTranslations == TriState.FALSE) {
                    return component;
                }
                Component translated;
                if (source.canTranslate(component.key(), context)) {
                    translated = source.translate(component, context);
                }
                else {
                    translated = null;
                }
                return (translated != null) ? this.render(translated, context) : super.renderTranslatableInner(component, context);
            }
        };
    }
    
    @Nullable
    protected MessageFormat translate(@NotNull final String key, @NotNull final C context) {
        return null;
    }
    
    @Nullable
    protected MessageFormat translate(@NotNull final String key, @Nullable final String fallback, @NotNull final C context) {
        return this.translate(key, context);
    }
    
    @NotNull
    @Override
    protected Component renderBlockNbt(@NotNull final BlockNBTComponent component, @NotNull final C context) {
        final BlockNBTComponent.Builder builder = this.nbt(context, Component.blockNBT(), component).pos(component.pos());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderEntityNbt(@NotNull final EntityNBTComponent component, @NotNull final C context) {
        final EntityNBTComponent.Builder builder = this.nbt(context, Component.entityNBT(), component).selector(component.selector());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderStorageNbt(@NotNull final StorageNBTComponent component, @NotNull final C context) {
        final StorageNBTComponent.Builder builder = this.nbt(context, Component.storageNBT(), component).storage(component.storage());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    protected <O extends NBTComponent<O, B>, B extends NBTComponentBuilder<O, B>> B nbt(@NotNull final C context, final B builder, final O oldComponent) {
        ((NBTComponentBuilder<C, NBTComponentBuilder<O, B>>)builder).nbtPath(oldComponent.nbtPath()).interpret(oldComponent.interpret());
        final Component separator = oldComponent.separator();
        if (separator != null) {
            builder.separator(this.render(separator, context));
        }
        return builder;
    }
    
    @NotNull
    @Override
    protected Component renderKeybind(@NotNull final KeybindComponent component, @NotNull final C context) {
        final KeybindComponent.Builder builder = Component.keybind().keybind(component.keybind());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderScore(@NotNull final ScoreComponent component, @NotNull final C context) {
        final ScoreComponent.Builder builder = Component.score().name(component.name()).objective(component.objective()).value(component.value());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderSelector(@NotNull final SelectorComponent component, @NotNull final C context) {
        final SelectorComponent.Builder builder = Component.selector().pattern(component.pattern());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderText(@NotNull final TextComponent component, @NotNull final C context) {
        final TextComponent.Builder builder = Component.text().content(component.content());
        return this.mergeStyleAndOptionallyDeepRender(component, builder, context);
    }
    
    @NotNull
    @Override
    protected Component renderTranslatable(@NotNull TranslatableComponent component, @NotNull final C context) {
        final List<TranslationArgument> arguments = component.arguments();
        final List<Component> children = component.children();
        if (!arguments.isEmpty() || !children.isEmpty()) {
            final TranslatableComponent.Builder builder = ((BuildableComponent<C, TranslatableComponent.Builder>)component).toBuilder();
            if (!arguments.isEmpty()) {
                final List<TranslationArgument> translatedArguments = new ArrayList<TranslationArgument>(arguments);
                for (int i = 0; i < translatedArguments.size(); ++i) {
                    final TranslationArgument arg = translatedArguments.get(i);
                    if (arg.value() instanceof Component && !(arg.value() instanceof VirtualComponent)) {
                        translatedArguments.set(i, TranslationArgument.component(this.render((Component)arg.value(), context)));
                    }
                }
                builder.arguments(translatedArguments);
            }
            component = ((ComponentBuilder<TranslatableComponent, B>)builder).build();
        }
        return this.renderTranslatableInner(component, context);
    }
    
    @NotNull
    protected Component renderTranslatableInner(@NotNull final TranslatableComponent component, @NotNull final C context) {
        final MessageFormat format = this.translate(component.key(), component.fallback(), context);
        if (format == null) {
            return this.optionallyRenderChildrenAndStyle(component, context);
        }
        final List<TranslationArgument> args = component.arguments();
        final TextComponent.Builder builder = Component.text();
        this.mergeStyle(component, builder, context);
        if (args.isEmpty()) {
            builder.content(format.format(null, new StringBuffer(), null).toString());
            return this.optionallyRenderChildrenAppendAndBuild(component.children(), builder, context);
        }
        final Object[] nulls = new Object[args.size()];
        final StringBuffer sb = format.format(nulls, new StringBuffer(), null);
        final AttributedCharacterIterator it = format.formatToCharacterIterator(nulls);
        while (it.getIndex() < it.getEndIndex()) {
            final int end = it.getRunLimit();
            final Integer index = (Integer)it.getAttribute(MessageFormat.Field.ARGUMENT);
            if (index != null) {
                final TranslationArgument arg = args.get(index);
                builder.append(arg.asComponent());
            }
            else {
                builder.append(Component.text(sb.substring(it.getIndex(), end)));
            }
            it.setIndex(end);
        }
        return this.optionallyRenderChildrenAppendAndBuild(component.children(), builder, context);
    }
    
    protected Component optionallyRenderChildrenAndStyle(Component component, final C context) {
        final HoverEvent<?> hoverEvent = component.hoverEvent();
        if (hoverEvent != null) {
            component = component.hoverEvent((HoverEventSource<?>)hoverEvent.withRenderedValue(this, context));
        }
        final List<Component> children = component.children();
        if (children.isEmpty()) {
            return component;
        }
        final List<Component> rendered = new ArrayList<Component>(children.size());
        children.forEach(child -> rendered.add(this.render(child, (C)context)));
        return component.children(rendered);
    }
    
    protected <O extends BuildableComponent<O, B>, B extends ComponentBuilder<O, B>> O mergeStyleAndOptionallyDeepRender(final Component component, final B builder, final C context) {
        this.mergeStyle(component, builder, context);
        return this.optionallyRenderChildrenAppendAndBuild(component.children(), builder, context);
    }
    
    protected <O extends BuildableComponent<O, B>, B extends ComponentBuilder<O, B>> O optionallyRenderChildrenAppendAndBuild(final List<Component> children, final B builder, final C context) {
        if (!children.isEmpty()) {
            children.forEach(child -> builder.append(this.render(child, (C)context)));
        }
        return ((ComponentBuilder<O, B>)builder).build();
    }
    
    protected <B extends ComponentBuilder<?, ?>> void mergeStyle(final Component component, final B builder, final C context) {
        builder.mergeStyle(component, TranslatableComponentRenderer.MERGES);
        builder.clickEvent(component.clickEvent());
        final HoverEvent<?> hoverEvent = component.hoverEvent();
        if (hoverEvent != null) {
            builder.hoverEvent((HoverEventSource<?>)hoverEvent.withRenderedValue(this, context));
        }
    }
    
    static {
        final Set<Style.Merge> merges = EnumSet.allOf(Style.Merge.class);
        merges.remove(Style.Merge.EVENTS);
        MERGES = Collections.unmodifiableSet((Set<? extends Style.Merge>)merges);
    }
}
