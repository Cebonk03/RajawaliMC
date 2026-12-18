package io.papermc.paper.registry.holder;

import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.function.Function;
import net.minecraft.core.Holder;

public final class PaperRegistryHolders {
   public static <API, ENTRY, M> RegistryHolder<API, ENTRY> create(Holder<M> holder, Function<M, ENTRY> entryCreator) {
      return switch (holder) {
         case Holder.Direct<M> direct -> new InlinedRegistryHolderImpl(entryCreator.apply(direct.value()), direct);
         case Holder.Reference<M> reference -> new ReferenceRegistryHolderImpl(PaperRegistries.fromNms(reference.key()));
         default -> throw new IllegalArgumentException("Unsupported holder type: " + holder.getClass().getName());
      };
   }

   public static <API, ENTRY, M> Holder<M> convert(RegistryHolder<API, ENTRY> holder, Conversions conversions) {
      return switch (holder) {
         case RegistryHolder.Reference<API, ENTRY> ref -> conversions.getReferenceHolder(PaperRegistries.toNms(ref.key()));
         case RegistryHolder.Inlined<API, ENTRY> inlined -> ((InlinedRegistryHolderImpl)inlined).holder();
         default -> throw new MatchException(null, null);
      };
   }

   private PaperRegistryHolders() {
   }
}
