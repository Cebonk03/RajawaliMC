// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.network.FriendlyByteBuf;
import java.util.List;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.Arrays;
import java.util.stream.IntStream;
import com.mojang.serialization.Lifecycle;
import com.mojang.util.UndashedUuid;
import com.mojang.serialization.DataResult;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import com.mojang.serialization.Dynamic;
import java.nio.ByteOrder;
import java.nio.ByteBuffer;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import java.util.Set;
import java.util.UUID;
import com.mojang.serialization.Codec;

public final class UUIDUtil
{
    public static final Codec<UUID> CODEC;
    public static final Codec<Set<UUID>> CODEC_SET;
    public static final Codec<Set<UUID>> CODEC_LINKED_SET;
    public static final Codec<UUID> STRING_CODEC;
    public static final Codec<UUID> AUTHLIB_CODEC;
    public static final Codec<UUID> LENIENT_CODEC;
    public static final StreamCodec<ByteBuf, UUID> STREAM_CODEC;
    public static final int UUID_BYTES = 16;
    private static final String UUID_PREFIX_OFFLINE_PLAYER = "OfflinePlayer:";
    
    private UUIDUtil() {
    }
    
    public static UUID uuidFromIntArray(final int[] bits) {
        return new UUID((long)bits[0] << 32 | ((long)bits[1] & 0xFFFFFFFFL), (long)bits[2] << 32 | ((long)bits[3] & 0xFFFFFFFFL));
    }
    
    public static int[] uuidToIntArray(final UUID uuid) {
        final long mostSignificantBits = uuid.getMostSignificantBits();
        final long leastSignificantBits = uuid.getLeastSignificantBits();
        return leastMostToIntArray(mostSignificantBits, leastSignificantBits);
    }
    
    private static int[] leastMostToIntArray(final long most, final long least) {
        return new int[] { (int)(most >> 32), (int)most, (int)(least >> 32), (int)least };
    }
    
    public static byte[] uuidToByteArray(final UUID uuid) {
        final byte[] bytes = new byte[16];
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).putLong(uuid.getMostSignificantBits()).putLong(uuid.getLeastSignificantBits());
        return bytes;
    }
    
    public static UUID readUUID(final Dynamic<?> dynamic) {
        final int[] ints = dynamic.asIntStream().toArray();
        if (ints.length != 4) {
            throw new IllegalArgumentException("Could not read UUID. Expected int-array of length 4, got " + ints.length);
        }
        return uuidFromIntArray(ints);
    }
    
    public static UUID createOfflinePlayerUUID(final String username) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
    }
    
    public static GameProfile createOfflineProfile(final String username) {
        final UUID uuid = createOfflinePlayerUUID(username);
        return new GameProfile(uuid, username);
    }
    
    static {
        CODEC = Codec.INT_STREAM.comapFlatMap(uuids -> Util.fixedSize(uuids, 4).map((Function<? super int[], ?>)UUIDUtil::uuidFromIntArray), uuid -> Arrays.stream(uuidToIntArray(uuid)));
        CODEC_SET = Codec.list(UUIDUtil.CODEC).xmap((Function<? super List<UUID>, ? extends Set<UUID>>)Sets::newHashSet, (Function<? super Set<UUID>, ? extends List<UUID>>)Lists::newArrayList);
        CODEC_LINKED_SET = Codec.list(UUIDUtil.CODEC).xmap((Function<? super List<UUID>, ? extends Set<UUID>>)Sets::newLinkedHashSet, (Function<? super Set<UUID>, ? extends List<UUID>>)Lists::newArrayList);
        STRING_CODEC = Codec.STRING.comapFlatMap(uuid -> {
            try {
                return DataResult.success(UUID.fromString(uuid), Lifecycle.stable());
            }
            catch (final IllegalArgumentException var2) {
                return DataResult.error(() -> "Invalid UUID " + uuid + ": " + var2.getMessage());
            }
        }, (Function<? super UUID, ?>)UUID::toString);
        AUTHLIB_CODEC = Codec.withAlternative(Codec.STRING.comapFlatMap(uuid -> {
            try {
                return DataResult.success(UndashedUuid.fromStringLenient(uuid), Lifecycle.stable());
            }
            catch (final IllegalArgumentException var3) {
                return DataResult.error(() -> "Invalid UUID " + uuid + ": " + var2.getMessage());
            }
        }, (Function<? super UUID, ?>)UndashedUuid::toString), UUIDUtil.CODEC);
        LENIENT_CODEC = Codec.withAlternative(UUIDUtil.CODEC, UUIDUtil.STRING_CODEC);
        STREAM_CODEC = new StreamCodec<ByteBuf, UUID>() {
            @Override
            public UUID decode(final ByteBuf buffer) {
                return FriendlyByteBuf.readUUID(buffer);
            }
            
            @Override
            public void encode(final ByteBuf buffer, final UUID value) {
                FriendlyByteBuf.writeUUID(buffer, value);
            }
        };
    }
}
