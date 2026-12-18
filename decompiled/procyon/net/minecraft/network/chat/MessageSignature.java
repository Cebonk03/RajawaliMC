// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.ExtraCodecs;
import java.util.Base64;
import java.util.Arrays;
import java.nio.ByteBuffer;
import net.minecraft.util.SignatureUpdater;
import net.minecraft.util.SignatureValidator;
import net.minecraft.network.FriendlyByteBuf;
import net.kyori.adventure.chat.SignedMessage;
import com.google.common.base.Preconditions;
import com.mojang.serialization.Codec;

record MessageSignature(byte[] bytes) {
    public static final Codec<MessageSignature> CODEC;
    public static final int BYTES = 256;
    
    public MessageSignature {
        Preconditions.checkState(bytes.length == 256, (Object)"Invalid message signature size");
    }
    
    public SignedMessage.Signature adventure() {
        return () -> this.bytes;
    }
    
    public static MessageSignature read(final FriendlyByteBuf buffer) {
        final byte[] bytes = new byte[256];
        buffer.readBytes(bytes);
        return new MessageSignature(bytes);
    }
    
    public static void write(final FriendlyByteBuf buffer, final MessageSignature signature) {
        buffer.writeBytes(signature.bytes);
    }
    
    public boolean verify(final SignatureValidator validator, final SignatureUpdater updater) {
        return validator.validate(updater, this.bytes);
    }
    
    public ByteBuffer asByteBuffer() {
        return ByteBuffer.wrap(this.bytes);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final MessageSignature messageSignature) {
                if (Arrays.equals(this.bytes, messageSignature.bytes)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return Arrays.hashCode(this.bytes);
    }
    
    @Override
    public String toString() {
        return Base64.getEncoder().encodeToString(this.bytes);
    }
    
    public static String describe(final MessageSignature signature) {
        return (signature == null) ? "<no signature>" : signature.toString();
    }
    
    public Packed pack(final MessageSignatureCache signatureCache) {
        final int i = signatureCache.pack(this);
        return (i != -1) ? new Packed(i) : new Packed(this);
    }
    
    public int checksum() {
        return Arrays.hashCode(this.bytes);
    }
    
    static {
        CODEC = ExtraCodecs.BASE64_STRING.xmap((Function<? super byte[], ? extends MessageSignature>)MessageSignature::new, (Function<? super MessageSignature, ? extends byte[]>)MessageSignature::bytes);
    }
    
    record Packed(int id, MessageSignature fullSignature) {
        public static final int FULL_SIGNATURE = -1;
        
        public Packed(final MessageSignature fullSignature) {
            this(-1, fullSignature);
        }
        
        public Packed(final int id) {
            this(id, null);
        }
        
        public static Packed read(final FriendlyByteBuf buffer) {
            final int i = buffer.readVarInt() - 1;
            return (i == -1) ? new Packed(MessageSignature.read(buffer)) : new Packed(i);
        }
        
        public static void write(final FriendlyByteBuf buffer, final Packed packed) {
            buffer.writeVarInt(packed.id() + 1);
            if (packed.fullSignature() != null) {
                MessageSignature.write(buffer, packed.fullSignature());
            }
        }
        
        public Optional<MessageSignature> unpack(final MessageSignatureCache signatureCache) {
            return (this.fullSignature != null) ? Optional.of(this.fullSignature) : Optional.ofNullable(signatureCache.unpack(this.id));
        }
    }
}
