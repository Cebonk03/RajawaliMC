// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.net.URI;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.resources.Identifier;
import java.util.UUID;
import java.util.Date;
import net.minecraft.network.chat.contents.ObjectContents;
import net.minecraft.network.chat.contents.objects.ObjectInfo;
import net.minecraft.network.chat.contents.SelectorContents;
import net.minecraft.network.chat.contents.ScoreContents;
import com.mojang.datafixers.util.Either;
import net.minecraft.commands.arguments.selector.SelectorPattern;
import net.minecraft.network.chat.contents.NbtContents;
import net.minecraft.network.chat.contents.data.DataSource;
import net.minecraft.network.chat.contents.KeybindContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import java.util.Collections;
import com.google.common.collect.Lists;
import net.minecraft.util.FormattedCharSequence;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.network.chat.contents.PlainTextContents;
import java.util.List;
import java.util.Optional;
import java.util.Iterator;
import com.google.common.collect.Streams;
import java.util.function.Function;
import java.util.stream.Stream;
import com.mojang.brigadier.Message;

public interface Component extends Message, FormattedText, Iterable<Component>
{
    default Stream<Component> stream() {
        return Streams.concat(new Stream[] { Stream.of(this), this.getSiblings().stream().flatMap((Function<? super Object, ? extends Stream<?>>)Component::stream) });
    }
    
    default Iterator<Component> iterator() {
        return this.stream().iterator();
    }
    
    Style getStyle();
    
    ComponentContents getContents();
    
    default String getString() {
        return super.getString();
    }
    
    default String getString(final int maxLength) {
        final StringBuilder stringBuilder = new StringBuilder();
        this.visit(content -> {
            final int i = maxLength - stringBuilder.length();
            if (i <= 0) {
                return Component.STOP_ITERATION;
            }
            else {
                stringBuilder.append((content.length() <= i) ? content : content.substring(0, i));
                return Optional.empty();
            }
        });
        return stringBuilder.toString();
    }
    
    List<Component> getSiblings();
    
    default String tryCollapseToString() {
        final ComponentContents contents = this.getContents();
        if (contents instanceof final PlainTextContents plainTextContents) {
            if (this.getSiblings().isEmpty() && this.getStyle().isEmpty()) {
                return plainTextContents.text();
            }
        }
        return null;
    }
    
    default MutableComponent plainCopy() {
        return MutableComponent.create(this.getContents());
    }
    
    default MutableComponent copy() {
        return new MutableComponent(this.getContents(), new ArrayList<Component>(this.getSiblings()), this.getStyle());
    }
    
    FormattedCharSequence getVisualOrderText();
    
    default <T> Optional<T> visit(final StyledContentConsumer<T> acceptor, final Style style) {
        final Style style2 = this.getStyle().applyTo(style);
        final Optional<T> optional = this.getContents().visit(acceptor, style2);
        if (optional.isPresent()) {
            return optional;
        }
        for (final Component component : this.getSiblings()) {
            final Optional<T> optional2 = (Optional<T>)component.visit((StyledContentConsumer<Object>)acceptor, style2);
            if (optional2.isPresent()) {
                return optional2;
            }
        }
        return Optional.empty();
    }
    
    default <T> Optional<T> visit(final ContentConsumer<T> acceptor) {
        final Optional<T> optional = this.getContents().visit(acceptor);
        if (optional.isPresent()) {
            return optional;
        }
        for (final Component component : this.getSiblings()) {
            final Optional<T> optional2 = (Optional<T>)component.visit((ContentConsumer<Object>)acceptor);
            if (optional2.isPresent()) {
                return optional2;
            }
        }
        return Optional.empty();
    }
    
    default List<Component> toFlatList() {
        return this.toFlatList(Style.EMPTY);
    }
    
    default List<Component> toFlatList(final Style style) {
        final List<Component> list = (List<Component>)Lists.newArrayList();
        this.visit((style1, content) -> {
            if (!content.isEmpty()) {
                list.add(literal(content).withStyle(style1));
            }
            return Optional.empty();
        }, style);
        return list;
    }
    
    default boolean contains(final Component other) {
        if (this.equals(other)) {
            return true;
        }
        final List<Component> list = this.toFlatList();
        final List<Component> list2 = other.toFlatList(this.getStyle());
        return Collections.indexOfSubList(list, list2) != -1;
    }
    
    default Component nullToEmpty(final String text) {
        return (text != null) ? literal(text) : CommonComponents.EMPTY;
    }
    
    default MutableComponent literal(final String text) {
        return MutableComponent.create(PlainTextContents.create(text));
    }
    
    default MutableComponent translatable(final String key) {
        return MutableComponent.create(new TranslatableContents(key, null, TranslatableContents.NO_ARGS));
    }
    
    default MutableComponent translatable(final String key, final Object... args) {
        return MutableComponent.create(new TranslatableContents(key, null, args));
    }
    
    default MutableComponent translatableEscape(final String key, final Object... args) {
        for (int i = 0; i < args.length; ++i) {
            final Object object = args[i];
            if (!TranslatableContents.isAllowedPrimitiveArgument(object) && !(object instanceof Component)) {
                args[i] = String.valueOf(object);
            }
        }
        return translatable(key, args);
    }
    
    default MutableComponent translatableWithFallback(final String key, final String fallback) {
        return MutableComponent.create(new TranslatableContents(key, fallback, TranslatableContents.NO_ARGS));
    }
    
    default MutableComponent translatableWithFallback(final String key, final String fallback, final Object... args) {
        return MutableComponent.create(new TranslatableContents(key, fallback, args));
    }
    
    default MutableComponent empty() {
        return MutableComponent.create(PlainTextContents.EMPTY);
    }
    
    default MutableComponent keybind(final String name) {
        return MutableComponent.create(new KeybindContents(name));
    }
    
    default MutableComponent nbt(final String nbtPathPattern, final boolean interpreting, final Optional<Component> separator, final DataSource dataSource) {
        return MutableComponent.create(new NbtContents(nbtPathPattern, interpreting, separator, dataSource));
    }
    
    default MutableComponent score(final SelectorPattern selectorPattern, final String objective) {
        return MutableComponent.create(new ScoreContents(Either.left(selectorPattern), objective));
    }
    
    default MutableComponent score(final String name, final String objective) {
        return MutableComponent.create(new ScoreContents(Either.right(name), objective));
    }
    
    default MutableComponent selector(final SelectorPattern selectorPattern, final Optional<Component> separator) {
        return MutableComponent.create(new SelectorContents(selectorPattern, separator));
    }
    
    default MutableComponent object(final ObjectInfo contents) {
        return MutableComponent.create(new ObjectContents(contents));
    }
    
    default Component translationArg(final Date date) {
        return literal(date.toString());
    }
    
    default Component translationArg(final Message message) {
        Component literal;
        if (message instanceof final Component component2) {
            final Component component = literal = component2;
        }
        else {
            literal = literal(message.getString());
        }
        return literal;
    }
    
    default Component translationArg(final UUID uuid) {
        return literal(uuid.toString());
    }
    
    default Component translationArg(final Identifier location) {
        return literal(location.toString());
    }
    
    default Component translationArg(final ChunkPos chunkPos) {
        return literal(chunkPos.toString());
    }
    
    default Component translationArg(final URI uri) {
        return literal(uri.toString());
    }
}
