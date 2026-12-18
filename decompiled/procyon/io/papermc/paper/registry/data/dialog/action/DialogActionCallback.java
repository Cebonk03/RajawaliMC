// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data.dialog.action;

import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.dialog.DialogResponseView;

@FunctionalInterface
public interface DialogActionCallback
{
    @ApiStatus.OverrideOnly
    void accept(final DialogResponseView p0, final Audience p1);
}
