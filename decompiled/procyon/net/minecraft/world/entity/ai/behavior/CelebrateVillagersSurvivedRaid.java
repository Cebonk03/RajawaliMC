// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.item.component.Fireworks;
import java.util.List;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.util.Util;
import net.minecraft.world.item.DyeColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.npc.villager.Villager;

public class CelebrateVillagersSurvivedRaid extends Behavior<Villager>
{
    private Raid currentRaid;
    
    public CelebrateVillagersSurvivedRaid(final int minDuration, final int maxDuration) {
        super(ImmutableMap.of(), minDuration, maxDuration);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        final BlockPos blockPos = owner.blockPosition();
        this.currentRaid = level.getRaidAt(blockPos);
        return this.currentRaid != null && this.currentRaid.isVictory() && MoveToSkySeeingSpot.hasNoBlocksAbove(level, owner, blockPos);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.currentRaid != null && !this.currentRaid.isStopped();
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        this.currentRaid = null;
        entity.getBrain().updateActivityFromSchedule(level.environmentAttributes(), level.getGameTime(), entity.position());
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        final RandomSource random = owner.getRandom();
        if (random.nextInt(100) == 0) {
            owner.playCelebrateSound();
        }
        if (random.nextInt(200) == 0 && MoveToSkySeeingSpot.hasNoBlocksAbove(level, owner, owner.blockPosition())) {
            final DyeColor dyeColor = Util.getRandom(DyeColor.values(), random);
            final int randomInt = random.nextInt(3);
            final ItemStack firework = this.getFirework(dyeColor, randomInt);
            Projectile.spawnProjectile(new FireworkRocketEntity(owner.level(), owner, owner.getX(), owner.getEyeY(), owner.getZ(), firework), level, firework);
        }
    }
    
    private ItemStack getFirework(final DyeColor color, final int flightTime) {
        final ItemStack itemStack = new ItemStack(Items.FIREWORK_ROCKET);
        itemStack.set(DataComponents.FIREWORKS, new Fireworks((byte)flightTime, List.of(new FireworkExplosion(FireworkExplosion.Shape.BURST, IntList.of(color.getFireworkColor()), IntList.of(), false, false))));
        return itemStack;
    }
}
