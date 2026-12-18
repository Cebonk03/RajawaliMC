package org.bukkit.craftbukkit.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.bukkit.util.CachedServerIcon;
import org.jetbrains.annotations.Nullable;

public class CraftIconCache implements CachedServerIcon {
   public final byte[] value;

   public CraftIconCache(byte[] value) {
      this.value = value;
   }

   @Nullable
   @Override
   public String getData() {
      return this.value == null ? null : "data:image/png;base64," + new String(Base64.getEncoder().encode(this.value), StandardCharsets.UTF_8);
   }
}
