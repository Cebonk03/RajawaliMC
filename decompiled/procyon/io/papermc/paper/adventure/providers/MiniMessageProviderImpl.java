// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class MiniMessageProviderImpl implements MiniMessage.Provider
{
    @NotNull
    @Override
    public MiniMessage miniMessage() {
        return MiniMessage.builder().emitVirtuals(false).build();
    }
    
    @NotNull
    @Override
    public Consumer<MiniMessage.Builder> builder() {
        return builder -> {};
    }
}
