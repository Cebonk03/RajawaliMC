// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NullMarked;
import net.minecraft.server.packs.repository.PackSource;

@NullMarked
final class PluginPackSource implements PackSource
{
    static final PackSource INSTANCE;
    
    private PluginPackSource() {
    }
    
    @Override
    public Component decorate(final Component packDisplayName) {
        return Component.translatable("pack.nameAndSource", packDisplayName, "plugin").withStyle(ChatFormatting.GRAY);
    }
    
    @Override
    public boolean shouldAddAutomatically() {
        return true;
    }
    
    static {
        INSTANCE = new PluginPackSource();
    }
}
