/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.map;

import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MapFont {
    private final HashMap<Character, CharacterSprite> chars = new HashMap();
    private int height = 0;
    protected boolean malleable = true;
    private static transient /* synthetic */ String pHAWzqdcZm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void setChar(char ch, @NotNull CharacterSprite sprite) {
        if (!this.malleable) {
            throw new IllegalStateException("this font is not malleable");
        }
        this.chars.put(Character.valueOf(ch), sprite);
        if (sprite.getHeight() > this.height) {
            this.height = sprite.getHeight();
        }
    }

    @Nullable
    public CharacterSprite getChar(char ch) {
        return this.chars.get(Character.valueOf(ch));
    }

    public int getWidth(@NotNull String text) {
        if (!this.isValid(text)) {
            throw new IllegalArgumentException("text contains invalid characters");
        }
        if (text.length() == 0) {
            return 0;
        }
        int result = 0;
        for (int i = 0; i < text.length(); ++i) {
            char ch = text.charAt(i);
            if (ch == '\u00a7') {
                int j = text.indexOf(59, i);
                if (j >= 0) {
                    i = j;
                    continue;
                }
                throw new IllegalArgumentException("Text contains unterminated color string");
            }
            result += this.chars.get(Character.valueOf(ch)).getWidth();
        }
        return result += text.length() - 1;
    }

    public int getHeight() {
        return this.height;
    }

    public boolean isValid(@NotNull String text) {
        for (int i = 0; i < text.length(); ++i) {
            char ch = text.charAt(i);
            if (ch == '\u00a7' || ch == '\n' || this.chars.get(Character.valueOf(ch)) != null) continue;
            return false;
        }
        return true;
    }

    public static class CharacterSprite {
        private final int width;
        private final int height;
        private final boolean[] data;
        private static transient /* synthetic */ String ldZhcGmQUz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public CharacterSprite(int width, int height, boolean @NotNull [] data) {
            this.width = width;
            this.height = height;
            this.data = data;
            if (data.length != width * height) {
                throw new IllegalArgumentException("size of data does not match dimensions");
            }
        }

        public boolean get(int row, int col) {
            if (row < 0 || col < 0 || row >= this.height || col >= this.width) {
                return false;
            }
            return this.data[row * this.width + col];
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }
    }
}

