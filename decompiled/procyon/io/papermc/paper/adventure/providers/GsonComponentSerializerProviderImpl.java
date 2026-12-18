// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

public class GsonComponentSerializerProviderImpl implements GsonComponentSerializer.Provider
{
    @NotNull
    public GsonComponentSerializer gson() {
        return GsonComponentSerializer.builder().legacyHoverEventSerializer((LegacyHoverEventSerializer)NBTLegacyHoverEventSerializer.INSTANCE).build();
    }
    
    @NotNull
    public GsonComponentSerializer gsonLegacy() {
        return GsonComponentSerializer.builder().legacyHoverEventSerializer((LegacyHoverEventSerializer)NBTLegacyHoverEventSerializer.INSTANCE).downsampleColors().build();
    }
    
    @NotNull
    public Consumer<GsonComponentSerializer.Builder> builder() {
        return builder -> builder.legacyHoverEventSerializer((LegacyHoverEventSerializer)NBTLegacyHoverEventSerializer.INSTANCE);
    }
}
