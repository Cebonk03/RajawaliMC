// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import com.google.common.base.Preconditions;
import net.minecraft.Optionull;
import net.minecraft.world.entity.EntityReference;
import java.util.UUID;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Animals;

public class CraftAnimals extends CraftAgeable implements Animals
{
    public CraftAnimals(final CraftServer server, final Animal entity) {
        super(server, entity);
    }
    
    @Override
    public Animal getHandle() {
        return (Animal)super.entity;
    }
    
    @Override
    public UUID getBreedCause() {
        return Optionull.map(this.getHandle().loveCause, EntityReference::getUUID);
    }
    
    @Override
    public void setBreedCause(final UUID uuid) {
        this.getHandle().loveCause = ((uuid == null) ? null : EntityReference.of(uuid));
    }
    
    @Override
    public boolean isLoveMode() {
        return this.getHandle().isInLove();
    }
    
    @Override
    public void setLoveModeTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"Love mode ticks must be positive or 0");
        this.getHandle().setInLoveTime(ticks);
    }
    
    @Override
    public int getLoveModeTicks() {
        return this.getHandle().inLove;
    }
    
    @Override
    public boolean isBreedItem(final ItemStack itemStack) {
        return this.getHandle().isFood(CraftItemStack.asNMSCopy(itemStack));
    }
    
    @Override
    public boolean isBreedItem(final Material material) {
        return this.isBreedItem(new ItemStack(material));
    }
}
