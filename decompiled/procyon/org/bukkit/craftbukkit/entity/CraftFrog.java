// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.frog.FrogVariant;
import io.papermc.paper.util.OldEnumHolderable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import com.google.common.base.Preconditions;
import java.util.function.Function;
import org.bukkit.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Frog;

public class CraftFrog extends CraftAnimals implements Frog
{
    public CraftFrog(final CraftServer server, final net.minecraft.world.entity.animal.frog.Frog entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.frog.Frog getHandle() {
        return (net.minecraft.world.entity.animal.frog.Frog)super.entity;
    }
    
    @Override
    public Entity getTongueTarget() {
        return this.getHandle().getTongueTarget().map((Function<? super net.minecraft.world.entity.Entity, ? extends Entity>)net.minecraft.world.entity.Entity::getBukkitEntity).orElse(null);
    }
    
    @Override
    public void setTongueTarget(final Entity target) {
        if (target == null) {
            this.getHandle().eraseTongueTarget();
        }
        else {
            this.getHandle().setTongueTarget(((CraftEntity)target).getHandle());
        }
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
    
    public static class CraftVariant extends OldEnumHolderable<Variant, FrogVariant> implements Variant
    {
        private static int count;
        
        public static Variant minecraftHolderToBukkit(final net.minecraft.core.Holder<FrogVariant> minecraft) {
            return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.FROG_VARIANT);
        }
        
        public static net.minecraft.core.Holder<FrogVariant> bukkitToMinecraftHolder(final Variant bukkit) {
            return CraftRegistry.bukkitToMinecraftHolder(bukkit);
        }
        
        public CraftVariant(final net.minecraft.core.Holder<FrogVariant> holder) {
            super(holder, CraftVariant.count++);
        }
        
        static {
            CraftVariant.count = 0;
        }
    }
}
