package io.netty.util.internal;

import java.nio.file.Path;
import java.security.PrivilegedAction;
import java.util.Set;

// $VF: synthetic class
final class PlatformDependent$$Lambda implements PrivilegedAction {
   private final Path arg$1;
   private final Set arg$2;
   private final String arg$3;

   private PlatformDependent$$Lambda(Path var1, Set var2, String var3) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
   }

   @Override
   public Object run() {
      return PlatformDependent.lambda$processOsReleaseFile$0(this.arg$1, this.arg$2, this.arg$3);
   }
}
