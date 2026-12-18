// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import java.util.Collections;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.component.DataComponentExactPredicate;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.LockCode;
import org.bukkit.craftbukkit.util.CraftChatMessage;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffect;
import java.util.Iterator;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import org.bukkit.entity.LivingEntity;
import java.util.Collection;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Beacon;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;

public class CraftBeacon extends CraftBlockEntityState<BeaconBlockEntity> implements Beacon
{
    public CraftBeacon(final World world, final BeaconBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftBeacon(final CraftBeacon state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Collection<LivingEntity> getEntitiesInRange() {
        this.ensureNoWorldGeneration();
        final BlockEntity blockEntity = this.getBlockEntityFromWorld();
        if (blockEntity instanceof final BeaconBlockEntity beacon) {
            final Collection<Player> nms = BeaconBlockEntity.getHumansInRange(beacon.getLevel(), beacon.getBlockPos(), beacon.levels, beacon);
            final Collection<LivingEntity> bukkit = new ArrayList<LivingEntity>(nms.size());
            for (final Player human : nms) {
                bukkit.add(human.getBukkitEntity());
            }
            return bukkit;
        }
        return new ArrayList<LivingEntity>();
    }
    
    @Override
    public int getTier() {
        return this.getSnapshot().levels;
    }
    
    @Override
    public PotionEffect getPrimaryEffect() {
        return this.getSnapshot().getPrimaryEffect();
    }
    
    @Override
    public void setPrimaryEffect(final PotionEffectType effect) {
        this.getSnapshot().primaryPower = ((effect != null) ? CraftPotionEffectType.bukkitToMinecraftHolder(effect) : null);
    }
    
    @Override
    public PotionEffect getSecondaryEffect() {
        return this.getSnapshot().getSecondaryEffect();
    }
    
    @Override
    public void setSecondaryEffect(final PotionEffectType effect) {
        this.getSnapshot().secondaryPower = ((effect != null) ? CraftPotionEffectType.bukkitToMinecraftHolder(effect) : null);
    }
    
    @Override
    public Component customName() {
        final BeaconBlockEntity beacon = this.getSnapshot();
        return (beacon.name != null) ? PaperAdventure.asAdventure(beacon.name) : null;
    }
    
    @Override
    public void customName(final Component customName) {
        this.getSnapshot().setCustomName((customName != null) ? PaperAdventure.asVanilla(customName) : null);
    }
    
    @Override
    public String getCustomName() {
        final BeaconBlockEntity beacon = this.getSnapshot();
        return (beacon.name != null) ? CraftChatMessage.fromComponent(beacon.name) : null;
    }
    
    @Override
    public void setCustomName(final String name) {
        this.getSnapshot().setCustomName(CraftChatMessage.fromStringOrNull(name));
    }
    
    @Override
    public boolean isLocked() {
        return this.getSnapshot().lockKey != LockCode.NO_LOCK;
    }
    
    @Override
    public String getLock() {
        final Optional<? extends net.minecraft.network.chat.Component> customName = (Optional<? extends net.minecraft.network.chat.Component>)this.getSnapshot().lockKey.predicate().components().exact().asPatch().get((DataComponentType<?>)DataComponents.CUSTOM_NAME);
        return (customName != null) ? customName.map((Function<? super net.minecraft.network.chat.Component, ? extends String>)CraftChatMessage::fromComponent).orElse("") : "";
    }
    
    @Override
    public void setLock(final String key) {
        if (key == null) {
            this.getSnapshot().lockKey = LockCode.NO_LOCK;
        }
        else {
            final DataComponentExactPredicate predicate = DataComponentExactPredicate.builder().expect(DataComponents.CUSTOM_NAME, CraftChatMessage.fromStringOrNull(key)).build();
            this.getSnapshot().lockKey = new LockCode(new ItemPredicate(Optional.empty(), MinMaxBounds.Ints.ANY, new DataComponentMatchers(predicate, Collections.emptyMap())));
        }
    }
    
    @Override
    public void setLockItem(final ItemStack key) {
        if (key == null) {
            this.getSnapshot().lockKey = LockCode.NO_LOCK;
        }
        else {
            this.getSnapshot().lockKey = new LockCode(CraftItemStack.asCriterionConditionItem(key));
        }
    }
    
    @Override
    public CraftBeacon copy() {
        return new CraftBeacon(this, null);
    }
    
    @Override
    public CraftBeacon copy(final Location location) {
        return new CraftBeacon(this, location);
    }
    
    @Override
    public double getEffectRange() {
        return this.getSnapshot().getEffectRange();
    }
    
    @Override
    public void setEffectRange(final double range) {
        this.getSnapshot().setEffectRange(range);
    }
    
    @Override
    public void resetEffectRange() {
        this.getSnapshot().resetEffectRange();
    }
}
