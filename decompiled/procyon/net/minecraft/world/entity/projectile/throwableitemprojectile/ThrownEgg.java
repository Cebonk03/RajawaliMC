// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.world.item.EitherHolder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.core.HolderLookup;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.animal.chicken.Chicken;
import org.bukkit.entity.Ageable;
import net.minecraft.world.entity.EntitySpawnReason;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import com.destroystokyo.paper.event.entity.ThrownEggHatchEvent;
import org.bukkit.event.player.PlayerEggThrowEvent;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityDimensions;

public class ThrownEgg extends ThrowableItemProjectile
{
    private static final EntityDimensions ZERO_SIZED_DIMENSIONS;
    
    public ThrownEgg(final EntityType<? extends ThrownEgg> type, final Level level) {
        super(type, level);
    }
    
    public ThrownEgg(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.EGG, owner, level, item);
    }
    
    public ThrownEgg(final Level level, final double x, final double y, final double z, final ItemStack item) {
        super(EntityType.EGG, x, y, z, level, item);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 3) {
            final double d = 0.08;
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()), this.getX(), this.getY(), this.getZ(), (super.random.nextFloat() - 0.5) * 0.08, (super.random.nextFloat() - 0.5) * 0.08, (super.random.nextFloat() - 0.5) * 0.08);
            }
        }
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), Math.max((float)result.getEntity().level().purpurConfig.thrownEggDamage, 0.0f));
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide()) {
            boolean hatching = super.random.nextInt(8) == 0;
            int i = 1;
            if (super.random.nextInt(32) == 0) {
                i = 4;
            }
            if (!hatching) {
                i = 0;
            }
            final Entity shooter = this.getOwner();
            org.bukkit.entity.EntityType hatchingType = org.bukkit.entity.EntityType.CHICKEN;
            if (shooter instanceof ServerPlayer) {
                final PlayerEggThrowEvent event = new PlayerEggThrowEvent((Player)shooter.getBukkitEntity(), (Egg)this.getBukkitEntity(), hatching, (byte)i, hatchingType);
                event.callEvent();
                hatching = event.isHatching();
                i = (hatching ? event.getNumHatches() : 0);
                hatchingType = event.getHatchingType();
            }
            final ThrownEggHatchEvent event2 = new ThrownEggHatchEvent((Egg)this.getBukkitEntity(), hatching, (byte)i, hatchingType);
            event2.callEvent();
            hatching = event2.isHatching();
            i = (hatching ? event2.getNumHatches() : 0);
            hatchingType = event2.getHatchingType();
            final EntityType<?> newEntityType = CraftEntityType.bukkitToMinecraft(hatchingType);
            for (int i2 = 0; i2 < i; ++i2) {
                final Entity chicken = (Entity)newEntityType.create(this.level(), EntitySpawnReason.TRIGGERED);
                if (chicken != null) {
                    final CraftEntity bukkitEntity = chicken.getBukkitEntity();
                    if (bukkitEntity instanceof final Ageable ageable) {
                        ageable.setBaby();
                    }
                    chicken.snapTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0f);
                    if (chicken instanceof final Chicken realChicken) {
                        final Optional<Object> flatMap = Optional.ofNullable((Object)this.getItem().get((DataComponentType<? extends T>)DataComponents.CHICKEN_VARIANT)).flatMap(eitherHolder -> eitherHolder.unwrap(this.registryAccess()));
                        final Chicken obj = realChicken;
                        Objects.requireNonNull(obj);
                        flatMap.ifPresent((Consumer<? super Object>)obj::setVariant);
                    }
                    if (!chicken.fudgePositionAfterSizeChange(ThrownEgg.ZERO_SIZED_DIMENSIONS)) {
                        break;
                    }
                    this.level().addFreshEntity(chicken, CreatureSpawnEvent.SpawnReason.EGG);
                }
            }
            this.level().broadcastEntityEvent(this, (byte)3);
            this.discard(EntityRemoveEvent.Cause.HIT);
        }
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.EGG;
    }
    
    static {
        ZERO_SIZED_DIMENSIONS = EntityDimensions.fixed(0.0f, 0.0f);
    }
}
