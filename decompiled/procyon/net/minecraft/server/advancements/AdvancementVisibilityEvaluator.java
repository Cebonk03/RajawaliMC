// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.advancements;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.function.Predicate;
import net.minecraft.advancements.AdvancementNode;
import it.unimi.dsi.fastutil.Stack;
import java.util.Optional;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.advancements.Advancement;

public class AdvancementVisibilityEvaluator
{
    private static final int VISIBILITY_DEPTH = 2;
    
    private static VisibilityRule evaluateVisibilityRule(final Advancement advancement, final boolean alwaysShow) {
        final Optional<DisplayInfo> optional = advancement.display();
        if (optional.isEmpty()) {
            return VisibilityRule.HIDE;
        }
        if (alwaysShow) {
            return VisibilityRule.SHOW;
        }
        return optional.get().isHidden() ? VisibilityRule.HIDE : VisibilityRule.NO_CHANGE;
    }
    
    private static boolean evaluateVisiblityForUnfinishedNode(final Stack<VisibilityRule> visibilityRules) {
        for (int i = 0; i <= 2; ++i) {
            final VisibilityRule visibilityRule = visibilityRules.peek(i);
            if (visibilityRule == VisibilityRule.SHOW) {
                return true;
            }
            if (visibilityRule == VisibilityRule.HIDE) {
                return false;
            }
        }
        return false;
    }
    
    private static boolean evaluateVisibility(final AdvancementNode advancement, final Stack<VisibilityRule> visibilityRules, final Predicate<AdvancementNode> predicate, final Output output) {
        final boolean flag = predicate.test(advancement);
        final VisibilityRule visibilityRule = evaluateVisibilityRule(advancement.advancement(), flag);
        boolean flag2 = flag;
        visibilityRules.push(visibilityRule);
        for (final AdvancementNode advancementNode : advancement.children()) {
            flag2 |= evaluateVisibility(advancementNode, visibilityRules, predicate, output);
        }
        final boolean flag3 = flag2 || evaluateVisiblityForUnfinishedNode(visibilityRules);
        visibilityRules.pop();
        output.accept(advancement, flag3);
        return flag2;
    }
    
    public static void evaluateVisibility(final AdvancementNode advancement, final Predicate<AdvancementNode> predicate, final Output output) {
        final AdvancementNode advancementNode = advancement.root();
        final Stack<VisibilityRule> stack = new ObjectArrayList<VisibilityRule>();
        for (int i = 0; i <= 2; ++i) {
            stack.push(VisibilityRule.NO_CHANGE);
        }
        evaluateVisibility(advancementNode, stack, predicate, output);
    }
    
    enum VisibilityRule
    {
        SHOW, 
        HIDE, 
        NO_CHANGE;
    }
    
    @FunctionalInterface
    public interface Output
    {
        void accept(final AdvancementNode p0, final boolean p1);
    }
}
