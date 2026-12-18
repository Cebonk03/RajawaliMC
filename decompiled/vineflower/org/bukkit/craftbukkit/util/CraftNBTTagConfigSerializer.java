package org.bukkit.craftbukkit.util;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.SnbtPrinterTagVisitor;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import org.jetbrains.annotations.NotNull;

public class CraftNBTTagConfigSerializer {
   private static final Pattern ARRAY = Pattern.compile("^\\[.*]");
   private static final Pattern INTEGER = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)i", 2);
   private static final Pattern DOUBLE = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
   private static final TagParser<Tag> MOJANGSON_PARSER = TagParser.create(NbtOps.INSTANCE);

   public static String serialize(@NotNull Tag tag) {
      SnbtPrinterTagVisitor snbtVisitor = new SnbtPrinterTagVisitor();
      return snbtVisitor.visit(tag);
   }

   public static Tag deserialize(Object object) {
      if (object instanceof String snbtString) {
         try {
            return TagParser.parseCompoundFully(snbtString);
         } catch (CommandSyntaxException e) {
            throw new RuntimeException("Failed to deserialise nbt", e);
         }
      } else {
         return internalLegacyDeserialization(object);
      }
   }

   private static Tag internalLegacyDeserialization(@NotNull Object object) {
      if (object instanceof Map) {
         CompoundTag compound = new CompoundTag();

         for (Entry<String, Object> entry : ((Map)object).entrySet()) {
            compound.put(entry.getKey(), internalLegacyDeserialization(entry.getValue()));
         }

         return compound;
      } else if (!(object instanceof List<Object> list)) {
         if (object instanceof String string) {
            if (ARRAY.matcher(string).matches()) {
               try {
                  return MOJANGSON_PARSER.parseAsArgument(new StringReader(string));
               } catch (CommandSyntaxException e) {
                  throw new RuntimeException("Could not deserialize found list ", e);
               }
            } else {
               if (INTEGER.matcher(string).matches()) {
                  return IntTag.valueOf(Integer.parseInt(string.substring(0, string.length() - 1)));
               }

               if (DOUBLE.matcher(string).matches()) {
                  return DoubleTag.valueOf(Double.parseDouble(string.substring(0, string.length() - 1)));
               }

               try {
                  Tag tag = MOJANGSON_PARSER.parseAsArgument(new StringReader(string));
                  if (tag instanceof IntTag) {
                     return StringTag.valueOf(tag.toString());
                  } else if (tag instanceof DoubleTag) {
                     return StringTag.valueOf(String.valueOf(((DoubleTag)tag).doubleValue()));
                  } else {
                     return tag instanceof StringTag ? StringTag.valueOf(string) : tag;
                  }
               } catch (CommandSyntaxException commandSyntaxException) {
                  throw new RuntimeException("Could not deserialize found primitive ", commandSyntaxException);
               }
            }
         } else {
            throw new RuntimeException("Could not deserialize Tag");
         }
      } else {
         if (list.isEmpty()) {
            return new ListTag();
         }

         ListTag tagList = new ListTag();

         for (Object tag : list) {
            tagList.add(internalLegacyDeserialization(tag));
         }

         return tagList;
      }
   }
}
