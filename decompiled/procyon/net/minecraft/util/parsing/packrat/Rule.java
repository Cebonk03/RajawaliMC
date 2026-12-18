// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.parsing.packrat;

public interface Rule<S, T>
{
    T parse(final ParseState<S> p0);
    
    default <S, T> Rule<S, T> fromTerm(final Term<S> child, final RuleAction<S, T> action) {
        return new WrappedTerm<S, T>(action, child);
    }
    
    default <S, T> Rule<S, T> fromTerm(final Term<S> child, final SimpleRuleAction<S, T> action) {
        return new WrappedTerm<S, T>(action, child);
    }
    
    @FunctionalInterface
    public interface SimpleRuleAction<S, T> extends RuleAction<S, T>
    {
        T run(final Scope p0);
        
        default T run(final ParseState<S> parseState) {
            return this.run(parseState.scope());
        }
    }
    
    record WrappedTerm<S, T>(RuleAction<S, T> action, Term<S> child) implements Rule<S, T> {
        @Override
        public T parse(final ParseState<S> parseState) {
            final Scope scope = parseState.scope();
            scope.pushFrame();
            Object var3;
            try {
                if (!this.child.parse(parseState, scope, Control.UNBOUND)) {
                    return null;
                }
                var3 = this.action.run(parseState);
            }
            finally {
                scope.popFrame();
            }
            return (T)var3;
        }
    }
    
    @FunctionalInterface
    public interface RuleAction<S, T>
    {
        T run(final ParseState<S> p0);
    }
}
