// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import net.minecraft.nbt.TagParser;
import net.minecraft.nbt.Tag;
import java.util.UUID;
import java.io.IOException;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.Component;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.kyori.adventure.util.Codec;
import net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;

final class NBTLegacyHoverEventSerializer implements LegacyHoverEventSerializer
{
    public static final NBTLegacyHoverEventSerializer INSTANCE;
    private static final Codec<CompoundTag, String, CommandSyntaxException, RuntimeException> SNBT_CODEC;
    static final String ITEM_TYPE = "id";
    static final String ITEM_COUNT = "Count";
    static final String ITEM_TAG = "tag";
    static final String ENTITY_NAME = "name";
    static final String ENTITY_TYPE = "type";
    static final String ENTITY_ID = "id";
    
    @Override
    public HoverEvent.ShowItem deserializeShowItem(final Component input) throws IOException {
        final String raw = PlainTextComponentSerializer.plainText().serialize(input);
        try {
            final CompoundTag contents = NBTLegacyHoverEventSerializer.SNBT_CODEC.decode(raw);
            final CompoundTag tag = contents.getCompoundOrEmpty("tag");
            final String keyString = contents.getStringOr("id", "");
            return HoverEvent.ShowItem.showItem(Key.key(keyString), contents.getByteOr("Count", (byte)1), tag.isEmpty() ? null : BinaryTagHolder.encode(tag, NBTLegacyHoverEventSerializer.SNBT_CODEC));
        }
        catch (final CommandSyntaxException ex) {
            throw new IOException(ex);
        }
    }
    
    @Override
    public HoverEvent.ShowEntity deserializeShowEntity(final Component input, final Codec.Decoder<Component, String, ? extends RuntimeException> componentCodec) throws IOException {
        final String raw = PlainTextComponentSerializer.plainText().serialize(input);
        try {
            final CompoundTag contents = NBTLegacyHoverEventSerializer.SNBT_CODEC.decode(raw);
            final String keyString = contents.getStringOr("type", "");
            return HoverEvent.ShowEntity.showEntity(Key.key(keyString), UUID.fromString(contents.getStringOr("id", "")), (Component)componentCodec.decode((Object)contents.getStringOr("name", "")));
        }
        catch (final CommandSyntaxException ex) {
            throw new IOException(ex);
        }
    }
    
    @Override
    public Component serializeShowItem(final HoverEvent.ShowItem input) throws IOException {
        final CompoundTag tag = new CompoundTag();
        tag.putString("id", input.item().asString());
        tag.putByte("Count", (byte)input.count());
        if (input.nbt() != null) {
            try {
                tag.put("tag", input.nbt().get(NBTLegacyHoverEventSerializer.SNBT_CODEC));
            }
            catch (final CommandSyntaxException ex) {
                throw new IOException(ex);
            }
        }
        return Component.text(NBTLegacyHoverEventSerializer.SNBT_CODEC.encode(tag));
    }
    
    @Override
    public Component serializeShowEntity(final HoverEvent.ShowEntity input, final Codec.Encoder<Component, String, ? extends RuntimeException> componentCodec) {
        final CompoundTag tag = new CompoundTag();
        tag.putString("id", input.id().toString());
        tag.putString("type", input.type().asString());
        if (input.name() != null) {
            tag.putString("name", (String)componentCodec.encode((Object)input.name()));
        }
        return Component.text(NBTLegacyHoverEventSerializer.SNBT_CODEC.encode(tag));
    }
    
    static {
        INSTANCE = new NBTLegacyHoverEventSerializer();
        SNBT_CODEC = Codec.codec((Codec.Decoder<CompoundTag, String, CommandSyntaxException>)TagParser::parseCompoundFully, (Codec.Encoder<CompoundTag, String, RuntimeException>)Tag::toString);
    }
}
