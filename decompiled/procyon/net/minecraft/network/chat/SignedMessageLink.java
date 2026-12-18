// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.security.SignatureException;
import com.google.common.primitives.Ints;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.SignatureUpdater;
import net.minecraft.util.Util;
import com.mojang.serialization.Codec;
import java.util.UUID;

record SignedMessageLink(int index, UUID sender, UUID sessionId) {
    public static final Codec<SignedMessageLink> CODEC;
    
    public static SignedMessageLink unsigned(final UUID sender) {
        return root(sender, Util.NIL_UUID);
    }
    
    public static SignedMessageLink root(final UUID sender, final UUID sessionId) {
        return new SignedMessageLink(0, sender, sessionId);
    }
    
    public void updateSignature(final SignatureUpdater.Output output) throws SignatureException {
        output.update(UUIDUtil.uuidToByteArray(this.sender));
        output.update(UUIDUtil.uuidToByteArray(this.sessionId));
        output.update(Ints.toByteArray(this.index));
    }
    
    public boolean isDescendantOf(final SignedMessageLink other) {
        return this.index > other.index() && this.sender.equals(other.sender()) && this.sessionId.equals(other.sessionId());
    }
    
    public SignedMessageLink advance() {
        return (this.index == Integer.MAX_VALUE) ? null : new SignedMessageLink(this.index + 1, this.sender, this.sessionId);
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.NON_NEGATIVE_INT.fieldOf("index").forGetter(SignedMessageLink::index), UUIDUtil.CODEC.fieldOf("sender").forGetter(SignedMessageLink::sender), UUIDUtil.CODEC.fieldOf("session_id").forGetter(SignedMessageLink::sessionId)).apply(instance, SignedMessageLink::new));
    }
}
