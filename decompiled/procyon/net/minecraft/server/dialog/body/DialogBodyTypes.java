// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.body;

import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;

public class DialogBodyTypes
{
    public static MapCodec<? extends DialogBody> bootstrap(final Registry<MapCodec<? extends DialogBody>> registry) {
        Registry.register(registry, Identifier.withDefaultNamespace("item"), ItemBody.MAP_CODEC);
        return Registry.register(registry, Identifier.withDefaultNamespace("plain_message"), PlainMessage.MAP_CODEC);
    }
}
