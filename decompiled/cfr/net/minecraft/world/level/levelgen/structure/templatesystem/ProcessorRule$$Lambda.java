/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifier;

final class ProcessorRule$$Lambda
implements Function5 {
    private static transient /* synthetic */ String rhBBFBxUTb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ProcessorRule$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new ProcessorRule((RuleTest)object, (RuleTest)object2, (PosRuleTest)object3, (BlockState)object4, (RuleBlockEntityModifier)object5);
    }
}

