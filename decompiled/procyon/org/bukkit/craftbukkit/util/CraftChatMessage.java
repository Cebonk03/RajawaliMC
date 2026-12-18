// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.net.URI;
import java.util.regex.Matcher;
import net.minecraft.network.chat.ClickEvent;
import com.mojang.serialization.JavaOps;
import net.minecraft.util.ExtraCodecs;
import java.util.Locale;
import java.util.ArrayList;
import net.minecraft.network.chat.MutableComponent;
import java.util.List;
import java.util.regex.Pattern;
import net.md_5.bungee.chat.ChatVersion;
import com.google.common.collect.ImmutableMap;
import com.google.gson.GsonBuilder;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.Style;
import java.util.Iterator;
import net.minecraft.network.chat.contents.PlainTextContents;
import io.papermc.paper.adventure.AdventureComponent;
import com.google.gson.JsonParseException;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.network.chat.ComponentSerialization;
import com.google.gson.JsonElement;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import org.bukkit.ChatColor;
import net.md_5.bungee.chat.VersionedComponentSerializer;
import net.minecraft.ChatFormatting;
import java.util.Map;
import com.google.gson.Gson;

public final class CraftChatMessage
{
    private static final Gson GSON;
    private static final Map<Character, ChatFormatting> formatMap;
    private static VersionedComponentSerializer bungeeSerializer;
    
    public static ChatFormatting getColor(final ChatColor color) {
        return CraftChatMessage.formatMap.get(color.getChar());
    }
    
    public static ChatColor getColor(final ChatFormatting format) {
        return ChatColor.getByChar(format.code);
    }
    
    public static Optional<Component> fromStringOrOptional(final String message) {
        return Optional.ofNullable(fromStringOrNull(message));
    }
    
    public static Optional<Component> fromStringOrOptional(final String message, final boolean keepNewlines) {
        return Optional.ofNullable(fromStringOrNull(message, keepNewlines));
    }
    
    public static Component fromStringOrNull(final String message) {
        return fromStringOrNull(message, false);
    }
    
    public static Component fromStringOrNull(final String message, final boolean keepNewlines) {
        return (message == null || message.isEmpty()) ? null : fromString(message, keepNewlines)[0];
    }
    
    public static Component fromStringOrEmpty(final String message) {
        return fromStringOrEmpty(message, false);
    }
    
    public static Component fromStringOrEmpty(final String message, final boolean keepNewlines) {
        return fromString(message, keepNewlines)[0];
    }
    
    public static Component[] fromString(final String message) {
        return fromString(message, false);
    }
    
    public static Component[] fromString(final String message, final boolean keepNewlines) {
        return fromString(message, keepNewlines, false);
    }
    
    public static Component[] fromString(final String message, final boolean keepNewlines, final boolean plain) {
        return new StringMessage(message, keepNewlines, plain).getOutput();
    }
    
    public static String toJSON(final Component component) {
        return CraftChatMessage.GSON.toJson(ComponentSerialization.CODEC.encodeStart((DynamicOps<JsonElement>)CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), component).getOrThrow(JsonParseException::new));
    }
    
    public static String toJSONOrNull(final Component component) {
        if (component == null) {
            return null;
        }
        return toJSON(component);
    }
    
    public static Component fromJSON(final String jsonMessage) throws JsonParseException {
        final JsonElement jsonElement = CraftChatMessage.GSON.fromJson(jsonMessage, JsonElement.class);
        return (jsonElement == null) ? null : ComponentSerialization.CODEC.parse(CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<Object>)JsonOps.INSTANCE), jsonElement).getOrThrow(JsonParseException::new);
    }
    
    public static Component fromJSONOrNull(final String jsonMessage) {
        if (jsonMessage == null) {
            return null;
        }
        try {
            return fromJSON(jsonMessage);
        }
        catch (final JsonParseException ex) {
            return null;
        }
    }
    
    public static Component fromJSONOrString(final String message) {
        return fromJSONOrString(message, false);
    }
    
    public static Component fromJSONOrString(final String message, final boolean keepNewlines) {
        return fromJSONOrString(message, false, keepNewlines);
    }
    
    public static Component fromJSONOrString(final String message, final boolean nullable, final boolean keepNewlines) {
        return fromJSONOrString(message, nullable, keepNewlines, Integer.MAX_VALUE, false);
    }
    
    public static Component fromJSONOrString(String message, final boolean nullable, final boolean keepNewlines, final int maxLength, final boolean checkJsonContentLength) {
        if (message == null) {
            message = "";
        }
        if (nullable && message.isEmpty()) {
            return null;
        }
        final Component component = fromJSONOrNull(message);
        if (component != null) {
            if (checkJsonContentLength) {
                final String content = fromComponent(component);
                final String trimmedContent = trimMessage(content, maxLength);
                if (content != trimmedContent) {
                    return fromString(trimmedContent, keepNewlines)[0];
                }
            }
            return component;
        }
        message = trimMessage(message, maxLength);
        return fromString(message, keepNewlines)[0];
    }
    
    public static String trimMessage(final String message, final int maxLength) {
        if (message != null && message.length() > maxLength) {
            return message.substring(0, maxLength);
        }
        return message;
    }
    
    public static String fromComponent(Component component) {
        if (component == null) {
            return "";
        }
        if (component instanceof final AdventureComponent adventureComponent) {
            component = adventureComponent.deepConverted();
        }
        final StringBuilder out = new StringBuilder();
        boolean hadFormat = false;
        for (final Component c : component) {
            final Style modi = c.getStyle();
            final TextColor color = modi.getColor();
            if (c.getContents() != PlainTextContents.EMPTY || color != null) {
                if (color != null) {
                    if (color.format != null) {
                        out.append(color.format);
                    }
                    else {
                        out.append('§').append("x");
                        for (final char magic : color.serialize().substring(1).toCharArray()) {
                            out.append('§').append(magic);
                        }
                    }
                    hadFormat = true;
                }
                else if (hadFormat) {
                    out.append(ChatColor.RESET);
                    hadFormat = false;
                }
            }
            if (modi.isBold()) {
                out.append(ChatFormatting.BOLD);
                hadFormat = true;
            }
            if (modi.isItalic()) {
                out.append(ChatFormatting.ITALIC);
                hadFormat = true;
            }
            if (modi.isUnderlined()) {
                out.append(ChatFormatting.UNDERLINE);
                hadFormat = true;
            }
            if (modi.isStrikethrough()) {
                out.append(ChatFormatting.STRIKETHROUGH);
                hadFormat = true;
            }
            if (modi.isObfuscated()) {
                out.append(ChatFormatting.OBFUSCATED);
                hadFormat = true;
            }
            c.getContents().visit(x -> {
                out.append(x);
                return Optional.empty();
            });
        }
        return out.toString();
    }
    
    public static String bungeeToJson(final BaseComponent... components) {
        return CraftChatMessage.bungeeSerializer.toString(components);
    }
    
    public static BaseComponent[] jsonToBungee(final String json) {
        return CraftChatMessage.bungeeSerializer.parse(json);
    }
    
    public static Component bungeeToVanilla(final BaseComponent... components) {
        return fromJSON(bungeeToJson(components));
    }
    
    public static BaseComponent[] vanillaToBungee(final Component component) {
        return jsonToBungee(toJSON(component));
    }
    
    private CraftChatMessage() {
    }
    
    static {
        GSON = new GsonBuilder().disableHtmlEscaping().create();
        final ImmutableMap.Builder<Character, ChatFormatting> builder = ImmutableMap.builder();
        for (final ChatFormatting format : ChatFormatting.values()) {
            builder.put(Character.toLowerCase(format.toString().charAt(1)), format);
        }
        formatMap = builder.build();
        CraftChatMessage.bungeeSerializer = VersionedComponentSerializer.forVersion(ChatVersion.V1_21_5);
    }
    
    private static final class StringMessage
    {
        private static final Pattern INCREMENTAL_PATTERN;
        private static final Pattern INCREMENTAL_PATTERN_KEEP_NEWLINES;
        private static final Style EMPTY;
        private static final Style RESET;
        private final List<Component> list;
        private MutableComponent currentChatComponent;
        private Style modifier;
        private final Component[] output;
        private int currentIndex;
        private StringBuilder hex;
        private final String message;
        
        private StringMessage(final String message, final boolean keepNewlines, final boolean plain) {
            this.list = new ArrayList<Component>();
            this.currentChatComponent = Component.empty();
            this.modifier = Style.EMPTY;
            this.message = message;
            if (message == null) {
                this.output = new Component[] { this.currentChatComponent };
                return;
            }
            this.list.add(this.currentChatComponent);
            final Matcher matcher = (keepNewlines ? StringMessage.INCREMENTAL_PATTERN_KEEP_NEWLINES : StringMessage.INCREMENTAL_PATTERN).matcher(message);
            String match = null;
            boolean needsAdd = false;
            boolean hasReset = false;
            while (matcher.find()) {
                int groupId = 0;
                while ((match = matcher.group(++groupId)) == null) {}
                final int index = matcher.start(groupId);
                if (index > this.currentIndex) {
                    needsAdd = false;
                    this.appendNewComponent(index);
                }
                switch (groupId) {
                    case 1: {
                        final char c = match.toLowerCase(Locale.ROOT).charAt(1);
                        final ChatFormatting format = CraftChatMessage.formatMap.get(c);
                        if (c == 'x') {
                            this.hex = new StringBuilder("#");
                        }
                        else if (this.hex != null) {
                            this.hex.append(c);
                            if (this.hex.length() == 7) {
                                this.modifier = StringMessage.RESET.withColor(TextColor.parseColor(this.hex.toString()).result().orElse(null));
                                this.hex = null;
                            }
                        }
                        else if (format.isFormat() && format != ChatFormatting.RESET) {
                            switch (format) {
                                case BOLD: {
                                    this.modifier = this.modifier.withBold(Boolean.TRUE);
                                    break;
                                }
                                case ITALIC: {
                                    this.modifier = this.modifier.withItalic(Boolean.TRUE);
                                    break;
                                }
                                case STRIKETHROUGH: {
                                    this.modifier = this.modifier.withStrikethrough(Boolean.TRUE);
                                    break;
                                }
                                case UNDERLINE: {
                                    this.modifier = this.modifier.withUnderlined(Boolean.TRUE);
                                    break;
                                }
                                case OBFUSCATED: {
                                    this.modifier = this.modifier.withObfuscated(Boolean.TRUE);
                                    break;
                                }
                                default: {
                                    throw new AssertionError((Object)"Unexpected message format");
                                }
                            }
                        }
                        else {
                            final Style previous = this.modifier;
                            this.modifier = (hasReset ? StringMessage.EMPTY : StringMessage.RESET).withColor(format);
                            hasReset = true;
                            if (previous.isBold()) {
                                this.modifier = this.modifier.withBold(false);
                            }
                            if (previous.isItalic()) {
                                this.modifier = this.modifier.withItalic(false);
                            }
                            if (previous.isObfuscated()) {
                                this.modifier = this.modifier.withObfuscated(false);
                            }
                            if (previous.isStrikethrough()) {
                                this.modifier = this.modifier.withStrikethrough(false);
                            }
                            if (previous.isUnderlined()) {
                                this.modifier = this.modifier.withUnderlined(false);
                            }
                        }
                        needsAdd = true;
                        break;
                    }
                    case 2: {
                        if (plain) {
                            this.appendNewComponent(matcher.end(groupId));
                            break;
                        }
                        if (!match.startsWith("http://") && !match.startsWith("https://")) {
                            match = "http://" + match;
                        }
                        ExtraCodecs.UNTRUSTED_URI.parse((DynamicOps<String>)JavaOps.INSTANCE, match).ifSuccess(uri -> this.modifier = this.modifier.withClickEvent(new ClickEvent.OpenUrl(uri)));
                        this.appendNewComponent(matcher.end(groupId));
                        this.modifier = this.modifier.withClickEvent(null);
                        break;
                    }
                    case 3: {
                        if (needsAdd) {
                            this.appendNewComponent(index);
                        }
                        this.currentChatComponent = null;
                        break;
                    }
                }
                this.currentIndex = matcher.end(groupId);
            }
            if (this.currentIndex < message.length() || needsAdd) {
                this.appendNewComponent(message.length());
            }
            this.output = this.list.toArray(new Component[this.list.size()]);
        }
        
        private void appendNewComponent(final int index) {
            final Component addition = Component.literal(this.message.substring(this.currentIndex, index)).setStyle(this.modifier);
            this.currentIndex = index;
            if (this.currentChatComponent == null) {
                this.currentChatComponent = Component.empty();
                this.list.add(this.currentChatComponent);
            }
            this.currentChatComponent.append(addition);
        }
        
        private Component[] getOutput() {
            return this.output;
        }
        
        static {
            INCREMENTAL_PATTERN = Pattern.compile("(" + String.valueOf('§') + "[0-9a-fk-orx])|((?:(?:https?):\\/\\/)?(?:[-\\w_\\.]{2,}\\.[a-z]{2,4}.*?(?=[\\.\\?!,;:]?(?:[" + String.valueOf('§') + " \\n]|$))))|(\\n)", 2);
            INCREMENTAL_PATTERN_KEEP_NEWLINES = Pattern.compile("(" + String.valueOf('§') + "[0-9a-fk-orx])|((?:(?:https?):\\/\\/)?(?:[-\\w_\\.]{2,}\\.[a-z]{2,4}.*?(?=[\\.\\?!,;:]?(?:[" + String.valueOf('§') + " ]|$))))", 2);
            EMPTY = Style.EMPTY.withItalic(false);
            RESET = Style.EMPTY.withBold(false).withItalic(false).withUnderlined(false).withStrikethrough(false).withObfuscated(false);
        }
    }
}
