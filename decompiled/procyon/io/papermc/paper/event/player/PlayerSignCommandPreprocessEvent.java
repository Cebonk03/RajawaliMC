// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.block.sign.Side;
import org.bukkit.block.Sign;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

@NullMarked
public class PlayerSignCommandPreprocessEvent extends PlayerCommandPreprocessEvent
{
    private final Sign sign;
    private final Side side;
    
    @ApiStatus.Internal
    public PlayerSignCommandPreprocessEvent(final Player player, final String message, final Set<Player> recipients, final Sign sign, final Side side) {
        super(player, message, recipients);
        this.sign = sign;
        this.side = side;
    }
    
    public Sign getSign() {
        return this.sign;
    }
    
    public Side getSide() {
        return this.side;
    }
}
