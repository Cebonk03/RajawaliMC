// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.dialog;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import net.kyori.adventure.key.KeyPattern;
import io.papermc.paper.registry.data.InlinedRegistryBuilderProvider;
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.dialog.DialogLike;
import org.bukkit.Keyed;

@ApiStatus.NonExtendable
public interface Dialog extends Keyed, DialogLike
{
    public static final Dialog CUSTOM_OPTIONS = getDialog("custom_options");
    public static final Dialog QUICK_ACTIONS = getDialog("quick_actions");
    public static final Dialog SERVER_LINKS = getDialog("server_links");
    
    @ApiStatus.Experimental
    default Dialog create(final Consumer<RegistryBuilderFactory<Dialog, ? extends DialogRegistryEntry.Builder>> value) {
        return InlinedRegistryBuilderProvider.instance().createDialog(value);
    }
    
    default Dialog getDialog(@KeyPattern.Value final String value) {
        final Registry<Dialog> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.DIALOG);
        return registry.getOrThrow(Key.key("minecraft", value));
    }
    
    @Deprecated(since = "1.21.8", forRemoval = true)
    NamespacedKey getKey();
    
    @Deprecated(since = "1.21.8", forRemoval = true)
    default Key key() {
        return super.key();
    }
}
