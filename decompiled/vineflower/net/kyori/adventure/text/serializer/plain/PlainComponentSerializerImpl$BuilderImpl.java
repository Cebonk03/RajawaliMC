package net.kyori.adventure.text.serializer.plain;

import net.kyori.adventure.text.flattener.ComponentFlattener;
import org.jetbrains.annotations.NotNull;

@Deprecated
final class PlainComponentSerializerImpl$BuilderImpl implements PlainComponentSerializer.Builder {
   private final PlainTextComponentSerializer.Builder builder = PlainTextComponentSerializer.builder();

   @Deprecated
   PlainComponentSerializerImpl$BuilderImpl() {
   }

   @Deprecated
   PlainComponentSerializerImpl$BuilderImpl(final PlainComponentSerializer serializer) {
      this.builder.flattener(((PlainTextComponentSerializerImpl)serializer.serializer).flattener);
   }

   @Override
   public PlainComponentSerializer.@NotNull Builder flattener(@NotNull final ComponentFlattener flattener) {
      this.builder.flattener(flattener);
      return this;
   }

   @NotNull
   public PlainComponentSerializer build() {
      return new PlainComponentSerializer(this.builder.build());
   }
}
