/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.level.block.SegmentableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

final class SegmentableBlock$$Lambda
implements Function {
    private final EnumProperty arg$1;
    private final IntegerProperty arg$2;
    private final Map arg$3;
    private static transient /* synthetic */ String sAmsNZaHCh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SegmentableBlock$$Lambda(EnumProperty enumProperty, IntegerProperty integerProperty, Map map) {
        this.arg$1 = enumProperty;
        this.arg$2 = integerProperty;
        this.arg$3 = map;
    }

    public Object apply(Object object) {
        return SegmentableBlock.lambda$getShapeCalculator$0(this.arg$1, this.arg$2, this.arg$3, (BlockState)object);
    }
}

