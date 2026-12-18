// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.brigadier;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Locale;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import java.util.Set;
import java.util.LinkedHashSet;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import io.papermc.paper.brigadier.TagParseCommandSyntaxException;
import com.mojang.brigadier.context.CommandContextBuilder;
import java.util.Optional;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.ContextChain;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import java.util.function.Predicate;
import com.mojang.brigadier.tree.RootCommandNode;

public class CommandDispatcher<S>
{
    public static final String ARGUMENT_SEPARATOR = " ";
    public static final char ARGUMENT_SEPARATOR_CHAR = ' ';
    private static final String USAGE_OPTIONAL_OPEN = "[";
    private static final String USAGE_OPTIONAL_CLOSE = "]";
    private static final String USAGE_REQUIRED_OPEN = "(";
    private static final String USAGE_REQUIRED_CLOSE = ")";
    private static final String USAGE_OR = "|";
    private final RootCommandNode<S> root;
    private final Predicate<CommandNode<S>> hasCommand;
    private ResultConsumer<S> consumer;
    
    public CommandDispatcher(final RootCommandNode<S> root) {
        this.hasCommand = new Predicate<CommandNode<S>>() {
            @Override
            public boolean test(final CommandNode<S> input) {
                return input != null && (input.getCommand() != null || input.getChildren().stream().anyMatch(CommandDispatcher.this.hasCommand));
            }
        };
        this.consumer = ((c, s, r) -> {});
        this.root = root;
    }
    
    public CommandDispatcher() {
        this((RootCommandNode)new RootCommandNode());
    }
    
    public LiteralCommandNode<S> register(final LiteralArgumentBuilder<S> command) {
        final LiteralCommandNode<S> build = command.build();
        this.root.addChild(build);
        return build;
    }
    
    public void setConsumer(final ResultConsumer<S> consumer) {
        this.consumer = consumer;
    }
    
    public int execute(final String input, final S source) throws CommandSyntaxException {
        return this.execute(new StringReader(input), source);
    }
    
    public int execute(final StringReader input, final S source) throws CommandSyntaxException {
        final ParseResults<S> parse = this.parse(input, source);
        return this.execute(parse);
    }
    
    public int execute(final ParseResults<S> parse) throws CommandSyntaxException {
        if (parse.getReader().canRead()) {
            if (parse.getExceptions().size() == 1) {
                throw parse.getExceptions().values().iterator().next();
            }
            if (parse.getContext().getRange().isEmpty()) {
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(parse.getReader());
            }
            throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(parse.getReader());
        }
        else {
            final String command = parse.getReader().getString();
            final CommandContext<S> original = parse.getContext().build(command);
            final Optional<ContextChain<S>> flatContext = ContextChain.tryFlatten(original);
            if (!flatContext.isPresent()) {
                this.consumer.onCommandComplete(original, false, 0);
                throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(parse.getReader());
            }
            return flatContext.get().executeAll(original.getSource(), this.consumer);
        }
    }
    
    public ParseResults<S> parse(final String command, final S source) {
        return this.parse(new StringReader(command), source);
    }
    
    public ParseResults<S> parse(final StringReader command, final S source) {
        final CommandContextBuilder<S> context = new CommandContextBuilder<S>(this, source, this.root, command.getCursor());
        return this.parseNodes(this.root, command, context);
    }
    
    private ParseResults<S> parseNodes(final CommandNode<S> node, final StringReader originalReader, final CommandContextBuilder<S> contextSoFar) {
        final S source = contextSoFar.getSource();
        Map<CommandNode<S>, CommandSyntaxException> errors = null;
        List<ParseResults<S>> potentials = null;
        final int cursor = originalReader.getCursor();
        for (final CommandNode<S> child : node.getRelevantNodes(originalReader, source)) {
            if (!child.canUse(source)) {
                continue;
            }
            final CommandContextBuilder<S> context = contextSoFar.copy();
            final StringReader reader = new StringReader(originalReader);
            boolean stop = false;
            try {
                try {
                    child.parse(reader, context);
                }
                catch (final TagParseCommandSyntaxException e) {
                    stop = true;
                    throw e;
                }
                catch (final RuntimeException ex) {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(reader, ex.getMessage());
                }
                if (reader.canRead() && reader.peek() != ' ') {
                    throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherExpectedArgumentSeparator().createWithContext(reader);
                }
            }
            catch (final CommandSyntaxException ex2) {
                if (errors == null) {
                    errors = new LinkedHashMap<CommandNode<S>, CommandSyntaxException>();
                }
                errors.put(child, ex2);
                reader.setCursor(cursor);
                if (stop) {
                    return new ParseResults<S>(contextSoFar, originalReader, errors);
                }
                continue;
            }
            context.withCommand(child.getCommand());
            if (reader.canRead((child.getRedirect() == null) ? 2 : 1)) {
                reader.skip();
                if (child.getRedirect() != null) {
                    final CommandContextBuilder<S> childContext = new CommandContextBuilder<S>(this, source, child.getRedirect(), reader.getCursor());
                    final ParseResults<S> parse = this.parseNodes(child.getRedirect(), reader, childContext);
                    context.withChild(parse.getContext());
                    return new ParseResults<S>(context, parse.getReader(), parse.getExceptions());
                }
                final ParseResults<S> parse2 = this.parseNodes(child, reader, context);
                if (potentials == null) {
                    potentials = new ArrayList<ParseResults<S>>(1);
                }
                potentials.add(parse2);
            }
            else {
                if (potentials == null) {
                    potentials = new ArrayList<ParseResults<S>>(1);
                }
                potentials.add(new ParseResults<S>(context, reader, Collections.emptyMap()));
            }
        }
        if (potentials != null) {
            if (potentials.size() > 1) {
                potentials.sort((a, b) -> {
                    if (!a.getReader().canRead() && b.getReader().canRead()) {
                        return -1;
                    }
                    else if (a.getReader().canRead() && !b.getReader().canRead()) {
                        return 1;
                    }
                    else if (a.getExceptions().isEmpty() && !b.getExceptions().isEmpty()) {
                        return -1;
                    }
                    else if (!a.getExceptions().isEmpty() && b.getExceptions().isEmpty()) {
                        return 1;
                    }
                    else {
                        return 0;
                    }
                });
            }
            return potentials.get(0);
        }
        return new ParseResults<S>(contextSoFar, originalReader, (errors == null) ? Collections.emptyMap() : errors);
    }
    
    public String[] getAllUsage(final CommandNode<S> node, final S source, final boolean restricted) {
        final ArrayList<String> result = new ArrayList<String>();
        this.getAllUsage(node, source, result, "", restricted);
        return result.toArray(new String[result.size()]);
    }
    
    private void getAllUsage(final CommandNode<S> node, final S source, final ArrayList<String> result, final String prefix, final boolean restricted) {
        if (restricted && !node.canUse(source)) {
            return;
        }
        if (node.getCommand() != null) {
            result.add(prefix);
        }
        if (node.getRedirect() != null) {
            final String redirect = (node.getRedirect() == this.root) ? "..." : ("-> " + node.getRedirect().getUsageText());
            result.add(prefix.isEmpty() ? (node.getUsageText() + " " + redirect) : (prefix + " " + redirect));
        }
        else if (!node.getChildren().isEmpty()) {
            for (final CommandNode<S> child : node.getChildren()) {
                this.getAllUsage(child, source, result, prefix.isEmpty() ? child.getUsageText() : (prefix + " " + child.getUsageText()), restricted);
            }
        }
    }
    
    public Map<CommandNode<S>, String> getSmartUsage(final CommandNode<S> node, final S source) {
        final Map<CommandNode<S>, String> result = new LinkedHashMap<CommandNode<S>, String>();
        final boolean optional = node.getCommand() != null;
        for (final CommandNode<S> child : node.getChildren()) {
            final String usage = this.getSmartUsage(child, source, optional, false);
            if (usage != null) {
                result.put(child, usage);
            }
        }
        return result;
    }
    
    private String getSmartUsage(final CommandNode<S> node, final S source, final boolean optional, final boolean deep) {
        if (source != null && !node.canUse(source)) {
            return null;
        }
        final String self = optional ? ("[" + node.getUsageText()) : node.getUsageText();
        final boolean childOptional = node.getCommand() != null;
        final String open = childOptional ? "[" : "(";
        final String close = childOptional ? "]" : ")";
        if (!deep) {
            if (node.getRedirect() != null) {
                final String redirect = (node.getRedirect() == this.root) ? "..." : ("-> " + node.getRedirect().getUsageText());
                return self + " " + redirect;
            }
            final Collection<CommandNode<S>> children = node.getChildren().stream().filter(c -> source == null || c.canUse(source)).collect((Collector<? super CommandNode<S>, ?, Collection<CommandNode<S>>>)Collectors.toList());
            if (children.size() == 1) {
                final String usage = this.getSmartUsage(children.iterator().next(), source, childOptional, childOptional);
                if (usage != null) {
                    return self + " " + usage;
                }
            }
            else if (children.size() > 1) {
                final Set<String> childUsage = new LinkedHashSet<String>();
                for (final CommandNode<S> child : children) {
                    final String usage2 = this.getSmartUsage(child, source, childOptional, true);
                    if (usage2 != null) {
                        childUsage.add(usage2);
                    }
                }
                if (childUsage.size() == 1) {
                    final String usage3 = childUsage.iterator().next();
                    return self + " " + (childOptional ? /* invokedynamic(!) */ProcyonInvokeDynamicHelper_41.invoke(usage3) : usage3);
                }
                if (childUsage.size() > 1) {
                    final StringBuilder builder = new StringBuilder(open);
                    int count = 0;
                    for (final CommandNode<S> child2 : children) {
                        if (count > 0) {
                            builder.append("|");
                        }
                        builder.append(child2.getUsageText());
                        ++count;
                    }
                    if (count > 0) {
                        builder.append(close);
                        return self + " " + builder.toString();
                    }
                }
            }
        }
        return self;
    }
    
    public CompletableFuture<Suggestions> getCompletionSuggestions(final ParseResults<S> parse) {
        return this.getCompletionSuggestions(parse, parse.getReader().getTotalLength());
    }
    
    public CompletableFuture<Suggestions> getCompletionSuggestions(final ParseResults<S> parse, final int cursor) {
        final CommandContextBuilder<S> context = parse.getContext();
        final SuggestionContext<S> nodeBeforeCursor = context.findSuggestionContext(cursor);
        final CommandNode<S> parent = nodeBeforeCursor.parent;
        final int start = Math.min(nodeBeforeCursor.startPos, cursor);
        final String fullInput = parse.getReader().getString();
        final String truncatedInput = fullInput.substring(0, cursor);
        final String truncatedInputLowerCase = truncatedInput.toLowerCase(Locale.ROOT);
        final CompletableFuture<Suggestions>[] futures = new CompletableFuture[parent.getChildren().size()];
        int i = 0;
        for (final CommandNode<S> node : parent.getChildren()) {
            CompletableFuture<Suggestions> future = Suggestions.empty();
            Label_0169: {
                if (parent == this.root) {
                    if (!node.canUse(context.getSource())) {
                        break Label_0169;
                    }
                }
                try {
                    future = node.listSuggestions(context.build(truncatedInput), new SuggestionsBuilder(truncatedInput, truncatedInputLowerCase, start));
                }
                catch (final CommandSyntaxException ex) {}
            }
            futures[i++] = future;
        }
        final CompletableFuture<Suggestions> result = new CompletableFuture<Suggestions>();
        CompletableFuture.allOf((CompletableFuture<?>[])futures).whenComplete(($, throwable) -> {
            if (throwable != null) {
                result.completeExceptionally(throwable);
                return;
            }
            else {
                final List<Suggestions> suggestions = new ArrayList<Suggestions>();
                int j = 0;
                for (int length = futures.length; j < length; ++j) {
                    final CompletableFuture<Suggestions> future2 = futures[j];
                    suggestions.add(future2.join());
                }
                result.complete(Suggestions.merge(fullInput, (Collection)suggestions));
                return;
            }
        });
        return result;
    }
    
    public RootCommandNode<S> getRoot() {
        return this.root;
    }
    
    public Collection<String> getPath(final CommandNode<S> target) {
        final List<List<CommandNode<S>>> nodes = new ArrayList<List<CommandNode<S>>>();
        this.addPaths(this.root, nodes, new ArrayList<CommandNode<S>>());
        for (final List<CommandNode<S>> list : nodes) {
            if (list.get(list.size() - 1) == target) {
                final List<String> result = new ArrayList<String>(list.size());
                for (final CommandNode<S> node : list) {
                    if (node != this.root) {
                        result.add(node.getName());
                    }
                }
                return result;
            }
        }
        return (Collection<String>)Collections.emptyList();
    }
    
    public CommandNode<S> findNode(final Collection<String> path) {
        CommandNode<S> node = this.root;
        for (final String name : path) {
            node = node.getChild(name);
            if (node == null) {
                return null;
            }
        }
        return node;
    }
    
    public void findAmbiguities(final AmbiguityConsumer<S> consumer) {
        this.root.findAmbiguities(consumer);
    }
    
    private void addPaths(final CommandNode<S> node, final List<List<CommandNode<S>>> result, final List<CommandNode<S>> parents) {
        final List<CommandNode<S>> current = new ArrayList<CommandNode<S>>(parents);
        current.add(node);
        result.add(current);
        for (final CommandNode<S> child : node.getChildren()) {
            this.addPaths(child, result, current);
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_41
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_41.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_41.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_41.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_41.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_41.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), "[\u0001]")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_41.fence = 1;
                ProcyonInvokeDynamicHelper_41.handle = handle;
                ProcyonInvokeDynamicHelper_41.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_41.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
