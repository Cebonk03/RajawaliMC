// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public interface ConsumableListener
{
    void onConsume(final Level p0, final LivingEntity p1, final ItemStack p2, final Consumable p3);
    
    default void cancelUsingItem(final ServerPlayer player, final ItemStack stack, final List<Packet<? super ClientGamePacketListener>> collectedPackets) {
    }
}
