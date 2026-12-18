// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import java.util.List;
import java.util.Comparator;
import java.util.Collection;
import java.util.Map;
import java.util.ArrayList;
import java.util.regex.Pattern;

public class StringTagVisitor implements TagVisitor
{
    private static final Pattern UNQUOTED_KEY_MATCH;
    private final StringBuilder builder;
    
    public StringTagVisitor() {
        this.builder = new StringBuilder();
    }
    
    public String build() {
        return this.builder.toString();
    }
    
    @Override
    public void visitString(final StringTag tag) {
        this.builder.append(StringTag.quoteAndEscape(tag.value()));
    }
    
    @Override
    public void visitByte(final ByteTag tag) {
        this.builder.append(tag.value()).append('b');
    }
    
    @Override
    public void visitShort(final ShortTag tag) {
        this.builder.append(tag.value()).append('s');
    }
    
    @Override
    public void visitInt(final IntTag tag) {
        this.builder.append(tag.value());
    }
    
    @Override
    public void visitLong(final LongTag tag) {
        this.builder.append(tag.value()).append('L');
    }
    
    @Override
    public void visitFloat(final FloatTag tag) {
        this.builder.append(tag.value()).append('f');
    }
    
    @Override
    public void visitDouble(final DoubleTag tag) {
        this.builder.append(tag.value()).append('d');
    }
    
    @Override
    public void visitByteArray(final ByteArrayTag tag) {
        this.builder.append("[B;");
        final byte[] asByteArray = tag.getAsByteArray();
        for (int i = 0; i < asByteArray.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }
            this.builder.append(asByteArray[i]).append('B');
        }
        this.builder.append(']');
    }
    
    @Override
    public void visitIntArray(final IntArrayTag tag) {
        this.builder.append("[I;");
        final int[] asIntArray = tag.getAsIntArray();
        for (int i = 0; i < asIntArray.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }
            this.builder.append(asIntArray[i]);
        }
        this.builder.append(']');
    }
    
    @Override
    public void visitLongArray(final LongArrayTag tag) {
        this.builder.append("[L;");
        final long[] asLongArray = tag.getAsLongArray();
        for (int i = 0; i < asLongArray.length; ++i) {
            if (i != 0) {
                this.builder.append(',');
            }
            this.builder.append(asLongArray[i]).append('L');
        }
        this.builder.append(']');
    }
    
    @Override
    public void visitList(final ListTag tag) {
        this.builder.append('[');
        for (int i = 0; i < tag.size(); ++i) {
            if (i != 0) {
                this.builder.append(',');
            }
            tag.get(i).accept(this);
        }
        this.builder.append(']');
    }
    
    @Override
    public void visitCompound(final CompoundTag tag) {
        this.builder.append('{');
        final List<Map.Entry<String, Tag>> list = new ArrayList<Map.Entry<String, Tag>>(tag.entrySet());
        list.sort((Comparator<? super Map.Entry<String, Tag>>)Map.Entry.comparingByKey());
        for (int i = 0; i < list.size(); ++i) {
            final Map.Entry<String, Tag> entry = list.get(i);
            if (i != 0) {
                this.builder.append(',');
            }
            this.handleKeyEscape(entry.getKey());
            this.builder.append(':');
            entry.getValue().accept(this);
        }
        this.builder.append('}');
    }
    
    private void handleKeyEscape(final String key) {
        if (!key.equalsIgnoreCase("true") && !key.equalsIgnoreCase("false") && StringTagVisitor.UNQUOTED_KEY_MATCH.matcher(key).matches()) {
            this.builder.append(key);
        }
        else {
            StringTag.quoteAndEscape(key, this.builder);
        }
    }
    
    @Override
    public void visitEnd(final EndTag tag) {
        this.builder.append("END");
    }
    
    static {
        UNQUOTED_KEY_MATCH = Pattern.compile("[A-Za-z._]+[A-Za-z0-9._+-]*");
    }
}
