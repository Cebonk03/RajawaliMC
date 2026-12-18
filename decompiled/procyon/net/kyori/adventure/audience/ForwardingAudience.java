// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.audience;

import java.util.function.Supplier;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import net.kyori.adventure.pointer.Pointer;
import java.util.Collections;
import net.kyori.adventure.dialog.DialogLike;
import java.util.UUID;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.sound.SoundStop;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.title.TitlePart;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.identity.Identified;
import net.kyori.adventure.chat.SignedMessage;
import net.kyori.adventure.chat.ChatType;
import net.kyori.adventure.text.Component;
import java.util.function.Consumer;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.kyori.adventure.pointer.Pointers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@FunctionalInterface
public interface ForwardingAudience extends Audience
{
    @ApiStatus.OverrideOnly
    @NotNull
    Iterable<? extends Audience> audiences();
    
    @NotNull
    default Pointers pointers() {
        return Pointers.empty();
    }
    
    @NotNull
    default Audience filterAudience(@NotNull final Predicate<? super Audience> filter) {
        List<Audience> audiences = null;
        for (final Audience audience : this.audiences()) {
            if (filter.test(audience)) {
                final Audience filtered = audience.filterAudience(filter);
                if (filtered == Audience.empty()) {
                    continue;
                }
                if (audiences == null) {
                    audiences = new ArrayList<Audience>();
                }
                audiences.add(filtered);
            }
        }
        return (audiences != null) ? Audience.audience(audiences) : Audience.empty();
    }
    
    default void forEachAudience(@NotNull final Consumer<? super Audience> action) {
        for (final Audience audience : this.audiences()) {
            audience.forEachAudience(action);
        }
    }
    
    default void sendMessage(@NotNull final Component message) {
        for (final Audience audience : this.audiences()) {
            audience.sendMessage(message);
        }
    }
    
    default void sendMessage(@NotNull final Component message, final ChatType.Bound boundChatType) {
        for (final Audience audience : this.audiences()) {
            audience.sendMessage(message, boundChatType);
        }
    }
    
    default void sendMessage(@NotNull final SignedMessage signedMessage, final ChatType.Bound boundChatType) {
        for (final Audience audience : this.audiences()) {
            audience.sendMessage(signedMessage, boundChatType);
        }
    }
    
    default void deleteMessage(final SignedMessage.Signature signature) {
        for (final Audience audience : this.audiences()) {
            audience.deleteMessage(signature);
        }
    }
    
    @Deprecated
    default void sendMessage(@NotNull final Identified source, @NotNull final Component message, @NotNull final MessageType type) {
        for (final Audience audience : this.audiences()) {
            audience.sendMessage(source, message, type);
        }
    }
    
    @Deprecated
    default void sendMessage(@NotNull final Identity source, @NotNull final Component message, @NotNull final MessageType type) {
        for (final Audience audience : this.audiences()) {
            audience.sendMessage(source, message, type);
        }
    }
    
    default void sendActionBar(@NotNull final Component message) {
        for (final Audience audience : this.audiences()) {
            audience.sendActionBar(message);
        }
    }
    
    default void sendPlayerListHeader(@NotNull final Component header) {
        for (final Audience audience : this.audiences()) {
            audience.sendPlayerListHeader(header);
        }
    }
    
    default void sendPlayerListFooter(@NotNull final Component footer) {
        for (final Audience audience : this.audiences()) {
            audience.sendPlayerListFooter(footer);
        }
    }
    
    default void sendPlayerListHeaderAndFooter(@NotNull final Component header, @NotNull final Component footer) {
        for (final Audience audience : this.audiences()) {
            audience.sendPlayerListHeaderAndFooter(header, footer);
        }
    }
    
    default <T> void sendTitlePart(@NotNull final TitlePart<T> part, @NotNull final T value) {
        for (final Audience audience : this.audiences()) {
            audience.sendTitlePart(part, value);
        }
    }
    
    default void clearTitle() {
        for (final Audience audience : this.audiences()) {
            audience.clearTitle();
        }
    }
    
    default void resetTitle() {
        for (final Audience audience : this.audiences()) {
            audience.resetTitle();
        }
    }
    
    default void showBossBar(@NotNull final BossBar bar) {
        for (final Audience audience : this.audiences()) {
            audience.showBossBar(bar);
        }
    }
    
    default void hideBossBar(@NotNull final BossBar bar) {
        for (final Audience audience : this.audiences()) {
            audience.hideBossBar(bar);
        }
    }
    
    default void playSound(@NotNull final Sound sound) {
        for (final Audience audience : this.audiences()) {
            audience.playSound(sound);
        }
    }
    
    default void playSound(@NotNull final Sound sound, final double x, final double y, final double z) {
        for (final Audience audience : this.audiences()) {
            audience.playSound(sound, x, y, z);
        }
    }
    
    default void playSound(@NotNull final Sound sound, final Sound.Emitter emitter) {
        for (final Audience audience : this.audiences()) {
            audience.playSound(sound, emitter);
        }
    }
    
    default void stopSound(@NotNull final SoundStop stop) {
        for (final Audience audience : this.audiences()) {
            audience.stopSound(stop);
        }
    }
    
    default void openBook(@NotNull final Book book) {
        for (final Audience audience : this.audiences()) {
            audience.openBook(book);
        }
    }
    
    default void sendResourcePacks(@NotNull final ResourcePackRequest request) {
        for (final Audience audience : this.audiences()) {
            audience.sendResourcePacks(request);
        }
    }
    
    default void removeResourcePacks(@NotNull final Iterable<UUID> ids) {
        for (final Audience audience : this.audiences()) {
            audience.removeResourcePacks(ids);
        }
    }
    
    default void removeResourcePacks(@NotNull final UUID id, @NotNull final UUID... others) {
        for (final Audience audience : this.audiences()) {
            audience.removeResourcePacks(id, others);
        }
    }
    
    default void clearResourcePacks() {
        for (final Audience audience : this.audiences()) {
            audience.clearResourcePacks();
        }
    }
    
    default void showDialog(@NotNull final DialogLike dialog) {
        for (final Audience audience : this.audiences()) {
            audience.showDialog(dialog);
        }
    }
    
    default void closeDialog() {
        for (final Audience audience : this.audiences()) {
            audience.closeDialog();
        }
    }
    
    public interface Single extends ForwardingAudience
    {
        @ApiStatus.OverrideOnly
        @NotNull
        Audience audience();
        
        @Deprecated
        @NotNull
        default Iterable<? extends Audience> audiences() {
            return Collections.singleton(this.audience());
        }
        
        @NotNull
        default <T> Optional<T> get(@NotNull final Pointer<T> pointer) {
            return this.audience().get(pointer);
        }
        
        @Contract("_, null -> null; _, !null -> !null")
        @Nullable
        default <T> T getOrDefault(@NotNull final Pointer<T> pointer, @Nullable final T defaultValue) {
            return this.audience().getOrDefault(pointer, defaultValue);
        }
        
        default <T> T getOrDefaultFrom(@NotNull final Pointer<T> pointer, @NotNull final Supplier<? extends T> defaultValue) {
            return this.audience().getOrDefaultFrom(pointer, defaultValue);
        }
        
        @NotNull
        default Audience filterAudience(@NotNull final Predicate<? super Audience> filter) {
            final Audience audience = this.audience();
            return filter.test(audience) ? this : Audience.empty();
        }
        
        default void forEachAudience(@NotNull final Consumer<? super Audience> action) {
            this.audience().forEachAudience(action);
        }
        
        @NotNull
        default Pointers pointers() {
            return this.audience().pointers();
        }
        
        default void sendMessage(@NotNull final Component message) {
            this.audience().sendMessage(message);
        }
        
        default void sendMessage(@NotNull final Component message, final ChatType.Bound boundChatType) {
            this.audience().sendMessage(message, boundChatType);
        }
        
        default void sendMessage(@NotNull final SignedMessage signedMessage, final ChatType.Bound boundChatType) {
            this.audience().sendMessage(signedMessage, boundChatType);
        }
        
        default void deleteMessage(final SignedMessage.Signature signature) {
            this.audience().deleteMessage(signature);
        }
        
        @Deprecated
        default void sendMessage(@NotNull final Identified source, @NotNull final Component message, @NotNull final MessageType type) {
            this.audience().sendMessage(source, message, type);
        }
        
        @Deprecated
        default void sendMessage(@NotNull final Identity source, @NotNull final Component message, @NotNull final MessageType type) {
            this.audience().sendMessage(source, message, type);
        }
        
        default void sendActionBar(@NotNull final Component message) {
            this.audience().sendActionBar(message);
        }
        
        default void sendPlayerListHeader(@NotNull final Component header) {
            this.audience().sendPlayerListHeader(header);
        }
        
        default void sendPlayerListFooter(@NotNull final Component footer) {
            this.audience().sendPlayerListFooter(footer);
        }
        
        default void sendPlayerListHeaderAndFooter(@NotNull final Component header, @NotNull final Component footer) {
            this.audience().sendPlayerListHeaderAndFooter(header, footer);
        }
        
        default <T> void sendTitlePart(@NotNull final TitlePart<T> part, @NotNull final T value) {
            this.audience().sendTitlePart(part, value);
        }
        
        default void clearTitle() {
            this.audience().clearTitle();
        }
        
        default void resetTitle() {
            this.audience().resetTitle();
        }
        
        default void showBossBar(@NotNull final BossBar bar) {
            this.audience().showBossBar(bar);
        }
        
        default void hideBossBar(@NotNull final BossBar bar) {
            this.audience().hideBossBar(bar);
        }
        
        default void playSound(@NotNull final Sound sound) {
            this.audience().playSound(sound);
        }
        
        default void playSound(@NotNull final Sound sound, final double x, final double y, final double z) {
            this.audience().playSound(sound, x, y, z);
        }
        
        default void playSound(@NotNull final Sound sound, final Sound.Emitter emitter) {
            this.audience().playSound(sound, emitter);
        }
        
        default void stopSound(@NotNull final SoundStop stop) {
            this.audience().stopSound(stop);
        }
        
        default void openBook(@NotNull final Book book) {
            this.audience().openBook(book);
        }
        
        default void sendResourcePacks(@NotNull final ResourcePackRequest request) {
            this.audience().sendResourcePacks(request.callback(Audiences.unwrapCallback((Audience)this, this.audience(), request.callback())));
        }
        
        default void removeResourcePacks(@NotNull final Iterable<UUID> ids) {
            this.audience().removeResourcePacks(ids);
        }
        
        default void removeResourcePacks(@NotNull final UUID id, @NotNull final UUID... others) {
            this.audience().removeResourcePacks(id, others);
        }
        
        default void clearResourcePacks() {
            this.audience().clearResourcePacks();
        }
        
        default void showDialog(@NotNull final DialogLike dialog) {
            this.audience().showDialog(dialog);
        }
        
        default void closeDialog() {
            this.audience().closeDialog();
        }
    }
}
