package io.papermc.paper.util;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.HolderableBase;
import java.util.Locale;
import net.minecraft.core.Holder;
import org.bukkit.Keyed;
import org.bukkit.util.OldEnum;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@Deprecated
@NullMarked
public abstract class OldEnumHolderable<A extends OldEnum<A>, M> extends HolderableBase<M> implements Holderable<M>, OldEnum<A>, Keyed {
   private final int ordinal;
   private final @Nullable String name;

   protected OldEnumHolderable(Holder<M> holder, int ordinal) {
      super(holder);
      this.ordinal = ordinal;
      if (holder instanceof Holder.Reference<M> reference) {
         if ("minecraft".equals(reference.key().identifier().getNamespace())) {
            this.name = reference.key().identifier().getPath().toUpperCase(Locale.ROOT);
         } else {
            this.name = reference.key().identifier().toString();
         }
      } else {
         this.name = null;
      }
   }

   @Deprecated
   @Override
   public int compareTo(A other) {
      this.checkIsReference();
      return this.ordinal - other.ordinal();
   }

   @Deprecated
   @Override
   public String name() {
      this.checkIsReference();
      return this.name;
   }

   @Deprecated
   @Override
   public int ordinal() {
      this.checkIsReference();
      return this.ordinal;
   }

   private void checkIsReference() {
      Preconditions.checkState(super.holder.kind() == Holder.Kind.REFERENCE, "Cannot call method for this registry item, because it is not registered.");
   }

   @Override
   public String toString() {
      return this.implToString();
   }
}
