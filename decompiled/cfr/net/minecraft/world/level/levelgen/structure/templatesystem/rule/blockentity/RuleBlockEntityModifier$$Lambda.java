/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifierType;

final class RuleBlockEntityModifier$$Lambda
implements Function {
    private static transient /* synthetic */ String SAiZbwhINL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RuleBlockEntityModifier$$Lambda() {
    }

    public Object apply(Object object) {
        return ((RuleBlockEntityModifierType)object).codec();
    }
}

