package io.papermc.paper.adventure.providers;

import com.google.common.base.Predicates;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.dialog.PaperDialogResponseView;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickCallback$Provider;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.ClickCallback.Options;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class ClickCallbackProviderImpl implements ClickCallback$Provider {
   private static final Key ADVENTURE_CLICK_CALLBACK_KEY = Key.key("paper", "click_callback");
   public static final Key DIALOG_CLICK_CALLBACK_KEY = Key.key("paper", "dialog_click_callback");
   public static final String ID_KEY = "id";
   public static final ClickCallbackProviderImpl.AdventureClick ADVENTURE_CLICK_MANAGER = new ClickCallbackProviderImpl.AdventureClick();
   public static final ClickCallbackProviderImpl.DialogClickManager DIALOG_CLICK_MANAGER = new ClickCallbackProviderImpl.DialogClickManager();

   @NotNull
   @Override
   public ClickEvent create(@NotNull ClickCallback<Audience> callback, @NotNull ClickCallback.ClickCallback options) {
      CompoundTag tag = new CompoundTag();
      tag.store("id", UUIDUtil.CODEC, ADVENTURE_CLICK_MANAGER.addCallback(callback, options));
      return ClickEvent.custom(ADVENTURE_CLICK_CALLBACK_KEY, PaperAdventure.asBinaryTagHolder(tag));
   }

   public static final class AdventureClick extends ClickCallbackProviderImpl.CallbackManager<ClickCallback<Audience>, UUID> {
      private AdventureClick() {
         super(PaperAdventure.asVanilla(ClickCallbackProviderImpl.ADVENTURE_CLICK_CALLBACK_KEY)::equals);
      }

      public UUID addCallback(@NotNull ClickCallback<Audience> callback, @NotNull ClickCallback.ClickCallback options) {
         return (UUID)this.addCallback(UUID.randomUUID(), callback, options);
      }

      @Override
      void doRunCallback(@NotNull Audience audience, Key key, Tag tag) {
         tag.asCompound().ifPresent(t -> {
            Optional<UUID> id = t.read("id", UUIDUtil.CODEC);
            if (!id.isEmpty()) {
               this.tryConsumeCallback(id.get(), callback -> callback.accept(audience));
            }
         });
      }
   }

   abstract static class CallbackManager<C, I> {
      private final Predicate<Identifier> locationPredicate;
      protected final Map<I, ClickCallbackProviderImpl.StoredCallback<C, I>> callbacks = new HashMap<>();
      private final Queue<ClickCallbackProviderImpl.StoredCallback<C, I>> queue = new ConcurrentLinkedQueue<>();

      protected CallbackManager(Predicate<Identifier> locationPredicate) {
         this.locationPredicate = locationPredicate;
      }

      protected CallbackManager() {
         this.locationPredicate = Predicates.alwaysTrue();
      }

      public I addCallback(I id, @NotNull C callback, @NotNull ClickCallback.ClickCallback options) {
         this.queue.add(new ClickCallbackProviderImpl.StoredCallback<>(callback, options, id));
         return id;
      }

      public void handleQueue(int currentTick) {
         if (currentTick % 100 == 0) {
            this.callbacks.values().removeIf(callbackx -> !callbackx.valid());
         }

         ClickCallbackProviderImpl.StoredCallback<C, I> callback;
         while ((callback = this.queue.poll()) != null) {
            this.callbacks.put(callback.id(), callback);
         }
      }

      final void tryConsumeCallback(I key, Consumer<? super C> callbackConsumer) {
         ClickCallbackProviderImpl.StoredCallback<C, I> callback = this.callbacks.get(key);
         if (callback != null && callback.valid()) {
            callback.takeUse();
            callbackConsumer.accept(callback.callback);
         }
      }

      abstract void doRunCallback(@NotNull Audience var1, Key var2, Tag var3);

      public final void tryRunCallback(@NotNull Audience audience, Identifier key, Optional<? extends Tag> tag) {
         if (this.locationPredicate.test(key) && !tag.isEmpty()) {
            this.doRunCallback(audience, PaperAdventure.asAdventure(key), tag.get());
         }
      }
   }

   public static final class DialogClickManager extends ClickCallbackProviderImpl.CallbackManager<DialogActionCallback, UUID> {
      public DialogClickManager() {
         super(PaperAdventure.asVanilla(ClickCallbackProviderImpl.DIALOG_CLICK_CALLBACK_KEY)::equals);
      }

      @Override
      void doRunCallback(@NotNull Audience audience, Key key, Tag tag) {
         tag.asCompound().ifPresent(t -> {
            Optional<UUID> id = t.read("id", UUIDUtil.CODEC);
            if (!id.isEmpty()) {
               this.tryConsumeCallback(id.get(), callback -> callback.accept(PaperDialogResponseView.createUnvalidatedResponse(t), audience));
            }
         });
      }
   }

   public static final class StoredCallback<C, I> {
      private final long startedAt = System.nanoTime();
      private final C callback;
      private final long lifetime;
      private final I id;
      private int remainingUses;

      private StoredCallback(@NotNull C callback, @NotNull ClickCallback.ClickCallback options, I id) {
         this.callback = callback;

         long lifetimeValue;
         try {
            lifetimeValue = options.lifetime().toNanos();
         } catch (ArithmeticException ex) {
            lifetimeValue = Long.MAX_VALUE;
         }

         this.lifetime = lifetimeValue;
         this.remainingUses = options.uses();
         this.id = id;
      }

      private void takeUse() {
         if (this.remainingUses != -1) {
            this.remainingUses--;
         }
      }

      public boolean hasRemainingUses() {
         return this.remainingUses == -1 || this.remainingUses > 0;
      }

      public boolean expired() {
         return this.lifetime == Long.MAX_VALUE ? false : System.nanoTime() - this.startedAt >= this.lifetime;
      }

      private boolean valid() {
         return this.hasRemainingUses() && !this.expired();
      }

      public I id() {
         return this.id;
      }
   }
}
