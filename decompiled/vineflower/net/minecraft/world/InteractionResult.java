package net.minecraft.world;

import java.util.function.UnaryOperator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public sealed interface InteractionResult
   permits InteractionResult.Success,
   InteractionResult.Fail,
   InteractionResult.Pass,
   InteractionResult.TryEmptyHandInteraction {
   InteractionResult.Success SUCCESS = new InteractionResult.Success(InteractionResult.SwingSource.CLIENT, InteractionResult.ItemContext.DEFAULT);
   InteractionResult.Success SUCCESS_SERVER = new InteractionResult.Success(InteractionResult.SwingSource.SERVER, InteractionResult.ItemContext.DEFAULT);
   InteractionResult.Success CONSUME = new InteractionResult.Success(InteractionResult.SwingSource.NONE, InteractionResult.ItemContext.DEFAULT);
   InteractionResult.Fail FAIL = new InteractionResult.Fail();
   InteractionResult.Pass PASS = new InteractionResult.Pass();
   InteractionResult.TryEmptyHandInteraction TRY_WITH_EMPTY_HAND = new InteractionResult.TryEmptyHandInteraction();

   default boolean consumesAction() {
      return false;
   }

   record Fail() implements InteractionResult {
   }

   record ItemContext(boolean wasItemInteraction, @Nullable ItemStack heldItemTransformedTo) {
      static InteractionResult.ItemContext NONE = new InteractionResult.ItemContext(false, null);
      static InteractionResult.ItemContext DEFAULT = new InteractionResult.ItemContext(true, null);
   }

   record PaperSuccessContext(@Nullable BlockPos placedBlockPosition) {
      static InteractionResult.PaperSuccessContext DEFAULT = new InteractionResult.PaperSuccessContext(null);

      public InteractionResult.PaperSuccessContext placedBlockAt(BlockPos blockPos) {
         return new InteractionResult.PaperSuccessContext(blockPos);
      }
   }

   record Pass() implements InteractionResult {
   }

   record Success(
      InteractionResult.SwingSource swingSource, InteractionResult.ItemContext itemContext, InteractionResult.PaperSuccessContext paperSuccessContext
   ) implements InteractionResult {
      public Success(InteractionResult.SwingSource swingSource, InteractionResult.ItemContext itemContext) {
         this(swingSource, itemContext, InteractionResult.PaperSuccessContext.DEFAULT);
      }

      public InteractionResult.Success configurePaper(UnaryOperator<InteractionResult.PaperSuccessContext> edit) {
         return new InteractionResult.Success(this.swingSource, this.itemContext, edit.apply(this.paperSuccessContext));
      }

      @Override
      public boolean consumesAction() {
         return true;
      }

      public InteractionResult.Success heldItemTransformedTo(ItemStack stack) {
         return new InteractionResult.Success(this.swingSource, new InteractionResult.ItemContext(true, stack), this.paperSuccessContext);
      }

      public InteractionResult.Success withoutItem() {
         return new InteractionResult.Success(this.swingSource, InteractionResult.ItemContext.NONE, this.paperSuccessContext);
      }

      public boolean wasItemInteraction() {
         return this.itemContext.wasItemInteraction;
      }

      public @Nullable ItemStack heldItemTransformedTo() {
         return this.itemContext.heldItemTransformedTo;
      }
   }

   enum SwingSource {
      NONE,
      CLIENT,
      SERVER;
   }

   record TryEmptyHandInteraction() implements InteractionResult {
   }
}
