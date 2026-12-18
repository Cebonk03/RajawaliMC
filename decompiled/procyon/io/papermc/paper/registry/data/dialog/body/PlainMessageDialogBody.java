// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.body;

import org.jetbrains.annotations.Contract;
import net.kyori.adventure.text.Component;

public non-sealed interface PlainMessageDialogBody extends DialogBody
{
    @Contract(pure = true)
    Component contents();
    
    @Contract(pure = true)
    int width();
}
