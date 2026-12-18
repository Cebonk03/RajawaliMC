// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.SignatureException;
import com.google.common.primitives.Ints;
import java.nio.charset.StandardCharsets;
import com.google.common.primitives.Longs;
import net.minecraft.util.SignatureUpdater;
import com.mojang.serialization.MapCodec;
import java.time.Instant;

record SignedMessageBody(String content, Instant timeStamp, long salt, LastSeenMessages lastSeen) {
    public static final MapCodec<SignedMessageBody> MAP_CODEC;
    
    public static SignedMessageBody unsigned(final String content) {
        return new SignedMessageBody(content, Instant.now(), 0L, LastSeenMessages.EMPTY);
    }
    
    public void updateSignature(final SignatureUpdater.Output output) throws SignatureException {
        output.update(Longs.toByteArray(this.salt));
        output.update(Longs.toByteArray(this.timeStamp.getEpochSecond()));
        final byte[] bytes = this.content.getBytes(StandardCharsets.UTF_8);
        output.update(Ints.toByteArray(bytes.length));
        output.update(bytes);
        this.lastSeen.updateSignature(output);
    }
    
    public Packed pack(final MessageSignatureCache signatureCache) {
        return new Packed(this.content, this.timeStamp, this.salt, this.lastSeen.pack(signatureCache));
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("content").forGetter(SignedMessageBody::content), ExtraCodecs.INSTANT_ISO8601.fieldOf("time_stamp").forGetter(SignedMessageBody::timeStamp), Codec.LONG.fieldOf("salt").forGetter(SignedMessageBody::salt), LastSeenMessages.CODEC.optionalFieldOf("last_seen", LastSeenMessages.EMPTY).forGetter(SignedMessageBody::lastSeen)).apply(instance, SignedMessageBody::new));
    }
    
    record Packed(String content, Instant timeStamp, long salt, LastSeenMessages.Packed lastSeen) {
        public Packed(final FriendlyByteBuf buffer) {
            this(buffer.readUtf(256), buffer.readInstant(), buffer.readLong(), new LastSeenMessages.Packed(buffer));
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeUtf(this.content, 256);
            buffer.writeInstant(this.timeStamp);
            buffer.writeLong(this.salt);
            this.lastSeen.write(buffer);
        }
        
        public Optional<SignedMessageBody> unpack(final MessageSignatureCache signatureCache) {
            return this.lastSeen.unpack(signatureCache).map(lastSeenMessages -> new SignedMessageBody(this.content, this.timeStamp, this.salt, lastSeenMessages));
        }
    }
}
