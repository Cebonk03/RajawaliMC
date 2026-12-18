/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.component;

import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;

public interface ConsumableListener {
    public void onConsume(Level var1, LivingEntity var2, ItemStack var3, Consumable var4);

    default public void cancelUsingItem(ServerPlayer player, ItemStack stack, List<Packet<? super ClientGamePacketListener>> collectedPackets) {
    }
}

