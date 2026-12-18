// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import java.util.Iterator;
import java.util.List;
import gg.hoplite.silvera.Silvera;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import gg.hoplite.silvera.localization.options.LocaleFormats;
import gg.hoplite.silvera.localization.PlayerLocale;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.BaseComponent;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.permissions.Permissible;
import net.kyori.adventure.audience.Audience;

public interface CommandSender extends Audience, Permissible
{
    @ApiStatus.Obsolete
    void sendMessage(@NotNull final String p0);
    
    @ApiStatus.Obsolete
    void sendMessage(@NotNull final String... p0);
    
    @Deprecated
    void sendMessage(@Nullable final UUID p0, @NotNull final String p1);
    
    @Deprecated
    void sendMessage(@Nullable final UUID p0, @NotNull final String... p1);
    
    @NotNull
    Server getServer();
    
    @NotNull
    String getName();
    
    @NotNull
    Spigot spigot();
    
    Component name();
    
    default void sendMessage(final Identity identity, final Component message, final MessageType type) {
        this.sendMessage(LegacyComponentSerializer.legacySection().serialize(message));
    }
    
    default void sendRichMessage(@NotNull final String message) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, this));
    }
    
    default void sendRichMessage(@NotNull final String message, final TagResolver... resolvers) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, this, resolvers));
    }
    
    default void sendPlainMessage(@NotNull final String message) {
        this.sendMessage(Component.text(message));
    }
    
    @Deprecated
    default void sendMessage(@NotNull final BaseComponent component) {
        this.sendMessage(component.toLegacyText());
    }
    
    @Deprecated
    default void sendMessage(@NotNull final BaseComponent... components) {
        this.sendMessage(new TextComponent(components).toLegacyText());
    }
    
    default PlayerLocale<Component> localized() {
        return this.localized((LocaleFormatOptions<Component>)LocaleFormats.normal());
    }
    
    default <T> PlayerLocale<T> localized(@NotNull final LocaleFormatOptions<T> options) {
        return (PlayerLocale)Silvera.getPlayerLocaleFunction().apply(this, options);
    }
    
    default void sendLocalized(@NotNull final String key) {
        this.sendMessage(this.localized().get(key));
    }
    
    default void sendLocalized(@NotNull final String key, @Nullable Object... args) {
        if (args == null) {
            args = new Object[] { null };
        }
        this.sendMessage(this.localized().get(key, args));
    }
    
    default <T> void sendLocalized(@NotNull final LocaleFormatOptions<T> options, @NotNull final String key) {
        final T output = this.localized(options).get(key);
        if (output instanceof final Component component) {
            this.sendMessage(component);
        }
        else if (output instanceof List) {
            final List<?> list = (List<?>)output;
            for (final Object outputListItem : list) {
                if (outputListItem instanceof final Component component2) {
                    this.sendMessage(component2);
                }
                else {
                    this.sendMessage(String.valueOf(outputListItem));
                }
            }
        }
        else {
            this.sendMessage(String.valueOf(output));
        }
    }
    
    default <T> void sendLocalized(@NotNull final LocaleFormatOptions<T> options, @NotNull final String key, @Nullable Object... args) {
        if (args == null) {
            args = new Object[] { null };
        }
        final T output = this.localized(options).get(key, args);
        if (output instanceof final Component component) {
            this.sendMessage(component);
        }
        else if (output instanceof List) {
            final List<?> list = (List<?>)output;
            for (final Object outputListItem : list) {
                if (outputListItem instanceof final Component component2) {
                    this.sendMessage(component2);
                }
                else {
                    this.sendMessage(String.valueOf(outputListItem));
                }
            }
        }
        else {
            this.sendMessage(String.valueOf(output));
        }
    }
    
    public static class Spigot
    {
        @Deprecated
        public void sendMessage(@NotNull final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(@NotNull final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(@Nullable final UUID sender, @NotNull final BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated
        public void sendMessage(@Nullable final UUID sender, @NotNull final BaseComponent... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}
