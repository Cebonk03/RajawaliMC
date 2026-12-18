/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.body;

import io.papermc.paper.registry.data.dialog.body.DialogBody;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Range;

public non-sealed interface PlainMessageDialogBody
extends DialogBody {
    @Contract(pure=true)
    public Component contents();

    @Contract(pure=true)
    public @Range(from=1L, to=1024L) int width();
}

