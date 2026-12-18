// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules.builder.matcher;

import java.util.Objects;
import java.util.Arrays;
import java.lang.constant.MethodTypeDesc;
import java.util.Set;
import java.util.Collection;
import java.util.Collections;
import io.papermc.asm.rules.NameAndDescPredicate;
import java.util.function.Predicate;
import io.papermc.asm.util.Builder;

public interface MethodMatcher
{
    boolean matchesName(final String name);
    
    boolean matches(final String name, final String descriptor);
    
    default Builder builder() {
        return new Builder();
    }
    
    default TargetedMethodMatcher.Builder targeted() {
        return new TargetedMethodMatcher.Builder();
    }
    
    public static final class Builder implements io.papermc.asm.util.Builder<MethodMatcher>
    {
        private Predicate<String> byName;
        private NameAndDescPredicate bytecodeNameAndDesc;
        
        private Builder() {
            this.byName = ($ -> false);
            this.bytecodeNameAndDesc = ((n, d) -> false);
        }
        
        public MatchBuilder ctor() {
            return this.match("<init>");
        }
        
        public MatchBuilder match(final String name) {
            return this.match(Collections.singleton(name));
        }
        
        public MatchBuilder match(final String... names) {
            return this.match(Set.of(names));
        }
        
        public MatchBuilder match(final Collection<String> names) {
            return new MatchBuilder(names);
        }
        
        @Override
        public MethodMatcher build() {
            return new MethodMatcherImpl(this.byName, this.bytecodeNameAndDesc);
        }
        
        public final class MatchBuilder
        {
            private final Collection<String> names;
            private Predicate<? super MethodTypeDesc> bytecodeDescPredicate;
            
            private MatchBuilder(final Collection<String> names) {
                this.bytecodeDescPredicate = ($ -> false);
                this.names = names;
            }
            
            public Builder desc(final String... descriptors) {
                return this.desc(desc -> Arrays.stream(descriptors).anyMatch(d -> desc.descriptorString().equals(d)));
            }
            
            public Builder desc(final Predicate<? super MethodTypeDesc> descPredicate) {
                this.bytecodeDescPredicate = descPredicate;
                return this.build();
            }
            
            public Builder build() {
                Builder.this.bytecodeNameAndDesc = Builder.this.bytecodeNameAndDesc.or((n, d) -> this.names.contains(n) && this.bytecodeDescPredicate.test(MethodTypeDesc.ofDescriptor(d)));
                final Builder this$0 = Builder.this;
                final Predicate<String> byName = Builder.this.byName;
                final Collection<String> names = this.names;
                Objects.requireNonNull(names);
                this$0.byName = byName.or(names::contains);
                return Builder.this;
            }
        }
    }
}
