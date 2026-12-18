// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.repository.KnownPack;
import java.util.Optional;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.network.chat.Component;

record PackLocationInfo(String id, Component title, PackSource source, Optional<KnownPack> knownPackInfo) {
    public Component createChatLink(final boolean enabled, final Component text) {
        return ComponentUtils.wrapInSquareBrackets(this.source.decorate(Component.literal(this.id))).withStyle(style -> style.withColor(enabled ? ChatFormatting.GREEN : ChatFormatting.RED).withInsertion(StringArgumentType.escapeIfRequired(this.id)).withHoverEvent(new HoverEvent.ShowText(Component.empty().append(this.title).append("\n").append(text))));
    }
}
