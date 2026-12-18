/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import org.bukkit.command.MessageCommandSender;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public class BufferedCommandSender
implements MessageCommandSender {
    private final StringBuffer buffer = new StringBuffer();
    private static transient /* synthetic */ String jrXslbRKKt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void sendMessage(@NotNull String message) {
        this.buffer.append(message);
        this.buffer.append("\n");
    }

    @NotNull
    public String getBuffer() {
        return this.buffer.toString();
    }

    public void reset() {
        this.buffer.setLength(0);
    }
}

