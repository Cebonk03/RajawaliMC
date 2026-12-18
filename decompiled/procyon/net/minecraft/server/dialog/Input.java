// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.server.dialog.action.ParsedTemplate;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.server.dialog.input.InputControl;

record Input(String key, InputControl control) {
    public static final Codec<Input> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ParsedTemplate.VARIABLE_CODEC.fieldOf("key").forGetter(Input::key), InputControl.MAP_CODEC.forGetter(Input::control)).apply(instance, Input::new));
    }
}
