/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLogsDecorator;

final class AttachedToLogsDecorator$$Lambda
implements Function3 {
    private static transient /* synthetic */ String rhkEYmbgYV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AttachedToLogsDecorator$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new AttachedToLogsDecorator(((Float)object).floatValue(), (BlockStateProvider)object2, (List)object3);
    }
}

