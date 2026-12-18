// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.action;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;

public class ActionTypes
{
    public static MapCodec<? extends Action> bootstrap(final Registry<MapCodec<? extends Action>> registry) {
        StaticAction.WRAPPED_CODECS.forEach((action, mapCodec) -> Registry.register((Registry<Object>)registry, Identifier.withDefaultNamespace(action.getSerializedName()), mapCodec));
        Registry.register(registry, Identifier.withDefaultNamespace("dynamic/run_command"), CommandTemplate.MAP_CODEC);
        return Registry.register(registry, Identifier.withDefaultNamespace("dynamic/custom"), CustomAll.MAP_CODEC);
    }
}
