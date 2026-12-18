// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.function.BooleanSupplier;
import net.minecraft.util.SignatureValidator;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

@FunctionalInterface
public interface SignedMessageValidator
{
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final SignedMessageValidator ACCEPT_UNSIGNED = PlayerChatMessage::removeSignature;
    public static final SignedMessageValidator REJECT_ALL = message -> {
        SignedMessageValidator.LOGGER.error("Received chat message from {}, but they have no chat session initialized and secure chat is enforced", message.sender());
        return null;
    };
    
    PlayerChatMessage updateAndValidate(final PlayerChatMessage p0);
    
    public static class KeyBased implements SignedMessageValidator
    {
        private final SignatureValidator validator;
        private final BooleanSupplier expired;
        private PlayerChatMessage lastMessage;
        private boolean isChainValid;
        
        public KeyBased(final SignatureValidator validator, final BooleanSupplier expired) {
            this.isChainValid = true;
            this.validator = validator;
            this.expired = expired;
        }
        
        private boolean validateChain(final PlayerChatMessage message) {
            if (message.equals(this.lastMessage)) {
                return true;
            }
            if (this.lastMessage != null && !message.link().isDescendantOf(this.lastMessage.link())) {
                KeyBased.LOGGER.error("Received out-of-order chat message from {}: expected index > {} for session {}, but was {} for session {}", message.sender(), this.lastMessage.link().index(), this.lastMessage.link().sessionId(), message.link().index(), message.link().sessionId());
                return false;
            }
            return true;
        }
        
        private boolean validate(final PlayerChatMessage message) {
            if (this.expired.getAsBoolean()) {
                KeyBased.LOGGER.error("Received message with expired profile public key from {} with session {}", message.sender(), message.link().sessionId());
                return false;
            }
            if (!message.verify(this.validator)) {
                KeyBased.LOGGER.error("Received message with invalid signature (is the session wrong, or signature cache out of sync?): {}", PlayerChatMessage.describeSigned(message));
                return false;
            }
            return this.validateChain(message);
        }
        
        @Override
        public PlayerChatMessage updateAndValidate(final PlayerChatMessage message) {
            if (!(this.isChainValid = (this.isChainValid && this.validate(message)))) {
                return null;
            }
            return this.lastMessage = message;
        }
    }
}
