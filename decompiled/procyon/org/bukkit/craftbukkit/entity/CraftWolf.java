// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.wolf.WolfVariant;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import com.google.common.base.Preconditions;
import org.bukkit.DyeColor;
import net.minecraft.world.entity.TamableAnimal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Wolf;

public class CraftWolf extends CraftTameableAnimal implements Wolf
{
    public CraftWolf(final CraftServer server, final net.minecraft.world.entity.animal.wolf.Wolf wolf) {
        super(server, wolf);
    }
    
    @Override
    public net.minecraft.world.entity.animal.wolf.Wolf getHandle() {
        return (net.minecraft.world.entity.animal.wolf.Wolf)super.entity;
    }
    
    @Override
    public boolean isAngry() {
        return this.getHandle().isAngry();
    }
    
    @Override
    public void setAngry(final boolean angry) {
        if (angry) {
            this.getHandle().startPersistentAngerTimer();
        }
        else {
            this.getHandle().stopBeingAngry();
        }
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
    public boolean isWet() {
        return this.getHandle().isWet;
    }
    
    @Override
    public float getTailAngle() {
        return this.getHandle().getTailAngle();
    }
    
    @Override
    public boolean isInterested() {
        return this.getHandle().isInterested();
    }
    
    @Override
    public void setInterested(final boolean interested) {
        this.getHandle().setIsInterested(interested);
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
    public SoundVariant getSoundVariant() {
        return CraftSoundVariant.minecraftHolderToBukkit(this.getHandle().getSoundVariant());
    }
    
    @Override
    public void setSoundVariant(final SoundVariant soundVariant) {
        Preconditions.checkArgument(soundVariant != null, (Object)"soundVariant cannot be null");
        this.getHandle().setSoundVariant(CraftSoundVariant.bukkitToMinecraftHolder(soundVariant));
    }
    
    public static class CraftVariant extends HolderableBase<WolfVariant> implements Variant
    {
        public static Variant minecraftHolderToBukkit(final net.minecraft.core.Holder<WolfVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.WOLF_VARIANT);
        }
        
        public static net.minecraft.core.Holder<WolfVariant> bukkitToMinecraftHolder(final Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftVariant(final net.minecraft.core.Holder<WolfVariant> holder) {
            super(holder);
        }
    }
    
    public static class CraftSoundVariant extends HolderableBase<WolfSoundVariant> implements SoundVariant
    {
        public static SoundVariant minecraftHolderToBukkit(final net.minecraft.core.Holder<WolfSoundVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.WOLF_SOUND_VARIANT);
        }
        
        public static net.minecraft.core.Holder<WolfSoundVariant> bukkitToMinecraftHolder(final SoundVariant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftSoundVariant(final net.minecraft.core.Holder<WolfSoundVariant> holder) {
            super(holder);
        }
    }
}
