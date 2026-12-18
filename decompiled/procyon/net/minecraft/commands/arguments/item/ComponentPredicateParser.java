// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments.item;

import java.util.stream.Stream;
import net.minecraft.util.parsing.packrat.commands.ResourceLookupRule;
import net.minecraft.util.parsing.packrat.ParseState;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.util.parsing.packrat.NamedRule;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.DynamicOps;
import net.minecraft.util.parsing.packrat.commands.TagParseRule;
import net.minecraft.nbt.NbtOps;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.serialization.Dynamic;
import net.minecraft.util.Util;
import net.minecraft.util.parsing.packrat.Rule;
import net.minecraft.util.Unit;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.Optional;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.parsing.packrat.commands.StringReaderTerms;
import net.minecraft.util.parsing.packrat.Term;
import net.minecraft.util.parsing.packrat.commands.IdentifierParseRule;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Dictionary;
import net.minecraft.util.parsing.packrat.Atom;
import java.util.List;
import net.minecraft.util.parsing.packrat.commands.Grammar;

public class ComponentPredicateParser
{
    public static <T, C, P> Grammar<List<T>> createGrammar(final Context<T, C, P> context) {
        final Atom<List<T>> atom = Atom.of("top");
        final Atom<Optional<T>> atom2 = Atom.of("type");
        final Atom<Unit> atom3 = Atom.of("any_type");
        final Atom<T> atom4 = Atom.of("element_type");
        final Atom<T> atom5 = Atom.of("tag_type");
        final Atom<List<T>> atom6 = Atom.of("conditions");
        final Atom<List<T>> atom7 = Atom.of("alternatives");
        final Atom<T> atom8 = Atom.of("term");
        final Atom<T> atom9 = Atom.of("negation");
        final Atom<T> atom10 = Atom.of("test");
        final Atom<C> atom11 = Atom.of("component_type");
        final Atom<P> atom12 = Atom.of("predicate_type");
        final Atom<Identifier> atom13 = Atom.of("id");
        final Atom<Dynamic<?>> atom14 = Atom.of("tag");
        final Dictionary<StringReader> dictionary = new Dictionary<StringReader>();
        final NamedRule<StringReader, Identifier> namedRule = dictionary.put(atom13, IdentifierParseRule.INSTANCE);
        final NamedRule<StringReader, List<T>> namedRule2 = dictionary.put(atom, Term.alternative(Term.sequence(dictionary.named(atom2), StringReaderTerms.character('['), Term.cut(), Term.optional(dictionary.named(atom6)), StringReaderTerms.character(']')), dictionary.named(atom2)), scope -> {
            final ImmutableList.Builder<Object> builder = ImmutableList.builder();
            final Optional optional = scope.getOrThrow((Atom<Optional>)atom1);
            final ImmutableList.Builder obj;
            Objects.requireNonNull(obj);
            optional.ifPresent(obj::add);
            final List<Object> list = scope.get((Atom<List<Object>>)atom5);
            if (list != null) {
                builder.addAll(list);
            }
            return builder.build();
        });
        dictionary.put(atom2, Term.alternative(dictionary.named(atom4), Term.sequence(StringReaderTerms.character('#'), Term.cut(), dictionary.named(atom5)), dictionary.named(atom3)), scope -> Optional.ofNullable(scope.getAny(atom3, atom4)));
        dictionary.put(atom3, StringReaderTerms.character('*'), scope -> Unit.INSTANCE);
        dictionary.put(atom4, (Rule<StringReader, T>)new ElementLookupRule(namedRule, (Context<Object, Object, Object>)context));
        dictionary.put(atom5, (Rule<StringReader, T>)new TagLookupRule(namedRule, (Context<Object, Object, Object>)context));
        dictionary.put(atom6, Term.sequence(dictionary.named(atom7), Term.optional((Term<Object>)Term.sequence(StringReaderTerms.character(','), dictionary.named(atom6)))), scope -> {
            final Object object = context.anyOf(scope.getOrThrow((Atom<List<Object>>)atom6));
            return (List<Object>)Optional.ofNullable((Object)scope.get((Atom<T>)atom5)).map(list -> Util.copyAndAdd(object, list)).orElse(List.of(object));
        });
        dictionary.put(atom7, Term.sequence(dictionary.named(atom8), Term.optional((Term<Object>)Term.sequence(StringReaderTerms.character('|'), dictionary.named(atom7)))), scope -> {
            final Object orThrow = scope.getOrThrow((Atom<Object>)atom7);
            return (List<Object>)Optional.ofNullable((Object)scope.get((Atom<T>)atom6)).map(list -> Util.copyAndAdd(orThrow, list)).orElse(List.of(orThrow));
        });
        dictionary.put(atom8, Term.alternative(dictionary.named(atom10), Term.sequence(StringReaderTerms.character('!'), dictionary.named(atom9))), scope -> scope.getAnyOrThrow(atom9, atom8));
        dictionary.put(atom9, dictionary.named(atom10), scope -> context.negate(scope.getOrThrow((Atom<Object>)atom9)));
        dictionary.putComplex(atom10, Term.alternative(Term.sequence(dictionary.named(atom11), StringReaderTerms.character('='), Term.cut(), dictionary.named(atom14)), Term.sequence(dictionary.named(atom12), StringReaderTerms.character('~'), Term.cut(), dictionary.named(atom14)), dictionary.named(atom11)), parseState -> {
            final Scope scope9 = parseState.scope();
            final Object object2 = scope9.get((Atom<Object>)atom11);
            try {
                if (object2 != null) {
                    final Dynamic<?> dynamic = scope9.getOrThrow((Atom<Dynamic<?>>)atom13);
                    return context.createPredicateTest(parseState.input(), object2, dynamic);
                }
                else {
                    final Object orThrow2 = scope9.getOrThrow((Atom<Object>)atom10);
                    final Dynamic<?> dynamic2 = scope9.get((Atom<Dynamic<?>>)atom13);
                    return (dynamic2 != null) ? context.createComponentTest(parseState.input(), orThrow2, dynamic2) : context.createComponentTest(parseState.input(), orThrow2);
                }
            }
            catch (final CommandSyntaxException var9x) {
                parseState.errorCollector().store(parseState.mark(), var9x);
                return null;
            }
        });
        dictionary.put(atom11, (Rule<StringReader, C>)new ComponentLookupRule(namedRule, (Context<Object, Object, Object>)context));
        dictionary.put(atom12, (Rule<StringReader, P>)new PredicateLookupRule(namedRule, (Context<Object, Object, Object>)context));
        dictionary.put(atom14, new TagParseRule<Object>(NbtOps.INSTANCE));
        return new Grammar<List<T>>(dictionary, namedRule2);
    }
    
    static class ComponentLookupRule<T, C, P> extends ResourceLookupRule<Context<T, C, P>, C>
    {
        ComponentLookupRule(final NamedRule<StringReader, Identifier> idParser, final Context<T, C, P> context) {
            super(idParser, context);
        }
        
        @Override
        protected C validateElement(final ImmutableStringReader reader, final Identifier elementType) throws Exception {
            return ((Context)super.context).lookupComponentType(reader, elementType);
        }
        
        @Override
        public Stream<Identifier> possibleResources() {
            return ((Context)super.context).listComponentTypes();
        }
    }
    
    static class ElementLookupRule<T, C, P> extends ResourceLookupRule<Context<T, C, P>, T>
    {
        ElementLookupRule(final NamedRule<StringReader, Identifier> idParser, final Context<T, C, P> context) {
            super(idParser, context);
        }
        
        @Override
        protected T validateElement(final ImmutableStringReader reader, final Identifier elementType) throws Exception {
            return ((Context)super.context).forElementType(reader, elementType);
        }
        
        @Override
        public Stream<Identifier> possibleResources() {
            return ((Context)super.context).listElementTypes();
        }
    }
    
    static class PredicateLookupRule<T, C, P> extends ResourceLookupRule<Context<T, C, P>, P>
    {
        PredicateLookupRule(final NamedRule<StringReader, Identifier> idParser, final Context<T, C, P> context) {
            super(idParser, context);
        }
        
        @Override
        protected P validateElement(final ImmutableStringReader reader, final Identifier elementType) throws Exception {
            return ((Context)super.context).lookupPredicateType(reader, elementType);
        }
        
        @Override
        public Stream<Identifier> possibleResources() {
            return ((Context)super.context).listPredicateTypes();
        }
    }
    
    static class TagLookupRule<T, C, P> extends ResourceLookupRule<Context<T, C, P>, T>
    {
        TagLookupRule(final NamedRule<StringReader, Identifier> idParser, final Context<T, C, P> context) {
            super(idParser, context);
        }
        
        @Override
        protected T validateElement(final ImmutableStringReader reader, final Identifier elementType) throws Exception {
            return ((Context)super.context).forTagType(reader, elementType);
        }
        
        @Override
        public Stream<Identifier> possibleResources() {
            return ((Context)super.context).listTagTypes();
        }
    }
    
    public interface Context<T, C, P>
    {
        T forElementType(final ImmutableStringReader p0, final Identifier p1) throws CommandSyntaxException;
        
        Stream<Identifier> listElementTypes();
        
        T forTagType(final ImmutableStringReader p0, final Identifier p1) throws CommandSyntaxException;
        
        Stream<Identifier> listTagTypes();
        
        C lookupComponentType(final ImmutableStringReader p0, final Identifier p1) throws CommandSyntaxException;
        
        Stream<Identifier> listComponentTypes();
        
        T createComponentTest(final ImmutableStringReader p0, final C p1, final Dynamic<?> p2) throws CommandSyntaxException;
        
        T createComponentTest(final ImmutableStringReader p0, final C p1);
        
        P lookupPredicateType(final ImmutableStringReader p0, final Identifier p1) throws CommandSyntaxException;
        
        Stream<Identifier> listPredicateTypes();
        
        T createPredicateTest(final ImmutableStringReader p0, final P p1, final Dynamic<?> p2) throws CommandSyntaxException;
        
        T negate(final T p0);
        
        T anyOf(final List<T> p0);
    }
}
