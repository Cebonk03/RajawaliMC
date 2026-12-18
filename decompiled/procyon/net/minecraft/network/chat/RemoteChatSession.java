// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import net.minecraft.util.SignatureValidator;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.FriendlyByteBuf;
import java.time.Duration;
import net.minecraft.world.entity.player.ProfilePublicKey;
import java.util.UUID;

record RemoteChatSession(UUID sessionId, ProfilePublicKey profilePublicKey) {
    public SignedMessageValidator createMessageValidator(final Duration duration) {
        return new SignedMessageValidator.KeyBased(this.profilePublicKey.createSignatureValidator(), () -> this.profilePublicKey.data().hasExpired(duration));
    }
    
    public SignedMessageChain.Decoder createMessageDecoder(final UUID sender) {
        return new SignedMessageChain(sender, this.sessionId).decoder(this.profilePublicKey);
    }
    
    public Data asData() {
        return new Data(this.sessionId, this.profilePublicKey.data());
    }
    
    public boolean hasExpired() {
        return this.profilePublicKey.data().hasExpired();
    }
    
    record Data(UUID sessionId, ProfilePublicKey.Data profilePublicKey) {
        public static Data read(final FriendlyByteBuf buffer) {
            return new Data(buffer.readUUID(), new ProfilePublicKey.Data(buffer));
        }
        
        public static void write(final FriendlyByteBuf buffer, final Data data) {
            buffer.writeUUID(data.sessionId);
            data.profilePublicKey.write(buffer);
        }
        
        public RemoteChatSession validate(final GameProfile profile, final SignatureValidator signatureValidator) throws ProfilePublicKey.ValidationException {
            return new RemoteChatSession(this.sessionId, ProfilePublicKey.createValidated(signatureValidator, profile.id(), this.profilePublicKey));
        }
    }
}
