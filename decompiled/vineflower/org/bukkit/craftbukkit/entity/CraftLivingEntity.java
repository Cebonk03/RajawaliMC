package org.bukkit.craftbukkit.entity;

import com.destroystokyo.paper.block.TargetBlockInfo;
import com.destroystokyo.paper.entity.TargetEntityInfo;
import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.world.damagesource.CombatTracker;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.util.TriState;
import net.minecraft.Optionull;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import org.bukkit.Color;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.damage.CraftDamageSource;
import org.bukkit.craftbukkit.entity.memory.CraftMemoryKey;
import org.bukkit.craftbukkit.entity.memory.CraftMemoryMapper;
import org.bukkit.craftbukkit.inventory.CraftEntityEquipment;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.potion.CraftPotionEffectType;
import org.bukkit.craftbukkit.potion.CraftPotionUtil;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.AbstractWindCharge;
import org.bukkit.entity.BreezeWindCharge;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.Egg;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityCategory;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Firework;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.LlamaSpit;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.SpectralArrow;
import org.bukkit.entity.ThrownExpBottle;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.Trident;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.memory.MemoryKey;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import org.spigotmc.AsyncCatcher;

public class CraftLivingEntity extends CraftEntity implements LivingEntity {
   private CraftEntityEquipment equipment;

   public CraftLivingEntity(CraftServer server, net.minecraft.world.entity.LivingEntity entity) {
      super(server, entity);
      if (entity instanceof Mob || entity instanceof ArmorStand || entity instanceof Mannequin) {
         this.equipment = new CraftEntityEquipment(this);
      }
   }

   public net.minecraft.world.entity.LivingEntity getHandle() {
      return (net.minecraft.world.entity.LivingEntity)super.entity;
   }

   @Override
   public double getHealth() {
      return Math.min(Math.max(0.0F, this.getHandle().getHealth()), this.getMaxHealth());
   }

   @Override
   public void setHealth(double health) {
      health = (float)health;
      Preconditions.checkArgument(
         health >= 0.0 && health <= this.getMaxHealth(),
         "Health value (%s) must be between 0 and %s. (attribute base value: %s%s)",
         health,
         this.getMaxHealth(),
         this.getHandle().getAttribute(Attributes.MAX_HEALTH).getBaseValue(),
         this instanceof CraftPlayer ? ", player: " + this.getName() : ""
      );
      if (this.getHandle().generation && health == 0.0) {
         this.getHandle().discard(null);
      } else {
         this.getHandle().setHealth((float)health);
         if (health == 0.0) {
            this.getHandle().die(this.getHandle().damageSources().generic());
         }
      }
   }

   @Override
   public void heal(double amount, EntityRegainHealthEvent.RegainReason reason) {
      this.getHandle().heal((float)amount, reason);
   }

   @Override
   public double getAbsorptionAmount() {
      return this.getHandle().getAbsorptionAmount();
   }

   @Override
   public void setAbsorptionAmount(double amount) {
      Preconditions.checkArgument(amount >= 0.0 && Double.isFinite(amount), "amount < 0 or non-finite");
      this.getHandle().setAbsorptionAmount((float)amount);
   }

   @Override
   public double getMaxHealth() {
      return this.getHandle().getMaxHealth();
   }

   @Override
   public void setMaxHealth(double amount) {
      Preconditions.checkArgument(amount > 0.0, "Max health amount (%s) must be greater than 0", amount);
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
   public double getEyeHeight(boolean ignorePose) {
      return this.getEyeHeight();
   }

   private List<Block> getLineOfSight(Set<Material> transparent, int maxDistance, int maxLength) {
      Preconditions.checkState(!this.getHandle().generation, "Cannot get line of sight during world generation");
      if (transparent == null) {
         transparent = Sets.newHashSet(Material.AIR, Material.CAVE_AIR, Material.VOID_AIR);
      }

      if (maxDistance > 120) {
         maxDistance = 120;
      }

      ArrayList<Block> blocks = new ArrayList<>();
      Iterator<Block> itr = new BlockIterator(this, maxDistance);

      while (itr.hasNext()) {
         Block block = itr.next();
         blocks.add(block);
         if (maxLength != 0 && blocks.size() > maxLength) {
            blocks.remove(0);
         }

         Material material = block.getType();
         if (!transparent.contains(material)) {
            break;
         }
      }

      return blocks;
   }

   @Override
   public List<Block> getLineOfSight(Set<Material> transparent, int maxDistance) {
      return this.getLineOfSight(transparent, maxDistance, 0);
   }

   @Override
   public Block getTargetBlock(Set<Material> transparent, int maxDistance) {
      List<Block> blocks = this.getLineOfSight(transparent, maxDistance, 1);
      return blocks.get(0);
   }

   @Override
   public Block getTargetBlock(int maxDistance, TargetBlockInfo.FluidMode fluidMode) {
      return this.getTargetBlockExact(maxDistance, fluidMode.bukkit);
   }

   @Override
   public BlockFace getTargetBlockFace(int maxDistance, TargetBlockInfo.FluidMode fluidMode) {
      return this.getTargetBlockFace(maxDistance, fluidMode.bukkit);
   }

   @Override
   public BlockFace getTargetBlockFace(int maxDistance, FluidCollisionMode fluidMode) {
      RayTraceResult result = this.rayTraceBlocks(maxDistance, fluidMode);
      return result != null ? result.getHitBlockFace() : null;
   }

   @Override
   public TargetBlockInfo getTargetBlockInfo(int maxDistance, TargetBlockInfo.FluidMode fluidMode) {
      RayTraceResult result = this.rayTraceBlocks(maxDistance, fluidMode.bukkit);
      return result != null && result.getHitBlock() != null && result.getHitBlockFace() != null
         ? new TargetBlockInfo(result.getHitBlock(), result.getHitBlockFace())
         : null;
   }

   @Override
   public Entity getTargetEntity(int maxDistance, boolean ignoreBlocks) {
      EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
      return rayTrace == null ? null : rayTrace.getEntity().getBukkitEntity();
   }

   @Override
   public TargetEntityInfo getTargetEntityInfo(int maxDistance, boolean ignoreBlocks) {
      EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
      return rayTrace == null
         ? null
         : new TargetEntityInfo(
            rayTrace.getEntity().getBukkitEntity(), new Vector(rayTrace.getLocation().x, rayTrace.getLocation().y, rayTrace.getLocation().z)
         );
   }

   @Override
   public RayTraceResult rayTraceEntities(int maxDistance, boolean ignoreBlocks) {
      EntityHitResult rayTrace = this.rayTraceEntity(maxDistance, ignoreBlocks);
      return rayTrace == null ? null : new RayTraceResult(CraftVector.toBukkit(rayTrace.getLocation()), rayTrace.getEntity().getBukkitEntity());
   }

   public EntityHitResult rayTraceEntity(int maxDistance, boolean ignoreBlocks) {
      EntityHitResult rayTrace = this.getHandle().getTargetEntity(maxDistance);
      if (rayTrace == null) {
         return null;
      }

      if (!ignoreBlocks) {
         HitResult rayTraceBlocks = this.getHandle().getRayTrace(maxDistance, ClipContext.Fluid.NONE);
         if (rayTraceBlocks != null) {
            Vec3 eye = this.getHandle().getEyePosition(1.0F);
            if (eye.distanceToSqr(rayTraceBlocks.getLocation()) <= eye.distanceToSqr(rayTrace.getLocation())) {
               return null;
            }
         }
      }

      return rayTrace;
   }

   @Override
   public List<Block> getLastTwoTargetBlocks(Set<Material> transparent, int maxDistance) {
      return this.getLineOfSight(transparent, maxDistance, 2);
   }

   @Override
   public Block getTargetBlockExact(int maxDistance, FluidCollisionMode fluidCollisionMode) {
      RayTraceResult hitResult = this.rayTraceBlocks(maxDistance, fluidCollisionMode);
      return hitResult != null ? hitResult.getHitBlock() : null;
   }

   @Override
   public RayTraceResult rayTraceBlocks(double maxDistance, FluidCollisionMode fluidCollisionMode) {
      Preconditions.checkState(!this.getHandle().generation, "Cannot ray tray blocks during world generation");
      Location eyeLocation = this.getEyeLocation();
      Vector direction = eyeLocation.getDirection();
      return this.getWorld().rayTraceBlocks(eyeLocation, direction, maxDistance, fluidCollisionMode, false);
   }

   @Override
   public int getRemainingAir() {
      return this.getHandle().getAirSupply();
   }

   @Override
   public void setRemainingAir(int ticks) {
      this.getHandle().setAirSupply(ticks);
   }

   @Override
   public int getMaximumAir() {
      return this.getHandle().maxAirTicks;
   }

   @Override
   public void setMaximumAir(int ticks) {
      this.getHandle().maxAirTicks = ticks;
   }

   @Override
   public ItemStack getItemInUse() {
      net.minecraft.world.item.ItemStack item = this.getHandle().getUseItem();
      return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
   }

   @Override
   public int getItemInUseTicks() {
      return this.getHandle().getUseItemRemainingTicks();
   }

   @Override
   public void setItemInUseTicks(int ticks) {
      this.getHandle().useItemRemaining = ticks;
   }

   @Override
   public int getArrowCooldown() {
      return this.getHandle().removeArrowTime;
   }

   @Override
   public void setArrowCooldown(int ticks) {
      Preconditions.checkArgument(ticks >= 0, "Amount of ticks before next arrow removal must be non-negative");
      this.getHandle().removeArrowTime = ticks;
   }

   @Override
   public int getArrowsInBody() {
      return this.getHandle().getArrowCount();
   }

   @Override
   public void setArrowsInBody(int count, boolean fireEvent) {
      Preconditions.checkArgument(count >= 0, "New arrow amount must be non-negative");
      if (!fireEvent) {
         this.getHandle().getEntityData().set(net.minecraft.world.entity.LivingEntity.DATA_ARROW_COUNT_ID, count);
      } else {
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
   public void setBeeStingerCooldown(int ticks) {
      Preconditions.checkArgument(ticks >= 0, "New amount of ticks before next bee stinger removal must be non-negative");
      this.getHandle().removeStingerTime = ticks;
   }

   @Override
   public int getBeeStingersInBody() {
      return this.getHandle().getStingerCount();
   }

   @Override
   public void setBeeStingersInBody(int count) {
      Preconditions.checkArgument(count >= 0, "New bee stinger amount must be >= 0");
      this.getHandle().setStingerCount(count);
   }

   @Override
   public void damage(double amount) {
      this.damage(amount, this.getHandle().damageSources().generic());
   }

   @Override
   public void damage(double amount, Entity source) {
      DamageSource reason = this.getHandle().damageSources().generic();
      if (source instanceof HumanEntity) {
         reason = this.getHandle().damageSources().playerAttack(((CraftHumanEntity)source).getHandle());
      } else if (source instanceof LivingEntity) {
         reason = this.getHandle().damageSources().mobAttack(((CraftLivingEntity)source).getHandle());
      }

      this.damage(amount, reason);
   }

   @Override
   public void damage(double amount, org.bukkit.damage.DamageSource damageSource) {
      Preconditions.checkArgument(damageSource != null, "damageSource cannot be null");
      this.damage(amount, ((CraftDamageSource)damageSource).getHandle());
   }

   private void damage(double amount, DamageSource damageSource) {
      Preconditions.checkArgument(damageSource != null, "damageSource cannot be null");
      Preconditions.checkState(!this.getHandle().generation, "Cannot damage entity during world generation");
      super.entity.hurt(damageSource, (float)amount);
   }

   @Override
   public Location getEyeLocation() {
      Location loc = this.getLocation();
      loc.setY(loc.getY() + this.getEyeHeight());
      return loc;
   }

   @Override
   public int getMaximumNoDamageTicks() {
      return this.getHandle().invulnerableDuration;
   }

   @Override
   public void setMaximumNoDamageTicks(int ticks) {
      this.getHandle().invulnerableDuration = ticks;
   }

   @Override
   public double getLastDamage() {
      return this.getHandle().lastHurt;
   }

   @Override
   public void setLastDamage(double damage) {
      this.getHandle().lastHurt = (float)damage;
   }

   @Override
   public int getNoDamageTicks() {
      return this.getHandle().invulnerableTime;
   }

   @Override
   public void setNoDamageTicks(int ticks) {
      this.getHandle().invulnerableTime = ticks;
   }

   @Override
   public int getNoActionTicks() {
      return this.getHandle().getNoActionTime();
   }

   @Override
   public void setNoActionTicks(int ticks) {
      Preconditions.checkArgument(ticks >= 0, "ticks must be >= 0");
      this.getHandle().setNoActionTime(ticks);
   }

   @Override
   public Player getKiller() {
      return Optionull.map(this.getHandle().getLastHurtByPlayer(), player -> (Player)player.getBukkitEntity());
   }

   @Override
   public void setKiller(Player killer) {
      ServerPlayer nmsKiller = killer == null ? null : ((CraftPlayer)killer).getHandle();
      this.getHandle().setLastHurtByMob(nmsKiller);
      if (nmsKiller != null) {
         this.getHandle().setLastHurtByPlayer(nmsKiller, UniverseConfig.ticksBeforeKillerReset);
      } else {
         this.getHandle().lastHurtByPlayer = null;
         this.getHandle().lastHurtByPlayerMemoryTime = 0;
      }
   }

   @Override
   public boolean addPotionEffect(PotionEffect effect, boolean force) {
      AsyncCatcher.catchOp("effect add");
      this.getHandle().addEffect(CraftPotionUtil.fromBukkit(effect), EntityPotionEffectEvent.Cause.PLUGIN);
      return true;
   }

   @Override
   public boolean addPotionEffects(Collection<PotionEffect> effects) {
      boolean success = true;

      for (PotionEffect effect : effects) {
         success &= this.addPotionEffect(effect);
      }

      return success;
   }

   @Override
   public boolean hasPotionEffect(PotionEffectType type) {
      return this.getHandle().hasEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type));
   }

   @Override
   public PotionEffect getPotionEffect(PotionEffectType type) {
      MobEffectInstance handle = this.getHandle().getEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type));
      return handle == null ? null : CraftPotionUtil.toBukkit(handle);
   }

   @Override
   public void removePotionEffect(PotionEffectType type) {
      this.getHandle().removeEffect(CraftPotionEffectType.bukkitToMinecraftHolder(type), EntityPotionEffectEvent.Cause.PLUGIN);
   }

   @Override
   public Collection<PotionEffect> getActivePotionEffects() {
      List<PotionEffect> effects = new ArrayList<>();

      for (MobEffectInstance handle : this.getHandle().activeEffects.values()) {
         effects.add(CraftPotionUtil.toBukkit(handle));
      }

      return effects;
   }

   @Override
   public boolean clearActivePotionEffects() {
      return this.getHandle().removeAllEffects(EntityPotionEffectEvent.Cause.PLUGIN);
   }

   @Override
   public <T extends Projectile> T launchProjectile(Class<? extends T> projectile, Vector velocity, Consumer<? super T> function) {
      Preconditions.checkState(!this.getHandle().generation, "Cannot launch projectile during world generation");
      Level world = ((CraftWorld)this.getWorld()).getHandle();
      net.minecraft.world.entity.Entity launch = null;
      if (Snowball.class.isAssignableFrom(projectile)) {
         launch = new net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball(
            world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SNOWBALL)
         );
         ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0F, 1.5F, 1.0F);
      } else if (Egg.class.isAssignableFrom(projectile)) {
         launch = new ThrownEgg(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.EGG));
         ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0F, 1.5F, 1.0F);
      } else if (EnderPearl.class.isAssignableFrom(projectile)) {
         launch = new ThrownEnderpearl(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ENDER_PEARL));
         ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0F, 1.5F, 1.0F);
      } else if (AbstractArrow.class.isAssignableFrom(projectile)) {
         if (TippedArrow.class.isAssignableFrom(projectile)) {
            launch = new Arrow(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ARROW), null);
            ((org.bukkit.entity.Arrow)launch.getBukkitEntity()).setBasePotionType(PotionType.WATER);
         } else if (SpectralArrow.class.isAssignableFrom(projectile)) {
            launch = new net.minecraft.world.entity.projectile.arrow.SpectralArrow(
               world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SPECTRAL_ARROW), null
            );
         } else if (Trident.class.isAssignableFrom(projectile)) {
            launch = new ThrownTrident(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.TRIDENT));
         } else {
            launch = new Arrow(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.ARROW), null);
         }

         ((net.minecraft.world.entity.projectile.arrow.AbstractArrow)launch)
            .shootFromRotation(
               this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0F, Trident.class.isAssignableFrom(projectile) ? 2.5F : 3.0F, 1.0F
            );
      } else if (ThrownPotion.class.isAssignableFrom(projectile)) {
         if (LingeringPotion.class.isAssignableFrom(projectile)) {
            launch = new ThrownLingeringPotion(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.LINGERING_POTION));
         } else {
            launch = new ThrownSplashPotion(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.SPLASH_POTION));
         }

         ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), -20.0F, 0.5F, 1.0F);
      } else if (ThrownExpBottle.class.isAssignableFrom(projectile)) {
         launch = new ThrownExperienceBottle(world, this.getHandle(), new net.minecraft.world.item.ItemStack(Items.EXPERIENCE_BOTTLE));
         ((ThrowableProjectile)launch).shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), -20.0F, 0.7F, 1.0F);
      } else if (FishHook.class.isAssignableFrom(projectile) && this.getHandle() instanceof net.minecraft.world.entity.player.Player) {
         launch = new FishingHook((net.minecraft.world.entity.player.Player)this.getHandle(), world, 0, 0);
      } else if (Fireball.class.isAssignableFrom(projectile)) {
         Location location = this.getEyeLocation();
         Vector direction = location.getDirection().multiply(10);
         Vec3 vec = new Vec3(direction.getX(), direction.getY(), direction.getZ());
         if (SmallFireball.class.isAssignableFrom(projectile)) {
            launch = new net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball(world, this.getHandle(), vec);
         } else if (WitherSkull.class.isAssignableFrom(projectile)) {
            launch = new net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull(world, this.getHandle(), vec);
         } else if (DragonFireball.class.isAssignableFrom(projectile)) {
            launch = new net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball(world, this.getHandle(), vec);
         } else if (AbstractWindCharge.class.isAssignableFrom(projectile)) {
            if (BreezeWindCharge.class.isAssignableFrom(projectile)) {
               launch = EntityType.BREEZE_WIND_CHARGE.create(world, EntitySpawnReason.TRIGGERED);
            } else {
               launch = EntityType.WIND_CHARGE.create(world, EntitySpawnReason.TRIGGERED);
            }

            ((net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)launch).setOwner(this.getHandle());
            ((net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge)launch)
               .shootFromRotation(this.getHandle(), this.getHandle().getXRot(), this.getHandle().getYRot(), 0.0F, 1.5F, 1.0F);
         } else {
            launch = new LargeFireball(world, this.getHandle(), vec, 1);
         }

         launch.projectileSource = this;
         launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
      } else if (LlamaSpit.class.isAssignableFrom(projectile)) {
         Location location = this.getEyeLocation();
         Vector direction = location.getDirection();
         launch = EntityType.LLAMA_SPIT.create(world, EntitySpawnReason.TRIGGERED);
         ((net.minecraft.world.entity.projectile.LlamaSpit)launch).setOwner(this.getHandle());
         ((net.minecraft.world.entity.projectile.LlamaSpit)launch).shoot(direction.getX(), direction.getY(), direction.getZ(), 1.5F, 10.0F);
         launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
      } else if (ShulkerBullet.class.isAssignableFrom(projectile)) {
         Location location = this.getEyeLocation();
         launch = new net.minecraft.world.entity.projectile.ShulkerBullet(world, this.getHandle(), null, null);
         launch.snapTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
      } else if (Firework.class.isAssignableFrom(projectile)) {
         Location location = this.getEyeLocation();
         launch = new FireworkRocketEntity(
            world, FireworkRocketEntity.getDefaultItem(), this.getHandle(), location.getX(), location.getY() - 0.15F, location.getZ(), true
         );
         float f2 = 0.0F;
         int projectileSize = 1;
         int i = 0;
         float f3 = projectileSize == 1 ? 0.0F : 2.0F * f2 / (projectileSize - 1);
         float f4 = (projectileSize - 1) % 2 * f3 / 2.0F;
         float f5 = 1.0F;
         float yaw = f4 + f5 * ((i + 1) / 2) * f3;
         Vec3 vec3 = this.getHandle().getUpVector(1.0F);
         Quaternionf quaternionf = new Quaternionf().setAngleAxis(yaw * (float) (Math.PI / 180.0), vec3.x, vec3.y, vec3.z);
         Vec3 vec32 = this.getHandle().getViewVector(1.0F);
         Vector3f vector3f = vec32.toVector3f().rotate(quaternionf);
         ((FireworkRocketEntity)launch).shoot(vector3f.x(), vector3f.y(), vector3f.z(), 1.6F, 1.0F);
      }

      Preconditions.checkArgument(launch != null, "Projectile (%s) not supported", projectile.getName());
      if (velocity != null) {
         launch.getBukkitEntity().setVelocity(velocity);
      }

      if (function != null) {
         function.accept((T)launch.getBukkitEntity());
      }

      world.addFreshEntity(launch);
      return (T)launch.getBukkitEntity();
   }

   @Override
   public boolean hasLineOfSight(Entity other) {
      Preconditions.checkState(!this.getHandle().generation, "Cannot check line of sight during world generation");
      return this.getHandle().hasLineOfSight(((CraftEntity)other).getHandle());
   }

   @Override
   public boolean hasLineOfSight(Location loc) {
      if (this.getHandle().level() != ((CraftWorld)loc.getWorld()).getHandle()) {
         return false;
      }

      Vec3 start = new Vec3(this.getHandle().getX(), this.getHandle().getEyeY(), this.getHandle().getZ());
      Vec3 end = new Vec3(loc.getX(), loc.getY(), loc.getZ());
      return end.distanceToSqr(start) > 16384.0
         ? false
         : this.getHandle().level().clipDirect(start, end, CollisionContext.of(this.getHandle())) == HitResult.Type.MISS;
   }

   @Override
   public boolean getRemoveWhenFarAway() {
      return this.getHandle() instanceof Mob && !((Mob)this.getHandle()).isPersistenceRequired();
   }

   @Override
   public void setRemoveWhenFarAway(boolean remove) {
      if (this.getHandle() instanceof Mob) {
         ((Mob)this.getHandle()).setPersistenceRequired(!remove);
      }
   }

   @Override
   public @NonNull EntityEquipment getEquipment() {
      return this.equipment;
   }

   @Override
   public void setCanPickupItems(boolean pickup) {
      if (this.getHandle() instanceof Mob) {
         ((Mob)this.getHandle()).setCanPickUpLoot(pickup);
      } else {
         this.getHandle().bukkitPickUpLoot = pickup;
      }
   }

   @Override
   public boolean getCanPickupItems() {
      return this.getHandle() instanceof Mob ? this.getHandle().canPickUpLoot() : this.getHandle().bukkitPickUpLoot;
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
   public boolean setLeashHolder(Entity holder) {
      return false;
   }

   @Override
   public boolean isGliding() {
      return this.getHandle().isFallFlying();
   }

   @Override
   public void setGliding(boolean gliding) {
      this.getHandle().setSharedFlag(7, gliding);
   }

   @Override
   public boolean isSwimming() {
      return this.getHandle().isSwimming();
   }

   @Override
   public void setSwimming(boolean swimming) {
      this.getHandle().setSwimming(swimming);
   }

   @Override
   public boolean isRiptiding() {
      return this.getHandle().isAutoSpinAttack();
   }

   @Override
   public void setRiptiding(boolean riptiding) {
      this.getHandle().setLivingEntityFlag(4, riptiding);
   }

   @Override
   public boolean isSleeping() {
      return this.getHandle().isSleeping();
   }

   @Override
   public boolean isClimbing() {
      Preconditions.checkState(!this.getHandle().generation, "Cannot check if climbing during world generation");
      return this.getHandle().onClimbable();
   }

   @Override
   public AttributeInstance getAttribute(Attribute attribute) {
      return this.getHandle().craftAttributes.getAttribute(attribute);
   }

   @Override
   public void registerAttribute(Attribute attribute) {
      this.getHandle().craftAttributes.registerAttribute(attribute);
   }

   @Override
   public void setAI(boolean ai) {
      if (this.getHandle() instanceof Mob) {
         ((Mob)this.getHandle()).setNoAi(!ai);
      }
   }

   @Override
   public boolean hasAI() {
      return this.getHandle() instanceof Mob ? !((Mob)this.getHandle()).isNoAi() : false;
   }

   @Override
   public void attack(Entity target) {
      Preconditions.checkArgument(target != null, "target == null");
      Preconditions.checkState(!this.getHandle().generation, "Cannot attack during world generation");
      if (this.getHandle() instanceof net.minecraft.world.entity.player.Player) {
         ((net.minecraft.world.entity.player.Player)this.getHandle()).attack(((CraftEntity)target).getHandle());
      } else {
         this.getHandle().doHurtTarget((ServerLevel)((CraftEntity)target).getHandle().level(), ((CraftEntity)target).getHandle());
      }
   }

   @Override
   public void swingMainHand() {
      Preconditions.checkState(!this.getHandle().generation, "Cannot swing hand during world generation");
      this.getHandle().swing(InteractionHand.MAIN_HAND, true);
   }

   @Override
   public void swingOffHand() {
      Preconditions.checkState(!this.getHandle().generation, "Cannot swing hand during world generation");
      this.getHandle().swing(InteractionHand.OFF_HAND, true);
   }

   @Override
   public void playHurtAnimation(float yaw) {
      if (this.getHandle().level() instanceof ServerLevel world) {
         float actualYaw = yaw + 90.0F;
         ClientboundHurtAnimationPacket packet = new ClientboundHurtAnimationPacket(this.getEntityId(), actualYaw);
         world.getChunkSource().sendToTrackingPlayersAndSelf(this.getHandle(), packet);
      }
   }

   @Override
   public void setCollidable(boolean collidable) {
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
   public <T> T getMemory(MemoryKey<T> memoryKey) {
      Optional<?> memory = this.getHandle().getBrain().getMemoryInternal(CraftMemoryKey.bukkitToMinecraft(memoryKey));
      return memory != null ? memory.map(CraftMemoryMapper::fromNms).orElse(null) : null;
   }

   @Override
   public <T> void setMemory(MemoryKey<T> memoryKey, T t) {
      this.getHandle().getBrain().setMemory(CraftMemoryKey.bukkitToMinecraft(memoryKey), CraftMemoryMapper.toNms(t));
   }

   @Override
   public Sound getHurtSound() {
      SoundEvent sound = this.getHandle().getHurtSound(this.getHandle().damageSources().generic());
      return sound != null ? CraftSound.minecraftToBukkit(sound) : null;
   }

   @Override
   public Sound getDeathSound() {
      SoundEvent sound = this.getHandle().getDeathSound();
      return sound != null ? CraftSound.minecraftToBukkit(sound) : null;
   }

   @Override
   public Sound getFallDamageSound(int fallHeight) {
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
   public Sound getDrinkingSound(ItemStack itemStack) {
      return this.getEatingSound(itemStack);
   }

   @Override
   public Sound getEatingSound(ItemStack itemStack) {
      Preconditions.checkArgument(itemStack != null, "itemStack must not be null");
      net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(itemStack);
      Consumable consumable = nms.get(DataComponents.CONSUMABLE);
      SoundEvent soundeffect = SoundEvents.GENERIC_DRINK.value();
      if (consumable != null) {
         if (this.getHandle() instanceof Consumable.OverrideConsumeSound consumable_b) {
            soundeffect = consumable_b.getConsumeSound(nms);
         } else {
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
   public void startUsingItem(EquipmentSlot hand) {
      Preconditions.checkArgument(hand != null, "hand must not be null");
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
   public void setActiveItemRemainingTime(int ticks) {
      Preconditions.checkArgument(ticks >= 0, "ticks must be >= 0");
      Preconditions.checkArgument(ticks <= this.getHandle().getUseItem().getUseDuration(this.getHandle()), "ticks must be <= item use duration");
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
   public void setJumping(boolean jumping) {
      this.getHandle().setJumping(jumping);
      if (jumping && this.getHandle() instanceof Mob) {
         ((Mob)this.getHandle()).getJumpControl().jump();
      }
   }

   @Override
   public void playPickupItemAnimation(Item item, int quantity) {
      this.getHandle().take(((CraftItem)item).getHandle(), quantity);
   }

   @Override
   public float getHurtDirection() {
      return this.getHandle().getHurtDir();
   }

   @Override
   public void setHurtDirection(float hurtDirection) {
      throw new UnsupportedOperationException("Cannot set the hurt direction on a non player");
   }

   @Override
   public void knockback(double strength, double directionX, double directionZ) {
      Preconditions.checkArgument(strength > 0.0, "Knockback strength must be > 0");
      this.getHandle().knockback(strength, directionX, directionZ);
   }

   @Override
   public void broadcastSlotBreak(EquipmentSlot slot) {
      this.getHandle()
         .level()
         .broadcastEntityEvent(this.getHandle(), net.minecraft.world.entity.LivingEntity.entityEventForEquipmentBreak(CraftEquipmentSlot.getNMS(slot)));
   }

   @Override
   public void broadcastSlotBreak(EquipmentSlot slot, Collection<Player> players) {
      if (!players.isEmpty()) {
         ClientboundEntityEventPacket packet = new ClientboundEntityEventPacket(
            this.getHandle(), net.minecraft.world.entity.LivingEntity.entityEventForEquipmentBreak(CraftEquipmentSlot.getNMS(slot))
         );
         players.forEach(player -> ((CraftPlayer)player).getHandle().connection.send(packet));
      }
   }

   @Override
   public ItemStack damageItemStack(ItemStack stack, int amount) {
      net.minecraft.world.item.ItemStack nmsStack;
      if (stack instanceof CraftItemStack craftItemStack) {
         if (craftItemStack.handle == null || craftItemStack.handle.isEmpty()) {
            return stack;
         }

         nmsStack = craftItemStack.handle;
      } else {
         nmsStack = CraftItemStack.asNMSCopy(stack);
         stack = CraftItemStack.asCraftMirror(nmsStack);
      }

      this.damageItemStack0(nmsStack, amount, null);
      return stack;
   }

   @Override
   public void damageItemStack(EquipmentSlot slot, int amount) {
      net.minecraft.world.entity.EquipmentSlot nmsSlot = CraftEquipmentSlot.getNMS(slot);
      this.damageItemStack0(this.getHandle().getItemBySlot(nmsSlot), amount, nmsSlot);
   }

   private void damageItemStack0(net.minecraft.world.item.ItemStack nmsStack, int amount, net.minecraft.world.entity.EquipmentSlot slot) {
      nmsStack.hurtAndBreak(amount, this.getHandle(), slot, true);
   }

   @NotNull
   @Override
   public TriState getFrictionState() {
      return this.getHandle().frictionState;
   }

   @Override
   public void setFrictionState(@NotNull TriState state) {
      Preconditions.checkArgument(state != null, "state may not be null");
      this.getHandle().frictionState = state;
      this.getHandle().shouldUpdateOnVanillaFrictionChanges = state == TriState.NOT_SET;
      this.getHandle().cachedDiscardFriction = !state.toBooleanOrElse(!this.getHandle().discardFriction);
   }

   @Override
   public float getBodyYaw() {
      return this.getHandle().getVisualRotationYInDegrees();
   }

   @Override
   public void setBodyYaw(float bodyYaw) {
      this.getHandle().setYBodyRot(bodyYaw);
   }

   @Override
   public boolean canUseEquipmentSlot(EquipmentSlot slot) {
      return this.getHandle().canUseSlot(CraftEquipmentSlot.getNMS(slot));
   }

   @Override
   public CombatTracker getCombatTracker() {
      return this.getHandle().getCombatTracker().paperCombatTracker;
   }

   @Override
   public Color getWaypointColor() {
      return this.getHandle().waypointIcon().color.<Color>map(Color::fromARGB).orElse(null);
   }

   @Override
   public Key getWaypointStyle() {
      return PaperAdventure.asAdventure(this.getHandle().waypointIcon().style.identifier());
   }

   @Override
   public void setWaypointColor(Color color) {
      Optional<Integer> newColor = Optional.ofNullable(color).map(Color::asARGB);
      if (!Objects.equals(this.getHandle().waypointIcon().color, newColor)) {
         this.getHandle().waypointIcon().color = newColor;
         this.updateWaypoint();
      }
   }

   @Override
   public void setWaypointStyle(Key key) {
      ResourceKey<WaypointStyleAsset> newKey = key == null ? WaypointStyleAssets.DEFAULT : PaperAdventure.asVanilla(WaypointStyleAssets.ROOT_ID, key);
      if (!Objects.equals(this.getHandle().waypointIcon().style, newKey)) {
         this.getHandle().waypointIcon().style = newKey;
         this.updateWaypoint();
      }
   }

   private void updateWaypoint() {
      ServerWaypointManager manager = ((ServerLevel)this.getHandle().level()).getWaypointManager();
      manager.untrackWaypoint(this.getHandle());
      manager.trackWaypoint(this.getHandle());
   }
}
