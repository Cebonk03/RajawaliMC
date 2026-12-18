// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.proxy;

import java.util.UUID;
import net.minecraft.world.entity.player.ProfilePublicKey;
import com.google.common.collect.Multimap;
import com.mojang.authlib.properties.Property;
import com.google.common.collect.ImmutableMultimap;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.GameProfile;
import com.google.common.net.InetAddresses;
import java.net.InetAddress;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.Key;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import io.papermc.paper.configuration.GlobalConfiguration;
import javax.crypto.Mac;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public class VelocityProxy
{
    private static final int SUPPORTED_FORWARDING_VERSION = 1;
    public static final int MODERN_FORWARDING_WITH_KEY = 2;
    public static final int MODERN_FORWARDING_WITH_KEY_V2 = 3;
    public static final int MODERN_LAZY_SESSION = 4;
    public static final byte MAX_SUPPORTED_FORWARDING_VERSION = 4;
    public static final Identifier PLAYER_INFO_CHANNEL;
    
    public static boolean checkIntegrity(final FriendlyByteBuf buf) {
        final byte[] signature = new byte[32];
        buf.readBytes(signature);
        final byte[] data = new byte[buf.readableBytes()];
        buf.getBytes(buf.readerIndex(), data);
        try {
            final Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(GlobalConfiguration.get().proxies.velocity.secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            final byte[] mySignature = mac.doFinal(data);
            if (!MessageDigest.isEqual(signature, mySignature)) {
                return false;
            }
        }
        catch (final InvalidKeyException | NoSuchAlgorithmException e) {
            throw new AssertionError((Object)e);
        }
        return true;
    }
    
    public static InetAddress readAddress(final FriendlyByteBuf buf) {
        return InetAddresses.forString(buf.readUtf(32767));
    }
    
    public static GameProfile createProfile(final FriendlyByteBuf buf) {
        return new GameProfile(buf.readUUID(), buf.readUtf(16), readProperties(buf));
    }
    
    private static PropertyMap readProperties(final FriendlyByteBuf buf) {
        final ImmutableMultimap.Builder<String, Property> propertiesBuilder = ImmutableMultimap.builder();
        for (int properties = buf.readVarInt(), i1 = 0; i1 < properties; ++i1) {
            final String name = buf.readUtf(32767);
            final String value = buf.readUtf(32767);
            final String signature = buf.readBoolean() ? buf.readUtf(32767) : null;
            propertiesBuilder.put(name, new Property(name, value, signature));
        }
        final ImmutableMultimap<String, Property> propertiesMap = propertiesBuilder.build();
        return new PropertyMap(propertiesMap);
    }
    
    public static ProfilePublicKey.Data readForwardedKey(final FriendlyByteBuf buf) {
        return new ProfilePublicKey.Data(buf);
    }
    
    public static UUID readSignerUuidOrElse(final FriendlyByteBuf buf, final UUID orElse) {
        return buf.readBoolean() ? buf.readUUID() : orElse;
    }
    
    static {
        PLAYER_INFO_CHANNEL = Identifier.fromNamespaceAndPath("velocity", "player_info");
    }
}
