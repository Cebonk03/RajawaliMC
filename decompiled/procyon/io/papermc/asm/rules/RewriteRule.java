// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules;

import org.objectweb.asm.commons.GeneratorAdapter;
import java.util.ArrayList;
import java.util.Iterator;
import io.papermc.asm.ClassProcessingContext;
import org.objectweb.asm.ClassVisitor;
import java.util.List;
import java.util.Collection;
import java.util.Arrays;
import java.lang.constant.ClassDesc;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Collections;
import io.papermc.asm.rules.builder.RuleFactory;
import java.util.function.Consumer;

@FunctionalInterface
public interface RewriteRule
{
    public static final RewriteRule EMPTY = (api, parent, context) -> new ClassVisitor(api, parent) {};
    
    @SafeVarargs
    default RewriteRule forOwnerClass(final Class<?> owner, final Consumer<? super RuleFactory> firstFactoryConsumer, final Consumer<? super RuleFactory>... factoryConsumers) {
        return forOwnerClasses(Collections.singleton(owner), firstFactoryConsumer, factoryConsumers);
    }
    
    @SafeVarargs
    default RewriteRule forOwnerClasses(final Set<Class<?>> owners, final Consumer<? super RuleFactory> firstFactoryConsumer, final Consumer<? super RuleFactory>... factoryConsumers) {
        return forOwners((Set<ClassDesc>)owners.stream().map(c -> c.describeConstable().orElseThrow()).collect((Collector<? super Object, ?, Set<? super Object>>)Collectors.toUnmodifiableSet()), firstFactoryConsumer, factoryConsumers);
    }
    
    @SafeVarargs
    default RewriteRule forOwner(final ClassDesc owner, final Consumer<? super RuleFactory> firstFactoryConsumer, final Consumer<? super RuleFactory>... factoryConsumers) {
        return forOwners(Collections.singleton(owner), firstFactoryConsumer, factoryConsumers);
    }
    
    @SafeVarargs
    default RewriteRule forOwners(final Set<ClassDesc> owners, final Consumer<? super RuleFactory> firstFactoryConsumer, final Consumer<? super RuleFactory>... factoryConsumers) {
        final RuleFactory factory = RuleFactory.create(owners);
        firstFactoryConsumer.accept(factory);
        for (final Consumer<? super RuleFactory> factoryConsumer : factoryConsumers) {
            factoryConsumer.accept(factory);
        }
        return factory.build();
    }
    
    default RewriteRule chain(final RewriteRule... rules) {
        return chain(Arrays.asList(rules));
    }
    
    default RewriteRule chain(final Collection<? extends RewriteRule> rules) {
        return new Chain(List.copyOf(rules));
    }
    
    default ChainBuilder chain() {
        return new ChainBuilder();
    }
    
    ClassVisitor createVisitor(final int api, final ClassVisitor parent, final ClassProcessingContext context);
    
    record Chain(List<RewriteRule> rules) implements RewriteRule {
        public Chain(final List<RewriteRule> rules) {
            this.rules = List.copyOf((Collection<? extends RewriteRule>)rules);
        }
        
        @Override
        public ClassVisitor createVisitor(final int api, final ClassVisitor parent, final ClassProcessingContext context) {
            ClassVisitor visitor = parent;
            for (final RewriteRule rule : this.rules) {
                visitor = rule.createVisitor(api, visitor, context);
            }
            return visitor;
        }
    }
    
    public static final class ChainBuilder
    {
        private final List<RewriteRule> rules;
        
        private ChainBuilder() {
            this.rules = new ArrayList<RewriteRule>();
        }
        
        public ChainBuilder then(final RewriteRule rule) {
            this.rules.add(rule);
            return this;
        }
        
        public ChainBuilder then(final Collection<? extends RewriteRule> rules) {
            this.rules.addAll(rules);
            return this;
        }
        
        public ChainBuilder then(final RewriteRule... rules) {
            return this.then(Arrays.asList(rules));
        }
        
        public RewriteRule build() {
            return new Chain(this.rules);
        }
    }
    
    @FunctionalInterface
    public interface GeneratorAdapterFactory
    {
        GeneratorAdapter create(final int access, final String name, final String descriptor);
    }
}
