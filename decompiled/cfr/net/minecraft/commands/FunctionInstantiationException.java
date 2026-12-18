/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import net.minecraft.network.chat.Component;

public class FunctionInstantiationException
extends Exception {
    private final Component messageComponent;
    private static transient /* synthetic */ String ZrREqQotOp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public FunctionInstantiationException(Component messageComponent) {
        super(messageComponent.getString());
        this.messageComponent = messageComponent;
    }

    public Component messageComponent() {
        return this.messageComponent;
    }
}

