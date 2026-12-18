// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Maps;
import org.jetbrains.annotations.Contract;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Map;
import java.util.regex.Pattern;

@Deprecated
public enum ChatColor permits ChatColor$1, ChatColor$2, ChatColor$3, ChatColor$4, ChatColor$5, ChatColor$6, ChatColor$7, ChatColor$8, ChatColor$9, ChatColor$10, ChatColor$11, ChatColor$12, ChatColor$13, ChatColor$14, ChatColor$15, ChatColor$16, ChatColor$17, ChatColor$18, ChatColor$19, ChatColor$20, ChatColor$21, ChatColor$22
{
    BLACK('0', 0) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.BLACK;
        }
    }, 
    DARK_BLUE('1', 1) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_BLUE;
        }
    }, 
    DARK_GREEN('2', 2) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_GREEN;
        }
    }, 
    DARK_AQUA('3', 3) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_AQUA;
        }
    }, 
    DARK_RED('4', 4) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_RED;
        }
    }, 
    DARK_PURPLE('5', 5) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_PURPLE;
        }
    }, 
    GOLD('6', 6) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.GOLD;
        }
    }, 
    GRAY('7', 7) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.GRAY;
        }
    }, 
    DARK_GRAY('8', 8) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.DARK_GRAY;
        }
    }, 
    BLUE('9', 9) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.BLUE;
        }
    }, 
    GREEN('a', 10) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.GREEN;
        }
    }, 
    AQUA('b', 11) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.AQUA;
        }
    }, 
    RED('c', 12) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.RED;
        }
    }, 
    LIGHT_PURPLE('d', 13) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.LIGHT_PURPLE;
        }
    }, 
    YELLOW('e', 14) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.YELLOW;
        }
    }, 
    WHITE('f', 15) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.WHITE;
        }
    }, 
    MAGIC('k', 16, true) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.MAGIC;
        }
    }, 
    BOLD('l', 17, true) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.BOLD;
        }
    }, 
    STRIKETHROUGH('m', 18, true) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.STRIKETHROUGH;
        }
    }, 
    UNDERLINE('n', 19, true) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.UNDERLINE;
        }
    }, 
    ITALIC('o', 20, true) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.ITALIC;
        }
    }, 
    RESET('r', 21) {
        @NotNull
        @Override
        public net.md_5.bungee.api.ChatColor asBungee() {
            return net.md_5.bungee.api.ChatColor.RESET;
        }
    };
    
    public static final char COLOR_CHAR = '§';
    private static final Pattern STRIP_COLOR_PATTERN;
    private final int intCode;
    private final char code;
    private final boolean isFormat;
    private final String toString;
    private static final Map<Integer, ChatColor> BY_ID;
    private static final Map<Character, ChatColor> BY_CHAR;
    
    private ChatColor(final char code, final int intCode) {
        this(code, intCode, false);
    }
    
    private ChatColor(final char code, final int intCode, final boolean isFormat) {
        this.code = code;
        this.intCode = intCode;
        this.isFormat = isFormat;
        this.toString = new String(new char[] { '§', code });
    }
    
    @NotNull
    public net.md_5.bungee.api.ChatColor asBungee() {
        return net.md_5.bungee.api.ChatColor.RESET;
    }
    
    public char getChar() {
        return this.code;
    }
    
    @NotNull
    @Override
    public String toString() {
        return this.toString;
    }
    
    public boolean isFormat() {
        return this.isFormat;
    }
    
    public boolean isColor() {
        return !this.isFormat && this != ChatColor.RESET;
    }
    
    @Nullable
    public static ChatColor getByChar(final char code) {
        return ChatColor.BY_CHAR.get(code);
    }
    
    @Nullable
    public static ChatColor getByChar(@NotNull final String code) {
        Preconditions.checkArgument(code != null, (Object)"Code cannot be null");
        Preconditions.checkArgument(code.length() > 0, (Object)"Code must have at least one char");
        return ChatColor.BY_CHAR.get(code.charAt(0));
    }
    
    @Contract("!null -> !null; null -> null")
    @Nullable
    public static String stripColor(@Nullable final String input) {
        if (input == null) {
            return null;
        }
        return ChatColor.STRIP_COLOR_PATTERN.matcher(input).replaceAll("");
    }
    
    @NotNull
    public static String translateAlternateColorCodes(final char altColorChar, @NotNull final String textToTranslate) {
        Preconditions.checkArgument(textToTranslate != null, (Object)"Cannot translate null text");
        final char[] b = textToTranslate.toCharArray();
        for (int i = 0; i < b.length - 1; ++i) {
            if (b[i] == altColorChar && "0123456789AaBbCcDdEeFfKkLlMmNnOoRrXx".indexOf(b[i + 1]) > -1) {
                b[i] = '§';
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }
        }
        return new String(b);
    }
    
    @NotNull
    public static String getLastColors(@NotNull final String input) {
        Preconditions.checkArgument(input != null, (Object)"Cannot get last colors from null text");
        String result = "";
        final int length = input.length();
        for (int index = length - 1; index > -1; --index) {
            final char section = input.charAt(index);
            if (section == '§' && index < length - 1) {
                final String hexColor = getHexColor(input, index);
                if (hexColor != null) {
                    result = hexColor + result;
                    break;
                }
                final char c = input.charAt(index + 1);
                final ChatColor color = getByChar(c);
                if (color != null) {
                    result = color.toString() + result;
                    if (color.isColor()) {
                        break;
                    }
                    if (color.equals(ChatColor.RESET)) {
                        break;
                    }
                }
            }
        }
        return result;
    }
    
    @Nullable
    private static String getHexColor(@NotNull final String input, final int index) {
        if (index < 12) {
            return null;
        }
        if (input.charAt(index - 11) != 'x' || input.charAt(index - 12) != '§') {
            return null;
        }
        for (int i = index - 10; i <= index; i += 2) {
            if (input.charAt(i) != '§') {
                return null;
            }
        }
        for (int i = index - 9; i <= index + 1; i += 2) {
            final char toCheck = input.charAt(i);
            if (toCheck < '0' || toCheck > 'f') {
                return null;
            }
            if (toCheck > '9' && toCheck < 'A') {
                return null;
            }
            if (toCheck > 'F' && toCheck < 'a') {
                return null;
            }
        }
        return input.substring(index - 12, index + 2);
    }
    
    static {
        STRIP_COLOR_PATTERN = Pattern.compile("(?i)" + String.valueOf('§') + "[0-9A-FK-ORX]");
        BY_ID = Maps.newHashMap();
        BY_CHAR = Maps.newHashMap();
        for (final ChatColor color : values()) {
            ChatColor.BY_ID.put(color.intCode, color);
            ChatColor.BY_CHAR.put(color.code, color);
        }
    }
}
