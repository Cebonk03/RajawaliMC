package com.google.common.base;

import com.google.common.annotations.GwtCompatible;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
@GwtCompatible
public interface Supplier<T> extends java.util.function.Supplier<T> {
   @ParametricNullness
   @Override
   T get();

   @Override
   boolean equals(@Nullable Object object);
}
