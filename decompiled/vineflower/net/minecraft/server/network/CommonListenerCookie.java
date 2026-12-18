package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import io.papermc.paper.util.KeepAlive;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.level.ClientInformation;

public record CommonListenerCookie(
   GameProfile gameProfile,
   int latency,
   ClientInformation clientInformation,
   boolean transferred,
   @Nullable String brandName,
   Set<String> channels,
   KeepAlive keepAlive
) {
   public static CommonListenerCookie createInitial(GameProfile gameProfile, boolean transferred) {
      return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault(), transferred, null, new HashSet<>(), new KeepAlive());
   }
}
