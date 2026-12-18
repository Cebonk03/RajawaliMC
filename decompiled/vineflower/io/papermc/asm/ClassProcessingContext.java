package io.papermc.asm;

import org.checkerframework.checker.nullness.qual.Nullable;

public interface ClassProcessingContext {
   ClassInfoProvider classInfoProvider();

   String processingClassName();

   @Nullable String processingClassSuperClassName();
}
