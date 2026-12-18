/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.action;

import io.papermc.paper.dialog.DialogResponseView;
import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.ApiStatus;

@FunctionalInterface
public interface DialogActionCallback {
    @ApiStatus.OverrideOnly
    public void accept(DialogResponseView var1, Audience var2);
}

