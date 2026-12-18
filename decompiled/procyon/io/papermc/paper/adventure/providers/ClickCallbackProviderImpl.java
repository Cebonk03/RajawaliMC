// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure.providers;

import java.util.function.Consumer;
import com.google.common.base.Predicates;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.HashMap;
import java.util.Queue;
import java.util.Map;
import io.papermc.paper.dialog.PaperDialogResponseView;
import io.papermc.paper.registry.data.dialog.action.DialogActionCallback;
import java.util.Optional;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.UUID;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.kyori.adventure.text.event.ClickEvent;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.event.ClickCallback;

public class ClickCallbackProviderImpl implements ClickCallback.Provider
{
    private static final Key ADVENTURE_CLICK_CALLBACK_KEY;
    public static final Key DIALOG_CLICK_CALLBACK_KEY;
    public static final String ID_KEY = "id";
    public static final AdventureClick ADVENTURE_CLICK_MANAGER;
    public static final DialogClickManager DIALOG_CLICK_MANAGER;
    
    @NotNull
    public ClickEvent create(@NotNull final ClickCallback<Audience> callback, final ClickCallback.Options options) {
        final CompoundTag tag = new CompoundTag();
        tag.store("id", UUIDUtil.CODEC, ClickCallbackProviderImpl.ADVENTURE_CLICK_MANAGER.addCallback(callback, options));
        return ClickEvent.custom(ClickCallbackProviderImpl.ADVENTURE_CLICK_CALLBACK_KEY, PaperAdventure.asBinaryTagHolder(tag));
    }
    
    static {
        ADVENTURE_CLICK_CALLBACK_KEY = Key.key("paper", "click_callback");
        DIALOG_CLICK_CALLBACK_KEY = Key.key("paper", "dialog_click_callback");
        ADVENTURE_CLICK_MANAGER = new AdventureClick();
        DIALOG_CLICK_MANAGER = new DialogClickManager();
    }
    
    public static final class AdventureClick extends CallbackManager<ClickCallback<Audience>, UUID>
    {
        private AdventureClick() {
            final Identifier vanilla = PaperAdventure.asVanilla(ClickCallbackProviderImpl.ADVENTURE_CLICK_CALLBACK_KEY);
            Objects.requireNonNull(vanilla);
            super(vanilla::equals);
        }
        
        public UUID addCallback(@NotNull final ClickCallback<Audience> callback, final ClickCallback.Options options) {
            return (UUID)this.addCallback();
        }
        
        @Override
        void doRunCallback(@NotNull final Audience audience, final Key key, final Tag tag) {
            tag.asCompound().ifPresent(t -> {
                final Optional<UUID> id = t.read("id", UUIDUtil.CODEC);
                if (!id.isEmpty()) {
                    ((CallbackManager<Object, UUID>)this).tryConsumeCallback(id.get(), callback -> callback.accept(audience));
                }
            });
        }
    }
    
    public static final class DialogClickManager extends CallbackManager<DialogActionCallback, UUID>
    {
        public DialogClickManager() {
            final Identifier vanilla = PaperAdventure.asVanilla(ClickCallbackProviderImpl.DIALOG_CLICK_CALLBACK_KEY);
            Objects.requireNonNull(vanilla);
            super(vanilla::equals);
        }
        
        @Override
        void doRunCallback(@NotNull final Audience audience, final Key key, final Tag tag) {
            tag.asCompound().ifPresent(t -> {
                final Optional<UUID> id = t.read("id", UUIDUtil.CODEC);
                if (!id.isEmpty()) {
                    ((CallbackManager<Object, UUID>)this).tryConsumeCallback(id.get(), callback -> callback.accept(PaperDialogResponseView.createUnvalidatedResponse(t), audience));
                }
            });
        }
    }
    
    abstract static class CallbackManager<C, I>
    {
        private final Predicate<Identifier> locationPredicate;
        protected final Map<I, StoredCallback<C, I>> callbacks;
        private final Queue<StoredCallback<C, I>> queue;
        
        protected CallbackManager(final Predicate<Identifier> locationPredicate) {
            this.callbacks = new HashMap<I, StoredCallback<C, I>>();
            this.queue = new ConcurrentLinkedQueue<StoredCallback<C, I>>();
            this.locationPredicate = locationPredicate;
        }
        
        protected CallbackManager() {
            this.callbacks = new HashMap<I, StoredCallback<C, I>>();
            this.queue = new ConcurrentLinkedQueue<StoredCallback<C, I>>();
            this.locationPredicate = (Predicate<Identifier>)Predicates.alwaysTrue();
        }
        
        public I addCallback(final I id, @NotNull final C callback, final ClickCallback.Options options) {
            this.queue.add(new StoredCallback<C, I>(callback, options, id));
            return id;
        }
        
        public void handleQueue(final int currentTick) {
            if (currentTick % 100 == 0) {
                final StoredCallback<C, I> callback;
                this.callbacks.values().removeIf(callback -> !callback.valid());
            }
            StoredCallback<C, I> callback;
            while ((callback = this.queue.poll()) != null) {
                this.callbacks.put(callback.id(), callback);
            }
        }
        
        final void tryConsumeCallback(final I key, final Consumer<? super C> callbackConsumer) {
            final StoredCallback<C, I> callback = this.callbacks.get(key);
            if (callback != null && callback.valid()) {
                callback.takeUse();
                callbackConsumer.accept(callback.callback);
            }
        }
        
        abstract void doRunCallback(@NotNull final Audience p0, final Key p1, final Tag p2);
        
        public final void tryRunCallback(@NotNull final Audience audience, final Identifier key, final Optional<? extends Tag> tag) {
            if (!this.locationPredicate.test(key) || tag.isEmpty()) {
                return;
            }
            this.doRunCallback(audience, PaperAdventure.asAdventure(key), (Tag)tag.get());
        }
    }
    
    public static final class StoredCallback<C, I>
    {
        private final long startedAt;
        private final C callback;
        private final long lifetime;
        private final I id;
        private int remainingUses;
        
        private StoredCallback(@NotNull final C callback, final ClickCallback.Options options, final I id) {
            this.startedAt = System.nanoTime();
            this.callback = callback;
            long lifetimeValue;
            try {
                lifetimeValue = options.lifetime().toNanos();
            }
            catch (final ArithmeticException ex) {
                lifetimeValue = Long.MAX_VALUE;
            }
            this.lifetime = lifetimeValue;
            this.remainingUses = options.uses();
            this.id = id;
        }
        
        private void takeUse() {
            if (this.remainingUses != -1) {
                --this.remainingUses;
            }
        }
        
        public boolean hasRemainingUses() {
            return this.remainingUses == -1 || this.remainingUses > 0;
        }
        
        public boolean expired() {
            return this.lifetime != Long.MAX_VALUE && System.nanoTime() - this.startedAt >= this.lifetime;
        }
        
        private boolean valid() {
            return this.hasRemainingUses() && !this.expired();
        }
        
        public I id() {
            return this.id;
        }
    }
}
