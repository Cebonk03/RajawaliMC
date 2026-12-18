// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.data.dialog.DialogRegistryEntry;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.PaperRegistryBuilderFactory;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.util.Conversions;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;

public final class InlinedRegistryBuilderProviderImpl implements InlinedRegistryBuilderProvider
{
    @Override
    public MusicInstrument createInstrument(final Consumer<RegistryBuilderFactory<MusicInstrument, ? extends InstrumentRegistryEntry.Builder>> value) {
        return Conversions.global().createApiInstanceFromBuilder(RegistryKey.INSTRUMENT, (Consumer<? super PaperRegistryBuilderFactory<Object, MusicInstrument, PaperRegistryBuilder>>)value);
    }
    
    @Override
    public Dialog createDialog(final Consumer<RegistryBuilderFactory<Dialog, ? extends DialogRegistryEntry.Builder>> value) {
        return Conversions.global().createApiInstanceFromBuilder(RegistryKey.DIALOG, (Consumer<? super PaperRegistryBuilderFactory<Object, Dialog, PaperRegistryBuilder>>)value);
    }
}
