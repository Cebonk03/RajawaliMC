/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;

@ApiStatus.NonExtendable
public non-sealed interface ConfirmationType
extends DialogType {
    @Contract(pure=true)
    public ActionButton yesButton();

    @Contract(pure=true)
    public ActionButton noButton();
}

