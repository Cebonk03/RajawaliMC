// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.entity.item.ItemEntity;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import java.util.Arrays;
import net.minecraft.world.level.block.BaseFireBlock;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.Location;
import org.bukkit.event.block.TNTPrimeEvent;
import net.minecraft.core.Position;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.tags.EntityTypeTags;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import io.papermc.paper.configuration.GlobalConfiguration;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import net.minecraft.world.phys.HitResult;
import java.util.HashMap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.util.Mth;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import java.util.Optional;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.patches.collisions.ExplosionBlockCache;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.entity.player.Player;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;

public class ServerExplosion implements Explosion
{
    private static final ExplosionDamageCalculator EXPLOSION_DAMAGE_CALCULATOR;
    private static final int MAX_DROPS_PER_COMBINED_STACK = 16;
    private static final float LARGE_EXPLOSION_RADIUS = 2.0f;
    private final boolean fire;
    private final BlockInteraction blockInteraction;
    private final ServerLevel level;
    private final Vec3 center;
    private final Entity source;
    private final float radius;
    private final DamageSource damageSource;
    private final ExplosionDamageCalculator damageCalculator;
    private final Map<Player, Vec3> hitPlayers;
    public boolean wasCanceled;
    public float yield;
    public boolean excludeSourceFromDamage;
    private static final double[] CACHED_RAYS;
    private static final int CHUNK_CACHE_SHIFT = 2;
    private static final int CHUNK_CACHE_MASK = 3;
    private static final int CHUNK_CACHE_WIDTH = 4;
    private static final int BLOCK_EXPLOSION_CACHE_SHIFT = 3;
    private static final int BLOCK_EXPLOSION_CACHE_MASK = 7;
    private static final int BLOCK_EXPLOSION_CACHE_WIDTH = 8;
    private static final Float ZERO_RESISTANCE;
    private Long2ObjectOpenHashMap<ExplosionBlockCache> blockCache;
    private long[] chunkPosCache;
    private LevelChunk[] chunkCache;
    private ExplosionBlockCache[] directMappedBlockCache;
    private BlockPos.MutableBlockPos mutablePos;
    
    private ExplosionBlockCache getOrCacheExplosionBlock(final int x, final int y, final int z, final long key, final boolean calculateResistance) {
        ExplosionBlockCache ret = this.blockCache.get(key);
        if (ret != null) {
            return ret;
        }
        final BlockPos pos = new BlockPos(x, y, z);
        if (!this.level.isInWorldBounds(pos)) {
            ret = new ExplosionBlockCache(key, pos, null, null, 0.0f, true);
        }
        else {
            final long chunkKey = CoordinateUtils.getChunkKey(x >> 4, z >> 4);
            final int chunkCacheKey = (x >> 4 & 0x3) | (z >> 4 << 2 & 0xC);
            LevelChunk chunk;
            if (this.chunkPosCache[chunkCacheKey] == chunkKey) {
                chunk = this.chunkCache[chunkCacheKey];
            }
            else {
                this.chunkPosCache[chunkCacheKey] = chunkKey;
                chunk = (this.chunkCache[chunkCacheKey] = this.level.getChunk(x >> 4, z >> 4));
            }
            final BlockState blockState = chunk.moonrise$getBlock(x, y, z);
            final FluidState fluidState = blockState.getFluidState();
            final Optional<Float> resistance = calculateResistance ? this.damageCalculator.getBlockExplosionResistance(this, this.level, pos, blockState, fluidState) : Optional.empty();
            ret = new ExplosionBlockCache(key, pos, blockState, fluidState, (resistance.orElse(ServerExplosion.ZERO_RESISTANCE) + 0.3f) * 0.3f, false);
        }
        this.blockCache.put(key, ret);
        return ret;
    }
    
    private boolean clipsAnything(final Vec3 from, final Vec3 to, final CollisionUtil.LazyEntityCollisionContext context, final ExplosionBlockCache[] blockCache, final BlockPos.MutableBlockPos currPos) {
        final double adjX = 1.0E-7 * (from.x - to.x);
        final double adjY = 1.0E-7 * (from.y - to.y);
        final double adjZ = 1.0E-7 * (from.z - to.z);
        if (adjX == 0.0 && adjY == 0.0 && adjZ == 0.0) {
            return false;
        }
        final double toXAdj = to.x - adjX;
        final double toYAdj = to.y - adjY;
        final double toZAdj = to.z - adjZ;
        final double fromXAdj = from.x + adjX;
        final double fromYAdj = from.y + adjY;
        final double fromZAdj = from.z + adjZ;
        int currX = Mth.floor(fromXAdj);
        int currY = Mth.floor(fromYAdj);
        int currZ = Mth.floor(fromZAdj);
        final double diffX = toXAdj - fromXAdj;
        final double diffY = toYAdj - fromYAdj;
        final double diffZ = toZAdj - fromZAdj;
        final double dxDouble = Math.signum(diffX);
        final double dyDouble = Math.signum(diffY);
        final double dzDouble = Math.signum(diffZ);
        final int dx = (int)dxDouble;
        final int dy = (int)dyDouble;
        final int dz = (int)dzDouble;
        final double normalizedDiffX = (diffX == 0.0) ? Double.MAX_VALUE : (dxDouble / diffX);
        final double normalizedDiffY = (diffY == 0.0) ? Double.MAX_VALUE : (dyDouble / diffY);
        final double normalizedDiffZ = (diffZ == 0.0) ? Double.MAX_VALUE : (dzDouble / diffZ);
        double normalizedCurrX = normalizedDiffX * ((diffX > 0.0) ? (1.0 - Mth.frac(fromXAdj)) : Mth.frac(fromXAdj));
        double normalizedCurrY = normalizedDiffY * ((diffY > 0.0) ? (1.0 - Mth.frac(fromYAdj)) : Mth.frac(fromYAdj));
        double normalizedCurrZ = normalizedDiffZ * ((diffZ > 0.0) ? (1.0 - Mth.frac(fromZAdj)) : Mth.frac(fromZAdj));
        while (true) {
            currPos.set(currX, currY, currZ);
            final long key = BlockPos.asLong(currX, currY, currZ);
            final int cacheKey = (currX & 0x7) | (currY & 0x7) << 3 | (currZ & 0x7) << 6;
            ExplosionBlockCache cachedBlock = blockCache[cacheKey];
            if (cachedBlock == null || cachedBlock.key != key) {
                cachedBlock = (blockCache[cacheKey] = this.getOrCacheExplosionBlock(currX, currY, currZ, key, false));
            }
            final BlockState blockState = cachedBlock.blockState;
            if (blockState != null && !blockState.moonrise$emptyContextCollisionShape()) {
                VoxelShape collision = cachedBlock.cachedCollisionShape;
                if (collision == null) {
                    collision = blockState.moonrise$getConstantContextCollisionShape();
                    if (collision == null) {
                        collision = blockState.getCollisionShape(this.level, currPos, context);
                        if (!context.isDelegated()) {
                            cachedBlock.cachedCollisionShape = collision;
                        }
                    }
                    else {
                        cachedBlock.cachedCollisionShape = collision;
                    }
                }
                if (!collision.isEmpty() && collision.clip(from, to, currPos) != null) {
                    return true;
                }
            }
            if (normalizedCurrX > 1.0 && normalizedCurrY > 1.0 && normalizedCurrZ > 1.0) {
                return false;
            }
            if (normalizedCurrX < normalizedCurrY) {
                if (normalizedCurrX < normalizedCurrZ) {
                    currX += dx;
                    normalizedCurrX += normalizedDiffX;
                }
                else {
                    currZ += dz;
                    normalizedCurrZ += normalizedDiffZ;
                }
            }
            else if (normalizedCurrY < normalizedCurrZ) {
                currY += dy;
                normalizedCurrY += normalizedDiffY;
            }
            else {
                currZ += dz;
                normalizedCurrZ += normalizedDiffZ;
            }
        }
    }
    
    private float getSeenFraction(final Vec3 source, final Entity target, final ExplosionBlockCache[] blockCache, final BlockPos.MutableBlockPos blockPos) {
        final AABB boundingBox = target.getBoundingBox();
        final double diffX = boundingBox.maxX - boundingBox.minX;
        final double diffY = boundingBox.maxY - boundingBox.minY;
        final double diffZ = boundingBox.maxZ - boundingBox.minZ;
        final double incX = 1.0 / (diffX * 2.0 + 1.0);
        final double incY = 1.0 / (diffY * 2.0 + 1.0);
        final double incZ = 1.0 / (diffZ * 2.0 + 1.0);
        if (incX < 0.0 || incY < 0.0 || incZ < 0.0) {
            return 0.0f;
        }
        final double offX = (1.0 - Math.floor(1.0 / incX) * incX) * 0.5 + boundingBox.minX;
        final double offY = boundingBox.minY;
        final double offZ = (1.0 - Math.floor(1.0 / incZ) * incZ) * 0.5 + boundingBox.minZ;
        final CollisionUtil.LazyEntityCollisionContext context = new CollisionUtil.LazyEntityCollisionContext(target);
        int totalRays = 0;
        int missedRays = 0;
        for (double dx = 0.0; dx <= 1.0; dx += incX) {
            final double fromX = Math.fma(dx, diffX, offX);
            for (double dy = 0.0; dy <= 1.0; dy += incY) {
                final double fromY = Math.fma(dy, diffY, offY);
                for (double dz = 0.0; dz <= 1.0; dz += incZ) {
                    ++totalRays;
                    final Vec3 from = new Vec3(fromX, fromY, Math.fma(dz, diffZ, offZ));
                    if (!this.clipsAnything(from, source, context, blockCache, blockPos)) {
                        ++missedRays;
                    }
                }
            }
        }
        return missedRays / (float)totalRays;
    }
    
    public ServerExplosion(final ServerLevel level, final Entity source, final DamageSource damageSource, final ExplosionDamageCalculator damageCalculator, final Vec3 center, final float radius, final boolean fire, final BlockInteraction blockInteraction) {
        this.hitPlayers = new HashMap<Player, Vec3>();
        this.wasCanceled = false;
        this.excludeSourceFromDamage = true;
        this.blockCache = null;
        this.chunkPosCache = null;
        this.chunkCache = null;
        this.level = level;
        this.source = source;
        this.radius = radius;
        this.center = center;
        this.fire = fire;
        this.blockInteraction = blockInteraction;
        this.damageSource = ((damageSource == null) ? level.damageSources().explosion(this) : damageSource);
        this.damageCalculator = ((damageCalculator == null) ? this.makeDamageCalculator(source) : damageCalculator);
        this.yield = ((this.blockInteraction == BlockInteraction.DESTROY_WITH_DECAY) ? (1.0f / this.radius) : 1.0f);
        this.yield = (Double.isFinite(this.yield) ? this.yield : 0.0f);
    }
    
    private ExplosionDamageCalculator makeDamageCalculator(final Entity entity) {
        return (entity == null) ? ServerExplosion.EXPLOSION_DAMAGE_CALCULATOR : new EntityBasedExplosionDamageCalculator(entity);
    }
    
    public static float getSeenPercent(final Vec3 explosionVector, final Entity entity) {
        final AABB boundingBox = entity.getBoundingBox();
        final double d = 1.0 / ((boundingBox.maxX - boundingBox.minX) * 2.0 + 1.0);
        final double d2 = 1.0 / ((boundingBox.maxY - boundingBox.minY) * 2.0 + 1.0);
        final double d3 = 1.0 / ((boundingBox.maxZ - boundingBox.minZ) * 2.0 + 1.0);
        final double d4 = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        final double d5 = (1.0 - Math.floor(1.0 / d3) * d3) / 2.0;
        if (d >= 0.0 && d2 >= 0.0 && d3 >= 0.0) {
            int i = 0;
            int i2 = 0;
            for (double d6 = 0.0; d6 <= 1.0; d6 += d) {
                for (double d7 = 0.0; d7 <= 1.0; d7 += d2) {
                    for (double d8 = 0.0; d8 <= 1.0; d8 += d3) {
                        final double d9 = Mth.lerp(d6, boundingBox.minX, boundingBox.maxX);
                        final double d10 = Mth.lerp(d7, boundingBox.minY, boundingBox.maxY);
                        final double d11 = Mth.lerp(d8, boundingBox.minZ, boundingBox.maxZ);
                        final Vec3 vec3 = new Vec3(d9 + d4, d10, d11 + d5);
                        if (entity.level().clip(new ClipContext(vec3, explosionVector, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() == HitResult.Type.MISS) {
                            ++i;
                        }
                        ++i2;
                    }
                }
            }
            return i / (float)i2;
        }
        return 0.0f;
    }
    
    @Override
    public float radius() {
        return this.radius;
    }
    
    @Override
    public Vec3 center() {
        return this.center;
    }
    
    private List<BlockPos> calculateExplodedPositions() {
        final ObjectArrayList<BlockPos> ret = new ObjectArrayList<BlockPos>();
        final Vec3 center = this.center;
        final ExplosionBlockCache[] blockCache = this.directMappedBlockCache;
        final int blockX = Mth.floor(center.x);
        final int blockY = Mth.floor(center.y);
        final int blockZ = Mth.floor(center.z);
        final long key = BlockPos.asLong(blockX, blockY, blockZ);
        final ExplosionBlockCache initialCache = this.getOrCacheExplosionBlock(blockX, blockY, blockZ, key, true);
        int ray = 0;
        final int len = ServerExplosion.CACHED_RAYS.length;
        while (ray < len) {
            ExplosionBlockCache cachedBlock = initialCache;
            double currX = center.x;
            double currY = center.y;
            double currZ = center.z;
            final double incX = ServerExplosion.CACHED_RAYS[ray];
            final double incY = ServerExplosion.CACHED_RAYS[ray + 1];
            final double incZ = ServerExplosion.CACHED_RAYS[ray + 2];
            ray += 3;
            float power = this.radius * (0.7f + this.level.random.nextFloat() * 0.6f);
            do {
                final int blockX2 = Mth.floor(currX);
                final int blockY2 = Mth.floor(currY);
                final int blockZ2 = Mth.floor(currZ);
                final long key2 = BlockPos.asLong(blockX2, blockY2, blockZ2);
                if (cachedBlock.key != key2) {
                    final int cacheKey = (blockX2 & 0x7) | (blockY2 & 0x7) << 3 | (blockZ2 & 0x7) << 6;
                    cachedBlock = blockCache[cacheKey];
                    if (cachedBlock == null || cachedBlock.key != key2) {
                        cachedBlock = (blockCache[cacheKey] = this.getOrCacheExplosionBlock(blockX2, blockY2, blockZ2, key2, true));
                    }
                }
                if (cachedBlock.outOfWorld) {
                    break;
                }
                final BlockState iblockdata = cachedBlock.blockState;
                power -= cachedBlock.resistance;
                if (power > 0.0f && cachedBlock.shouldExplode == null) {
                    final boolean shouldExplode = iblockdata.isDestroyable() && this.damageCalculator.shouldBlockExplode(this, this.level, cachedBlock.immutablePos, cachedBlock.blockState, power);
                    cachedBlock.shouldExplode = (shouldExplode ? Boolean.TRUE : Boolean.FALSE);
                    if (shouldExplode && (this.fire || !cachedBlock.blockState.isAir())) {
                        ret.add(cachedBlock.immutablePos);
                        if (!GlobalConfiguration.get().unsupportedSettings.allowHeadlessPistons && iblockdata.getBlock() == Blocks.MOVING_PISTON) {
                            final BlockEntity extension = this.level.getBlockEntity(cachedBlock.immutablePos);
                            if (extension instanceof final PistonMovingBlockEntity blockEntity) {
                                if (blockEntity.isSourcePiston()) {
                                    final Direction direction = iblockdata.getValue(DirectionalBlock.FACING);
                                    ret.add(cachedBlock.immutablePos.relative(direction.getOpposite()));
                                }
                            }
                        }
                    }
                }
                power -= 0.22500001f;
                currX += incX;
                currY += incY;
                currZ += incZ;
            } while (power > 0.0f);
        }
        return ret;
    }
    
    private void hurtEntities() {
        if (this.radius >= 1.0E-5f) {
            final float f = this.radius * 2.0f;
            final int floor = Mth.floor(this.center.x - f - 1.0);
            final int floor2 = Mth.floor(this.center.x + f + 1.0);
            final int floor3 = Mth.floor(this.center.y - f - 1.0);
            final int floor4 = Mth.floor(this.center.y + f + 1.0);
            final int floor5 = Mth.floor(this.center.z - f - 1.0);
            final int floor6 = Mth.floor(this.center.z + f + 1.0);
            final boolean isWindChargeDamageSource = UniverseConfig.windChargesIgnoreExplosionKnockbackResistanceAttribute && this.damageSource.getDirectEntity() != null && this.damageSource.getDirectEntity() instanceof AbstractWindCharge;
            Entity entity = null;
            final List<Entity> list = this.level.getEntities(this.excludeSourceFromDamage ? this.source : null, new AABB(floor, floor3, floor5, floor2, floor4, floor6), entity -> entity.isAlive() && !entity.isSpectator());
            final Iterator<Entity> iterator = list.iterator();
            while (iterator.hasNext()) {
                entity = iterator.next();
                if (!entity.ignoreExplosion(this)) {
                    final double d = Math.sqrt(entity.distanceToSqr(this.center)) / f;
                    if (d > 1.0) {
                        continue;
                    }
                    final Vec3 vec3 = (entity instanceof PrimedTnt) ? entity.position() : entity.getEyePosition();
                    final Vec3 vec4 = vec3.subtract(this.center).normalize();
                    final boolean shouldDamageEntity = this.damageCalculator.shouldDamageEntity(this, entity);
                    final float knockbackMultiplier = this.damageCalculator.getKnockbackMultiplier(entity);
                    final float f2 = (!shouldDamageEntity && knockbackMultiplier == 0.0f) ? 0.0f : this.getBlockDensity(this.center, entity);
                    if (shouldDamageEntity) {
                        if (entity instanceof EnderDragonPart) {
                            continue;
                        }
                        entity.lastDamageCancelled = false;
                        if (entity instanceof final EnderDragon enderDragon) {
                            for (final EnderDragonPart dragonPart : enderDragon.getSubEntities()) {
                                if (list.contains(dragonPart)) {
                                    dragonPart.hurtServer(this.level, this.damageSource, this.damageCalculator.getEntityDamageAmount(this, dragonPart, f2));
                                }
                            }
                        }
                        else {
                            entity.hurtServer(this.level, this.damageSource, this.damageCalculator.getEntityDamageAmount(this, entity, f2));
                        }
                        if (entity.lastDamageCancelled) {
                            continue;
                        }
                    }
                    double attributeValue;
                    if (entity instanceof final LivingEntity livingEntity) {
                        attributeValue = livingEntity.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
                    }
                    else {
                        attributeValue = 0.0;
                    }
                    final double d2 = attributeValue;
                    final double d3 = (entity instanceof Player && this.level.paperConfig().environment.disableExplosionKnockback) ? 0.0 : ((1.0 - d) * f2 * knockbackMultiplier * (1.0 - d2));
                    Vec3 vec5 = vec4.scale(d3);
                    if (entity instanceof LivingEntity) {
                        final EntityKnockbackEvent event = CraftEventFactory.callEntityKnockbackEvent((CraftLivingEntity)entity.getBukkitEntity(), this.source, (this.damageSource.getEntity() != null) ? this.damageSource.getEntity() : this.source, EntityKnockbackEvent.Cause.EXPLOSION, d3, vec5);
                        vec5 = (event.isCancelled() ? Vec3.ZERO : CraftVector.toVec3(event.getKnockback()));
                    }
                    entity.push(vec5);
                    if (entity.getType().is(EntityTypeTags.REDIRECTABLE_PROJECTILE) && entity instanceof Projectile) {
                        final Projectile projectile = (Projectile)entity;
                        projectile.setOwner(this.damageSource.getEntity());
                    }
                    else if (entity instanceof final Player player) {
                        if (!player.isSpectator() && (!player.isCreative() || !player.getAbilities().flying) && !this.level.paperConfig().environment.disableExplosionKnockback) {
                            this.hitPlayers.put(player, vec5);
                        }
                    }
                    entity.onExplosionHit(this.source);
                }
            }
        }
    }
    
    private void interactWithBlocks(final List<BlockPos> blocks) {
        final List<StackCollector> list = new ArrayList<StackCollector>();
        Util.shuffle(blocks, this.level.random);
        final Location location = CraftLocation.toBukkit(this.center, this.level);
        final List<Block> blockList = new ObjectArrayList<Block>();
        for (int i1 = blocks.size() - 1; i1 >= 0; --i1) {
            final Block bblock = CraftBlock.at(this.level, blocks.get(i1));
            if (!bblock.getType().isAir()) {
                blockList.add(bblock);
            }
        }
        List<Block> bukkitBlocks;
        if (this.source != null) {
            final EntityExplodeEvent event = CraftEventFactory.callEntityExplodeEvent(this.source, blockList, this.yield, this.getBlockInteraction());
            this.wasCanceled = event.isCancelled();
            bukkitBlocks = event.blockList();
            this.yield = event.getYield();
        }
        else {
            final Block block = location.getBlock();
            final org.bukkit.block.BlockState blockState = (this.damageSource.causingBlockSnapshot() != null) ? this.damageSource.causingBlockSnapshot() : block.getState();
            final BlockExplodeEvent event2 = CraftEventFactory.callBlockExplodeEvent(block, blockState, blockList, this.yield, this.getBlockInteraction());
            this.wasCanceled = event2.isCancelled();
            bukkitBlocks = event2.blockList();
            this.yield = event2.getYield();
        }
        blocks.clear();
        for (final Block bblock2 : bukkitBlocks) {
            blocks.add(((CraftBlock)bblock2).getPosition());
        }
        if (this.wasCanceled) {
            return;
        }
        for (final BlockPos blockPos : blocks) {
            final BlockState state = this.level.getBlockState(blockPos);
            final net.minecraft.world.level.block.Block block2 = state.getBlock();
            if (this.level.getGameRules().get(GameRules.TNT_EXPLODES) && block2 instanceof TntBlock) {
                final Entity sourceEntity = (this.source == null) ? null : this.source;
                final BlockPos sourceBlock = (sourceEntity == null) ? BlockPos.containing(this.center) : null;
                if (!CraftEventFactory.callTNTPrimeEvent(this.level, blockPos, TNTPrimeEvent.PrimeCause.EXPLOSION, sourceEntity, sourceBlock)) {
                    this.level.sendBlockUpdated(blockPos, Blocks.AIR.defaultBlockState(), state, 3);
                    continue;
                }
            }
            this.level.getBlockState(blockPos).onExplosionHit(this.level, blockPos, this, (itemStack, blockPos1) -> addOrAppendStack(list, itemStack, blockPos1));
        }
        for (final StackCollector stackCollector : list) {
            net.minecraft.world.level.block.Block.popResource(this.level, stackCollector.pos, stackCollector.stack);
        }
    }
    
    private void createFire(final List<BlockPos> blocks) {
        for (final BlockPos blockPos : blocks) {
            if (this.level.random.nextInt(3) == 0 && this.level.getBlockState(blockPos).isAir() && this.level.getBlockState(blockPos.below()).isSolidRender() && !CraftEventFactory.callBlockIgniteEvent(this.level, blockPos, this).isCancelled()) {
                this.level.setBlockAndUpdate(blockPos, BaseFireBlock.getState(this.level, blockPos));
            }
        }
    }
    
    public int explode() {
        this.blockCache = new Long2ObjectOpenHashMap<ExplosionBlockCache>();
        Arrays.fill(this.chunkPosCache = new long[16], ChunkPos.INVALID_CHUNK_POS);
        this.chunkCache = new LevelChunk[16];
        this.directMappedBlockCache = new ExplosionBlockCache[512];
        this.mutablePos = new BlockPos.MutableBlockPos();
        this.level.gameEvent(this.source, GameEvent.EXPLODE, this.center);
        final List<BlockPos> list = this.calculateExplodedPositions();
        this.hurtEntities();
        if (this.interactsWithBlocks()) {
            this.interactWithBlocks(list);
        }
        if (this.fire) {
            this.createFire(list);
        }
        this.blockCache = null;
        this.chunkPosCache = null;
        this.chunkCache = null;
        this.directMappedBlockCache = null;
        this.mutablePos = null;
        return list.size();
    }
    
    private static void addOrAppendStack(final List<StackCollector> stackCollectors, final ItemStack stack, final BlockPos pos) {
        for (final StackCollector stackCollector : stackCollectors) {
            stackCollector.tryMerge(stack);
            if (stack.isEmpty()) {
                return;
            }
        }
        stackCollectors.add(new StackCollector(pos, stack));
    }
    
    private boolean interactsWithBlocks() {
        return this.blockInteraction != BlockInteraction.KEEP;
    }
    
    public Map<Player, Vec3> getHitPlayers() {
        return this.hitPlayers;
    }
    
    @Override
    public ServerLevel level() {
        return this.level;
    }
    
    @Override
    public LivingEntity getIndirectSourceEntity() {
        return Explosion.getIndirectSourceEntity(this.source);
    }
    
    @Override
    public Entity getDirectSourceEntity() {
        return this.source;
    }
    
    public DamageSource getDamageSource() {
        return this.damageSource;
    }
    
    @Override
    public BlockInteraction getBlockInteraction() {
        return this.blockInteraction;
    }
    
    @Override
    public boolean canTriggerBlocks() {
        return this.blockInteraction == BlockInteraction.TRIGGER_BLOCK && (this.source == null || this.source.getType() != EntityType.BREEZE_WIND_CHARGE || this.level.getGameRules().get(GameRules.MOB_GRIEFING));
    }
    
    @Override
    public boolean shouldAffectBlocklikeEntities() {
        final boolean flag = this.level.getGameRules().get(GameRules.MOB_GRIEFING);
        final boolean flag2 = this.source == null || (this.source.getType() != EntityType.BREEZE_WIND_CHARGE && this.source.getType() != EntityType.WIND_CHARGE);
        return flag ? flag2 : (this.blockInteraction.shouldAffectBlocklikeEntities() && flag2);
    }
    
    public boolean isSmall() {
        return this.radius < 2.0f || !this.interactsWithBlocks();
    }
    
    private float getBlockDensity(final Vec3 vec3d, final Entity entity) {
        if (!this.level.paperConfig().environment.optimizeExplosions) {
            return this.getSeenFraction(vec3d, entity, this.directMappedBlockCache, this.mutablePos);
        }
        final CacheKey key = new CacheKey(this, entity.getBoundingBox());
        Float blockDensity = this.level.explosionDensityCache.get(key);
        if (blockDensity == null) {
            blockDensity = this.getSeenFraction(vec3d, entity, this.directMappedBlockCache, this.mutablePos);
            this.level.explosionDensityCache.put(key, blockDensity);
        }
        return blockDensity;
    }
    
    static {
        EXPLOSION_DAMAGE_CALCULATOR = new ExplosionDamageCalculator();
        final DoubleArrayList rayCoords = new DoubleArrayList();
        for (int x = 0; x <= 15; ++x) {
            for (int y = 0; y <= 15; ++y) {
                for (int z = 0; z <= 15; ++z) {
                    if (x == 0 || x == 15 || y == 0 || y == 15 || z == 0 || z == 15) {
                        final double xDir = x / 15.0f * 2.0f - 1.0f;
                        final double yDir = y / 15.0f * 2.0f - 1.0f;
                        final double zDir = z / 15.0f * 2.0f - 1.0f;
                        final double mag = Math.sqrt(xDir * xDir + yDir * yDir + zDir * zDir);
                        rayCoords.add(xDir / mag * 0.30000001192092896);
                        rayCoords.add(yDir / mag * 0.30000001192092896);
                        rayCoords.add(zDir / mag * 0.30000001192092896);
                    }
                }
            }
        }
        CACHED_RAYS = rayCoords.toDoubleArray();
        ZERO_RESISTANCE = -0.3f;
    }
    
    static class StackCollector
    {
        final BlockPos pos;
        ItemStack stack;
        
        StackCollector(final BlockPos pos, final ItemStack stack) {
            this.pos = pos;
            this.stack = stack;
        }
        
        public void tryMerge(final ItemStack stack) {
            if (ItemEntity.areMergable(this.stack, stack)) {
                this.stack = ItemEntity.merge(this.stack, stack, 16);
            }
        }
    }
    
    static class CacheKey
    {
        private final Level world;
        private final double posX;
        private final double posY;
        private final double posZ;
        private final double minX;
        private final double minY;
        private final double minZ;
        private final double maxX;
        private final double maxY;
        private final double maxZ;
        
        public CacheKey(final Explosion explosion, final AABB aabb) {
            this.world = explosion.level();
            this.posX = explosion.center().x;
            this.posY = explosion.center().y;
            this.posZ = explosion.center().z;
            this.minX = aabb.minX;
            this.minY = aabb.minY;
            this.minZ = aabb.minZ;
            this.maxX = aabb.maxX;
            this.maxY = aabb.maxY;
            this.maxZ = aabb.maxZ;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || this.getClass() != o.getClass()) {
                return false;
            }
            final CacheKey cacheKey = (CacheKey)o;
            return Double.compare(cacheKey.posX, this.posX) == 0 && Double.compare(cacheKey.posY, this.posY) == 0 && Double.compare(cacheKey.posZ, this.posZ) == 0 && Double.compare(cacheKey.minX, this.minX) == 0 && Double.compare(cacheKey.minY, this.minY) == 0 && Double.compare(cacheKey.minZ, this.minZ) == 0 && Double.compare(cacheKey.maxX, this.maxX) == 0 && Double.compare(cacheKey.maxY, this.maxY) == 0 && Double.compare(cacheKey.maxZ, this.maxZ) == 0 && this.world.equals(cacheKey.world);
        }
        
        @Override
        public int hashCode() {
            int result = this.world.hashCode();
            long temp = Double.doubleToLongBits(this.posX);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.posY);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.posZ);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.minX);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.minY);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.minZ);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.maxX);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.maxY);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            temp = Double.doubleToLongBits(this.maxZ);
            result = 31 * result + (int)(temp ^ temp >>> 32);
            return result;
        }
    }
}
