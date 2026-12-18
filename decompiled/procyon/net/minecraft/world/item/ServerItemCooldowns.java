// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import io.papermc.paper.event.player.PlayerItemGroupCooldownEvent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import org.bukkit.entity.Player;
import io.papermc.paper.event.player.PlayerItemCooldownEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public class ServerItemCooldowns extends ItemCooldowns
{
    private final ServerPlayer player;
    
    public ServerItemCooldowns(final ServerPlayer player) {
        this.player = player;
    }
    
    private int getCurrentCooldown(final Identifier groupId) {
        final CooldownInstance cooldownInstance = super.cooldowns.get(groupId);
        if (cooldownInstance == null) {
            return 0;
        }
        return Math.max(0, cooldownInstance.endTime() - super.tickCount);
    }
    
    @Override
    public void addCooldown(final ItemStack item, final int duration) {
        final Identifier cooldownGroup = this.getCooldownGroup(item);
        final PlayerItemCooldownEvent event = new PlayerItemCooldownEvent(this.player.getBukkitEntity(), CraftItemType.minecraftToBukkit(item.getItem()), CraftNamespacedKey.fromMinecraft(cooldownGroup), duration);
        if (event.callEvent()) {
            this.addCooldown(cooldownGroup, event.getCooldown(), false);
        }
        else {
            this.player.connection.send(new ClientboundCooldownPacket(cooldownGroup, this.getCurrentCooldown(cooldownGroup)));
        }
    }
    
    @Override
    public void addCooldown(final Identifier groupId, int duration, final boolean callEvent) {
        if (callEvent) {
            final PlayerItemGroupCooldownEvent event = new PlayerItemGroupCooldownEvent(this.player.getBukkitEntity(), CraftNamespacedKey.fromMinecraft(groupId), duration);
            if (!event.callEvent()) {
                this.player.connection.send(new ClientboundCooldownPacket(groupId, this.getCurrentCooldown(groupId)));
                return;
            }
            duration = event.getCooldown();
        }
        super.addCooldown(groupId, duration, false);
    }
    
    @Override
    protected void onCooldownStarted(final Identifier group, final int cooldown) {
        super.onCooldownStarted(group, cooldown);
        this.player.connection.send(new ClientboundCooldownPacket(group, cooldown));
    }
    
    @Override
    protected void onCooldownEnded(final Identifier group) {
        super.onCooldownEnded(group);
        this.player.connection.send(new ClientboundCooldownPacket(group, 0));
    }
}
