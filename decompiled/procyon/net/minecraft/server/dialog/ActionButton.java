// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.server.dialog.action.Action;
import java.util.Optional;

record ActionButton(CommonButtonData button, Optional<Action> action) {
    public static final Codec<ActionButton> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CommonButtonData.MAP_CODEC.forGetter(ActionButton::button), Action.CODEC.optionalFieldOf("action").forGetter(ActionButton::action)).apply(instance, ActionButton::new));
    }
}
