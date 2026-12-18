/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.asm.rules.method;

import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.OwnableRewriteRule;
import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import io.papermc.asm.rules.method.MethodRewriteRule;

public interface OwnableMethodRewriteRule
extends MethodRewriteRule,
OwnableRewriteRule {
    @Override
    default public boolean shouldProcess(ClassProcessingContext context, int opcode, String owner, String name, String descriptor, boolean isInterface) {
        return this.matchesOwner(context, owner);
    }

    public static interface Filtered
    extends OwnableMethodRewriteRule {
        public MethodMatcher methodMatcher();

        @Override
        default public boolean shouldProcess(ClassProcessingContext context, int opcode, String owner, String name, String descriptor, boolean isInterface) {
            return OwnableMethodRewriteRule.super.shouldProcess(context, opcode, owner, name, descriptor, isInterface) && this.methodMatcher().matches(name, descriptor);
        }
    }
}

