// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands.arguments;

import net.minecraft.world.level.storage.loot.functions.LootItemFunctions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import java.util.List;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.Message;
import net.minecraft.util.parsing.packrat.Scope;
import net.minecraft.commands.SharedSuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.ImmutableStringReader;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.util.parsing.packrat.NamedRule;
import net.minecraft.resources.Identifier;
import net.minecraft.util.parsing.packrat.Term;
import net.minecraft.util.parsing.packrat.commands.IdentifierParseRule;
import net.minecraft.util.parsing.packrat.Atom;
import com.mojang.brigadier.StringReader;
import net.minecraft.util.parsing.packrat.Dictionary;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.parsing.packrat.commands.Grammar;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import net.minecraft.core.Holder;
import com.mojang.brigadier.arguments.ArgumentType;

public class ResourceOrIdArgument<T> implements ArgumentType<Holder<T>>
{
    private static final Collection<String> EXAMPLES;
    public static final DynamicCommandExceptionType ERROR_FAILED_TO_PARSE;
    public static final Dynamic2CommandExceptionType ERROR_NO_SUCH_ELEMENT;
    public static final DynamicOps<Tag> OPS;
    private final HolderLookup.Provider registryLookup;
    private final Optional<? extends HolderLookup.RegistryLookup<T>> elementLookup;
    private final Codec<T> codec;
    private final Grammar<Result<T, Tag>> grammar;
    private final ResourceKey<? extends Registry<T>> registryKey;
    
    protected ResourceOrIdArgument(final CommandBuildContext registryLookup, final ResourceKey<? extends Registry<T>> registryKey, final Codec<T> codec) {
        this.registryLookup = registryLookup;
        this.elementLookup = (Optional<? extends HolderLookup.RegistryLookup<T>>)registryLookup.lookup((ResourceKey<? extends Registry<?>>)registryKey);
        this.registryKey = registryKey;
        this.codec = codec;
        this.grammar = createGrammar(registryKey, ResourceOrIdArgument.OPS);
    }
    
    public static <T, O> Grammar<Result<T, O>> createGrammar(final ResourceKey<? extends Registry<T>> registryKey, final DynamicOps<O> ops) {
        final Grammar<O> grammar = SnbtGrammar.createParser(ops);
        final Dictionary<StringReader> dictionary = new Dictionary<StringReader>();
        final Atom<Result<T, O>> atom = Atom.of("result");
        final Atom<Identifier> atom2 = Atom.of("id");
        final Atom<O> atom3 = Atom.of("value");
        dictionary.put(atom2, IdentifierParseRule.INSTANCE);
        dictionary.put(atom3, grammar.top().value());
        final NamedRule<StringReader, Result<T, O>> namedRule = dictionary.put(atom, Term.alternative(dictionary.named(atom2), dictionary.named(atom3)), scope -> {
            final Identifier identifier = scope.get((Atom<Identifier>)atom1);
            if (identifier != null) {
                return (Result<T, O>)new ReferenceResult(ResourceKey.create((ResourceKey<? extends Registry<Object>>)registryKey, identifier));
            }
            else {
                final Object orThrow = scope.getOrThrow((Atom<Object>)atom2);
                return (Result<T, O>)new InlineResult(orThrow);
            }
        });
        return new Grammar<Result<T, O>>(dictionary, namedRule);
    }
    
    public static LootTableArgument lootTable(final CommandBuildContext context) {
        return new LootTableArgument(context);
    }
    
    public static Holder<LootTable> getLootTable(final CommandContext<CommandSourceStack> context, final String name) throws CommandSyntaxException {
        return getResource(context, name);
    }
    
    public static LootModifierArgument lootModifier(final CommandBuildContext context) {
        return new LootModifierArgument(context);
    }
    
    public static Holder<LootItemFunction> getLootModifier(final CommandContext<CommandSourceStack> context, final String name) {
        return getResource(context, name);
    }
    
    public static LootPredicateArgument lootPredicate(final CommandBuildContext context) {
        return new LootPredicateArgument(context);
    }
    
    public static Holder<LootItemCondition> getLootPredicate(final CommandContext<CommandSourceStack> context, final String name) {
        return getResource(context, name);
    }
    
    public static DialogArgument dialog(final CommandBuildContext context) {
        return new DialogArgument(context);
    }
    
    public static Holder<Dialog> getDialog(final CommandContext<CommandSourceStack> context, final String name) {
        return getResource(context, name);
    }
    
    private static <T> Holder<T> getResource(final CommandContext<CommandSourceStack> context, final String name) {
        return context.getArgument(name, Holder.class);
    }
    
    @Override
    public Holder<T> parse(final StringReader reader) throws CommandSyntaxException {
        return this.parse(reader, this.grammar, ResourceOrIdArgument.OPS);
    }
    
    private <O> Holder<T> parse(final StringReader reader, final Grammar<Result<T, O>> grammar, final DynamicOps<O> ops) throws CommandSyntaxException {
        final Result<T, O> result = grammar.parseForCommands(reader);
        return this.elementLookup.isEmpty() ? null : result.parse(reader, this.registryLookup, ops, this.codec, (HolderLookup.RegistryLookup<T>)this.elementLookup.get());
    }
    
    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(final CommandContext<S> context, final SuggestionsBuilder builder) {
        return SharedSuggestionProvider.listSuggestions(context, builder, this.registryKey, SharedSuggestionProvider.ElementSuggestionType.ELEMENTS);
    }
    
    @Override
    public Collection<String> getExamples() {
        return ResourceOrIdArgument.EXAMPLES;
    }
    
    static {
        EXAMPLES = List.of("foo", "foo:bar", "012", "{}", "true");
        ERROR_FAILED_TO_PARSE = new DynamicCommandExceptionType(object -> Component.translatableEscape("argument.resource_or_id.failed_to_parse", object));
        ERROR_NO_SUCH_ELEMENT = new Dynamic2CommandExceptionType((object, object1) -> Component.translatableEscape("argument.resource_or_id.no_such_element", object, object1));
        OPS = NbtOps.INSTANCE;
    }
    
    public static class DialogArgument extends ResourceOrIdArgument<Dialog>
    {
        protected DialogArgument(final CommandBuildContext context) {
            super(context, Registries.DIALOG, Dialog.DIRECT_CODEC);
        }
    }
    
    record InlineResult<T, O>(O value) implements Result<T, O> {
        @Override
        public Holder<T> parse(final ImmutableStringReader reader, final HolderLookup.Provider registryLookup, final DynamicOps<O> ops, final Codec<T> codec, final HolderLookup.RegistryLookup<T> elementLookup) throws CommandSyntaxException {
            return Holder.direct(codec.parse(registryLookup.createSerializationContext(ops), this.value).getOrThrow(string -> ResourceOrIdArgument.ERROR_FAILED_TO_PARSE.createWithContext(reader, string)));
        }
    }
    
    public static class LootModifierArgument extends ResourceOrIdArgument<LootItemFunction>
    {
        protected LootModifierArgument(final CommandBuildContext context) {
            super(context, Registries.ITEM_MODIFIER, LootItemFunctions.ROOT_CODEC);
        }
    }
    
    public static class LootPredicateArgument extends ResourceOrIdArgument<LootItemCondition>
    {
        protected LootPredicateArgument(final CommandBuildContext context) {
            super(context, Registries.PREDICATE, LootItemCondition.DIRECT_CODEC);
        }
    }
    
    public static class LootTableArgument extends ResourceOrIdArgument<LootTable>
    {
        protected LootTableArgument(final CommandBuildContext context) {
            super(context, Registries.LOOT_TABLE, LootTable.DIRECT_CODEC);
        }
    }
    
    record ReferenceResult<T, O>(ResourceKey<T> key) implements Result<T, O> {
        @Override
        public Holder<T> parse(final ImmutableStringReader reader, final HolderLookup.Provider registryLookup, final DynamicOps<O> ops, final Codec<T> codec, final HolderLookup.RegistryLookup<T> elementLookup) throws CommandSyntaxException {
            return elementLookup.get(this.key).orElseThrow(() -> ResourceOrIdArgument.ERROR_NO_SUCH_ELEMENT.createWithContext(reader, this.key.identifier(), this.key.registry()));
        }
    }
    
    public sealed interface Result<T, O> permits InlineResult, ReferenceResult
    {
        Holder<T> parse(final ImmutableStringReader p0, final HolderLookup.Provider p1, final DynamicOps<O> p2, final Codec<T> p3, final HolderLookup.RegistryLookup<T> p4) throws CommandSyntaxException;
    }
}
