/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function6;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLeavesDecorator;

final class AttachedToLeavesDecorator$$Lambda
implements Function6 {
    private static transient /* synthetic */ String PGFOaOEaLN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttachedToLeavesDecorator$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return new AttachedToLeavesDecorator(((Float)object).floatValue(), (Integer)object2, (Integer)object3, (BlockStateProvider)object4, (Integer)object5, (List)object6);
    }
}

