/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.world.level.storage.loot.functions.CopyCustomDataFunction;

final class CopyCustomDataFunction$CopyOperation$$Lambda
implements Function3 {
    private static transient /* synthetic */ String qVsOCRQVrc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CopyCustomDataFunction$CopyOperation$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new CopyCustomDataFunction.CopyOperation((NbtPathArgument.NbtPath)object, (NbtPathArgument.NbtPath)object2, (CopyCustomDataFunction.MergeStrategy)object3);
    }
}

