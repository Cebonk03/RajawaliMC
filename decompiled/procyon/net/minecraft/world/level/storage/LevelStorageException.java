// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage;

import net.minecraft.network.chat.Component;

public class LevelStorageException extends RuntimeException
{
    private final Component messageComponent;
    
    public LevelStorageException(final Component messageComponent) {
        super(messageComponent.getString());
        this.messageComponent = messageComponent;
    }
    
    public Component getMessageComponent() {
        return this.messageComponent;
    }
}
