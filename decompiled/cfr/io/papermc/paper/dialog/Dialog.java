/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.dialog;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.InlinedRegistryBuilderProvider;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import java.util.function.Consumer;
import net.kyori.adventure.dialog.DialogLike;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface Dialog
extends Keyed,
DialogLike {
    public static final Dialog CUSTOM_OPTIONS = Dialog.getDialog("custom_options");
    public static final Dialog QUICK_ACTIONS = Dialog.getDialog("quick_actions");
    public static final Dialog SERVER_LINKS = Dialog.getDialog("server_links");

    @ApiStatus.Experimental
    public static Dialog create(Consumer<RegistryBuilderFactory<Dialog, ? extends DialogRegistryEntry.Builder>> value) {
        return InlinedRegistryBuilderProvider.instance().createDialog(value);
    }

    private static Dialog getDialog(@KeyPattern.Value String value) {
        Registry<Dialog> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.DIALOG);
        return registry.getOrThrow(Key.key("minecraft", value));
    }

    @Override
    @Deprecated(since="1.21.8", forRemoval=true)
    public NamespacedKey getKey();

    @Override
    @Deprecated(since="1.21.8", forRemoval=true)
    default public Key key() {
        return Keyed.super.key();
    }
}

