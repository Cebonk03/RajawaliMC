// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.pig.PigVariant;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.Material;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Pig;

@NullMarked
public class CraftPig extends CraftAnimals implements Pig
{
    public CraftPig(final CraftServer server, final net.minecraft.world.entity.animal.pig.Pig entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.pig.Pig getHandle() {
        return (net.minecraft.world.entity.animal.pig.Pig)super.entity;
    }
    
    @Override
    public boolean hasSaddle() {
        return this.getHandle().isSaddled();
    }
    
    @Override
    public void setSaddle(final boolean saddled) {
        this.getHandle().setItemSlot(EquipmentSlot.SADDLE, saddled ? new ItemStack(Items.SADDLE) : ItemStack.EMPTY);
    }
    
    @Override
    public int getBoostTicks() {
        return this.getHandle().steering.boosting ? this.getHandle().steering.boostTimeTotal() : 0;
    }
    
    @Override
    public void setBoostTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be >= 0");
        this.getHandle().steering.setBoostTicks(ticks);
    }
    
    @Override
    public int getCurrentBoostTicks() {
        return this.getHandle().steering.boosting ? this.getHandle().steering.boostTime : 0;
    }
    
    @Override
    public void setCurrentBoostTicks(final int ticks) {
        if (!this.getHandle().steering.boosting) {
            return;
        }
        final int max = this.getHandle().steering.boostTimeTotal();
        Preconditions.checkArgument(ticks >= 0 && ticks <= max, "boost ticks must not exceed 0 or %s (inclusive)", max);
        this.getHandle().steering.boostTime = ticks;
    }
    
    @Override
    public Material getSteerMaterial() {
        return Material.CARROT_ON_A_STICK;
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
    
    public static class CraftVariant extends HolderableBase<PigVariant> implements Variant
    {
        public static Variant minecraftHolderToBukkit(final net.minecraft.core.Holder<PigVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.PIG_VARIANT);
        }
        
        public static net.minecraft.core.Holder<PigVariant> bukkitToMinecraftHolder(final Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftVariant(final net.minecraft.core.Holder<PigVariant> holder) {
            super(holder);
        }
    }
}
