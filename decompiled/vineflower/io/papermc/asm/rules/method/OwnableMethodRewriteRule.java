package io.papermc.asm.rules.method;

import io.papermc.asm.ClassProcessingContext;
import io.papermc.asm.rules.OwnableRewriteRule;
import io.papermc.asm.rules.builder.matcher.MethodMatcher;

public interface OwnableMethodRewriteRule extends MethodRewriteRule, OwnableRewriteRule {
   @Override
   default boolean shouldProcess(
      final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface
   ) {
      return this.matchesOwner(context, owner);
   }

   interface Filtered extends OwnableMethodRewriteRule {
      MethodMatcher methodMatcher();

      @Override
      default boolean shouldProcess(
         final ClassProcessingContext context, final int opcode, final String owner, final String name, final String descriptor, final boolean isInterface
      ) {
         return OwnableMethodRewriteRule.super.shouldProcess(context, opcode, owner, name, descriptor, isInterface)
            && this.methodMatcher().matches(name, descriptor);
      }
   }
}
