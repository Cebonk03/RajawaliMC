/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.gametest.framework;

import net.minecraft.gametest.framework.GameTestException;
import net.minecraft.network.chat.Component;

public class GameTestAssertException
extends GameTestException {
    protected final Component message;
    protected final int tick;
    private static transient /* synthetic */ String COALmMJBBw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public GameTestAssertException(Component message, int tick) {
        super(message.getString());
        this.message = message;
        this.tick = tick;
    }

    @Override
    public Component getDescription() {
        return Component.translatable("test.error.tick", this.message, this.tick);
    }

    @Override
    public String getMessage() {
        return this.getDescription().getString();
    }
}

