package io.papermc.paper.util.sanitizer;

import com.google.common.base.Preconditions;
import io.papermc.paper.util.SafeAutoClosable;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class ItemObfuscationSession implements SafeAutoClosable {
   static final ThreadLocal<ItemObfuscationSession> THREAD_LOCAL_SESSION = ThreadLocal.withInitial(ItemObfuscationSession::new);
   private final ItemObfuscationSession.ObfuscationContext root = new ItemObfuscationSession.ObfuscationContext(
      this, null, null, ItemObfuscationSession.ObfuscationLevel.NONE
   );
   private ItemObfuscationSession.ObfuscationContext context = this.root;

   public static ItemObfuscationSession currentSession() {
      return THREAD_LOCAL_SESSION.get();
   }

   public static ItemObfuscationSession start(ItemObfuscationSession.ObfuscationLevel level) {
      ItemObfuscationSession sanitizer = THREAD_LOCAL_SESSION.get();
      sanitizer.switchContext(new ItemObfuscationSession.ObfuscationContext(sanitizer, null, null, level));
      return sanitizer;
   }

   public static SafeAutoClosable withContext(UnaryOperator<ItemObfuscationSession.ObfuscationContext> contextUpdater) {
      ItemObfuscationSession session = THREAD_LOCAL_SESSION.get();
      if (!session.obfuscationLevel().isObfuscating()) {
         return () -> {};
      }

      ItemObfuscationSession.ObfuscationContext newContext = contextUpdater.apply(session.context());
      Preconditions.checkState(newContext != session.context(), "withContext yielded same context instance, this will break the stack on close");
      session.switchContext(newContext);
      return newContext;
   }

   public void switchContext(ItemObfuscationSession.ObfuscationContext context) {
      this.context = context;
   }

   public ItemObfuscationSession.ObfuscationContext context() {
      return this.context;
   }

   @Override
   public void close() {
      this.context = this.root;
   }

   public ItemObfuscationSession.ObfuscationLevel obfuscationLevel() {
      return this.context.level;
   }

   public record ObfuscationContext(
      ItemObfuscationSession parent,
      ItemObfuscationSession.@Nullable ObfuscationContext previousContext,
      @Nullable ItemStack itemStack,
      ItemObfuscationSession.ObfuscationLevel level
   ) implements SafeAutoClosable {
      public ItemObfuscationSession.ObfuscationContext itemStack(ItemStack itemStack) {
         return new ItemObfuscationSession.ObfuscationContext(this.parent, this, itemStack, this.level);
      }

      public ItemObfuscationSession.ObfuscationContext level(ItemObfuscationSession.ObfuscationLevel obfuscationLevel) {
         return new ItemObfuscationSession.ObfuscationContext(this.parent, this, this.itemStack, obfuscationLevel);
      }

      @Override
      public void close() {
         this.parent().switchContext(this.previousContext);
      }
   }

   public enum ObfuscationLevel {
      NONE,
      OVERSIZED,
      ALL;

      public boolean obfuscateOversized() {
         return switch (this) {
            case OVERSIZED, ALL -> true;
            default -> false;
         };
      }

      public boolean isObfuscating() {
         return this != NONE;
      }
   }
}
