// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import org.bukkit.inventory.ItemStack;
import io.papermc.paper.event.player.PlayerMapFilledEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EmptyMapItem extends Item
{
    public EmptyMapItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        final net.minecraft.world.item.ItemStack itemInHand = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.SUCCESS;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        final ItemStack emptyMap = itemInHand.asBukkitCopy();
        itemInHand.consume(1, player);
        player.awardStat(Stats.ITEM_USED.get(this));
        serverLevel.playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0f, 1.0f);
        net.minecraft.world.item.ItemStack itemStack = MapItem.create(serverLevel, player.getBlockX(), player.getBlockZ(), (byte)0, true, false);
        final PlayerMapFilledEvent event = new PlayerMapFilledEvent((org.bukkit.entity.Player)player.getBukkitEntity(), emptyMap, CraftItemStack.asCraftMirror(itemStack));
        event.callEvent();
        itemStack = CraftItemStack.unwrap(event.getCreatedMap());
        if (itemInHand.isEmpty()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(itemStack);
        }
        if (!player.getInventory().add(itemStack.copy())) {
            player.drop(itemStack, false);
        }
        return InteractionResult.SUCCESS;
    }
}
