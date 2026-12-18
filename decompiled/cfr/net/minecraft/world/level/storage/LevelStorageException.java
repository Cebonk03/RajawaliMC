/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage;

import net.minecraft.network.chat.Component;

public class LevelStorageException
extends RuntimeException {
    private final Component messageComponent;
    private static transient /* synthetic */ String FzgzwavChK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LevelStorageException(Component messageComponent) {
        super(messageComponent.getString());
        this.messageComponent = messageComponent;
    }

    public Component getMessageComponent() {
        return this.messageComponent;
    }
}

