// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gamerules;

public interface GameRuleTypeVisitor
{
    default <T> void visit(final GameRule<T> rule) {
    }
    
    default void visitBoolean(final GameRule<Boolean> rule) {
    }
    
    default void visitInteger(final GameRule<Integer> rule) {
    }
}
