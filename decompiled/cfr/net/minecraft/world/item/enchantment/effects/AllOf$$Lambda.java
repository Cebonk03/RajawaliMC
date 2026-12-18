/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.world.item.enchantment.effects.AllOf;

final class AllOf$$Lambda
implements Function {
    private final Codec arg$1;
    private final Function arg$2;
    private final Function arg$3;
    private static transient /* synthetic */ String xFwzvusVDr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AllOf$$Lambda(Codec codec, Function function, Function function2) {
        this.arg$1 = codec;
        this.arg$2 = function;
        this.arg$3 = function2;
    }

    public Object apply(Object object) {
        return AllOf.lambda$codec$0(this.arg$1, this.arg$2, this.arg$3, (RecordCodecBuilder.Instance)object);
    }
}

