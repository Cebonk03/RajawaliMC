// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.bukkit.event.HandlerList;
import io.papermc.paper.dialog.DialogResponseView;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import io.papermc.paper.connection.PlayerCommonConnection;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public abstract class PlayerCustomClickEvent extends Event
{
    private final Key identifier;
    private final PlayerCommonConnection commonConnection;
    
    @ApiStatus.Internal
    protected PlayerCustomClickEvent(final Key identifier, final PlayerCommonConnection commonConnection) {
        this.identifier = identifier;
        this.commonConnection = commonConnection;
    }
    
    public final Key getIdentifier() {
        return this.identifier;
    }
    
    public abstract BinaryTagHolder getTag();
    
    public abstract DialogResponseView getDialogResponseView();
    
    public final PlayerCommonConnection getCommonConnection() {
        return this.commonConnection;
    }
    
    @Override
    public HandlerList getHandlers() {
        return getHandlerList();
    }
    
    public static HandlerList getHandlerList() {
        final class Holder
        {
            private static final HandlerList HANDLER_LIST;
            
            static {
                HANDLER_LIST = new HandlerList();
            }
        }
        return Holder.HANDLER_LIST;
    }
}
