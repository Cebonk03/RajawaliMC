// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules.builder;

import io.papermc.asm.rules.RewriteRule;
import io.papermc.asm.rules.builder.matcher.FieldMatcher;
import io.papermc.asm.rules.builder.matcher.TargetedMethodMatcher;
import java.lang.reflect.Method;
import io.papermc.asm.util.DescriptorUtils;
import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import java.util.function.Consumer;
import java.lang.constant.ClassDesc;
import java.util.Set;

public interface RuleFactory
{
    default RuleFactory create(final Set<ClassDesc> owners) {
        return new RuleFactoryImpl(owners);
    }
    
    default RuleFactory.Factory combine(final RuleFactory.Factory... factories) {
        return r -> {
            for (final RuleFactory.Factory factory : factories) {
                factory.accept(r);
            }
        };
    }
    
    void plainStaticRewrite(final ClassDesc newOwner, final Consumer<? super MethodMatcher.Builder> builderConsumer);
    
    default void changeParamToSuper(final Class<?> oldParamType, final Class<?> newParamType, final Consumer<? super MethodMatcher.Builder> builderConsumer) {
        if (!newParamType.isAssignableFrom(oldParamType)) {
            throw new IllegalArgumentException(newParamType + " is not a superclass of " + oldParamType);
        }
        this.changeParamToSuper(DescriptorUtils.desc(oldParamType), DescriptorUtils.desc(newParamType), builderConsumer);
    }
    
    void changeParamToSuper(final ClassDesc legacyParamType, final ClassDesc newParamType, final Consumer<? super MethodMatcher.Builder> builderConsumer);
    
    default void changeParamFuzzy(final Class<?> newParamType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer) {
        this.changeParamFuzzy(DescriptorUtils.desc(newParamType), staticHandler, builderConsumer);
    }
    
    void changeParamFuzzy(final ClassDesc newParamType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer);
    
    default void changeParamDirect(final Class<?> newParamType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer) {
        this.changeParamDirect(DescriptorUtils.desc(newParamType), staticHandler, builderConsumer);
    }
    
    void changeParamDirect(final ClassDesc newParamType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer);
    
    default void changeReturnTypeToSub(final Class<?> oldReturnType, final Class<?> newReturnType, final Consumer<? super MethodMatcher.Builder> builderConsumer) {
        if (!oldReturnType.isAssignableFrom(newReturnType)) {
            throw new IllegalArgumentException(newReturnType + " is not a subclass of " + oldReturnType);
        }
        this.changeReturnTypeToSub(DescriptorUtils.desc(oldReturnType), DescriptorUtils.desc(newReturnType), builderConsumer);
    }
    
    void changeReturnTypeToSub(final ClassDesc oldReturnType, final ClassDesc newReturnType, final Consumer<? super MethodMatcher.Builder> builderConsumer);
    
    default void changeReturnTypeDirect(final Class<?> newReturnType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer) {
        this.changeReturnTypeDirect(DescriptorUtils.desc(newReturnType), staticHandler, builderConsumer);
    }
    
    void changeReturnTypeDirect(final ClassDesc newReturnType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer);
    
    default void changeReturnTypeDirectWithContext(final Class<?> newReturnType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer) {
        this.changeReturnTypeDirectWithContext(DescriptorUtils.desc(newReturnType), staticHandler, builderConsumer);
    }
    
    void changeReturnTypeDirectWithContext(final ClassDesc newReturnType, final Method staticHandler, final Consumer<? super TargetedMethodMatcher.Builder> builderConsumer);
    
    void changeFieldToMethod(final Consumer<? super FieldMatcher.Builder> builderConsumer, final String getterName, final String setterName, final boolean isInterfaceMethod);
    
    void addRule(final RewriteRule rule);
    
    RewriteRule build();
}
