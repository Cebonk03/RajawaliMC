// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

import java.util.ArrayList;
import java.util.List;

public interface Term<S>
{
    boolean parse(final ParseState<S> p0, final Scope p1, final Control p2);
    
    default <S, T> Term<S> marker(final Atom<T> name, final T value) {
        return new Marker<S, Object>(name, value);
    }
    
    @SafeVarargs
    default <S> Term<S> sequence(final Term<S>... elements) {
        return new Sequence<S>(elements);
    }
    
    @SafeVarargs
    default <S> Term<S> alternative(final Term<S>... elements) {
        return new Alternative<S>(elements);
    }
    
    default <S> Term<S> optional(final Term<S> term) {
        return new Maybe<S>(term);
    }
    
    default <S, T> Term<S> repeated(final NamedRule<S, T> element, final Atom<List<T>> listName) {
        return repeated(element, listName, 0);
    }
    
    default <S, T> Term<S> repeated(final NamedRule<S, T> element, final Atom<List<T>> listName, final int minRepetitions) {
        return new Repeated<S, Object>(element, (Atom<List<?>>)listName, minRepetitions);
    }
    
    default <S, T> Term<S> repeatedWithTrailingSeparator(final NamedRule<S, T> element, final Atom<List<T>> listName, final Term<S> separator) {
        return repeatedWithTrailingSeparator(element, listName, separator, 0);
    }
    
    default <S, T> Term<S> repeatedWithTrailingSeparator(final NamedRule<S, T> element, final Atom<List<T>> listName, final Term<S> separator, final int minRepetitions) {
        return new RepeatedWithSeparator<S, Object>(element, (Atom<List<?>>)listName, separator, minRepetitions, true);
    }
    
    default <S, T> Term<S> repeatedWithoutTrailingSeparator(final NamedRule<S, T> element, final Atom<List<T>> listName, final Term<S> separator) {
        return repeatedWithoutTrailingSeparator(element, listName, separator, 0);
    }
    
    default <S, T> Term<S> repeatedWithoutTrailingSeparator(final NamedRule<S, T> element, final Atom<List<T>> listName, final Term<S> separator, final int minRepetitions) {
        return new RepeatedWithSeparator<S, Object>(element, (Atom<List<?>>)listName, separator, minRepetitions, false);
    }
    
    default <S> Term<S> positiveLookahead(final Term<S> term) {
        return new LookAhead<S>(term, true);
    }
    
    default <S> Term<S> negativeLookahead(final Term<S> term) {
        return new LookAhead<S>(term, false);
    }
    
    default <S> Term<S> cut() {
        return new Term<S>() {
            @Override
            public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
                control.cut();
                return true;
            }
            
            @Override
            public String toString() {
                return "\u2191";
            }
        };
    }
    
    default <S> Term<S> empty() {
        return new Term<S>() {
            @Override
            public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
                return true;
            }
            
            @Override
            public String toString() {
                return "\u03b5";
            }
        };
    }
    
    default <S> Term<S> fail(final Object reason) {
        return new Term<S>() {
            @Override
            public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
                parseState.errorCollector().store(parseState.mark(), reason);
                return false;
            }
            
            @Override
            public String toString() {
                return "fail";
            }
        };
    }
    
    record Alternative<S>(Term<S>[] elements) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final Control control2 = parseState.acquireControl();
            try {
                final int i = parseState.mark();
                scope.splitFrame();
                for (final Term<S> term : this.elements) {
                    if (term.parse(parseState, scope, control2)) {
                        scope.mergeFrame();
                        return true;
                    }
                    scope.clearFrameValues();
                    parseState.restore(i);
                    if (control2.hasCut()) {
                        break;
                    }
                }
                scope.popFrame();
                return false;
            }
            finally {
                parseState.releaseControl();
            }
        }
    }
    
    record LookAhead<S>(Term<S> term, boolean positive) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final int i = parseState.mark();
            final boolean flag = this.term.parse(parseState.silent(), scope, control);
            parseState.restore(i);
            return this.positive == flag;
        }
    }
    
    record Marker<S, T>(Atom<T> name, T value) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            scope.put(this.name, this.value);
            return true;
        }
    }
    
    record Maybe<S>(Term<S> term) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final int i = parseState.mark();
            if (!this.term.parse(parseState, scope, control)) {
                parseState.restore(i);
            }
            return true;
        }
    }
    
    record Repeated<S, T>(NamedRule<S, T> element, Atom<List<T>> listName, int minRepetitions) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final int i = parseState.mark();
            final List<T> list = new ArrayList<T>(this.minRepetitions);
            int i2;
            while (true) {
                i2 = parseState.mark();
                final T object = parseState.parse(this.element);
                if (object == null) {
                    break;
                }
                list.add(object);
            }
            parseState.restore(i2);
            if (list.size() < this.minRepetitions) {
                parseState.restore(i);
                return false;
            }
            scope.put(this.listName, list);
            return true;
        }
    }
    
    record RepeatedWithSeparator<S, T>(NamedRule<S, T> element, Atom<List<T>> listName, Term<S> separator, int minRepetitions, boolean allowTrailingSeparator) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final int i = parseState.mark();
            final List<T> list = new ArrayList<T>(this.minRepetitions);
            boolean flag = true;
            while (true) {
                final int i2 = parseState.mark();
                if (!flag && !this.separator.parse(parseState, scope, control)) {
                    parseState.restore(i2);
                    break;
                }
                final int i3 = parseState.mark();
                final T object = parseState.parse(this.element);
                if (object == null) {
                    if (flag) {
                        parseState.restore(i3);
                        break;
                    }
                    if (!this.allowTrailingSeparator) {
                        parseState.restore(i);
                        return false;
                    }
                    parseState.restore(i3);
                    break;
                }
                else {
                    list.add(object);
                    flag = false;
                }
            }
            if (list.size() < this.minRepetitions) {
                parseState.restore(i);
                return false;
            }
            scope.put(this.listName, list);
            return true;
        }
    }
    
    record Sequence<S>(Term<S>[] elements) implements Term<S> {
        @Override
        public boolean parse(final ParseState<S> parseState, final Scope scope, final Control control) {
            final int i = parseState.mark();
            for (final Term<S> term : this.elements) {
                if (!term.parse(parseState, scope, control)) {
                    parseState.restore(i);
                    return false;
                }
            }
            return true;
        }
    }
}
