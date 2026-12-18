// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier.bukkit;

import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Spliterator;
import com.google.common.base.Function;
import com.google.common.collect.Iterators;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.Objects;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import io.papermc.paper.command.brigadier.PaperBrigadier;
import java.util.Iterator;
import com.mojang.brigadier.tree.CommandNode;
import org.jetbrains.annotations.Nullable;
import io.papermc.paper.command.brigadier.PaperCommands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import org.bukkit.command.Command;
import java.util.HashMap;

public class BukkitBrigForwardingMap extends HashMap<String, Command>
{
    public static BukkitBrigForwardingMap INSTANCE;
    private final EntrySet entrySet;
    private final KeySet keySet;
    private final Values values;
    
    public BukkitBrigForwardingMap() {
        this.entrySet = new EntrySet();
        this.keySet = new KeySet();
        this.values = new Values();
    }
    
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return PaperCommands.INSTANCE.getDispatcherInternal();
    }
    
    @Override
    public int size() {
        return this.getDispatcher().getRoot().getChildren().size();
    }
    
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }
    
    @Override
    public boolean containsKey(final Object key) {
        if (key instanceof final String stringKey) {
            return this.getDispatcher().getRoot().getChild(stringKey) != null;
        }
        return false;
    }
    
    @Override
    public boolean containsValue(@Nullable final Object value) {
        if (!(value instanceof Command)) {
            return false;
        }
        for (final CommandNode<CommandSourceStack> child : this.getDispatcher().getRoot().getChildren()) {
            if (child instanceof final BukkitCommandNode bukkitCommandNode) {
                return bukkitCommandNode.getBukkitCommand().equals(value);
            }
        }
        return false;
    }
    
    @Override
    public Command get(final Object key) {
        final CommandNode<?> node = this.getDispatcher().getRoot().getChild((String)key);
        if (node == null) {
            return null;
        }
        if (node instanceof final BukkitCommandNode bukkitCommandNode) {
            return bukkitCommandNode.getBukkitCommand();
        }
        return PaperBrigadier.wrapNode(node);
    }
    
    @Nullable
    @Override
    public Command put(final String key, final Command value) {
        final Command old = this.get(key);
        this.getDispatcher().getRoot().removeCommand(key);
        if (value instanceof final VanillaCommandWrapper wrapper) {
            if (wrapper.getName().equals(key)) {
                this.getDispatcher().getRoot().addChild(wrapper.vanillaCommand);
                return old;
            }
        }
        this.getDispatcher().getRoot().addChild(BukkitCommandNode.of(key, value));
        return old;
    }
    
    @Override
    public Command remove(final Object key) {
        if (key instanceof final String string) {
            final Command old = this.get(key);
            if (old != null) {
                this.getDispatcher().getRoot().removeCommand(string);
            }
            return old;
        }
        return null;
    }
    
    @Override
    public boolean remove(final Object key, final Object value) {
        final Command old = this.get(key);
        if (Objects.equals(old, value)) {
            this.remove(key);
            return true;
        }
        return false;
    }
    
    @Override
    public void putAll(@NotNull final Map<? extends String, ? extends Command> m) {
        for (final Map.Entry<? extends String, ? extends Command> entry : m.entrySet()) {
            this.put((String)entry.getKey(), (Command)entry.getValue());
        }
    }
    
    @Override
    public void clear() {
        this.getDispatcher().getRoot().clearAll();
    }
    
    @NotNull
    @Override
    public Set<String> keySet() {
        return this.keySet;
    }
    
    @NotNull
    @Override
    public Collection<Command> values() {
        return this.values;
    }
    
    @NotNull
    @Override
    public Set<Map.Entry<String, Command>> entrySet() {
        return this.entrySet;
    }
    
    private Map.Entry<String, Command> nodeToEntry(final CommandNode<?> node) {
        if (node instanceof final BukkitCommandNode bukkitCommandNode) {
            return this.mutableEntry(bukkitCommandNode.getName(), bukkitCommandNode.getBukkitCommand());
        }
        final Command wrapped = PaperBrigadier.wrapNode(node);
        return this.mutableEntry(node.getName(), wrapped);
    }
    
    private Map.Entry<String, Command> mutableEntry(final String key, final Command command) {
        return new Map.Entry<String, Command>() {
            @Override
            public String getKey() {
                return key;
            }
            
            @Override
            public Command getValue() {
                return command;
            }
            
            @Override
            public Command setValue(final Command value) {
                return BukkitBrigForwardingMap.this.put(key, value);
            }
        };
    }
    
    static {
        BukkitBrigForwardingMap.INSTANCE = new BukkitBrigForwardingMap();
    }
    
    final class Values extends AbstractCollection<Command>
    {
        @Override
        public Iterator<Command> iterator() {
            final Iterator<CommandNode<CommandSourceStack>> iterator = new ArrayList<CommandNode<CommandSourceStack>>((Collection<? extends CommandNode<CommandSourceStack>>)BukkitBrigForwardingMap.this.getDispatcher().getRoot().getChildren()).iterator();
            return new Iterator<Command>() {
                private CommandNode<CommandSourceStack> lastFetched;
                
                @Override
                public void remove() {
                    if (this.lastFetched == null) {
                        throw new IllegalStateException("next not yet called");
                    }
                    BukkitBrigForwardingMap.this.remove(this.lastFetched.getName());
                    iterator.remove();
                }
                
                @Override
                public boolean hasNext() {
                    return iterator.hasNext();
                }
                
                @Override
                public Command next() {
                    final CommandNode<CommandSourceStack> next = iterator.next();
                    this.lastFetched = next;
                    if (next instanceof final BukkitCommandNode bukkitCommandNode) {
                        return bukkitCommandNode.getBukkitCommand();
                    }
                    return PaperBrigadier.wrapNode(next);
                }
            };
        }
        
        @Override
        public int size() {
            return BukkitBrigForwardingMap.this.getDispatcher().getRoot().getChildren().size();
        }
        
        @Override
        public void clear() {
            BukkitBrigForwardingMap.this.clear();
        }
    }
    
    final class KeySet extends AbstractSet<String>
    {
        @Override
        public int size() {
            return BukkitBrigForwardingMap.this.size();
        }
        
        @Override
        public void clear() {
            BukkitBrigForwardingMap.this.clear();
        }
        
        @Override
        public Iterator<String> iterator() {
            return Iterators.transform(BukkitBrigForwardingMap.this.values.iterator(), (Function<? super Command, ? extends String>)Command::getName);
        }
        
        @Override
        public boolean contains(final Object o) {
            return BukkitBrigForwardingMap.this.containsKey(o);
        }
        
        @Override
        public boolean remove(final Object o) {
            return BukkitBrigForwardingMap.this.remove(o) != null;
        }
        
        @Override
        public Spliterator<String> spliterator() {
            return this.entryStream().spliterator();
        }
        
        @Override
        public void forEach(final Consumer<? super String> action) {
            this.entryStream().forEach(action);
        }
        
        private Stream<String> entryStream() {
            return BukkitBrigForwardingMap.this.getDispatcher().getRoot().getChildren().stream().map((java.util.function.Function<? super CommandNode<Object>, ? extends String>)CommandNode::getName);
        }
    }
    
    final class EntrySet extends AbstractSet<Map.Entry<String, Command>>
    {
        @Override
        public int size() {
            return BukkitBrigForwardingMap.this.size();
        }
        
        @Override
        public void clear() {
            BukkitBrigForwardingMap.this.clear();
        }
        
        @Override
        public Iterator<Map.Entry<String, Command>> iterator() {
            return this.entryStream().iterator();
        }
        
        @Override
        public boolean contains(final Object o) {
            if (o instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                final Object key = entry.getKey();
                final Command candidate = BukkitBrigForwardingMap.this.get(key);
                return candidate != null && candidate.equals(entry.getValue());
            }
            return false;
        }
        
        @Override
        public boolean remove(final Object o) {
            if (o instanceof Map.Entry) {
                final Map.Entry<?, ?> e = (Map.Entry<?, ?>)o;
                final Object key = e.getKey();
                final Object value = e.getValue();
                return BukkitBrigForwardingMap.this.remove(key, value);
            }
            return false;
        }
        
        @Override
        public Spliterator<Map.Entry<String, Command>> spliterator() {
            return this.entryStream().spliterator();
        }
        
        @Override
        public void forEach(final Consumer<? super Map.Entry<String, Command>> action) {
            this.entryStream().forEach(action);
        }
        
        private Stream<Map.Entry<String, Command>> entryStream() {
            return BukkitBrigForwardingMap.this.getDispatcher().getRoot().getChildren().stream().map((java.util.function.Function<? super CommandNode<Object>, ? extends Map.Entry<String, Command>>)BukkitBrigForwardingMap.this::nodeToEntry);
        }
    }
}
