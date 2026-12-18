package io.papermc.paper.adventure.providers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.util.UUID;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.util.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;

final class NBTLegacyHoverEventSerializer implements LegacyHoverEventSerializer {
   public static final NBTLegacyHoverEventSerializer INSTANCE = new NBTLegacyHoverEventSerializer();
   private static final Codec<CompoundTag, String, CommandSyntaxException, RuntimeException> SNBT_CODEC = Codec.codec(
      TagParser::parseCompoundFully, Tag::toString
   );
   static final String ITEM_TYPE = "id";
   static final String ITEM_COUNT = "Count";
   static final String ITEM_TAG = "tag";
   static final String ENTITY_NAME = "name";
   static final String ENTITY_TYPE = "type";
   static final String ENTITY_ID = "id";

   @Override
   public HoverEvent.ShowItem deserializeShowItem(Component input) throws IOException {
      String raw = PlainTextComponentSerializer.plainText().serialize(input);

      try {
         CompoundTag contents = SNBT_CODEC.decode(raw);
         CompoundTag tag = contents.getCompoundOrEmpty("tag");
         String keyString = contents.getStringOr("id", "");
         return HoverEvent.ShowItem.showItem(
            Key.key(keyString), contents.getByteOr("Count", (byte)1), tag.isEmpty() ? null : BinaryTagHolder.encode(tag, SNBT_CODEC)
         );
      } catch (CommandSyntaxException ex) {
         throw new IOException(ex);
      }
   }

   @Override
   public HoverEvent.ShowEntity deserializeShowEntity(Component input, Codec.Decoder<Component, String, ? extends RuntimeException> componentCodec) throws IOException {
      String raw = PlainTextComponentSerializer.plainText().serialize(input);

      try {
         CompoundTag contents = SNBT_CODEC.decode(raw);
         String keyString = contents.getStringOr("type", "");
         return HoverEvent.ShowEntity.showEntity(
            Key.key(keyString), UUID.fromString(contents.getStringOr("id", "")), componentCodec.decode(contents.getStringOr("name", ""))
         );
      } catch (CommandSyntaxException ex) {
         throw new IOException(ex);
      }
   }

   @Override
   public Component serializeShowItem(HoverEvent.ShowItem input) throws IOException {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", input.item().asString());
      tag.putByte("Count", (byte)input.count());
      if (input.nbt() != null) {
         try {
            tag.put("tag", input.nbt().get(SNBT_CODEC));
         } catch (CommandSyntaxException ex) {
            throw new IOException(ex);
         }
      }

      return Component.text(SNBT_CODEC.encode(tag));
   }

   @Override
   public Component serializeShowEntity(HoverEvent.ShowEntity input, Codec.Encoder<Component, String, ? extends RuntimeException> componentCodec) {
      CompoundTag tag = new CompoundTag();
      tag.putString("id", input.id().toString());
      tag.putString("type", input.type().asString());
      if (input.name() != null) {
         tag.putString("name", componentCodec.encode(input.name()));
      }

      return Component.text(SNBT_CODEC.encode(tag));
   }
}
