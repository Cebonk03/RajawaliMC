// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.BitSet;
import java.util.Optional;
import net.minecraft.network.codec.StreamEncoder;
import java.util.Collection;
import net.minecraft.network.codec.StreamDecoder;
import java.util.function.IntFunction;
import java.util.ArrayList;
import net.minecraft.network.FriendlyByteBuf;
import java.util.function.Function;
import java.security.SignatureException;
import java.util.Iterator;
import com.google.common.primitives.Ints;
import net.minecraft.util.SignatureUpdater;
import com.mojang.serialization.Codec;
import java.util.List;

record LastSeenMessages(List<MessageSignature> entries) {
    public static final Codec<LastSeenMessages> CODEC;
    public static LastSeenMessages EMPTY;
    public static final int LAST_SEEN_MESSAGES_MAX_LENGTH = 20;
    
    public void updateSignature(final SignatureUpdater.Output updaterOutput) throws SignatureException {
        updaterOutput.update(Ints.toByteArray(this.entries.size()));
        for (final MessageSignature messageSignature : this.entries) {
            updaterOutput.update(messageSignature.bytes());
        }
    }
    
    public Packed pack(final MessageSignatureCache signatureCache) {
        return new Packed(this.entries.stream().map(signature -> signature.pack(signatureCache)).toList());
    }
    
    public byte computeChecksum() {
        int i = 1;
        for (final MessageSignature messageSignature : this.entries) {
            i = 31 * i + messageSignature.checksum();
        }
        final byte b = (byte)i;
        return (byte)((b == 0) ? 1 : b);
    }
    
    static {
        CODEC = MessageSignature.CODEC.listOf().xmap((Function<? super List<MessageSignature>, ? extends LastSeenMessages>)LastSeenMessages::new, (Function<? super LastSeenMessages, ? extends List<MessageSignature>>)LastSeenMessages::entries);
        LastSeenMessages.EMPTY = new LastSeenMessages(List.of());
    }
    
    record Packed(List<MessageSignature.Packed> entries) {
        public static final Packed EMPTY;
        
        public Packed(final FriendlyByteBuf buffer) {
            this(buffer.readCollection((IntFunction<List<MessageSignature.Packed>>)FriendlyByteBuf.limitValue((IntFunction<C>)ArrayList::new, 20), MessageSignature.Packed::read));
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeCollection(this.entries, MessageSignature.Packed::write);
        }
        
        public Optional<LastSeenMessages> unpack(final MessageSignatureCache signatureCache) {
            final List<MessageSignature> list = new ArrayList<MessageSignature>(this.entries.size());
            for (final MessageSignature.Packed packed : this.entries) {
                final Optional<MessageSignature> optional = packed.unpack(signatureCache);
                if (optional.isEmpty()) {
                    return Optional.empty();
                }
                list.add(optional.get());
            }
            return Optional.of(new LastSeenMessages(list));
        }
        
        static {
            EMPTY = new Packed(List.of());
        }
    }
    
    record Update(int offset, BitSet acknowledged, byte checksum) {
        public static final byte IGNORE_CHECKSUM = 0;
        
        public Update(final FriendlyByteBuf buffer) {
            this(buffer.readVarInt(), buffer.readFixedBitSet(20), buffer.readByte());
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeVarInt(this.offset);
            buffer.writeFixedBitSet(this.acknowledged, 20);
            buffer.writeByte(this.checksum);
        }
        
        public boolean verifyChecksum(final LastSeenMessages messages) {
            return this.checksum == 0 || this.checksum == messages.computeChecksum();
        }
    }
}
