// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.util.ReferenceCounted;
import io.netty.util.ByteProcessor;
import java.nio.channels.ScatteringByteChannel;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.channels.FileChannel;
import java.nio.channels.GatheringByteChannel;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import io.netty.buffer.ByteBufAllocator;
import java.util.Arrays;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.CryptException;
import net.minecraft.util.Crypt;
import java.security.PublicKey;
import java.time.Instant;
import net.minecraft.resources.Identifier;
import java.io.IOException;
import java.io.DataInput;
import io.netty.buffer.ByteBufInputStream;
import net.minecraft.nbt.CompoundTag;
import java.io.DataOutput;
import net.minecraft.nbt.NbtIo;
import io.netty.buffer.ByteBufOutputStream;
import net.minecraft.nbt.EndTag;
import java.util.UUID;
import java.util.function.ToIntFunction;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionfc;
import org.joml.Quaternionf;
import org.joml.Vector3fc;
import org.joml.Vector3f;
import net.minecraft.world.level.Level;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.function.Consumer;
import com.google.common.collect.Maps;
import java.util.Map;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Iterator;
import net.minecraft.network.codec.StreamEncoder;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import java.util.function.IntFunction;
import com.mojang.serialization.DataResult;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.util.LenientJsonParser;
import io.netty.handler.codec.EncoderException;
import io.netty.handler.codec.DecoderException;
import net.minecraft.nbt.NbtAccounter;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import com.google.gson.Gson;
import java.util.Locale;
import io.netty.buffer.ByteBuf;

public class FriendlyByteBuf extends ByteBuf
{
    private final ByteBuf source;
    public final Locale adventure$locale;
    public static final short MAX_STRING_LENGTH = Short.MAX_VALUE;
    public static final int MAX_COMPONENT_STRING_LENGTH = 262144;
    private static final int PUBLIC_KEY_SIZE = 256;
    private static final int MAX_PUBLIC_KEY_HEADER_SIZE = 256;
    private static final int MAX_PUBLIC_KEY_LENGTH = 512;
    private static final Gson GSON;
    public boolean trackCodecDepth;
    public byte codecDepth;
    
    public FriendlyByteBuf(final ByteBuf source) {
        this.adventure$locale = PacketEncoder.ADVENTURE_LOCALE.get();
        this.source = source;
    }
    
    @Deprecated
    public <T> T readWithCodecTrusted(final DynamicOps<Tag> ops, final Codec<T> codec) {
        return this.readWithCodec(ops, codec, NbtAccounter.unlimitedHeap());
    }
    
    @Deprecated
    public <T> T readWithCodec(final DynamicOps<Tag> ops, final Codec<T> codec, final NbtAccounter nbtAccounter) {
        final Tag nbt = this.readNbt(nbtAccounter);
        return codec.parse(ops, nbt).getOrThrow(exception -> new DecoderException("Failed to decode: " + exception + " " + String.valueOf(nbt)));
    }
    
    @Deprecated
    public <T> FriendlyByteBuf writeWithCodec(final DynamicOps<Tag> ops, final Codec<T> codec, final T value) {
        final Tag tag = codec.encodeStart(ops, value).getOrThrow(exception -> new EncoderException("Failed to encode: " + exception + " " + String.valueOf(value)));
        this.writeNbt(tag);
        return this;
    }
    
    public <T> T readLenientJsonWithCodec(final Codec<T> codec) {
        final JsonElement jsonElement = LenientJsonParser.parse(this.readUtf());
        final DataResult<T> dataResult = codec.parse(JsonOps.INSTANCE, jsonElement);
        return dataResult.getOrThrow(string -> new DecoderException("Failed to decode JSON: " + string));
    }
    
    public <T> void writeJsonWithCodec(final Codec<T> codec, final T value) {
        this.writeJsonWithCodec(codec, value, 32767);
    }
    
    public <T> void writeJsonWithCodec(final Codec<T> codec, final T value, final int maxLength) {
        final DataResult<JsonElement> dataResult = codec.encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, value);
        this.writeUtf(FriendlyByteBuf.GSON.toJson(dataResult.getOrThrow(exception -> new EncoderException("Failed to encode: " + exception + " " + String.valueOf(value)))), maxLength);
    }
    
    public static <T> IntFunction<T> limitValue(final IntFunction<T> function, final int limit) {
        return (IntFunction<T>)(value -> {
            if (value > limit) {
                throw new DecoderException("Value " + value + " is larger than limit " + limit);
            }
            else {
                return function.apply(value);
            }
        });
    }
    
    public <T, C extends Collection<T>> C readCollection(final IntFunction<C> collectionFactory, final StreamDecoder<? super FriendlyByteBuf, T> elementReader) {
        final int varInt = this.readVarInt();
        final C collection = collectionFactory.apply(varInt);
        for (int i = 0; i < varInt; ++i) {
            collection.add(elementReader.decode(this));
        }
        return collection;
    }
    
    public <T> void writeCollection(final Collection<T> collection, final StreamEncoder<? super FriendlyByteBuf, T> elementWriter) {
        this.writeVarInt(collection.size());
        for (final T object : collection) {
            elementWriter.encode(this, object);
        }
    }
    
    public <T> List<T> readList(final StreamDecoder<? super FriendlyByteBuf, T> elementReader) {
        return this.readCollection(Lists::newArrayListWithCapacity, elementReader);
    }
    
    public IntList readIntIdList() {
        final int varInt = this.readVarInt();
        final IntList list = new IntArrayList();
        for (int i = 0; i < varInt; ++i) {
            list.add(this.readVarInt());
        }
        return list;
    }
    
    public void writeIntIdList(final IntList itIdList) {
        this.writeVarInt(itIdList.size());
        itIdList.forEach(this::writeVarInt);
    }
    
    public <K, V, M extends Map<K, V>> M readMap(final IntFunction<M> mapFactory, final StreamDecoder<? super FriendlyByteBuf, K> keyReader, final StreamDecoder<? super FriendlyByteBuf, V> valueReader) {
        final int varInt = this.readVarInt();
        final M map = mapFactory.apply(varInt);
        for (int i = 0; i < varInt; ++i) {
            final K object = keyReader.decode(this);
            final V object2 = valueReader.decode(this);
            map.put(object, object2);
        }
        return map;
    }
    
    public <K, V> Map<K, V> readMap(final StreamDecoder<? super FriendlyByteBuf, K> keyReader, final StreamDecoder<? super FriendlyByteBuf, V> valueReader) {
        return this.readMap(Maps::newHashMapWithExpectedSize, keyReader, valueReader);
    }
    
    public <K, V> void writeMap(final Map<K, V> map, final StreamEncoder<? super FriendlyByteBuf, K> keyWriter, final StreamEncoder<? super FriendlyByteBuf, V> valueWriter) {
        this.writeVarInt(map.size());
        map.forEach((key, value) -> {
            keyWriter.encode(this, key);
            valueWriter.encode(this, value);
        });
    }
    
    public void readWithCount(final Consumer<FriendlyByteBuf> reader) {
        for (int varInt = this.readVarInt(), i = 0; i < varInt; ++i) {
            reader.accept(this);
        }
    }
    
    public <E extends Enum<E>> void writeEnumSet(final EnumSet<E> enumSet, final Class<E> enumClass) {
        final E[] enums = enumClass.getEnumConstants();
        final BitSet bitSet = new BitSet(enums.length);
        for (int i = 0; i < enums.length; ++i) {
            bitSet.set(i, enumSet.contains(enums[i]));
        }
        this.writeFixedBitSet(bitSet, enums.length);
    }
    
    public <E extends Enum<E>> EnumSet<E> readEnumSet(final Class<E> enumClass) {
        final E[] enums = enumClass.getEnumConstants();
        final BitSet fixedBitSet = this.readFixedBitSet(enums.length);
        final EnumSet<E> set = EnumSet.noneOf(enumClass);
        for (int i = 0; i < enums.length; ++i) {
            if (fixedBitSet.get(i)) {
                set.add(enums[i]);
            }
        }
        return set;
    }
    
    public <T> void writeOptional(final Optional<T> optional, final StreamEncoder<? super FriendlyByteBuf, T> writer) {
        if (optional.isPresent()) {
            this.writeBoolean(true);
            writer.encode(this, optional.get());
        }
        else {
            this.writeBoolean(false);
        }
    }
    
    public <T> Optional<T> readOptional(final StreamDecoder<? super FriendlyByteBuf, T> reader) {
        return this.readBoolean() ? Optional.of(reader.decode(this)) : Optional.empty();
    }
    
    public <L, R> void writeEither(final Either<L, R> either, final StreamEncoder<? super FriendlyByteBuf, L> leftWriter, final StreamEncoder<? super FriendlyByteBuf, R> rightWriter) {
        either.ifLeft(value -> {
            this.writeBoolean(true);
            leftWriter.encode(this, value);
        }).ifRight(value -> {
            this.writeBoolean(false);
            rightWriter.encode(this, value);
        });
    }
    
    public <L, R> Either<L, R> readEither(final StreamDecoder<? super FriendlyByteBuf, L> leftReader, final StreamDecoder<? super FriendlyByteBuf, R> rightReader) {
        return this.readBoolean() ? Either.left(leftReader.decode(this)) : Either.right(rightReader.decode(this));
    }
    
    public <T> T readNullable(final StreamDecoder<? super FriendlyByteBuf, T> reader) {
        return readNullable(this, reader);
    }
    
    public static <T, B extends ByteBuf> T readNullable(final B buffer, final StreamDecoder<? super B, T> reader) {
        return buffer.readBoolean() ? reader.decode(buffer) : null;
    }
    
    public <T> void writeNullable(final T value, final StreamEncoder<? super FriendlyByteBuf, T> writer) {
        writeNullable(this, value, writer);
    }
    
    public static <T, B extends ByteBuf> void writeNullable(final B buffer, final T value, final StreamEncoder<? super B, T> writer) {
        if (value != null) {
            buffer.writeBoolean(true);
            writer.encode(buffer, value);
        }
        else {
            buffer.writeBoolean(false);
        }
    }
    
    public byte[] readByteArray() {
        return readByteArray(this);
    }
    
    public static byte[] readByteArray(final ByteBuf buffer) {
        return readByteArray(buffer, buffer.readableBytes());
    }
    
    public FriendlyByteBuf writeByteArray(final byte[] array) {
        writeByteArray(this, array);
        return this;
    }
    
    public static void writeByteArray(final ByteBuf buffer, final byte[] array) {
        VarInt.write(buffer, array.length);
        buffer.writeBytes(array);
    }
    
    public byte[] readByteArray(final int maxLength) {
        return readByteArray(this, maxLength);
    }
    
    public static byte[] readByteArray(final ByteBuf buffer, final int maxSize) {
        final int i = VarInt.read(buffer);
        if (i > maxSize) {
            throw new DecoderException("ByteArray with size " + i + " is bigger than allowed " + maxSize);
        }
        final byte[] bytes = new byte[i];
        buffer.readBytes(bytes);
        return bytes;
    }
    
    public FriendlyByteBuf writeVarIntArray(final int[] array) {
        this.writeVarInt(array.length);
        for (final int i : array) {
            this.writeVarInt(i);
        }
        return this;
    }
    
    public int[] readVarIntArray() {
        return this.readVarIntArray(this.readableBytes());
    }
    
    public int[] readVarIntArray(final int maxLength) {
        final int varInt = this.readVarInt();
        if (varInt > maxLength) {
            throw new DecoderException("VarIntArray with size " + varInt + " is bigger than allowed " + maxLength);
        }
        final int[] ints = new int[varInt];
        for (int i = 0; i < ints.length; ++i) {
            ints[i] = this.readVarInt();
        }
        return ints;
    }
    
    public FriendlyByteBuf writeLongArray(final long[] array) {
        writeLongArray(this, array);
        return this;
    }
    
    public static void writeLongArray(final ByteBuf buffer, final long[] array) {
        VarInt.write(buffer, array.length);
        writeFixedSizeLongArray(buffer, array);
    }
    
    public FriendlyByteBuf writeFixedSizeLongArray(final long[] array) {
        writeFixedSizeLongArray(this, array);
        return this;
    }
    
    public static void writeFixedSizeLongArray(final ByteBuf buffer, final long[] array) {
        for (final long l : array) {
            buffer.writeLong(l);
        }
    }
    
    public long[] readLongArray() {
        return readLongArray(this);
    }
    
    public long[] readFixedSizeLongArray(final long[] output) {
        return readFixedSizeLongArray(this, output);
    }
    
    public static long[] readLongArray(final ByteBuf buffer) {
        final int i = VarInt.read(buffer);
        final int i2 = buffer.readableBytes() / 8;
        if (i > i2) {
            throw new DecoderException("LongArray with size " + i + " is bigger than allowed " + i2);
        }
        return readFixedSizeLongArray(buffer, new long[i]);
    }
    
    public static long[] readFixedSizeLongArray(final ByteBuf buffer, final long[] output) {
        for (int i = 0; i < output.length; ++i) {
            output[i] = buffer.readLong();
        }
        return output;
    }
    
    public BlockPos readBlockPos() {
        return readBlockPos(this);
    }
    
    public static BlockPos readBlockPos(final ByteBuf buffer) {
        return BlockPos.of(buffer.readLong());
    }
    
    public FriendlyByteBuf writeBlockPos(final BlockPos pos) {
        writeBlockPos(this, pos);
        return this;
    }
    
    public static void writeBlockPos(final ByteBuf buffer, final BlockPos pos) {
        buffer.writeLong(pos.asLong());
    }
    
    public ChunkPos readChunkPos() {
        return new ChunkPos(this.readLong());
    }
    
    public FriendlyByteBuf writeChunkPos(final ChunkPos chunkPos) {
        this.writeLong(chunkPos.toLong());
        return this;
    }
    
    public static ChunkPos readChunkPos(final ByteBuf buffer) {
        return new ChunkPos(buffer.readLong());
    }
    
    public static void writeChunkPos(final ByteBuf buffer, final ChunkPos chunkPos) {
        buffer.writeLong(chunkPos.toLong());
    }
    
    public GlobalPos readGlobalPos() {
        final ResourceKey<Level> resourceKey = this.readResourceKey((ResourceKey<? extends Registry<Level>>)Registries.DIMENSION);
        final BlockPos blockPos = this.readBlockPos();
        return GlobalPos.of(resourceKey, blockPos);
    }
    
    public void writeGlobalPos(final GlobalPos pos) {
        this.writeResourceKey(pos.dimension());
        this.writeBlockPos(pos.pos());
    }
    
    public Vector3f readVector3f() {
        return readVector3f(this);
    }
    
    public static Vector3f readVector3f(final ByteBuf buffer) {
        return new Vector3f(buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }
    
    public void writeVector3f(final Vector3f vector3f) {
        writeVector3f(this, vector3f);
    }
    
    public static void writeVector3f(final ByteBuf buffer, final Vector3fc vector3f) {
        buffer.writeFloat(vector3f.x());
        buffer.writeFloat(vector3f.y());
        buffer.writeFloat(vector3f.z());
    }
    
    public Quaternionf readQuaternion() {
        return readQuaternion(this);
    }
    
    public static Quaternionf readQuaternion(final ByteBuf buffer) {
        return new Quaternionf(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
    }
    
    public void writeQuaternion(final Quaternionf quaternion) {
        writeQuaternion(this, quaternion);
    }
    
    public static void writeQuaternion(final ByteBuf buffer, final Quaternionfc quaternion) {
        buffer.writeFloat(quaternion.x());
        buffer.writeFloat(quaternion.y());
        buffer.writeFloat(quaternion.z());
        buffer.writeFloat(quaternion.w());
    }
    
    public static Vec3 readVec3(final ByteBuf buffer) {
        return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
    }
    
    public Vec3 readVec3() {
        return readVec3(this);
    }
    
    public static void writeVec3(final ByteBuf buffer, final Vec3 vec3) {
        buffer.writeDouble(vec3.x());
        buffer.writeDouble(vec3.y());
        buffer.writeDouble(vec3.z());
    }
    
    public void writeVec3(final Vec3 vec3) {
        writeVec3(this, vec3);
    }
    
    public Vec3 readLpVec3() {
        return LpVec3.read(this);
    }
    
    public void writeLpVec3(final Vec3 vec3) {
        LpVec3.write(this, vec3);
    }
    
    public <T extends Enum<T>> T readEnum(final Class<T> enumClass) {
        return enumClass.getEnumConstants()[this.readVarInt()];
    }
    
    public FriendlyByteBuf writeEnum(final Enum<?> value) {
        return this.writeVarInt(value.ordinal());
    }
    
    public <T> T readById(final IntFunction<T> idLookup) {
        final int varInt = this.readVarInt();
        return idLookup.apply(varInt);
    }
    
    public <T> FriendlyByteBuf writeById(final ToIntFunction<T> idGetter, final T value) {
        final int i = idGetter.applyAsInt(value);
        return this.writeVarInt(i);
    }
    
    public int readVarInt() {
        return VarInt.read(this.source);
    }
    
    public long readVarLong() {
        return VarLong.read(this.source);
    }
    
    public FriendlyByteBuf writeUUID(final UUID uuid) {
        writeUUID(this, uuid);
        return this;
    }
    
    public static void writeUUID(final ByteBuf buffer, final UUID id) {
        buffer.writeLong(id.getMostSignificantBits());
        buffer.writeLong(id.getLeastSignificantBits());
    }
    
    public UUID readUUID() {
        return readUUID(this);
    }
    
    public static UUID readUUID(final ByteBuf buffer) {
        return new UUID(buffer.readLong(), buffer.readLong());
    }
    
    public FriendlyByteBuf writeVarInt(final int input) {
        VarInt.write(this.source, input);
        return this;
    }
    
    public FriendlyByteBuf writeVarLong(final long value) {
        VarLong.write(this.source, value);
        return this;
    }
    
    public FriendlyByteBuf writeNbt(final Tag tag) {
        writeNbt(this, tag);
        return this;
    }
    
    public static void writeNbt(final ByteBuf buffer, Tag tag) {
        if (tag == null) {
            tag = EndTag.INSTANCE;
        }
        try {
            NbtIo.writeAnyTag(tag, (DataOutput)new ByteBufOutputStream(buffer));
        }
        catch (final Exception var3) {
            throw new EncoderException(var3);
        }
    }
    
    public CompoundTag readNbt() {
        return readNbt(this);
    }
    
    public static CompoundTag readNbt(final ByteBuf buffer) {
        final Tag nbt = readNbt(buffer, NbtAccounter.defaultQuota());
        if (nbt != null && !(nbt instanceof CompoundTag)) {
            throw new DecoderException("Not a compound tag: " + String.valueOf(nbt));
        }
        return (CompoundTag)nbt;
    }
    
    public static Tag readNbt(final ByteBuf buffer, final NbtAccounter nbtAccounter) {
        try {
            final Tag anyTag = NbtIo.readAnyTag(new ByteBufInputStream(buffer), nbtAccounter);
            return (anyTag.getId() == 0) ? null : anyTag;
        }
        catch (final IOException var3) {
            throw new EncoderException(var3);
        }
    }
    
    public Tag readNbt(final NbtAccounter nbtAccounter) {
        return readNbt(this, nbtAccounter);
    }
    
    public String readUtf() {
        return this.readUtf(32767);
    }
    
    public String readUtf(final int maxLength) {
        return Utf8String.read(this.source, maxLength);
    }
    
    public FriendlyByteBuf writeUtf(final String string) {
        return this.writeUtf(string, 32767);
    }
    
    public FriendlyByteBuf writeUtf(final String string, final int maxLength) {
        Utf8String.write(this.source, string, maxLength);
        return this;
    }
    
    public Identifier readIdentifier() {
        return Identifier.parse(this.readUtf(32767));
    }
    
    public FriendlyByteBuf writeIdentifier(final Identifier id) {
        this.writeUtf(id.toString());
        return this;
    }
    
    public <T> ResourceKey<T> readResourceKey(final ResourceKey<? extends Registry<T>> registryKey) {
        final Identifier identifier = this.readIdentifier();
        return ResourceKey.create(registryKey, identifier);
    }
    
    public void writeResourceKey(final ResourceKey<?> resourceKey) {
        this.writeIdentifier(resourceKey.identifier());
    }
    
    public <T> ResourceKey<? extends Registry<T>> readRegistryKey() {
        final Identifier identifier = this.readIdentifier();
        return (ResourceKey<? extends Registry<T>>)ResourceKey.createRegistryKey(identifier);
    }
    
    public Instant readInstant() {
        return Instant.ofEpochMilli(this.readLong());
    }
    
    public void writeInstant(final Instant instant) {
        this.writeLong(instant.toEpochMilli());
    }
    
    public PublicKey readPublicKey() {
        try {
            return Crypt.byteToPublicKey(this.readByteArray(512));
        }
        catch (final CryptException var2) {
            throw new DecoderException("Malformed public key bytes", var2);
        }
    }
    
    public FriendlyByteBuf writePublicKey(final PublicKey publicKey) {
        this.writeByteArray(publicKey.getEncoded());
        return this;
    }
    
    public BlockHitResult readBlockHitResult() {
        final BlockPos blockPos = this.readBlockPos();
        final Direction direction = this.readEnum(Direction.class);
        final float _float = this.readFloat();
        final float _float2 = this.readFloat();
        final float _float3 = this.readFloat();
        final boolean _boolean = this.readBoolean();
        final boolean _boolean2 = this.readBoolean();
        return new BlockHitResult(new Vec3(blockPos.getX() + (double)_float, blockPos.getY() + (double)_float2, blockPos.getZ() + (double)_float3), direction, blockPos, _boolean, _boolean2);
    }
    
    public void writeBlockHitResult(final BlockHitResult result) {
        final BlockPos blockPos = result.getBlockPos();
        this.writeBlockPos(blockPos);
        this.writeEnum(result.getDirection());
        final Vec3 location = result.getLocation();
        this.writeFloat((float)(location.x - blockPos.getX()));
        this.writeFloat((float)(location.y - blockPos.getY()));
        this.writeFloat((float)(location.z - blockPos.getZ()));
        this.writeBoolean(result.isInside());
        this.writeBoolean(result.isWorldBorderHit());
    }
    
    public BitSet readBitSet() {
        return BitSet.valueOf(this.readLongArray());
    }
    
    public void writeBitSet(final BitSet bitSet) {
        this.writeLongArray(bitSet.toLongArray());
    }
    
    public BitSet readFixedBitSet(final int size) {
        final byte[] bytes = new byte[Mth.positiveCeilDiv(size, 8)];
        this.readBytes(bytes);
        return BitSet.valueOf(bytes);
    }
    
    public void writeFixedBitSet(final BitSet bitSet, final int size) {
        if (bitSet.length() > size) {
            throw new EncoderException("BitSet is larger than expected size (" + bitSet.length() + ">" + size);
        }
        final byte[] bytes = bitSet.toByteArray();
        this.writeBytes(Arrays.copyOf(bytes, Mth.positiveCeilDiv(size, 8)));
    }
    
    public static int readContainerId(final ByteBuf buffer) {
        return VarInt.read(buffer);
    }
    
    public int readContainerId() {
        return readContainerId(this.source);
    }
    
    public static void writeContainerId(final ByteBuf buffer, final int containerId) {
        VarInt.write(buffer, containerId);
    }
    
    public void writeContainerId(final int containerId) {
        writeContainerId(this.source, containerId);
    }
    
    @Override
    public boolean isContiguous() {
        return this.source.isContiguous();
    }
    
    @Override
    public int maxFastWritableBytes() {
        return this.source.maxFastWritableBytes();
    }
    
    @Override
    public int capacity() {
        return this.source.capacity();
    }
    
    @Override
    public FriendlyByteBuf capacity(final int newCapacity) {
        this.source.capacity(newCapacity);
        return this;
    }
    
    @Override
    public int maxCapacity() {
        return this.source.maxCapacity();
    }
    
    @Override
    public ByteBufAllocator alloc() {
        return this.source.alloc();
    }
    
    @Override
    public ByteOrder order() {
        return this.source.order();
    }
    
    @Override
    public ByteBuf order(final ByteOrder endianness) {
        return this.source.order(endianness);
    }
    
    @Override
    public ByteBuf unwrap() {
        return this.source;
    }
    
    @Override
    public boolean isDirect() {
        return this.source.isDirect();
    }
    
    @Override
    public boolean isReadOnly() {
        return this.source.isReadOnly();
    }
    
    @Override
    public ByteBuf asReadOnly() {
        return this.source.asReadOnly();
    }
    
    @Override
    public int readerIndex() {
        return this.source.readerIndex();
    }
    
    @Override
    public FriendlyByteBuf readerIndex(final int readerIndex) {
        this.source.readerIndex(readerIndex);
        return this;
    }
    
    @Override
    public int writerIndex() {
        return this.source.writerIndex();
    }
    
    @Override
    public FriendlyByteBuf writerIndex(final int writerIndex) {
        this.source.writerIndex(writerIndex);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setIndex(final int readerIndex, final int writerIndex) {
        this.source.setIndex(readerIndex, writerIndex);
        return this;
    }
    
    @Override
    public int readableBytes() {
        return this.source.readableBytes();
    }
    
    @Override
    public int writableBytes() {
        return this.source.writableBytes();
    }
    
    @Override
    public int maxWritableBytes() {
        return this.source.maxWritableBytes();
    }
    
    @Override
    public boolean isReadable() {
        return this.source.isReadable();
    }
    
    @Override
    public boolean isReadable(final int size) {
        return this.source.isReadable(size);
    }
    
    @Override
    public boolean isWritable() {
        return this.source.isWritable();
    }
    
    @Override
    public boolean isWritable(final int size) {
        return this.source.isWritable(size);
    }
    
    @Override
    public FriendlyByteBuf clear() {
        this.source.clear();
        return this;
    }
    
    @Override
    public FriendlyByteBuf markReaderIndex() {
        this.source.markReaderIndex();
        return this;
    }
    
    @Override
    public FriendlyByteBuf resetReaderIndex() {
        this.source.resetReaderIndex();
        return this;
    }
    
    @Override
    public FriendlyByteBuf markWriterIndex() {
        this.source.markWriterIndex();
        return this;
    }
    
    @Override
    public FriendlyByteBuf resetWriterIndex() {
        this.source.resetWriterIndex();
        return this;
    }
    
    @Override
    public FriendlyByteBuf discardReadBytes() {
        this.source.discardReadBytes();
        return this;
    }
    
    @Override
    public FriendlyByteBuf discardSomeReadBytes() {
        this.source.discardSomeReadBytes();
        return this;
    }
    
    @Override
    public FriendlyByteBuf ensureWritable(final int size) {
        this.source.ensureWritable(size);
        return this;
    }
    
    @Override
    public int ensureWritable(final int size, final boolean force) {
        return this.source.ensureWritable(size, force);
    }
    
    @Override
    public boolean getBoolean(final int index) {
        return this.source.getBoolean(index);
    }
    
    @Override
    public byte getByte(final int index) {
        return this.source.getByte(index);
    }
    
    @Override
    public short getUnsignedByte(final int index) {
        return this.source.getUnsignedByte(index);
    }
    
    @Override
    public short getShort(final int index) {
        return this.source.getShort(index);
    }
    
    @Override
    public short getShortLE(final int index) {
        return this.source.getShortLE(index);
    }
    
    @Override
    public int getUnsignedShort(final int index) {
        return this.source.getUnsignedShort(index);
    }
    
    @Override
    public int getUnsignedShortLE(final int index) {
        return this.source.getUnsignedShortLE(index);
    }
    
    @Override
    public int getMedium(final int index) {
        return this.source.getMedium(index);
    }
    
    @Override
    public int getMediumLE(final int index) {
        return this.source.getMediumLE(index);
    }
    
    @Override
    public int getUnsignedMedium(final int index) {
        return this.source.getUnsignedMedium(index);
    }
    
    @Override
    public int getUnsignedMediumLE(final int index) {
        return this.source.getUnsignedMediumLE(index);
    }
    
    @Override
    public int getInt(final int index) {
        return this.source.getInt(index);
    }
    
    @Override
    public int getIntLE(final int index) {
        return this.source.getIntLE(index);
    }
    
    @Override
    public long getUnsignedInt(final int index) {
        return this.source.getUnsignedInt(index);
    }
    
    @Override
    public long getUnsignedIntLE(final int index) {
        return this.source.getUnsignedIntLE(index);
    }
    
    @Override
    public long getLong(final int index) {
        return this.source.getLong(index);
    }
    
    @Override
    public long getLongLE(final int index) {
        return this.source.getLongLE(index);
    }
    
    @Override
    public char getChar(final int index) {
        return this.source.getChar(index);
    }
    
    @Override
    public float getFloat(final int index) {
        return this.source.getFloat(index);
    }
    
    @Override
    public double getDouble(final int index) {
        return this.source.getDouble(index);
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final ByteBuf destination) {
        this.source.getBytes(index, destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final ByteBuf destination, final int length) {
        this.source.getBytes(index, destination, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final ByteBuf destination, final int destinationIndex, final int length) {
        this.source.getBytes(index, destination, destinationIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final byte[] destination) {
        this.source.getBytes(index, destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final byte[] destination, final int destinationIndex, final int length) {
        this.source.getBytes(index, destination, destinationIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final ByteBuffer destination) {
        this.source.getBytes(index, destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf getBytes(final int index, final OutputStream out, final int length) throws IOException {
        this.source.getBytes(index, out, length);
        return this;
    }
    
    @Override
    public int getBytes(final int index, final GatheringByteChannel out, final int length) throws IOException {
        return this.source.getBytes(index, out, length);
    }
    
    @Override
    public int getBytes(final int index, final FileChannel out, final long position, final int length) throws IOException {
        return this.source.getBytes(index, out, position, length);
    }
    
    @Override
    public CharSequence getCharSequence(final int index, final int length, final Charset charset) {
        return this.source.getCharSequence(index, length, charset);
    }
    
    @Override
    public FriendlyByteBuf setBoolean(final int index, final boolean value) {
        this.source.setBoolean(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setByte(final int index, final int value) {
        this.source.setByte(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setShort(final int index, final int value) {
        this.source.setShort(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setShortLE(final int index, final int value) {
        this.source.setShortLE(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setMedium(final int index, final int value) {
        this.source.setMedium(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setMediumLE(final int index, final int value) {
        this.source.setMediumLE(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setInt(final int index, final int value) {
        this.source.setInt(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setIntLE(final int index, final int value) {
        this.source.setIntLE(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setLong(final int index, final long value) {
        this.source.setLong(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setLongLE(final int index, final long value) {
        this.source.setLongLE(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setChar(final int index, final int value) {
        this.source.setChar(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setFloat(final int index, final float value) {
        this.source.setFloat(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setDouble(final int index, final double value) {
        this.source.setDouble(index, value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final ByteBuf source) {
        this.source.setBytes(index, source);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final ByteBuf source, final int length) {
        this.source.setBytes(index, source, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final ByteBuf source, final int sourceIndex, final int length) {
        this.source.setBytes(index, source, sourceIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final byte[] source) {
        this.source.setBytes(index, source);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final byte[] source, final int sourceIndex, final int length) {
        this.source.setBytes(index, source, sourceIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf setBytes(final int index, final ByteBuffer source) {
        this.source.setBytes(index, source);
        return this;
    }
    
    @Override
    public int setBytes(final int index, final InputStream in, final int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }
    
    @Override
    public int setBytes(final int index, final ScatteringByteChannel in, final int length) throws IOException {
        return this.source.setBytes(index, in, length);
    }
    
    @Override
    public int setBytes(final int index, final FileChannel in, final long position, final int length) throws IOException {
        return this.source.setBytes(index, in, position, length);
    }
    
    @Override
    public FriendlyByteBuf setZero(final int index, final int length) {
        this.source.setZero(index, length);
        return this;
    }
    
    @Override
    public int setCharSequence(final int index, final CharSequence charSequence, final Charset charset) {
        return this.source.setCharSequence(index, charSequence, charset);
    }
    
    @Override
    public boolean readBoolean() {
        return this.source.readBoolean();
    }
    
    @Override
    public byte readByte() {
        return this.source.readByte();
    }
    
    @Override
    public short readUnsignedByte() {
        return this.source.readUnsignedByte();
    }
    
    @Override
    public short readShort() {
        return this.source.readShort();
    }
    
    @Override
    public short readShortLE() {
        return this.source.readShortLE();
    }
    
    @Override
    public int readUnsignedShort() {
        return this.source.readUnsignedShort();
    }
    
    @Override
    public int readUnsignedShortLE() {
        return this.source.readUnsignedShortLE();
    }
    
    @Override
    public int readMedium() {
        return this.source.readMedium();
    }
    
    @Override
    public int readMediumLE() {
        return this.source.readMediumLE();
    }
    
    @Override
    public int readUnsignedMedium() {
        return this.source.readUnsignedMedium();
    }
    
    @Override
    public int readUnsignedMediumLE() {
        return this.source.readUnsignedMediumLE();
    }
    
    @Override
    public int readInt() {
        return this.source.readInt();
    }
    
    @Override
    public int readIntLE() {
        return this.source.readIntLE();
    }
    
    @Override
    public long readUnsignedInt() {
        return this.source.readUnsignedInt();
    }
    
    @Override
    public long readUnsignedIntLE() {
        return this.source.readUnsignedIntLE();
    }
    
    @Override
    public long readLong() {
        return this.source.readLong();
    }
    
    @Override
    public long readLongLE() {
        return this.source.readLongLE();
    }
    
    @Override
    public char readChar() {
        return this.source.readChar();
    }
    
    @Override
    public float readFloat() {
        return this.source.readFloat();
    }
    
    @Override
    public double readDouble() {
        return this.source.readDouble();
    }
    
    @Override
    public ByteBuf readBytes(final int length) {
        return this.source.readBytes(length);
    }
    
    @Override
    public ByteBuf readSlice(final int length) {
        return this.source.readSlice(length);
    }
    
    @Override
    public ByteBuf readRetainedSlice(final int length) {
        return this.source.readRetainedSlice(length);
    }
    
    @Override
    public FriendlyByteBuf readBytes(final ByteBuf destination) {
        this.source.readBytes(destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final ByteBuf destination, final int length) {
        this.source.readBytes(destination, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final ByteBuf destination, final int destinationIndex, final int length) {
        this.source.readBytes(destination, destinationIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final byte[] destination) {
        this.source.readBytes(destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final byte[] destination, final int destinationIndex, final int length) {
        this.source.readBytes(destination, destinationIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final ByteBuffer destination) {
        this.source.readBytes(destination);
        return this;
    }
    
    @Override
    public FriendlyByteBuf readBytes(final OutputStream out, final int length) throws IOException {
        this.source.readBytes(out, length);
        return this;
    }
    
    @Override
    public int readBytes(final GatheringByteChannel out, final int length) throws IOException {
        return this.source.readBytes(out, length);
    }
    
    @Override
    public CharSequence readCharSequence(final int length, final Charset charset) {
        return this.source.readCharSequence(length, charset);
    }
    
    @Override
    public String readString(final int length, final Charset charset) {
        return this.source.readString(length, charset);
    }
    
    @Override
    public int readBytes(final FileChannel out, final long position, final int length) throws IOException {
        return this.source.readBytes(out, position, length);
    }
    
    @Override
    public FriendlyByteBuf skipBytes(final int length) {
        this.source.skipBytes(length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBoolean(final boolean value) {
        this.source.writeBoolean(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeByte(final int value) {
        this.source.writeByte(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeShort(final int value) {
        this.source.writeShort(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeShortLE(final int value) {
        this.source.writeShortLE(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeMedium(final int value) {
        this.source.writeMedium(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeMediumLE(final int value) {
        this.source.writeMediumLE(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeInt(final int value) {
        this.source.writeInt(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeIntLE(final int value) {
        this.source.writeIntLE(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeLong(final long value) {
        this.source.writeLong(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeLongLE(final long value) {
        this.source.writeLongLE(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeChar(final int value) {
        this.source.writeChar(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeFloat(final float value) {
        this.source.writeFloat(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeDouble(final double value) {
        this.source.writeDouble(value);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final ByteBuf source) {
        this.source.writeBytes(source);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final ByteBuf source, final int length) {
        this.source.writeBytes(source, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final ByteBuf source, final int sourceIndex, final int length) {
        this.source.writeBytes(source, sourceIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final byte[] source) {
        this.source.writeBytes(source);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final byte[] source, final int sourceIndex, final int length) {
        this.source.writeBytes(source, sourceIndex, length);
        return this;
    }
    
    @Override
    public FriendlyByteBuf writeBytes(final ByteBuffer source) {
        this.source.writeBytes(source);
        return this;
    }
    
    @Override
    public int writeBytes(final InputStream in, final int length) throws IOException {
        return this.source.writeBytes(in, length);
    }
    
    @Override
    public int writeBytes(final ScatteringByteChannel in, final int length) throws IOException {
        return this.source.writeBytes(in, length);
    }
    
    @Override
    public int writeBytes(final FileChannel in, final long position, final int length) throws IOException {
        return this.source.writeBytes(in, position, length);
    }
    
    @Override
    public FriendlyByteBuf writeZero(final int length) {
        this.source.writeZero(length);
        return this;
    }
    
    @Override
    public int writeCharSequence(final CharSequence charSequence, final Charset charset) {
        return this.source.writeCharSequence(charSequence, charset);
    }
    
    @Override
    public int indexOf(final int fromIndex, final int toIndex, final byte value) {
        return this.source.indexOf(fromIndex, toIndex, value);
    }
    
    @Override
    public int bytesBefore(final byte value) {
        return this.source.bytesBefore(value);
    }
    
    @Override
    public int bytesBefore(final int length, final byte value) {
        return this.source.bytesBefore(length, value);
    }
    
    @Override
    public int bytesBefore(final int index, final int length, final byte value) {
        return this.source.bytesBefore(index, length, value);
    }
    
    @Override
    public int forEachByte(final ByteProcessor processor) {
        return this.source.forEachByte(processor);
    }
    
    @Override
    public int forEachByte(final int index, final int length, final ByteProcessor processor) {
        return this.source.forEachByte(index, length, processor);
    }
    
    @Override
    public int forEachByteDesc(final ByteProcessor processor) {
        return this.source.forEachByteDesc(processor);
    }
    
    @Override
    public int forEachByteDesc(final int index, final int length, final ByteProcessor processor) {
        return this.source.forEachByteDesc(index, length, processor);
    }
    
    @Override
    public ByteBuf copy() {
        return this.source.copy();
    }
    
    @Override
    public ByteBuf copy(final int index, final int length) {
        return this.source.copy(index, length);
    }
    
    @Override
    public ByteBuf slice() {
        return this.source.slice();
    }
    
    @Override
    public ByteBuf retainedSlice() {
        return this.source.retainedSlice();
    }
    
    @Override
    public ByteBuf slice(final int index, final int length) {
        return this.source.slice(index, length);
    }
    
    @Override
    public ByteBuf retainedSlice(final int index, final int length) {
        return this.source.retainedSlice(index, length);
    }
    
    @Override
    public ByteBuf duplicate() {
        return this.source.duplicate();
    }
    
    @Override
    public ByteBuf retainedDuplicate() {
        return this.source.retainedDuplicate();
    }
    
    @Override
    public int nioBufferCount() {
        return this.source.nioBufferCount();
    }
    
    @Override
    public ByteBuffer nioBuffer() {
        return this.source.nioBuffer();
    }
    
    @Override
    public ByteBuffer nioBuffer(final int index, final int length) {
        return this.source.nioBuffer(index, length);
    }
    
    @Override
    public ByteBuffer internalNioBuffer(final int index, final int length) {
        return this.source.internalNioBuffer(index, length);
    }
    
    @Override
    public ByteBuffer[] nioBuffers() {
        return this.source.nioBuffers();
    }
    
    @Override
    public ByteBuffer[] nioBuffers(final int index, final int length) {
        return this.source.nioBuffers(index, length);
    }
    
    @Override
    public boolean hasArray() {
        return this.source.hasArray();
    }
    
    @Override
    public byte[] array() {
        return this.source.array();
    }
    
    @Override
    public int arrayOffset() {
        return this.source.arrayOffset();
    }
    
    @Override
    public boolean hasMemoryAddress() {
        return this.source.hasMemoryAddress();
    }
    
    @Override
    public long memoryAddress() {
        return this.source.memoryAddress();
    }
    
    @Override
    public String toString(final Charset charset) {
        return this.source.toString(charset);
    }
    
    @Override
    public String toString(final int index, final int length, final Charset charset) {
        return this.source.toString(index, length, charset);
    }
    
    @Override
    public int hashCode() {
        return this.source.hashCode();
    }
    
    @Override
    public boolean equals(final Object other) {
        return this.source.equals(other);
    }
    
    @Override
    public int compareTo(final ByteBuf other) {
        return this.source.compareTo(other);
    }
    
    @Override
    public String toString() {
        return this.source.toString();
    }
    
    @Override
    public FriendlyByteBuf retain(final int increment) {
        this.source.retain(increment);
        return this;
    }
    
    @Override
    public FriendlyByteBuf retain() {
        this.source.retain();
        return this;
    }
    
    @Override
    public FriendlyByteBuf touch() {
        this.source.touch();
        return this;
    }
    
    @Override
    public FriendlyByteBuf touch(final Object hint) {
        this.source.touch(hint);
        return this;
    }
    
    @Override
    public int refCnt() {
        return this.source.refCnt();
    }
    
    @Override
    public boolean release() {
        return this.source.release();
    }
    
    @Override
    public boolean release(final int decrement) {
        return this.source.release(decrement);
    }
    
    static {
        GSON = new Gson();
    }
}
