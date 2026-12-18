package net.kyori.adventure.text.event;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.DataComponentValueConverterRegistry.Conversion;
import org.jetbrains.annotations.NotNull;

public interface DataComponentValueConverterRegistry$Provider {
   @NotNull
   Key id();

   @NotNull
   Iterable<Conversion<?, ?>> conversions();
}
