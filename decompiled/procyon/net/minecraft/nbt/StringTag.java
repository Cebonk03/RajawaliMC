// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.Optional;
import java.io.DataOutput;
import java.io.IOException;
import java.io.DataInput;

record StringTag(String value) implements PrimitiveTag {
    private static final int SELF_SIZE_IN_BYTES = 36;
    public static final TagType<StringTag> TYPE;
    private static final StringTag EMPTY;
    private static final char DOUBLE_QUOTE = '\"';
    private static final char SINGLE_QUOTE = '\'';
    private static final char ESCAPE = '\\';
    private static final char NOT_SET = '\0';
    
    public static void skipString(final DataInput input) throws IOException {
        input.skipBytes(input.readUnsignedShort());
    }
    
    public static StringTag valueOf(final String value) {
        return value.isEmpty() ? StringTag.EMPTY : new StringTag(value);
    }
    
    @Override
    public void write(final DataOutput output) throws IOException {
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
    
    @Override
    public TagType<StringTag> getType() {
        return StringTag.TYPE;
    }
    
    @Override
    public String toString() {
        final StringTagVisitor stringTagVisitor = new StringTagVisitor();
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
    public void accept(final TagVisitor visitor) {
        visitor.visitString(this);
    }
    
    public static String quoteAndEscape(final String text) {
        final StringBuilder stringBuilder = new StringBuilder();
        quoteAndEscape(text, stringBuilder);
        return stringBuilder.toString();
    }
    
    public static void quoteAndEscape(final String text, final StringBuilder stringBuilder) {
        final int len = stringBuilder.length();
        stringBuilder.append(' ');
        char c = '\0';
        for (int i = 0; i < text.length(); ++i) {
            final char c2 = text.charAt(i);
            if (c2 == '\\') {
                stringBuilder.append("\\\\");
            }
            else if (c2 != '\"' && c2 != '\'') {
                final String string = SnbtGrammar.escapeControlCharacters(c2);
                if (string != null) {
                    stringBuilder.append('\\');
                    stringBuilder.append(string);
                }
                else {
                    stringBuilder.append(c2);
                }
            }
            else {
                if (c == '\0') {
                    c = (char)((c2 == '\"') ? 39 : 34);
                }
                if (c == c2) {
                    stringBuilder.append('\\');
                }
                stringBuilder.append(c2);
            }
        }
        if (c == '\0') {
            c = '\"';
        }
        stringBuilder.setCharAt();
        stringBuilder.append(c);
    }
    
    public static String escapeWithoutQuotes(final String input) {
        final StringBuilder stringBuilder = new StringBuilder();
        escapeWithoutQuotes(input, stringBuilder);
        return stringBuilder.toString();
    }
    
    public static void escapeWithoutQuotes(final String input, final StringBuilder stringBuilder) {
        for (int i = 0; i < input.length(); ++i) {
            final char c = input.charAt(i);
            switch (c) {
                case '\"':
                case '\'':
                case '\\': {
                    stringBuilder.append('\\');
                    stringBuilder.append(c);
                    break;
                }
                default: {
                    final String string = SnbtGrammar.escapeControlCharacters(c);
                    if (string != null) {
                        stringBuilder.append('\\');
                        stringBuilder.append(string);
                        break;
                    }
                    stringBuilder.append(c);
                    break;
                }
            }
        }
    }
    
    @Override
    public StreamTagVisitor.ValueResult accept(final StreamTagVisitor visitor) {
        return visitor.visit(this.value);
    }
    
    static {
        TYPE = new TagType.VariableSize<StringTag>() {
            @Override
            public StringTag load(final DataInput input, final NbtAccounter accounter) throws IOException {
                return StringTag.valueOf(readAccounted(input, accounter));
            }
            
            @Override
            public StreamTagVisitor.ValueResult parse(final DataInput input, final StreamTagVisitor visitor, final NbtAccounter accounter) throws IOException {
                return visitor.visit(readAccounted(input, accounter));
            }
            
            private static String readAccounted(final DataInput input, final NbtAccounter nbtAccounter) throws IOException {
                nbtAccounter.accountBytes(36L);
                final String utf = input.readUTF();
                nbtAccounter.accountBytes(2L, utf.length());
                return utf;
            }
            
            @Override
            public void skip(final DataInput input, final NbtAccounter accounter) throws IOException {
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
        EMPTY = new StringTag("");
    }
}
