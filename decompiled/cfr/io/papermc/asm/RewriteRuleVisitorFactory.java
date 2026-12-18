/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm;

import io.papermc.asm.AbstractRewriteRuleVisitorFactory;
import io.papermc.asm.ClassInfoProvider;
import io.papermc.asm.rules.RewriteRule;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.objectweb.asm.ClassVisitor;

public interface RewriteRuleVisitorFactory {
    public ClassVisitor createVisitor(ClassVisitor var1);

    public static RewriteRuleVisitorFactory create(int api, final Supplier<RewriteRule> ruleFactory, ClassInfoProvider classInfoProvider) {
        return new AbstractRewriteRuleVisitorFactory(api, classInfoProvider){
            private static transient /* synthetic */ String hxdYvwGUNV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            protected RewriteRule createRule() {
                return (RewriteRule)ruleFactory.get();
            }
        };
    }

    public static RewriteRuleVisitorFactory create(int api, RewriteRule rule, ClassInfoProvider classInfoProvider) {
        return RewriteRuleVisitorFactory.create(api, () -> rule, classInfoProvider);
    }

    public static RewriteRuleVisitorFactory create(int api, Consumer<RewriteRule.ChainBuilder> builderConsumer, ClassInfoProvider classInfoProvider) {
        return RewriteRuleVisitorFactory.create(api, () -> {
            RewriteRule.ChainBuilder builder = RewriteRule.chain();
            builderConsumer.accept(builder);
            return builder.build();
        }, classInfoProvider);
    }
}

