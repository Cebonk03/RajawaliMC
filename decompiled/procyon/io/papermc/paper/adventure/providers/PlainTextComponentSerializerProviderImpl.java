// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class PlainTextComponentSerializerProviderImpl implements PlainTextComponentSerializer.Provider
{
    @NotNull
    @Override
    public PlainTextComponentSerializer plainTextSimple() {
        return PlainTextComponentSerializer.builder().flattener(PaperAdventure.FLATTENER).build();
    }
    
    @NotNull
    @Override
    public Consumer<PlainTextComponentSerializer.Builder> plainText() {
        return builder -> builder.flattener(PaperAdventure.FLATTENER);
    }
}
