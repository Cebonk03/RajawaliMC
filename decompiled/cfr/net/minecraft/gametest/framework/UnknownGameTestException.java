/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import net.minecraft.gametest.framework.GameTestException;
import net.minecraft.network.chat.Component;

public class UnknownGameTestException
extends GameTestException {
    private final Throwable reason;
    private static transient /* synthetic */ String VWtBQNdPSB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public UnknownGameTestException(Throwable message) {
        super(message.getMessage());
        this.reason = message;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("test.error.unknown", this.reason.getMessage());
    }
}

