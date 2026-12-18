/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.sounds;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

final class SoundEvent$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String mpUFWRNNhF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SoundEvent$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return SoundEvent.create((Identifier)object, (Optional)object2);
    }
}

