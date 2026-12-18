// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.network.chat.ThrowingComponent;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.Crypt;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.time.temporal.TemporalAmount;
import java.nio.ByteOrder;
import java.nio.ByteBuffer;
import net.minecraft.network.FriendlyByteBuf;
import java.security.PublicKey;
import java.time.Instant;
import java.util.function.Function;
import org.bukkit.event.player.PlayerKickEvent;
import java.util.UUID;
import net.minecraft.util.SignatureValidator;
import com.mojang.serialization.Codec;
import java.time.Duration;
import net.minecraft.network.chat.Component;

record ProfilePublicKey(Data data) {
    public static final Component EXPIRED_PROFILE_PUBLIC_KEY;
    private static final Component INVALID_SIGNATURE;
    public static final Duration EXPIRY_GRACE_PERIOD;
    public static final Codec<ProfilePublicKey> TRUSTED_CODEC;
    
    public static ProfilePublicKey createValidated(final SignatureValidator signatureValidator, final UUID profileId, final Data data) throws ValidationException {
        if (!data.validateSignature(signatureValidator, profileId)) {
            throw new ValidationException(ProfilePublicKey.INVALID_SIGNATURE, PlayerKickEvent.Cause.INVALID_PUBLIC_KEY_SIGNATURE);
        }
        return new ProfilePublicKey(data);
    }
    
    public SignatureValidator createSignatureValidator() {
        return SignatureValidator.from(this.data.key, "SHA256withRSA");
    }
    
    static {
        EXPIRED_PROFILE_PUBLIC_KEY = Component.translatable("multiplayer.disconnect.expired_public_key");
        INVALID_SIGNATURE = Component.translatable("multiplayer.disconnect.invalid_public_key_signature");
        EXPIRY_GRACE_PERIOD = Duration.ofHours(8L);
        TRUSTED_CODEC = Data.CODEC.xmap((Function<? super Data, ? extends ProfilePublicKey>)ProfilePublicKey::new, (Function<? super ProfilePublicKey, ? extends Data>)ProfilePublicKey::data);
    }
    
    record Data(Instant expiresAt, PublicKey key, byte[] keySignature) {
        private static final int MAX_KEY_SIGNATURE_SIZE = 4096;
        public static final Codec<Data> CODEC;
        
        public Data(final FriendlyByteBuf buffer) {
            this(buffer.readInstant(), buffer.readPublicKey(), buffer.readByteArray(4096));
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeInstant(this.expiresAt);
            buffer.writePublicKey(this.key);
            buffer.writeByteArray(this.keySignature);
        }
        
        boolean validateSignature(final SignatureValidator signatureValidator, final UUID profileId) {
            return signatureValidator.validate(this.signedPayload(profileId), this.keySignature);
        }
        
        private byte[] signedPayload(final UUID profileId) {
            final byte[] encoded = this.key.getEncoded();
            final byte[] bytes = new byte[24 + encoded.length];
            final ByteBuffer byteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
            byteBuffer.putLong(profileId.getMostSignificantBits()).putLong(profileId.getLeastSignificantBits()).putLong(this.expiresAt.toEpochMilli()).put(encoded);
            return bytes;
        }
        
        public boolean hasExpired() {
            return this.expiresAt.isBefore(Instant.now());
        }
        
        public boolean hasExpired(final Duration gracePeriod) {
            return this.expiresAt.plus((TemporalAmount)gracePeriod).isBefore(Instant.now());
        }
        
        @Override
        public boolean equals(final Object other) {
            if (other instanceof final Data data) {
                if (this.expiresAt.equals(data.expiresAt) && this.key.equals(data.key) && Arrays.equals(this.keySignature, data.keySignature)) {
                    return true;
                }
            }
            return false;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.INSTANT_ISO8601.fieldOf("expires_at").forGetter(Data::expiresAt), Crypt.PUBLIC_KEY_CODEC.fieldOf("key").forGetter(Data::key), ExtraCodecs.BASE64_STRING.fieldOf("signature_v2").forGetter(Data::keySignature)).apply(instance, Data::new));
        }
    }
    
    public static class ValidationException extends ThrowingComponent
    {
        public final PlayerKickEvent.Cause kickCause;
        
        @Deprecated
        @DoNotUse
        public ValidationException(final Component component) {
            this(component, PlayerKickEvent.Cause.UNKNOWN);
        }
        
        public ValidationException(final Component component, final PlayerKickEvent.Cause kickCause) {
            super(component);
            this.kickCause = kickCause;
        }
    }
}
