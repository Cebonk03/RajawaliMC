// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import java.util.UUID;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffects;
import com.google.common.base.Preconditions;
import org.bukkit.entity.Villager;
import net.minecraft.world.entity.monster.zombie.Zombie;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ZombieVillager;

public class CraftVillagerZombie extends CraftZombie implements ZombieVillager
{
    public CraftVillagerZombie(final CraftServer server, final net.minecraft.world.entity.monster.zombie.ZombieVillager entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.zombie.ZombieVillager getHandle() {
        return (net.minecraft.world.entity.monster.zombie.ZombieVillager)super.entity;
    }
    
    @Override
    public Villager.Profession getVillagerProfession() {
        return CraftVillager.CraftProfession.minecraftHolderToBukkit(this.getHandle().getVillagerData().profession());
    }
    
    @Override
    public void setVillagerProfession(final Villager.Profession profession) {
        Preconditions.checkArgument(profession != null, (Object)"Villager.Profession cannot be null");
        this.getHandle().setVillagerData(this.getHandle().getVillagerData().withProfession(CraftVillager.CraftProfession.bukkitToMinecraftHolder(profession)));
    }
    
    @Override
    public Villager.Type getVillagerType() {
        return CraftVillager.CraftType.minecraftHolderToBukkit(this.getHandle().getVillagerData().type());
    }
    
    @Override
    public void setVillagerType(final Villager.Type type) {
        Preconditions.checkArgument(type != null, (Object)"Villager.Type cannot be null");
        this.getHandle().setVillagerData(this.getHandle().getVillagerData().withType(CraftVillager.CraftType.bukkitToMinecraftHolder(type)));
    }
    
    @Override
    public boolean isConverting() {
        return this.getHandle().isConverting();
    }
    
    @Override
    public int getConversionTime() {
        Preconditions.checkState(this.isConverting(), (Object)"Entity not converting");
        return this.getHandle().villagerConversionTime;
    }
    
    @Override
    public void setConversionTime(final int time) {
        this.setConversionTime(time, true);
    }
    
    @Override
    public void setConversionTime(final int time, final boolean broadcastEntityEvent) {
        if (time < 0) {
            this.getHandle().villagerConversionTime = -1;
            this.getHandle().getEntityData().set(net.minecraft.world.entity.monster.zombie.ZombieVillager.DATA_CONVERTING_ID, false);
            this.getHandle().conversionStarter = null;
            this.getHandle().removeEffect(MobEffects.STRENGTH, EntityPotionEffectEvent.Cause.CONVERSION);
        }
        else {
            this.getHandle().startConverting(null, time, broadcastEntityEvent);
        }
    }
    
    @Override
    public OfflinePlayer getConversionPlayer() {
        return (this.getHandle().conversionStarter == null) ? null : Bukkit.getOfflinePlayer(this.getHandle().conversionStarter);
    }
    
    @Override
    public void setConversionPlayer(final OfflinePlayer conversionPlayer) {
        if (!this.isConverting()) {
            return;
        }
        this.getHandle().conversionStarter = ((conversionPlayer == null) ? null : conversionPlayer.getUniqueId());
    }
}
