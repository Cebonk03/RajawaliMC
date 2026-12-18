package com.destroystokyo.paper.proxy;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.net.InetAddresses;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import io.papermc.paper.configuration.GlobalConfiguration;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.ProfilePublicKey;

public class VelocityProxy {
   private static final int SUPPORTED_FORWARDING_VERSION = 1;
   public static final int MODERN_FORWARDING_WITH_KEY = 2;
   public static final int MODERN_FORWARDING_WITH_KEY_V2 = 3;
   public static final int MODERN_LAZY_SESSION = 4;
   public static final byte MAX_SUPPORTED_FORWARDING_VERSION = 4;
   public static final Identifier PLAYER_INFO_CHANNEL = Identifier.fromNamespaceAndPath("velocity", "player_info");

   public static boolean checkIntegrity(FriendlyByteBuf buf) {
      byte[] signature = new byte[32];
      buf.readBytes(signature);
      byte[] data = new byte[buf.readableBytes()];
      buf.getBytes(buf.readerIndex(), data);

      try {
         Mac mac = Mac.getInstance("HmacSHA256");
         mac.init(new SecretKeySpec(GlobalConfiguration.get().proxies.velocity.secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
         byte[] mySignature = mac.doFinal(data);
         return MessageDigest.isEqual(signature, mySignature);
      } catch (InvalidKeyException | NoSuchAlgorithmException e) {
         throw new AssertionError(e);
      }
   }

   public static InetAddress readAddress(FriendlyByteBuf buf) {
      return InetAddresses.forString(buf.readUtf(32767));
   }

   public static GameProfile createProfile(FriendlyByteBuf buf) {
      return new GameProfile(buf.readUUID(), buf.readUtf(16), readProperties(buf));
   }

   private static PropertyMap readProperties(FriendlyByteBuf buf) {
      ImmutableMultimap.Builder<String, Property> propertiesBuilder = ImmutableMultimap.builder();
      int properties = buf.readVarInt();

      for (int i1 = 0; i1 < properties; i1++) {
         String name = buf.readUtf(32767);
         String value = buf.readUtf(32767);
         String signature = buf.readBoolean() ? buf.readUtf(32767) : null;
         propertiesBuilder.put(name, new Property(name, value, signature));
      }

      ImmutableMultimap<String, Property> propertiesMap = propertiesBuilder.build();
      return new PropertyMap(propertiesMap);
   }

   public static ProfilePublicKey.Data readForwardedKey(FriendlyByteBuf buf) {
      return new ProfilePublicKey.Data(buf);
   }

   public static UUID readSignerUuidOrElse(FriendlyByteBuf buf, UUID orElse) {
      return buf.readBoolean() ? buf.readUUID() : orElse;
   }
}
