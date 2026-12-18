// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import java.util.Iterator;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import com.mojang.brigadier.StringReader;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import java.util.Map;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import org.jetbrains.annotations.NotNull;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import java.util.regex.Pattern;

public class CraftNBTTagConfigSerializer
{
    private static final Pattern ARRAY;
    private static final Pattern INTEGER;
    private static final Pattern DOUBLE;
    private static final TagParser<Tag> MOJANGSON_PARSER;
    
    public static String serialize(@NotNull final Tag tag) {
        final SnbtPrinterTagVisitor snbtVisitor = new SnbtPrinterTagVisitor();
        return snbtVisitor.visit(tag);
    }
    
    public static Tag deserialize(final Object object) {
        if (object instanceof final String snbtString) {
            try {
                return TagParser.parseCompoundFully(snbtString);
            }
            catch (final CommandSyntaxException e) {
                throw new RuntimeException("Failed to deserialise nbt", e);
            }
        }
        return internalLegacyDeserialization(object);
    }
    
    private static Tag internalLegacyDeserialization(@NotNull final Object object) {
        if (object instanceof Map) {
            final CompoundTag compound = new CompoundTag();
            for (final Map.Entry<String, Object> entry : ((Map)object).entrySet()) {
                compound.put(entry.getKey(), internalLegacyDeserialization(entry.getValue()));
            }
            return compound;
        }
        if (!(object instanceof List)) {
            if (object instanceof final String string) {
                if (CraftNBTTagConfigSerializer.ARRAY.matcher(string).matches()) {
                    try {
                        return CraftNBTTagConfigSerializer.MOJANGSON_PARSER.parseAsArgument(new StringReader(string));
                    }
                    catch (final CommandSyntaxException e) {
                        throw new RuntimeException("Could not deserialize found list ", e);
                    }
                }
                if (CraftNBTTagConfigSerializer.INTEGER.matcher(string).matches()) {
                    return IntTag.valueOf(Integer.parseInt(string.substring(0, string.length() - 1)));
                }
                if (CraftNBTTagConfigSerializer.DOUBLE.matcher(string).matches()) {
                    return DoubleTag.valueOf(Double.parseDouble(string.substring(0, string.length() - 1)));
                }
                try {
                    final Tag tag = CraftNBTTagConfigSerializer.MOJANGSON_PARSER.parseAsArgument(new StringReader(string));
                    if (tag instanceof IntTag) {
                        return StringTag.valueOf(tag.toString());
                    }
                    if (tag instanceof final DoubleTag doubleTag) {
                        return StringTag.valueOf(String.valueOf(doubleTag.doubleValue()));
                    }
                    if (tag instanceof StringTag) {
                        return StringTag.valueOf(string);
                    }
                    return tag;
                }
                catch (final CommandSyntaxException commandSyntaxException) {
                    throw new RuntimeException("Could not deserialize found primitive ", commandSyntaxException);
                }
            }
            throw new RuntimeException("Could not deserialize Tag");
        }
        final List<Object> list = (List<Object>)object;
        if (list.isEmpty()) {
            return new ListTag();
        }
        final ListTag tagList = new ListTag();
        for (final Object tag2 : list) {
            tagList.add(internalLegacyDeserialization(tag2));
        }
        return tagList;
    }
    
    static {
        ARRAY = Pattern.compile("^\\[.*]");
        INTEGER = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)i", 2);
        DOUBLE = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
        MOJANGSON_PARSER = TagParser.create((DynamicOps<Tag>)NbtOps.INSTANCE);
    }
}
