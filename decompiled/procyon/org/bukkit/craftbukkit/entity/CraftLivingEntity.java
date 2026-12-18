// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import java.util.Objects;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.key.Key;
import org.bukkit.Color;
import io.papermc.paper.world.damagesource.CombatTracker;
import org.jetbrains.annotations.NotNull;
import net.kyori.adventure.util.TriState;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import org.bukkit.entity.Item;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.EntityCategory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import java.util.Optional;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.memory.CraftMemoryMapper;
import org.bukkit.craftbukkit.entity.memory.CraftMemoryKey;
import org.bukkit.entity.memory.MemoryKey;
import java.util.UUID;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.InteractionHand;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.inventory.EntityEquipment;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;
import net.minecraft.world.level.Level;
import org.joml.Quaternionfc;
import org.joml.Quaternionf;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import org.bukkit.entity.Firework;
import net.minecraft.core.Direction;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.entity.LlamaSpit;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import org.bukkit.entity.BreezeWindCharge;
import org.bukkit.entity.AbstractWindCharge;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Fireball;
import net.minecraft.world.entity.projectile.FishingHook;
import org.bukkit.entity.FishHook;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import org.bukkit.entity.ThrownExpBottle;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.ThrownPotion;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import org.bukkit.entity.Trident;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.potion.PotionType;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.bukkit.entity.EnderPearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import org.bukkit.entity.Egg;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import org.bukkit.entity.Snowball;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Projectile;
import java.util.function.Consumer;
import net.minecraft.world.effect.MobEffectInstance;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.potion.PotionEffectType;
import java.util.Collection;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.spigotmc.AsyncCatcher;
import org.bukkit.potion.PotionEffect;
import net.minecraft.server.level.ServerPlayer;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.Optionull;
import org.bukkit.entity.Player;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import net.minecraft.world.damagesource.DamageSource;
import org.bukkit.entity.HumanEntity;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Location;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import com.destroystokyo.paper.entity.TargetEntityInfo;
import net.minecraft.world.phys.EntityHitResult;
import org.bukkit.util.RayTraceResult;
import org.bukkit.FluidCollisionMode;
import org.bukkit.block.BlockFace;
import com.destroystokyo.paper.block.TargetBlockInfo;
import java.util.Iterator;
import org.bukkit.util.BlockIterator;
import java.util.ArrayList;
import com.google.common.collect.Sets;
import org.bukkit.block.Block;
import java.util.List;
import org.bukkit.Material;
import java.util.Set;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftEntityEquipment;
import org.bukkit.entity.LivingEntity;

public class CraftLivingEntity extends CraftEntity implements LivingEntity
{
    private CraftEntityEquipment equipment;
    
    public CraftLivingEntity(final CraftServer server, final net.minecraft.world.entity.LivingEntity entity) {
        super(server, entity);
        if (entity instanceof Mob || entity instanceof ArmorStand || entity instanceof Mannequin) {
            this.equipment = new CraftEntityEquipment(this);
        }
    }
    
    @Override
    public net.minecraft.world.entity.LivingEntity getHandle() {
        return (net.minecraft.world.entity.LivingEntity)super.entity;
    }
    
    @Override
    public double getHealth() {
        return Math.min(Math.max(0.0f, this.getHandle().getHealth()), this.getMaxHealth());
    }
    
    @Override
    public void setHealth(double health) {
        health = (float)health;
        Preconditions.checkArgument(health >= 0.0 && health <= this.getMaxHealth(), "Health value (%s) must be between 0 and %s. (attribute base value: %s%s)", (Object)health, (Object)this.getMaxHealth(), (Object)this.getHandle().getAttribute(Attributes.MAX_HEALTH).getBaseValue(), (this instanceof CraftPlayer) ? (", player: " + this.getName()) : "");
        if (this.getHandle().generation && health == 0.0) {
            this.getHandle().discard(null);
            return;
        }
        this.getHandle().setHealth((float)health);
        if (health == 0.0) {
            this.getHandle().die(this.getHandle().damageSources().generic());
        }
    }
    
    @Override
    public void heal(final double amount, final EntityRegainHealthEvent.RegainReason reason) {
        this.getHandle().heal((float)amount, reason);
    }
    
    @Override
    public double getAbsorptionAmount() {
        return this.getHandle().getAbsorptionAmount();
    }
    
    @Override
    public void setAbsorptionAmount(final double amount) {
        Preconditions.checkArgument(amount >= 0.0 && Double.isFinite(amount), (Object)"amount < 0 or non-finite");
        this.getHandle().setAbsorptionAmount((float)amount);
    }
    
    @Override
    public double getMaxHealth() {
        return this.getHandle().getMaxHealth();
    }
    
    @Override
    public void setMaxHealth(final double amount) {
        Preconditions.checkArgument(amount > 0.0, "Max health amount (%s) must be greater than 0", (Object)amount);
        this.getHandle().getAttribute(Attributes.MAX_HEALTH).setBaseValue(amount);
        if (this.getHealth() > amount) {
            this.setHealth(amount);
        }
    }
    
    @Override
    public void resetMaxHealth() {
        this.setMaxHealth(this.getHandle().getAttribute(Attributes.MAX_HEALTH).getAttribute().value().getDefaultValue());
    }
    
    @Override
    public double getEyeHeight() {
        return this.getHandle().getEyeHeight();
    }
    
    @Override
    public double getEyeHeight(final boolean ignorePose) {
        return this.getEyeHeight();
    }
    
    private List<Block> getLineOfSight(Set<Material> transparent, int maxDistance, final int maxLength) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot get line of sight during world generation");
        if (transparent == null) {
            transparent = Sets.newHashSet(Material.AIR, Material.CAVE_AIR, Material.VOID_AIR);
        }
        if (maxDistance > 120) {
            maxDistance = 120;
        }
        final ArrayList<Block> blocks = new ArrayList<Block>();
        final Iterator<Block> itr = new BlockIterator(this, maxDistance);
        while (itr.hasNext()) {
            final Block block = itr.next();
            blocks.add(block);
            if (maxLength != 0 && blocks.size() > maxLength) {
                blocks.remove(0);
            }
            final Material material = block.getType();
            if (!transparent.contains(material)) {
                break;
            }
        }
        return blocks;
    }
    
    @Override
    public List<Block> getLineOfSight(final Set<Material> transparent, final int maxDistance) {
        return this.getLineOfSight(transparent, maxDistance, 0);
    }
    
    @Override
    public Block getTargetBlock(final Set<Material> transparent, final int maxDistance) {
        final List<Block> blocks = this.getLineOfSight(transparent, maxDistance, 1);
        return blocks.get(0);
    }
    
    @Override
    public Block getTargetBlock(final int maxDistance, final TargetBlockInfo.FluidMode fluidMode) {
        return this.getTargetBlockExact(maxDistance, fluidMode.bukkit);
    }
    
    @Override
    public BlockFace getTargetBlockFace(final int maxDistance, final TargetBlockInfo.FluidMode fluidMode) {
        return this.getTargetBlockFace(maxDistance, fluidMode.bukkit);
    }
    
    @Override
    public BlockFace getTargetBlockFace(final int maxDistance, final FluidCollisionMode fluidMode) {
        final RayTraceResult result = this.rayTraceBlocks(maxDistance, fluidMode);
        return (result != null) ? result.getHitBlockFace() : null;
    }
    
    @Override
    public TargetBlockInfo getTargetBlockInfo(final int maxDistance, final TargetBlockInfo.FluidMode fluidMode) {
        final RayTraceResult result = this.rayTraceBlocks(maxDistance, fluidMode.bukkit);
        if (result != null && result.getHitBlock() != null && result.getHitBlockFace() != null) {
            return new TargetBlockInfo(result.getHitBlock(), result.getHitBlockFace());
        }
        return null;
    }
    
    @Override
    public Entity getTargetEntity(final int maxDistance, final boolean ignoreBlocks) {
        final EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
        return (rayTrace == null) ? null : rayTrace.getEntity().getBukkitEntity();
    }
    
    @Override
    public TargetEntityInfo getTargetEntityInfo(final int maxDistance, final boolean ignoreBlocks) {
        final EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
        return (rayTrace == null) ? null : new TargetEntityInfo(rayTrace.getEntity().getBukkitEntity(), new Vector(rayTrace.getLocation().x, rayTrace.getLocation().y, rayTrace.getLocation().z));
    }
    
    @Override
    public RayTraceResult rayTraceEntities(final int maxDistance, final boolean ignoreBlocks) {
        final EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
        return (rayTrace == null) ? null : new RayTraceResult(CraftVector.toBukkit(rayTrace.getLocation()), rayTrace.getEntity().getBukkitEntity());
    }
    
    public EntityHitResult rayTraceEntity(final int maxDistance, final boolean ignoreBlocks) {
        final EntityHitResult rayTrace = this.getHandle().getTargetEntity(maxDistance);
        if (rayTrace == null) {
            return null;
        }
        if (!ignoreBlocks) {
            final HitResult rayTraceBlocks = this.getHandle().getRayTrace(maxDistance, ClipContext.Fluid.NONE);
            if (rayTraceBlocks != null) {
                final Vec3 eye = this.getHandle().getEyePosition(1.0f);
                if (eye.distanceToSqr(rayTraceBlocks.getLocation()) <= eye.distanceToSqr(rayTrace.getLocation())) {
                    return null;
                }
            }
        }
        return rayTrace;
    }
    
    @Override
    public List<Block> getLastTwoTargetBlocks(final Set<Material> transparent, final int maxDistance) {
        return this.getLineOfSight(transparent, maxDistance, 2);
    }
    
    @Override
    public Block getTargetBlockExact(final int maxDistance, final FluidCollisionMode fluidCollisionMode) {
        final RayTraceResult hitResult = this.rayTraceBlocks(maxDistance, fluidCollisionMode);
        return (hitResult != null) ? hitResult.getHitBlock() : null;
    }
    
    @Override
    public RayTraceResult rayTraceBlocks(final double maxDistance, final FluidCollisionMode fluidCollisionMode) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot ray tray blocks during world generation");
        final Location eyeLocation = this.getEyeLocation();
        final Vector direction = eyeLocation.getDirection();
        return this.getWorld().rayTraceBlocks(eyeLocation, direction, maxDistance, fluidCollisionMode, false);
    }
    
    @Override
    public int getRemainingAir() {
        return this.getHandle().getAirSupply();
    }
    
    @Override
    public void setRemainingAir(final int ticks) {
        this.getHandle().setAirSupply(ticks);
    }
    
    @Override
    public int getMaximumAir() {
        return this.getHandle().maxAirTicks;
    }
    
    @Override
    public void setMaximumAir(final int ticks) {
        this.getHandle().maxAirTicks = ticks;
    }
    
    @Override
    public ItemStack getItemInUse() {
        final net.minecraft.world.item.ItemStack item = this.getHandle().getUseItem();
        return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
    }
    
    @Override
    public int getItemInUseTicks() {
        return this.getHandle().getUseItemRemainingTicks();
    }
    
    @Override
    public void setItemInUseTicks(final int ticks) {
        this.getHandle().useItemRemaining = ticks;
    }
    
    @Override
    public int getArrowCooldown() {
        return this.getHandle().removeArrowTime;
    }
    
    @Override
    public void setArrowCooldown(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"Amount of ticks before next arrow removal must be non-negative");
        this.getHandle().removeArrowTime = ticks;
    }
    
    @Override
    public int getArrowsInBody() {
        return this.getHandle().getArrowCount();
    }
    
    @Override
    public void setArrowsInBody(final int count, final boolean fireEvent) {
        Preconditions.checkArgument(count >= 0, (Object)"New arrow amount must be non-negative");
        if (!fireEvent) {
            this.getHandle().getEntityData().set(net.minecraft.world.entity.LivingEntity.DATA_ARROW_COUNT_ID, count);
        }
        else {
            this.getHandle().setArrowCount(count);
        }
    }
    
    @Override
    public boolean isInvulnerable() {
        return this.getHandle().isInvulnerableTo((ServerLevel)this.getHandle().level(), this.getHandle().damageSources().generic());
    }
    
    @Override
    public int getBeeStingerCooldown() {
        return this.getHandle().removeStingerTime;
    }
    
    @Override
    public void setBeeStingerCooldown(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"New amount of ticks before next bee stinger removal must be non-negative");
        this.getHandle().removeStingerTime = ticks;
    }
    
    @Override
    public int getBeeStingersInBody() {
        return this.getHandle().getStingerCount();
    }
    
    @Override
    public void setBeeStingersInBody(final int count) {
        Preconditions.checkArgument(count >= 0, (Object)"New bee stinger amount must be >= 0");
        this.getHandle().setStingerCount(count);
    }
    
    @Override
    public void damage(final double amount) {
        this.damage(amount, this.getHandle().damageSources().generic());
    }
    
    @Override
    public void damage(final double amount, final Entity source) {
        DamageSource reason = this.getHandle().damageSources().generic();
        if (source instanceof HumanEntity) {
            reason = this.getHandle().damageSources().playerAttack(((CraftHumanEntity)source).getHandle());
        }
        else if (source instanceof LivingEntity) {
            reason = this.getHandle().damageSources().mobAttack(((CraftLivingEntity)source).getHandle());
        }
        this.damage(amount, reason);
    }
    
    @Override
    public void damage(final double amount, final org.bukkit.damage.DamageSource damageSource) {
        Preconditions.checkArgument(damageSource != null, (Object)"damageSource cannot be null");
        this.damage(amount, ((CraftDamageSource)damageSource).getHandle());
    }
    
    private void damage(final double amount, final DamageSource damageSource) {
        Preconditions.checkArgument(damageSource != null, (Object)"damageSource cannot be null");
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot damage entity during world generation");
        super.entity.hurt(damageSource, (float)amount);
    }
    
    @Override
    public Location getEyeLocation() {
        final Location loc = this.getLocation();
        loc.setY(loc.getY() + this.getEyeHeight());
        return loc;
    }
    
    @Override
    public int getMaximumNoDamageTicks() {
        return this.getHandle().invulnerableDuration;
    }
    
    @Override
    public void setMaximumNoDamageTicks(final int ticks) {
        this.getHandle().invulnerableDuration = ticks;
    }
    
    @Override
    public double getLastDamage() {
        return this.getHandle().lastHurt;
    }
    
    @Override
    public void setLastDamage(final double damage) {
        this.getHandle().lastHurt = (float)damage;
    }
    
    @Override
    public int getNoDamageTicks() {
        return this.getHandle().invulnerableTime;
    }
    
    @Override
    public void setNoDamageTicks(final int ticks) {
        this.getHandle().invulnerableTime = ticks;
    }
    
    @Override
    public int getNoActionTicks() {
        return this.getHandle().getNoActionTime();
    }
    
    @Override
    public void setNoActionTicks(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be >= 0");
        this.getHandle().setNoActionTime(ticks);
    }
    
    @Override
    public Player getKiller() {
        return Optionull.map(this.getHandle().getLastHurtByPlayer(), player -> (Player)player.getBukkitEntity());
    }
    
    @Override
    public void setKiller(final Player killer) {
        final ServerPlayer nmsKiller = (killer == null) ? null : ((CraftPlayer)killer).getHandle();
        this.getHandle().setLastHurtByMob(nmsKiller);
        if (nmsKiller != null) {
            this.getHandle().setLastHurtByPlayer(nmsKiller, UniverseConfig.ticksBeforeKillerReset);
        }
        else {
            this.getHandle().lastHurtByPlayer = null;
            this.getHandle().lastHurtByPlayerMemoryTime = 0;
        }
    }
    
    @Override
    public boolean addPotionEffect(final PotionEffect effect, final boolean force) {
        AsyncCatcher.catchOp("effect add");
        this.getHandle().addEffect(CraftPotionUtil.fromBukkit(effect), EntityPotionEffectEvent.Cause.PLUGIN);
        return true;
    }
    
    @Override
    public boolean addPotionEffects(final Collection<PotionEffect> effects) {
        boolean success = true;
        for (final PotionEffect effect : effects) {
            success &= this.addPotionEffect(effect);
        }
        return success;
    }
    
    @Override
    public boolean hasPotionEffect(final PotionEffectType type) {
        return this.getHandle().hasEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type));
    }
    
    @Override
    public PotionEffect getPotionEffect(final PotionEffectType type) {
        final MobEffectInstance handle = this.getHandle().getEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type));
        return (handle == null) ? null : CraftPotionUtil.toBukkit(handle);
    }
    
    @Override
    public void removePotionEffect(final PotionEffectType type) {
        this.getHandle().removeEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type), EntityPotionEffectEvent.Cause.PLUGIN);
    }
    
    @Override
    public Collection<PotionEffect> getActivePotionEffects() {
        final List<PotionEffect> effects = new ArrayList<PotionEffect>();
        for (final MobEffectInstance handle : this.getHandle().activeEffects.values()) {
            effects.add(CraftPotionUtil.toBukkit(handle));
        }
        return effects;
    }
    
    @Override
    public boolean clearActivePotionEffects() {
        return this.getHandle().removeAllEffects(EntityPotionEffectEvent.Cause.PLUGIN);
    }
    
    @Override
    public <T extends Projectile> T launchProjectile(final Class<? extends T> projectile, final Vector velocity, final Consumer<? super T> function) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot launch projectile during world generation");
        final Level world = ((CraftWorld)this.getWorld()).getHandle();
        net.minecraft.world.entity.Entity launch = null;
        if (Snowball.class.isAssignableFrom(projectile)) {
            launch = new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SNOWBALL));
            ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0f, 1.5f, 1.0f);
        }
        else if (Egg.class.isAssignableFrom(projectile)) {
            launch = new ThrownEgg(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.EGG));
            ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0f, 1.5f, 1.0f);
        }
        else if (EnderPearl.class.isAssignableFrom(projectile)) {
            launch = new ThrownEnderpearl(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ENDER_PEARL));
            ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0f, 1.5f, 1.0f);
        }
        else if (AbstractArrow.class.isAssignableFrom(projectile)) {
            if (TippedArrow.class.isAssignableFrom(projectile)) {
                launch = new Arrow(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ARROW), null);
                ((org.bukkit.entity.Arrow)launch.getBukkitEntity()).setBasePotionType(PotionType.WATER);
            }
            else if (SpectralArrow.class.isAssignableFrom(projectile)) {
                launch = new net.minecraft.world.entity.projectile.arrow.SpectralArrow(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SPECTRAL_ARROW), null);
            }
            else if (Trident.class.isAssignableFrom(projectile)) {
                launch = new ThrownTrident(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.TRIDENT));
            }
            else {
                launch = new Arrow(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ARROW), null);
            }
            ((net.minecraft.world.entity.projectile.arrow.AbstractArrow)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0f, Trident.class.isAssignableFrom(projectile) ? 2.5f : 3.0f, 1.0f);
        }
        else if (ThrownPotion.class.isAssignableFrom(projectile)) {
            if (LingeringPotion.class.isAssignableFrom(projectile)) {
                launch = new ThrownLingeringPotion(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.LINGERING_POTION));
            }
            else {
                launch = new ThrownSplashPotion(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SPLASH_POTION));
            }
            ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), -20.0f, 0.5f, 1.0f);
        }
        else if (ThrownExpBottle.class.isAssignableFrom(projectile)) {
            launch = new ThrownExperienceBottle(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.EXPERIENCE_BOTTLE));
            ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), -20.0f, 0.7f, 1.0f);
        }
        else if (FishHook.class.isAssignableFrom(projectile) && this.getHandle() instanceof net.minecraft.world.entity.player.Player) {
            launch = new FishingHook((net.minecraft.world.entity.player.Player)this.getHandle(), world, 0, 0);
        }
        else if (Fireball.class.isAssignableFrom(projectile)) {
            final Location location = this.getEyeLocation();
            final Vector direction = location.getDirection().multiply(10);
            final Vec3 vec = new Vec3(direction.getX(), direction.getY(), direction.getZ());
            if (SmallFireball.class.isAssignableFrom(projectile)) {
                launch = new net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball(world, this.getHandle(), vec);
            }
            else if (WitherSkull.class.isAssignableFrom(projectile)) {
                launch = new net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull(world, this.getHandle(), vec);
            }
            else if (DragonFireball.class.isAssignableFrom(projectile)) {
                launch = new net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball(world, this.getHandle(), vec);
            }
            else if (AbstractWindCharge.class.isAssignableFrom(projectile)) {
                if (BreezeWindCharge.class.isAssignableFrom(projectile)) {
                    launch = EntityType.BREEZE_WIND_CHARGE.create(world, EntitySpawnReason.TRIGGERED);
                }
                else {
                    launch = EntityType.WIND_CHARGE.create(world, EntitySpawnReason.TRIGGERED);
                }
                ((net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)launch).setOwner(this.getHandle());
                ((net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0f, 1.5f, 1.0f);
            }
            else {
                launch = new LargeFireball(world, this.getHandle(), vec, 1);
            }
            launch.projectileSource = this;
            launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        }
        else if (LlamaSpit.class.isAssignableFrom(projectile)) {
            final Location location = this.getEyeLocation();
            final Vector direction = location.getDirection();
            launch = EntityType.LLAMA_SPIT.create(world, EntitySpawnReason.TRIGGERED);
            ((net.minecraft.world.entity.projectile.LlamaSpit)launch).setOwner(this.getHandle());
            ((net.minecraft.world.entity.projectile.LlamaSpit)launch).shoot(direction.getX(), direction.getY(), direction.getZ(), 1.5f, 10.0f);
            launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        }
        else if (ShulkerBullet.class.isAssignableFrom(projectile)) {
            final Location location = this.getEyeLocation();
            launch = new net.minecraft.world.entity.projectile.ShulkerBullet(world, this.getHandle(), null, null);
            launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        }
        else if (Firework.class.isAssignableFrom(projectile)) {
            final Location location = this.getEyeLocation();
            launch = new FireworkRocketEntity(world, FireworkRocketEntity.getDefaultItem(), this.getHandle(), location.getX(), location.getY() - 0.15000000596046448, location.getZ(), true);
            final float f2 = 0.0f;
            final int projectileSize = 1;
            final int i = 0;
            final float f3 = (projectileSize == 1) ? 0.0f : (2.0f * f2 / (projectileSize - 1));
            final float f4 = (projectileSize - 1) % 2 * f3 / 2.0f;
            final float f5 = 1.0f;
            final float yaw = f4 + f5 * ((i + 1) / 2) * f3;
            final Vec3 vec2 = this.getHandle().getUpVector(1.0f);
            final Quaternionf quaternionf = new Quaternionf().setAngleAxis(yaw * 0.017453292f, vec2.x, vec2.y, vec2.z);
            final Vec3 vec3 = this.getHandle().getViewVector(1.0f);
            final Vector3f vector3f = vec3.toVector3f().rotate(quaternionf);
            ((FireworkRocketEntity)launch).shoot(vector3f.x(), vector3f.y(), vector3f.z(), 1.6f, 1.0f);
        }
        Preconditions.checkArgument(launch != null, "Projectile (%s) not supported", projectile.getName());
        if (velocity != null) {
            launch.getBukkitEntity().setVelocity(velocity);
        }
        if (function != null) {
            function.accept((Object)launch.getBukkitEntity());
        }
        world.addFreshEntity(launch);
        return (T)launch.getBukkitEntity();
    }
    
    @Override
    public boolean hasLineOfSight(final Entity other) {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot check line of sight during world generation");
        return this.getHandle().hasLineOfSight(((CraftEntity)other).getHandle());
    }
    
    @Override
    public boolean hasLineOfSight(final Location loc) {
        if (this.getHandle().level() != ((CraftWorld)loc.getWorld()).getHandle()) {
            return false;
        }
        final Vec3 start = new Vec3(this.getHandle().getX(), this.getHandle().getEyeY(), this.getHandle().getZ());
        final Vec3 end = new Vec3(loc.getX(), loc.getY(), loc.getZ());
        return end.distanceToSqr(start) <= 16384.0 && this.getHandle().level().clipDirect(start, end, CollisionContext.of(this.getHandle())) == HitResult.Type.MISS;
    }
    
    @Override
    public boolean getRemoveWhenFarAway() {
        return this.getHandle() instanceof Mob && !((Mob)this.getHandle()).isPersistenceRequired();
    }
    
    @Override
    public void setRemoveWhenFarAway(final boolean remove) {
        if (this.getHandle() instanceof final Mob mob) {
            mob.setPersistenceRequired(!remove);
        }
    }
    
    @Override
    public EntityEquipment getEquipment() {
        return this.equipment;
    }
    
    @Override
    public void setCanPickupItems(final boolean pickup) {
        if (this.getHandle() instanceof final Mob mob) {
            mob.setCanPickUpLoot(pickup);
        }
        else {
            this.getHandle().bukkitPickUpLoot = pickup;
        }
    }
    
    @Override
    public boolean getCanPickupItems() {
        if (this.getHandle() instanceof Mob) {
            return this.getHandle().canPickUpLoot();
        }
        return this.getHandle().bukkitPickUpLoot;
    }
    
    @Override
    public boolean isLeashed() {
        return false;
    }
    
    @Override
    public Entity getLeashHolder() throws IllegalStateException {
        throw new IllegalStateException("Entity not leashed");
    }
    
    @Override
    public boolean setLeashHolder(final Entity holder) {
        return false;
    }
    
    @Override
    public boolean isGliding() {
        return this.getHandle().isFallFlying();
    }
    
    @Override
    public void setGliding(final boolean gliding) {
        this.getHandle().setSharedFlag(7, gliding);
    }
    
    @Override
    public boolean isSwimming() {
        return this.getHandle().isSwimming();
    }
    
    @Override
    public void setSwimming(final boolean swimming) {
        this.getHandle().setSwimming(swimming);
    }
    
    @Override
    public boolean isRiptiding() {
        return this.getHandle().isAutoSpinAttack();
    }
    
    @Override
    public void setRiptiding(final boolean riptiding) {
        this.getHandle().setLivingEntityFlag(4, riptiding);
    }
    
    @Override
    public boolean isSleeping() {
        return this.getHandle().isSleeping();
    }
    
    @Override
    public boolean isClimbing() {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot check if climbing during world generation");
        return this.getHandle().onClimbable();
    }
    
    @Override
    public AttributeInstance getAttribute(final org.bukkit.attribute.Attribute attribute) {
        return this.getHandle().craftAttributes.getAttribute(attribute);
    }
    
    @Override
    public void registerAttribute(final org.bukkit.attribute.Attribute attribute) {
        this.getHandle().craftAttributes.registerAttribute(attribute);
    }
    
    @Override
    public void setAI(final boolean ai) {
        if (this.getHandle() instanceof final Mob mob) {
            mob.setNoAi(!ai);
        }
    }
    
    @Override
    public boolean hasAI() {
        return this.getHandle() instanceof Mob && !((Mob)this.getHandle()).isNoAi();
    }
    
    @Override
    public void attack(final Entity target) {
        Preconditions.checkArgument(target != null, (Object)"target == null");
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot attack during world generation");
        if (this.getHandle() instanceof final net.minecraft.world.entity.player.Player player) {
            player.attack(((CraftEntity)target).getHandle());
        }
        else {
            this.getHandle().doHurtTarget((ServerLevel)((CraftEntity)target).getHandle().level(), ((CraftEntity)target).getHandle());
        }
    }
    
    @Override
    public void swingMainHand() {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot swing hand during world generation");
        this.getHandle().swing(InteractionHand.MAIN_HAND, true);
    }
    
    @Override
    public void swingOffHand() {
        Preconditions.checkState(!this.getHandle().generation, (Object)"Cannot swing hand during world generation");
        this.getHandle().swing(InteractionHand.OFF_HAND, true);
    }
    
    @Override
    public void playHurtAnimation(final float yaw) {
        final Level level = this.getHandle().level();
        if (level instanceof final ServerLevel world) {
            final float actualYaw = yaw + 90.0f;
            final ClientboundHurtAnimationPacket packet = new ClientboundHurtAnimationPacket(this.getEntityId(), actualYaw);
            world.getChunkSource().sendToTrackingPlayersAndSelf(this.getHandle(), packet);
        }
    }
    
    @Override
    public void setCollidable(final boolean collidable) {
        this.getHandle().collides = collidable;
    }
    
    @Override
    public boolean isCollidable() {
        return this.getHandle().collides;
    }
    
    @Override
    public Set<UUID> getCollidableExemptions() {
        return this.getHandle().getCollidableExemptions();
    }
    
    @Override
    public <T> T getMemory(final MemoryKey<T> memoryKey) {
        final Optional<?> memory = this.getHandle().getBrain().getMemoryInternal(CraftMemoryKey.bukkitToMinecraft(memoryKey));
        return (memory != null) ? memory.map((Function<?, ? extends T>)CraftMemoryMapper::fromNms).orElse(null) : null;
    }
    
    @Override
    public <T> void setMemory(final MemoryKey<T> memoryKey, final T t) {
        this.getHandle().getBrain().setMemory(CraftMemoryKey.bukkitToMinecraft(memoryKey), CraftMemoryMapper.toNms(t));
    }
    
    @Override
    public Sound getHurtSound() {
        final SoundEvent sound = this.getHandle().getHurtSound(this.getHandle().damageSources().generic());
        return (sound != null) ? CraftSound.minecraftToBukkit(sound) : null;
    }
    
    @Override
    public Sound getDeathSound() {
        final SoundEvent sound = this.getHandle().getDeathSound();
        return (sound != null) ? CraftSound.minecraftToBukkit(sound) : null;
    }
    
    @Override
    public Sound getFallDamageSound(final int fallHeight) {
        return CraftSound.minecraftToBukkit(this.getHandle().getFallDamageSound(fallHeight));
    }
    
    @Override
    public Sound getFallDamageSoundSmall() {
        return CraftSound.minecraftToBukkit(this.getHandle().getFallSounds().small());
    }
    
    @Override
    public Sound getFallDamageSoundBig() {
        return CraftSound.minecraftToBukkit(this.getHandle().getFallSounds().big());
    }
    
    @Override
    public Sound getDrinkingSound(final ItemStack itemStack) {
        return this.getEatingSound(itemStack);
    }
    
    @Override
    public Sound getEatingSound(final ItemStack itemStack) {
        Preconditions.checkArgument(itemStack != null, (Object)"itemStack must not be null");
        final net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(itemStack);
        final Consumable consumable = nms.get((DataComponentType<? extends Consumable>)DataComponents.CONSUMABLE);
        SoundEvent soundeffect = SoundEvents.GENERIC_DRINK.value();
        if (consumable != null) {
            final net.minecraft.world.entity.LivingEntity handle = this.getHandle();
            if (handle instanceof final Consumable.OverrideConsumeSound consumable_b) {
                soundeffect = consumable_b.getConsumeSound(nms);
            }
            else {
                soundeffect = consumable.sound().value();
            }
        }
        return CraftSound.minecraftToBukkit(soundeffect);
    }
    
    @Override
    public boolean canBreatheUnderwater() {
        return this.getHandle().canBreatheUnderwater();
    }
    
    @Override
    public EntityCategory getCategory() {
        throw new UnsupportedOperationException("Method no longer applicable. Use Tags instead.");
    }
    
    @Override
    public float getSidewaysMovement() {
        return this.getHandle().xxa;
    }
    
    @Override
    public float getForwardsMovement() {
        return this.getHandle().zza;
    }
    
    @Override
    public float getUpwardsMovement() {
        return this.getHandle().yya;
    }
    
    @Override
    public void startUsingItem(final EquipmentSlot hand) {
        Preconditions.checkArgument(hand != null, (Object)"hand must not be null");
        this.getHandle().startUsingItem(CraftEquipmentSlot.getHand(hand));
    }
    
    @Override
    public void completeUsingActiveItem() {
        this.getHandle().completeUsingItem();
    }
    
    @Override
    public ItemStack getActiveItem() {
        return this.getHandle().getUseItem().asBukkitMirror();
    }
    
    @Override
    public void clearActiveItem() {
        this.getHandle().stopUsingItem();
    }
    
    @Override
    public int getActiveItemRemainingTime() {
        return this.getHandle().getUseItemRemainingTicks();
    }
    
    @Override
    public void setActiveItemRemainingTime(final int ticks) {
        Preconditions.checkArgument(ticks >= 0, (Object)"ticks must be >= 0");
        Preconditions.checkArgument(ticks <= this.getHandle().getUseItem().getUseDuration(this.getHandle()), (Object)"ticks must be <= item use duration");
        this.getHandle().useItemRemaining = ticks;
    }
    
    @Override
    public int getActiveItemUsedTime() {
        return this.getHandle().getTicksUsingItem();
    }
    
    @Override
    public boolean hasActiveItem() {
        return this.getHandle().isUsingItem();
    }
    
    @Override
    public EquipmentSlot getActiveItemHand() {
        return CraftEquipmentSlot.getHand(this.getHandle().getUsedItemHand());
    }
    
    @Override
    public boolean isJumping() {
        return this.getHandle().jumping;
    }
    
    @Override
    public void setJumping(final boolean jumping) {
        this.getHandle().setJumping(jumping);
        if (jumping && this.getHandle() instanceof Mob) {
            ((Mob)this.getHandle()).getJumpControl().jump();
        }
    }
    
    @Override
    public void playPickupItemAnimation(final Item item, final int quantity) {
        this.getHandle().take(((CraftItem)item).getHandle(), quantity);
    }
    
    @Override
    public float getHurtDirection() {
        return this.getHandle().getHurtDir();
    }
    
    @Override
    public void setHurtDirection(final float hurtDirection) {
        throw new UnsupportedOperationException("Cannot set the hurt direction on a non player");
    }
    
    @Override
    public void knockback(final double strength, final double directionX, final double directionZ) {
        Preconditions.checkArgument(strength > 0.0, (Object)"Knockback strength must be > 0");
        this.getHandle().knockback(strength, directionX, directionZ);
    }
    
    @Override
    public void broadcastSlotBreak(final EquipmentSlot slot) {
        this.getHandle().level().broadcastEntityEvent(this.getHandle(), net.minecraft.world.entity.LivingEntity.entityEventForEquipmentBreak(CraftEquipmentSlot.getNMS(slot)));
    }
    
    @Override
    public void broadcastSlotBreak(final EquipmentSlot slot, final Collection<Player> players) {
        if (players.isEmpty()) {
            return;
        }
        final ClientboundEntityEventPacket packet = new ClientboundEntityEventPacket(this.getHandle(), net.minecraft.world.entity.LivingEntity.entityEventForEquipmentBreak(CraftEquipmentSlot.getNMS(slot)));
        players.forEach(player -> ((CraftPlayer)player).getHandle().connection.send(packet));
    }
    
    @Override
    public ItemStack damageItemStack(ItemStack stack, final int amount) {
        net.minecraft.world.item.ItemStack nmsStack;
        if (stack instanceof final CraftItemStack craftItemStack) {
            if (craftItemStack.handle == null || craftItemStack.handle.isEmpty()) {
                return stack;
            }
            nmsStack = craftItemStack.handle;
        }
        else {
            nmsStack = CraftItemStack.asNMSCopy(stack);
            stack = CraftItemStack.asCraftMirror(nmsStack);
        }
        this.damageItemStack0(nmsStack, amount, null);
        return stack;
    }
    
    @Override
    public void damageItemStack(final EquipmentSlot slot, final int amount) {
        final net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
        this.damageItemStack0(this.getHandle().getItemBySlot(nmsSlot), amount, nmsSlot);
    }
    
    private void damageItemStack0(final net.minecraft.world.item.ItemStack nmsStack, final int amount, final net.minecraft.world.entity.EquipmentSlot slot) {
        nmsStack.hurtAndBreak(amount, this.getHandle(), slot, true);
    }
    
    @NotNull
    @Override
    public TriState getFrictionState() {
        return this.getHandle().frictionState;
    }
    
    @Override
    public void setFrictionState(@NotNull final TriState state) {
        Preconditions.checkArgument(state != null, (Object)"state may not be null");
        this.getHandle().frictionState = state;
        this.getHandle().shouldUpdateOnVanillaFrictionChanges = (state == TriState.NOT_SET);
        this.getHandle().cachedDiscardFriction = !state.toBooleanOrElse(!this.getHandle().discardFriction);
    }
    
    @Override
    public float getBodyYaw() {
        return this.getHandle().getVisualRotationYInDegrees();
    }
    
    @Override
    public void setBodyYaw(final float bodyYaw) {
        this.getHandle().setYBodyRot(bodyYaw);
    }
    
    @Override
    public boolean canUseEquipmentSlot(final EquipmentSlot slot) {
        return this.getHandle().canUseSlot(CraftEquipmentSlot.getNMS(slot));
    }
    
    @Override
    public CombatTracker getCombatTracker() {
        return this.getHandle().getCombatTracker().paperCombatTracker;
    }
    
    @Override
    public Color getWaypointColor() {
        return this.getHandle().waypointIcon().color.map((Function<? super Integer, ? extends Color>)Color::fromARGB).orElse(null);
    }
    
    @Override
    public Key getWaypointStyle() {
        return PaperAdventure.asAdventure(this.getHandle().waypointIcon().style.identifier());
    }
    
    @Override
    public void setWaypointColor(final Color color) {
        final Optional<Integer> newColor = Optional.ofNullable(color).map((Function<? super Color, ? extends Integer>)Color::asARGB);
        if (Objects.equals(this.getHandle().waypointIcon().color, newColor)) {
            return;
        }
        this.getHandle().waypointIcon().color = newColor;
        this.updateWaypoint();
    }
    
    @Override
    public void setWaypointStyle(final Key key) {
        final ResourceKey<WaypointStyleAsset> newKey = (key == null) ? WaypointStyleAssets.DEFAULT : PaperAdventure.asVanilla(WaypointStyleAssets.ROOT_ID, key);
        if (Objects.equals(this.getHandle().waypointIcon().style, newKey)) {
            return;
        }
        this.getHandle().waypointIcon().style = newKey;
        this.updateWaypoint();
    }
    
    private void updateWaypoint() {
        final ServerWaypointManager manager = ((ServerLevel)this.getHandle().level()).getWaypointManager();
        manager.untrackWaypoint((WaypointTransmitter)this.getHandle());
        manager.trackWaypoint((WaypointTransmitter)this.getHandle());
    }
}
