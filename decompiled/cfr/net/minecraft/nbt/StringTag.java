/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Optional;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.PrimitiveTag;
import net.minecraft.nbt.SnbtGrammar;
import net.minecraft.nbt.StreamTagVisitor;
import net.minecraft.nbt.StringTagVisitor;
import net.minecraft.nbt.TagType;
import net.minecraft.nbt.TagVisitor;

public record StringTag(String value) implements PrimitiveTag
{
    private static final int SELF_SIZE_IN_BYTES = 36;
    public static final TagType<StringTag> TYPE = new TagType.VariableSize<StringTag>(){
        private static transient /* synthetic */ String rXzoXKxlbS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public StringTag load(DataInput input, NbtAccounter accounter) throws IOException {
            return StringTag.valueOf(1.readAccounted(input, accounter));
        }

        @Override
        public StreamTagVisitor.ValueResult parse(DataInput input, StreamTagVisitor visitor, NbtAccounter accounter) throws IOException {
            return visitor.visit(1.readAccounted(input, accounter));
        }

        private static String readAccounted(DataInput input, NbtAccounter nbtAccounter) throws IOException {
            nbtAccounter.accountBytes(36L);
            String utf = input.readUTF();
            nbtAccounter.accountBytes(2L, utf.length());
            return utf;
        }

        @Override
        public void skip(DataInput input, NbtAccounter accounter) throws IOException {
            StringTag.skipString(input);
        }

        @Override
        public String getName() {
            return "STRING";
        }

        @Override
        public String getPrettyName() {
            return "TAG_String";
        }
    };
    private static final StringTag EMPTY = new StringTag("");
    private static final char DOUBLE_QUOTE = '\"';
    private static final char SINGLE_QUOTE = '\'';
    private static final char ESCAPE = '\\';
    private static final char NOT_SET = '\u0000';
    private static transient /* synthetic */ String uMLDemwINL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void skipString(DataInput input) throws IOException {
        input.skipBytes(input.readUnsignedShort());
    }

    public static StringTag valueOf(String value) {
        return value.isEmpty() ? EMPTY : new StringTag(value);
    }

    @Override
    public void write(DataOutput output) throws IOException {
        output.writeUTF(this.value);
    }

    @Override
    public int sizeInBytes() {
        return 36 + 2 * this.value.length();
    }

    @Override
    public byte getId() {
        return 8;
    }

    public TagType<StringTag> getType() {
        return TYPE;
    }

    @Override
    public String toString() {
        StringTagVisitor stringTagVisitor = new StringTagVisitor();
        stringTagVisitor.visitString(this);
        return stringTagVisitor.build();
    }

    @Override
    public StringTag copy() {
        return this;
    }

    @Override
    public Optional<String> asString() {
        return Optional.of(this.value);
    }

    @Override
    public void accept(TagVisitor visitor) {
        visitor.visitString(this);
    }

    public static String quoteAndEscape(String text) {
        StringBuilder stringBuilder = new StringBuilder();
        StringTag.quoteAndEscape(text, stringBuilder);
        return stringBuilder.toString();
    }

    public static void quoteAndEscape(String text, StringBuilder stringBuilder) {
        int len = stringBuilder.length();
        stringBuilder.append(' ');
        char c = '\u0000';
        for (int i = 0; i < text.length(); ++i) {
            char c1 = text.charAt(i);
            if (c1 == '\\') {
                stringBuilder.append("\\\\");
                continue;
            }
            if (c1 != '\"' && c1 != '\'') {
                String string = SnbtGrammar.escapeControlCharacters(c1);
                if (string != null) {
                    stringBuilder.append('\\');
                    stringBuilder.append(string);
                    continue;
                }
                stringBuilder.append(c1);
                continue;
            }
            if (c == '\u0000') {
                c = (char)(c1 == '\"' ? 39 : 34);
            }
            if (c == c1) {
                stringBuilder.append('\\');
            }
            stringBuilder.append(c1);
        }
        if (c == '\u0000') {
            c = '\"';
        }
        stringBuilder.setCharAt(len, c);
        stringBuilder.append(c);
    }

    public static String escapeWithoutQuotes(String input) {
        StringBuilder stringBuilder = new StringBuilder();
        StringTag.escapeWithoutQuotes(input, stringBuilder);
        return stringBuilder.toString();
    }

    public static void escapeWithoutQuotes(String input, StringBuilder stringBuilder) {
        block3: for (int i = 0; i < input.length(); ++i) {
            char c = input.charAt(i);
            switch (c) {
                case '\"': 
                case '\'': 
                case '\\': {
                    stringBuilder.append('\\');
                    stringBuilder.append(c);
                    continue block3;
                }
                default: {
                    String string = SnbtGrammar.escapeControlCharacters(c);
                    if (string != null) {
                        stringBuilder.append('\\');
                        stringBuilder.append(string);
                        continue block3;
                    }
                    stringBuilder.append(c);
                }
            }
        }
    }

    @Override
    public StreamTagVisitor.ValueResult accept(StreamTagVisitor visitor) {
        return visitor.visit(this.value);
    }
}

