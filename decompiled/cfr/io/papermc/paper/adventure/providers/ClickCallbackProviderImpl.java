/*
 * Decompiled with CFR 0.152.
 */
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
import net.kyori.adventure.text.event.ClickEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class ClickCallbackProviderImpl
implements ClickCallback.Provider {
    private static final Key ADVENTURE_CLICK_CALLBACK_KEY = Key.key("paper", "click_callback");
    public static final Key DIALOG_CLICK_CALLBACK_KEY = Key.key("paper", "dialog_click_callback");
    public static final String ID_KEY = "id";
    public static final AdventureClick ADVENTURE_CLICK_MANAGER = new AdventureClick();
    public static final DialogClickManager DIALOG_CLICK_MANAGER = new DialogClickManager();
    private static transient /* synthetic */ String kXsSHNvbUs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public ClickEvent create(@NotNull ClickCallback<Audience> callback, @NotNull ClickCallback.Options options) {
        CompoundTag tag = new CompoundTag();
        tag.store(ID_KEY, UUIDUtil.CODEC, ADVENTURE_CLICK_MANAGER.addCallback(callback, options));
        return ClickEvent.custom(ADVENTURE_CLICK_CALLBACK_KEY, PaperAdventure.asBinaryTagHolder(tag));
    }

    public static final class AdventureClick
    extends CallbackManager<ClickCallback<Audience>, UUID> {
        private static transient /* synthetic */ String pTOUgiuDnY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private AdventureClick() {
            super(PaperAdventure.asVanilla(ADVENTURE_CLICK_CALLBACK_KEY)::equals);
        }

        public UUID addCallback(@NotNull ClickCallback<Audience> callback, @NotNull ClickCallback.Options options) {
            return (UUID)this.addCallback(UUID.randomUUID(), callback, options);
        }

        @Override
        void doRunCallback(@NotNull Audience audience, Key key, Tag tag) {
            tag.asCompound().ifPresent(t -> {
                Optional<UUID> id = t.read(ClickCallbackProviderImpl.ID_KEY, UUIDUtil.CODEC);
                if (id.isEmpty()) {
                    return;
                }
                this.tryConsumeCallback(id.get(), callback -> callback.accept(audience));
            });
        }
    }

    public static final class DialogClickManager
    extends CallbackManager<DialogActionCallback, UUID> {
        private static transient /* synthetic */ String LqpWmXNnkz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public DialogClickManager() {
            super(PaperAdventure.asVanilla(DIALOG_CLICK_CALLBACK_KEY)::equals);
        }

        @Override
        void doRunCallback(@NotNull Audience audience, Key key, Tag tag) {
            tag.asCompound().ifPresent(t -> {
                Optional<UUID> id = t.read(ClickCallbackProviderImpl.ID_KEY, UUIDUtil.CODEC);
                if (id.isEmpty()) {
                    return;
                }
                this.tryConsumeCallback(id.get(), callback -> callback.accept(PaperDialogResponseView.createUnvalidatedResponse(t), audience));
            });
        }
    }

    public static final class StoredCallback<C, I> {
        private final long startedAt = System.nanoTime();
        private final C callback;
        private final long lifetime;
        private final I id;
        private int remainingUses;
        private static transient /* synthetic */ String SSdjBRPFcQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private StoredCallback(@NotNull C callback, @NotNull ClickCallback.Options options, I id) {
            long lifetimeValue;
            this.callback = callback;
            try {
                lifetimeValue = options.lifetime().toNanos();
            }
            catch (ArithmeticException ex) {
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
            if (this.lifetime == Long.MAX_VALUE) {
                return false;
            }
            return System.nanoTime() - this.startedAt >= this.lifetime;
        }

        private boolean valid() {
            return this.hasRemainingUses() && !this.expired();
        }

        public I id() {
            return this.id;
        }
    }

    static abstract class CallbackManager<C, I> {
        private final Predicate<Identifier> locationPredicate;
        protected final Map<I, StoredCallback<C, I>> callbacks = new HashMap<I, StoredCallback<C, I>>();
        private final Queue<StoredCallback<C, I>> queue = new ConcurrentLinkedQueue<StoredCallback<C, I>>();

        protected CallbackManager(Predicate<Identifier> locationPredicate) {
            this.locationPredicate = locationPredicate;
        }

        protected CallbackManager() {
            this.locationPredicate = Predicates.alwaysTrue();
        }

        public I addCallback(I id, @NotNull C callback, @NotNull ClickCallback.Options options) {
            this.queue.add(new StoredCallback<C, I>(callback, options, id));
            return id;
        }

        public void handleQueue(int currentTick) {
            StoredCallback<C, I> callback2;
            if (currentTick % 100 == 0) {
                this.callbacks.values().removeIf(callback -> !callback.valid());
            }
            while ((callback2 = this.queue.poll()) != null) {
                this.callbacks.put(callback2.id(), callback2);
            }
        }

        final void tryConsumeCallback(I key, Consumer<? super C> callbackConsumer) {
            StoredCallback<C, I> callback = this.callbacks.get(key);
            if (callback != null && callback.valid()) {
                callback.takeUse();
                callbackConsumer.accept(callback.callback);
            }
        }

        abstract void doRunCallback(@NotNull Audience var1, Key var2, Tag var3);

        public final void tryRunCallback(@NotNull Audience audience, Identifier key, Optional<? extends Tag> tag) {
            if (!this.locationPredicate.test(key) || tag.isEmpty()) {
                return;
            }
            this.doRunCallback(audience, PaperAdventure.asAdventure(key), tag.get());
        }
    }
}

