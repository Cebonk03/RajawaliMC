/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.player;

import io.papermc.paper.event.player.PlayerItemGroupCooldownEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerItemCooldownEvent
extends PlayerItemGroupCooldownEvent {
    private final Material type;
    private static transient /* synthetic */ String ekYnCrmwBk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerItemCooldownEvent(Player player, Material type, NamespacedKey cooldownGroup, int cooldown) {
        super(player, cooldownGroup, cooldown);
        this.type = type;
    }

    public Material getType() {
        return this.type;
    }
}

