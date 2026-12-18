// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.asm.rules.method;

import io.papermc.asm.rules.builder.matcher.MethodMatcher;
import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.OwnableRewriteRule;

public interface OwnableMethodRewriteRule extends MethodRewriteRule, OwnableRewriteRule
{
    default boolean shouldProcess(final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface) {
        return this.matchesOwner(context, owner);
    }
    
    public interface Filtered extends OwnableMethodRewriteRule
    {
        MethodMatcher methodMatcher();
        
        default boolean shouldProcess(final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface) {
            return super.shouldProcess(context, opcode, owner, name, descriptor, isInterface) && this.methodMatcher().matches(name, descriptor);
        }
    }
}
