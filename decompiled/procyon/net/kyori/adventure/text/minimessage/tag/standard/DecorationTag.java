// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.text.minimessage.tag.standard;

import java.util.function.Supplier;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.stream.Collector;
import net.kyori.adventure.text.format.Style;
import java.util.Objects;
import net.kyori.adventure.text.minimessage.internal.serializer.TokenEmitter;
import java.util.function.BiConsumer;
import net.kyori.adventure.text.format.StyleBuilderApplicable;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import java.util.Set;
import java.util.AbstractMap;
import net.kyori.adventure.text.minimessage.internal.serializer.StyleClaim;
import net.kyori.adventure.text.minimessage.internal.serializer.SerializableResolver;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.format.TextDecoration;
import java.util.Map;

final class DecorationTag
{
    private static final String B = "b";
    private static final String I = "i";
    private static final String EM = "em";
    private static final String OBF = "obf";
    private static final String ST = "st";
    private static final String U = "u";
    public static final String REVERT = "!";
    static final Map<TextDecoration, TagResolver> RESOLVERS;
    static final TagResolver RESOLVER;
    
    static Map.Entry<TextDecoration, Stream<TagResolver>> resolvers(final TextDecoration decoration, @Nullable final String shortName, @NotNull final String... secondaryAliases) {
        final String canonicalName = TextDecoration.NAMES.key(decoration);
        final Set<String> names = new HashSet<String>();
        names.add(canonicalName);
        if (shortName != null) {
            names.add(shortName);
        }
        Collections.addAll(names, secondaryAliases);
        return new AbstractMap.SimpleImmutableEntry<TextDecoration, Stream<TagResolver>>(decoration, Stream.concat((Stream<? extends TagResolver>)Stream.of(SerializableResolver.claimingStyle(names, (args, ctx) -> create(decoration, args, ctx), (StyleClaim<?>)claim(decoration, (state, emitter) -> emit(canonicalName, (shortName == null) ? canonicalName : shortName, state, emitter)))), names.stream().map(name -> TagResolver.resolver("!" + name, createNegated(decoration)))));
    }
    
    private DecorationTag() {
    }
    
    static Tag create(final TextDecoration toApply, final ArgumentQueue args, final Context ctx) {
        final boolean flag = !args.hasNext() || !args.pop().isFalse();
        return Tag.styling(toApply.withState(flag));
    }
    
    static Tag createNegated(final TextDecoration toApply) {
        return Tag.styling(toApply.withState(false));
    }
    
    @NotNull
    static StyleClaim<TextDecoration.State> claim(@NotNull final TextDecoration decoration, @NotNull final BiConsumer<TextDecoration.State, TokenEmitter> emitable) {
        Objects.requireNonNull(decoration, "decoration");
        return StyleClaim.claim("decoration_" + TextDecoration.NAMES.key(decoration), style -> style.decoration(decoration), state -> state != TextDecoration.State.NOT_SET, emitable);
    }
    
    static void emit(@NotNull final String longName, @NotNull final String shortName, final TextDecoration.State state, @NotNull final TokenEmitter emitter) {
        if (state == TextDecoration.State.FALSE) {
            emitter.tag("!" + longName);
        }
        else {
            emitter.tag(longName);
        }
    }
    
    static {
        RESOLVERS = Stream.of((Map.Entry[])new Map.Entry[] { resolvers(TextDecoration.OBFUSCATED, "obf", new String[0]), resolvers(TextDecoration.BOLD, "b", new String[0]), resolvers(TextDecoration.STRIKETHROUGH, "st", new String[0]), resolvers(TextDecoration.UNDERLINED, "u", new String[0]), resolvers(TextDecoration.ITALIC, "em", "i") }).collect((Collector<? super Map.Entry, ?, Map<TextDecoration, TagResolver>>)Collectors.toMap((Function<? super Map.Entry, ?>)Map.Entry::getKey, ent -> ent.getValue().collect((Collector<? super Object, ?, TagResolver>)TagResolver.toTagResolver()), (l, r) -> TagResolver.builder().resolver(l).resolver(r).build(), (Supplier<R>)LinkedHashMap::new));
        RESOLVER = TagResolver.resolver(DecorationTag.RESOLVERS.values());
    }
}
