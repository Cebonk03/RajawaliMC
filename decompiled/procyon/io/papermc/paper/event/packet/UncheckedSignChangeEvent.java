// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.packet;

import java.util.Collections;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import java.util.List;
import org.bukkit.block.sign.Side;
import io.papermc.paper.math.BlockPosition;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
@ApiStatus.Experimental
public class UncheckedSignChangeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BlockPosition editedBlockPosition;
    private final Side side;
    private final List<Component> lines;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public UncheckedSignChangeEvent(final Player editor, final BlockPosition editedBlockPosition, final Side side, final List<Component> lines) {
        super(editor);
        this.editedBlockPosition = editedBlockPosition;
        this.side = side;
        this.lines = lines;
    }
    
    public BlockPosition getEditedBlockPosition() {
        return this.editedBlockPosition;
    }
    
    public Side getSide() {
        return this.side;
    }
    
    public List<Component> lines() {
        return Collections.unmodifiableList((List<? extends Component>)this.lines);
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return UncheckedSignChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return UncheckedSignChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
