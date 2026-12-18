// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.codec;

import com.google.common.collect.ForwardingMultimap;
import net.minecraft.util.ARGB;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import com.google.common.collect.Multimap;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.ImmutableMultimap;
import net.minecraft.network.VarLong;
import net.minecraft.util.Mth;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.universeprojects.config.UniverseConfig;
import com.google.gson.JsonSyntaxException;
import net.minecraft.util.LenientJsonParser;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Objects;
import net.minecraft.core.IdMap;
import java.util.function.ToIntFunction;
import java.util.function.BiFunction;
import com.mojang.datafixers.util.Either;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Iterator;
import java.util.Collection;
import java.util.function.IntFunction;
import net.minecraft.network.VarInt;
import net.minecraft.resources.RegistryOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.nbt.NbtOps;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.EndTag;
import io.netty.handler.codec.DecoderException;
import net.minecraft.nbt.NbtAccounter;
import java.util.function.Supplier;
import net.minecraft.network.Utf8String;
import io.netty.handler.codec.EncoderException;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.PropertyMap;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import java.util.OptionalInt;
import io.netty.buffer.ByteBuf;

public interface ByteBufCodecs
{
    public static final int MAX_INITIAL_COLLECTION_SIZE = 65536;
    public static final StreamCodec<ByteBuf, Boolean> BOOL = new StreamCodec<ByteBuf, Boolean>() {
        @Override
        public Boolean decode(final ByteBuf buffer) {
            return buffer.readBoolean();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Boolean value) {
            buffer.writeBoolean(value);
        }
    };
    public static final StreamCodec<ByteBuf, Byte> BYTE = new StreamCodec<ByteBuf, Byte>() {
        @Override
        public Byte decode(final ByteBuf buffer) {
            return buffer.readByte();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Byte value) {
            buffer.writeByte(value);
        }
    };
    public static final StreamCodec<ByteBuf, Float> ROTATION_BYTE = ByteBufCodecs.BYTE.map((Function<? super Byte, ? extends Float>)Mth::unpackDegrees, (Function<? super Float, ? extends Byte>)Mth::packDegrees);
    public static final StreamCodec<ByteBuf, Short> SHORT = new StreamCodec<ByteBuf, Short>() {
        @Override
        public Short decode(final ByteBuf buffer) {
            return buffer.readShort();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Short value) {
            buffer.writeShort(value);
        }
    };
    public static final StreamCodec<ByteBuf, Integer> UNSIGNED_SHORT = new StreamCodec<ByteBuf, Integer>() {
        @Override
        public Integer decode(final ByteBuf buffer) {
            return buffer.readUnsignedShort();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Integer value) {
            buffer.writeShort(value);
        }
    };
    public static final StreamCodec<ByteBuf, Integer> INT = new StreamCodec<ByteBuf, Integer>() {
        @Override
        public Integer decode(final ByteBuf buffer) {
            return buffer.readInt();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Integer value) {
            buffer.writeInt(value);
        }
    };
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = new StreamCodec<ByteBuf, Integer>() {
        @Override
        public Integer decode(final ByteBuf buffer) {
            return VarInt.read(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Integer value) {
            VarInt.write(buffer, value);
        }
    };
    public static final StreamCodec<ByteBuf, OptionalInt> OPTIONAL_VAR_INT = ByteBufCodecs.VAR_INT.map(value -> (value == 0) ? OptionalInt.empty() : OptionalInt.of(value - 1), optionalInt -> optionalInt.isPresent() ? (optionalInt.getAsInt() + 1) : 0);
    public static final StreamCodec<ByteBuf, Long> LONG = new StreamCodec<ByteBuf, Long>() {
        @Override
        public Long decode(final ByteBuf buffer) {
            return buffer.readLong();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Long value) {
            buffer.writeLong(value);
        }
    };
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = new StreamCodec<ByteBuf, Long>() {
        @Override
        public Long decode(final ByteBuf buffer) {
            return VarLong.read(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Long value) {
            VarLong.write(buffer, value);
        }
    };
    public static final StreamCodec<ByteBuf, Float> FLOAT = new StreamCodec<ByteBuf, Float>() {
        @Override
        public Float decode(final ByteBuf buffer) {
            return buffer.readFloat();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Float value) {
            buffer.writeFloat(value);
        }
    };
    public static final StreamCodec<ByteBuf, Double> DOUBLE = new StreamCodec<ByteBuf, Double>() {
        @Override
        public Double decode(final ByteBuf buffer) {
            return buffer.readDouble();
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Double value) {
            buffer.writeDouble(value);
        }
    };
    public static final StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = new StreamCodec<ByteBuf, byte[]>() {
        @Override
        public byte[] decode(final ByteBuf buffer) {
            return FriendlyByteBuf.readByteArray(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final byte[] data) {
            FriendlyByteBuf.writeByteArray(buffer, data);
        }
    };
    public static final StreamCodec<ByteBuf, long[]> LONG_ARRAY = new StreamCodec<ByteBuf, long[]>() {
        @Override
        public long[] decode(final ByteBuf buffer) {
            return FriendlyByteBuf.readLongArray(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final long[] data) {
            FriendlyByteBuf.writeLongArray(buffer, data);
        }
    };
    public static final StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);
    public static final StreamCodec<ByteBuf, Tag> TAG = tagCodec(NbtAccounter::defaultQuota);
    public static final StreamCodec<ByteBuf, Tag> TRUSTED_TAG = tagCodec(NbtAccounter::unlimitedHeap);
    public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = compoundTagCodec(NbtAccounter::defaultQuota);
    public static final StreamCodec<ByteBuf, CompoundTag> TRUSTED_COMPOUND_TAG = compoundTagCodec(NbtAccounter::unlimitedHeap);
    public static final StreamCodec<ByteBuf, Optional<CompoundTag>> OPTIONAL_COMPOUND_TAG = new StreamCodec<ByteBuf, Optional<CompoundTag>>() {
        @Override
        public Optional<CompoundTag> decode(final ByteBuf buffer) {
            return Optional.ofNullable(FriendlyByteBuf.readNbt(buffer));
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Optional<CompoundTag> value) {
            FriendlyByteBuf.writeNbt(buffer, value.orElse(null));
        }
    };
    public static final StreamCodec<ByteBuf, Vector3fc> VECTOR3F = new StreamCodec<ByteBuf, Vector3fc>() {
        @Override
        public Vector3fc decode(final ByteBuf buffer) {
            return FriendlyByteBuf.readVector3f(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Vector3fc value) {
            FriendlyByteBuf.writeVector3f(buffer, value);
        }
    };
    public static final StreamCodec<ByteBuf, Quaternionfc> QUATERNIONF = new StreamCodec<ByteBuf, Quaternionfc>() {
        @Override
        public Quaternionfc decode(final ByteBuf buffer) {
            return FriendlyByteBuf.readQuaternion(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Quaternionfc value) {
            FriendlyByteBuf.writeQuaternion(buffer, value);
        }
    };
    public static final StreamCodec<ByteBuf, Integer> CONTAINER_ID = new StreamCodec<ByteBuf, Integer>() {
        @Override
        public Integer decode(final ByteBuf buffer) {
            return FriendlyByteBuf.readContainerId(buffer);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Integer value) {
            FriendlyByteBuf.writeContainerId(buffer, value);
        }
    };
    public static final StreamCodec<ByteBuf, PropertyMap> GAME_PROFILE_PROPERTIES = new StreamCodec<ByteBuf, PropertyMap>() {
        @Override
        public PropertyMap decode(final ByteBuf buffer) {
            final int count = ByteBufCodecs.readCount(buffer, 16);
            final ImmutableMultimap.Builder<String, Property> builder = ImmutableMultimap.builder();
            for (int i = 0; i < count; ++i) {
                final String string = Utf8String.read(buffer, 64);
                final String string2 = Utf8String.read(buffer, 32767);
                final String string3 = FriendlyByteBuf.readNullable(buffer, buffer1 -> Utf8String.read(buffer1, 1024));
                final Property property = new Property(string, string2, string3);
                builder.put(property.name(), property);
            }
            return new PropertyMap(builder.build());
        }
        
        @Override
        public void encode(final ByteBuf buffer, final PropertyMap value) {
            ByteBufCodecs.writeCount(buffer, value.size(), 16);
            for (final Property property : ((ForwardingMultimap<K, Property>)value).values()) {
                Utf8String.write(buffer, property.name(), 64);
                Utf8String.write(buffer, property.value(), 32767);
                FriendlyByteBuf.writeNullable(buffer, property.signature(), (buffer1, value1) -> Utf8String.write(buffer1, value1, 1024));
            }
        }
    };
    public static final StreamCodec<ByteBuf, String> PLAYER_NAME = stringUtf8(16);
    public static final StreamCodec<ByteBuf, GameProfile> GAME_PROFILE = StreamCodec.composite((StreamCodec<? super ByteBuf, UUID>)UUIDUtil.STREAM_CODEC, GameProfile::id, (StreamCodec<? super ByteBuf, String>)ByteBufCodecs.PLAYER_NAME, GameProfile::name, (StreamCodec<? super ByteBuf, PropertyMap>)ByteBufCodecs.GAME_PROFILE_PROPERTIES, GameProfile::properties, GameProfile::new);
    public static final StreamCodec<ByteBuf, Integer> RGB_COLOR = new StreamCodec<ByteBuf, Integer>() {
        @Override
        public Integer decode(final ByteBuf buffer) {
            return ARGB.color(buffer.readByte() & 0xFF, buffer.readByte() & 0xFF, buffer.readByte() & 0xFF);
        }
        
        @Override
        public void encode(final ByteBuf buffer, final Integer value) {
            buffer.writeByte(ARGB.red(value));
            buffer.writeByte(ARGB.green(value));
            buffer.writeByte(ARGB.blue(value));
        }
    };
    
    default StreamCodec<ByteBuf, byte[]> byteArray(final int maxSize) {
        return new StreamCodec<ByteBuf, byte[]>() {
            @Override
            public byte[] decode(final ByteBuf buffer) {
                return FriendlyByteBuf.readByteArray(buffer, maxSize);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final byte[] value) {
                if (value.length > maxSize) {
                    throw new EncoderException("ByteArray with size " + value.length + " is bigger than allowed " + maxSize);
                }
                FriendlyByteBuf.writeByteArray(buffer, value);
            }
        };
    }
    
    default StreamCodec<ByteBuf, String> stringUtf8(final int maxLength) {
        return new StreamCodec<ByteBuf, String>() {
            @Override
            public String decode(final ByteBuf buffer) {
                return Utf8String.read(buffer, maxLength);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final String value) {
                Utf8String.write(buffer, value, maxLength);
            }
        };
    }
    
    default StreamCodec<ByteBuf, Optional<Tag>> optionalTagCodec(final Supplier<NbtAccounter> accounter) {
        return new StreamCodec<ByteBuf, Optional<Tag>>() {
            @Override
            public Optional<Tag> decode(final ByteBuf buffer) {
                return Optional.ofNullable(FriendlyByteBuf.readNbt(buffer, accounter.get()));
            }
            
            @Override
            public void encode(final ByteBuf buffer, final Optional<Tag> value) {
                FriendlyByteBuf.writeNbt(buffer, value.orElse(null));
            }
        };
    }
    
    default StreamCodec<ByteBuf, Tag> tagCodec(final Supplier<NbtAccounter> accounter) {
        return new StreamCodec<ByteBuf, Tag>() {
            @Override
            public Tag decode(final ByteBuf buffer) {
                final Tag nbt = FriendlyByteBuf.readNbt(buffer, accounter.get());
                if (nbt == null) {
                    throw new DecoderException("Expected non-null compound tag");
                }
                return nbt;
            }
            
            @Override
            public void encode(final ByteBuf buffer, final Tag value) {
                if (value == EndTag.INSTANCE) {
                    throw new EncoderException("Expected non-null compound tag");
                }
                FriendlyByteBuf.writeNbt(buffer, value);
            }
        };
    }
    
    default StreamCodec<ByteBuf, CompoundTag> compoundTagCodec(final Supplier<NbtAccounter> accounterSupplier) {
        return tagCodec(accounterSupplier).map(tag -> {
            if (tag instanceof final CompoundTag compoundTag) {
                return compoundTag;
            }
            else {
                throw new DecoderException("Not a compound tag: " + String.valueOf(tag));
            }
        }, tag -> tag);
    }
    
    default <T> StreamCodec<ByteBuf, T> fromCodecTrusted(final Codec<T> codec) {
        return fromCodec(codec, NbtAccounter::unlimitedHeap);
    }
    
    default <T> StreamCodec<ByteBuf, T> fromCodec(final Codec<T> codec) {
        return fromCodec(codec, NbtAccounter::defaultQuota);
    }
    
    default <T, B extends ByteBuf, V> StreamCodec.CodecOperation<B, T, V> fromCodec(final DynamicOps<T> ops, final Codec<V> codec) {
        return codec1 -> new StreamCodec<B, V>() {
            final /* synthetic */ StreamCodec val$codec1;
            final /* synthetic */ Codec val$codec;
            final /* synthetic */ DynamicOps val$ops;
            
            @Override
            public V decode(final B buffer) {
                final T object = (T)this.val$codec1.decode(buffer);
                return (V)this.val$codec.parse(this.val$ops, object).getOrThrow(string -> new DecoderException("Failed to decode: " + string + " " + String.valueOf(object)));
            }
            
            @Override
            public void encode(final B buffer, final V value) {
                final T orThrow = (T)this.val$codec.encodeStart(this.val$ops, value).getOrThrow(string -> new EncoderException("Failed to encode: " + string + " " + String.valueOf(value)));
                this.val$codec1.encode(buffer, orThrow);
            }
        };
    }
    
    default <T> StreamCodec<ByteBuf, T> fromCodec(final Codec<T> codec, final Supplier<NbtAccounter> accounterSupplier) {
        return tagCodec(accounterSupplier).apply((StreamCodec.CodecOperation<ByteBuf, Tag, T>)fromCodec((DynamicOps<Tag>)NbtOps.INSTANCE, (Codec<O>)codec));
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistriesTrusted(final Codec<T> codec) {
        return fromCodecWithRegistries(codec, NbtAccounter::unlimitedHeap);
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(final Codec<T> codec) {
        return fromCodecWithRegistries(codec, NbtAccounter::defaultQuota);
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(final Codec<T> codec, final Supplier<NbtAccounter> accounterSupplier) {
        final StreamCodec<ByteBuf, Tag> streamCodec = tagCodec(accounterSupplier);
        return new StreamCodec<RegistryFriendlyByteBuf, T>() {
            @Override
            public T decode(final RegistryFriendlyByteBuf buffer) {
                final Tag tag = (Tag)streamCodec.decode(buffer);
                final RegistryOps<Tag> registryOps = buffer.registryAccess().createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
                return (T)codec.parse(registryOps, tag).getOrThrow(string -> new DecoderException("Failed to decode: " + string + " " + String.valueOf(tag)));
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final T value) {
                final RegistryOps<Tag> registryOps = buffer.registryAccess().createSerializationContext((DynamicOps<Tag>)NbtOps.INSTANCE);
                final Tag tag = (Tag)codec.encodeStart(registryOps, value).getOrThrow(string -> new EncoderException("Failed to encode: " + string + " " + String.valueOf(value)));
                streamCodec.encode(buffer, tag);
            }
        };
    }
    
    default <B extends FriendlyByteBuf, V> StreamCodec<B, V> trackDepth(final StreamCodec<B, V> codec) {
        return new StreamCodec<B, V>() {
            @Override
            public V decode(final B buffer) {
                buffer.trackCodecDepth = true;
                try {
                    return (V)codec.decode(buffer);
                }
                finally {
                    buffer.trackCodecDepth = false;
                    buffer.codecDepth = 0;
                }
            }
            
            @Override
            public void encode(final B buffer, final V value) {
                codec.encode(buffer, value);
            }
        };
    }
    
    default <B extends FriendlyByteBuf, V> StreamCodec<B, V> increaseDepth(final StreamCodec<B, V> codec) {
        return new StreamCodec<B, V>() {
            @Override
            public V decode(final B buffer) {
                if (!buffer.trackCodecDepth) {
                    return (V)codec.decode(buffer);
                }
                if (++buffer.codecDepth > 64) {
                    throw new DecoderException("Too deep");
                }
                return (V)codec.decode(buffer);
            }
            
            @Override
            public void encode(final B buffer, final V value) {
                codec.encode(buffer, value);
            }
        };
    }
    
    default <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(final StreamCodec<? super B, V> codec) {
        return new StreamCodec<B, Optional<V>>() {
            @Override
            public Optional<V> decode(final B buffer) {
                return buffer.readBoolean() ? Optional.of(codec.decode(buffer)) : Optional.empty();
            }
            
            @Override
            public void encode(final B buffer, final Optional<V> value) {
                if (value.isPresent()) {
                    buffer.writeBoolean(true);
                    codec.encode(buffer, value.get());
                }
                else {
                    buffer.writeBoolean(false);
                }
            }
        };
    }
    
    default int readCount(final ByteBuf buffer, final int maxSize) {
        final int i = VarInt.read(buffer);
        if (i > maxSize) {
            throw new DecoderException(i + " elements exceeded max size of: " + maxSize);
        }
        return i;
    }
    
    default void writeCount(final ByteBuf buffer, final int count, final int maxSize) {
        if (count > maxSize) {
            throw new EncoderException(count + " elements exceeded max size of: " + maxSize);
        }
        VarInt.write(buffer, count);
    }
    
    default <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(final IntFunction<C> factory, final StreamCodec<? super B, V> codec) {
        return collection(factory, codec, Integer.MAX_VALUE);
    }
    
    default <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(final IntFunction<C> factory, final StreamCodec<? super B, V> codec, final int maxSize) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(final B buffer) {
                final int count = ByteBufCodecs.readCount(buffer, maxSize);
                final C collection = factory.apply(Math.min(count, 65536));
                for (int i = 0; i < count; ++i) {
                    collection.add((V)codec.decode(buffer));
                }
                return collection;
            }
            
            @Override
            public void encode(final B buffer, final C value) {
                ByteBufCodecs.writeCount(buffer, value.size(), maxSize);
                for (final V object : value) {
                    codec.encode(buffer, object);
                }
            }
        };
    }
    
    default <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(final IntFunction<C> factory) {
        return codec -> collection((IntFunction<Collection>)factory, (StreamCodec<? super Object, Object>)codec);
    }
    
    default <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return codec -> collection(ArrayList::new, (StreamCodec<? super Object, Object>)codec);
    }
    
    default <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(final int maxSize) {
        return codec -> collection(ArrayList::new, (StreamCodec<? super Object, Object>)codec, maxSize);
    }
    
    default <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(final IntFunction<? extends M> factory, final StreamCodec<? super B, K> keyCodec, final StreamCodec<? super B, V> valueCodec) {
        return map(factory, keyCodec, valueCodec, Integer.MAX_VALUE);
    }
    
    default <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(final IntFunction<? extends M> factory, final StreamCodec<? super B, K> keyCodec, final StreamCodec<? super B, V> valueCodec, final int maxSize) {
        return new StreamCodec<B, M>() {
            @Override
            public void encode(final B buffer, final M value) {
                ByteBufCodecs.writeCount(buffer, value.size(), maxSize);
                value.forEach((object, object1) -> {
                    final Object val$keyCodec = keyCodec;
                    final Object val$valueCodec = valueCodec;
                    keyCodec.encode(buffer, object);
                    valueCodec.encode(buffer, object1);
                });
            }
            
            @Override
            public M decode(final B buffer) {
                final int count = ByteBufCodecs.readCount(buffer, maxSize);
                final M map = factory.apply(Math.min(count, 65536));
                for (int i = 0; i < count; ++i) {
                    final K object = (K)keyCodec.decode(buffer);
                    final V object2 = (V)valueCodec.decode(buffer);
                    map.put(object, object2);
                }
                return map;
            }
        };
    }
    
    default <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(final StreamCodec<? super B, L> leftCodec, final StreamCodec<? super B, R> rightCodec) {
        return new StreamCodec<B, Either<L, R>>() {
            @Override
            public Either<L, R> decode(final B buffer) {
                return buffer.readBoolean() ? Either.left(leftCodec.decode(buffer)) : Either.right(rightCodec.decode(buffer));
            }
            
            @Override
            public void encode(final B buffer, final Either<L, R> value) {
                value.ifLeft(object -> {
                    final Object val$leftCodec = leftCodec;
                    buffer.writeBoolean(true);
                    leftCodec.encode(buffer, object);
                }).ifRight(object -> {
                    final Object val$rightCodec = rightCodec;
                    buffer.writeBoolean(false);
                    rightCodec.encode(buffer, object);
                });
            }
        };
    }
    
    default <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, V> lengthPrefixed(final int maxLength, final BiFunction<B, ByteBuf, B> function) {
        return codec -> new StreamCodec<B, V>() {
            final /* synthetic */ int val$maxLength;
            final /* synthetic */ BiFunction val$function;
            final /* synthetic */ StreamCodec val$codec;
            
            @Override
            public V decode(final B buffer) {
                final int i = VarInt.read(buffer);
                if (i > this.val$maxLength) {
                    throw new DecoderException("Buffer size " + i + " is larger than allowed limit of " + this.val$maxLength);
                }
                final int i2 = buffer.readerIndex();
                final B byteBuf = this.val$function.apply(buffer, buffer.slice(i2, i));
                buffer.readerIndex(i2 + i);
                return (V)this.val$codec.decode(byteBuf);
            }
            
            @Override
            public void encode(final B buffer, final V value) {
                final B byteBuf = this.val$function.apply(buffer, buffer.alloc().buffer());
                try {
                    this.val$codec.encode(byteBuf, value);
                    final int i = byteBuf.readableBytes();
                    if (i > this.val$maxLength) {
                        throw new EncoderException("Buffer size " + i + " is  larger than allowed limit of " + this.val$maxLength);
                    }
                    VarInt.write(buffer, i);
                    buffer.writeBytes(byteBuf);
                }
                finally {
                    byteBuf.release();
                }
            }
        };
    }
    
    default <V> StreamCodec.CodecOperation<ByteBuf, V, V> lengthPrefixed(final int length) {
        return lengthPrefixed(length, (byteBuf, byteBuf1) -> byteBuf1);
    }
    
    default <V> StreamCodec.CodecOperation<RegistryFriendlyByteBuf, V, V> registryFriendlyLengthPrefixed(final int length) {
        return lengthPrefixed(length, (registryFriendlyByteBuf, byteBuf) -> new RegistryFriendlyByteBuf(byteBuf, registryFriendlyByteBuf.registryAccess()));
    }
    
    default <T> StreamCodec<ByteBuf, T> idMapper(final IntFunction<T> idLookup, final ToIntFunction<T> idGetter) {
        return new StreamCodec<ByteBuf, T>() {
            @Override
            public T decode(final ByteBuf buffer) {
                final int i = VarInt.read(buffer);
                return idLookup.apply(i);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final T value) {
                final int i = idGetter.applyAsInt(value);
                VarInt.write(buffer, i);
            }
        };
    }
    
    default <T> StreamCodec<ByteBuf, T> idMapper(final IdMap<T> idMap) {
        Objects.requireNonNull(idMap);
        final IntFunction<T> idLookup = idMap::byIdOrThrow;
        Objects.requireNonNull(idMap);
        return idMapper(idLookup, idMap::getIdOrThrow);
    }
    
    default <T, R> StreamCodec<RegistryFriendlyByteBuf, R> registry(final ResourceKey<? extends Registry<T>> registryKey, final Function<Registry<T>, IdMap<R>> idGetter) {
        return new StreamCodec<RegistryFriendlyByteBuf, R>() {
            private IdMap<R> getRegistryOrThrow(final RegistryFriendlyByteBuf buffer) {
                return idGetter.apply(buffer.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)registryKey));
            }
            
            @Override
            public R decode(final RegistryFriendlyByteBuf buffer) {
                final int i = VarInt.read(buffer);
                return this.getRegistryOrThrow(buffer).byIdOrThrow(i);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final R value) {
                final int idOrThrow = this.getRegistryOrThrow(buffer).getIdOrThrow(value);
                VarInt.write(buffer, idOrThrow);
            }
        };
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(final ResourceKey<? extends Registry<T>> registryKey) {
        return registry((ResourceKey<? extends Registry<Object>>)registryKey, registry -> registry);
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(final ResourceKey<? extends Registry<T>> registryKey) {
        return registry((ResourceKey<? extends Registry<Object>>)registryKey, Registry::asHolderIdMap);
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holder(final ResourceKey<? extends Registry<T>> registryKey, final StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return new StreamCodec<RegistryFriendlyByteBuf, Holder<T>>() {
            private static final int DIRECT_HOLDER_ID = 0;
            
            private IdMap<Holder<T>> getRegistryOrThrow(final RegistryFriendlyByteBuf buffer) {
                return buffer.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends T>>)registryKey).asHolderIdMap();
            }
            
            @Override
            public Holder<T> decode(final RegistryFriendlyByteBuf buffer) {
                final int i = VarInt.read(buffer);
                return (i == 0) ? Holder.direct(codec.decode(buffer)) : this.getRegistryOrThrow(buffer).byIdOrThrow(i - 1);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final Holder<T> value) {
                switch (value.kind()) {
                    case REFERENCE: {
                        final int idOrThrow = this.getRegistryOrThrow(buffer).getIdOrThrow(value);
                        VarInt.write(buffer, idOrThrow + 1);
                        break;
                    }
                    case DIRECT: {
                        VarInt.write(buffer, 0);
                        codec.encode(buffer, value.value());
                        break;
                    }
                }
            }
        };
    }
    
    default <T> StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>> holderSet(final ResourceKey<? extends Registry<T>> registryKey) {
        return new StreamCodec<RegistryFriendlyByteBuf, HolderSet<T>>() {
            private static final int NAMED_SET = -1;
            private final StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderCodec = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)registryKey);
            
            @Override
            public HolderSet<T> decode(final RegistryFriendlyByteBuf buffer) {
                final int i = VarInt.read(buffer) - 1;
                if (i == -1) {
                    final Registry<T> registry = buffer.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends T>>)registryKey);
                    return registry.get(TagKey.create((ResourceKey<? extends Registry<T>>)registryKey, (Identifier)Identifier.STREAM_CODEC.decode(buffer))).orElseThrow();
                }
                final List<Holder<T>> list = new ArrayList<Holder<T>>(Math.min(i, 65536));
                for (int i2 = 0; i2 < i; ++i2) {
                    list.add(this.holderCodec.decode(buffer));
                }
                return (HolderSet<T>)HolderSet.direct((List<? extends Holder<Object>>)list);
            }
            
            @Override
            public void encode(final RegistryFriendlyByteBuf buffer, final HolderSet<T> value) {
                final Optional<TagKey<T>> optional = value.unwrapKey();
                if (optional.isPresent()) {
                    VarInt.write(buffer, 0);
                    Identifier.STREAM_CODEC.encode(buffer, optional.get().location());
                }
                else {
                    VarInt.write(buffer, value.size() + 1);
                    for (final Holder<T> holder : value) {
                        this.holderCodec.encode(buffer, holder);
                    }
                }
            }
        };
    }
    
    default StreamCodec<ByteBuf, JsonElement> lenientJson(final int maxLength) {
        return new StreamCodec<ByteBuf, JsonElement>() {
            private static final Gson GSON;
            
            @Override
            public JsonElement decode(final ByteBuf buffer) {
                final String string = Utf8String.read(buffer, maxLength);
                try {
                    return LenientJsonParser.parse(string);
                }
                catch (final JsonSyntaxException var4) {
                    throw new DecoderException("Failed to parse JSON", var4);
                }
            }
            
            @Override
            public void encode(final ByteBuf buffer, final JsonElement value) {
                if (UniverseConfig.disableChatReporting && this.isServerStatusElement(value)) {
                    final JsonObject object = value.getAsJsonObject();
                    object.addProperty("preventsChatReports", true);
                    final String string = ByteBufCodecs$36.GSON.toJson(object);
                    Utf8String.write(buffer, string, 32767);
                    return;
                }
                final String string2 = ByteBufCodecs$36.GSON.toJson(value);
                Utf8String.write(buffer, string2, maxLength);
            }
            
            private boolean isServerStatusElement(final JsonElement element) {
                if (!element.isJsonObject()) {
                    return false;
                }
                final JsonObject object = element.getAsJsonObject();
                if (!object.has("version") || !object.get("version").isJsonObject()) {
                    return false;
                }
                final JsonObject version = object.get("version").getAsJsonObject();
                return version.has("name") && version.has("protocol");
            }
            
            static {
                GSON = new GsonBuilder().disableHtmlEscaping().create();
            }
        };
    }
}
