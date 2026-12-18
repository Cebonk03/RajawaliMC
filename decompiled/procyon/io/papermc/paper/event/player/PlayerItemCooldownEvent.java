// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.Material;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerItemCooldownEvent extends PlayerItemGroupCooldownEvent
{
    private final Material type;
    
    @ApiStatus.Internal
    public PlayerItemCooldownEvent(final Player player, final Material type, final NamespacedKey cooldownGroup, final int cooldown) {
        super(player, cooldownGroup, cooldown);
        this.type = type;
    }
    
    public Material getType() {
        return this.type;
    }
}
