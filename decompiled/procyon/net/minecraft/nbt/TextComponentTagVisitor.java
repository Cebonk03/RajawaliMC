// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Collection;
import java.util.Collections;
import com.google.common.collect.Lists;
import com.google.common.base.Strings;
import java.util.Iterator;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import org.slf4j.Logger;

public class TextComponentTagVisitor implements TagVisitor
{
    private static final Logger LOGGER;
    private static final int INLINE_LIST_THRESHOLD = 8;
    private static final int MAX_DEPTH = 64;
    private static final int MAX_LENGTH = 128;
    private static final ChatFormatting SYNTAX_HIGHLIGHTING_KEY;
    private static final ChatFormatting SYNTAX_HIGHLIGHTING_STRING;
    private static final ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER;
    private static final ChatFormatting SYNTAX_HIGHLIGHTING_NUMBER_TYPE;
    private static final Pattern SIMPLE_VALUE;
    private static final String LIST_OPEN = "[";
    private static final String LIST_CLOSE = "]";
    private static final String LIST_TYPE_SEPARATOR = ";";
    private static final String ELEMENT_SPACING = " ";
    private static final String STRUCT_OPEN = "{";
    private static final String STRUCT_CLOSE = "}";
    private static final String NEWLINE = "\n";
    private static final String NAME_VALUE_SEPARATOR = ": ";
    private static final String ELEMENT_SEPARATOR;
    private static final String WRAPPED_ELEMENT_SEPARATOR;
    private static final String SPACED_ELEMENT_SEPARATOR;
    private static final Component FOLDED;
    private static final Component BYTE_TYPE;
    private static final Component SHORT_TYPE;
    private static final Component INT_TYPE;
    private static final Component LONG_TYPE;
    private static final Component FLOAT_TYPE;
    private static final Component DOUBLE_TYPE;
    private static final Component BYTE_ARRAY_TYPE;
    private final String indentation;
    private int indentDepth;
    private int depth;
    private final MutableComponent result;
    
    public TextComponentTagVisitor(final String indentation) {
        this.result = Component.empty();
        this.indentation = indentation;
    }
    
    public Component visit(final Tag tag) {
        tag.accept(this);
        return this.result;
    }
    
    @Override
    public void visitString(final StringTag tag) {
        final String string = StringTag.quoteAndEscape(tag.value());
        final String sub = string.substring(0, 1);
        final Component component = Component.literal(string.substring(1, string.length() - 1)).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_STRING);
        this.result.append(sub).append(component).append(sub);
    }
    
    @Override
    public void visitByte(final ByteTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER)).append(TextComponentTagVisitor.BYTE_TYPE);
    }
    
    @Override
    public void visitShort(final ShortTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER)).append(TextComponentTagVisitor.SHORT_TYPE);
    }
    
    @Override
    public void visitInt(final IntTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER));
    }
    
    @Override
    public void visitLong(final LongTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER)).append(TextComponentTagVisitor.LONG_TYPE);
    }
    
    @Override
    public void visitFloat(final FloatTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER)).append(TextComponentTagVisitor.FLOAT_TYPE);
    }
    
    @Override
    public void visitDouble(final DoubleTag tag) {
        this.result.append(Component.literal(String.valueOf(tag.value())).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER)).append(TextComponentTagVisitor.DOUBLE_TYPE);
    }
    
    @Override
    public void visitByteArray(final ByteArrayTag tag) {
        this.result.append("[").append(TextComponentTagVisitor.BYTE_ARRAY_TYPE).append(";");
        final byte[] asByteArray = tag.getAsByteArray();
        for (int i = 0; i < asByteArray.length && i < 128; ++i) {
            final MutableComponent mutableComponent = Component.literal(String.valueOf(asByteArray[i])).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER);
            this.result.append(" ").append(mutableComponent).append(TextComponentTagVisitor.BYTE_ARRAY_TYPE);
            if (i != asByteArray.length - 1) {
                this.result.append(TextComponentTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        if (asByteArray.length > 128) {
            this.result.append(TextComponentTagVisitor.FOLDED);
        }
        this.result.append("]");
    }
    
    @Override
    public void visitIntArray(final IntArrayTag tag) {
        this.result.append("[").append(TextComponentTagVisitor.INT_TYPE).append(";");
        final int[] asIntArray = tag.getAsIntArray();
        for (int i = 0; i < asIntArray.length && i < 128; ++i) {
            this.result.append(" ").append(Component.literal(String.valueOf(asIntArray[i])).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER));
            if (i != asIntArray.length - 1) {
                this.result.append(TextComponentTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        if (asIntArray.length > 128) {
            this.result.append(TextComponentTagVisitor.FOLDED);
        }
        this.result.append("]");
    }
    
    @Override
    public void visitLongArray(final LongArrayTag tag) {
        this.result.append("[").append(TextComponentTagVisitor.LONG_TYPE).append(";");
        final long[] asLongArray = tag.getAsLongArray();
        for (int i = 0; i < asLongArray.length && i < 128; ++i) {
            final Component component = Component.literal(String.valueOf(asLongArray[i])).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER);
            this.result.append(" ").append(component).append(TextComponentTagVisitor.LONG_TYPE);
            if (i != asLongArray.length - 1) {
                this.result.append(TextComponentTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        if (asLongArray.length > 128) {
            this.result.append(TextComponentTagVisitor.FOLDED);
        }
        this.result.append("]");
    }
    
    private static boolean shouldWrapListElements(final ListTag tag) {
        if (tag.size() >= 8) {
            return false;
        }
        for (final Tag tag2 : tag) {
            if (!(tag2 instanceof NumericTag)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void visitList(final ListTag tag) {
        if (tag.isEmpty()) {
            this.result.append("[]");
        }
        else if (this.depth >= 64) {
            this.result.append("[").append(TextComponentTagVisitor.FOLDED).append("]");
        }
        else if (!shouldWrapListElements(tag)) {
            this.result.append("[");
            for (int i = 0; i < tag.size(); ++i) {
                if (i != 0) {
                    this.result.append(TextComponentTagVisitor.SPACED_ELEMENT_SEPARATOR);
                }
                this.appendSubTag(tag.get(i), false);
            }
            this.result.append("]");
        }
        else {
            this.result.append("[");
            if (!this.indentation.isEmpty()) {
                this.result.append("\n");
            }
            final String repeated = Strings.repeat(this.indentation, this.indentDepth + 1);
            for (int i2 = 0; i2 < tag.size() && i2 < 128; ++i2) {
                this.result.append(repeated);
                this.appendSubTag(tag.get(i2), true);
                if (i2 != tag.size() - 1) {
                    this.result.append(this.indentation.isEmpty() ? TextComponentTagVisitor.SPACED_ELEMENT_SEPARATOR : TextComponentTagVisitor.WRAPPED_ELEMENT_SEPARATOR);
                }
            }
            if (tag.size() > 128) {
                this.result.append(repeated).append(TextComponentTagVisitor.FOLDED);
            }
            if (!this.indentation.isEmpty()) {
                this.result.append("\n" + Strings.repeat(this.indentation, this.indentDepth));
            }
            this.result.append("]");
        }
    }
    
    @Override
    public void visitCompound(final CompoundTag tag) {
        if (tag.isEmpty()) {
            this.result.append("{}");
        }
        else if (this.depth >= 64) {
            this.result.append("{").append(TextComponentTagVisitor.FOLDED).append("}");
        }
        else {
            this.result.append("{");
            Collection<String> collection = tag.keySet();
            if (TextComponentTagVisitor.LOGGER.isDebugEnabled()) {
                final List<String> list = (List<String>)Lists.newArrayList((Iterable<?>)tag.keySet());
                Collections.sort(list);
                collection = list;
            }
            if (!this.indentation.isEmpty()) {
                this.result.append("\n");
            }
            final String repeated = Strings.repeat(this.indentation, this.indentDepth + 1);
            final Iterator<String> iterator = collection.iterator();
            while (iterator.hasNext()) {
                final String string = iterator.next();
                this.result.append(repeated).append(handleEscapePretty(string)).append(": ");
                this.appendSubTag(tag.get(string), true);
                if (iterator.hasNext()) {
                    this.result.append(this.indentation.isEmpty() ? TextComponentTagVisitor.SPACED_ELEMENT_SEPARATOR : TextComponentTagVisitor.WRAPPED_ELEMENT_SEPARATOR);
                }
            }
            if (!this.indentation.isEmpty()) {
                this.result.append("\n" + Strings.repeat(this.indentation, this.indentDepth));
            }
            this.result.append("}");
        }
    }
    
    private void appendSubTag(final Tag tag, final boolean indent) {
        if (indent) {
            ++this.indentDepth;
        }
        ++this.depth;
        try {
            tag.accept(this);
        }
        finally {
            if (indent) {
                --this.indentDepth;
            }
            --this.depth;
        }
    }
    
    protected static Component handleEscapePretty(final String text) {
        if (TextComponentTagVisitor.SIMPLE_VALUE.matcher(text).matches()) {
            return Component.literal(text).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_KEY);
        }
        final String string = StringTag.quoteAndEscape(text);
        final String sub = string.substring(0, 1);
        final Component component = Component.literal(string.substring(1, string.length() - 1)).withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_KEY);
        return Component.literal(sub).append(component).append(sub);
    }
    
    @Override
    public void visitEnd(final EndTag tag) {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        SYNTAX_HIGHLIGHTING_KEY = ChatFormatting.AQUA;
        SYNTAX_HIGHLIGHTING_STRING = ChatFormatting.GREEN;
        SYNTAX_HIGHLIGHTING_NUMBER = ChatFormatting.GOLD;
        SYNTAX_HIGHLIGHTING_NUMBER_TYPE = ChatFormatting.RED;
        SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
        ELEMENT_SEPARATOR = String.valueOf(',');
        WRAPPED_ELEMENT_SEPARATOR = TextComponentTagVisitor.ELEMENT_SEPARATOR;
        SPACED_ELEMENT_SEPARATOR = TextComponentTagVisitor.ELEMENT_SEPARATOR;
        FOLDED = Component.literal("<...>").withStyle(ChatFormatting.GRAY);
        BYTE_TYPE = Component.literal("b").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        SHORT_TYPE = Component.literal("s").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        INT_TYPE = Component.literal("I").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        LONG_TYPE = Component.literal("L").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        FLOAT_TYPE = Component.literal("f").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        DOUBLE_TYPE = Component.literal("d").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
        BYTE_ARRAY_TYPE = Component.literal("B").withStyle(TextComponentTagVisitor.SYNTAX_HIGHLIGHTING_NUMBER_TYPE);
    }
}
