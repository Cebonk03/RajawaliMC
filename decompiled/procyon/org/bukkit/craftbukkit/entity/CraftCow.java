// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.cow.CowVariant;
import io.papermc.paper.registry.HolderableBase;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import org.bukkit.craftbukkit.CraftServer;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Cow;

@NullMarked
public class CraftCow extends CraftAbstractCow implements Cow
{
    public CraftCow(final CraftServer server, final net.minecraft.world.entity.animal.cow.Cow entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.cow.Cow getHandle() {
        return (net.minecraft.world.entity.animal.cow.Cow)super.entity;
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
    
    public static class CraftVariant extends HolderableBase<CowVariant> implements Variant
    {
        public static Variant minecraftHolderToBukkit(final net.minecraft.core.Holder<CowVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.COW_VARIANT);
        }
        
        public static net.minecraft.core.Holder<CowVariant> bukkitToMinecraftHolder(final Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftVariant(final net.minecraft.core.Holder<CowVariant> holder) {
            super(holder);
        }
    }
}
