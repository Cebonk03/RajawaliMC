// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.List;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.kyori.adventure.text.event.DataComponentValue;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentType;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonElement;
import net.kyori.adventure.text.serializer.gson.GsonDataComponentValue;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.resources.RegistryOps;
import com.mojang.serialization.DynamicOps;
import net.kyori.adventure.key.Key;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import net.kyori.adventure.text.event.DataComponentValueConverterRegistry;

@DefaultQualifier(NonNull.class)
public class DataComponentValueConverterProviderImpl implements DataComponentValueConverterRegistry.Provider
{
    static final Key ID;
    
    public Key id() {
        return DataComponentValueConverterProviderImpl.ID;
    }
    
    private static <T> RegistryOps<T> createOps(final DynamicOps<T> delegate) {
        return CraftRegistry.getMinecraftRegistry().createSerializationContext(delegate);
    }
    
    public Iterable<DataComponentValueConverterRegistry.Conversion<?, ?>> conversions() {
        return (Iterable<DataComponentValueConverterRegistry.Conversion<?, ?>>)List.of(DataComponentValueConverterRegistry.Conversion.convert((Class)PaperAdventure.DataComponentValueImpl.class, (Class)GsonDataComponentValue.class, (key, dataComponentValue) -> GsonDataComponentValue.gsonDataComponentValue((JsonElement)dataComponentValue.codec().encodeStart(createOps((DynamicOps<Object>)JsonOps.INSTANCE), dataComponentValue.value()).getOrThrow())), DataComponentValueConverterRegistry.Conversion.convert((Class)GsonDataComponentValue.class, (Class)PaperAdventure.DataComponentValueImpl.class, (key, dataComponentValue) -> {
            final DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(PaperAdventure.asVanilla(key));
            if (type == null) {
                throw new IllegalArgumentException("Unknown data component type: " + String.valueOf(key));
            }
            else {
                return new PaperAdventure.DataComponentValueImpl((Codec<Object>)type.codecOrThrow(), type.codecOrThrow().parse(createOps((DynamicOps<Object>)JsonOps.INSTANCE), dataComponentValue.element()).getOrThrow(IllegalArgumentException::new));
            }
        }), DataComponentValueConverterRegistry.Conversion.convert((Class)PaperAdventure.DataComponentValueImpl.class, (Class)DataComponentValue.TagSerializable.class, (key, dataComponentValue) -> BinaryTagHolder.encode((Tag)dataComponentValue.codec().encodeStart(createOps((DynamicOps<Object>)NbtOps.INSTANCE), dataComponentValue.value()).getOrThrow(), PaperAdventure.NBT_CODEC)), DataComponentValueConverterRegistry.Conversion.convert((Class)DataComponentValue.TagSerializable.class, (Class)PaperAdventure.DataComponentValueImpl.class, (key, tagSerializable) -> {
            final DataComponentType<?> type2 = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(PaperAdventure.asVanilla(key));
            if (type2 == null) {
                throw new IllegalArgumentException("Unknown data component type: " + String.valueOf(key));
            }
            else {
                try {
                    return new PaperAdventure.DataComponentValueImpl((Codec<Object>)type2.codecOrThrow(), type2.codecOrThrow().parse(createOps((DynamicOps<Object>)NbtOps.INSTANCE), tagSerializable.asBinaryTag().get((net.kyori.adventure.util.Codec<T, String, CommandSyntaxException, ?>)PaperAdventure.NBT_CODEC)).getOrThrow(IllegalArgumentException::new));
                }
                catch (final CommandSyntaxException e) {
                    throw new IllegalArgumentException(e);
                }
            }
        }), DataComponentValueConverterRegistry.Conversion.convert((Class)DataComponentValue.TagSerializable.class, (Class)GsonDataComponentValue.class, (key, tagSerializable) -> {
            Tag decodedSnbt;
            try {
                decodedSnbt = tagSerializable.asBinaryTag().get(PaperAdventure.NBT_CODEC);
            }
            catch (final CommandSyntaxException e2) {
                throw new IllegalArgumentException("Unable to parse SNBT value", e2);
            }
            return GsonDataComponentValue.gsonDataComponentValue((JsonElement)NbtOps.INSTANCE.convertTo((DynamicOps<JsonElement>)JsonOps.INSTANCE, decodedSnbt));
        }));
    }
    
    static {
        ID = Key.key("adventure", "platform/paper");
    }
}
