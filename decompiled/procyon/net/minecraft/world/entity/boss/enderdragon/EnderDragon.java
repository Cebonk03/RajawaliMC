// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.boss.enderdragon;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.google.common.collect.Lists;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityReference;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.entity.EntityDeathEvent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Material;
import org.bukkit.event.entity.EntityExplodeEvent;
import net.minecraft.world.level.block.state.BlockState;
import com.destroystokyo.paper.event.block.TNTPrimeEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.tags.BlockTags;
import org.bukkit.block.Block;
import java.util.ArrayList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import java.util.Iterator;
import java.util.List;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.MoverType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.pathfinder.BinaryHeap;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhaseManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.network.syncher.EntityDataAccessor;
import org.slf4j.Logger;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Mob;

public class EnderDragon extends Mob implements Enemy
{
    private static final Logger LOGGER;
    public static final EntityDataAccessor<Integer> DATA_PHASE;
    private static final TargetingConditions CRYSTAL_DESTROY_TARGETING;
    private static final int GROWL_INTERVAL_MIN = 200;
    private static final int GROWL_INTERVAL_MAX = 400;
    private static final float SITTING_ALLOWED_DAMAGE_PERCENTAGE = 0.25f;
    private static final String DRAGON_DEATH_TIME_KEY = "DragonDeathTime";
    private static final String DRAGON_PHASE_KEY = "DragonPhase";
    private static final int DEFAULT_DEATH_TIME = 0;
    public final DragonFlightHistory flightHistory;
    public final EnderDragonPart[] subEntities;
    public final EnderDragonPart head;
    private final EnderDragonPart neck;
    private final EnderDragonPart body;
    private final EnderDragonPart tail1;
    private final EnderDragonPart tail2;
    private final EnderDragonPart tail3;
    private final EnderDragonPart wing1;
    private final EnderDragonPart wing2;
    public float oFlapTime;
    public float flapTime;
    public boolean inWall;
    public int dragonDeathTime;
    public float yRotA;
    public EndCrystal nearestCrystal;
    private EndDragonFight dragonFight;
    private BlockPos fightOrigin;
    private final EnderDragonPhaseManager phaseManager;
    private int growlTime;
    private float sittingDamageReceived;
    private final Node[] nodes;
    private final int[] nodeAdjacency;
    private final BinaryHeap openSet;
    private final Explosion explosionSource;
    private BlockPos podium;
    
    public EnderDragon(final EntityType<? extends EnderDragon> type, final Level level) {
        super(EntityType.ENDER_DRAGON, level);
        this.flightHistory = new DragonFlightHistory();
        this.dragonDeathTime = 0;
        this.fightOrigin = BlockPos.ZERO;
        this.growlTime = 100;
        this.nodes = new Node[24];
        this.nodeAdjacency = new int[24];
        this.openSet = new BinaryHeap();
        this.head = new EnderDragonPart(this, "head", 1.0f, 1.0f);
        this.neck = new EnderDragonPart(this, "neck", 3.0f, 3.0f);
        this.body = new EnderDragonPart(this, "body", 5.0f, 3.0f);
        this.tail1 = new EnderDragonPart(this, "tail", 2.0f, 2.0f);
        this.tail2 = new EnderDragonPart(this, "tail", 2.0f, 2.0f);
        this.tail3 = new EnderDragonPart(this, "tail", 2.0f, 2.0f);
        this.wing1 = new EnderDragonPart(this, "wing", 4.0f, 2.0f);
        this.wing2 = new EnderDragonPart(this, "wing", 4.0f, 2.0f);
        this.subEntities = new EnderDragonPart[] { this.head, this.neck, this.body, this.tail1, this.tail2, this.tail3, this.wing1, this.wing2 };
        this.setHealth(this.getMaxHealth());
        super.noPhysics = true;
        this.phaseManager = new EnderDragonPhaseManager(this);
        this.explosionSource = new ServerExplosion(level.getMinecraftWorld(), this, null, null, new Vec3(Double.NaN, Double.NaN, Double.NaN), Float.NaN, true, Explosion.BlockInteraction.DESTROY);
    }
    
    public void setDragonFight(final EndDragonFight dragonFight) {
        this.dragonFight = dragonFight;
    }
    
    public void setFightOrigin(final BlockPos fightOrigin) {
        this.fightOrigin = fightOrigin;
    }
    
    public BlockPos getFightOrigin() {
        return this.fightOrigin;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0).add(Attributes.CAMERA_DISTANCE, 16.0);
    }
    
    public BlockPos getPodium() {
        if (this.podium == null) {
            return EndPodiumFeature.getLocation(this.getFightOrigin());
        }
        return this.podium;
    }
    
    public void setPodium(final BlockPos blockPos) {
        this.podium = blockPos;
    }
    
    public boolean isFlapping() {
        final float cos = Mth.cos(this.flapTime * 6.2831855f);
        final float cos2 = Mth.cos(this.oFlapTime * 6.2831855f);
        return cos2 <= -0.3f && cos >= -0.3f;
    }
    
    public void onFlap() {
        if (this.level().isClientSide() && !this.isSilent()) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, this.getSoundSource(), 5.0f, 0.8f + super.random.nextFloat() * 0.3f, false);
        }
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(EnderDragon.DATA_PHASE, EnderDragonPhase.HOVERING.getId());
    }
    
    @Override
    public void aiStep() {
        this.processFlappingMovement();
        if (this.level().isClientSide()) {
            this.setHealth(this.getHealth());
            if (!this.isSilent() && !this.phaseManager.getCurrentPhase().isSitting() && --this.growlTime < 0) {
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_GROWL, this.getSoundSource(), 2.5f, 0.8f + super.random.nextFloat() * 0.3f, false);
                this.growlTime = 200 + super.random.nextInt(200);
            }
        }
        if (this.dragonFight == null) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                final EndDragonFight dragonFight = serverLevel.getDragonFight();
                if (dragonFight != null && this.getUUID().equals(dragonFight.getDragonUUID())) {
                    this.dragonFight = dragonFight;
                }
            }
        }
        this.oFlapTime = this.flapTime;
        if (this.isDeadOrDying()) {
            final float f = (super.random.nextFloat() - 0.5f) * 8.0f;
            final float f2 = (super.random.nextFloat() - 0.5f) * 4.0f;
            final float f3 = (super.random.nextFloat() - 0.5f) * 8.0f;
            this.level().addParticle(ParticleTypes.EXPLOSION, this.getX() + f, this.getY() + 2.0 + f2, this.getZ() + f3, 0.0, 0.0, 0.0);
        }
        else {
            this.checkCrystals();
            final Vec3 deltaMovement = this.getDeltaMovement();
            float f2 = 0.2f / ((float)deltaMovement.horizontalDistance() * 10.0f + 1.0f);
            f2 *= (float)Math.pow(2.0, deltaMovement.y);
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.flapTime += 0.1f;
            }
            else if (this.inWall) {
                this.flapTime += f2 * 0.5f;
            }
            else {
                this.flapTime += f2;
            }
            this.setYRot(Mth.wrapDegrees(this.getYRot()));
            if (this.isNoAi()) {
                this.flapTime = 0.5f;
            }
            else {
                this.flightHistory.record(this.getY(), this.getYRot());
                final Level level2 = this.level();
                if (level2 instanceof final ServerLevel serverLevel2) {
                    DragonPhaseInstance currentPhase = this.phaseManager.getCurrentPhase();
                    currentPhase.doServerTick(serverLevel2);
                    if (this.phaseManager.getCurrentPhase() != currentPhase) {
                        currentPhase = this.phaseManager.getCurrentPhase();
                        currentPhase.doServerTick(serverLevel2);
                    }
                    final Vec3 flyTargetLocation = currentPhase.getFlyTargetLocation();
                    if (flyTargetLocation != null && currentPhase.getPhase() != EnderDragonPhase.HOVERING) {
                        final double d = flyTargetLocation.x - this.getX();
                        double d2 = flyTargetLocation.y - this.getY();
                        final double d3 = flyTargetLocation.z - this.getZ();
                        final double d4 = d * d + d2 * d2 + d3 * d3;
                        final float flySpeed = currentPhase.getFlySpeed();
                        final double squareRoot = Math.sqrt(d * d + d3 * d3);
                        if (squareRoot > 0.0) {
                            d2 = Mth.clamp(d2 / squareRoot, -flySpeed, flySpeed);
                        }
                        this.setDeltaMovement(this.getDeltaMovement().add(0.0, d2 * 0.01, 0.0));
                        this.setYRot(Mth.wrapDegrees(this.getYRot()));
                        final Vec3 vec3 = flyTargetLocation.subtract(this.getX(), this.getY(), this.getZ()).normalize();
                        final Vec3 vec4 = new Vec3(Mth.sin(this.getYRot() * 0.017453292f), this.getDeltaMovement().y, -Mth.cos(this.getYRot() * 0.017453292f)).normalize();
                        final float max = Math.max(((float)vec4.dot(vec3) + 0.5f) / 1.5f, 0.0f);
                        if (Math.abs(d) > 9.999999747378752E-6 || Math.abs(d3) > 9.999999747378752E-6) {
                            final float f4 = Mth.clamp(Mth.wrapDegrees(180.0f - (float)Mth.atan2(d, d3) * 57.295776f - this.getYRot()), -50.0f, 50.0f);
                            this.yRotA *= 0.8f;
                            this.yRotA += f4 * currentPhase.getTurnSpeed();
                            this.setYRot(this.getYRot() + this.yRotA * 0.1f);
                        }
                        final float f4 = (float)(2.0 / (d4 + 1.0));
                        final float f5 = 0.06f;
                        this.moveRelative(0.06f * (max * f4 + (1.0f - f4)), new Vec3(0.0, 0.0, -1.0));
                        if (this.inWall) {
                            this.move(MoverType.SELF, this.getDeltaMovement().scale(0.800000011920929));
                        }
                        else {
                            this.move(MoverType.SELF, this.getDeltaMovement());
                        }
                        final Vec3 vec5 = this.getDeltaMovement().normalize();
                        final double d5 = 0.8 + 0.15 * (vec5.dot(vec4) + 1.0) / 2.0;
                        this.setDeltaMovement(this.getDeltaMovement().multiply(d5, 0.9100000262260437, d5));
                    }
                }
                else {
                    super.interpolation.interpolate();
                    this.phaseManager.getCurrentPhase().doClientTick();
                }
                if (!this.level().isClientSide()) {
                    this.applyEffectsFromBlocks();
                }
                super.yBodyRot = this.getYRot();
                final Vec3[] vec3s = new Vec3[this.subEntities.length];
                for (int i = 0; i < this.subEntities.length; ++i) {
                    vec3s[i] = new Vec3(this.subEntities[i].getX(), this.subEntities[i].getY(), this.subEntities[i].getZ());
                }
                final float f6 = (float)(this.flightHistory.get(5).y() - this.flightHistory.get(10).y()) * 10.0f * 0.017453292f;
                final float cos = Mth.cos(f6);
                final float sin = Mth.sin(f6);
                final float f7 = this.getYRot() * 0.017453292f;
                final float sin2 = Mth.sin(f7);
                final float cos2 = Mth.cos(f7);
                this.tickPart(this.body, sin2 * 0.5f, 0.0, -cos2 * 0.5f);
                this.tickPart(this.wing1, cos2 * 4.5f, 2.0, sin2 * 4.5f);
                this.tickPart(this.wing2, cos2 * -4.5f, 2.0, sin2 * -4.5f);
                final Level level3 = this.level();
                if (level3 instanceof final ServerLevel serverLevel3) {
                    if (super.hurtTime == 0) {
                        this.knockBack(serverLevel3, serverLevel3.getEntities(this, this.wing1.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                        this.knockBack(serverLevel3, serverLevel3.getEntities(this, this.wing2.getBoundingBox().inflate(4.0, 2.0, 4.0).move(0.0, -2.0, 0.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                        this.hurt(serverLevel3, serverLevel3.getEntities(this, this.head.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                        this.hurt(serverLevel3, serverLevel3.getEntities(this, this.neck.getBoundingBox().inflate(1.0), EntitySelector.NO_CREATIVE_OR_SPECTATOR));
                    }
                }
                final float sin3 = Mth.sin(this.getYRot() * 0.017453292f - this.yRotA * 0.01f);
                final float cos3 = Mth.cos(this.getYRot() * 0.017453292f - this.yRotA * 0.01f);
                final float headYOffset = this.getHeadYOffset();
                this.tickPart(this.head, sin3 * 6.5f * cos, headYOffset + sin * 6.5f, -cos3 * 6.5f * cos);
                this.tickPart(this.neck, sin3 * 5.5f * cos, headYOffset + sin * 5.5f, -cos3 * 5.5f * cos);
                final DragonFlightHistory.Sample sample = this.flightHistory.get(5);
                for (int i2 = 0; i2 < 3; ++i2) {
                    EnderDragonPart enderDragonPart = null;
                    if (i2 == 0) {
                        enderDragonPart = this.tail1;
                    }
                    if (i2 == 1) {
                        enderDragonPart = this.tail2;
                    }
                    if (i2 == 2) {
                        enderDragonPart = this.tail3;
                    }
                    final DragonFlightHistory.Sample sample2 = this.flightHistory.get(12 + i2 * 2);
                    final float f8 = this.getYRot() * 0.017453292f + this.rotWrap(sample2.yRot() - sample.yRot()) * 0.017453292f;
                    final float sin4 = Mth.sin(f8);
                    final float maxx = Mth.cos(f8);
                    final float f4 = 1.5f;
                    final float f5 = (i2 + 1) * 2.0f;
                    this.tickPart(enderDragonPart, -(sin2 * 1.5f + sin4 * f5) * cos, sample2.y() - sample.y() - (f5 + 1.5f) * sin + 1.5, (cos2 * 1.5f + maxx * f5) * cos);
                }
                final Level level4 = this.level();
                if (level4 instanceof final ServerLevel serverLevel4) {
                    this.inWall = (this.checkWalls(serverLevel4, this.head.getBoundingBox()) | this.checkWalls(serverLevel4, this.neck.getBoundingBox()) | this.checkWalls(serverLevel4, this.body.getBoundingBox()));
                    if (this.dragonFight != null) {
                        this.dragonFight.updateDragon(this);
                    }
                }
                for (int i2 = 0; i2 < this.subEntities.length; ++i2) {
                    this.subEntities[i2].xo = vec3s[i2].x;
                    this.subEntities[i2].yo = vec3s[i2].y;
                    this.subEntities[i2].zo = vec3s[i2].z;
                    this.subEntities[i2].xOld = vec3s[i2].x;
                    this.subEntities[i2].yOld = vec3s[i2].y;
                    this.subEntities[i2].zOld = vec3s[i2].z;
                }
            }
        }
    }
    
    private void tickPart(final EnderDragonPart part, final double offsetX, final double offsetY, final double offsetZ) {
        part.setPos(this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ);
    }
    
    private float getHeadYOffset() {
        if (this.phaseManager.getCurrentPhase().isSitting()) {
            return -1.0f;
        }
        final DragonFlightHistory.Sample sample = this.flightHistory.get(5);
        final DragonFlightHistory.Sample sample2 = this.flightHistory.get(0);
        return (float)(sample.y() - sample2.y());
    }
    
    private void checkCrystals() {
        if (this.nearestCrystal != null) {
            if (this.nearestCrystal.isRemoved()) {
                this.nearestCrystal = null;
            }
            else if (super.tickCount % 10 == 0 && this.getHealth() < this.getMaxHealth()) {
                final EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), 1.0, EntityRegainHealthEvent.RegainReason.ENDER_CRYSTAL);
                if (event.callEvent()) {
                    this.setHealth((float)(this.getHealth() + event.getAmount()));
                }
            }
        }
        if (super.random.nextInt(10) == 0) {
            final List<EndCrystal> entitiesOfClass = this.level().getEntitiesOfClass(EndCrystal.class, this.getBoundingBox().inflate(32.0));
            EndCrystal endCrystal = null;
            double d = Double.MAX_VALUE;
            for (final EndCrystal endCrystal2 : entitiesOfClass) {
                final double d2 = endCrystal2.distanceToSqr(this);
                if (d2 < d) {
                    d = d2;
                    endCrystal = endCrystal2;
                }
            }
            this.nearestCrystal = endCrystal;
        }
    }
    
    private void knockBack(final ServerLevel level, final List<Entity> targets) {
        final double d = (this.body.getBoundingBox().minX + this.body.getBoundingBox().maxX) / 2.0;
        final double d2 = (this.body.getBoundingBox().minZ + this.body.getBoundingBox().maxZ) / 2.0;
        for (final Entity entity : targets) {
            if (entity instanceof final LivingEntity livingEntity) {
                final double d3 = entity.getX() - d;
                final double d4 = entity.getZ() - d2;
                final double max = Math.max(d3 * d3 + d4 * d4, 0.1);
                entity.push(d3 / max * 4.0, 0.20000000298023224, d4 / max * 4.0, this);
                if (this.phaseManager.getCurrentPhase().isSitting() || livingEntity.getLastHurtByMobTimestamp() >= entity.tickCount - 2) {
                    continue;
                }
                final DamageSource damageSource = this.damageSources().mobAttack(this);
                entity.hurtServer(level, damageSource, 5.0f);
                EnchantmentHelper.doPostAttackEffects(level, entity, damageSource);
            }
        }
    }
    
    private void hurt(final ServerLevel level, final List<Entity> entities) {
        for (final Entity entity : entities) {
            if (entity instanceof LivingEntity) {
                final DamageSource damageSource = this.damageSources().mobAttack(this);
                entity.hurtServer(level, damageSource, 10.0f);
                EnchantmentHelper.doPostAttackEffects(level, entity, damageSource);
            }
        }
    }
    
    private float rotWrap(final double angle) {
        return (float)Mth.wrapDegrees(angle);
    }
    
    private boolean checkWalls(final ServerLevel level, final AABB box) {
        final int floor = Mth.floor(box.minX);
        final int floor2 = Mth.floor(box.minY);
        final int floor3 = Mth.floor(box.minZ);
        final int floor4 = Mth.floor(box.maxX);
        final int floor5 = Mth.floor(box.maxY);
        final int floor6 = Mth.floor(box.maxZ);
        boolean flag = false;
        boolean flag2 = false;
        final List<Block> destroyedBlocks = new ArrayList<Block>();
        for (int i = floor; i <= floor4; ++i) {
            for (int i2 = floor2; i2 <= floor5; ++i2) {
                for (int i3 = floor3; i3 <= floor6; ++i3) {
                    final BlockPos blockPos = new BlockPos(i, i2, i3);
                    final BlockState blockState = level.getBlockState(blockPos);
                    if (!blockState.isAir() && !blockState.is(BlockTags.DRAGON_TRANSPARENT)) {
                        if (level.getGameRules().get(GameRules.MOB_GRIEFING) && !blockState.is(BlockTags.DRAGON_IMMUNE)) {
                            flag2 = true;
                            destroyedBlocks.add(CraftBlock.at(level, blockPos));
                        }
                        else {
                            flag = true;
                        }
                    }
                }
            }
        }
        if (!flag2) {
            return flag;
        }
        final EntityExplodeEvent event = CraftEventFactory.callEntityExplodeEvent(this, destroyedBlocks, 0.0f, this.explosionSource.getBlockInteraction());
        if (event.isCancelled()) {
            return flag;
        }
        if (event.getYield() == 0.0f) {
            for (final Block block : event.blockList()) {
                this.level().removeBlock(new BlockPos(block.getX(), block.getY(), block.getZ()), false);
            }
        }
        else {
            for (final Block block : event.blockList()) {
                final Material blockType = block.getType();
                if (blockType.isAir()) {
                    continue;
                }
                final CraftBlock craftBlock = (CraftBlock)block;
                final BlockPos pos = craftBlock.getPosition();
                final net.minecraft.world.level.block.Block nmsBlock = craftBlock.getNMS().getBlock();
                if (nmsBlock.dropFromExplosion(this.explosionSource)) {
                    final BlockEntity blockEntity = craftBlock.getNMS().hasBlockEntity() ? this.level().getBlockEntity(pos) : null;
                    final LootParams.Builder builder = new LootParams.Builder((ServerLevel)this.level()).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY).withParameter(LootContextParams.EXPLOSION_RADIUS, 1.0f / event.getYield()).withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
                    craftBlock.getNMS().getDrops(builder).forEach(stack -> net.minecraft.world.level.block.Block.popResource(this.level(), pos, stack));
                    craftBlock.getNMS().spawnAfterBreak((ServerLevel)this.level(), pos, ItemStack.EMPTY, false);
                }
                final Block tntBlock = CraftBlock.at(this.level(), pos);
                if (!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.EXPLOSION, this.explosionSource.getIndirectSourceEntity().getBukkitEntity()).callEvent()) {
                    continue;
                }
                nmsBlock.wasExploded((ServerLevel)this.level(), pos, this.explosionSource);
                this.level().removeBlock(pos, false);
            }
        }
        if (flag2) {
            final BlockPos blockPos2 = new BlockPos(floor + super.random.nextInt(floor4 - floor + 1), floor2 + super.random.nextInt(floor5 - floor2 + 1), floor3 + super.random.nextInt(floor6 - floor3 + 1));
            level.levelEvent(2008, blockPos2, 0);
        }
        return flag;
    }
    
    public boolean hurt(final ServerLevel level, final EnderDragonPart part, final DamageSource damageSource, float amount) {
        if (this.phaseManager.getCurrentPhase().getPhase() == EnderDragonPhase.DYING) {
            return false;
        }
        amount = this.phaseManager.getCurrentPhase().onHurt(damageSource, amount);
        if (part != this.head) {
            amount = amount / 4.0f + Math.min(amount, 1.0f);
        }
        if (amount < 0.01f) {
            return false;
        }
        if (damageSource.getEntity() instanceof Player || damageSource.is(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS)) {
            final float health = this.getHealth();
            this.reallyHurt(level, damageSource, amount);
            if (this.isDeadOrDying() && !this.phaseManager.getCurrentPhase().isSitting()) {
                this.setHealth(1.0f);
                this.phaseManager.setPhase(EnderDragonPhase.DYING);
            }
            if (this.phaseManager.getCurrentPhase().isSitting()) {
                this.sittingDamageReceived = this.sittingDamageReceived + health - this.getHealth();
                if (this.sittingDamageReceived > 0.25f * this.getMaxHealth()) {
                    this.sittingDamageReceived = 0.0f;
                    this.phaseManager.setPhase(EnderDragonPhase.TAKEOFF);
                }
            }
        }
        return true;
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return this.hurt(level, this.body, damageSource, amount);
    }
    
    protected void reallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount) {
        super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public void kill(final ServerLevel level) {
        super.silentDeath = true;
        final EntityDeathEvent deathEvent = CraftEventFactory.callEntityDeathEvent(this, this.damageSources().genericKill());
        if (deathEvent.isCancelled()) {
            super.silentDeath = false;
            return;
        }
        this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
        this.gameEvent(GameEvent.ENTITY_DIE);
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
            this.dragonFight.setDragonKilled(this);
        }
    }
    
    @Override
    protected void tickDeath() {
        if (this.dragonFight != null) {
            this.dragonFight.updateDragon(this);
        }
        ++this.dragonDeathTime;
        if (this.dragonDeathTime >= 180 && this.dragonDeathTime <= 200) {
            final float f = (super.random.nextFloat() - 0.5f) * 8.0f;
            final float f2 = (super.random.nextFloat() - 0.5f) * 4.0f;
            final float f3 = (super.random.nextFloat() - 0.5f) * 8.0f;
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + f, this.getY() + 2.0 + f2, this.getZ() + f3, 0.0, 0.0, 0.0);
        }
        final int i = super.expToDrop;
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.dragonDeathTime > 150 && this.dragonDeathTime % 5 == 0) {
                net.minecraft.world.entity.ExperienceOrb.awardWithDirection(serverLevel, this.position(), Vec3.ZERO, Mth.floor(i * 0.08f), ExperienceOrb.SpawnReason.ENTITY_DEATH, EntityReference.get(super.lastHurtByPlayer, this.level(), Player.class), this);
            }
            if (this.dragonDeathTime == 1 && !this.isSilent()) {
                final int viewDistance = serverLevel.getCraftServer().getViewDistance() * 16;
                for (final ServerPlayer player : serverLevel.getPlayersForGlobalSoundGamerule()) {
                    final double deltaX = this.getX() - player.getX();
                    final double deltaZ = this.getZ() - player.getZ();
                    final double distanceSquared = Mth.square(deltaX) + Mth.square(deltaZ);
                    final double soundRadiusSquared = serverLevel.getGlobalSoundRangeSquared(config -> config.dragonDeathSoundRadius);
                    if (!serverLevel.getGameRules().get(GameRules.GLOBAL_SOUND_EVENTS) && distanceSquared > soundRadiusSquared) {
                        continue;
                    }
                    if (distanceSquared > Mth.square(viewDistance)) {
                        final double deltaLength = Math.sqrt(distanceSquared);
                        final double relativeX = player.getX() + deltaX / deltaLength * viewDistance;
                        final double relativeZ = player.getZ() + deltaZ / deltaLength * viewDistance;
                        player.connection.send(new ClientboundLevelEventPacket(1028, new BlockPos((int)relativeX, (int)this.getY(), (int)relativeZ), 0, true));
                    }
                    else {
                        player.connection.send(new ClientboundLevelEventPacket(1028, new BlockPos((int)this.getX(), (int)this.getY(), (int)this.getZ()), 0, true));
                    }
                }
            }
        }
        final Vec3 vec3 = new Vec3(0.0, 0.10000000149011612, 0.0);
        this.move(MoverType.SELF, vec3);
        for (final EnderDragonPart enderDragonPart : this.subEntities) {
            enderDragonPart.setOldPosAndRot();
            enderDragonPart.setPos(enderDragonPart.position().add(vec3));
        }
        if (this.dragonDeathTime == 200) {
            final Level level2 = this.level();
            if (level2 instanceof final ServerLevel serverLevel2) {
                net.minecraft.world.entity.ExperienceOrb.awardWithDirection(serverLevel2, this.position(), Vec3.ZERO, Mth.floor(i * 0.2f), ExperienceOrb.SpawnReason.ENTITY_DEATH, EntityReference.get(super.lastHurtByPlayer, this.level(), Player.class), this);
                if (this.dragonFight != null) {
                    this.dragonFight.setDragonKilled(this);
                }
                this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
                this.gameEvent(GameEvent.ENTITY_DIE);
            }
        }
    }
    
    public int findClosestNode() {
        if (this.nodes[0] == null) {
            for (int i = 0; i < 24; ++i) {
                int i2 = 5;
                int floor;
                int floor2;
                if (i < 12) {
                    floor = Mth.floor(60.0f * Mth.cos(2.0f * (-3.1415927f + 0.2617994f * i)));
                    floor2 = Mth.floor(60.0f * Mth.sin(2.0f * (-3.1415927f + 0.2617994f * i)));
                }
                else if (i < 20) {
                    final int i3 = i - 12;
                    floor = Mth.floor(40.0f * Mth.cos(2.0f * (-3.1415927f + 0.3926991f * i3)));
                    floor2 = Mth.floor(40.0f * Mth.sin(2.0f * (-3.1415927f + 0.3926991f * i3)));
                    i2 += 10;
                }
                else {
                    final int var7 = i - 20;
                    floor = Mth.floor(20.0f * Mth.cos(2.0f * (-3.1415927f + 0.7853982f * var7)));
                    floor2 = Mth.floor(20.0f * Mth.sin(2.0f * (-3.1415927f + 0.7853982f * var7)));
                }
                final int max = Math.max(73, this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(floor, 0, floor2)).getY() + i2);
                this.nodes[i] = new Node(floor, max, floor2);
            }
            this.nodeAdjacency[0] = 6146;
            this.nodeAdjacency[1] = 8197;
            this.nodeAdjacency[2] = 8202;
            this.nodeAdjacency[3] = 16404;
            this.nodeAdjacency[4] = 32808;
            this.nodeAdjacency[5] = 32848;
            this.nodeAdjacency[6] = 65696;
            this.nodeAdjacency[7] = 131392;
            this.nodeAdjacency[8] = 131712;
            this.nodeAdjacency[9] = 263424;
            this.nodeAdjacency[10] = 526848;
            this.nodeAdjacency[11] = 525313;
            this.nodeAdjacency[12] = 1581057;
            this.nodeAdjacency[13] = 3166214;
            this.nodeAdjacency[14] = 2138120;
            this.nodeAdjacency[15] = 6373424;
            this.nodeAdjacency[16] = 4358208;
            this.nodeAdjacency[17] = 12910976;
            this.nodeAdjacency[18] = 9044480;
            this.nodeAdjacency[19] = 9706496;
            this.nodeAdjacency[20] = 15216640;
            this.nodeAdjacency[21] = 13688832;
            this.nodeAdjacency[22] = 11763712;
            this.nodeAdjacency[23] = 8257536;
        }
        return this.findClosestNode(this.getX(), this.getY(), this.getZ());
    }
    
    public int findClosestNode(final double x, final double y, final double z) {
        float f = 10000.0f;
        int i = 0;
        final Node node = new Node(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        int i2 = 0;
        if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
            i2 = 12;
        }
        for (int i3 = i2; i3 < 24; ++i3) {
            if (this.nodes[i3] != null) {
                final float f2 = this.nodes[i3].distanceToSqr(node);
                if (f2 < f) {
                    f = f2;
                    i = i3;
                }
            }
        }
        return i;
    }
    
    public Path findPath(final int startIndex, final int finishIndex, final Node andThen) {
        for (int i = 0; i < 24; ++i) {
            final Node node = this.nodes[i];
            node.closed = false;
            node.f = 0.0f;
            node.g = 0.0f;
            node.h = 0.0f;
            node.cameFrom = null;
            node.heapIdx = -1;
        }
        final Node node2 = this.nodes[startIndex];
        Node node = this.nodes[finishIndex];
        node2.g = 0.0f;
        node2.h = node2.distanceTo(node);
        node2.f = node2.h;
        this.openSet.clear();
        this.openSet.insert(node2);
        Node node3 = node2;
        int i2 = 0;
        if (this.dragonFight == null || this.dragonFight.getCrystalsAlive() == 0) {
            i2 = 12;
        }
        while (!this.openSet.isEmpty()) {
            final Node node4 = this.openSet.pop();
            if (node4.equals(node)) {
                if (andThen != null) {
                    andThen.cameFrom = node;
                    node = andThen;
                }
                return this.reconstructPath(node2, node);
            }
            if (node4.distanceTo(node) < node3.distanceTo(node)) {
                node3 = node4;
            }
            node4.closed = true;
            int i3 = 0;
            for (int i4 = 0; i4 < 24; ++i4) {
                if (this.nodes[i4] == node4) {
                    i3 = i4;
                    break;
                }
            }
            for (int i3x = i2; i3x < 24; ++i3x) {
                if ((this.nodeAdjacency[i3] & 1 << i3x) > 0) {
                    final Node node5 = this.nodes[i3x];
                    if (!node5.closed) {
                        final float f = node4.g + node4.distanceTo(node5);
                        if (!node5.inOpenSet() || f < node5.g) {
                            node5.cameFrom = node4;
                            node5.g = f;
                            node5.h = node5.distanceTo(node);
                            if (node5.inOpenSet()) {
                                this.openSet.changeCost(node5, node5.g + node5.h);
                            }
                            else {
                                node5.f = node5.g + node5.h;
                                this.openSet.insert(node5);
                            }
                        }
                    }
                }
            }
        }
        if (node3 == node2) {
            return null;
        }
        EnderDragon.LOGGER.debug("Failed to find path from {} to {}", (Object)startIndex, finishIndex);
        if (andThen != null) {
            andThen.cameFrom = node3;
            node3 = andThen;
        }
        return this.reconstructPath(node2, node3);
    }
    
    private Path reconstructPath(final Node start, final Node finish) {
        final List<Node> list = (List<Node>)Lists.newArrayList();
        Node node = finish;
        list.add(0, finish);
        while (node.cameFrom != null) {
            node = node.cameFrom;
            list.add(0, node);
        }
        return new Path(list, new BlockPos(finish.x, finish.y, finish.z), true);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DragonPhase", this.phaseManager.getCurrentPhase().getPhase().getId());
        output.putInt("DragonDeathTime", this.dragonDeathTime);
        output.putInt("Bukkit.expToDrop", super.expToDrop);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getInt("DragonPhase").ifPresent(integer -> this.phaseManager.setPhase(EnderDragonPhase.getById(integer)));
        this.dragonDeathTime = input.getIntOr("DragonDeathTime", 0);
        super.expToDrop = input.getIntOr("Bukkit.expToDrop", 0);
    }
    
    @Override
    public void checkDespawn() {
    }
    
    public EnderDragonPart[] getSubEntities() {
        return this.subEntities;
    }
    
    @Override
    public boolean isPickable() {
        return false;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }
    
    @Override
    public float getSoundVolume() {
        return 5.0f;
    }
    
    public Vec3 getHeadLookVector(final float partialTick) {
        final DragonPhaseInstance currentPhase = this.phaseManager.getCurrentPhase();
        final EnderDragonPhase<? extends DragonPhaseInstance> phase = currentPhase.getPhase();
        Vec3 viewVector;
        if (phase == EnderDragonPhase.LANDING || phase == EnderDragonPhase.TAKEOFF) {
            final BlockPos heightmapPos = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, this.getPodium());
            final float max = Math.max((float)Math.sqrt(heightmapPos.distToCenterSqr(this.position())) / 4.0f, 1.0f);
            final float f = 6.0f / max;
            final float xRot = this.getXRot();
            final float f2 = 1.5f;
            this.setXRot(-f * 1.5f * 5.0f);
            viewVector = this.getViewVector(partialTick);
            this.setXRot(xRot);
        }
        else if (currentPhase.isSitting()) {
            final float xRot2 = this.getXRot();
            final float max = 1.5f;
            this.setXRot(-45.0f);
            viewVector = this.getViewVector(partialTick);
            this.setXRot(xRot2);
        }
        else {
            viewVector = this.getViewVector(partialTick);
        }
        return viewVector;
    }
    
    public void onCrystalDestroyed(final ServerLevel level, final EndCrystal crystal, final BlockPos pos, final DamageSource damageSource) {
        final Entity entity = damageSource.getEntity();
        Player player2;
        if (entity instanceof final Player player3) {
            final Player player = player2 = player3;
        }
        else {
            player2 = level.getNearestPlayer(EnderDragon.CRYSTAL_DESTROY_TARGETING, pos.getX(), pos.getY(), pos.getZ());
        }
        if (crystal == this.nearestCrystal) {
            this.hurt(level, this.head, this.damageSources().explosion(crystal, player2), 10.0f);
        }
        this.phaseManager.getCurrentPhase().onCrystalDestroyed(crystal, pos, damageSource, player2);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (EnderDragon.DATA_PHASE.equals(key) && this.level().isClientSide()) {
            this.phaseManager.setPhase(EnderDragonPhase.getById(this.getEntityData().get(EnderDragon.DATA_PHASE)));
        }
        super.onSyncedDataUpdated(key);
    }
    
    public EnderDragonPhaseManager getPhaseManager() {
        return this.phaseManager;
    }
    
    public EndDragonFight getDragonFight() {
        return this.dragonFight;
    }
    
    @Override
    public boolean addEffect(final MobEffectInstance effectInstance, final Entity entity) {
        return false;
    }
    
    @Override
    protected boolean canRide(final Entity entity) {
        return false;
    }
    
    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return false;
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        final EnderDragonPart[] subEntities = this.getSubEntities();
        for (int i = 0; i < subEntities.length; ++i) {
            subEntities[i].setId(i + packet.getId() + 1);
        }
    }
    
    @Override
    public boolean canAttack(final LivingEntity target) {
        return target.canBeSeenAsEnemy();
    }
    
    @Override
    protected float sanitizeScale(final float scale) {
        return 1.0f;
    }
    
    @Override
    public int getExpReward(final ServerLevel level, final Entity entity) {
        final boolean flag = level.getGameRules().get(GameRules.MOB_DROPS);
        int i = 500;
        if (this.dragonFight != null && !this.dragonFight.hasPreviouslyKilledDragon()) {
            i = 12000;
        }
        return flag ? i : 0;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        DATA_PHASE = SynchedEntityData.defineId(EnderDragon.class, EntityDataSerializers.INT);
        CRYSTAL_DESTROY_TARGETING = TargetingConditions.forCombat().range(64.0);
    }
}
