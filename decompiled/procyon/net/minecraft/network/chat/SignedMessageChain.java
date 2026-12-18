// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.function.BooleanSupplier;
import com.mojang.logging.LogUtils;
import java.security.SignatureException;
import net.minecraft.util.SignatureUpdater;
import org.bukkit.event.player.PlayerKickEvent;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.util.Signer;
import java.util.UUID;
import java.time.Instant;
import org.slf4j.Logger;

public class SignedMessageChain
{
    static final Logger LOGGER;
    SignedMessageLink nextLink;
    Instant lastTimeStamp;
    
    public SignedMessageChain(final UUID sender, final UUID sessionId) {
        this.lastTimeStamp = Instant.EPOCH;
        this.nextLink = SignedMessageLink.root(sender, sessionId);
    }
    
    public Encoder encoder(final Signer signer) {
        return body -> {
            final SignedMessageLink signedMessageLink = this.nextLink;
            if (signedMessageLink == null) {
                return null;
            }
            else {
                this.nextLink = signedMessageLink.advance();
                return new MessageSignature(signer.sign(output -> PlayerChatMessage.updateSignature(output, signedMessageLink, body)));
            }
        };
    }
    
    public Decoder decoder(final ProfilePublicKey publicKey) {
        final SignatureValidator signatureValidator = publicKey.createSignatureValidator();
        return new Decoder() {
            @Override
            public PlayerChatMessage unpack(final MessageSignature signature, final SignedMessageBody body) throws DecodeException {
                if (signature == null) {
                    throw new DecodeException(DecodeException.MISSING_PROFILE_KEY);
                }
                if (publicKey.data().hasExpired()) {
                    throw new DecodeException(DecodeException.EXPIRED_PROFILE_KEY, PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY);
                }
                final SignedMessageLink signedMessageLink = SignedMessageChain.this.nextLink;
                if (signedMessageLink == null) {
                    throw new DecodeException(DecodeException.CHAIN_BROKEN);
                }
                if (body.timeStamp().isBefore(SignedMessageChain.this.lastTimeStamp)) {
                    this.setChainBroken();
                    throw new DecodeException(DecodeException.OUT_OF_ORDER_CHAT, PlayerKickEvent.Cause.OUT_OF_ORDER_CHAT);
                }
                SignedMessageChain.this.lastTimeStamp = body.timeStamp();
                final PlayerChatMessage playerChatMessage = new PlayerChatMessage(signedMessageLink, signature, body, null, FilterMask.PASS_THROUGH);
                if (!playerChatMessage.verify(signatureValidator)) {
                    this.setChainBroken();
                    throw new DecodeException(DecodeException.INVALID_SIGNATURE);
                }
                if (playerChatMessage.hasExpiredServer(Instant.now())) {
                    SignedMessageChain.LOGGER.warn("Received expired chat: '{}'. Is the client/server system time unsynchronized?", body.content());
                }
                SignedMessageChain.this.nextLink = signedMessageLink.advance();
                return playerChatMessage;
            }
            
            @Override
            public void setChainBroken() {
                SignedMessageChain.this.nextLink = null;
            }
        };
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class DecodeException extends ThrowingComponent
    {
        static final Component MISSING_PROFILE_KEY;
        static final Component CHAIN_BROKEN;
        static final Component EXPIRED_PROFILE_KEY;
        static final Component INVALID_SIGNATURE;
        static final Component OUT_OF_ORDER_CHAT;
        public final PlayerKickEvent.Cause kickCause;
        
        public DecodeException(final Component component, final PlayerKickEvent.Cause event) {
            super(component);
            this.kickCause = event;
        }
        
        public DecodeException(final Component component) {
            this(component, PlayerKickEvent.Cause.UNKNOWN);
        }
        
        static {
            MISSING_PROFILE_KEY = Component.translatable("chat.disabled.missingProfileKey");
            CHAIN_BROKEN = Component.translatable("chat.disabled.chain_broken");
            EXPIRED_PROFILE_KEY = Component.translatable("chat.disabled.expiredProfileKey");
            INVALID_SIGNATURE = Component.translatable("chat.disabled.invalid_signature");
            OUT_OF_ORDER_CHAT = Component.translatable("chat.disabled.out_of_order_chat");
        }
    }
    
    @FunctionalInterface
    public interface Decoder
    {
        default Decoder unsigned(final UUID id, final BooleanSupplier shouldEnforceSecureProfile) {
            return (signature, body) -> {
                if (shouldEnforceSecureProfile.getAsBoolean()) {
                    throw new DecodeException(DecodeException.MISSING_PROFILE_KEY);
                }
                else {
                    return PlayerChatMessage.unsigned(id, body.content());
                }
            };
        }
        
        PlayerChatMessage unpack(final MessageSignature p0, final SignedMessageBody p1) throws DecodeException;
        
        default void setChainBroken() {
        }
    }
    
    @FunctionalInterface
    public interface Encoder
    {
        public static final Encoder UNSIGNED = body -> null;
        
        MessageSignature pack(final SignedMessageBody p0);
    }
}
