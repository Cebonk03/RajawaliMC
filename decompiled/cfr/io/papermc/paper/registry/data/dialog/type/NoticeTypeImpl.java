/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.data.dialog.type;

import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.type.NoticeType;
import net.kyori.adventure.text.Component;

public record NoticeTypeImpl(ActionButton action) implements NoticeType
{
    public static final ActionButton DEFAULT_ACTION = ActionButton.builder(Component.translatable("gui.ok")).build();
    private static transient /* synthetic */ String nhstDuWtpJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public NoticeTypeImpl() {
        this(DEFAULT_ACTION);
    }
}

