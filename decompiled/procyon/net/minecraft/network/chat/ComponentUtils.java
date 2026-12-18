// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.locale.Language;
import com.mojang.brigadier.Message;
import com.mojang.datafixers.DataFixUtils;
import java.util.List;
import com.google.common.collect.Lists;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import java.util.Collection;
import java.util.Iterator;
import io.papermc.paper.adventure.AdventureComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.NbtContents;
import io.papermc.paper.annotation.DoNotUse;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.entity.Entity;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import javax.annotation.CheckReturnValue;

public class ComponentUtils
{
    public static final String DEFAULT_SEPARATOR_TEXT = ", ";
    public static final Component DEFAULT_SEPARATOR;
    public static final Component DEFAULT_NO_STYLE_SEPARATOR;
    
    @CheckReturnValue
    public static MutableComponent mergeStyles(final MutableComponent component, final Style style) {
        if (style.isEmpty()) {
            return component;
        }
        final Style style2 = component.getStyle();
        if (style2.isEmpty()) {
            return component.setStyle(style);
        }
        return style2.equals(style) ? component : component.setStyle(style2.applyTo(style));
    }
    
    @CheckReturnValue
    public static Component mergeStyles(final Component component, final Style style) {
        if (style.isEmpty()) {
            return component;
        }
        final Style style2 = component.getStyle();
        if (style2.isEmpty()) {
            return component.copy().setStyle(style);
        }
        return style2.equals(style) ? component : component.copy().setStyle(style2.applyTo(style));
    }
    
    @Deprecated
    @DoNotUse
    public static Optional<MutableComponent> updateForEntity(final CommandSourceStack source, final Optional<Component> optionalComponent, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        return optionalComponent.isPresent() ? Optional.of(updateForEntity(source, optionalComponent.get(), entity, recursionDepth)) : Optional.empty();
    }
    
    public static Optional<MutableComponent> updateSeparatorForEntity(final CommandSourceStack source, final Optional<Component> text, final Entity sender, final int depth) throws CommandSyntaxException {
        if (text.isEmpty() || !isValidSelector(text.get())) {
            return Optional.empty();
        }
        return Optional.of(updateForEntity(source, text.get(), sender, depth));
    }
    
    public static boolean isValidSelector(final Component component) {
        final ComponentContents contents = component.getContents();
        if (contents instanceof NbtContents || contents instanceof SelectorContents) {
            return false;
        }
        if (contents instanceof final TranslatableContents translatableContents) {
            for (final Object arg : translatableContents.getArgs()) {
                if (arg instanceof final Component argumentAsComponent) {
                    if (!isValidSelector(argumentAsComponent)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    public static MutableComponent updateForEntity(final CommandSourceStack source, Component component, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        if (recursionDepth > 100) {
            return component.copy();
        }
        if (component instanceof final AdventureComponent adventureComponent) {
            component = adventureComponent.deepConverted();
        }
        final MutableComponent mutableComponent = component.getContents().resolve(source, entity, recursionDepth + 1);
        for (final Component component2 : component.getSiblings()) {
            mutableComponent.append(updateForEntity(source, component2, entity, recursionDepth + 1));
        }
        return mutableComponent.withStyle(resolveStyle(source, component.getStyle(), entity, recursionDepth));
    }
    
    private static Style resolveStyle(final CommandSourceStack source, final Style style, final Entity entity, final int recursionDepth) throws CommandSyntaxException {
        final HoverEvent hoverEvent2 = style.getHoverEvent();
        if (!(hoverEvent2 instanceof HoverEvent.ShowText)) {
            return style;
        }
        final HoverEvent.ShowText showText = (HoverEvent.ShowText)hoverEvent2;
        try {
            final Component hoverEvent1 = showText.value();
            final HoverEvent hoverEvent1x = new HoverEvent.ShowText(updateForEntity(source, hoverEvent1, entity, recursionDepth + 1));
            return style.withHoverEvent(hoverEvent1x);
        }
        catch (final Throwable cause) {
            throw new MatchException(cause.toString(), cause);
        }
    }
    
    public static Component formatList(final Collection<String> elements) {
        return formatAndSortList(elements, content -> Component.literal(content).withStyle(ChatFormatting.GREEN));
    }
    
    public static <T extends Comparable<T>> Component formatAndSortList(final Collection<T> elements, final Function<T, Component> componentExtractor) {
        if (elements.isEmpty()) {
            return CommonComponents.EMPTY;
        }
        if (elements.size() == 1) {
            return componentExtractor.apply(elements.iterator().next());
        }
        final List<T> list = (List<T>)Lists.newArrayList((Iterable<?>)elements);
        list.sort(Comparable::compareTo);
        return formatList(list, (Function<Object, Component>)componentExtractor);
    }
    
    public static <T> Component formatList(final Collection<? extends T> elements, final Function<T, Component> componentExtractor) {
        return formatList(elements, ComponentUtils.DEFAULT_SEPARATOR, componentExtractor);
    }
    
    public static <T> MutableComponent formatList(final Collection<? extends T> elements, final Optional<? extends Component> optionalSeparator, final Function<T, Component> componentExtractor) {
        return formatList(elements, DataFixUtils.orElse(optionalSeparator, ComponentUtils.DEFAULT_SEPARATOR), componentExtractor);
    }
    
    public static Component formatList(final Collection<? extends Component> elements, final Component separator) {
        return formatList(elements, separator, (Function<Object, Component>)Function.identity());
    }
    
    public static <T> MutableComponent formatList(final Collection<? extends T> elements, final Component separator, final Function<T, Component> componentExtractor) {
        if (elements.isEmpty()) {
            return Component.empty();
        }
        if (elements.size() == 1) {
            return componentExtractor.apply((T)elements.iterator().next()).copy();
        }
        final MutableComponent mutableComponent = Component.empty();
        boolean flag = true;
        for (final T object : elements) {
            if (!flag) {
                mutableComponent.append(separator);
            }
            mutableComponent.append(componentExtractor.apply(object));
            flag = false;
        }
        return mutableComponent;
    }
    
    public static MutableComponent wrapInSquareBrackets(final Component toWrap) {
        return Component.translatable("chat.square_brackets", toWrap);
    }
    
    public static Component fromMessage(final Message message) {
        Component literal;
        if (message instanceof final Component component2) {
            final Component component = literal = component2;
        }
        else {
            literal = Component.literal(message.getString());
        }
        return literal;
    }
    
    public static boolean isTranslationResolvable(final Component component) {
        if (component != null) {
            final ComponentContents contents = component.getContents();
            if (contents instanceof final TranslatableContents translatableContents) {
                final String key = translatableContents.getKey();
                final String fallback = translatableContents.getFallback();
                return fallback != null || Language.getInstance().has(key);
            }
        }
        return true;
    }
    
    public static MutableComponent copyOnClickText(final String text) {
        return wrapInSquareBrackets(Component.literal(text).withStyle(style -> style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.CopyToClipboard(text)).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.copy.click"))).withInsertion(text)));
    }
    
    static {
        DEFAULT_SEPARATOR = Component.literal(", ").withStyle(ChatFormatting.GRAY);
        DEFAULT_NO_STYLE_SEPARATOR = Component.literal(", ");
    }
}
