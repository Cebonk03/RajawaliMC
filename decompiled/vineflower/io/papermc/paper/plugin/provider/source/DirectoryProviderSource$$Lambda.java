package io.papermc.paper.plugin.provider.source;

import java.nio.file.Path;
import java.util.function.Predicate;

// $VF: synthetic class
final class DirectoryProviderSource$$Lambda implements Predicate {
   private final DirectoryProviderSource arg$1;

   private DirectoryProviderSource$$Lambda(DirectoryProviderSource var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.isValidFile((Path)var1);
   }
}
