// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.levelgen.RandomSupport;
import ca.spottedleaf.moonrise.common.util.ThreadUnsafeRandom;
import net.minecraft.network.syncher.EntityDataSerializers;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Contract;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.util.Util;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.material.PushReaction;
import java.util.stream.Stream;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import io.papermc.paper.event.player.PlayerUntrackEntityEvent;
import net.minecraft.network.chat.HoverEvent;
import com.google.common.collect.UnmodifiableIterator;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.util.BlockUtil;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.bukkit.event.entity.EntityUnleashEvent;
import net.minecraft.server.level.TicketType;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import org.bukkit.event.entity.EntityTeleportEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityPortalExitEvent;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.block.EndGateway;
import com.destroystokyo.paper.event.entity.EntityTeleportEndGatewayEvent;
import org.bukkit.craftbukkit.block.CraftEndGateway;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.EndGatewayBlock;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.tags.DamageTypeTags;
import java.util.Locale;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent;
import org.bukkit.plugin.PluginManager;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.entity.Hanging;
import org.bukkit.event.entity.EntityCombustByEntityEvent;
import org.bukkit.event.entity.EntityAirChangeEvent;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import java.util.function.BiConsumer;
import net.minecraft.world.level.block.HoneyBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.block.Portal;
import java.util.stream.Collector;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import com.google.common.collect.Lists;
import org.bukkit.event.entity.EntityMountEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import org.bukkit.event.entity.PlayerLeashEntityEvent;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.entity.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import java.util.function.Function;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.advancements.CriteriaTriggers;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.util.Vector;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.util.debug.DebugEntityBlockIntersection;
import net.minecraft.ReportedException;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.border.WorldBorder;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import it.unimi.dsi.fastutil.floats.FloatSet;
import java.util.Collection;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.Arrays;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.event.vehicle.VehicleBlockCollisionEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Vehicle;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityCombustByBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.World;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.core.Position;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityPoseChangeEvent;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import java.util.ArrayList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.scores.Team;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import io.papermc.paper.configuration.type.number.IntOr;
import io.papermc.paper.entity.activation.ActivationRange;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import com.universeprojects.util.collection.sets.SizeLimitedObjectOpenHashSet;
import net.minecraft.util.Mth;
import java.util.HashSet;
import it.unimi.dsi.fastutil.objects.Object2DoubleArrayMap;
import java.util.Iterator;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import com.universeprojects.util.collection.sets.FloatArraySet;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.commands.CommandSource;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.server.level.ChunkMap;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.server.level.FullChunkStatus;
import io.papermc.paper.entity.activation.ActivationType;
import org.bukkit.projectiles.ProjectileSource;
import net.minecraft.world.item.component.CustomData;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.world.level.block.state.BlockState;
import net.kyori.adventure.util.TriState;
import java.util.UUID;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.network.chat.Component;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Set;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.tags.TagKey;
import it.unimi.dsi.fastutil.objects.Object2DoubleMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.phys.AABB;
import java.util.List;
import com.mojang.serialization.Codec;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.util.RandomSource;
import ca.spottedleaf.moonrise.patches.entity_tracker.EntityTrackerEntity;
import ca.spottedleaf.moonrise.patches.chunk_system.entity.ChunkSystemEntity;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.Nameable;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.network.syncher.SyncedDataHolder;

public abstract class Entity implements SyncedDataHolder, DebugValueSource, Nameable, ItemOwner, SlotProvider, EntityAccess, ScoreHolder, DataComponentGetter, ChunkSystemEntity, EntityTrackerEntity
{
    private static final int CURRENT_LEVEL = 2;
    public static RandomSource SHARED_RANDOM;
    public CreatureSpawnEvent.SpawnReason spawnReason;
    private volatile CraftEntity bukkitEntity;
    private static final Logger LOGGER;
    public static final String TAG_ID = "id";
    public static final String TAG_UUID = "UUID";
    public static final String TAG_PASSENGERS = "Passengers";
    public static final String TAG_DATA = "data";
    public static final String TAG_POS = "Pos";
    public static final String TAG_MOTION = "Motion";
    public static final String TAG_ROTATION = "Rotation";
    public static final String TAG_PORTAL_COOLDOWN = "PortalCooldown";
    public static final String TAG_NO_GRAVITY = "NoGravity";
    public static final String TAG_AIR = "Air";
    public static final String TAG_ON_GROUND = "OnGround";
    public static final String TAG_FALL_DISTANCE = "fall_distance";
    public static final String TAG_FIRE = "Fire";
    public static final String TAG_SILENT = "Silent";
    public static final String TAG_GLOWING = "Glowing";
    public static final String TAG_INVULNERABLE = "Invulnerable";
    public static final String TAG_CUSTOM_NAME = "CustomName";
    private static final AtomicInteger ENTITY_COUNTER;
    public static final int CONTENTS_SLOT_INDEX = 0;
    public static final int BOARDING_COOLDOWN = 60;
    public static final int TOTAL_AIR_SUPPLY = 300;
    public static final int MAX_ENTITY_TAG_COUNT = 1024;
    private static final Codec<List<String>> TAG_LIST_CODEC;
    public static final float DELTA_AFFECTED_BY_BLOCKS_BELOW_0_2 = 0.2f;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_0_5 = 0.500001;
    public static final double DELTA_AFFECTED_BY_BLOCKS_BELOW_1_0 = 0.999999;
    public static final int BASE_TICKS_REQUIRED_TO_FREEZE = 140;
    public static final int FREEZE_HURT_FREQUENCY = 40;
    public static final int BASE_SAFE_FALL_DISTANCE = 3;
    private static final AABB INITIAL_AABB;
    private static final double WATER_FLOW_SCALE = 0.014;
    private static final double LAVA_FAST_FLOW_SCALE = 0.007;
    private static final double LAVA_SLOW_FLOW_SCALE = 0.0023333333333333335;
    private static final int MAX_BLOCK_ITERATIONS_ALONG_TRAVEL_PER_TICK = 16;
    private static final double MAX_MOVEMENT_RESETTING_TRACE_DISTANCE = 8.0;
    private static double viewScale;
    public int ticksToSkip;
    private final EntityType<?> type;
    private boolean requiresPrecisePosition;
    private int id;
    public boolean blocksBuilding;
    public ImmutableList<Entity> passengers;
    protected int boardingCooldown;
    private Entity vehicle;
    public Level level;
    public double xo;
    public double yo;
    public double zo;
    private Vec3 position;
    public BlockPos blockPosition;
    private ChunkPos chunkPosition;
    private Vec3 deltaMovement;
    private float yRot;
    private float xRot;
    public float yRotO;
    public float xRotO;
    private AABB bb;
    public boolean onGround;
    public boolean horizontalCollision;
    public boolean verticalCollision;
    public boolean verticalCollisionBelow;
    public boolean minorHorizontalCollision;
    public boolean hurtMarked;
    protected Vec3 stuckSpeedMultiplier;
    private RemovalReason removalReason;
    public static final float DEFAULT_BB_WIDTH = 0.6f;
    public static final float DEFAULT_BB_HEIGHT = 1.8f;
    public float moveDist;
    public float flyDist;
    public double fallDistance;
    private float nextStep;
    public double xOld;
    public double yOld;
    public double zOld;
    public boolean noPhysics;
    public final RandomSource random;
    public int tickCount;
    private int remainingFireTicks;
    public boolean wasTouchingWater;
    protected Object2DoubleMap<TagKey<Fluid>> fluidHeight;
    protected boolean wasEyeInWater;
    private final Set<TagKey<Fluid>> fluidOnEyes;
    public int invulnerableTime;
    protected boolean firstTick;
    protected final SynchedEntityData entityData;
    public static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID;
    protected static final int FLAG_ONFIRE = 0;
    private static final int FLAG_SHIFT_KEY_DOWN = 1;
    private static final int FLAG_SPRINTING = 3;
    private static final int FLAG_SWIMMING = 4;
    public static final int FLAG_INVISIBLE = 5;
    protected static final int FLAG_GLOWING = 6;
    protected static final int FLAG_FALL_FLYING = 7;
    public static final EntityDataAccessor<Integer> DATA_AIR_SUPPLY_ID;
    public static final EntityDataAccessor<Optional<Component>> DATA_CUSTOM_NAME;
    public static final EntityDataAccessor<Boolean> DATA_CUSTOM_NAME_VISIBLE;
    public static final EntityDataAccessor<Boolean> DATA_SILENT;
    public static final EntityDataAccessor<Boolean> DATA_NO_GRAVITY;
    public static final EntityDataAccessor<Pose> DATA_POSE;
    public static final EntityDataAccessor<Integer> DATA_TICKS_FROZEN;
    private EntityInLevelCallback levelCallback;
    public boolean needsSync;
    public PortalProcessor portalProcess;
    public int portalCooldown;
    private boolean invulnerable;
    protected UUID uuid;
    protected String stringUUID;
    private boolean hasGlowingTag;
    private final Set<String> tags;
    private final double[] pistonDeltas;
    private long pistonDeltasGameTime;
    private EntityDimensions dimensions;
    private float eyeHeight;
    public boolean isInPowderSnow;
    public boolean wasInPowderSnow;
    public Optional<BlockPos> mainSupportingBlockPos;
    private boolean onGroundNoBlocks;
    private float crystalSoundIntensity;
    private int lastCrystalSoundPlayTick;
    public boolean hasVisualFire;
    private Vec3 lastKnownSpeed;
    private Vec3 lastKnownPosition;
    public TriState visualFire;
    private BlockState inBlockState;
    public static final int MAX_MOVEMENTS_HANDELED_PER_TICK = 100;
    private final Movement[] movementThisTick;
    private int movementThisTickSize;
    private Movement[] finalMovementsThisTick;
    private int finalMovementsThisTickSize;
    private final LongSet visitedBlocks;
    private final InsideBlockEffectApplier.StepBasedCollector insideEffectCollector;
    private CustomData customData;
    public double positionX;
    public double positionY;
    public double positionZ;
    public boolean forceDrops;
    public boolean persist;
    public boolean visibleByDefault;
    public boolean valid;
    public boolean inWorld;
    public boolean generation;
    public int maxAirTicks;
    public ProjectileSource projectileSource;
    public boolean lastDamageCancelled;
    public boolean persistentInvisibility;
    public BlockPos lastLavaContact;
    public boolean pluginRemoved;
    protected int numCollisions;
    public boolean fromNetherPortal;
    public boolean spawnedViaMobSpawner;
    public Vec3 origin;
    public UUID originWorld;
    public boolean freezeLocked;
    public boolean fixedPose;
    private final int despawnTime;
    public int totalEntityAge;
    public final ActivationType activationType;
    public boolean hittableByProjectile;
    public boolean activatedPriorityReset;
    public int activatedPriority;
    public int behaviorTick;
    public final boolean defaultActivationState;
    public long activatedTick;
    public boolean isTemporarilyActive;
    public long activatedImmunityTick;
    public String trackingRegion;
    public boolean disableDefaultEquipmentPopulation;
    public boolean disabledTicking;
    public boolean loadChunks;
    public boolean waterSensitive;
    public boolean customProjectileBox;
    public boolean customHitBox;
    public boolean fireImmune;
    public int trackingRange;
    public double customProjectileBoxX;
    public double customProjectileBoxY;
    public double customProjectileBoxZ;
    public double customHitBoxX;
    public double customHitBoxY;
    public double customHitBoxZ;
    private final boolean isHardColliding;
    private FullChunkStatus chunkStatus;
    private ChunkData chunkData;
    private int sectionX;
    private int sectionY;
    private int sectionZ;
    private boolean updatingSectionStatus;
    private ChunkMap.TrackedEntity trackedEntity;
    private int lastRainCheck;
    private boolean lastRainCheckResult;
    public double lavaHeight;
    public double waterHeight;
    public boolean isEyeInLava;
    public boolean isEyeInWater;
    private BlockPos cachedEyePos;
    private Vec3 cachedPos;
    public boolean justExploded;
    public BlockPos portalPos;
    public PlayerTeam playerTeam;
    public int playerTeamSnapshotVersion;
    public int uuidHash;
    private final CommandSource commandSource;
    public boolean isRemoved;
    public float distanceToNearestPlayer;
    public boolean skipTickloop;
    public boolean skipAiStep;
    
    static boolean isLevelAtLeast(final ValueInput input, final int level) {
        return input.getIntOr("Bukkit.updateLevel", 2) >= level;
    }
    
    public CraftEntity getBukkitEntity() {
        if (this.bukkitEntity == null) {
            return this.bukkitEntity = CraftEntity.getEntity(this.level.getCraftServer(), this);
        }
        return this.bukkitEntity;
    }
    
    public CraftEntity getBukkitEntityRaw() {
        return this.bukkitEntity;
    }
    
    public void setTrackingRegion(final String region) {
        this.trackingRegion = region;
    }
    
    public String getTrackingRegion() {
        return this.trackingRegion;
    }
    
    public boolean canTrack(final Entity entity) {
        return entity.trackingRegion == null || (this.trackingRegion != null && this.trackingRegion.equals(entity.trackingRegion));
    }
    
    public void inactiveTick() {
    }
    
    public final AABB getBoundingBoxAt(final double x, final double y, final double z) {
        return this.dimensions.makeBoundingBox(x, y, z);
    }
    
    @Override
    public final boolean moonrise$isHardColliding() {
        return this.isHardColliding;
    }
    
    @Override
    public final FullChunkStatus moonrise$getChunkStatus() {
        return this.chunkStatus;
    }
    
    @Override
    public final void moonrise$setChunkStatus(final FullChunkStatus status) {
        this.chunkStatus = status;
    }
    
    @Override
    public final ChunkData moonrise$getChunkData() {
        return this.chunkData;
    }
    
    @Override
    public final void moonrise$setChunkData(final ChunkData chunkData) {
        this.chunkData = chunkData;
    }
    
    @Override
    public final int moonrise$getSectionX() {
        return this.sectionX;
    }
    
    @Override
    public final void moonrise$setSectionX(final int x) {
        this.sectionX = x;
    }
    
    @Override
    public final int moonrise$getSectionY() {
        return this.sectionY;
    }
    
    @Override
    public final void moonrise$setSectionY(final int y) {
        this.sectionY = y;
    }
    
    @Override
    public final int moonrise$getSectionZ() {
        return this.sectionZ;
    }
    
    @Override
    public final void moonrise$setSectionZ(final int z) {
        this.sectionZ = z;
    }
    
    @Override
    public final boolean moonrise$isUpdatingSectionStatus() {
        return this.updatingSectionStatus;
    }
    
    @Override
    public final void moonrise$setUpdatingSectionStatus(final boolean to) {
        this.updatingSectionStatus = to;
    }
    
    @Override
    public final boolean moonrise$hasAnyPlayerPassengers() {
        return !this.passengers.isEmpty() && this.getIndirectPassengersStream().anyMatch(entity -> entity instanceof Player);
    }
    
    private static float[] calculateStepHeights(final AABB box, final List<VoxelShape> voxels, final List<AABB> aabbs, final float stepHeight, final float collidedY) {
        final FloatArraySet ret = new FloatArraySet();
        for (int i = 0, len = voxels.size(); i < len; ++i) {
            final VoxelShape shape = voxels.get(i);
            final double[] yCoords = shape.moonrise$rootCoordinatesY();
            final double yOffset = shape.moonrise$offsetY();
            for (final double yUnoffset : yCoords) {
                final double y = yUnoffset + yOffset;
                final float step = (float)(y - box.minY);
                if (step > stepHeight) {
                    break;
                }
                if (step >= 0.0f) {
                    if (step != collidedY) {
                        ret.add(step);
                    }
                }
            }
        }
        for (int i = 0, len = aabbs.size(); i < len; ++i) {
            final AABB shape2 = aabbs.get(i);
            final float step2 = (float)(shape2.minY - box.minY);
            final float step3 = (float)(shape2.maxY - box.minY);
            if (step2 >= 0.0f && step2 != collidedY && step2 <= stepHeight) {
                ret.add(step2);
            }
            if (step3 >= 0.0f && step3 != collidedY && step3 <= stepHeight) {
                ret.add(step3);
            }
        }
        final float[] steps = ret.elements();
        FloatArrays.unstableSort(steps);
        return steps;
    }
    
    @Override
    public final ChunkMap.TrackedEntity moonrise$getTrackedEntity() {
        return this.trackedEntity;
    }
    
    @Override
    public final void moonrise$setTrackedEntity(final ChunkMap.TrackedEntity trackedEntity) {
        this.trackedEntity = trackedEntity;
    }
    
    private static void collectIndirectPassengers(final List<Entity> into, final List<Entity> from) {
        for (final Entity passenger : from) {
            into.add(passenger);
            collectIndirectPassengers(into, passenger.passengers);
        }
    }
    
    public Entity(final EntityType<?> type, final Level level) {
        this.ticksToSkip = 1;
        this.id = Entity.ENTITY_COUNTER.incrementAndGet();
        this.passengers = ImmutableList.of();
        this.deltaMovement = Vec3.ZERO;
        this.bb = Entity.INITIAL_AABB;
        this.stuckSpeedMultiplier = Vec3.ZERO;
        this.nextStep = 1.0f;
        this.random = Entity.SHARED_RANDOM;
        this.fluidHeight = (Object2DoubleMap<TagKey<Fluid>>)new Object2DoubleArrayMap(2);
        this.fluidOnEyes = new HashSet<TagKey<Fluid>>();
        this.firstTick = true;
        this.levelCallback = EntityInLevelCallback.NULL;
        this.uuid = Mth.createInsecureUUID(this.random);
        this.stringUUID = this.uuid.toString();
        this.tags = new SizeLimitedObjectOpenHashSet<String>(1024);
        this.pistonDeltas = new double[] { 0.0, 0.0, 0.0 };
        this.mainSupportingBlockPos = Optional.empty();
        this.onGroundNoBlocks = false;
        this.lastKnownSpeed = Vec3.ZERO;
        this.visualFire = TriState.NOT_SET;
        this.inBlockState = null;
        this.movementThisTick = new Movement[100];
        this.movementThisTickSize = 0;
        this.finalMovementsThisTick = new Movement[16];
        this.finalMovementsThisTickSize = 0;
        this.visitedBlocks = new LongOpenHashSet();
        this.insideEffectCollector = new InsideBlockEffectApplier.StepBasedCollector();
        this.customData = CustomData.EMPTY;
        this.positionX = 0.0;
        this.positionY = 0.0;
        this.positionZ = 0.0;
        this.persist = true;
        this.visibleByDefault = true;
        this.inWorld = false;
        this.maxAirTicks = this.getDefaultMaxAirSupply();
        this.persistentInvisibility = false;
        this.pluginRemoved = false;
        this.numCollisions = 0;
        this.freezeLocked = false;
        this.fixedPose = false;
        this.activationType = ActivationType.activationTypeFor(this);
        this.hittableByProjectile = (this instanceof LivingEntity || this instanceof VehicleEntity || this instanceof Interaction || this instanceof EnderDragonPart || this instanceof EndCrystal || this instanceof BlockAttachedEntity || this instanceof FallingBlockEntity || this instanceof PrimedTnt || this instanceof ItemEntity);
        this.activatedPriorityReset = false;
        this.activatedPriority = UniverseConfig.maximumDABActivationPriority;
        this.behaviorTick = 0;
        this.activatedTick = -2147483648L;
        this.activatedImmunityTick = -2147483648L;
        this.trackingRegion = null;
        this.isHardColliding = this.moonrise$isHardCollidingUncached();
        this.sectionX = Integer.MIN_VALUE;
        this.sectionY = Integer.MIN_VALUE;
        this.sectionZ = Integer.MIN_VALUE;
        this.lastRainCheck = -1;
        this.lastRainCheckResult = false;
        this.cachedEyePos = BlockPos.ZERO;
        this.cachedPos = null;
        this.portalPos = BlockPos.ZERO;
        this.playerTeamSnapshotVersion = -1;
        this.commandSource = new CommandSource() {
            @Override
            public void sendSystemMessage(final Component message) {
            }
            
            @Override
            public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
                return Entity.this.getBukkitEntity();
            }
            
            @Override
            public boolean acceptsSuccess() {
                return ((ServerLevel)Entity.this.level()).getGameRules().get(GameRules.COMMAND_BLOCK_OUTPUT);
            }
            
            @Override
            public boolean acceptsFailure() {
                return true;
            }
            
            @Override
            public boolean shouldInformAdmins() {
                return true;
            }
        };
        this.distanceToNearestPlayer = 0.0f;
        this.skipTickloop = false;
        this.skipAiStep = false;
        this.type = type;
        this.level = level;
        this.dimensions = type.getDimensions();
        this.position = Vec3.ZERO;
        this.blockPosition = BlockPos.ZERO;
        this.chunkPosition = ChunkPos.ZERO;
        if (level != null) {
            this.defaultActivationState = ActivationRange.initializeEntityActivationState(this, level.spigotConfig);
        }
        else {
            this.defaultActivationState = false;
        }
        final SynchedEntityData.Builder builder = new SynchedEntityData.Builder(this);
        builder.define(Entity.DATA_SHARED_FLAGS_ID, (Byte)0);
        builder.define(Entity.DATA_AIR_SUPPLY_ID, this.getMaxAirSupply());
        builder.define(Entity.DATA_CUSTOM_NAME_VISIBLE, false);
        builder.define(Entity.DATA_CUSTOM_NAME, Optional.empty());
        builder.define(Entity.DATA_SILENT, false);
        builder.define(Entity.DATA_NO_GRAVITY, false);
        builder.define(Entity.DATA_POSE, Pose.STANDING);
        builder.define(Entity.DATA_TICKS_FROZEN, 0);
        this.defineSynchedData(builder);
        this.entityData = builder.build();
        this.setPos(0.0, 0.0, 0.0);
        this.eyeHeight = this.dimensions.eyeHeight();
        this.despawnTime = ((level == null || type == EntityType.PLAYER) ? -1 : level.paperConfig().entities.spawning.despawnTime.getOrDefault(type, IntOr.Disabled.DISABLED).or(-1));
        if (type != null) {
            this.disableDefaultEquipmentPopulation = type.disableDefaultEquipmentPopulation;
            this.loadChunks = type.loadChunks;
            this.disabledTicking = type.disabledTicking;
            this.waterSensitive = type.waterSensitive;
            this.customProjectileBox = type.isProjectileCustomBox;
            this.customProjectileBoxX = type.customProjectileBoxX;
            this.customProjectileBoxY = type.customProjectileBoxY;
            this.customProjectileBoxZ = type.customProjectileBoxZ;
            this.customHitBox = type.isHitCustomBox;
            this.customHitBoxX = type.customHitBoxX;
            this.customHitBoxY = type.customHitBoxY;
            this.customHitBoxZ = type.customHitBoxZ;
            this.fireImmune = type.fireImmune();
            this.trackingRange = type.trackingRange;
        }
    }
    
    public boolean isColliding(final BlockPos pos, final BlockState state) {
        final VoxelShape voxelShape = state.getCollisionShape(this.level(), pos, CollisionContext.of(this)).move(pos);
        return Shapes.joinIsNotEmpty(voxelShape, Shapes.create(this.getBoundingBox()), BooleanOp.AND);
    }
    
    public int getTeamColor() {
        final Team team = this.getTeam();
        return (team != null && team.getColor().getColor() != null) ? team.getColor().getColor() : 16777215;
    }
    
    public int getDefaultMaxAirSupply() {
        return 300;
    }
    
    public boolean isSpectator() {
        return false;
    }
    
    public boolean canInteractWithLevel() {
        return this.isAlive() && !this.isRemoved() && !this.isSpectator();
    }
    
    public final void unRide() {
        if (this.isVehicle()) {
            this.ejectPassengers();
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
    }
    
    public void syncPacketPositionCodec(final double x, final double y, final double z) {
    }
    
    public VecDeltaCodec getPositionCodec() {
        return null;
    }
    
    public EntityType<?> getType() {
        return this.type;
    }
    
    public boolean getRequiresPrecisePosition() {
        return this.requiresPrecisePosition;
    }
    
    public void setRequiresPrecisePosition(final boolean requiresPrecisePosition) {
        this.requiresPrecisePosition = requiresPrecisePosition;
    }
    
    @Override
    public int getId() {
        return this.id;
    }
    
    public void setId(final int id) {
        this.id = id;
    }
    
    public Set<String> getTags() {
        return this.tags;
    }
    
    public boolean addTag(final String tag) {
        return this.tags.add(tag);
    }
    
    public boolean removeTag(final String tag) {
        return this.tags.remove(tag);
    }
    
    public void kill(final ServerLevel level) {
        this.remove(RemovalReason.KILLED, EntityRemoveEvent.Cause.DEATH);
        this.gameEvent(GameEvent.ENTITY_DIE);
    }
    
    public final void discard() {
        this.discard(null);
    }
    
    public final void discard(final EntityRemoveEvent.Cause cause) {
        this.remove(RemovalReason.DISCARDED, cause);
    }
    
    protected abstract void defineSynchedData(final SynchedEntityData.Builder p0);
    
    public SynchedEntityData getEntityData() {
        return this.entityData;
    }
    
    public void refreshEntityData(final ServerPlayer to) {
        final List<SynchedEntityData.DataValue<?>> list = this.entityData.packAll();
        if (to.getBukkitEntity().canSee(this.getBukkitEntity())) {
            to.connection.send(new ClientboundSetEntityDataPacket(this.getId(), list));
        }
    }
    
    public void resendPossiblyDesyncedEntityData(final ServerPlayer player) {
        if (player.getBukkitEntity().canSee(this.getBukkitEntity())) {
            final ServerLevel world = (ServerLevel)this.level();
            final ChunkMap.TrackedEntity tracker = (world == null) ? null : world.getChunkSource().chunkMap.entityMap.get(this.getId());
            if (tracker == null) {
                return;
            }
            final ServerEntity serverEntity = tracker.serverEntity;
            final List<Packet<? super ClientGamePacketListener>> list = new ArrayList<Packet<? super ClientGamePacketListener>>();
            final ServerEntity serverEntity2 = serverEntity;
            final List<Packet<? super ClientGamePacketListener>> obj = list;
            Objects.requireNonNull((ArrayList)obj);
            serverEntity2.sendPairingData(player, (Consumer<Packet<ClientGamePacketListener>>)obj::add);
            player.connection.send(new ClientboundBundlePacket(list));
        }
    }
    
    public void resendPossiblyDesyncedDataValues(final List<EntityDataAccessor<?>> keys, final ServerPlayer to) {
        if (!to.getBukkitEntity().canSee(this.getBukkitEntity())) {
            return;
        }
        final List<SynchedEntityData.DataValue<?>> values = new ArrayList<SynchedEntityData.DataValue<?>>(keys.size());
        for (final EntityDataAccessor<?> key : keys) {
            final SynchedEntityData.DataItem<?> synchedValue = this.entityData.getItem(key);
            values.add(synchedValue.value());
        }
        to.connection.send(new ClientboundSetEntityDataPacket(this.id, values));
    }
    
    @Override
    public boolean equals(final Object other) {
        return other instanceof Entity && ((Entity)other).id == this.id;
    }
    
    @Override
    public int hashCode() {
        return this.id;
    }
    
    public void remove(final RemovalReason reason) {
        this.remove(reason, null);
    }
    
    public void remove(final RemovalReason reason, final EntityRemoveEvent.Cause eventCause) {
        this.setRemoved(reason, eventCause);
    }
    
    public void onClientRemoval() {
    }
    
    public void onRemoval(final RemovalReason reason) {
    }
    
    public void setPose(final Pose pose) {
        if (this.fixedPose) {
            return;
        }
        if (pose == this.getPose()) {
            return;
        }
        if (!this.generation) {
            this.level.getCraftServer().getPluginManager().callEvent(new EntityPoseChangeEvent(this.getBukkitEntity(), org.bukkit.entity.Pose.values()[pose.ordinal()]));
        }
        this.entityData.set(Entity.DATA_POSE, pose);
    }
    
    public Pose getPose() {
        return this.entityData.get(Entity.DATA_POSE);
    }
    
    public boolean hasPose(final Pose pose) {
        return this.getPose() == pose;
    }
    
    public boolean closerThan(final Entity entity, final double distance) {
        return this.position().closerThan(entity.position(), distance);
    }
    
    public boolean closerThan(final Entity entity, final double horizontalDistance, final double verticalDistance) {
        final double d = entity.getX() - this.getX();
        final double d2 = entity.getY() - this.getY();
        final double d3 = entity.getZ() - this.getZ();
        return Mth.lengthSquared(d, d3) < Mth.square(horizontalDistance) && Mth.square(d2) < Mth.square(verticalDistance);
    }
    
    public void setRot(float yRot, float xRot) {
        if (Float.isNaN(yRot)) {
            yRot = 0.0f;
        }
        if (yRot == Float.POSITIVE_INFINITY || yRot == Float.NEGATIVE_INFINITY) {
            if (this instanceof ServerPlayer) {
                this.level.getCraftServer().getLogger().warning(this.getScoreboardName() + " was caught trying to crash the server with an invalid yaw");
                ((CraftPlayer)this.getBukkitEntity()).kickPlayer("Infinite yaw (Hacking?)");
            }
            yRot = 0.0f;
        }
        if (Float.isNaN(xRot)) {
            xRot = 0.0f;
        }
        if (xRot == Float.POSITIVE_INFINITY || xRot == Float.NEGATIVE_INFINITY) {
            if (this instanceof ServerPlayer) {
                this.level.getCraftServer().getLogger().warning(this.getScoreboardName() + " was caught trying to crash the server with an invalid pitch");
                ((CraftPlayer)this.getBukkitEntity()).kickPlayer("Infinite pitch (Hacking?)");
            }
            xRot = 0.0f;
        }
        this.setYRot(yRot % 360.0f);
        this.setXRot(xRot % 360.0f);
    }
    
    public final void setPos(final Vec3 pos) {
        this.setPos(pos.x(), pos.y(), pos.z());
    }
    
    public void setPos(final double x, final double y, final double z) {
        this.setPosRaw(x, y, z, true);
    }
    
    protected final AABB makeBoundingBox() {
        return this.makeBoundingBox(this.position);
    }
    
    protected AABB makeBoundingBox(final Vec3 position) {
        return this.dimensions.makeBoundingBox(position);
    }
    
    protected void reapplyPosition() {
        this.lastKnownPosition = null;
        this.setPos(this.positionX, this.positionY, this.positionZ);
    }
    
    public void turn(final double yRot, final double xRot) {
        final float f = (float)xRot * 0.15f;
        final float f2 = (float)yRot * 0.15f;
        this.setXRot(this.getXRot() + f);
        this.setYRot(this.getYRot() + f2);
        this.setXRot(Mth.clamp(this.getXRot(), -90.0f, 90.0f));
        this.xRotO += f;
        this.yRotO += f2;
        this.xRotO = Mth.clamp(this.xRotO, -90.0f, 90.0f);
        if (this.vehicle != null) {
            this.vehicle.onPassengerTurned(this);
        }
    }
    
    public void updateDataBeforeSync() {
    }
    
    public void tick() {
        if (this.despawnTime >= 0 && this.totalEntityAge >= this.despawnTime) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
            return;
        }
        if (!this.disabledTicking) {
            this.baseTick();
        }
    }
    
    public void postTick() {
        if (!UniverseConfig.disablePortalHandling && !this.disabledTicking && this.isAlive()) {
            this.handlePortal();
        }
    }
    
    public void baseTick() {
        if (this.firstTick && this instanceof NeutralMob) {
            final NeutralMob neutralMob = (NeutralMob)this;
            neutralMob.tickInitialPersistentAnger(this.level);
        }
        this.computeSpeed();
        this.inBlockState = null;
        if (this.isPassenger() && this.getVehicle().isRemoved()) {
            this.stopRiding();
        }
        if (this.boardingCooldown > 0) {
            --this.boardingCooldown;
        }
        if (!UniverseConfig.disablePortalHandling && this instanceof ServerPlayer) {
            this.handlePortal();
        }
        this.wasInPowderSnow = this.isInPowderSnow;
        this.isInPowderSnow = false;
        if (UniverseConfig.ticksBetweenWaterChecks > 0 && (UniverseConfig.ticksBetweenWaterChecks == 1 || MinecraftServer.currentTick % UniverseConfig.ticksBetweenWaterChecks == 0)) {
            this.updateInWaterStateAndDoFluidPushing();
        }
        if (UniverseConfig.ticksBetweenFluidOnEyes > 0 && (UniverseConfig.ticksBetweenFluidOnEyes == 1 || MinecraftServer.currentTick % UniverseConfig.ticksBetweenFluidOnEyes == 0)) {
            this.updateFluidOnEyes();
        }
        this.updateSwimming();
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (this.remainingFireTicks > 0) {
                if (this.fireImmune()) {
                    this.clearFire();
                }
                else {
                    if (this.remainingFireTicks % 20 == 0 && !this.isInLava()) {
                        this.hurtServer(serverLevel, this.damageSources().onFire(), 1.0f);
                    }
                    this.setRemainingFireTicks(this.remainingFireTicks - 1);
                }
            }
        }
        else {
            this.clearFire();
        }
        if (this.isInLava()) {
            this.fallDistance *= 0.5;
        }
        else {
            this.lastLavaContact = null;
        }
        this.checkBelowWorld();
        if (!this.level().isClientSide()) {
            if (UniverseConfig.reduceFirePacketSending && this instanceof LivingEntity) {
                final LivingEntity livingEntity = (LivingEntity)this;
                if (UniverseConfig.reduceFirePacketSendingIgnoreInvisiblePlayers && this.isInvisible()) {
                    this.setSharedFlagOnFire(this.remainingFireTicks > 0);
                }
                else {
                    this.setSharedFlagOnFire(this.remainingFireTicks > 0 && !livingEntity.hasEffect(MobEffects.FIRE_RESISTANCE));
                }
            }
            else {
                this.setSharedFlagOnFire(this.remainingFireTicks > 0);
            }
        }
        this.firstTick = false;
        final Level level2 = this.level();
        if (level2 instanceof final ServerLevel serverLevelx) {
            if (this instanceof Leashable) {
                Leashable.tickLeash(serverLevelx, this);
            }
        }
    }
    
    protected void computeSpeed() {
        if (this.lastKnownPosition == null) {
            this.lastKnownPosition = this.position();
        }
        this.lastKnownSpeed = this.position().subtract(this.lastKnownPosition);
        this.lastKnownPosition = this.position();
    }
    
    public void setSharedFlagOnFire(final boolean isOnFire) {
        this.setSharedFlag(0, this.visualFire.toBooleanOrElse(isOnFire));
    }
    
    public void checkBelowWorld() {
        if (!this.level.getWorld().isVoidDamageEnabled()) {
            return;
        }
        if (this.getY() >= this.level.getMinY() + this.level.getWorld().getVoidDamageMinBuildHeightOffset()) {
            if (this.level.getWorld().getEnvironment() != World.Environment.NETHER || !this.level.paperConfig().environment.netherCeilingVoidDamageHeight.test(v -> this.getY() >= v)) {
                return;
            }
            if (this instanceof final Player player) {
                if (player.getAbilities().invulnerable) {
                    return;
                }
            }
        }
        this.onBelowWorld();
    }
    
    public void setPortalCooldown() {
        this.portalCooldown = this.getDimensionChangingDelay();
    }
    
    public void setPortalCooldown(final int portalCooldown) {
        this.portalCooldown = portalCooldown;
    }
    
    public int getPortalCooldown() {
        return this.portalCooldown;
    }
    
    public boolean isOnPortalCooldown() {
        return this.portalCooldown > 0;
    }
    
    protected void processPortalCooldown() {
        if (this.isOnPortalCooldown()) {
            --this.portalCooldown;
        }
    }
    
    public void lavaIgnite() {
        this.lavaIgnite(this.lastLavaContact);
    }
    
    public void lavaIgnite(final BlockPos pos) {
        if (!this.fireImmune()) {
            if (this instanceof LivingEntity && this.remainingFireTicks <= 0) {
                final Block damager = (pos == null) ? null : CraftBlock.at(this.level, pos);
                final org.bukkit.entity.Entity damagee = this.getBukkitEntity();
                final EntityCombustEvent combustEvent = new EntityCombustByBlockEvent(damager, damagee, 15.0f);
                if (combustEvent.callEvent()) {
                    this.igniteForSeconds(combustEvent.getDuration(), false);
                }
            }
            else {
                this.igniteForSeconds(15.0f, false);
            }
        }
    }
    
    public void lavaHurt() {
        this.lavaHurt(this.lastLavaContact);
    }
    
    public void lavaHurt(final BlockPos pos) {
        if (!this.fireImmune()) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                if (this.hurtServer(serverLevel, this.damageSources().lava().eventBlockDamager(this.level, pos), 4.0f) && this.shouldPlayLavaHurtSound() && !this.isSilent()) {
                    serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_BURN, this.getSoundSource(), 0.4f, 2.0f + this.random.nextFloat() * 0.4f);
                }
            }
        }
    }
    
    protected boolean shouldPlayLavaHurtSound() {
        return true;
    }
    
    public final void igniteForSeconds(final float seconds) {
        this.igniteForSeconds(seconds, true);
    }
    
    public final void igniteForSeconds(float seconds, final boolean callEvent) {
        if (callEvent) {
            final EntityCombustEvent event = new EntityCombustEvent(this.getBukkitEntity(), seconds);
            if (!event.callEvent()) {
                return;
            }
            seconds = event.getDuration();
        }
        this.igniteForTicks(Mth.floor(seconds * 20.0f));
    }
    
    public void igniteForTicks(final int ticks) {
        if (this.remainingFireTicks < ticks) {
            this.setRemainingFireTicks(ticks);
        }
        this.clearFreeze();
    }
    
    public void setRemainingFireTicks(final int remainingFireTicks) {
        this.remainingFireTicks = remainingFireTicks;
    }
    
    public int getRemainingFireTicks() {
        return this.remainingFireTicks;
    }
    
    public void clearFire() {
        this.setRemainingFireTicks(Math.min(0, this.getRemainingFireTicks()));
    }
    
    protected void onBelowWorld() {
        this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
    }
    
    public boolean isFree(final double x, final double y, final double z) {
        return this.isFree(this.getBoundingBox().move(x, y, z));
    }
    
    private boolean isFree(final AABB box) {
        return this.level().noCollision(this, box) && !this.level().containsAnyLiquid(box);
    }
    
    public void setOnGround(final boolean onGround) {
        this.checkSupportingBlock(this.onGround = onGround, null);
    }
    
    public void setOnGroundWithMovement(final boolean onGround, final Vec3 movement) {
        this.setOnGroundWithMovement(onGround, this.horizontalCollision, movement);
    }
    
    public void setOnGroundWithMovement(final boolean onGround, final boolean horizontalCollision, final Vec3 movement) {
        this.onGround = onGround;
        this.horizontalCollision = horizontalCollision;
        this.checkSupportingBlock(onGround, movement);
    }
    
    public boolean isSupportedBy(final BlockPos pos) {
        return this.mainSupportingBlockPos.isPresent() && this.mainSupportingBlockPos.get().equals(pos);
    }
    
    protected void checkSupportingBlock(final boolean onGround, final Vec3 movement) {
        if (onGround) {
            final AABB boundingBox = this.getBoundingBox();
            final AABB aabb = new AABB(boundingBox.minX, boundingBox.minY - 1.0E-6, boundingBox.minZ, boundingBox.maxX, boundingBox.minY, boundingBox.maxZ);
            Optional<BlockPos> optional = this.level.findSupportingBlock(this, aabb);
            if (optional.isPresent() || this.onGroundNoBlocks) {
                this.mainSupportingBlockPos = optional;
            }
            else if (movement != null) {
                final AABB aabb2 = aabb.move(-movement.x, 0.0, -movement.z);
                optional = this.level.findSupportingBlock(this, aabb2);
                this.mainSupportingBlockPos = optional;
            }
            this.onGroundNoBlocks = optional.isEmpty();
        }
        else {
            this.onGroundNoBlocks = false;
            if (this.mainSupportingBlockPos.isPresent()) {
                this.mainSupportingBlockPos = Optional.empty();
            }
        }
    }
    
    public boolean onGround() {
        return this.onGround;
    }
    
    public void move(final MoverType type, Vec3 movement) {
        final Vec3 originalMovement = movement;
        TickThread.ensureTickThread("Cannot move an entity off-main");
        if (this.noPhysics) {
            this.setPos(this.getX() + movement.x, this.getY() + movement.y, this.getZ() + movement.z);
            this.horizontalCollision = false;
            this.verticalCollision = false;
            this.verticalCollisionBelow = false;
            this.minorHorizontalCollision = false;
        }
        else {
            if (type == MoverType.PISTON) {
                this.activatedTick = Math.max(this.activatedTick, MinecraftServer.currentTick + 20);
                this.activatedImmunityTick = Math.max(this.activatedImmunityTick, MinecraftServer.currentTick + 20);
                movement = this.limitPistonMovement(movement);
                if (movement.equals(Vec3.ZERO)) {
                    return;
                }
            }
            if (this.stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
                if (type != MoverType.PISTON) {
                    movement = movement.multiply(this.stuckSpeedMultiplier);
                }
                this.stuckSpeedMultiplier = Vec3.ZERO;
                this.setDeltaMovement(Vec3.ZERO);
            }
            if (this.isTemporarilyActive && !(this instanceof ItemEntity) && movement == this.getDeltaMovement() && type == MoverType.SELF) {
                this.setDeltaMovement(Vec3.ZERO);
                return;
            }
            movement = this.maybeBackOffFromEdge(movement, type);
            final Vec3 vec3 = this.collide(movement);
            final double d = vec3.lengthSqr();
            if (d > 1.0E-7 || movement.lengthSqr() - d < 1.0E-7) {
                if (this.fallDistance != 0.0 && d >= 1.0) {
                    final double min = Math.min(vec3.length(), 8.0);
                    final Vec3 vec4 = this.position().add(vec3.normalize().scale(min));
                    final BlockHitResult blockHitResult = this.level().clip(new ClipContext(this.position(), vec4, ClipContext.Block.FALLDAMAGE_RESETTING, ClipContext.Fluid.WATER, this));
                    if (blockHitResult.getType() != HitResult.Type.MISS) {
                        this.resetFallDistance();
                    }
                }
                final Vec3 vec5 = this.position();
                final Vec3 vec6 = vec5.add(vec3);
                this.addMovementThisTick(new Movement(vec5, vec6, movement));
                this.setPos(vec6);
            }
            final boolean flag = !Mth.equal(movement.x, vec3.x);
            final boolean flag2 = !Mth.equal(movement.z, vec3.z);
            this.horizontalCollision = (flag || flag2);
            if (Math.abs(movement.y) > 0.0 || this.isLocalInstanceAuthoritative()) {
                this.verticalCollision = (movement.y != vec3.y);
                this.setOnGroundWithMovement(this.verticalCollisionBelow = (this.verticalCollision && movement.y < 0.0), this.horizontalCollision, vec3);
            }
            if (this.horizontalCollision) {
                this.minorHorizontalCollision = this.isHorizontalCollisionMinor(vec3);
            }
            else {
                this.minorHorizontalCollision = false;
            }
            final BlockPos onPosLegacy = this.getOnPosLegacy();
            final BlockState blockState = this.level().getBlockState(onPosLegacy);
            if (this.isLocalInstanceAuthoritative()) {
                this.checkFallDamage(vec3.y, this.onGround(), blockState, onPosLegacy);
            }
            if (!this.isRemoved()) {
                if (this.horizontalCollision) {
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    this.setDeltaMovement(flag ? 0.0 : deltaMovement.x, deltaMovement.y, flag2 ? 0.0 : deltaMovement.z);
                }
                if (this.canSimulateMovement()) {
                    final net.minecraft.world.level.block.Block block = blockState.getBlock();
                    if (movement.y != vec3.y) {
                        block.updateEntityMovementAfterFallOn(this.level(), this);
                    }
                }
                if (this.horizontalCollision && this.getBukkitEntity() instanceof Vehicle) {
                    final Vehicle vehicle = (Vehicle)this.getBukkitEntity();
                    Block block2 = this.level.getWorld().getBlockAt(Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ()));
                    if (movement.x > vec3.x) {
                        block2 = block2.getRelative(BlockFace.EAST);
                    }
                    else if (movement.x < vec3.x) {
                        block2 = block2.getRelative(BlockFace.WEST);
                    }
                    else if (movement.z > vec3.z) {
                        block2 = block2.getRelative(BlockFace.SOUTH);
                    }
                    else if (movement.z < vec3.z) {
                        block2 = block2.getRelative(BlockFace.NORTH);
                    }
                    if (!block2.getType().isAir()) {
                        final VehicleBlockCollisionEvent event = new VehicleBlockCollisionEvent(vehicle, block2, CraftVector.toBukkit(originalMovement));
                        event.callEvent();
                    }
                }
                if (!this.level().isClientSide() || this.isLocalInstanceAuthoritative()) {
                    final MovementEmission movementEmission = this.getMovementEmission();
                    if (movementEmission.emitsAnything() && !this.isPassenger()) {
                        this.applyMovementEmissionAndPlaySound(movementEmission, vec3, onPosLegacy, blockState);
                    }
                }
                final Vec3 oldDeltaMovement = this.getDeltaMovement();
                if (oldDeltaMovement.x < -1.0E-6 || oldDeltaMovement.x > 1.0E-6 || oldDeltaMovement.z < -1.0E-6 || oldDeltaMovement.z > 1.0E-6) {
                    final float blockSpeedFactor = this.getBlockSpeedFactor();
                    if (blockSpeedFactor < 0.999999 || blockSpeedFactor > 1.000001) {
                        this.setDeltaMovement(this.getDeltaMovement().multiply(blockSpeedFactor, 1.0, blockSpeedFactor));
                    }
                }
            }
        }
    }
    
    private void applyMovementEmissionAndPlaySound(final MovementEmission movementEmission, final Vec3 movement, final BlockPos pos, final BlockState state) {
        final float f = 0.6f;
        final float f2 = (float)(movement.length() * 0.6000000238418579);
        final float f3 = (float)(movement.horizontalDistance() * 0.6000000238418579);
        final BlockPos onPos = this.getOnPos();
        final BlockState blockState = this.level().getBlockState(onPos);
        final boolean isStateClimbable = this.isStateClimbable(blockState);
        this.moveDist += (isStateClimbable ? f2 : f3);
        this.flyDist += f2;
        if (this.moveDist > this.nextStep && !blockState.isAir()) {
            final boolean flag = onPos.equals(pos);
            boolean flag2 = this.vibrationAndSoundEffectsFromBlock(pos, state, movementEmission.emitsSounds(), flag, movement);
            if (!flag) {
                flag2 |= this.vibrationAndSoundEffectsFromBlock(onPos, blockState, false, movementEmission.emitsEvents(), movement);
            }
            if (flag2) {
                this.nextStep = this.nextStep();
            }
            else if (this.isInWater()) {
                this.nextStep = this.nextStep();
                if (movementEmission.emitsSounds()) {
                    this.waterSwimSound();
                }
                if (movementEmission.emitsEvents()) {
                    this.gameEvent(GameEvent.SWIM);
                }
            }
        }
        else if (blockState.isAir()) {
            this.processFlappingMovement();
        }
    }
    
    private void ensureFinalMovementCapacity(final int requiredCapacity) {
        if (requiredCapacity > this.finalMovementsThisTick.length) {
            this.finalMovementsThisTick = Arrays.copyOf(this.finalMovementsThisTick, Math.max(requiredCapacity, this.finalMovementsThisTick.length * 2), this.finalMovementsThisTick.getClass());
        }
    }
    
    protected void applyEffectsFromBlocks() {
        for (int itr = 0, len = this.finalMovementsThisTickSize; itr < len; ++itr) {
            this.finalMovementsThisTick[itr] = null;
        }
        this.finalMovementsThisTickSize = 0;
        if (this.movementThisTickSize != 0) {
            this.ensureFinalMovementCapacity(this.finalMovementsThisTickSize + this.movementThisTickSize);
            for (int itr = 0; itr < this.movementThisTickSize; ++itr) {
                this.finalMovementsThisTick[this.finalMovementsThisTickSize++] = this.movementThisTick[itr];
                this.movementThisTick[itr] = null;
            }
            this.movementThisTickSize = 0;
        }
        if (this.finalMovementsThisTickSize == 0) {
            this.finalMovementsThisTick[this.finalMovementsThisTickSize++] = new Movement(this.oldPosition(), this.position());
        }
        else {
            final Movement lastMovement = this.finalMovementsThisTick[this.finalMovementsThisTickSize - 1];
            if (lastMovement.to.distanceToSqr(this.position()) > 9.999999439624929E-11) {
                this.ensureFinalMovementCapacity(this.finalMovementsThisTickSize + 1);
                this.finalMovementsThisTick[this.finalMovementsThisTickSize++] = new Movement(lastMovement.to, this.position());
            }
        }
        this.applyEffectsFromBlocks(this.finalMovementsThisTick, this.finalMovementsThisTickSize);
    }
    
    private void addMovementThisTick(final Movement movement) {
        if (this.movementThisTickSize >= 100) {
            final Movement merged = new Movement(this.movementThisTick[0].from(), this.movementThisTick[1].to());
            System.arraycopy(this.movementThisTick, 2, this.movementThisTick, 0, 98);
            this.movementThisTick[0] = merged;
            this.movementThisTickSize = 99;
        }
        this.movementThisTick[this.movementThisTickSize++] = movement;
    }
    
    public void removeLatestMovementRecording() {
        if (this.movementThisTickSize > 0) {
            this.movementThisTick[--this.movementThisTickSize] = null;
        }
    }
    
    protected void clearMovementThisTick() {
        for (int itr = 0; itr < this.movementThisTickSize; ++itr) {
            this.movementThisTick[itr] = null;
        }
        this.movementThisTickSize = 0;
    }
    
    public boolean hasMovedHorizontallyRecently() {
        return Math.abs(this.lastKnownSpeed.horizontalDistance()) > 9.999999747378752E-6;
    }
    
    public void applyEffectsFromBlocks(final Vec3 oldPosition, final Vec3 position) {
        this.applyEffectsFromBlocks(new Movement[] { new Movement(oldPosition, position) }, 1);
    }
    
    private void applyEffectsFromBlocks(final Movement[] movements, final int movementsLen) {
        if (this.isAffectedByBlocks()) {
            if (this.onGround()) {
                final BlockPos onPosLegacy = this.getOnPosLegacy();
                final BlockState blockState = this.level().getBlockState(onPosLegacy);
                blockState.getBlock().stepOn(this.level(), onPosLegacy, blockState, this);
            }
            final boolean isOnFire = this.isOnFire();
            final boolean isFreezing = this.isFreezing();
            final int remainingFireTicks = this.getRemainingFireTicks();
            this.checkInsideBlocks(movements, movementsLen, this.insideEffectCollector);
            this.insideEffectCollector.applyAndClear(this);
            if (this.isInRain()) {
                this.clearFire();
            }
            if ((isOnFire && !this.isOnFire()) || (isFreezing && !this.isFreezing())) {
                this.playEntityOnFireExtinguishedSound();
            }
            final boolean flag = this.getRemainingFireTicks() > remainingFireTicks;
            if (!flag && !this.isOnFire()) {
                this.setRemainingFireTicks(-this.getFireImmuneTicks());
            }
        }
    }
    
    public boolean isAffectedByBlocks() {
        return !this.isRemoved() && !this.noPhysics;
    }
    
    private boolean isStateClimbable(final BlockState state) {
        final int flags = ((BlockBehaviour.BlockStateBase)state).tagFlag;
        return (flags & 0xC) != 0x0;
    }
    
    private boolean vibrationAndSoundEffectsFromBlock(final BlockPos pos, final BlockState state, final boolean playStepSound, final boolean broadcastGameEvent, final Vec3 entityPos) {
        if (state.isAir()) {
            return false;
        }
        final boolean isStateClimbable = this.isStateClimbable(state);
        if ((this.onGround() || isStateClimbable || (this.isCrouching() && entityPos.y == 0.0) || this.isOnRails()) && !this.isSwimming()) {
            if (playStepSound && !UniverseConfig.disableFootStepSounds) {
                this.walkingStepSound(pos, state);
            }
            if (broadcastGameEvent) {
                this.level().gameEvent(GameEvent.STEP, this.position(), GameEvent.Context.of(this, state));
            }
            return true;
        }
        return false;
    }
    
    protected boolean isHorizontalCollisionMinor(final Vec3 deltaMovement) {
        return false;
    }
    
    protected void playEntityOnFireExtinguishedSound() {
        if (!this.level.isClientSide()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXTINGUISH_FIRE, this.getSoundSource(), 0.7f, 1.6f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
        }
    }
    
    public void extinguishFire() {
        if (this.isOnFire()) {
            this.playEntityOnFireExtinguishedSound();
        }
        this.clearFire();
    }
    
    protected void processFlappingMovement() {
        if (this.isFlapping()) {
            this.onFlap();
            if (this.getMovementEmission().emitsEvents()) {
                this.gameEvent(GameEvent.FLAP);
            }
        }
    }
    
    @Deprecated
    public BlockPos getOnPosLegacy() {
        return this.getOnPos(0.2f);
    }
    
    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return this.getOnPos(0.500001f);
    }
    
    public BlockPos getOnPos() {
        return this.getOnPos(1.0E-5f);
    }
    
    protected BlockPos getOnPos(final float yOffset) {
        if (this.mainSupportingBlockPos.isPresent()) {
            final ChunkAccess chunkIfLoadedImmediately = this.level().getChunkIfLoadedImmediately(this.mainSupportingBlockPos.get());
            if (chunkIfLoadedImmediately instanceof ChunkAccess) {
                final ChunkAccess chunk = chunkIfLoadedImmediately;
                final BlockPos blockPos = this.mainSupportingBlockPos.get();
                if (yOffset <= 1.0E-5f) {
                    return blockPos;
                }
                final BlockState blockState = chunk.getBlockState(blockPos);
                return ((yOffset > 0.5 || !blockState.is(BlockTags.FENCES)) && !blockState.is(BlockTags.WALLS) && !(blockState.getBlock() instanceof FenceGateBlock)) ? blockPos.atY(Mth.floor(this.positionY - yOffset)) : blockPos;
            }
        }
        final int floor = Mth.floor(this.positionX);
        final int floor2 = Mth.floor(this.positionY - yOffset);
        final int floor3 = Mth.floor(this.positionZ);
        return new BlockPos(floor, floor2, floor3);
    }
    
    protected float getBlockJumpFactor() {
        final float jumpFactor = this.level().getBlockState(this.blockPosition()).getBlock().getJumpFactor();
        return (jumpFactor != 1.0) ? jumpFactor : this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor();
    }
    
    protected float getBlockSpeedFactor() {
        final BlockState blockState = this.level().getBlockState(this.blockPosition());
        final float speedFactor = blockState.getBlock().getSpeedFactor();
        if (!blockState.is(Blocks.WATER) && !blockState.is(Blocks.BUBBLE_COLUMN)) {
            return (speedFactor == 1.0) ? this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getSpeedFactor() : speedFactor;
        }
        return speedFactor;
    }
    
    protected Vec3 maybeBackOffFromEdge(final Vec3 movement, final MoverType type) {
        return movement;
    }
    
    protected Vec3 limitPistonMovement(final Vec3 pos) {
        if (pos.lengthSqr() <= 1.0E-7) {
            return pos;
        }
        final long gameTime = this.level().getGameTime();
        if (gameTime != this.pistonDeltasGameTime) {
            Arrays.fill(this.pistonDeltas, 0.0);
            this.pistonDeltasGameTime = gameTime;
        }
        if (pos.x != 0.0) {
            final double d = this.applyPistonMovementRestriction(Direction.Axis.X, pos.x);
            return (Math.abs(d) <= 9.999999747378752E-6) ? Vec3.ZERO : new Vec3(d, 0.0, 0.0);
        }
        if (pos.y != 0.0) {
            final double d = this.applyPistonMovementRestriction(Direction.Axis.Y, pos.y);
            return (Math.abs(d) <= 9.999999747378752E-6) ? Vec3.ZERO : new Vec3(0.0, d, 0.0);
        }
        if (pos.z != 0.0) {
            final double d = this.applyPistonMovementRestriction(Direction.Axis.Z, pos.z);
            return (Math.abs(d) <= 9.999999747378752E-6) ? Vec3.ZERO : new Vec3(0.0, 0.0, d);
        }
        return Vec3.ZERO;
    }
    
    private double applyPistonMovementRestriction(final Direction.Axis axis, double distance) {
        final int ordinal = axis.ordinal();
        final double d = Mth.clamp(distance + this.pistonDeltas[ordinal], -0.51, 0.51);
        distance = d - this.pistonDeltas[ordinal];
        this.pistonDeltas[ordinal] = d;
        return distance;
    }
    
    public double getAvailableSpaceBelow(final double distance) {
        final AABB boundingBox = this.getBoundingBox();
        final AABB aabb = boundingBox.setMinY(boundingBox.minY - distance).setMaxY(boundingBox.minY);
        final List<VoxelShape> list = collectAllColliders(this, this.level, aabb);
        return list.isEmpty() ? distance : (-Shapes.collide(Direction.Axis.Y, boundingBox, list, -distance));
    }
    
    private Vec3 collide(final Vec3 movement) {
        final boolean xZero = movement.x == 0.0;
        final boolean yZero = movement.y == 0.0;
        final boolean zZero = movement.z == 0.0;
        if (xZero & yZero & zZero) {
            return movement;
        }
        final AABB currentBox = this.getBoundingBox();
        final List<VoxelShape> potentialCollisionsVoxel = new ArrayList<VoxelShape>();
        final List<AABB> potentialCollisionsBB = new ArrayList<AABB>();
        AABB initialCollisionBox;
        if (xZero & zZero) {
            initialCollisionBox = ((movement.y < 0.0) ? CollisionUtil.cutDownwards(currentBox, movement.y) : CollisionUtil.cutUpwards(currentBox, movement.y));
        }
        else {
            initialCollisionBox = currentBox.expandTowards(movement);
        }
        final List<AABB> entityAABBs = new ArrayList<AABB>();
        CollisionUtil.getEntityHardCollisions(this.level, this, initialCollisionBox, entityAABBs, 0, null);
        CollisionUtil.getCollisionsForBlocksOrWorldBorder(this.level, this, initialCollisionBox, potentialCollisionsVoxel, potentialCollisionsBB, 0x4 | this.getExtraCollisionFlags(), null);
        potentialCollisionsBB.addAll(entityAABBs);
        final Vec3 collided = CollisionUtil.performCollisions(movement, currentBox, potentialCollisionsVoxel, potentialCollisionsBB);
        final boolean collidedX = collided.x != movement.x;
        final boolean collidedY = collided.y != movement.y;
        final boolean collidedZ = collided.z != movement.z;
        final boolean collidedDownwards = collidedY && movement.y < 0.0;
        final double stepHeight;
        if ((!collidedDownwards && !this.onGround) || (!collidedX && !collidedZ) || (stepHeight = this.maxUpStep()) <= 0.0) {
            return collided;
        }
        final AABB collidedYBox = collidedDownwards ? currentBox.move(0.0, collided.y, 0.0) : currentBox;
        AABB stepRetrievalBox = collidedYBox.expandTowards(movement.x, stepHeight, movement.z);
        if (!collidedDownwards) {
            stepRetrievalBox = stepRetrievalBox.expandTowards(0.0, -9.999999747378752E-6, 0.0);
        }
        final List<VoxelShape> stepVoxels = new ArrayList<VoxelShape>();
        final List<AABB> stepAABBs = entityAABBs;
        CollisionUtil.getCollisionsForBlocksOrWorldBorder(this.level, this, stepRetrievalBox, stepVoxels, stepAABBs, 4, null);
        for (final float step : calculateStepHeights(collidedYBox, stepVoxels, stepAABBs, (float)stepHeight, (float)collided.y)) {
            final Vec3 stepResult = CollisionUtil.performCollisions(new Vec3(movement.x, step, movement.z), collidedYBox, stepVoxels, stepAABBs);
            if (stepResult.horizontalDistanceSqr() > collided.horizontalDistanceSqr()) {
                return stepResult.add(0.0, collidedYBox.minY - currentBox.minY, 0.0);
            }
        }
        return collided;
    }
    
    private static float[] collectCandidateStepUpHeights(final AABB box, final List<VoxelShape> colliders, final float deltaY, final float maxUpStep) {
        final FloatSet set = (FloatSet)new it.unimi.dsi.fastutil.floats.FloatArraySet(4);
        for (final VoxelShape voxelShape : colliders) {
            for (final double d : voxelShape.getCoords(Direction.Axis.Y)) {
                final float f = (float)(d - box.minY);
                if (f >= 0.0f && f != maxUpStep) {
                    if (f > deltaY) {
                        break;
                    }
                    set.add(f);
                }
            }
        }
        final float[] floats = set.toFloatArray();
        FloatArrays.unstableSort(floats);
        return floats;
    }
    
    public static Vec3 collideBoundingBox(final Entity entity, final Vec3 vec, final AABB collisionBox, final Level level, final List<VoxelShape> potentialHits) {
        final List<VoxelShape> list = collectColliders(entity, level, potentialHits, collisionBox.expandTowards(vec));
        return collideWithShapes(vec, collisionBox, list);
    }
    
    public static List<VoxelShape> collectAllColliders(final Entity entity, final Level level, final AABB boundingBox) {
        final List<VoxelShape> entityCollisions = level.getEntityCollisions(entity, boundingBox);
        return collectColliders(entity, level, entityCollisions, boundingBox);
    }
    
    private static List<VoxelShape> collectColliders(final Entity entity, final Level level, final List<VoxelShape> collisions, final AABB boundingBox) {
        final ImmutableList.Builder<VoxelShape> builder = ImmutableList.builderWithExpectedSize(collisions.size() + 1);
        if (!collisions.isEmpty()) {
            builder.addAll(collisions);
        }
        final WorldBorder worldBorder = level.getWorldBorder();
        final boolean flag = entity != null && worldBorder.isInsideCloseToBorder(entity, boundingBox);
        if (flag) {
            builder.add(worldBorder.getCollisionShape());
        }
        builder.addAll(level.getBlockCollisions(entity, boundingBox));
        return builder.build();
    }
    
    private static Vec3 collideWithShapes(final Vec3 deltaMovement, final AABB entityBB, final List<VoxelShape> shapes) {
        if (shapes.isEmpty()) {
            return deltaMovement;
        }
        Vec3 vec3 = Vec3.ZERO;
        for (final Direction.Axis axis : Direction.axisStepOrder(deltaMovement)) {
            final double d = deltaMovement.get(axis);
            if (d != 0.0) {
                final double d2 = Shapes.collide(axis, entityBB.move(vec3), shapes, d);
                vec3 = vec3.with(axis, d2);
            }
        }
        return vec3;
    }
    
    protected float nextStep() {
        return (float)((int)this.moveDist + 1);
    }
    
    public SoundEvent getSwimSound() {
        return SoundEvents.GENERIC_SWIM;
    }
    
    public SoundEvent getSwimSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }
    
    public SoundEvent getSwimHighSpeedSplashSound() {
        return SoundEvents.GENERIC_SPLASH;
    }
    
    private void checkInsideBlocks(final Movement[] movements, final int movementsLen, final InsideBlockEffectApplier.StepBasedCollector stepBasedCollector) {
        if (this.isAffectedByBlocks()) {
            final LongSet set = this.visitedBlocks;
            final ChunkAccess[] chunkCache = new ChunkAccess[4];
            for (final Movement movement : movements) {
                Vec3 vec3 = movement.from;
                final Vec3 vec4 = movement.to().subtract(movement.from());
                int i = 16;
                if (movement.axisDependentOriginalMovement().isPresent() && vec4.lengthSqr() > 0.0) {
                    for (final Direction.Axis axis : Direction.axisStepOrder(movement.axisDependentOriginalMovement().get())) {
                        final double d = vec4.get(axis);
                        if (d != 0.0) {
                            final Vec3 vec5 = vec3.relative(axis.getPositive(), d);
                            i -= this.checkInsideBlocks(vec3, vec5, stepBasedCollector, set, i, chunkCache);
                            vec3 = vec5;
                        }
                    }
                }
                else {
                    i -= this.checkInsideBlocks(movement.from(), movement.to(), stepBasedCollector, set, 16, chunkCache);
                }
                if (i <= 0) {
                    this.checkInsideBlocks(movement.to(), movement.to(), stepBasedCollector, set, 1, chunkCache);
                }
            }
            set.clear();
        }
    }
    
    private int checkInsideBlocks(final Vec3 from, final Vec3 to, final InsideBlockEffectApplier.StepBasedCollector stepBasedCollector, final LongSet visited, final int maxSteps, final ChunkAccess[] chunkCache) {
        final AABB aabb = this.makeBoundingBox(to).deflate(9.999999747378752E-6);
        final boolean flag = from.distanceToSqr(to) > Mth.square(0.9999900000002526);
        final Level level = this.level;
        boolean b = false;
        Label_0078: {
            if (level instanceof final ServerLevel serverLevel) {
                if (serverLevel.getServer().debugSubscribers().hasAnySubscriberFor(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS)) {
                    b = true;
                    break Label_0078;
                }
            }
            b = false;
        }
        final boolean flag2 = b;
        final AtomicInteger atomicInteger = new AtomicInteger();
        BlockGetter.forEachBlockIntersectedBetween(from, to, aabb, (pos, index) -> {
            if (!this.isAlive()) {
                return false;
            }
            else if (index >= maxSteps) {
                return false;
            }
            else {
                atomicInteger.set(index);
                final int chunkX = pos.getX() >> 4;
                final int chunkZ = pos.getZ() >> 4;
                final int chunkKey = (chunkX << 2 | chunkZ) & 0x3;
                ChunkAccess chunk = chunkCache[chunkKey];
                if (chunk == null || chunk.locX != chunkX || chunk.locZ != chunkZ) {
                    chunk = this.level.getChunkIfLoadedImmediately(chunkX, chunkZ);
                    if (chunk == null) {
                        return true;
                    }
                    else {
                        chunkCache[chunkKey] = chunk;
                    }
                }
                final BlockState blockState = chunk.getBlockState(pos);
                if (blockState.isAir()) {
                    if (flag1) {
                        this.debugBlockIntersection((ServerLevel)this.level(), pos.immutable(), false, false);
                    }
                    return true;
                }
                else {
                    final VoxelShape entityInsideCollisionShape = blockState.getEntityInsideCollisionShape(this.level(), pos, this);
                    Label_0203_1: {
                        if (entityInsideCollisionShape != Shapes.block()) {
                            if (!this.collidedWithShapeMovingFrom(from, to, entityInsideCollisionShape.move(new Vec3(pos)))) {
                                break Label_0203_1;
                            }
                        }
                    }
                    final boolean b2;
                    final boolean flag3 = b2;
                    final boolean flag4 = (((BlockBehaviour.BlockStateBase)blockState).tagFlag & 0xC0) != 0x0 && this.collidedWithFluid(blockState.getFluidState(), pos, from, to);
                    if ((flag3 || flag4) && visited.add(pos.asLong())) {
                        if (flag3) {
                            try {
                                final boolean flag5 = flag || aabb.intersects(pos);
                                stepBasedCollector.advanceStep(index, pos);
                                blockState.entityInside(this.level(), pos, this, stepBasedCollector, flag5);
                                this.onInsideBlock(blockState);
                            }
                            catch (final Throwable var20) {
                                final CrashReport crashReport = CrashReport.forThrowable(var20, "Colliding entity with block");
                                final CrashReportCategory crashReportCategory = crashReport.addCategory("Block being collided with");
                                CrashReportCategory.populateBlockDetails(crashReportCategory, this.level(), pos, blockState);
                                final CrashReportCategory crashReportCategory2 = crashReport.addCategory("Entity being checked for collision");
                                this.fillCrashReportCategory(crashReportCategory2);
                                throw new ReportedException(crashReport);
                            }
                        }
                        if (flag4) {
                            stepBasedCollector.advanceStep(index, pos);
                            blockState.getFluidState().entityInside(this.level(), pos, this, stepBasedCollector);
                        }
                        if (flag1) {
                            this.debugBlockIntersection((ServerLevel)this.level(), pos.immutable(), flag3, flag4);
                        }
                        return true;
                    }
                    else {
                        return true;
                    }
                }
            }
        });
        return atomicInteger.get() + 1;
    }
    
    private void debugBlockIntersection(final ServerLevel level, final BlockPos pos, final boolean inBlock, final boolean inFluid) {
        DebugEntityBlockIntersection debugEntityBlockIntersection;
        if (inFluid) {
            debugEntityBlockIntersection = DebugEntityBlockIntersection.IN_FLUID;
        }
        else if (inBlock) {
            debugEntityBlockIntersection = DebugEntityBlockIntersection.IN_BLOCK;
        }
        else {
            debugEntityBlockIntersection = DebugEntityBlockIntersection.IN_AIR;
        }
        level.debugSynchronizers().sendBlockValue(pos, DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS, debugEntityBlockIntersection);
    }
    
    public boolean collidedWithFluid(final FluidState fluid, final BlockPos pos, final Vec3 from, final Vec3 to) {
        final AABB aabb = fluid.getAABB(this.level(), pos);
        return aabb != null && this.collidedWithShapeMovingFrom(from, to, aabb);
    }
    
    public boolean collidedWithShapeMovingFrom(final Vec3 from, final Vec3 to, final List<AABB> boxes) {
        final AABB aabb = this.makeBoundingBox(from);
        final Vec3 vec3 = to.subtract(from);
        return aabb.collidedAlongVector(vec3, boxes);
    }
    
    public final boolean collidedWithShapeMovingFrom(final Vec3 from, final Vec3 to, final AABB boxes) {
        final AABB aabb = this.makeBoundingBox(from);
        final Vec3 vec3 = to.subtract(from);
        return aabb.collidedAlongVector(vec3, boxes);
    }
    
    public final boolean collidedWithShapeMovingFrom(final Vec3 from, final Vec3 to, final VoxelShape boxes) {
        final AABB aabb = this.makeBoundingBox(from);
        final Vec3 vec3 = to.subtract(from);
        final AABB box = boxes.moonrise$getSingleAABBRepresentation();
        return (box != null) ? aabb.collidedAlongVector(vec3, box) : aabb.collidedAlongVector(vec3, boxes.toAabbs());
    }
    
    protected void onInsideBlock(final BlockState state) {
    }
    
    public BlockPos adjustSpawnLocation(final ServerLevel level, final BlockPos pos) {
        final BlockPos blockPos = level.getRespawnData().pos();
        final Vec3 center = blockPos.getCenter();
        final int i = level.getChunkAt(blockPos).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos.getX(), blockPos.getZ()) + 1;
        return BlockPos.containing(center.x, i, center.z);
    }
    
    public void gameEvent(final Holder<GameEvent> gameEvent, final Entity entity) {
        if (!UniverseConfig.disableWardenSpawnTracking) {
            this.level().gameEvent(entity, gameEvent, this.position);
        }
    }
    
    public void gameEvent(final Holder<GameEvent> gameEvent) {
        this.gameEvent(gameEvent, this);
    }
    
    private void walkingStepSound(final BlockPos pos, final BlockState state) {
        this.playStepSound(pos, state);
        if (this.shouldPlayAmethystStepSound(state)) {
            this.playAmethystStepSound();
        }
    }
    
    protected void waterSwimSound() {
        final Entity entity = Objects.requireNonNullElse(this.getControllingPassenger(), this);
        final float f = (entity == this) ? 0.35f : 0.4f;
        final Vec3 deltaMovement = entity.getDeltaMovement();
        final float min = Math.min(1.0f, (float)Math.sqrt(deltaMovement.x * deltaMovement.x * 0.20000000298023224 + deltaMovement.y * deltaMovement.y + deltaMovement.z * deltaMovement.z * 0.20000000298023224) * f);
        this.playSwimSound(min);
    }
    
    protected BlockPos getPrimaryStepSoundBlockPos(final BlockPos pos) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = this.level().getBlockState(blockPos);
        return (!blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) && !blockState.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) ? pos : blockPos;
    }
    
    protected void playCombinationStepSounds(final BlockState primaryState, final BlockState secondaryState) {
        final SoundType soundType = primaryState.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getPitch());
        this.playMuffledStepSound(secondaryState);
    }
    
    protected void playMuffledStepSound(final BlockState state) {
        final SoundType soundType = state.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.05f, soundType.getPitch() * 0.8f);
    }
    
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        final SoundType soundType = state.getSoundType();
        this.playSound(soundType.getStepSound(), soundType.getVolume() * 0.15f, soundType.getPitch());
    }
    
    private boolean shouldPlayAmethystStepSound(final BlockState state) {
        return state.is(BlockTags.CRYSTAL_SOUND_BLOCKS) && this.tickCount >= this.lastCrystalSoundPlayTick + 20;
    }
    
    private void playAmethystStepSound() {
        this.crystalSoundIntensity *= (float)Math.pow(0.997, this.tickCount - this.lastCrystalSoundPlayTick);
        this.crystalSoundIntensity = Math.min(1.0f, this.crystalSoundIntensity + 0.07f);
        final float f = 0.5f + this.crystalSoundIntensity * this.random.nextFloat() * 1.2f;
        final float f2 = 0.1f + this.crystalSoundIntensity * 1.2f;
        this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, f2, f);
        this.lastCrystalSoundPlayTick = this.tickCount;
    }
    
    protected void playSwimSound(final float volume) {
        this.playSound(this.getSwimSound(), volume, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
    }
    
    protected void onFlap() {
    }
    
    protected boolean isFlapping() {
        return false;
    }
    
    public void playSound(final SoundEvent sound, final float volume, final float pitch) {
        if (!this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, this.getSoundSource(), volume, pitch);
        }
    }
    
    public void playSound(final SoundEvent sound) {
        if (!this.isSilent()) {
            this.playSound(sound, 1.0f, 1.0f);
        }
    }
    
    public boolean isSilent() {
        return this.entityData.get(Entity.DATA_SILENT);
    }
    
    public void setSilent(final boolean isSilent) {
        this.entityData.set(Entity.DATA_SILENT, isSilent);
    }
    
    public boolean isNoGravity() {
        return this.entityData.get(Entity.DATA_NO_GRAVITY);
    }
    
    public void setNoGravity(final boolean noGravity) {
        this.entityData.set(Entity.DATA_NO_GRAVITY, noGravity);
    }
    
    protected double getDefaultGravity() {
        return 0.0;
    }
    
    public final double getGravity() {
        return this.isNoGravity() ? 0.0 : this.getDefaultGravity();
    }
    
    protected void applyGravity() {
        final double gravity = this.getGravity();
        if (gravity != 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -gravity, 0.0));
        }
    }
    
    protected MovementEmission getMovementEmission() {
        return MovementEmission.ALL;
    }
    
    public boolean dampensVibrations() {
        return false;
    }
    
    public final void doCheckFallDamage(final double x, final double y, final double z, final boolean onGround) {
        if (!this.touchingUnloadedChunk()) {
            this.checkSupportingBlock(onGround, new Vec3(x, y, z));
            final BlockPos onPosLegacy = this.getOnPosLegacy();
            final BlockState blockState = this.level().getBlockState(onPosLegacy);
            this.checkFallDamage(y, onGround, blockState, onPosLegacy);
        }
    }
    
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
        if (!this.isInWater() && y < 0.0) {
            this.fallDistance -= (float)y;
        }
        if (onGround) {
            if (this.fallDistance > 0.0) {
                state.getBlock().fallOn(this.level(), state, pos, this, this.fallDistance);
                this.level().gameEvent(GameEvent.HIT_GROUND, this.position, GameEvent.Context.of(this, this.mainSupportingBlockPos.map(supportingPos -> this.level().getBlockState(supportingPos)).orElse(state)));
            }
            this.resetFallDistance();
        }
    }
    
    public boolean fireImmune() {
        return this.fireImmune;
    }
    
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (this.type.is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
            return false;
        }
        this.propagateFallToPassengers(fallDistance, damageMultiplier, damageSource);
        return false;
    }
    
    protected void propagateFallToPassengers(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (this.isVehicle()) {
            for (final Entity entity : this.getPassengers()) {
                entity.causeFallDamage(fallDistance, damageMultiplier, damageSource);
            }
        }
    }
    
    public boolean isInWater() {
        return this.wasTouchingWater;
    }
    
    public boolean isInRain() {
        if (this.tickCount - this.lastRainCheck < 20) {
            return this.lastRainCheckResult;
        }
        this.lastRainCheck = this.tickCount;
        if (!this.level.hasSkyLight) {
            return this.lastRainCheckResult = false;
        }
        final BlockPos blockPos = this.blockPosition();
        return this.lastRainCheckResult = (this.level.isRainingAt(blockPos) || this.level.isRainingAt(BlockPos.containing(blockPos.getX(), this.getBoundingBox().maxY, blockPos.getZ())));
    }
    
    public boolean isInWaterOrRain() {
        return this.isInWater() || this.isInRain();
    }
    
    public boolean isInLiquid() {
        return this.isInWater() || this.isInLava();
    }
    
    public boolean isUnderWater() {
        return this.wasEyeInWater && this.isInWater();
    }
    
    public boolean isInShallowWater() {
        return this.isInWater() && !this.isUnderWater();
    }
    
    public boolean isInClouds() {
        if (ARGB.alpha(this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_COLOR, this.position())) == 0) {
            return false;
        }
        final float value = this.level.environmentAttributes().getValue(EnvironmentAttributes.CLOUD_HEIGHT, this.position());
        if (this.getY() + this.getBbHeight() < value) {
            return false;
        }
        final float f = value + 4.0f;
        return this.getY() <= f;
    }
    
    public void updateSwimming() {
    }
    
    protected boolean updateInWaterStateAndDoFluidPushing() {
        this.lavaHeight = 0.0;
        this.waterHeight = 0.0;
        this.updateInWaterStateAndDoWaterCurrentPushing();
        final double d = this.level.environmentAttributes().getDimensionValue(EnvironmentAttributes.FAST_LAVA) ? 0.007 : 0.0023333333333333335;
        final boolean flag = this.updateFluidHeightAndDoFluidPushing(FluidTags.LAVA, d);
        return this.isInWater() || flag;
    }
    
    void updateInWaterStateAndDoWaterCurrentPushing() {
        final Entity vehicle = this.getVehicle();
        if (vehicle instanceof final AbstractBoat abstractBoat) {
            if (!abstractBoat.isUnderWater()) {
                this.wasTouchingWater = false;
                return;
            }
        }
        if (this.updateFluidHeightAndDoFluidPushing(FluidTags.WATER, 0.014)) {
            if (!this.wasTouchingWater && !this.firstTick) {
                this.doWaterSplashEffect();
            }
            this.resetFallDistance();
            this.wasTouchingWater = true;
        }
        else {
            this.wasTouchingWater = false;
        }
    }
    
    public void updateFluidOnEyes() {
        this.wasEyeInWater = this.isEyeInWater;
        this.isEyeInWater = false;
        this.isEyeInLava = false;
        final double eyeY = this.getEyeY();
        final Entity vehicle = this.getVehicle();
        if (vehicle instanceof final AbstractBoat abstractBoat) {
            if (!abstractBoat.isUnderWater() && abstractBoat.getBoundingBox().maxY >= eyeY && abstractBoat.getBoundingBox().minY <= eyeY) {
                return;
            }
        }
        final BlockPos blockPos = this.getEyeBlockPos();
        final FluidState fluidState = this.level().getFluidState(blockPos);
        final double d = blockPos.getY() + fluidState.getHeight(this.level(), blockPos);
        if (d > eyeY) {
            if (fluidState.isWater()) {
                this.isEyeInWater = true;
            }
            else {
                this.isEyeInLava = true;
            }
        }
    }
    
    protected void doWaterSplashEffect() {
        if (!UniverseConfig.disableWaterSplashParticles) {
            final Entity entity = Objects.requireNonNullElse(this.getControllingPassenger(), this);
            final float f = (entity == this) ? 0.2f : 0.9f;
            final Vec3 deltaMovement = entity.getDeltaMovement();
            final float min = Math.min(1.0f, (float)Math.sqrt(deltaMovement.x * deltaMovement.x * 0.20000000298023224 + deltaMovement.y * deltaMovement.y + deltaMovement.z * deltaMovement.z * 0.20000000298023224) * f);
            if (min < 0.25f) {
                this.playSound(this.getSwimSplashSound(), min, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
            }
            else {
                this.playSound(this.getSwimHighSpeedSplashSound(), min, 1.0f + (this.random.nextFloat() - this.random.nextFloat()) * 0.4f);
            }
            final float f2 = (float)Mth.floor(this.getY());
            for (int i = 0; i < 1.0f + this.dimensions.width() * 20.0f; ++i) {
                final double d = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
                final double d2 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
                this.level().addParticle(ParticleTypes.BUBBLE, this.getX() + d, f2 + 1.0f, this.getZ() + d2, deltaMovement.x, deltaMovement.y - this.random.nextDouble() * 0.20000000298023224, deltaMovement.z);
            }
            for (int i = 0; i < 1.0f + this.dimensions.width() * 20.0f; ++i) {
                final double d = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
                final double d2 = (this.random.nextDouble() * 2.0 - 1.0) * this.dimensions.width();
                this.level().addParticle(ParticleTypes.SPLASH, this.getX() + d, f2 + 1.0f, this.getZ() + d2, deltaMovement.x, deltaMovement.y, deltaMovement.z);
            }
        }
        this.gameEvent(GameEvent.SPLASH);
    }
    
    @Deprecated
    protected BlockState getBlockStateOnLegacy() {
        return this.level().getBlockState(this.getOnPosLegacy());
    }
    
    public BlockState getBlockStateOn() {
        return this.level().getBlockState(this.getOnPos());
    }
    
    public boolean canSpawnSprintParticle() {
        return this.isSprinting() && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive();
    }
    
    protected void spawnSprintParticle() {
        final BlockPos onPosLegacy = this.getOnPosLegacy();
        final BlockState blockState = this.level().getBlockState(onPosLegacy);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            final BlockPos blockPos = this.blockPosition();
            double d = this.getX() + (this.random.nextDouble() - 0.5) * this.dimensions.width();
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5) * this.dimensions.width();
            if (blockPos.getX() != onPosLegacy.getX()) {
                d = Mth.clamp(d, onPosLegacy.getX(), onPosLegacy.getX() + 1.0);
            }
            if (blockPos.getZ() != onPosLegacy.getZ()) {
                d2 = Mth.clamp(d2, onPosLegacy.getZ(), onPosLegacy.getZ() + 1.0);
            }
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), d, this.getY() + 0.1, d2, deltaMovement.x * -4.0, 1.5, deltaMovement.z * -4.0);
        }
    }
    
    public boolean isEyeInFluid(final TagKey<Fluid> fluidTag) {
        return (fluidTag == FluidTags.WATER) ? this.isEyeInWater : this.isEyeInLava;
    }
    
    public boolean isInLava() {
        return !this.firstTick && this.lavaHeight > 0.0;
    }
    
    public void moveRelative(final float amount, final Vec3 relative) {
        final Vec3 inputVector = getInputVector(relative, amount, this.getYRot());
        this.setDeltaMovement(this.getDeltaMovement().add(inputVector));
    }
    
    public BlockPos getEyeBlockPos() {
        if (this.cachedPos != this.position) {
            final double eyeY = this.getEyeY();
            final int x = Mth.floor(this.getX());
            final int y = Mth.floor(eyeY);
            final int z = Mth.floor(this.getZ());
            final BlockPos o = this.cachedEyePos;
            if (o.getX() != x || o.getY() != y || o.getZ() != z) {
                this.cachedEyePos = new BlockPos(x, y, z);
            }
            this.cachedPos = this.position;
        }
        return this.cachedEyePos;
    }
    
    protected static Vec3 getInputVector(final Vec3 relative, final float motionScaler, final float facing) {
        final double d = relative.lengthSqr();
        if (d < 1.0E-7) {
            return Vec3.ZERO;
        }
        final Vec3 vec3 = ((d > 1.0) ? relative.normalize() : relative).scale(motionScaler);
        final float sin = Mth.sin(facing * 0.017453292f);
        final float cos = Mth.cos(facing * 0.017453292f);
        return new Vec3(vec3.x * cos - vec3.z * sin, vec3.y, vec3.z * cos + vec3.x * sin);
    }
    
    @Deprecated
    public float getLightLevelDependentMagicValue() {
        return this.level().hasChunkAt(this.getBlockX(), this.getBlockZ()) ? this.level().getLightLevelDependentMagicValue(this.getEyeBlockPos()) : 0.0f;
    }
    
    public void absSnapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        this.absSnapTo(x, y, z);
        this.absSnapRotationTo(yRot, xRot);
    }
    
    public void absSnapRotationTo(final float yRot, final float xRot) {
        this.setYRot(yRot % 360.0f);
        this.setXRot(Mth.clamp(xRot, -90.0f, 90.0f) % 360.0f);
        this.yRotO = this.getYRot();
        this.xRotO = this.getXRot();
        this.setYHeadRot(yRot);
    }
    
    public void absSnapTo(final double x, final double y, final double z) {
        final double d = Mth.clamp(x, -3.0E7, 3.0E7);
        final double d2 = Mth.clamp(z, -3.0E7, 3.0E7);
        this.setPos(this.xo = d, this.yo = y, this.zo = d2);
        if (this.valid) {
            this.level.getChunk((int)Math.floor(this.getX()) >> 4, (int)Math.floor(this.getZ()) >> 4);
        }
    }
    
    public void snapTo(final Vec3 pos) {
        this.snapTo(pos.x, pos.y, pos.z);
    }
    
    public void snapTo(final double x, final double y, final double z) {
        this.snapTo(x, y, z, this.getYRot(), this.getXRot());
    }
    
    public void snapTo(final BlockPos pos, final float yRot, final float xRot) {
        this.snapTo(pos.getBottomCenter(), yRot, xRot);
    }
    
    public void snapTo(final Vec3 pos, final float yRot, final float xRot) {
        this.snapTo(pos.x, pos.y, pos.z, yRot, xRot);
    }
    
    public void snapTo(final double x, final double y, final double z, final float yRot, final float xRot) {
        this.setPosRaw(x, y, z);
        this.setYRot(yRot);
        this.setXRot(xRot);
        this.setOldPosAndRot();
        this.reapplyPosition();
        this.setYHeadRot(yRot);
    }
    
    public final void setOldPosAndRot() {
        this.setOldPos();
        this.setOldRot();
    }
    
    public final void setOldPosAndRot(final Vec3 pos, final float yRot, final float xRot) {
        this.setOldPos(pos);
        this.setOldRot(yRot, xRot);
    }
    
    protected void setOldPos() {
        this.setOldPos(this.positionX, this.positionY, this.positionZ);
    }
    
    public void setOldRot() {
        this.setOldRot(this.getYRot(), this.getXRot());
    }
    
    private void setOldPos(final Vec3 pos) {
        this.setOldPos(pos.x, pos.y, pos.z);
    }
    
    private void setOldPos(final double x, final double y, final double z) {
        this.xOld = x;
        this.xo = x;
        this.yOld = y;
        this.yo = y;
        this.zOld = z;
        this.zo = z;
    }
    
    private void setOldRot(final float yRot, final float xRot) {
        this.yRotO = yRot;
        this.xRotO = xRot;
    }
    
    public final Vec3 oldPosition() {
        return new Vec3(this.xOld, this.yOld, this.zOld);
    }
    
    public float distanceTo(final Entity entity) {
        final double f = this.positionX - entity.positionX;
        final double f2 = this.positionY - entity.positionY;
        final double f3 = this.positionZ - entity.positionZ;
        return (float)Math.sqrt(f * f + f2 * f2 + f3 * f3);
    }
    
    public double distanceToSqr(final double x, final double y, final double z) {
        final double d = this.positionX - x;
        final double d2 = this.positionY - y;
        final double d3 = this.positionZ - z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public double distanceToSqr(final Entity entity) {
        final double d = this.positionX - entity.positionX;
        final double d2 = this.positionY - entity.positionY;
        final double d3 = this.positionZ - entity.positionZ;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public double distanceToSqr(final Vec3 pos) {
        final double d = this.positionX - pos.x;
        final double d2 = this.positionY - pos.y;
        final double d3 = this.positionZ - pos.z;
        return d * d + d2 * d2 + d3 * d3;
    }
    
    public void playerTouch(final Player player) {
    }
    
    public void push(final Entity entity) {
        if (!entity.noPhysics && !this.noPhysics && !this.isPassengerOfSameVehicle(entity)) {
            if (this.level.paperConfig().collisions.onlyPlayersCollide && !(entity instanceof ServerPlayer) && !(this instanceof ServerPlayer)) {
                return;
            }
            double d = entity.getX() - this.getX();
            double d2 = entity.getZ() - this.getZ();
            double max = Mth.absMax(d, d2);
            if (max >= 0.009999999776482582) {
                max = Math.sqrt(max);
                d /= max;
                d2 /= max;
                double d3 = 1.0 / max;
                if (d3 > 1.0) {
                    d3 = 1.0;
                }
                d *= d3;
                d2 *= d3;
                d *= 0.05000000074505806;
                d2 *= 0.05000000074505806;
                if (!this.isVehicle() && this.isPushable()) {
                    this.push(-d, 0.0, -d2);
                }
                if (!entity.isVehicle() && entity.isPushable()) {
                    entity.push(d, 0.0, d2);
                }
            }
        }
    }
    
    public void push(final Vec3 vector) {
        if (vector.isFinite()) {
            this.push(vector.x, vector.y, vector.z);
        }
    }
    
    public void push(final double x, final double y, final double z) {
        this.push(x, y, z, null);
    }
    
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
        if (Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z)) {
            Vector delta = new Vector(x, y, z);
            if (pushingEntity != null) {
                final EntityPushedByEntityAttackEvent event = new EntityPushedByEntityAttackEvent(this.getBukkitEntity(), EntityKnockbackEvent.Cause.PUSH, pushingEntity.getBukkitEntity(), delta);
                if (!event.callEvent()) {
                    return;
                }
                delta = event.getKnockback();
            }
            this.setDeltaMovement(this.getDeltaMovement().add(delta.getX(), delta.getY(), delta.getZ()));
            this.needsSync = true;
            this.justExploded = true;
        }
    }
    
    public boolean movedHorizontally() {
        return this.horizontalCollision || this.justExploded || this.deltaMovement.x != 0.0 || this.deltaMovement.z != 0.0;
    }
    
    protected void markHurt() {
        this.hurtMarked = true;
    }
    
    @Deprecated
    public final void hurt(final DamageSource damageSource, final float amount) {
        final Level level = this.level;
        if (level instanceof final ServerLevel serverLevel) {
            this.hurtServer(serverLevel, damageSource, amount);
        }
    }
    
    @Deprecated
    public final boolean hurtOrSimulate(final DamageSource damageSource, final float amount) {
        final Level level = this.level;
        boolean b;
        if (level instanceof final ServerLevel serverLevel) {
            b = this.hurtServer(serverLevel, damageSource, amount);
        }
        else {
            b = this.hurtClient(damageSource);
        }
        return b;
    }
    
    public abstract boolean hurtServer(final ServerLevel p0, final DamageSource p1, final float p2);
    
    public boolean hurtClient(final DamageSource damageSource) {
        return false;
    }
    
    public final Vec3 getViewVector(final float partialTick) {
        return this.calculateViewVector(this.getViewXRot(partialTick), this.getViewYRot(partialTick));
    }
    
    public Direction getNearestViewDirection() {
        return Direction.getApproximateNearest(this.getViewVector(1.0f));
    }
    
    public float getViewXRot(final float partialTick) {
        return this.getXRot(partialTick);
    }
    
    public float getViewYRot(final float partialTick) {
        return this.getYRot(partialTick);
    }
    
    public float getXRot(final float partialTick) {
        return (partialTick == 1.0f) ? this.getXRot() : Mth.lerp(partialTick, this.xRotO, this.getXRot());
    }
    
    public float getYRot(final float partialTick) {
        return (partialTick == 1.0f) ? this.getYRot() : Mth.rotLerp(partialTick, this.yRotO, this.getYRot());
    }
    
    public final Vec3 calculateViewVector(final float xRot, final float yRot) {
        final float f = xRot * 0.017453292f;
        final float f2 = -yRot * 0.017453292f;
        final float cos = Mth.cos(f2);
        final float sin = Mth.sin(f2);
        final float cos2 = Mth.cos(f);
        final float sin2 = Mth.sin(f);
        return new Vec3(sin * cos2, -sin2, cos * cos2);
    }
    
    public final Vec3 getUpVector(final float partialTick) {
        return this.calculateUpVector(this.getViewXRot(partialTick), this.getViewYRot(partialTick));
    }
    
    protected final Vec3 calculateUpVector(final float xRot, final float yRot) {
        return this.calculateViewVector(xRot - 90.0f, yRot);
    }
    
    public final Vec3 getEyePosition() {
        return new Vec3(this.getX(), this.getEyeY(), this.getZ());
    }
    
    public final Vec3 getEyePosition(final float partialTick) {
        final double d = Mth.lerp(partialTick, this.xo, this.getX());
        final double d2 = Mth.lerp(partialTick, this.yo, this.getY()) + this.getEyeHeight();
        final double d3 = Mth.lerp(partialTick, this.zo, this.getZ());
        return new Vec3(d, d2, d3);
    }
    
    public Vec3 getLightProbePosition(final float partialTick) {
        return this.getEyePosition(partialTick);
    }
    
    public final Vec3 getPosition(final float partialTick) {
        final double d = Mth.lerp(partialTick, this.xo, this.getX());
        final double d2 = Mth.lerp(partialTick, this.yo, this.getY());
        final double d3 = Mth.lerp(partialTick, this.zo, this.getZ());
        return new Vec3(d, d2, d3);
    }
    
    public HitResult pick(final double hitDistance, final float partialTick, final boolean hitFluids) {
        final Vec3 eyePosition = this.getEyePosition(partialTick);
        final Vec3 viewVector = this.getViewVector(partialTick);
        final Vec3 vec3 = eyePosition.add(viewVector.x * hitDistance, viewVector.y * hitDistance, viewVector.z * hitDistance);
        return this.level().clip(new ClipContext(eyePosition, vec3, ClipContext.Block.OUTLINE, hitFluids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, this));
    }
    
    public boolean canBeHitByProjectile() {
        return this.isAlive() && this.isPickable();
    }
    
    public boolean isPickable() {
        return false;
    }
    
    public boolean isPushable() {
        return this.isCollidable(false);
    }
    
    public boolean isCollidable(final boolean ignoreClimbing) {
        return false;
    }
    
    public boolean canCollideWithBukkit(final Entity entity) {
        return this.isPushable();
    }
    
    public void awardKillScore(final Entity entity, final DamageSource damageSource) {
        if (entity instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.ENTITY_KILLED_PLAYER.trigger(serverPlayer, this, damageSource);
        }
    }
    
    public boolean shouldRender(final double x, final double y, final double z) {
        final double d = this.getX() - x;
        final double d2 = this.getY() - y;
        final double d3 = this.getZ() - z;
        final double d4 = d * d + d2 * d2 + d3 * d3;
        return this.shouldRenderAtSqrDistance(d4);
    }
    
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double size = this.getBoundingBox().getSize();
        if (Double.isNaN(size)) {
            size = 1.0;
        }
        size *= 64.0 * Entity.viewScale;
        return distance < size * size;
    }
    
    public boolean saveAsPassenger(final ValueOutput output) {
        return this.saveAsPassenger(output, true, false, false);
    }
    
    public boolean saveAsPassenger(final ValueOutput output, final boolean includeAll, final boolean includeNonSaveable, final boolean forceSerialization) {
        if (this.removalReason != null && !this.removalReason.shouldSave() && !forceSerialization) {
            return false;
        }
        final String encodeId = this.getEncodeId(includeNonSaveable);
        if ((!this.persist && !forceSerialization) || encodeId == null) {
            return false;
        }
        output.putString("id", encodeId);
        this.saveWithoutId(output, includeAll, includeNonSaveable, forceSerialization);
        return true;
    }
    
    public boolean save(final ValueOutput output) {
        return !this.isPassenger() && this.saveAsPassenger(output);
    }
    
    public void saveWithoutId(final ValueOutput output) {
        this.saveWithoutId(output, true, false, false);
    }
    
    public void saveWithoutId(final ValueOutput output, final boolean includeAll, final boolean includeNonSaveable, final boolean forceSerialization) {
        try {
            if (includeAll) {
                if (this.vehicle != null) {
                    output.store("Pos", Vec3.CODEC, new Vec3(this.vehicle.getX(), this.getY(), this.vehicle.getZ()));
                }
                else {
                    output.store("Pos", Vec3.CODEC, this.position());
                }
            }
            output.store("Motion", Vec3.CODEC, this.getDeltaMovement());
            if (Float.isNaN(this.yRot)) {
                this.yRot = 0.0f;
            }
            if (Float.isNaN(this.xRot)) {
                this.xRot = 0.0f;
            }
            output.store("Rotation", Vec2.CODEC, new Vec2(this.getYRot(), this.getXRot()));
            output.putDouble("fall_distance", this.fallDistance);
            output.putShort("Fire", (short)this.remainingFireTicks);
            output.putShort("Air", (short)this.getAirSupply());
            output.putBoolean("OnGround", this.onGround());
            output.putBoolean("Invulnerable", this.invulnerable);
            output.putInt("PortalCooldown", this.portalCooldown);
            if (includeAll) {
                output.store("UUID", UUIDUtil.CODEC, this.getUUID());
                output.putLong("WorldUUIDLeast", this.level.getWorld().getUID().getLeastSignificantBits());
                output.putLong("WorldUUIDMost", this.level.getWorld().getUID().getMostSignificantBits());
            }
            output.putInt("Bukkit.updateLevel", 2);
            if (!this.persist) {
                output.putBoolean("Bukkit.persist", this.persist);
            }
            if (!this.visibleByDefault) {
                output.putBoolean("Bukkit.visibleByDefault", this.visibleByDefault);
            }
            if (this.persistentInvisibility) {
                output.putBoolean("Bukkit.invisible", this.persistentInvisibility);
            }
            if (this.maxAirTicks != this.getDefaultMaxAirSupply()) {
                output.putInt("Bukkit.MaxAirSupply", this.getMaxAirSupply());
            }
            output.putInt("Spigot.ticksLived", this.totalEntityAge);
            output.storeNullable("CustomName", ComponentSerialization.CODEC, this.getCustomName());
            if (this.isCustomNameVisible()) {
                output.putBoolean("CustomNameVisible", this.isCustomNameVisible());
            }
            if (this.isSilent()) {
                output.putBoolean("Silent", this.isSilent());
            }
            if (this.isNoGravity()) {
                output.putBoolean("NoGravity", this.isNoGravity());
            }
            if (this.hasGlowingTag) {
                output.putBoolean("Glowing", true);
            }
            final int ticksFrozen = this.getTicksFrozen();
            if (ticksFrozen > 0) {
                output.putInt("TicksFrozen", this.getTicksFrozen());
            }
            if (this.visualFire.equals(TriState.TRUE)) {
                output.putBoolean("HasVisualFire", true);
            }
            if (this.visualFire != TriState.NOT_SET) {
                output.putString("Paper.FireOverride", this.visualFire.name());
            }
            if (!this.tags.isEmpty()) {
                output.store("Tags", Entity.TAG_LIST_CODEC, List.copyOf((Collection<? extends String>)this.tags));
            }
            if (!this.customData.isEmpty()) {
                output.store("data", CustomData.CODEC, this.customData);
            }
            this.addAdditionalSaveData(output, includeAll);
            if (this.isVehicle()) {
                final ValueOutput.ValueOutputList valueOutputList = output.childrenList("Passengers");
                for (final Entity entity : this.getPassengers()) {
                    final ValueOutput valueOutput = valueOutputList.addChild();
                    if (!entity.saveAsPassenger(valueOutput, includeAll, includeNonSaveable, forceSerialization)) {
                        valueOutputList.discardLast();
                    }
                }
                if (valueOutputList.isEmpty()) {
                    output.discard("Passengers");
                }
            }
            if (this.bukkitEntity != null) {
                this.bukkitEntity.storeBukkitValues(output);
            }
            if (this.origin != null) {
                final UUID originWorld = (this.originWorld != null) ? this.originWorld : ((this.level != null) ? this.level.getWorld().getUID() : null);
                if (originWorld != null) {
                    output.store("Paper.OriginWorld", UUIDUtil.CODEC, originWorld);
                }
                output.store("Paper.Origin", Vec3.CODEC, this.origin);
            }
            if (this.spawnReason != null) {
                output.putString("Paper.SpawnReason", this.spawnReason.name());
            }
            if (this.spawnedViaMobSpawner) {
                output.putBoolean("Paper.FromMobSpawner", true);
            }
            if (this.fromNetherPortal) {
                output.putBoolean("Paper.FromNetherPortal", true);
            }
            if (this.freezeLocked) {
                output.putBoolean("Paper.FreezeLock", true);
            }
        }
        catch (final Throwable var7) {
            final CrashReport crashReport = CrashReport.forThrowable(var7, "Saving entity NBT");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being saved");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }
    
    public void load(final ValueInput input) {
        try {
            final Vec3 vec3 = input.read("Pos", Vec3.CODEC).orElse(Vec3.ZERO);
            final Vec3 vec4 = input.read("Motion", Vec3.CODEC).orElse(Vec3.ZERO);
            final Vec2 vec5 = input.read("Rotation", Vec2.CODEC).orElse(Vec2.ZERO);
            this.setDeltaMovement((Math.abs(vec4.x) > 10.0) ? 0.0 : vec4.x, (Math.abs(vec4.y) > 10.0) ? 0.0 : vec4.y, (Math.abs(vec4.z) > 10.0) ? 0.0 : vec4.z);
            this.needsSync = true;
            final double d = 3.0000512E7;
            this.setPosRaw(Mth.clamp(vec3.x, -3.0000512E7, 3.0000512E7), Mth.clamp(vec3.y, -2.0E7, 2.0E7), Mth.clamp(vec3.z, -3.0000512E7, 3.0000512E7));
            this.setYRot(vec5.x);
            this.setXRot(vec5.y);
            this.setOldPosAndRot();
            this.setYHeadRot(this.getYRot());
            this.setYBodyRot(this.getYRot());
            this.fallDistance = input.getDoubleOr("fall_distance", 0.0);
            this.remainingFireTicks = input.getShortOr("Fire", (short)0);
            this.setAirSupply(input.getIntOr("Air", this.getMaxAirSupply()));
            this.onGround = input.getBooleanOr("OnGround", false);
            this.invulnerable = input.getBooleanOr("Invulnerable", false);
            this.portalCooldown = input.getIntOr("PortalCooldown", 0);
            input.read("UUID", UUIDUtil.CODEC).ifPresent(uuid -> {
                this.uuid = uuid;
                this.stringUUID = this.uuid.toString();
                this.uuidHash = uuid.hashCode();
                return;
            });
            if (!Double.isFinite(this.getX()) || !Double.isFinite(this.getY()) || !Double.isFinite(this.getZ())) {
                throw new IllegalStateException("Entity has invalid position");
            }
            if (!Double.isFinite(this.getYRot()) || !Double.isFinite(this.getXRot())) {
                throw new IllegalStateException("Entity has invalid rotation");
            }
            this.reapplyPosition();
            this.setRot(this.getYRot(), this.getXRot());
            this.setCustomName(input.read("CustomName", ComponentSerialization.CODEC).orElse(null));
            this.setCustomNameVisible(input.getBooleanOr("CustomNameVisible", false));
            this.setSilent(input.getBooleanOr("Silent", false));
            this.setNoGravity(input.getBooleanOr("NoGravity", false));
            this.setGlowingTag(input.getBooleanOr("Glowing", false));
            this.setTicksFrozen(input.getIntOr("TicksFrozen", 0));
            input.getString("Paper.FireOverride").ifPresentOrElse(override -> {
                try {
                    this.visualFire = TriState.valueOf(override);
                }
                catch (final Exception ignored) {
                    Entity.LOGGER.error("Unknown fire override {} for {}", override, this);
                }
                return;
            }, () -> this.visualFire = input.read("HasVisualFire", Codec.BOOL).map((Function<? super Boolean, ? extends TriState>)TriState::byBoolean).orElse(TriState.NOT_SET));
            this.customData = input.read("data", CustomData.CODEC).orElse(CustomData.EMPTY);
            this.tags.clear();
            final Optional<List<String>> read = input.read("Tags", Entity.TAG_LIST_CODEC);
            final Set<String> tags = this.tags;
            Objects.requireNonNull(tags);
            read.ifPresent(tags::addAll);
            this.readAdditionalSaveData(input);
            if (this.repositionEntityAfterLoad()) {
                this.reapplyPosition();
            }
            if (this instanceof LivingEntity) {
                this.totalEntityAge = input.getIntOr("Spigot.ticksLived", 0);
            }
            this.persist = input.getBooleanOr("Bukkit.persist", true);
            this.visibleByDefault = input.getBooleanOr("Bukkit.visibleByDefault", true);
            this.maxAirTicks = input.getIntOr("Bukkit.MaxAirSupply", this.maxAirTicks);
            this.getBukkitEntity().readBukkitValues(input);
            input.read("Bukkit.invisible", Codec.BOOL).ifPresent(bukkitInvisible -> {
                this.setInvisible(bukkitInvisible);
                this.persistentInvisibility = bukkitInvisible;
                return;
            });
            final Optional<Vec3> originVec = input.read("Paper.Origin", Vec3.CODEC);
            if (originVec.isPresent()) {
                this.originWorld = input.read("Paper.OriginWorld", UUIDUtil.CODEC).orElse((this.level != null) ? this.level.getWorld().getUID() : null);
                this.origin = originVec.get();
            }
            this.spawnedViaMobSpawner = input.getBooleanOr("Paper.FromMobSpawner", false);
            this.fromNetherPortal = input.getBooleanOr("Paper.FromNetherPortal", false);
            input.getString("Paper.SpawnReason").ifPresent(spawnReasonName -> {
                try {
                    this.spawnReason = CreatureSpawnEvent.SpawnReason.valueOf(spawnReasonName);
                }
                catch (final Exception ignored2) {
                    Entity.LOGGER.error("Unknown SpawnReason " + spawnReasonName + " for " + String.valueOf(this));
                }
                return;
            });
            if (this.spawnReason == null) {
                if (this.spawnedViaMobSpawner) {
                    this.spawnReason = CreatureSpawnEvent.SpawnReason.SPAWNER;
                }
                else if (this instanceof Mob && (this instanceof Animal || this instanceof AbstractFish) && !((Mob)this).removeWhenFarAway(0.0) && !input.getBooleanOr("PersistenceRequired", false)) {
                    this.spawnReason = CreatureSpawnEvent.SpawnReason.NATURAL;
                }
            }
            if (this.spawnReason == null) {
                this.spawnReason = CreatureSpawnEvent.SpawnReason.DEFAULT;
            }
            this.freezeLocked = input.getBooleanOr("Paper.FreezeLock", false);
        }
        catch (final Throwable var7) {
            final CrashReport crashReport = CrashReport.forThrowable(var7, "Loading entity NBT");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being loaded");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }
    
    protected boolean repositionEntityAfterLoad() {
        return true;
    }
    
    public final String getEncodeId() {
        return this.getEncodeId(false);
    }
    
    public final String getEncodeId(final boolean includeNonSaveable) {
        final EntityType<?> type = this.getType();
        final Identifier key = EntityType.getKey(type);
        return (type.canSerialize() || includeNonSaveable) ? key.toString() : null;
    }
    
    protected abstract void readAdditionalSaveData(final ValueInput p0);
    
    protected void addAdditionalSaveData(final ValueOutput output, final boolean includeAll) {
        this.addAdditionalSaveData(output);
    }
    
    protected abstract void addAdditionalSaveData(final ValueOutput p0);
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemLike item) {
        return this.spawnAtLocation(level, new ItemStack(item), 0.0f);
    }
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack stack) {
        return this.spawnAtLocation(level, stack, 0.0f);
    }
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack stack, final Vec3 offset) {
        return this.spawnAtLocation(level, stack, offset, null);
    }
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack stack, final Vec3 offset, final Consumer<? super ItemEntity> delayedAddConsumer) {
        if (stack.isEmpty()) {
            return null;
        }
        if (this instanceof LivingEntity && !this.forceDrops) {
            ((LivingEntity)this).drops.add(new DefaultDrop(stack, itemStack -> {
                final ItemEntity itemEntity2 = new ItemEntity(this.level, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z, itemStack);
                itemEntity2.setDefaultPickUpDelay();
                this.level.addFreshEntity(itemEntity2);
                if (delayedAddConsumer != null) {
                    delayedAddConsumer.accept(itemEntity2);
                }
                return;
            }));
            return null;
        }
        final ItemEntity itemEntity = new ItemEntity(level, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z, stack);
        itemEntity.setDefaultPickUpDelay();
        return this.spawnAtLocation(level, itemEntity);
    }
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemEntity itemEntity) {
        final EntityDropItemEvent event = new EntityDropItemEvent(this.getBukkitEntity(), (Item)itemEntity.getBukkitEntity());
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return null;
        }
        level.addFreshEntity(itemEntity);
        return itemEntity;
    }
    
    public ItemEntity spawnAtLocation(final ServerLevel level, final ItemStack stack, final float yOffset) {
        return this.spawnAtLocation(level, stack, new Vec3(0.0, yOffset, 0.0));
    }
    
    public boolean isAlive() {
        return !this.isRemoved;
    }
    
    public boolean isInWall() {
        if (this.noPhysics) {
            return false;
        }
        final double reducedWith = this.dimensions.width() * 0.8f;
        final AABB boundingBox = AABB.ofSize(this.getEyePosition(), reducedWith, 1.0E-6, reducedWith);
        final Level world = this.level;
        if (CollisionUtil.isEmpty(boundingBox)) {
            return false;
        }
        final int minBlockX = Mth.floor(boundingBox.minX);
        final int minBlockY = Mth.floor(boundingBox.minY);
        final int minBlockZ = Mth.floor(boundingBox.minZ);
        final int maxBlockX = Mth.floor(boundingBox.maxX);
        final int maxBlockY = Mth.floor(boundingBox.maxY);
        final int maxBlockZ = Mth.floor(boundingBox.maxZ);
        final int minChunkX = minBlockX >> 4;
        final int minChunkY = minBlockY >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int maxChunkY = maxBlockY >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        final int minSection = WorldUtil.getMinSection(world);
        final ChunkSource chunkSource = world.getChunkSource();
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
            for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                final LevelChunkSection[] sections = chunkSource.getChunk(currChunkX, currChunkZ, ChunkStatus.FULL, true).getSections();
                for (int currChunkY = minChunkY; currChunkY <= maxChunkY; ++currChunkY) {
                    final int sectionIdx = currChunkY - minSection;
                    if (sectionIdx >= 0) {
                        if (sectionIdx < sections.length) {
                            final LevelChunkSection section = sections[sectionIdx];
                            if (!section.hasOnlyAir()) {
                                final PalettedContainer<BlockState> blocks = section.states;
                                final int minXIterate = (currChunkX == minChunkX) ? (minBlockX & 0xF) : 0;
                                final int maxXIterate = (currChunkX == maxChunkX) ? (maxBlockX & 0xF) : 15;
                                final int minZIterate = (currChunkZ == minChunkZ) ? (minBlockZ & 0xF) : 0;
                                final int maxZIterate = (currChunkZ == maxChunkZ) ? (maxBlockZ & 0xF) : 15;
                                final int minYIterate = (currChunkY == minChunkY) ? (minBlockY & 0xF) : 0;
                                for (int maxYIterate = (currChunkY == maxChunkY) ? (maxBlockY & 0xF) : 15, currY = minYIterate; currY <= maxYIterate; ++currY) {
                                    final int blockY = currY | currChunkY << 4;
                                    mutablePos.setY(blockY);
                                    for (int currZ = minZIterate; currZ <= maxZIterate; ++currZ) {
                                        final int blockZ = currZ | currChunkZ << 4;
                                        mutablePos.setZ(blockZ);
                                        for (int currX = minXIterate; currX <= maxXIterate; ++currX) {
                                            final int blockX = currX | currChunkX << 4;
                                            mutablePos.setX(blockX);
                                            final BlockState blockState = blocks.get(currX | currZ << 4 | currY << 8);
                                            if (!blockState.moonrise$emptyCollisionShape()) {
                                                if (blockState.isSuffocating(world, mutablePos)) {
                                                    final VoxelShape collisionShape = blockState.getCollisionShape(world, mutablePos);
                                                    if (!collisionShape.isEmpty()) {
                                                        final AABB toCollide = boundingBox.move(-blockX, -blockY, -blockZ);
                                                        final AABB singleAABB = collisionShape.moonrise$getSingleAABBRepresentation();
                                                        if (singleAABB != null) {
                                                            if (CollisionUtil.voxelShapeIntersect(singleAABB, toCollide)) {
                                                                return true;
                                                            }
                                                        }
                                                        else if (CollisionUtil.voxelShapeIntersectNoEmpty(collisionShape, toCollide)) {
                                                            return true;
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
    
    public InteractionResult interact(final Player player, final InteractionHand hand) {
        Label_0221: {
            if (!this.level().isClientSide() && player.isSecondaryUseActive() && this instanceof Leashable) {
                final Leashable leashable = (Leashable)this;
                if (leashable.canBeLeashed() && this.isAlive()) {
                    if (this instanceof final LivingEntity livingEntity) {
                        if (livingEntity.isBaby()) {
                            break Label_0221;
                        }
                    }
                    final Leashable leashable3;
                    final List<Leashable> list = Leashable.leashableInArea(this, leashable3 -> leashable3.getLeashHolder() == player);
                    if (!list.isEmpty()) {
                        boolean flag = false;
                        for (final Leashable leashable2 : list) {
                            if (leashable2.canHaveALeashAttachedTo(this)) {
                                final PlayerLeashEntityEvent event = CraftEventFactory.callPlayerLeashEntityEvent(leashable2, this, player, hand);
                                if (event != null && event.isCancelled()) {
                                    continue;
                                }
                                leashable2.setLeashedTo(this, true);
                                flag = true;
                            }
                        }
                        if (flag) {
                            this.level().gameEvent(GameEvent.ENTITY_ACTION, this.blockPosition(), GameEvent.Context.of(player));
                            this.playSound(SoundEvents.LEAD_TIED);
                            return InteractionResult.SUCCESS_SERVER.withoutItem();
                        }
                    }
                }
            }
        }
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (itemInHand.is(Items.SHEARS) && this.shearOffAllLeashConnections(player, hand)) {
            itemInHand.hurtAndBreak(1, player, hand);
            return InteractionResult.SUCCESS;
        }
        if (this instanceof final Mob mob) {
            if (itemInHand.is(Items.SHEARS) && mob.canShearEquipment(player) && !player.isSecondaryUseActive() && this.attemptToShearEquipment(player, hand, itemInHand, mob)) {
                return InteractionResult.SUCCESS;
            }
        }
        if (this.isAlive() && this instanceof Leashable) {
            final Leashable leashable3 = (Leashable)this;
            if (leashable3.getLeashHolder() == player) {
                if (!this.level().isClientSide()) {
                    if (!CraftEventFactory.handlePlayerUnleashEntityEvent(leashable3, player, hand, !player.hasInfiniteMaterials(), true)) {
                        return InteractionResult.PASS;
                    }
                    this.gameEvent(GameEvent.ENTITY_INTERACT, player);
                    this.playSound(SoundEvents.LEAD_UNTIED);
                }
                return InteractionResult.SUCCESS.withoutItem();
            }
            final ItemStack itemInHand2 = player.getItemInHand(hand);
            if (itemInHand2.is(Items.LEAD) && !(leashable3.getLeashHolder() instanceof Player)) {
                if (this.level().isClientSide()) {
                    return InteractionResult.CONSUME;
                }
                if (leashable3.canHaveALeashAttachedTo(player)) {
                    if (leashable3.isLeashed() && !CraftEventFactory.handlePlayerUnleashEntityEvent(leashable3, player, hand, true, true)) {
                        return InteractionResult.PASS;
                    }
                    if (CraftEventFactory.callPlayerLeashEntityEvent(this, player, player, hand).isCancelled()) {
                        ((ServerPlayer)player).connection.send(new ClientboundSetEntityLinkPacket(this, leashable3.getLeashHolder()));
                        return InteractionResult.PASS;
                    }
                    leashable3.setLeashedTo(player, true);
                    this.playSound(SoundEvents.LEAD_TIED);
                    itemInHand2.shrink(1);
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
        }
        return InteractionResult.PASS;
    }
    
    public boolean shearOffAllLeashConnections(final Player player) {
        return this.shearOffAllLeashConnections(player, null);
    }
    
    public boolean shearOffAllLeashConnections(final Player player, final InteractionHand interactionHand) {
        final boolean flag = this.dropAllLeashConnections(player, interactionHand);
        if (flag) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.SHEARS_SNIP, (player != null) ? player.getSoundSource() : this.getSoundSource());
            }
        }
        return flag;
    }
    
    public boolean dropAllLeashConnections(final Player player) {
        return this.dropAllLeashConnections(player, null);
    }
    
    public boolean dropAllLeashConnections(final Player player, final InteractionHand interactionHand) {
        final List<Leashable> list = Leashable.leashableLeashedTo(this);
        boolean flag = false;
        if (this instanceof final Leashable leashable) {
            if (leashable.isLeashed()) {
                flag |= CraftEventFactory.handlePlayerUnleashEntityEvent(this, player, interactionHand, true, true);
            }
        }
        for (final Leashable leashable2 : list) {
            flag |= CraftEventFactory.handlePlayerUnleashEntityEvent(leashable2, player, interactionHand, true, true);
        }
        if (flag) {
            this.gameEvent(GameEvent.SHEAR, player);
            return true;
        }
        return false;
    }
    
    private boolean attemptToShearEquipment(final Player player, final InteractionHand hand, final ItemStack stack, final Mob mob) {
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemBySlot = mob.getItemBySlot(equipmentSlot);
            final Equippable equippable = itemBySlot.get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.canBeSheared() && (!EnchantmentHelper.has(itemBySlot, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE) || player.isCreative())) {
                stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                final Vec3 average = this.dimensions.attachments().getAverage(EntityAttachment.PASSENGER);
                mob.setItemSlotAndDropWhenKilled(equipmentSlot, ItemStack.EMPTY);
                this.gameEvent(GameEvent.SHEAR, player);
                this.playSound(equippable.shearingSound().value());
                final Level level = this.level();
                if (level instanceof final ServerLevel serverLevel) {
                    this.forceDrops = true;
                    this.spawnAtLocation(serverLevel, itemBySlot, average);
                    this.forceDrops = false;
                    CriteriaTriggers.PLAYER_SHEARED_EQUIPMENT.trigger((ServerPlayer)player, itemBySlot, mob);
                }
                return true;
            }
        }
        return false;
    }
    
    public boolean canCollideWith(final Entity entity) {
        return entity.canBeCollidedWith(this) && !this.isPassengerOfSameVehicle(entity);
    }
    
    public boolean canBeCollidedWith(final Entity entity) {
        return false;
    }
    
    public void rideTick() {
        this.setDeltaMovement(Vec3.ZERO);
        this.tick();
        if (this.isPassenger()) {
            this.getVehicle().positionRider(this);
        }
    }
    
    public final void positionRider(final Entity passenger) {
        if (this.hasPassenger(passenger)) {
            this.positionRider(passenger, Entity::setPos);
        }
    }
    
    protected void positionRider(final Entity passenger, final MoveFunction callback) {
        final Vec3 passengerRidingPosition = this.getPassengerRidingPosition(passenger);
        final Vec3 vehicleAttachmentPoint = passenger.getVehicleAttachmentPoint(this);
        callback.accept(passenger, passengerRidingPosition.x - vehicleAttachmentPoint.x, passengerRidingPosition.y - vehicleAttachmentPoint.y, passengerRidingPosition.z - vehicleAttachmentPoint.z);
    }
    
    public void onPassengerTurned(final Entity entityToUpdate) {
    }
    
    public Vec3 getVehicleAttachmentPoint(final Entity entity) {
        return this.getAttachments().get(EntityAttachment.VEHICLE, 0, this.yRot);
    }
    
    public Vec3 getPassengerRidingPosition(final Entity entity) {
        return this.position().add(this.getPassengerAttachmentPoint(entity, this.dimensions, 1.0f));
    }
    
    protected Vec3 getPassengerAttachmentPoint(final Entity entity, final EntityDimensions dimensions, final float partialTick) {
        return getDefaultPassengerAttachmentPoint(this, entity, dimensions.attachments());
    }
    
    protected static Vec3 getDefaultPassengerAttachmentPoint(final Entity vehicle, final Entity passenger, final EntityAttachments attachments) {
        final int index = vehicle.getPassengers().indexOf(passenger);
        return attachments.getClamped(EntityAttachment.PASSENGER, index, vehicle.yRot);
    }
    
    public final boolean startRiding(final Entity entity) {
        return this.startRiding(entity, false, true);
    }
    
    public boolean showVehicleHealth() {
        return this instanceof LivingEntity;
    }
    
    public boolean startRiding(final Entity entity, final boolean force, final boolean triggerEvents) {
        if (entity == this.vehicle || entity.level != this.level) {
            return false;
        }
        if (!entity.couldAcceptPassenger()) {
            return false;
        }
        if (!force && !this.level().isClientSide() && !entity.type.canSerialize()) {
            return false;
        }
        Entity entity2;
        for (entity2 = entity; entity2.vehicle != null; entity2 = entity2.vehicle) {
            if (entity2.vehicle == this) {
                return false;
            }
        }
        if (!force && (!this.canRide(entity) || !entity.canAddPassenger(this))) {
            return false;
        }
        if (entity.getBukkitEntity() instanceof Vehicle && this.getBukkitEntity() instanceof org.bukkit.entity.LivingEntity) {
            final VehicleEnterEvent event = new VehicleEnterEvent((Vehicle)entity.getBukkitEntity(), this.getBukkitEntity());
            if (this.valid) {
                Bukkit.getPluginManager().callEvent(event);
            }
            if (event.isCancelled()) {
                return false;
            }
        }
        final EntityMountEvent event2 = new EntityMountEvent(this.getBukkitEntity(), entity.getBukkitEntity());
        if (this.valid) {
            Bukkit.getPluginManager().callEvent(event2);
        }
        if (event2.isCancelled()) {
            return false;
        }
        if (this.isPassenger()) {
            this.stopRiding();
        }
        this.setPose(Pose.STANDING);
        (this.vehicle = entity).addPassenger(this);
        if (triggerEvents) {
            this.level().gameEvent(this, GameEvent.ENTITY_MOUNT, this.vehicle.position);
            if (!UniverseConfig.disableCriterionTrigger) {
                entity.getIndirectPassengersStream().filter(entity2 -> entity2 instanceof ServerPlayer).forEach(entity2 -> CriteriaTriggers.START_RIDING_TRIGGER.trigger((ServerPlayer)entity2));
            }
        }
        return true;
    }
    
    protected boolean canRide(final Entity vehicle) {
        return !this.isShiftKeyDown() && this.boardingCooldown <= 0;
    }
    
    public void ejectPassengers() {
        for (int i = this.passengers.size() - 1; i >= 0; --i) {
            this.passengers.get(i).stopRiding();
        }
    }
    
    public void removeVehicle() {
        this.removeVehicle(false);
    }
    
    public void removeVehicle(final boolean suppressCancellation) {
        if (this.vehicle != null) {
            final Entity entity = this.vehicle;
            this.vehicle = null;
            if (!entity.removePassenger(this, suppressCancellation)) {
                this.vehicle = entity;
            }
            final RemovalReason removalReason = this.getRemovalReason();
            if (removalReason == null || removalReason.shouldDestroy()) {
                this.level().gameEvent(this, GameEvent.ENTITY_DISMOUNT, entity.position);
            }
        }
    }
    
    public void stopRiding() {
        this.stopRiding(false);
    }
    
    public void stopRiding(final boolean suppressCancellation) {
        this.removeVehicle(suppressCancellation);
    }
    
    protected void addPassenger(final Entity passenger) {
        if (passenger.getVehicle() != this) {
            throw new IllegalStateException("Use x.startRiding(y), not y.addPassenger(x)");
        }
        if (this.passengers.isEmpty()) {
            this.passengers = ImmutableList.of(passenger);
        }
        else {
            final List<Entity> list = (List<Entity>)Lists.newArrayList((Iterable<?>)this.passengers);
            if (!this.level().isClientSide() && passenger instanceof Player && !(this.getFirstPassenger() instanceof Player)) {
                list.add(0, passenger);
            }
            else {
                list.add(passenger);
            }
            this.passengers = ImmutableList.copyOf((Collection<? extends Entity>)list);
        }
    }
    
    protected boolean removePassenger(final Entity passenger) {
        return this.removePassenger(passenger, false);
    }
    
    protected boolean removePassenger(final Entity passenger, final boolean suppressCancellation) {
        if (passenger.getVehicle() == this) {
            throw new IllegalStateException("Use x.stopRiding(y), not y.removePassenger(x)");
        }
        final CraftEntity craft = (CraftEntity)passenger.getBukkitEntity().getVehicle();
        final Entity orig = (craft == null) ? null : craft.getHandle();
        if (this.getBukkitEntity() instanceof Vehicle && passenger.getBukkitEntity() instanceof org.bukkit.entity.LivingEntity) {
            final VehicleExitEvent event = new VehicleExitEvent((Vehicle)this.getBukkitEntity(), (org.bukkit.entity.LivingEntity)passenger.getBukkitEntity(), !suppressCancellation);
            if (this.valid) {
                Bukkit.getPluginManager().callEvent(event);
            }
            final CraftEntity craftn = (CraftEntity)passenger.getBukkitEntity().getVehicle();
            final Entity n = (craftn == null) ? null : craftn.getHandle();
            if (event.isCancelled() || n != orig) {
                return false;
            }
        }
        final EntityDismountEvent event2 = new EntityDismountEvent(passenger.getBukkitEntity(), this.getBukkitEntity(), !suppressCancellation);
        if (this.valid) {
            Bukkit.getPluginManager().callEvent(event2);
        }
        if (event2.isCancelled()) {
            return false;
        }
        if (this.passengers.size() == 1 && this.passengers.get(0) == passenger) {
            this.passengers = ImmutableList.of();
        }
        else {
            this.passengers = this.passengers.stream().filter(entity -> entity != passenger).collect((Collector<? super Object, ?, ImmutableList<Entity>>)ImmutableList.toImmutableList());
        }
        passenger.boardingCooldown = 60;
        return true;
    }
    
    protected boolean canAddPassenger(final Entity passenger) {
        return this.passengers.isEmpty();
    }
    
    protected boolean couldAcceptPassenger() {
        return true;
    }
    
    public final boolean isInterpolating() {
        return this.getInterpolation() != null && this.getInterpolation().hasActiveInterpolation();
    }
    
    public final void moveOrInterpolateTo(final Vec3 pos, final float yRot, final float xRot) {
        this.moveOrInterpolateTo(Optional.of(pos), Optional.of(yRot), Optional.of(xRot));
    }
    
    public final void moveOrInterpolateTo(final float yRot, final float xRot) {
        this.moveOrInterpolateTo(Optional.empty(), Optional.of(yRot), Optional.of(xRot));
    }
    
    public final void moveOrInterpolateTo(final Vec3 pos) {
        this.moveOrInterpolateTo(Optional.of(pos), Optional.empty(), Optional.empty());
    }
    
    public final void moveOrInterpolateTo(final Optional<Vec3> pos, final Optional<Float> yRot, final Optional<Float> xRot) {
        final InterpolationHandler interpolation = this.getInterpolation();
        if (interpolation != null) {
            interpolation.interpolateTo(pos.orElse(interpolation.position()), yRot.orElse(interpolation.yRot()), xRot.orElse(interpolation.xRot()));
        }
        else {
            pos.ifPresent(this::setPos);
            yRot.ifPresent(_float -> this.setYRot(_float % 360.0f));
            xRot.ifPresent(_float -> this.setXRot(_float % 360.0f));
        }
    }
    
    public InterpolationHandler getInterpolation() {
        return null;
    }
    
    public void lerpHeadTo(final float yRot, final int steps) {
        this.setYHeadRot(yRot);
    }
    
    public float getPickRadius() {
        return 0.0f;
    }
    
    public Vec3 getLookAngle() {
        return this.calculateViewVector(this.getXRot(), this.getYRot());
    }
    
    public Vec3 getHeadLookAngle() {
        return this.calculateViewVector(this.getXRot(), this.getYHeadRot());
    }
    
    public Vec3 getHandHoldingItemAngle(final net.minecraft.world.item.Item item) {
        if (this instanceof final Player player) {
            final boolean flag = player.getOffhandItem().is(item) && !player.getMainHandItem().is(item);
            final HumanoidArm humanoidArm = flag ? player.getMainArm().getOpposite() : player.getMainArm();
            return this.calculateViewVector(0.0f, this.getYRot() + ((humanoidArm == HumanoidArm.RIGHT) ? 80 : -80)).scale(0.5);
        }
        return Vec3.ZERO;
    }
    
    public Vec2 getRotationVector() {
        return new Vec2(this.getXRot(), this.getYRot());
    }
    
    public Vec3 getForward() {
        return Vec3.directionFromRotation(this.getRotationVector());
    }
    
    public void setAsInsidePortal(final Portal portal, final BlockPos pos) {
        if (this.isOnPortalCooldown()) {
            if (!this.level().purpurConfig.playerFixStuckPortal || !(this instanceof Player) || !pos.equals(this.portalPos)) {
                this.setPortalCooldown();
            }
        }
        else if (this.level().purpurConfig.entitiesCanUsePortals || this instanceof ServerPlayer) {
            if (this.portalProcess == null || !this.portalProcess.isSamePortal(portal)) {
                this.portalProcess = new PortalProcessor(portal, pos.immutable());
            }
            else if (!this.portalProcess.isInsidePortalThisTick()) {
                this.portalProcess.updateEntryPosition(pos.immutable());
                this.portalProcess.setAsInsidePortalThisTick(true);
                this.portalPos = BlockPos.ZERO;
            }
        }
    }
    
    protected void handlePortal() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.processPortalCooldown();
            if (this.portalProcess != null) {
                if (this.portalProcess.processPortalTeleportation(serverLevel, this, this.canUsePortal(false))) {
                    this.setPortalCooldown();
                    if (UniverseConfig.enableParallelWorldTicking) {
                        this.getBukkitEntity().taskScheduler.schedule(entity -> this.handlePortalInternal(entity, serverLevel), entity -> {}, 0L);
                    }
                    else {
                        this.handlePortalInternal(this, serverLevel);
                    }
                }
                else if (this.portalProcess.hasExpired()) {
                    this.portalProcess = null;
                }
            }
        }
    }
    
    void handlePortalInternal(final Entity entity, final ServerLevel serverLevel) {
        final TeleportTransition portalDestination = (entity.portalProcess == null) ? null : entity.portalProcess.getPortalDestination(serverLevel, this);
        if (portalDestination != null) {
            final ServerLevel level = portalDestination.newLevel();
            if (entity instanceof ServerPlayer || (serverLevel.isAllowedToEnterPortal(level) && (level.dimension() == serverLevel.dimension() || entity.canTeleport(serverLevel, level)))) {
                this.teleport(portalDestination);
            }
        }
    }
    
    public int getDimensionChangingDelay() {
        final Entity firstPassenger = this.getFirstPassenger();
        return (firstPassenger instanceof ServerPlayer) ? firstPassenger.getDimensionChangingDelay() : 300;
    }
    
    public void lerpMotion(final Vec3 movement) {
        this.setDeltaMovement(movement);
    }
    
    public void handleDamageEvent(final DamageSource damageSource) {
    }
    
    public void handleEntityEvent(final byte id) {
        switch (id) {
            case 53: {
                HoneyBlock.showSlideParticles(this);
                break;
            }
        }
    }
    
    public void animateHurt(final float yaw) {
    }
    
    public boolean isOnFire() {
        return !this.fireImmune() && (this.remainingFireTicks > 0 || this.getSharedFlag(0));
    }
    
    public boolean isPassenger() {
        return this.getVehicle() != null;
    }
    
    public boolean isVehicle() {
        return !this.passengers.isEmpty();
    }
    
    public boolean dismountsUnderwater() {
        return this.getType().is(EntityTypeTags.DISMOUNTS_UNDERWATER);
    }
    
    public boolean canControlVehicle() {
        return !this.getType().is(EntityTypeTags.NON_CONTROLLING_RIDER);
    }
    
    public void setShiftKeyDown(final boolean keyDown) {
        this.setSharedFlag(1, keyDown);
    }
    
    public boolean isShiftKeyDown() {
        return this.getSharedFlag(1);
    }
    
    public boolean isSteppingCarefully() {
        return this.isShiftKeyDown();
    }
    
    public boolean isSuppressingBounce() {
        return this.isShiftKeyDown();
    }
    
    public boolean isDiscrete() {
        return this.isShiftKeyDown();
    }
    
    public boolean isDescending() {
        return this.isShiftKeyDown();
    }
    
    public boolean isCrouching() {
        return this.hasPose(Pose.CROUCHING);
    }
    
    public boolean isSprinting() {
        return false;
    }
    
    public void setSprinting(final boolean sprinting) {
        this.setSharedFlag(3, sprinting);
    }
    
    public boolean isSwimming() {
        return false;
    }
    
    public boolean isVisuallySwimming() {
        return this.hasPose(Pose.SWIMMING);
    }
    
    public boolean isVisuallyCrawling() {
        return this.isVisuallySwimming() && !this.isInWater();
    }
    
    public void setSwimming(final boolean swimming) {
        if (this.valid && this.isSwimming() != swimming && this instanceof LivingEntity && CraftEventFactory.callToggleSwimEvent((LivingEntity)this, swimming).isCancelled()) {
            return;
        }
        this.setSharedFlag(4, swimming);
    }
    
    public final boolean hasGlowingTag() {
        return this.hasGlowingTag;
    }
    
    public final void setGlowingTag(final boolean hasGlowingTag) {
        this.hasGlowingTag = hasGlowingTag;
        this.setSharedFlag(6, this.isCurrentlyGlowing());
    }
    
    public boolean isCurrentlyGlowing() {
        return this.level().isClientSide() ? this.getSharedFlag(6) : this.hasGlowingTag;
    }
    
    public boolean isInvisible() {
        return this.getSharedFlag(5);
    }
    
    public boolean isInvisibleTo(final Player player) {
        if (player.isSpectator()) {
            return false;
        }
        final Team team = this.getTeam();
        return (team == null || player == null || player.getTeam() != team || !team.canSeeFriendlyInvisibles()) && this.isInvisible();
    }
    
    public boolean isOnRails() {
        return false;
    }
    
    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> listenerConsumer) {
    }
    
    public PlayerTeam getTeam() {
        if (!this.level.paperConfig().scoreboards.allowNonPlayerEntitiesOnScoreboards) {
            return null;
        }
        final Scoreboard scoreboard = this.level.getScoreboard();
        if (scoreboard.playerTeamSnapshotVersion == this.playerTeamSnapshotVersion) {
            return this.playerTeam;
        }
        this.playerTeamSnapshotVersion = scoreboard.playerTeamSnapshotVersion;
        return this.playerTeam = scoreboard.getPlayersTeam(this.getScoreboardName());
    }
    
    public final boolean isAlliedTo(final Entity entity) {
        return entity != null && (this == entity || this.considersEntityAsAlly(entity) || entity.considersEntityAsAlly(this));
    }
    
    protected boolean considersEntityAsAlly(final Entity entity) {
        return this.isAlliedTo(entity.getTeam());
    }
    
    public boolean isAlliedTo(final Team team) {
        return this.getTeam() != null && this.getTeam().isAlliedTo(team);
    }
    
    public void setInvisible(final boolean invisible) {
        if (!this.persistentInvisibility) {
            this.setSharedFlag(5, invisible);
        }
    }
    
    public boolean getSharedFlag(final int flag) {
        return (this.entityData.get(Entity.DATA_SHARED_FLAGS_ID) & 1 << flag) != 0x0;
    }
    
    public void setSharedFlag(final int flag, final boolean set) {
        final byte b = this.entityData.get(Entity.DATA_SHARED_FLAGS_ID);
        if (set) {
            this.entityData.set(Entity.DATA_SHARED_FLAGS_ID, (byte)(b | 1 << flag));
        }
        else {
            this.entityData.set(Entity.DATA_SHARED_FLAGS_ID, (byte)(b & ~(1 << flag)));
        }
    }
    
    public void setSharedFlag(final int flag, final boolean set, final boolean force) {
        final byte b = this.entityData.get(Entity.DATA_SHARED_FLAGS_ID);
        if (set) {
            this.entityData.set(Entity.DATA_SHARED_FLAGS_ID, (byte)(b | 1 << flag), force);
        }
        else {
            this.entityData.set(Entity.DATA_SHARED_FLAGS_ID, (byte)(b & ~(1 << flag)), force);
        }
    }
    
    public int getMaxAirSupply() {
        return this.maxAirTicks;
    }
    
    public int getAirSupply() {
        return this.entityData.get(Entity.DATA_AIR_SUPPLY_ID);
    }
    
    public void setAirSupply(final int airSupply) {
        final EntityAirChangeEvent event = new EntityAirChangeEvent(this.getBukkitEntity(), airSupply);
        if (this.valid) {
            event.getEntity().getServer().getPluginManager().callEvent(event);
        }
        if (event.isCancelled() && this.getAirSupply() != airSupply) {
            this.entityData.markDirty(Entity.DATA_AIR_SUPPLY_ID);
            return;
        }
        this.entityData.set(Entity.DATA_AIR_SUPPLY_ID, event.getAmount());
    }
    
    public void clearFreeze() {
        if (this.freezeLocked) {
            return;
        }
        this.setTicksFrozen(0);
    }
    
    public int getTicksFrozen() {
        return this.entityData.get(Entity.DATA_TICKS_FROZEN);
    }
    
    public void setTicksFrozen(final int ticksFrozen) {
        this.entityData.set(Entity.DATA_TICKS_FROZEN, ticksFrozen);
    }
    
    public float getPercentFrozen() {
        final int ticksRequiredToFreeze = this.getTicksRequiredToFreeze();
        return Math.min(this.getTicksFrozen(), ticksRequiredToFreeze) / (float)ticksRequiredToFreeze;
    }
    
    public boolean isFullyFrozen() {
        return this.getTicksFrozen() >= this.getTicksRequiredToFreeze();
    }
    
    public int getTicksRequiredToFreeze() {
        return 140;
    }
    
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
        this.setRemainingFireTicks(this.remainingFireTicks + 1);
        final org.bukkit.entity.Entity thisBukkitEntity = this.getBukkitEntity();
        final org.bukkit.entity.Entity stormBukkitEntity = lightning.getBukkitEntity();
        final PluginManager pluginManager = Bukkit.getPluginManager();
        if (this.remainingFireTicks == 0) {
            final EntityCombustByEntityEvent entityCombustEvent = new EntityCombustByEntityEvent(stormBukkitEntity, thisBukkitEntity, 8.0f);
            pluginManager.callEvent(entityCombustEvent);
            if (!entityCombustEvent.isCancelled()) {
                this.igniteForSeconds(entityCombustEvent.getDuration(), false);
            }
            else {
                this.setRemainingFireTicks(this.remainingFireTicks - 1);
            }
        }
        if (thisBukkitEntity instanceof final Hanging hanging) {
            final HangingBreakByEntityEvent hangingEvent = new HangingBreakByEntityEvent(hanging, stormBukkitEntity);
            pluginManager.callEvent(hangingEvent);
            if (hangingEvent.isCancelled()) {
                return;
            }
        }
        if (this.fireImmune()) {
            return;
        }
        if (!this.hurtServer(level, this.damageSources().lightningBolt().eventEntityDamager(lightning), 5.0f)) {
            return;
        }
    }
    
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        handleOnAboveBubbleColumn(this, downwards, pos);
    }
    
    protected static void handleOnAboveBubbleColumn(final Entity entity, final boolean downwards, final BlockPos pos) {
        final Vec3 deltaMovement = entity.getDeltaMovement();
        double max;
        if (downwards) {
            max = Math.max(-0.9, deltaMovement.y - 0.03);
        }
        else {
            max = Math.min(1.8, deltaMovement.y + 0.1);
        }
        entity.setDeltaMovement(deltaMovement.x, max, deltaMovement.z);
        sendBubbleColumnParticles(entity.level, pos);
    }
    
    protected static void sendBubbleColumnParticles(final Level level, final BlockPos pos) {
        if (UniverseConfig.disableBubbleColumnParticles) {
            return;
        }
        if (level instanceof final ServerLevel serverLevel) {
            for (int i = 0; i < 2; ++i) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, pos.getX() + level.random.nextDouble(), pos.getY() + 1, pos.getZ() + level.random.nextDouble(), 1, 0.0, 0.0, 0.0, 1.0);
                serverLevel.sendParticles(ParticleTypes.BUBBLE, pos.getX() + level.random.nextDouble(), pos.getY() + 1, pos.getZ() + level.random.nextDouble(), 1, 0.0, 0.01, 0.0, 0.2);
            }
        }
    }
    
    public void onInsideBubbleColumn(final boolean downwards) {
        handleOnInsideBubbleColumn(this, downwards);
    }
    
    protected static void handleOnInsideBubbleColumn(final Entity entity, final boolean downwards) {
        final Vec3 deltaMovement = entity.getDeltaMovement();
        double max;
        if (downwards) {
            max = Math.max(-0.3, deltaMovement.y - 0.03);
        }
        else {
            max = Math.min(0.7, deltaMovement.y + 0.06);
        }
        entity.setDeltaMovement(deltaMovement.x, max, deltaMovement.z);
        entity.resetFallDistance();
    }
    
    public boolean killedEntity(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        return true;
    }
    
    public void checkFallDistanceAccumulation() {
        if (this.getDeltaMovement().y() > -0.5 && this.fallDistance > 1.0) {
            this.fallDistance = 1.0;
        }
    }
    
    public void resetFallDistance() {
        this.fallDistance = 0.0;
    }
    
    protected void moveTowardsClosestSpace(final double x, final double y, final double z) {
        final BlockPos blockPos = BlockPos.containing(x, y, z);
        final Vec3 vec3 = new Vec3(x - blockPos.getX(), y - blockPos.getY(), z - blockPos.getZ());
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Direction direction = Direction.UP;
        double d = Double.MAX_VALUE;
        for (final Direction direction2 : new Direction[] { Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP }) {
            mutableBlockPos.setWithOffset(blockPos, direction2);
            if (!this.level().getBlockState(mutableBlockPos).isCollisionShapeFullBlock(this.level(), mutableBlockPos)) {
                final double d2 = vec3.get(direction2.getAxis());
                final double d3 = (direction2.getAxisDirection() == Direction.AxisDirection.POSITIVE) ? (1.0 - d2) : d2;
                if (d3 < d) {
                    d = d3;
                    direction = direction2;
                }
            }
        }
        final float f = this.random.nextFloat() * 0.2f + 0.1f;
        final float f2 = (float)direction.getAxisDirection().getStep();
        final Vec3 vec4 = this.getDeltaMovement().scale(0.75);
        if (direction.getAxis() == Direction.Axis.X) {
            this.setDeltaMovement(f2 * f, vec4.y, vec4.z);
        }
        else if (direction.getAxis() == Direction.Axis.Y) {
            this.setDeltaMovement(vec4.x, f2 * f, vec4.z);
        }
        else if (direction.getAxis() == Direction.Axis.Z) {
            this.setDeltaMovement(vec4.x, vec4.y, f2 * f);
        }
    }
    
    public void makeStuckInBlock(final BlockState state, final Vec3 motionMultiplier) {
        this.resetFallDistance();
        this.stuckSpeedMultiplier = motionMultiplier;
    }
    
    private static Component removeAction(final Component name) {
        final MutableComponent mutableComponent = name.plainCopy().setStyle(name.getStyle().withClickEvent(null));
        for (final Component component : name.getSiblings()) {
            mutableComponent.append(removeAction(component));
        }
        return mutableComponent;
    }
    
    @Override
    public Component getName() {
        final Component customName = this.getCustomName();
        return (customName != null) ? removeAction(customName) : this.getTypeName();
    }
    
    protected Component getTypeName() {
        return this.type.getDescription();
    }
    
    public boolean is(final Entity entity) {
        return this == entity;
    }
    
    public float getYHeadRot() {
        return 0.0f;
    }
    
    public void setYHeadRot(final float yHeadRot) {
    }
    
    public void setYBodyRot(final float yBodyRot) {
    }
    
    public boolean isAttackable() {
        return true;
    }
    
    public boolean skipAttackInteraction(final Entity entity) {
        return false;
    }
    
    @Override
    public String toString() {
        final String string = (this.level() == null) ? "~NULL~" : this.level().toString();
        return (this.removalReason != null) ? String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b, removed=%s]", this.getClass().getSimpleName(), this.getPlainTextName(), this.id, this.uuid, string, this.getX(), this.getY(), this.getZ(), this.chunkPosition(), this.tickCount, this.valid, this.removalReason) : String.format(Locale.ROOT, "%s['%s'/%d, uuid='%s', l='%s', x=%.2f, y=%.2f, z=%.2f, cpos=%s, tl=%d, v=%b]", this.getClass().getSimpleName(), this.getPlainTextName(), this.id, this.uuid, string, this.getX(), this.getY(), this.getZ(), this.chunkPosition(), this.tickCount, this.valid);
    }
    
    public final boolean isInvulnerableToBase(final DamageSource damageSource) {
        return this.isRemoved() || (this.invulnerable && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !damageSource.isCreativePlayer()) || (damageSource.is(DamageTypeTags.IS_FIRE) && this.fireImmune()) || (damageSource.is(DamageTypeTags.IS_FALL) && this.getType().is(EntityTypeTags.FALL_DAMAGE_IMMUNE));
    }
    
    public boolean isInvulnerable() {
        return this.invulnerable;
    }
    
    public void setInvulnerable(final boolean invulnerable) {
        this.invulnerable = invulnerable;
    }
    
    public void copyPosition(final Entity entity) {
        this.snapTo(entity.getX(), entity.getY(), entity.getZ(), entity.getYRot(), entity.getXRot());
    }
    
    public void restoreFrom(final Entity entity) {
        final CraftEntity bukkitEntity = entity.bukkitEntity;
        if (bukkitEntity != null) {
            bukkitEntity.setHandle(this);
            this.bukkitEntity = bukkitEntity;
        }
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this.problemPath(), Entity.LOGGER)) {
            final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
            entity.saveWithoutId(tagValueOutput);
            this.load(TagValueInput.create(scopedCollector, this.registryAccess(), tagValueOutput.buildResult()));
        }
        this.portalCooldown = entity.portalCooldown;
        this.portalProcess = entity.portalProcess;
    }
    
    public Entity teleport(TeleportTransition teleportTransition) {
        if ((!this.isAlive() || !this.valid) && teleportTransition.newLevel() != this.level) {
            Entity.LOGGER.warn("Illegal Entity Teleport {} to {}:{}", this, teleportTransition.newLevel(), teleportTransition.position(), new Throwable());
            return null;
        }
        final Level level2 = this.level();
        if (level2 instanceof final ServerLevel serverLevel) {
            if (!this.isRemoved()) {
                final PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
                Vec3 velocity = absolutePosition.deltaMovement();
                Location to = CraftLocation.toBukkit(absolutePosition.position(), teleportTransition.newLevel(), absolutePosition.yRot(), absolutePosition.xRot());
                EntityTeleportEvent teleEvent = null;
                Label_0244: {
                    if (this.portalProcess != null && this.portalProcess.isSamePortal((Portal)Blocks.END_GATEWAY)) {
                        final BlockEntity blockEntity = this.level.getBlockEntity(this.portalProcess.getEntryPosition());
                        if (blockEntity instanceof final TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                            teleEvent = new EntityTeleportEndGatewayEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), to, new CraftEndGateway(to.getWorld(), theEndGatewayBlockEntity));
                            teleEvent.callEvent();
                            break Label_0244;
                        }
                    }
                    teleEvent = CraftEventFactory.callEntityTeleportEvent(this, to);
                }
                if (teleEvent.isCancelled() || teleEvent.getTo() == null) {
                    return null;
                }
                if (!to.equals(teleEvent.getTo())) {
                    to = teleEvent.getTo();
                    teleportTransition = new TeleportTransition(((CraftWorld)to.getWorld()).getHandle(), CraftLocation.toVec3(to), Vec3.ZERO, to.getYaw(), to.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), Set.of(), teleportTransition.postTeleportTransition(), teleportTransition.cause());
                    velocity = Vec3.ZERO;
                }
                if (this.portalProcess != null) {
                    final org.bukkit.entity.Entity bukkitEntity = this.getBukkitEntity();
                    final Vector before = bukkitEntity.getVelocity();
                    final Vector after = CraftVector.toBukkit(velocity);
                    final EntityPortalExitEvent event = new EntityPortalExitEvent(bukkitEntity, bukkitEntity.getLocation(), to.clone(), before, after);
                    event.callEvent();
                    if (event.isCancelled() || !to.equals(event.getTo()) || !after.equals(event.getAfter())) {
                        if (event.isCancelled() || event.getTo() == null) {
                            final World toWorld = to.getWorld();
                            to = event.getFrom().clone();
                            to.setWorld(toWorld);
                            velocity = CraftVector.toVec3(event.getBefore());
                        }
                        else {
                            to = event.getTo().clone();
                            velocity = CraftVector.toVec3(event.getAfter());
                        }
                        teleportTransition = new TeleportTransition(((CraftWorld)to.getWorld()).getHandle(), CraftLocation.toVec3(to), velocity, to.getYaw(), to.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), Set.of(), teleportTransition.postTeleportTransition(), teleportTransition.cause());
                    }
                }
                if (this.isRemoved()) {
                    return null;
                }
                final ServerLevel level = teleportTransition.newLevel();
                final boolean flag = level.dimension() != serverLevel.dimension();
                if (!teleportTransition.asPassenger()) {
                    this.stopRiding();
                }
                return flag ? this.teleportCrossDimension(serverLevel, level, teleportTransition) : this.teleportSameDimension(serverLevel, teleportTransition);
            }
        }
        return null;
    }
    
    private Entity teleportSameDimension(final ServerLevel level, final TeleportTransition teleportTransition) {
        for (final Entity entity : this.getPassengers()) {
            entity.teleport(this.calculatePassengerTransition(teleportTransition, entity));
        }
        this.teleportSetPosition(PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
        if (!teleportTransition.asPassenger()) {
            this.sendTeleportTransitionToRidingPlayers(teleportTransition);
        }
        teleportTransition.postTeleportTransition().onTransition(this);
        return this;
    }
    
    private Entity teleportCrossDimension(final ServerLevel oldLevel, final ServerLevel newLevel, final TeleportTransition teleportTransition) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(newLevel, "Cannot teleport entity to another world off-main, from world " + this.level.getWorld().getName() + " to world " + this.level.getWorld().getName());
        }
        final List<Entity> passengers = this.getPassengers();
        final List<Entity> list = new ArrayList<Entity>(passengers.size());
        this.ejectPassengers();
        for (final Entity entity : passengers) {
            final Entity entity2 = entity.teleport(this.calculatePassengerTransition(teleportTransition, entity));
            if (entity2 != null) {
                list.add(entity2);
            }
        }
        final Entity entityx = (Entity)this.getType().create(newLevel, EntitySpawnReason.DIMENSION_TRAVEL);
        if (entityx == null) {
            return null;
        }
        if (this instanceof final Leashable leashable) {
            leashable.dropLeash();
        }
        entityx.restoreFrom(this);
        this.removeAfterChangingDimensions();
        entityx.teleportSetPosition(PositionMoveRotation.of(this), PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
        if (this.inWorld) {
            newLevel.addDuringTeleport(entityx);
        }
        for (final Entity entity3 : list) {
            entity3.startRiding(entityx, true, false);
        }
        newLevel.resetEmptyTime();
        teleportTransition.postTeleportTransition().onTransition(entityx);
        this.teleportSpectators(teleportTransition, oldLevel);
        return entityx;
    }
    
    protected void teleportSpectators(final TeleportTransition teleportTransition, final ServerLevel oldLevel) {
        for (final ServerPlayer serverPlayer : List.copyOf((Collection<? extends ServerPlayer>)oldLevel.players())) {
            if (serverPlayer.getCamera() == this) {
                serverPlayer.teleport(teleportTransition);
                serverPlayer.setCamera(null);
            }
        }
    }
    
    private TeleportTransition calculatePassengerTransition(final TeleportTransition teleportTransition, final Entity entity) {
        final float f = teleportTransition.yRot() + (teleportTransition.relatives().contains(Relative.Y_ROT) ? 0.0f : (entity.getYRot() - this.getYRot()));
        final float f2 = teleportTransition.xRot() + (teleportTransition.relatives().contains(Relative.X_ROT) ? 0.0f : (entity.getXRot() - this.getXRot()));
        final Vec3 vec3 = entity.position().subtract(this.position());
        final Vec3 vec4 = teleportTransition.position().add(teleportTransition.relatives().contains(Relative.X) ? 0.0 : vec3.x(), teleportTransition.relatives().contains(Relative.Y) ? 0.0 : vec3.y(), teleportTransition.relatives().contains(Relative.Z) ? 0.0 : vec3.z());
        return teleportTransition.withPosition(vec4).withRotation(f, f2).transitionAsPassenger();
    }
    
    private void sendTeleportTransitionToRidingPlayers(final TeleportTransition teleportTransition) {
        final Entity controllingPassenger = this.getControllingPassenger();
        for (final Entity entity : this.getIndirectPassengers()) {
            if (entity instanceof final ServerPlayer serverPlayer) {
                if (controllingPassenger != null && serverPlayer.getId() == controllingPassenger.getId()) {
                    serverPlayer.connection.send(ClientboundTeleportEntityPacket.teleport(this.getId(), PositionMoveRotation.of(teleportTransition), teleportTransition.relatives(), this.onGround));
                }
                else {
                    serverPlayer.connection.send(ClientboundTeleportEntityPacket.teleport(this.getId(), PositionMoveRotation.of(this), Set.of(), this.onGround));
                }
            }
        }
    }
    
    public void teleportSetPosition(final PositionMoveRotation positionMovementRotation, final Set<Relative> relatives) {
        this.teleportSetPosition(PositionMoveRotation.of(this), positionMovementRotation, relatives);
    }
    
    public void teleportSetPosition(final PositionMoveRotation currentPos, final PositionMoveRotation afterPos, final Set<Relative> relatives) {
        final PositionMoveRotation positionMoveRotation = PositionMoveRotation.calculateAbsolute(currentPos, afterPos, relatives);
        this.setPosRaw(positionMoveRotation.position().x, positionMoveRotation.position().y, positionMoveRotation.position().z);
        this.setYRot(positionMoveRotation.yRot());
        this.setYHeadRot(positionMoveRotation.yRot());
        this.setXRot(positionMoveRotation.xRot());
        this.reapplyPosition();
        this.setOldPosAndRot();
        this.setDeltaMovement(positionMoveRotation.deltaMovement());
        this.clearMovementThisTick();
    }
    
    public void forceSetRotation(final float yRot, final boolean yRelative, final float xRot, final boolean xRelative) {
        final Set<Relative> set = Relative.rotation(yRelative, xRelative);
        final PositionMoveRotation positionMoveRotation = PositionMoveRotation.of(this);
        final PositionMoveRotation positionMoveRotation2 = positionMoveRotation.withRotation(yRot, xRot);
        final PositionMoveRotation positionMoveRotation3 = PositionMoveRotation.calculateAbsolute(positionMoveRotation, positionMoveRotation2, set);
        this.setYRot(positionMoveRotation3.yRot());
        this.setYHeadRot(positionMoveRotation3.yRot());
        this.setXRot(positionMoveRotation3.xRot());
        this.setOldRot();
    }
    
    public void placePortalTicket(final BlockPos pos) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            serverLevel.getChunkSource().addTicketWithRadius(TicketType.PORTAL, new ChunkPos(pos), 3);
        }
    }
    
    protected void removeAfterChangingDimensions() {
        this.setRemoved(RemovalReason.CHANGED_DIMENSION, null);
        if (this instanceof final Leashable leashable) {
            if (leashable.isLeashed()) {
                final EntityUnleashEvent event = new EntityUnleashEvent(this.getBukkitEntity(), EntityUnleashEvent.UnleashReason.UNKNOWN, false);
                event.callEvent();
                if (!event.isDropLeash()) {
                    leashable.removeLeash();
                }
                else {
                    leashable.dropLeash();
                }
            }
        }
        if (this instanceof final WaypointTransmitter waypointTransmitter) {
            final Level level = this.level;
            if (level instanceof final ServerLevel serverLevel) {
                serverLevel.getWaypointManager().untrackWaypoint(waypointTransmitter);
            }
        }
    }
    
    public Vec3 getRelativePortalPosition(final Direction.Axis axis, final BlockUtil.FoundRectangle portal) {
        return PortalShape.getRelativePosition(portal, axis, this.position(), this.getDimensions(this.getPose()));
    }
    
    public boolean canUsePortal(final boolean allowPassengers) {
        return (allowPassengers || !this.isPassenger()) && this.isAlive() && (this.level.purpurConfig.entitiesCanUsePortals || this instanceof ServerPlayer);
    }
    
    public boolean canTeleport(final Level fromLevel, final Level toLevel) {
        if (!this.isAlive() || !this.valid) {
            return false;
        }
        if (fromLevel.dimension() == Level.END && toLevel.dimension() == Level.OVERWORLD) {
            for (final Entity entity : this.getPassengers()) {
                if (entity instanceof final ServerPlayer serverPlayer) {
                    if (!serverPlayer.seenCredits) {
                        return false;
                    }
                    continue;
                }
            }
        }
        return true;
    }
    
    public float getBlockExplosionResistance(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState, final float explosionPower) {
        return explosionPower;
    }
    
    public boolean shouldBlockExplode(final Explosion explosion, final BlockGetter level, final BlockPos pos, final BlockState state, final float explosionPower) {
        return true;
    }
    
    public int getMaxFallDistance() {
        return 3;
    }
    
    public boolean isIgnoringBlockTriggers() {
        return false;
    }
    
    public void fillCrashReportCategory(final CrashReportCategory category) {
        category.setDetail("Entity Type", () -> String.valueOf(EntityType.getKey(this.getType())) + " (" + this.getClass().getCanonicalName());
        category.setDetail("Entity ID", this.id);
        category.setDetail("Entity Name", () -> this.getPlainTextName());
        category.setDetail("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.getX(), this.getY(), this.getZ()));
        category.setDetail("Entity's Block location", CrashReportCategory.formatLocation(this.level(), Mth.floor(this.getX()), Mth.floor(this.getY()), Mth.floor(this.getZ())));
        final Vec3 deltaMovement = this.getDeltaMovement();
        category.setDetail("Entity's Momentum", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", deltaMovement.x, deltaMovement.y, deltaMovement.z));
        category.setDetail("Entity's Passengers", () -> this.getPassengers().toString());
        category.setDetail("Entity's Vehicle", () -> String.valueOf(this.getVehicle()));
    }
    
    public boolean displayFireAnimation() {
        return this.isOnFire() && !this.isSpectator();
    }
    
    public void setUUID(final UUID uuid) {
        this.uuidHash = uuid.hashCode();
        this.uuid = uuid;
        this.stringUUID = this.uuid.toString();
    }
    
    @Override
    public UUID getUUID() {
        return this.uuid;
    }
    
    public String getStringUUID() {
        return this.stringUUID;
    }
    
    @Override
    public String getScoreboardName() {
        return this.stringUUID;
    }
    
    public boolean isPushedByFluid() {
        return true;
    }
    
    public static double getViewScale() {
        return Entity.viewScale;
    }
    
    public static void setViewScale(final double renderDistWeight) {
        Entity.viewScale = renderDistWeight;
    }
    
    @Override
    public Component getDisplayName() {
        return PlayerTeam.formatNameForTeam(this.getTeam(), this.getName()).withStyle(style -> style.withHoverEvent(this.createHoverEvent()).withInsertion(this.getStringUUID()));
    }
    
    public void setCustomName(final Component name) {
        this.entityData.set(Entity.DATA_CUSTOM_NAME, Optional.ofNullable(name));
    }
    
    @Override
    public Component getCustomName() {
        return this.entityData.get(Entity.DATA_CUSTOM_NAME).orElse(null);
    }
    
    @Override
    public boolean hasCustomName() {
        return this.entityData.get(Entity.DATA_CUSTOM_NAME).isPresent();
    }
    
    public void setCustomNameVisible(final boolean visible) {
        this.entityData.set(Entity.DATA_CUSTOM_NAME_VISIBLE, visible);
    }
    
    public boolean isCustomNameVisible() {
        return this.entityData.get(Entity.DATA_CUSTOM_NAME_VISIBLE);
    }
    
    public final boolean teleportTo(final ServerLevel level, final double x, final double y, final double z, final Set<Relative> relativeMovements, final float yaw, final float pitch, final boolean setCamera) {
        return this.teleportTo(level, x, y, z, relativeMovements, yaw, pitch, setCamera, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public boolean teleportTo(final ServerLevel level, final double x, final double y, final double z, final Set<Relative> relativeMovements, final float yaw, final float pitch, final boolean setCamera, final PlayerTeleportEvent.TeleportCause cause) {
        final Entity entity = this.teleport(new TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO, yaw, pitch, relativeMovements, TeleportTransition.DO_NOTHING, cause));
        return entity != null;
    }
    
    public void dismountTo(final double x, final double y, final double z) {
        this.teleportTo(x, y, z);
    }
    
    public void teleportTo(final double x, final double y, final double z) {
        if (this.level() instanceof ServerLevel) {
            this.snapTo(x, y, z, this.getYRot(), this.getXRot());
            this.teleportPassengers();
        }
    }
    
    public void teleportPassengers() {
        this.getSelfAndPassengers().forEach(entity -> {
            entity.passengers.iterator();
            final UnmodifiableIterator unmodifiableIterator;
            while (unmodifiableIterator.hasNext()) {
                final Entity entity2 = (Entity)unmodifiableIterator.next();
                entity.positionRider(entity2, Entity::snapTo);
            }
        });
    }
    
    public void teleportRelative(final double dx, final double dy, final double dz) {
        this.teleportTo(this.getX() + dx, this.getY() + dy, this.getZ() + dz);
    }
    
    public boolean shouldShowName() {
        return this.isCustomNameVisible();
    }
    
    @Override
    public void onSyncedDataUpdated(final List<SynchedEntityData.DataValue<?>> dataValues) {
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Entity.DATA_POSE.equals(key)) {
            this.refreshDimensions();
        }
    }
    
    @Deprecated
    protected void fixupDimensions() {
        final Pose pose = this.getPose();
        final EntityDimensions dimensions = this.getDimensions(pose);
        this.dimensions = dimensions;
        this.eyeHeight = dimensions.eyeHeight();
        this.cachedPos = null;
    }
    
    public void refreshDimensions() {
        final EntityDimensions entityDimensions = this.dimensions;
        final Pose pose = this.getPose();
        final EntityDimensions dimensions = this.getDimensions(pose);
        this.dimensions = dimensions;
        this.eyeHeight = dimensions.eyeHeight();
        this.cachedPos = null;
        this.reapplyPosition();
        final boolean flag = dimensions.width() <= 4.0f && dimensions.height() <= 4.0f;
        if (!this.level.isClientSide() && !this.firstTick && !this.noPhysics && flag && (dimensions.width() > entityDimensions.width() || dimensions.height() > entityDimensions.height()) && !(this instanceof Player)) {
            this.fudgePositionAfterSizeChange(entityDimensions);
        }
    }
    
    public boolean fudgePositionAfterSizeChange(final EntityDimensions dimensions) {
        final EntityDimensions dimensions2 = this.getDimensions(this.getPose());
        final Vec3 vec3 = this.position().add(0.0, dimensions.height() / 2.0, 0.0);
        final double d = Math.max(0.0f, dimensions2.width() - dimensions.width()) + 1.0E-6;
        final double d2 = Math.max(0.0f, dimensions2.height() - dimensions.height()) + 1.0E-6;
        final VoxelShape voxelShape = Shapes.create(AABB.ofSize(vec3, d, d2, d));
        final Optional<Vec3> optional = this.level.findFreePosition(this, voxelShape, vec3, dimensions2.width(), dimensions2.height(), dimensions2.width());
        if (optional.isPresent()) {
            this.setPos(optional.get().add(0.0, -dimensions2.height() / 2.0, 0.0));
            return true;
        }
        if (dimensions2.width() > dimensions.width() && dimensions2.height() > dimensions.height()) {
            final VoxelShape voxelShape2 = Shapes.create(AABB.ofSize(vec3, d, 1.0E-6, d));
            final Optional<Vec3> optional2 = this.level.findFreePosition(this, voxelShape2, vec3, dimensions2.width(), dimensions.height(), dimensions2.width());
            if (optional2.isPresent()) {
                this.setPos(optional2.get().add(0.0, -dimensions.height() / 2.0 + 1.0E-6, 0.0));
                return true;
            }
        }
        return false;
    }
    
    public Direction getDirection() {
        return Direction.fromYRot(this.getYRot());
    }
    
    public Direction getMotionDirection() {
        return this.getDirection();
    }
    
    protected HoverEvent createHoverEvent() {
        return new HoverEvent.ShowEntity(new HoverEvent.EntityTooltipInfo(this.getType(), this.getUUID(), this.getName()));
    }
    
    public boolean broadcastToPlayer(final ServerPlayer player) {
        return true;
    }
    
    @Override
    public final AABB getBoundingBox() {
        return this.bb;
    }
    
    public final void setBoundingBox(final AABB bb) {
        final double minX = bb.minX;
        final double minY = bb.minY;
        final double minZ = bb.minZ;
        double maxX = bb.maxX;
        double maxY = bb.maxY;
        double maxZ = bb.maxZ;
        double len = bb.maxX - bb.minX;
        if (len < 0.0) {
            maxX = minX;
        }
        if (len > 64.0) {
            maxX = minX + 64.0;
        }
        len = bb.maxY - bb.minY;
        if (len < 0.0) {
            maxY = minY;
        }
        if (len > 64.0) {
            maxY = minY + 64.0;
        }
        len = bb.maxZ - bb.minZ;
        if (len < 0.0) {
            maxZ = minZ;
        }
        if (len > 64.0) {
            maxZ = minZ + 64.0;
        }
        this.bb = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
    
    public final float getEyeHeight(final Pose pose) {
        return this.getDimensions(pose).eyeHeight();
    }
    
    public final float getEyeHeight() {
        return this.eyeHeight;
    }
    
    @Override
    public SlotAccess getSlot(final int slot) {
        return null;
    }
    
    public InteractionResult interactAt(final Player player, final Vec3 vec, final InteractionHand hand) {
        return InteractionResult.PASS;
    }
    
    public boolean ignoreExplosion(final Explosion explosion) {
        return false;
    }
    
    public void startSeenByPlayer(final ServerPlayer player) {
    }
    
    public void stopSeenByPlayer(final ServerPlayer player) {
        if (PlayerUntrackEntityEvent.getHandlerList().getRegisteredListeners().length > 0) {
            new PlayerUntrackEntityEvent(player.getBukkitEntity(), this.getBukkitEntity()).callEvent();
        }
    }
    
    public float rotate(final Rotation transformRotation) {
        final float f = Mth.wrapDegrees(this.getYRot());
        return switch (transformRotation) {
            case CLOCKWISE_180 -> f + 180.0f;
            case COUNTERCLOCKWISE_90 -> f + 270.0f;
            case CLOCKWISE_90 -> f + 90.0f;
            default -> f;
        };
    }
    
    public float mirror(final Mirror transformMirror) {
        final float f = Mth.wrapDegrees(this.getYRot());
        return switch (transformMirror) {
            case FRONT_BACK -> -f;
            case LEFT_RIGHT -> 180.0f - f;
            default -> f;
        };
    }
    
    public ProjectileDeflection deflection(final Projectile projectile) {
        return this.getType().is(EntityTypeTags.DEFLECTS_PROJECTILES) ? ProjectileDeflection.REVERSE : ProjectileDeflection.NONE;
    }
    
    public LivingEntity getControllingPassenger() {
        return null;
    }
    
    public boolean hasControllingPassenger() {
        return false;
    }
    
    public final List<Entity> getPassengers() {
        return this.passengers;
    }
    
    public Entity getFirstPassenger() {
        return this.passengers.isEmpty() ? null : this.passengers.get(0);
    }
    
    public boolean hasPassenger(final Entity entity) {
        return this.passengers.contains(entity);
    }
    
    public boolean hasPassenger(final Predicate<Entity> predicate) {
        for (final Entity entity : this.passengers) {
            if (predicate.test(entity)) {
                return true;
            }
        }
        return false;
    }
    
    private Stream<Entity> getIndirectPassengersStream() {
        if (this.passengers.isEmpty()) {
            return Stream.of(new Entity[0]);
        }
        return this.passengers.stream().flatMap((Function<? super Object, ? extends Stream<? extends Entity>>)Entity::getSelfAndPassengers);
    }
    
    @Override
    public Stream<Entity> getSelfAndPassengers() {
        if (this.passengers.isEmpty()) {
            return Stream.of(this);
        }
        return Stream.concat((Stream<? extends Entity>)Stream.of(this), (Stream<? extends Entity>)this.getIndirectPassengersStream());
    }
    
    @Override
    public Stream<Entity> getPassengersAndSelf() {
        if (this.passengers.isEmpty()) {
            return Stream.of(this);
        }
        return Stream.concat(this.passengers.stream().flatMap((Function<? super Object, ? extends Stream<? extends Entity>>)Entity::getPassengersAndSelf), (Stream<? extends Entity>)Stream.of(this));
    }
    
    public Iterable<Entity> getIndirectPassengers() {
        final List<Entity> ret = new ArrayList<Entity>();
        if (this.passengers.isEmpty()) {
            return ret;
        }
        collectIndirectPassengers(ret, this.passengers);
        return ret;
    }
    
    public int countPlayerPassengers() {
        int count = 0;
        for (int itr = 0; itr < this.passengers.size(); ++itr) {
            final Entity passenger = this.passengers.get(itr);
            if (passenger instanceof Player) {
                ++count;
            }
            count += passenger.countPlayerPassengers();
        }
        return count;
    }
    
    public boolean hasExactlyOnePlayerPassenger() {
        return !this.passengers.isEmpty() && this.countPlayerPassengers() == 1;
    }
    
    public Entity getRootVehicle() {
        Entity entity;
        for (entity = this; entity.isPassenger(); entity = entity.getVehicle()) {}
        return entity;
    }
    
    public boolean isPassengerOfSameVehicle(final Entity entity) {
        return this.getRootVehicle() == entity.getRootVehicle();
    }
    
    public boolean hasIndirectPassenger(final Entity entity) {
        if (!entity.isPassenger()) {
            return false;
        }
        final Entity vehicle = entity.getVehicle();
        return vehicle == this || this.hasIndirectPassenger(vehicle);
    }
    
    public final boolean isLocalInstanceAuthoritative() {
        return !this.isClientAuthoritative();
    }
    
    protected boolean isLocalClientAuthoritative() {
        final LivingEntity controllingPassenger = this.getControllingPassenger();
        return controllingPassenger != null && controllingPassenger.isLocalClientAuthoritative();
    }
    
    public boolean isClientAuthoritative() {
        final LivingEntity controllingPassenger = this.getControllingPassenger();
        return controllingPassenger != null && controllingPassenger.isClientAuthoritative();
    }
    
    public boolean canSimulateMovement() {
        return this.isLocalInstanceAuthoritative();
    }
    
    public boolean isEffectiveAi() {
        return this.isLocalInstanceAuthoritative();
    }
    
    protected static Vec3 getCollisionHorizontalEscapeVector(final double vehicleWidth, final double passengerWidth, final float yRot) {
        final double d = (vehicleWidth + passengerWidth + 9.999999747378752E-6) / 2.0;
        final float f = -Mth.sin(yRot * 0.017453292f);
        final float cos = Mth.cos(yRot * 0.017453292f);
        final float max = Math.max(Math.abs(f), Math.abs(cos));
        return new Vec3(f * d / max, 0.0, cos * d / max);
    }
    
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
    }
    
    public Entity getVehicle() {
        return this.vehicle;
    }
    
    public Entity getControlledVehicle() {
        return (this.vehicle != null && this.vehicle.getControllingPassenger() == this) ? this.vehicle : null;
    }
    
    public PushReaction getPistonPushReaction() {
        return PushReaction.NORMAL;
    }
    
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }
    
    public int getFireImmuneTicks() {
        return 0;
    }
    
    public CommandSourceStack createCommandSourceStackForNameResolution(final ServerLevel level) {
        return new CommandSourceStack(this.commandSource, this.position(), this.getRotationVector(), level, PermissionSet.NO_PERMISSIONS, this.getPlainTextName(), this.getDisplayName(), level.getServer(), this);
    }
    
    public void lookAt(final EntityAnchorArgument.Anchor anchor, final Vec3 target) {
        final Vec3 vec3 = anchor.apply(this);
        final double d = target.x - vec3.x;
        final double d2 = target.y - vec3.y;
        final double d3 = target.z - vec3.z;
        final double squareRoot = Math.sqrt(d * d + d3 * d3);
        this.setXRot(Mth.wrapDegrees((float)(-(Mth.atan2(d2, squareRoot) * 180.0 / 3.1415927410125732))));
        this.setYRot(Mth.wrapDegrees((float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f));
        this.setYHeadRot(this.getYRot());
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
    }
    
    public float getPreciseBodyRotation(final float partialTick) {
        return Mth.lerp(partialTick, this.yRotO, this.yRot);
    }
    
    public boolean updateFluidHeightAndDoFluidPushing(final TagKey<Fluid> fluid, final double flowScale) {
        final boolean searchsForLava = fluid == FluidTags.LAVA;
        final AABB boundingBox = this.getBoundingBox().deflate(0.001);
        final Level world = this.level;
        final int minSection = WorldUtil.getMinSection(world);
        final int minBlockX = Mth.floor(boundingBox.minX);
        final int minBlockY = Math.max(minSection << 4, Mth.floor(boundingBox.minY));
        final int minBlockZ = Mth.floor(boundingBox.minZ);
        final int maxBlockX = Mth.ceil(boundingBox.maxX) - 1;
        final int maxBlockY = Math.min(WorldUtil.getMaxSection(world) << 4 | 0xF, Mth.ceil(boundingBox.maxY) - 1);
        final int maxBlockZ = Mth.ceil(boundingBox.maxZ) - 1;
        final boolean isPushable = this.isPushedByFluid();
        final BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        Vec3 pushVector = Vec3.ZERO;
        double totalPushes = 0.0;
        double maxHeightDiff = 0.0;
        boolean inFluid = false;
        final int minChunkX = minBlockX >> 4;
        final int maxChunkX = maxBlockX >> 4;
        final int minChunkZ = minBlockZ >> 4;
        final int maxChunkZ = maxBlockZ >> 4;
        final ServerChunkCache chunkSource = ((ServerLevel)world).chunkSource;
        final int chunkLenX = maxChunkX - minChunkX + 1;
        final int chunkOffset = -(minChunkX + chunkLenX * minChunkZ);
        final LevelChunkSection[][] sections = new LevelChunkSection[chunkLenX * (maxChunkZ - minChunkZ + 1)][];
        for (int currChunkZ = minChunkZ; currChunkZ <= maxChunkZ; ++currChunkZ) {
            for (int currChunkX = minChunkX; currChunkX <= maxChunkX; ++currChunkX) {
                final ChunkAccess chunk = chunkSource.getChunk(currChunkX, currChunkZ, ChunkStatus.FULL, false);
                if (chunk == null) {
                    return false;
                }
                sections[currChunkX + chunkLenX * currChunkZ + chunkOffset] = chunk.getSections();
            }
        }
        for (int currX = minBlockX; currX <= maxBlockX; ++currX) {
            for (int currY = minBlockY; currY <= maxBlockY; ++currY) {
                for (int currZ = minBlockZ; currZ <= maxBlockZ; ++currZ) {
                    final FluidState fluidState = sections[(currX >> 4) + chunkLenX * (currZ >> 4) + chunkOffset][(currY >> 4) - minSection].states.get((currX & 0xF) | (currZ & 0xF) << 4 | (currY & 0xF) << 8).getFluidState();
                    if (!fluidState.isEmpty()) {
                        if (fluidState.is(fluid)) {
                            mutablePos.set(currX, currY, currZ);
                            if (fluid == FluidTags.LAVA) {
                                this.lastLavaContact = mutablePos.immutable();
                            }
                            final Fluid fluidType = (Fluid)fluidState.owner;
                            final double height = currY + fluidType.getHeight(fluidState, world, mutablePos);
                            final double diff = height - boundingBox.minY;
                            if (diff >= 0.0) {
                                inFluid = true;
                                maxHeightDiff = Math.max(maxHeightDiff, diff);
                                if (isPushable) {
                                    ++totalPushes;
                                    final Vec3 flow = fluidState.getFlow(world, mutablePos);
                                    if (maxHeightDiff < 0.4) {
                                        pushVector = pushVector.add(flow.scale(maxHeightDiff));
                                    }
                                    else {
                                        pushVector = pushVector.add(flow);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (searchsForLava) {
            this.lavaHeight = maxHeightDiff;
        }
        else {
            this.waterHeight = maxHeightDiff;
        }
        if (pushVector == Vec3.ZERO) {
            return inFluid;
        }
        pushVector = pushVector.scale(1.0 / totalPushes);
        final Vec3 currMovement = this.getDeltaMovement();
        if (!(this instanceof Player)) {
            pushVector = pushVector.normalize();
        }
        pushVector = pushVector.scale(flowScale);
        if (Math.abs(currMovement.x) < 0.003 && Math.abs(currMovement.z) < 0.003 && pushVector.length() < 0.0045000000000000005) {
            pushVector = pushVector.normalize().scale(0.0045000000000000005);
        }
        pushVector = this.getScaledVector(pushVector, UniverseConfig.ticksBetweenWaterChecks);
        this.setDeltaMovement(currMovement.add(pushVector));
        return true;
    }
    
    public Vec3 getScaledVector(final Vec3 source, final int scaleValue) {
        return (scaleValue <= 1) ? source : source.scale(scaleValue);
    }
    
    public boolean touchingUnloadedChunk() {
        final AABB aabb = this.getBoundingBox().inflate(1.0);
        final int floor = Mth.floor(aabb.minX);
        final int ceil = Mth.ceil(aabb.maxX);
        final int floor2 = Mth.floor(aabb.minZ);
        final int ceil2 = Mth.ceil(aabb.maxZ);
        return !this.level().hasChunksAt(floor, floor2, ceil, ceil2);
    }
    
    public double getFluidHeight(final TagKey<Fluid> fluidTag) {
        return (fluidTag == FluidTags.WATER) ? this.waterHeight : this.lavaHeight;
    }
    
    public double getFluidJumpThreshold() {
        return (this.getEyeHeight() < 0.4) ? 0.0 : 0.4;
    }
    
    public final float getBbWidth() {
        return this.dimensions.width();
    }
    
    public final float getBbHeight() {
        return this.dimensions.height();
    }
    
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity);
    }
    
    public EntityDimensions getDimensions(final Pose pose) {
        return this.type.getDimensions();
    }
    
    public final EntityAttachments getAttachments() {
        return this.dimensions.attachments();
    }
    
    @Override
    public Vec3 position() {
        return this.position;
    }
    
    public Vec3 trackingPosition() {
        return this.position();
    }
    
    @Override
    public BlockPos blockPosition() {
        return this.blockPosition;
    }
    
    public BlockState getInBlockState() {
        if (this.inBlockState == null) {
            this.inBlockState = this.level().getBlockState(this.blockPosition());
        }
        return this.inBlockState;
    }
    
    public ChunkPos chunkPosition() {
        return this.chunkPosition;
    }
    
    public Vec3 getDeltaMovement() {
        return this.deltaMovement;
    }
    
    public void setDeltaMovement(final Vec3 deltaMovement) {
        if (deltaMovement.isFinite()) {
            this.deltaMovement = deltaMovement;
        }
    }
    
    public void addDeltaMovement(final Vec3 addend) {
        if (addend.isFinite()) {
            this.setDeltaMovement(this.getDeltaMovement().add(addend));
        }
    }
    
    public void setDeltaMovement(final double x, final double y, final double z) {
        this.setDeltaMovement(new Vec3(x, y, z));
    }
    
    public final int getBlockX() {
        return this.blockPosition.getX();
    }
    
    public final double getX() {
        return this.positionX;
    }
    
    public double getX(final double scale) {
        return this.positionX + this.getBbWidth() * scale;
    }
    
    public double getRandomX(final double scale) {
        return this.getX((2.0 * this.random.nextDouble() - 1.0) * scale);
    }
    
    public final int getBlockY() {
        return this.blockPosition.getY();
    }
    
    public final double getY() {
        return this.positionY;
    }
    
    public double getY(final double scale) {
        return this.positionY + this.getBbHeight() * scale;
    }
    
    public double getRandomY() {
        return this.getY(this.random.nextDouble());
    }
    
    public double getEyeY() {
        return this.positionY + this.eyeHeight;
    }
    
    public final int getBlockZ() {
        return this.blockPosition.getZ();
    }
    
    public final double getZ() {
        return this.positionZ;
    }
    
    public double getZ(final double scale) {
        return this.positionZ + this.getBbWidth() * scale;
    }
    
    public double getRandomZ(final double scale) {
        return this.getZ((2.0 * this.random.nextDouble() - 1.0) * scale);
    }
    
    public static boolean checkPosition(final Entity entity, final double newX, final double newY, final double newZ) {
        if (Double.isFinite(newX) && Double.isFinite(newY) && Double.isFinite(newZ)) {
            return true;
        }
        String entityInfo;
        try {
            entityInfo = entity.toString();
        }
        catch (final Exception ex) {
            entityInfo = "[Entity info unavailable] ";
        }
        Entity.LOGGER.error("New entity position is invalid! Tried to set invalid position ({},{},{}) for entity {} located at {}, entity info: {}", newX, newY, newZ, entity.getClass().getName(), entity.position(), entityInfo, new Throwable());
        return false;
    }
    
    public final void setPosRaw(final double x, final double y, final double z) {
        this.setPosRaw(x, y, z, false);
    }
    
    public final void setPosRaw(final double x, final double y, final double z, final boolean forceBoundingBoxUpdate) {
        if (this.updatingSectionStatus) {
            Entity.LOGGER.error("Refusing to update position for entity " + String.valueOf(this) + " to position " + String.valueOf(new Vec3(x, y, z)) + " since it is processing a section status update", new Throwable());
            return;
        }
        if (!checkPosition(this, x, y, z)) {
            return;
        }
        if (this.positionX != x || this.positionY != y || this.positionZ != z) {
            this.position = new Vec3(this.positionX = x, this.positionY = y, this.positionZ = z);
            final int floor = Mth.floor(x);
            final int floor2 = Mth.floor(y);
            final int floor3 = Mth.floor(z);
            if (floor != this.blockPosition.getX() || floor2 != this.blockPosition.getY() || floor3 != this.blockPosition.getZ()) {
                this.blockPosition = new BlockPos(floor, floor2, floor3);
                this.inBlockState = null;
                if (SectionPos.blockToSectionCoord(floor) != this.chunkPosition.x || SectionPos.blockToSectionCoord(floor3) != this.chunkPosition.z) {
                    this.chunkPosition = new ChunkPos(this.blockPosition);
                }
            }
            this.levelCallback.onMove();
            if (!this.firstTick) {
                final Level level = this.level;
                if (level instanceof final ServerLevel serverLevel) {
                    if (serverLevel.isLocatorBarEnabled && !this.isRemoved()) {
                        if (this instanceof final WaypointTransmitter waypointTransmitter) {
                            if (waypointTransmitter.isTransmittingWaypoint()) {
                                serverLevel.getWaypointManager().updateWaypoint(waypointTransmitter);
                            }
                        }
                        if (this instanceof final ServerPlayer serverPlayer) {
                            if (serverPlayer.isReceivingWaypoints() && serverPlayer.connection != null) {
                                serverLevel.getWaypointManager().updatePlayer(serverPlayer);
                            }
                        }
                    }
                }
            }
            if (this.getType().updateInterval() == Integer.MAX_VALUE) {
                this.needsSync = true;
            }
        }
        if (!(this instanceof HangingEntity) && (forceBoundingBoxUpdate || this.positionX != x || this.positionY != y || this.positionZ != z)) {
            this.setBoundingBox(this.makeBoundingBox());
        }
    }
    
    public void checkDespawn() {
    }
    
    public Vec3[] getQuadLeashHolderOffsets() {
        return Leashable.createQuadLeashOffsets(this, 0.0, 0.5, 0.5, 0.0);
    }
    
    public boolean supportQuadLeashAsHolder() {
        return false;
    }
    
    public void notifyLeashHolder(final Leashable leashHolder) {
    }
    
    public void notifyLeasheeRemoved(final Leashable leashHolder) {
    }
    
    public Vec3 getRopeHoldPosition(final float partialTick) {
        return this.getPosition(partialTick).add(0.0, this.eyeHeight * 0.7, 0.0);
    }
    
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        final int id = packet.getId();
        final double x = packet.getX();
        final double y = packet.getY();
        final double z = packet.getZ();
        this.syncPacketPositionCodec(x, y, z);
        this.snapTo(x, y, z, packet.getYRot(), packet.getXRot());
        this.setId(id);
        this.setUUID(packet.getUUID());
        this.setDeltaMovement(packet.getMovement());
    }
    
    public ItemStack getPickResult() {
        return null;
    }
    
    public void setIsInPowderSnow(final boolean isInPowderSnow) {
        this.isInPowderSnow = isInPowderSnow;
    }
    
    public boolean canFreeze() {
        return !this.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES);
    }
    
    public boolean isFreezing() {
        return this.getTicksFrozen() > 0;
    }
    
    public float getBukkitYaw() {
        return this.yRot;
    }
    
    public float getYRot() {
        return this.yRot;
    }
    
    @Override
    public float getVisualRotationYInDegrees() {
        return this.getYRot();
    }
    
    public void setYRot(final float yRot) {
        if (!Float.isFinite(yRot)) {
            Util.logAndPauseIfInIde("Invalid entity rotation: " + yRot + ", discarding.");
        }
        else {
            this.yRot = yRot;
        }
    }
    
    public float getXRot() {
        return this.xRot;
    }
    
    public void setXRot(final float xRot) {
        if (!Float.isFinite(xRot)) {
            Util.logAndPauseIfInIde("Invalid entity rotation: " + xRot + ", discarding.");
        }
        else {
            this.xRot = Math.clamp(xRot % 360.0f, -90.0f, 90.0f);
        }
    }
    
    public boolean canSprint() {
        return false;
    }
    
    public float maxUpStep() {
        return 0.0f;
    }
    
    public void onExplosionHit(final Entity entity) {
    }
    
    @Override
    public final boolean isRemoved() {
        return this.isRemoved;
    }
    
    public RemovalReason getRemovalReason() {
        return this.removalReason;
    }
    
    @Override
    public final void setRemoved(final RemovalReason removalReason, final EntityRemoveEvent.Cause cause) {
        if (!this.level.moonrise$getEntityLookup().canRemoveEntity(this)) {
            Entity.LOGGER.warn("Entity " + String.valueOf(this) + " is currently prevented from being removed from the world since it is processing section status updates", new Throwable());
            return;
        }
        CraftEventFactory.callEntityRemoveEvent(this, cause);
        final boolean alreadyRemoved = this.removalReason != null;
        if (this.removalReason == null) {
            this.removalReason = removalReason;
        }
        this.isRemoved = true;
        if (this.removalReason.shouldDestroy()) {
            this.stopRiding();
        }
        if (this.removalReason != RemovalReason.UNLOADED_TO_CHUNK) {
            this.getPassengers().forEach(Entity::stopRiding);
        }
        this.levelCallback.onRemove(removalReason);
        this.onRemoval(removalReason);
        if (!(this instanceof ServerPlayer) && removalReason != RemovalReason.CHANGED_DIMENSION && !alreadyRemoved) {
            this.retireScheduler();
        }
    }
    
    public void unsetRemoved() {
        this.removalReason = null;
        this.isRemoved = false;
    }
    
    public final void retireScheduler() {
        this.getBukkitEntity().taskScheduler.retire();
    }
    
    public final void registerScheduler() {
        this.getBukkitEntity().taskScheduler.registerTo(MinecraftServer.getServer().entitySchedulerTickList);
    }
    
    @Override
    public void setLevelCallback(final EntityInLevelCallback levelCallback) {
        this.levelCallback = levelCallback;
    }
    
    @Override
    public boolean shouldBeSaved() {
        return (this.removalReason == null || this.removalReason.shouldSave()) && !this.loadChunks && !this.isPassenger() && (!this.isVehicle() || !this.moonrise$hasAnyPlayerPassengers());
    }
    
    @Override
    public boolean isAlwaysTicking() {
        return this.loadChunks;
    }
    
    private int getExtraCollisionFlags() {
        int flags = 0;
        if (this.loadChunks) {
            flags |= 0x1;
            flags |= 0x10;
        }
        return flags;
    }
    
    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        return true;
    }
    
    public boolean isFlyingVehicle() {
        return false;
    }
    
    @Override
    public Level level() {
        return this.level;
    }
    
    public void setLevel(final Level level) {
        this.level = level;
    }
    
    public DamageSources damageSources() {
        return this.level().damageSources();
    }
    
    public RegistryAccess registryAccess() {
        return this.level().registryAccess();
    }
    
    protected void lerpPositionAndRotationStep(final int steps, final double targetX, final double targetY, final double targetZ, final double targetYRot, final double targetXRot) {
        final double d = 1.0 / steps;
        final double d2 = Mth.lerp(d, this.getX(), targetX);
        final double d3 = Mth.lerp(d, this.getY(), targetY);
        final double d4 = Mth.lerp(d, this.getZ(), targetZ);
        final float f = (float)Mth.rotLerp(d, this.getYRot(), targetYRot);
        final float f2 = (float)Mth.lerp(d, this.getXRot(), targetXRot);
        this.setPos(d2, d3, d4);
        this.setRot(f, f2);
    }
    
    public RandomSource getRandom() {
        return this.random;
    }
    
    public Vec3 getKnownMovement() {
        final LivingEntity controllingPassenger = this.getControllingPassenger();
        if (controllingPassenger instanceof final Player player) {
            if (this.isAlive()) {
                return player.getKnownMovement();
            }
        }
        return this.getDeltaMovement();
    }
    
    public Vec3 getKnownSpeed() {
        final LivingEntity controllingPassenger = this.getControllingPassenger();
        if (controllingPassenger instanceof final Player player) {
            if (this.isAlive()) {
                return player.getKnownSpeed();
            }
        }
        return this.lastKnownSpeed;
    }
    
    public ItemStack getWeaponItem() {
        return null;
    }
    
    public Optional<ResourceKey<LootTable>> getLootTable() {
        return this.type.getDefaultLootTable();
    }
    
    protected void applyImplicitComponents(final DataComponentGetter componentGetter) {
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.CUSTOM_NAME);
        this.applyImplicitComponentIfPresent(componentGetter, DataComponents.CUSTOM_DATA);
    }
    
    public final void applyComponentsFromItemStack(final ItemStack stack) {
        this.applyImplicitComponents(stack.getComponents());
    }
    
    @Override
    public <T> T get(final DataComponentType<? extends T> component) {
        if (component == DataComponents.CUSTOM_NAME) {
            return castComponentValue((DataComponentType<T>)component, this.getCustomName());
        }
        return (component == DataComponents.CUSTOM_DATA) ? castComponentValue((DataComponentType<T>)component, this.customData) : null;
    }
    
    @Contract("_,!null->!null;_,_->_")
    protected static <T> T castComponentValue(final DataComponentType<T> component, final Object value) {
        return (T)value;
    }
    
    public <T> void setComponent(final DataComponentType<T> component, final T value) {
        this.applyImplicitComponent(component, value);
    }
    
    protected <T> boolean applyImplicitComponent(final DataComponentType<T> component, final T value) {
        if (component == DataComponents.CUSTOM_NAME) {
            this.setCustomName(castComponentValue(DataComponents.CUSTOM_NAME, value));
            return true;
        }
        if (component == DataComponents.CUSTOM_DATA) {
            this.customData = castComponentValue(DataComponents.CUSTOM_DATA, value);
            return true;
        }
        return false;
    }
    
    protected <T> boolean applyImplicitComponentIfPresent(final DataComponentGetter componentGetter, final DataComponentType<T> component) {
        final T object = componentGetter.get((DataComponentType<? extends T>)component);
        return object != null && this.applyImplicitComponent(component, object);
    }
    
    public ProblemReporter.PathElement problemPath() {
        return new EntityPathElement(this);
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final Registration registrar) {
    }
    
    public static int nextEntityId() {
        return Entity.ENTITY_COUNTER.incrementAndGet();
    }
    
    public boolean isTicking() {
        return ((ServerLevel)this.level()).isPositionEntityTicking(this.blockPosition());
    }
    
    static {
        Entity.SHARED_RANDOM = new RandomRandomSource();
        LOGGER = LogUtils.getLogger();
        ENTITY_COUNTER = new AtomicInteger();
        TAG_LIST_CODEC = Codec.STRING.sizeLimitedListOf(1024);
        INITIAL_AABB = new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        Entity.viewScale = 1.0;
        DATA_SHARED_FLAGS_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BYTE);
        DATA_AIR_SUPPLY_ID = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
        DATA_CUSTOM_NAME = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.OPTIONAL_COMPONENT);
        DATA_CUSTOM_NAME_VISIBLE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
        DATA_SILENT = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
        DATA_NO_GRAVITY = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.BOOLEAN);
        DATA_POSE = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.POSE);
        DATA_TICKS_FROZEN = SynchedEntityData.defineId(Entity.class, EntityDataSerializers.INT);
    }
    
    private static final class RandomRandomSource extends ThreadUnsafeRandom
    {
        private boolean locked;
        
        public RandomRandomSource() {
            this(RandomSupport.generateUniqueSeed());
        }
        
        public RandomRandomSource(final long seed) {
            super(seed);
            this.locked = false;
        }
        
        @Override
        public synchronized void setSeed(final long seed) {
            if (this.locked) {
                Entity.LOGGER.error("Ignoring setSeed on Entity.SHARED_RANDOM", new Throwable());
            }
            else {
                super.setSeed(seed);
                this.locked = true;
            }
        }
    }
    
    record DefaultDrop(net.minecraft.world.item.Item item, org.bukkit.inventory.ItemStack stack, Consumer<ItemStack> dropConsumer) {
        public DefaultDrop(final ItemStack stack, final Consumer<ItemStack> dropConsumer) {
            this(stack.getItem(), CraftItemStack.asCraftMirror(stack), dropConsumer);
        }
        
        public void runConsumer(final Consumer<org.bukkit.inventory.ItemStack> fallback) {
            if (this.dropConsumer == null || CraftItemType.bukkitToMinecraft(this.stack.getType()) != this.item) {
                fallback.accept(this.stack);
            }
            else {
                this.dropConsumer.accept(CraftItemStack.asNMSCopy(this.stack));
            }
        }
    }
    
    record EntityPathElement(Entity entity) implements ProblemReporter.PathElement {
        @Override
        public String get() {
            return this.entity.toString();
        }
    }
    
    record Movement(Vec3 from, Vec3 to, Optional<Vec3> axisDependentOriginalMovement) {
        public Movement(final Vec3 from, final Vec3 to, final Vec3 axisDependentOriginalMovement) {
            this(from, to, Optional.of(axisDependentOriginalMovement));
        }
        
        public Movement(final Vec3 from, final Vec3 to) {
            this(from, to, Optional.empty());
        }
    }
    
    public enum MovementEmission
    {
        NONE(false, false), 
        SOUNDS(true, false), 
        EVENTS(false, true), 
        ALL(true, true);
        
        final boolean sounds;
        final boolean events;
        
        private MovementEmission(final boolean sounds, final boolean events) {
            this.sounds = sounds;
            this.events = events;
        }
        
        public boolean emitsAnything() {
            return this.events || this.sounds;
        }
        
        public boolean emitsEvents() {
            return this.events;
        }
        
        public boolean emitsSounds() {
            return this.sounds;
        }
    }
    
    public enum RemovalReason
    {
        KILLED(true, false), 
        DISCARDED(true, false), 
        UNLOADED_TO_CHUNK(false, true), 
        UNLOADED_WITH_PLAYER(false, false), 
        CHANGED_DIMENSION(false, false);
        
        private final boolean destroy;
        private final boolean save;
        
        private RemovalReason(final boolean destroy, final boolean save) {
            this.destroy = destroy;
            this.save = save;
        }
        
        public boolean shouldDestroy() {
            return this.destroy;
        }
        
        public boolean shouldSave() {
            return this.save;
        }
    }
    
    @FunctionalInterface
    public interface MoveFunction
    {
        void accept(final Entity p0, final double p1, final double p2, final double p3);
    }
}
