// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog;

import io.papermc.paper.registry.set.RegistryValueSetBuilder;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface DialogRegistryEntry
{
    @Contract(pure = true)
    DialogBase base();
    
    @Contract(pure = true)
    DialogType type();
    
    @ApiStatus.NonExtendable
    public interface Builder extends DialogRegistryEntry, RegistryBuilder<Dialog>
    {
        @Contract(value = "-> new", pure = true)
        RegistryValueSetBuilder<Dialog, Builder> registryValueSet();
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder base(final DialogBase p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder type(final DialogType p0);
    }
}
