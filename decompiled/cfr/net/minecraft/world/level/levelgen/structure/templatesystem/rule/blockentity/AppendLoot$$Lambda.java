/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.rule.blockentity.AppendLoot;

final class AppendLoot$$Lambda
implements Function {
    private static transient /* synthetic */ String ZUIwRgkIFT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AppendLoot$$Lambda() {
    }

    public Object apply(Object object) {
        return new AppendLoot((ResourceKey)object);
    }
}

