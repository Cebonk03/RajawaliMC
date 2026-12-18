// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.feline.CatVariant;
import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.DyeColor;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Cat;

public class CraftCat extends CraftTameableAnimal implements Cat
{
    public CraftCat(final CraftServer server, final net.minecraft.world.entity.animal.feline.Cat entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.feline.Cat getHandle() {
        return (net.minecraft.world.entity.animal.feline.Cat)super.entity;
    }
    
    @Override
    public Type getCatType() {
        return CraftType.minecraftHolderToBukkit(this.getHandle().getVariant());
    }
    
    @Override
    public void setCatType(final Type type) {
        Preconditions.checkArgument(type != null, (Object)"type cannot be null");
        this.getHandle().setVariant(CraftType.bukkitToMinecraftHolder(type));
    }
    
    @Override
    public DyeColor getCollarColor() {
        return DyeColor.getByWoolData((byte)this.getHandle().getCollarColor().getId());
    }
    
    @Override
    public void setCollarColor(final DyeColor color) {
        this.getHandle().setCollarColor(net.minecraft.world.item.DyeColor.byId(color.getWoolData()));
    }
    
    @Override
    public void setLyingDown(final boolean lyingDown) {
        this.getHandle().setLying(lyingDown);
    }
    
    @Override
    public boolean isLyingDown() {
        return this.getHandle().isLying();
    }
    
    @Override
    public void setHeadUp(final boolean headUp) {
        this.getHandle().setRelaxStateOne(headUp);
    }
    
    @Override
    public boolean isHeadUp() {
        return this.getHandle().isRelaxStateOne();
    }
    
    public static class CraftType extends OldEnumHolderable<Type, CatVariant> implements Type
    {
        private static int count;
        
        public static Type minecraftHolderToBukkit(final net.minecraft.core.Holder<CatVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.CAT_VARIANT);
        }
        
        public static net.minecraft.core.Holder<CatVariant> bukkitToMinecraftHolder(final Type bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftType(final net.minecraft.core.Holder<CatVariant> holder) {
            super(holder, CraftType.count++);
        }
        
        static {
            CraftType.count = 0;
        }
    }
}
