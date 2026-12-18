/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.action;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import net.kyori.adventure.text.event.ClickEvent;

public record StaticActionImpl(ClickEvent value) implements DialogAction.StaticAction
{
    private static transient /* synthetic */ String ipPKpXwxBE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public StaticActionImpl {
        Preconditions.checkArgument(value.action().readable() || value.action() == ClickEvent.Action.SHOW_DIALOG, "action must be readable or show_dialog");
    }
}

