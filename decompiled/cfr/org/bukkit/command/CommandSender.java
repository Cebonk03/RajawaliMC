/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import gg.hoplite.silvera.Silvera;
import gg.hoplite.silvera.localization.PlayerLocale;
import gg.hoplite.silvera.localization.options.LocaleFormatOptions;
import gg.hoplite.silvera.localization.options.LocaleFormats;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Server;
import org.bukkit.permissions.Permissible;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface CommandSender
extends Audience,
Permissible {
    @ApiStatus.Obsolete
    public void sendMessage(@NotNull String var1);

    @ApiStatus.Obsolete
    public void sendMessage(String ... var1);

    @Deprecated
    public void sendMessage(@Nullable UUID var1, @NotNull String var2);

    @Deprecated
    public void sendMessage(@Nullable UUID var1, String ... var2);

    @NotNull
    public Server getServer();

    @NotNull
    public String getName();

    @NotNull
    public Spigot spigot();

    public @NotNull Component name();

    @Override
    default public void sendMessage(@NotNull Identity identity, @NotNull Component message, @NotNull MessageType type) {
        this.sendMessage(LegacyComponentSerializer.legacySection().serialize(message));
    }

    default public void sendRichMessage(@NotNull String message) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, this));
    }

    default public void sendRichMessage(@NotNull String message, TagResolver ... resolvers) {
        this.sendMessage(MiniMessage.miniMessage().deserialize(message, (Pointered)this, resolvers));
    }

    default public void sendPlainMessage(@NotNull String message) {
        this.sendMessage(Component.text(message));
    }

    @Deprecated
    default public void sendMessage(@NotNull BaseComponent component) {
        this.sendMessage(component.toLegacyText());
    }

    @Deprecated
    default public void sendMessage(BaseComponent ... components) {
        this.sendMessage(new TextComponent(components).toLegacyText());
    }

    default public PlayerLocale<Component> localized() {
        return this.localized(LocaleFormats.normal());
    }

    default public <T> PlayerLocale<T> localized(@NotNull LocaleFormatOptions<T> options) {
        return Silvera.getPlayerLocaleFunction().apply(this, options);
    }

    default public void sendLocalized(@NotNull String key) {
        this.sendMessage(this.localized().get(key));
    }

    default public void sendLocalized(@NotNull String key, Object ... args) {
        if (args == null) {
            args = new Object[]{null};
        }
        this.sendMessage(this.localized().get(key, args));
    }

    default public <T> void sendLocalized(@NotNull LocaleFormatOptions<T> options, @NotNull String key) {
        T output = this.localized(options).get(key);
        if (output instanceof Component) {
            Component component = (Component)output;
            this.sendMessage(component);
        } else if (output instanceof List) {
            List list = (List)output;
            for (Object outputListItem : list) {
                if (outputListItem instanceof Component) {
                    Component component2 = (Component)outputListItem;
                    this.sendMessage(component2);
                    continue;
                }
                this.sendMessage(String.valueOf(outputListItem));
            }
        } else {
            this.sendMessage(String.valueOf(output));
        }
    }

    default public <T> void sendLocalized(@NotNull LocaleFormatOptions<T> options, @NotNull String key, Object ... args) {
        T output;
        if (args == null) {
            args = new Object[]{null};
        }
        if ((output = this.localized(options).get(key, args)) instanceof Component) {
            Component component = (Component)output;
            this.sendMessage(component);
        } else if (output instanceof List) {
            List list = (List)output;
            for (Object outputListItem : list) {
                if (outputListItem instanceof Component) {
                    Component component2 = (Component)outputListItem;
                    this.sendMessage(component2);
                    continue;
                }
                this.sendMessage(String.valueOf(outputListItem));
            }
        } else {
            this.sendMessage(String.valueOf(output));
        }
    }

    public static class Spigot {
        private static transient /* synthetic */ String nSbmCuQzSq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Deprecated
        public void sendMessage(@NotNull BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(BaseComponent ... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(@Nullable UUID sender, @NotNull BaseComponent component) {
            throw new UnsupportedOperationException("Not supported yet.");
        }

        @Deprecated
        public void sendMessage(@Nullable UUID sender, BaseComponent ... components) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
}

