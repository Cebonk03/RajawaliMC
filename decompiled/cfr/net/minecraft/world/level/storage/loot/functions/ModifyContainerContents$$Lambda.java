/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import java.util.List;
import net.minecraft.world.level.storage.loot.ContainerComponentManipulator;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.ModifyContainerContents;

final class ModifyContainerContents$$Lambda
implements Function3 {
    private static transient /* synthetic */ String WmBBLCIquR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ModifyContainerContents$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3) {
        return new ModifyContainerContents((List)object, (ContainerComponentManipulator)object2, (LootItemFunction)object3);
    }
}

