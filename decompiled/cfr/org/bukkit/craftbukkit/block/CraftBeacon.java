/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import io.papermc.paper.adventure.PaperAdventure;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.LockCode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Beacon;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class CraftBeacon
extends CraftBlockEntityState<BeaconBlockEntity>
implements Beacon {
    private static transient /* synthetic */ String tINKWbygeZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftBeacon(World world, BeaconBlockEntity blockEntity) {
        super(world, blockEntity);
    }

    protected CraftBeacon(CraftBeacon state, Location location) {
        super(state, location);
    }

    @Override
    public Collection<LivingEntity> getEntitiesInRange() {
        this.ensureNoWorldGeneration();
        BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (blockEntity instanceof BeaconBlockEntity) {
            BeaconBlockEntity beacon = (BeaconBlockEntity)blockEntity;
            List<Player> nms = BeaconBlockEntity.getHumansInRange(beacon.getLevel(), beacon.getBlockPos(), beacon.levels, beacon);
            ArrayList<LivingEntity> bukkit = new ArrayList<LivingEntity>(nms.size());
            for (Player human : nms) {
                bukkit.add(human.getBukkitEntity());
            }
            return bukkit;
        }
        return new ArrayList<LivingEntity>();
    }

    @Override
    public int getTier() {
        return ((BeaconBlockEntity)this.getSnapshot()).levels;
    }

    @Override
    public PotionEffect getPrimaryEffect() {
        return ((BeaconBlockEntity)this.getSnapshot()).getPrimaryEffect();
    }

    @Override
    public void setPrimaryEffect(PotionEffectType effect) {
        ((BeaconBlockEntity)this.getSnapshot()).primaryPower = effect != null ? CraftPotionEffectType.bukkitToMinecraftHolder(effect) : null;
    }

    @Override
    public PotionEffect getSecondaryEffect() {
        return ((BeaconBlockEntity)this.getSnapshot()).getSecondaryEffect();
    }

    @Override
    public void setSecondaryEffect(PotionEffectType effect) {
        ((BeaconBlockEntity)this.getSnapshot()).secondaryPower = effect != null ? CraftPotionEffectType.bukkitToMinecraftHolder(effect) : null;
    }

    @Override
    public net.kyori.adventure.text.Component customName() {
        BeaconBlockEntity beacon = (BeaconBlockEntity)this.getSnapshot();
        return beacon.name != null ? PaperAdventure.asAdventure(beacon.name) : null;
    }

    @Override
    public void customName(net.kyori.adventure.text.Component customName) {
        ((BeaconBlockEntity)this.getSnapshot()).setCustomName(customName != null ? PaperAdventure.asVanilla(customName) : null);
    }

    @Override
    public String getCustomName() {
        BeaconBlockEntity beacon = (BeaconBlockEntity)this.getSnapshot();
        return beacon.name != null ? CraftChatMessage.fromComponent(beacon.name) : null;
    }

    @Override
    public void setCustomName(String name) {
        ((BeaconBlockEntity)this.getSnapshot()).setCustomName(CraftChatMessage.fromStringOrNull(name));
    }

    @Override
    public boolean isLocked() {
        return ((BeaconBlockEntity)this.getSnapshot()).lockKey != LockCode.NO_LOCK;
    }

    @Override
    public String getLock() {
        Optional<Component> customName = ((BeaconBlockEntity)this.getSnapshot()).lockKey.predicate().components().exact().asPatch().get(DataComponents.CUSTOM_NAME);
        return customName != null ? customName.map(CraftChatMessage::fromComponent).orElse("") : "";
    }

    @Override
    public void setLock(String key) {
        if (key == null) {
            ((BeaconBlockEntity)this.getSnapshot()).lockKey = LockCode.NO_LOCK;
        } else {
            DataComponentExactPredicate predicate = DataComponentExactPredicate.builder().expect(DataComponents.CUSTOM_NAME, CraftChatMessage.fromStringOrNull(key)).build();
            ((BeaconBlockEntity)this.getSnapshot()).lockKey = new LockCode(new ItemPredicate(Optional.empty(), MinMaxBounds.Ints.ANY, new DataComponentMatchers(predicate, Collections.emptyMap())));
        }
    }

    @Override
    public void setLockItem(ItemStack key) {
        ((BeaconBlockEntity)this.getSnapshot()).lockKey = key == null ? LockCode.NO_LOCK : new LockCode(CraftItemStack.asCriterionConditionItem(key));
    }

    @Override
    public CraftBeacon copy() {
        return new CraftBeacon(this, null);
    }

    @Override
    public CraftBeacon copy(Location location) {
        return new CraftBeacon(this, location);
    }

    @Override
    public double getEffectRange() {
        return ((BeaconBlockEntity)this.getSnapshot()).getEffectRange();
    }

    @Override
    public void setEffectRange(double range) {
        ((BeaconBlockEntity)this.getSnapshot()).setEffectRange(range);
    }

    @Override
    public void resetEffectRange() {
        ((BeaconBlockEntity)this.getSnapshot()).resetEffectRange();
    }
}

