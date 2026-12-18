// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class LegacyComponentSerializerProviderImpl implements LegacyComponentSerializer.Provider
{
    @NotNull
    @Override
    public LegacyComponentSerializer legacyAmpersand() {
        return LegacyComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).character('&').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    }
    
    @NotNull
    @Override
    public LegacyComponentSerializer legacySection() {
        return LegacyComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).character('§').hexColors().useUnusualXRepeatedCharacterHexFormat().build();
    }
    
    @NotNull
    @Override
    public Consumer<LegacyComponentSerializer.Builder> legacy() {
        return builder -> builder.flattener(PaperAdventure.FLATTENER);
    }
}
