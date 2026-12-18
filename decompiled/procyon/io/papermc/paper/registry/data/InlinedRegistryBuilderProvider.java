// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import io.papermc.paper.dialog.Dialog;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import java.util.ServiceLoader;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
@ApiStatus.NonExtendable
public interface InlinedRegistryBuilderProvider
{
    default InlinedRegistryBuilderProvider instance() {
        final class Holder
        {
            static final Optional<InlinedRegistryBuilderProvider> INSTANCE;
            
            static {
                INSTANCE = ServiceLoader.load(InlinedRegistryBuilderProvider.class, InlinedRegistryBuilderProvider.class.getClassLoader()).findFirst();
            }
        }
        
        return Holder.INSTANCE.orElseThrow();
    }
    
    MusicInstrument createInstrument(final Consumer<RegistryBuilderFactory<MusicInstrument, ? extends InstrumentRegistryEntry.Builder>> p0);
    
    Dialog createDialog(final Consumer<RegistryBuilderFactory<Dialog, ? extends DialogRegistryEntry.Builder>> p0);
}
