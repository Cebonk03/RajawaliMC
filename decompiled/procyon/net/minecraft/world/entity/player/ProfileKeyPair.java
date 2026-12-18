// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.player;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Crypt;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.time.Instant;
import java.security.PrivateKey;

record ProfileKeyPair(PrivateKey privateKey, ProfilePublicKey publicKey, Instant refreshedAfter) {
    public static final Codec<ProfileKeyPair> CODEC;
    
    public boolean dueRefresh() {
        return this.refreshedAfter.isBefore(Instant.now());
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Crypt.PRIVATE_KEY_CODEC.fieldOf("private_key").forGetter(ProfileKeyPair::privateKey), ProfilePublicKey.TRUSTED_CODEC.fieldOf("public_key").forGetter(ProfileKeyPair::publicKey), ExtraCodecs.INSTANT_ISO8601.fieldOf("refreshed_after").forGetter(ProfileKeyPair::refreshedAfter)).apply(instance, ProfileKeyPair::new));
    }
}
