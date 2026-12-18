/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.ServerLinksType;
import org.jspecify.annotations.Nullable;

public record ServerLinksTypeImpl(@Nullable ActionButton exitAction, int columns, int buttonWidth) implements ServerLinksType
{
    private static transient /* synthetic */ String BzDspnBncl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerLinksTypeImpl(@Nullable ActionButton exitAction, int columns, int buttonWidth) {
        Preconditions.checkArgument(columns > 0, "columns must be greater than 0");
        Preconditions.checkArgument(buttonWidth >= 1 && buttonWidth <= 1024, "buttonWidth must be between 1 and 1024");
    }
}

