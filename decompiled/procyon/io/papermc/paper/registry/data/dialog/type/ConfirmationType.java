// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.type;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.data.dialog.ActionButton;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public non-sealed interface ConfirmationType extends DialogType
{
    @Contract(pure = true)
    ActionButton yesButton();
    
    @Contract(pure = true)
    ActionButton noButton();
}
