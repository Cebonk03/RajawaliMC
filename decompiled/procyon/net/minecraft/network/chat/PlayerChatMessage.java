// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.kyori.adventure.identity.Identity;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.chat.SignedMessage;
import net.minecraft.util.Util;
import com.mojang.datafixers.kinds.Applicative;
import java.util.Optional;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.time.temporal.TemporalAmount;
import java.time.Instant;
import java.util.Objects;
import net.minecraft.util.SignatureValidator;
import java.security.SignatureException;
import com.google.common.primitives.Ints;
import net.minecraft.util.SignatureUpdater;
import io.papermc.paper.adventure.AdventureCodecs;
import io.papermc.paper.adventure.AdventureComponent;
import java.time.Duration;
import java.util.UUID;
import com.mojang.serialization.MapCodec;

record PlayerChatMessage(SignedMessageLink link, MessageSignature signature, SignedMessageBody signedBody, Component unsignedContent, FilterMask filterMask) {
    public static final MapCodec<PlayerChatMessage> MAP_CODEC;
    private static final UUID SYSTEM_SENDER;
    public static final Duration MESSAGE_EXPIRES_AFTER_SERVER;
    public static final Duration MESSAGE_EXPIRES_AFTER_CLIENT;
    
    public AdventureView adventureView() {
        return new AdventureView();
    }
    
    public static PlayerChatMessage system(final String content) {
        return unsigned(PlayerChatMessage.SYSTEM_SENDER, content);
    }
    
    public static PlayerChatMessage unsigned(final UUID sender, final String content) {
        final SignedMessageBody signedMessageBody = SignedMessageBody.unsigned(content);
        final SignedMessageLink signedMessageLink = SignedMessageLink.unsigned(sender);
        return new PlayerChatMessage(signedMessageLink, null, signedMessageBody, null, FilterMask.PASS_THROUGH);
    }
    
    public PlayerChatMessage withUnsignedContent(final Component message) {
        Component component;
        if (message instanceof final AdventureComponent advComponent) {
            component = (this.signedContent().equals(AdventureCodecs.tryCollapseToString(advComponent.adventure$component())) ? null : message);
        }
        else {
            component = (message.equals(Component.literal(this.signedContent())) ? null : message);
        }
        return new PlayerChatMessage(this.link, this.signature, this.signedBody, component, this.filterMask);
    }
    
    public PlayerChatMessage removeUnsignedContent() {
        return (this.unsignedContent != null) ? new PlayerChatMessage(this.link, this.signature, this.signedBody, null, this.filterMask) : this;
    }
    
    public PlayerChatMessage filter(final FilterMask mask) {
        return this.filterMask.equals(mask) ? this : new PlayerChatMessage(this.link, this.signature, this.signedBody, this.unsignedContent, mask);
    }
    
    public PlayerChatMessage filter(final boolean shouldFilter) {
        return this.filter(shouldFilter ? this.filterMask : FilterMask.PASS_THROUGH);
    }
    
    public PlayerChatMessage removeSignature() {
        final SignedMessageBody signedMessageBody = SignedMessageBody.unsigned(this.signedContent());
        final SignedMessageLink signedMessageLink = SignedMessageLink.unsigned(this.sender());
        return new PlayerChatMessage(signedMessageLink, null, signedMessageBody, this.unsignedContent, this.filterMask);
    }
    
    public static void updateSignature(final SignatureUpdater.Output output, final SignedMessageLink link, final SignedMessageBody body) throws SignatureException {
        output.update(Ints.toByteArray(1));
        link.updateSignature(output);
        body.updateSignature(output);
    }
    
    public boolean verify(final SignatureValidator validator) {
        return this.signature != null && this.signature.verify(validator, output -> updateSignature(output, this.link, this.signedBody));
    }
    
    public String signedContent() {
        return this.signedBody.content();
    }
    
    public Component decoratedContent() {
        return Objects.requireNonNullElseGet(this.unsignedContent, () -> Component.literal(this.signedContent()));
    }
    
    public Instant timeStamp() {
        return this.signedBody.timeStamp();
    }
    
    public long salt() {
        return this.signedBody.salt();
    }
    
    public boolean hasExpiredServer(final Instant timestamp) {
        return timestamp.isAfter(this.timeStamp().plus((TemporalAmount)PlayerChatMessage.MESSAGE_EXPIRES_AFTER_SERVER));
    }
    
    public boolean hasExpiredClient(final Instant timestamp) {
        return timestamp.isAfter(this.timeStamp().plus((TemporalAmount)PlayerChatMessage.MESSAGE_EXPIRES_AFTER_CLIENT));
    }
    
    public UUID sender() {
        return this.link.sender();
    }
    
    public boolean isSystem() {
        return this.sender().equals(PlayerChatMessage.SYSTEM_SENDER);
    }
    
    public boolean hasSignature() {
        return this.signature != null;
    }
    
    public boolean hasSignatureFrom(final UUID uuid) {
        return this.hasSignature() && this.link.sender().equals(uuid);
    }
    
    public boolean isFullyFiltered() {
        return this.filterMask.isFullyFiltered();
    }
    
    public static String describeSigned(final PlayerChatMessage chatMessage) {
        return "'" + chatMessage.signedBody.content() + "' @ " + String.valueOf(chatMessage.signedBody.timeStamp()) + "\n - From: " + String.valueOf(chatMessage.link.sender()) + "/" + String.valueOf(chatMessage.link.sessionId()) + ", message #" + chatMessage.link.index() + "\n - Salt: " + chatMessage.signedBody.salt() + "\n - Signature: " + MessageSignature.describe(chatMessage.signature) + "\n - Last Seen: [\n" + (String)chatMessage.signedBody.lastSeen().entries().stream().map(signature -> /* invokedynamic(!) */ProcyonInvokeDynamicHelper_40.invoke(MessageSignature.describe(signature))).collect((Collector<? super Object, ?, String>)Collectors.joining()) + " ]\n";
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(SignedMessageLink.CODEC.fieldOf("link").forGetter(PlayerChatMessage::link), MessageSignature.CODEC.optionalFieldOf("signature").forGetter(chatMessage -> Optional.ofNullable(chatMessage.signature)), SignedMessageBody.MAP_CODEC.forGetter(PlayerChatMessage::signedBody), ComponentSerialization.CODEC.optionalFieldOf("unsigned_content").forGetter(chatMessage -> Optional.ofNullable(chatMessage.unsignedContent)), FilterMask.CODEC.optionalFieldOf("filter_mask", FilterMask.PASS_THROUGH).forGetter(PlayerChatMessage::filterMask)).apply(instance, (messageLink, signature, signedBody, unsignedContent, filterMask) -> new PlayerChatMessage(messageLink, signature.orElse(null), signedBody, unsignedContent.orElse(null), filterMask)));
        SYSTEM_SENDER = Util.NIL_UUID;
        MESSAGE_EXPIRES_AFTER_SERVER = Duration.ofMinutes(5L);
        MESSAGE_EXPIRES_AFTER_CLIENT = PlayerChatMessage.MESSAGE_EXPIRES_AFTER_SERVER.plus(Duration.ofMinutes(2L));
    }
    
    public final class AdventureView implements SignedMessage
    {
        private AdventureView() {
        }
        
        @Override
        public Instant timestamp() {
            return PlayerChatMessage.this.timeStamp();
        }
        
        @Override
        public long salt() {
            return PlayerChatMessage.this.salt();
        }
        
        @Override
        public SignedMessage.Signature signature() {
            return (PlayerChatMessage.this.signature == null) ? null : PlayerChatMessage.this.signature.adventure();
        }
        
        @Override
        public net.kyori.adventure.text.Component unsignedContent() {
            return (PlayerChatMessage.this.unsignedContent() == null) ? null : PaperAdventure.asAdventure(PlayerChatMessage.this.unsignedContent());
        }
        
        @Override
        public String message() {
            return PlayerChatMessage.this.signedContent();
        }
        
        @Override
        public Identity identity() {
            return Identity.identity(PlayerChatMessage.this.sender());
        }
        
        public PlayerChatMessage playerChatMessage() {
            return PlayerChatMessage.this;
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_40
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_40.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_40.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_40.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_40.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_40.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), "     \u0001\n")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_40.fence = 1;
                ProcyonInvokeDynamicHelper_40.handle = handle;
                ProcyonInvokeDynamicHelper_40.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_40.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
