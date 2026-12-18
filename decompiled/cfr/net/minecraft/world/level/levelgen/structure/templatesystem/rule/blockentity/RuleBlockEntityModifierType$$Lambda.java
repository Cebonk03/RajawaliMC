/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.RuleBlockEntityModifierType;

final class RuleBlockEntityModifierType$$Lambda
implements RuleBlockEntityModifierType {
    private final MapCodec arg$1;
    private static transient /* synthetic */ String JgYYedBGSH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RuleBlockEntityModifierType$$Lambda(MapCodec mapCodec) {
        this.arg$1 = mapCodec;
    }

    public MapCodec codec() {
        return RuleBlockEntityModifierType.lambda$register$0(this.arg$1);
    }
}

