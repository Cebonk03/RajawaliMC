// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.input;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;

record BooleanInput(Component label, boolean initial, String onTrue, String onFalse) implements InputControl {
    public static final MapCodec<BooleanInput> MAP_CODEC;
    
    @Override
    public MapCodec<BooleanInput> mapCodec() {
        return BooleanInput.MAP_CODEC;
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("label").forGetter(BooleanInput::label), Codec.BOOL.optionalFieldOf("initial", false).forGetter(BooleanInput::initial), Codec.STRING.optionalFieldOf("on_true", "true").forGetter(BooleanInput::onTrue), Codec.STRING.optionalFieldOf("on_false", "false").forGetter(BooleanInput::onFalse)).apply(instance, BooleanInput::new));
    }
}
