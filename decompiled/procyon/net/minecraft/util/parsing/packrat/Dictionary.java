// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import java.util.function.Supplier;
import java.util.Objects;
import java.util.List;
import java.util.function.Function;
import java.util.IdentityHashMap;
import java.util.Map;

public class Dictionary<S>
{
    private final Map<Atom<?>, Entry<S, ?>> terms;
    
    public Dictionary() {
        this.terms = new IdentityHashMap<Atom<?>, Entry<S, ?>>();
    }
    
    public <T> NamedRule<S, T> put(final Atom<T> name, final Rule<S, T> rule) {
        final Entry<S, T> entry = (Entry<S, T>)this.terms.computeIfAbsent(name, Entry::new);
        if (entry.value != null) {
            throw new IllegalArgumentException("Trying to override rule: " + String.valueOf(name));
        }
        entry.value = rule;
        return entry;
    }
    
    public <T> NamedRule<S, T> putComplex(final Atom<T> name, final Term<S> term, final Rule.RuleAction<S, T> ruleAction) {
        return this.put(name, (Rule<S, T>)Rule.fromTerm(term, (Rule.RuleAction<S, T>)ruleAction));
    }
    
    public <T> NamedRule<S, T> put(final Atom<T> name, final Term<S> term, final Rule.SimpleRuleAction<S, T> ruleAction) {
        return this.put(name, (Rule<S, T>)Rule.fromTerm(term, (Rule.SimpleRuleAction<S, T>)ruleAction));
    }
    
    public void checkAllBound() {
        final List<? extends Atom<?>> list = (List<? extends Atom<?>>)this.terms.entrySet().stream().filter(entry -> entry.getValue().value == null).map((Function<? super Object, ?>)Map.Entry::getKey).toList();
        if (!list.isEmpty()) {
            throw new IllegalStateException("Unbound names: " + String.valueOf(list));
        }
    }
    
    public <T> NamedRule<S, T> getOrThrow(final Atom<T> name) {
        return Objects.requireNonNull(this.terms.get(name), () -> "No rule called " + String.valueOf(name));
    }
    
    public <T> NamedRule<S, T> forward(final Atom<T> name) {
        return this.getOrCreateEntry(name);
    }
    
    private <T> Entry<S, T> getOrCreateEntry(final Atom<T> name) {
        return (Entry)this.terms.computeIfAbsent(name, Entry::new);
    }
    
    public <T> Term<S> named(final Atom<T> name) {
        return new Reference<S, Object>(this.getOrCreateEntry(name), name);
    }
    
    public <T> Term<S> namedWithAlias(final Atom<T> name, final Atom<T> alias) {
        return new Reference<S, Object>(this.getOrCreateEntry(name), alias);
    }
    
    static class Entry<S, T> implements NamedRule<S, T>, Supplier<String>
    {
        private final Atom<T> name;
        Rule<S, T> value;
        
        private Entry(final Atom<T> name) {
            this.name = name;
        }
        
        @Override
        public Atom<T> name() {
            return this.name;
        }
        
        @Override
        public Rule<S, T> value() {
            return Objects.requireNonNull(this.value, this);
        }
        
        @Override
        public String get() {
            return "Unbound rule " + String.valueOf(this.name);
        }
    }
    
    record Reference<S, T>(Entry<S, T> ruleToParse, Atom<T> nameToStore) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final T object = parseState.parse(this.ruleToParse);
            if (object == null) {
                return false;
            }
            scope.put(this.nameToStore, object);
            return true;
        }
    }
}
