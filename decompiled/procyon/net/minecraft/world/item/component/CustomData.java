// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.nbt.TagParser;
import com.mojang.datafixers.util.Either;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.NbtUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.Codec;

public final class CustomData
{
    public static final CustomData EMPTY;
    public static final Codec<CompoundTag> COMPOUND_TAG_CODEC;
    public static ThreadLocal<Boolean> SERIALIZE_CUSTOM_AS_SNBT;
    public static final Codec<CustomData> CODEC;
    @Deprecated
    public static final StreamCodec<ByteBuf, CustomData> STREAM_CODEC;
    private final CompoundTag tag;
    
    private CustomData(final CompoundTag tag) {
        this.tag = tag;
    }
    
    public static CustomData of(final CompoundTag tag) {
        return new CustomData(tag.copy());
    }
    
    public boolean matchedBy(final CompoundTag tag) {
        return NbtUtils.compareNbt(tag, this.tag, true);
    }
    
    public static void update(final DataComponentType<CustomData> component, final ItemStack stack, final Consumer<CompoundTag> updater) {
        final CustomData customData = stack.getOrDefault(component, CustomData.EMPTY).update(updater);
        if (customData.tag.isEmpty()) {
            stack.remove((DataComponentType<?>)component);
        }
        else {
            stack.set(component, customData);
        }
    }
    
    public static void set(final DataComponentType<CustomData> component, final ItemStack stack, final CompoundTag tag) {
        if (!tag.isEmpty()) {
            stack.set(component, of(tag));
        }
        else {
            stack.remove((DataComponentType<?>)component);
        }
    }
    
    public CustomData update(final Consumer<CompoundTag> updater) {
        final CompoundTag compoundTag = this.tag.copy();
        updater.accept(compoundTag);
        return new CustomData(compoundTag);
    }
    
    public boolean isEmpty() {
        return this.tag.isEmpty();
    }
    
    public CompoundTag copyTag() {
        return this.tag.copy();
    }
    
    @Deprecated
    public CompoundTag getUnsafe() {
        return this.tag;
    }
    
    public boolean contains(final String key) {
        return this.tag.contains(key);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof final CustomData customData) {
                if (this.tag.equals(customData.tag)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.tag.hashCode();
    }
    
    @Override
    public String toString() {
        return this.tag.toString();
    }
    
    static {
        EMPTY = new CustomData(new CompoundTag());
        COMPOUND_TAG_CODEC = Codec.withAlternative(CompoundTag.CODEC, TagParser.FLATTENED_CODEC);
        CustomData.SERIALIZE_CUSTOM_AS_SNBT = ThreadLocal.withInitial(() -> false);
        CODEC = Codec.either(CompoundTag.CODEC, TagParser.FLATTENED_CODEC).xmap((Function<? super Either<CompoundTag, CompoundTag>, ?>)Either::unwrap, data -> {
            if (!CustomData.SERIALIZE_CUSTOM_AS_SNBT.get()) {
                return Either.left(data);
            }
            else {
                return (Either<CompoundTag, Object>)Either.right(data);
            }
        }).xmap((Function<? super Object, ? extends CustomData>)CustomData::new, customData -> customData.tag);
        STREAM_CODEC = ByteBufCodecs.COMPOUND_TAG.map((Function<? super CompoundTag, ? extends CustomData>)CustomData::new, data -> data.tag);
    }
}
