/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import io.papermc.paper.event.player.PlayerItemCooldownEvent;
import io.papermc.paper.event.player.PlayerItemGroupCooldownEvent;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;

public class ServerItemCooldowns
extends ItemCooldowns {
    private final ServerPlayer player;
    private static transient /* synthetic */ String iXRQWXxUSz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerItemCooldowns(ServerPlayer player) {
        this.player = player;
    }

    private int getCurrentCooldown(Identifier groupId) {
        ItemCooldowns.CooldownInstance cooldownInstance = this.cooldowns.get(groupId);
        if (cooldownInstance == null) {
            return 0;
        }
        return Math.max(0, cooldownInstance.endTime() - this.tickCount);
    }

    @Override
    public void addCooldown(ItemStack item, int duration) {
        Identifier cooldownGroup = this.getCooldownGroup(item);
        PlayerItemCooldownEvent event = new PlayerItemCooldownEvent(this.player.getBukkitEntity(), CraftItemType.minecraftToBukkit(item.getItem()), CraftNamespacedKey.fromMinecraft(cooldownGroup), duration);
        if (event.callEvent()) {
            this.addCooldown(cooldownGroup, event.getCooldown(), false);
        } else {
            this.player.connection.send(new ClientboundCooldownPacket(cooldownGroup, this.getCurrentCooldown(cooldownGroup)));
        }
    }

    @Override
    public void addCooldown(Identifier groupId, int duration, boolean callEvent) {
        if (callEvent) {
            PlayerItemGroupCooldownEvent event = new PlayerItemGroupCooldownEvent(this.player.getBukkitEntity(), CraftNamespacedKey.fromMinecraft(groupId), duration);
            if (!event.callEvent()) {
                this.player.connection.send(new ClientboundCooldownPacket(groupId, this.getCurrentCooldown(groupId)));
                return;
            }
            duration = event.getCooldown();
        }
        super.addCooldown(groupId, duration, false);
    }

    @Override
    protected void onCooldownStarted(Identifier group, int cooldown) {
        super.onCooldownStarted(group, cooldown);
        this.player.connection.send(new ClientboundCooldownPacket(group, cooldown));
    }

    @Override
    protected void onCooldownEnded(Identifier group) {
        super.onCooldownEnded(group);
        this.player.connection.send(new ClientboundCooldownPacket(group, 0));
    }
}

