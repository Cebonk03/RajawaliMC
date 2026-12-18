// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public class BufferedCommandSender implements MessageCommandSender
{
    private final StringBuffer buffer;
    
    public BufferedCommandSender() {
        this.buffer = new StringBuffer();
    }
    
    @Override
    public void sendMessage(@NotNull final String message) {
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
