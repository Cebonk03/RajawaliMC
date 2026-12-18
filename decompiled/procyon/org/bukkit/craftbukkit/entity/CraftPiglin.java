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
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.inventory.Inventory;
import java.util.Collections;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Set;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Piglin;

public class CraftPiglin extends CraftPiglinAbstract implements Piglin, CraftRangedEntity<net.minecraft.world.entity.monster.piglin.Piglin>
{
    public CraftPiglin(final CraftServer server, final net.minecraft.world.entity.monster.piglin.Piglin entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.piglin.Piglin getHandle() {
        return (net.minecraft.world.entity.monster.piglin.Piglin)super.entity;
    }
    
    @Override
    public boolean isAbleToHunt() {
        return this.getHandle().cannotHunt;
    }
    
    @Override
    public void setIsAbleToHunt(final boolean flag) {
        this.getHandle().cannotHunt = flag;
    }
    
    @Override
    public boolean addBarterMaterial(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"material cannot be null");
        final Item item = CraftItemType.bukkitToMinecraft(material);
        return this.getHandle().allowedBarterItems.add(item);
    }
    
    @Override
    public boolean removeBarterMaterial(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"material cannot be null");
        final Item item = CraftItemType.bukkitToMinecraft(material);
        return this.getHandle().allowedBarterItems.remove(item);
    }
    
    @Override
    public boolean addMaterialOfInterest(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"material cannot be null");
        final Item item = CraftItemType.bukkitToMinecraft(material);
        return this.getHandle().interestItems.add(item);
    }
    
    @Override
    public boolean removeMaterialOfInterest(final Material material) {
        Preconditions.checkArgument(material != null, (Object)"material cannot be null");
        final Item item = CraftItemType.bukkitToMinecraft(material);
        return this.getHandle().interestItems.remove(item);
    }
    
    @Override
    public Set<Material> getInterestList() {
        return Collections.unmodifiableSet((Set<? extends Material>)this.getHandle().interestItems.stream().map((Function<? super Object, ?>)CraftItemType::minecraftToBukkit).collect((Collector<? super Object, ?, Set<? extends T>>)Collectors.toSet()));
    }
    
    @Override
    public Set<Material> getBarterList() {
        return Collections.unmodifiableSet((Set<? extends Material>)this.getHandle().allowedBarterItems.stream().map((Function<? super Object, ?>)CraftItemType::minecraftToBukkit).collect((Collector<? super Object, ?, Set<? extends T>>)Collectors.toSet()));
    }
    
    @Override
    public Inventory getInventory() {
        return new CraftInventory(this.getHandle().inventory);
    }
    
    @Override
    public void setChargingCrossbow(final boolean chargingCrossbow) {
        this.getHandle().setChargingCrossbow(chargingCrossbow);
    }
    
    @Override
    public boolean isChargingCrossbow() {
        return this.getHandle().isChargingCrossbow();
    }
    
    @Override
    public void setDancing(final boolean dancing) {
        if (dancing) {
            this.getHandle().getBrain().setMemory(MemoryModuleType.DANCING, true);
            this.getHandle().getBrain().setMemory(MemoryModuleType.CELEBRATE_LOCATION, this.getHandle().getOnPos());
        }
        else {
            this.getHandle().getBrain().eraseMemory(MemoryModuleType.DANCING);
            this.getHandle().getBrain().eraseMemory(MemoryModuleType.CELEBRATE_LOCATION);
        }
    }
    
    @Override
    public void setDancing(final long duration) {
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.DANCING, true, duration);
        this.getHandle().getBrain().setMemoryWithExpiry(MemoryModuleType.CELEBRATE_LOCATION, this.getHandle().getOnPos(), duration);
    }
    
    @Override
    public boolean isDancing() {
        return this.getHandle().isDancing();
    }
}
