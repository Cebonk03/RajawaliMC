/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item;

import io.papermc.paper.event.player.PlayerMapFilledEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.entity.Player;

public class EmptyMapItem
extends Item {
    private static transient /* synthetic */ String ajEiBmlYte = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EmptyMapItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        ItemStack itemInHand = player.getItemInHand(hand);
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            org.bukkit.inventory.ItemStack emptyMap = itemInHand.asBukkitCopy();
            itemInHand.consume(1, player);
            player.awardStat(Stats.ITEM_USED.get(this));
            serverLevel.playSound(null, player, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, player.getSoundSource(), 1.0f, 1.0f);
            ItemStack itemStack = MapItem.create(serverLevel, player.getBlockX(), player.getBlockZ(), (byte)0, true, false);
            PlayerMapFilledEvent event = new PlayerMapFilledEvent((Player)((Object)player.getBukkitEntity()), emptyMap, CraftItemStack.asCraftMirror(itemStack));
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
        return InteractionResult.SUCCESS;
    }
}

