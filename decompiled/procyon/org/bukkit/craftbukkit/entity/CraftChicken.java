// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.chicken.ChickenVariant;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Chicken;

@NullMarked
public class CraftChicken extends CraftAnimals implements Chicken
{
    public CraftChicken(final CraftServer server, final net.minecraft.world.entity.animal.chicken.Chicken entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.chicken.Chicken getHandle() {
        return (net.minecraft.world.entity.animal.chicken.Chicken)super.entity;
    }
    
    @Override
    public Variant getVariant() {
        return CraftVariant.minecraftHolderToBukkit(this.getHandle().getVariant());
    }
    
    @Override
    public void setVariant(final Variant variant) {
        Preconditions.checkArgument(variant != null, (Object)"variant cannot be null");
        this.getHandle().setVariant(CraftVariant.bukkitToMinecraftHolder(variant));
    }
    
    @Override
    public boolean isChickenJockey() {
        return this.getHandle().isChickenJockey();
    }
    
    @Override
    public void setIsChickenJockey(final boolean isChickenJockey) {
        this.getHandle().setChickenJockey(isChickenJockey);
    }
    
    @Override
    public int getEggLayTime() {
        return this.getHandle().eggTime;
    }
    
    @Override
    public void setEggLayTime(final int eggLayTime) {
        this.getHandle().eggTime = eggLayTime;
    }
    
    public static class CraftVariant extends HolderableBase<ChickenVariant> implements Variant
    {
        public static Variant minecraftHolderToBukkit(final net.minecraft.core.Holder<ChickenVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.CHICKEN_VARIANT);
        }
        
        public static net.minecraft.core.Holder<ChickenVariant> bukkitToMinecraftHolder(final Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftVariant(final net.minecraft.core.Holder<ChickenVariant> holder) {
            super(holder);
        }
    }
}
