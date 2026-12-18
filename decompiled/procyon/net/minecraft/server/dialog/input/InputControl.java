// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.input;

import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface InputControl
{
    public static final MapCodec<InputControl> MAP_CODEC = BuiltInRegistries.INPUT_CONTROL_TYPE.byNameCodec().dispatchMap((Function<? super InputControl, ? extends MapCodec<? extends InputControl>>)InputControl::mapCodec, mapCodec -> mapCodec);
    
    MapCodec<? extends InputControl> mapCodec();
}
