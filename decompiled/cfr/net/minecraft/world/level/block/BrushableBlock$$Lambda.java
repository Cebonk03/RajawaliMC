/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import com.mojang.datafixers.util.Function4;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

final class BrushableBlock$$Lambda
implements Function4 {
    private static transient /* synthetic */ String WgrgSmJjaR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BrushableBlock$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new BrushableBlock((Block)object, (SoundEvent)object2, (SoundEvent)object3, (BlockBehaviour.Properties)object4);
    }
}

