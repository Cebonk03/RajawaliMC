// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.nbt;

import net.minecraft.util.Util;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.stream.Stream;
import java.util.Collections;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Collection;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.List;
import java.util.Map;

public class SnbtPrinterTagVisitor implements TagVisitor
{
    private static final Map<String, List<String>> KEY_ORDER;
    private static final Set<String> NO_INDENTATION;
    private static final Pattern SIMPLE_VALUE;
    private static final String NAME_VALUE_SEPARATOR;
    private static final String ELEMENT_SEPARATOR;
    private static final String LIST_OPEN = "[";
    private static final String LIST_CLOSE = "]";
    private static final String LIST_TYPE_SEPARATOR = ";";
    private static final String ELEMENT_SPACING = " ";
    private static final String STRUCT_OPEN = "{";
    private static final String STRUCT_CLOSE = "}";
    private static final String NEWLINE = "\n";
    private final String indentation;
    private final int depth;
    private final List<String> path;
    private String result;
    
    public SnbtPrinterTagVisitor() {
        this("    ", 0, (List<String>)Lists.newArrayList());
    }
    
    public SnbtPrinterTagVisitor(final String indentation, final int depth, final List<String> path) {
        this.result = "";
        this.indentation = indentation;
        this.depth = depth;
        this.path = path;
    }
    
    public String visit(final Tag tag) {
        tag.accept(this);
        return this.result;
    }
    
    @Override
    public void visitString(final StringTag tag) {
        this.result = StringTag.quoteAndEscape(tag.value());
    }
    
    @Override
    public void visitByte(final ByteTag tag) {
        this.result = "" + tag.value();
    }
    
    @Override
    public void visitShort(final ShortTag tag) {
        this.result = "" + tag.value();
    }
    
    @Override
    public void visitInt(final IntTag tag) {
        this.result = String.valueOf(tag.value());
    }
    
    @Override
    public void visitLong(final LongTag tag) {
        this.result = "" + tag.value();
    }
    
    @Override
    public void visitFloat(final FloatTag tag) {
        this.result = "" + tag.value();
    }
    
    @Override
    public void visitDouble(final DoubleTag tag) {
        this.result = "" + tag.value();
    }
    
    @Override
    public void visitByteArray(final ByteArrayTag tag) {
        final StringBuilder stringBuilder = new StringBuilder("[").append("B").append(";");
        final byte[] asByteArray = tag.getAsByteArray();
        for (int i = 0; i < asByteArray.length; ++i) {
            stringBuilder.append(" ").append(asByteArray[i]).append("B");
            if (i != asByteArray.length - 1) {
                stringBuilder.append(SnbtPrinterTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        stringBuilder.append("]");
        this.result = stringBuilder.toString();
    }
    
    @Override
    public void visitIntArray(final IntArrayTag tag) {
        final StringBuilder stringBuilder = new StringBuilder("[").append("I").append(";");
        final int[] asIntArray = tag.getAsIntArray();
        for (int i = 0; i < asIntArray.length; ++i) {
            stringBuilder.append(" ").append(asIntArray[i]);
            if (i != asIntArray.length - 1) {
                stringBuilder.append(SnbtPrinterTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        stringBuilder.append("]");
        this.result = stringBuilder.toString();
    }
    
    @Override
    public void visitLongArray(final LongArrayTag tag) {
        final String string = "L";
        final StringBuilder stringBuilder = new StringBuilder("[").append("L").append(";");
        final long[] asLongArray = tag.getAsLongArray();
        for (int i = 0; i < asLongArray.length; ++i) {
            stringBuilder.append(" ").append(asLongArray[i]).append("L");
            if (i != asLongArray.length - 1) {
                stringBuilder.append(SnbtPrinterTagVisitor.ELEMENT_SEPARATOR);
            }
        }
        stringBuilder.append("]");
        this.result = stringBuilder.toString();
    }
    
    @Override
    public void visitList(final ListTag tag) {
        if (tag.isEmpty()) {
            this.result = "[]";
        }
        else {
            final StringBuilder stringBuilder = new StringBuilder("[");
            this.pushPath("[]");
            final String string = SnbtPrinterTagVisitor.NO_INDENTATION.contains(this.pathString()) ? "" : this.indentation;
            if (!string.isEmpty()) {
                stringBuilder.append("\n");
            }
            for (int i = 0; i < tag.size(); ++i) {
                stringBuilder.append(Strings.repeat(string, this.depth + 1));
                stringBuilder.append(new SnbtPrinterTagVisitor(string, this.depth + 1, this.path).visit(tag.get(i)));
                if (i != tag.size() - 1) {
                    stringBuilder.append(SnbtPrinterTagVisitor.ELEMENT_SEPARATOR).append(string.isEmpty() ? " " : "\n");
                }
            }
            if (!string.isEmpty()) {
                stringBuilder.append("\n").append(Strings.repeat(string, this.depth));
            }
            stringBuilder.append("]");
            this.result = stringBuilder.toString();
            this.popPath();
        }
    }
    
    @Override
    public void visitCompound(final CompoundTag tag) {
        if (tag.isEmpty()) {
            this.result = "{}";
        }
        else {
            final StringBuilder stringBuilder = new StringBuilder("{");
            this.pushPath("{}");
            final String string = SnbtPrinterTagVisitor.NO_INDENTATION.contains(this.pathString()) ? "" : this.indentation;
            if (!string.isEmpty()) {
                stringBuilder.append("\n");
            }
            final Collection<String> keys = this.getKeys(tag);
            final Iterator<String> iterator = keys.iterator();
            while (iterator.hasNext()) {
                final String string2 = iterator.next();
                final Tag tag2 = tag.get(string2);
                this.pushPath(string2);
                stringBuilder.append(Strings.repeat(string, this.depth + 1)).append(handleEscapePretty(string2)).append(SnbtPrinterTagVisitor.NAME_VALUE_SEPARATOR).append(" ").append(new SnbtPrinterTagVisitor(string, this.depth + 1, this.path).visit(tag2));
                this.popPath();
                if (iterator.hasNext()) {
                    stringBuilder.append(SnbtPrinterTagVisitor.ELEMENT_SEPARATOR).append(string.isEmpty() ? " " : "\n");
                }
            }
            if (!string.isEmpty()) {
                stringBuilder.append("\n").append(Strings.repeat(string, this.depth));
            }
            stringBuilder.append("}");
            this.result = stringBuilder.toString();
            this.popPath();
        }
    }
    
    private void popPath() {
        this.path.remove(this.path.size() - 1);
    }
    
    private void pushPath(final String key) {
        this.path.add(key);
    }
    
    protected List<String> getKeys(final CompoundTag tag) {
        final Set<String> set = (Set<String>)Sets.newHashSet((Iterable<?>)tag.keySet());
        final List<String> list = (List<String>)Lists.newArrayList();
        final List<String> list2 = SnbtPrinterTagVisitor.KEY_ORDER.get(this.pathString());
        if (list2 != null) {
            for (final String string : list2) {
                if (set.remove(string)) {
                    list.add(string);
                }
            }
            if (!set.isEmpty()) {
                final Stream<Object> sorted = set.stream().sorted();
                final List<String> obj = list;
                Objects.requireNonNull(obj);
                sorted.forEach(obj::add);
            }
        }
        else {
            list.addAll(set);
            Collections.sort(list);
        }
        return list;
    }
    
    public String pathString() {
        return String.join(".", this.path);
    }
    
    protected static String handleEscapePretty(final String text) {
        return SnbtPrinterTagVisitor.SIMPLE_VALUE.matcher(text).matches() ? text : StringTag.quoteAndEscape(text);
    }
    
    @Override
    public void visitEnd(final EndTag tag) {
    }
    
    static {
        KEY_ORDER = Util.make((Map<String, List<String>>)Maps.newHashMap(), map -> {
            map.put("{}", Lists.newArrayList("DataVersion", "author", "size", "data", "entities", "palette", "palettes"));
            map.put("{}.data.[].{}", Lists.newArrayList("pos", "state", "nbt"));
            map.put("{}.entities.[].{}", Lists.newArrayList("blockPos", "pos"));
            return;
        });
        NO_INDENTATION = Sets.newHashSet("{}.size.[]", "{}.data.[].{}", "{}.palette.[].{}", "{}.entities.[].{}");
        SIMPLE_VALUE = Pattern.compile("[A-Za-z0-9._+-]+");
        NAME_VALUE_SEPARATOR = String.valueOf(':');
        ELEMENT_SEPARATOR = String.valueOf(',');
    }
}
