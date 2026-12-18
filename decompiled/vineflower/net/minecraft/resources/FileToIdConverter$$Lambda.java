package net.minecraft.resources;

import java.util.function.Predicate;

// $VF: synthetic class
final class FileToIdConverter$$Lambda implements Predicate {
   private final FileToIdConverter arg$1;

   private FileToIdConverter$$Lambda(FileToIdConverter var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.lambda$listMatchingResources$0((Identifier)var1);
   }
}
