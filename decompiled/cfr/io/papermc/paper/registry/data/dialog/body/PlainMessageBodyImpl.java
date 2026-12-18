/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.body;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.body.PlainMessageDialogBody;
import net.kyori.adventure.text.Component;

public record PlainMessageBodyImpl(Component contents, int width) implements PlainMessageDialogBody
{
    private static transient /* synthetic */ String yxEghQxHSL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PlainMessageBodyImpl {
        Preconditions.checkArgument(width >= 1 && width <= 1024, "Width must be between 1 and 1024");
    }

    public PlainMessageBodyImpl(Component contents) {
        this(contents, 200);
    }
}

