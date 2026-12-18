// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.phys.Vec2;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.resources.Identifier;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Style;
import java.util.stream.Stream;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftHumanEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.world.damagesource.CombatTracker;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.network.protocol.game.CommonPlayerSpawnInfo;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.event.player.PlayerSpawnChangeEvent;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import com.destroystokyo.paper.event.player.PlayerStartSpectatingEntityEvent;
import com.destroystokyo.paper.event.player.PlayerStopSpectatingEntityEvent;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.network.protocol.game.ClientboundServerDataPacket;
import java.util.function.Function;
import net.minecraft.network.protocol.status.ServerStatus;
import net.kyori.adventure.translation.Translator;
import org.bukkit.event.player.PlayerLocaleChangeEvent;
import org.bukkit.event.player.PlayerChangedMainHandEvent;
import com.destroystokyo.paper.event.player.PlayerClientOptionsChangeEvent;
import org.bukkit.inventory.MainHand;
import net.minecraft.world.entity.HumanoidArm;
import com.destroystokyo.paper.PaperSkinParts;
import com.destroystokyo.paper.ClientOption;
import java.util.IdentityHashMap;
import java.util.Map;
import java.net.SocketAddress;
import com.google.common.net.InetAddresses;
import java.net.InetSocketAddress;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.Relative;
import net.minecraft.network.protocol.game.ClientboundRemoveMobEffectPacket;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.protocol.game.ClientboundPlayerLookAtPacket;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.bukkit.event.entity.EntityExhaustionEvent;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.network.protocol.game.ClientboundOpenBookPacket;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.NautilusInventoryMenu;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.network.protocol.game.ClientboundMountScreenOpenPacket;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.network.protocol.game.ClientboundMerchantOffersPacket;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.inventory.MenuType;
import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.Container;
import java.util.OptionalInt;
import net.minecraft.world.MenuProvider;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import org.bukkit.event.player.PlayerBedLeaveEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.core.Vec3i;
import com.destroystokyo.paper.event.player.PlayerSetSpawnEvent;
import net.minecraft.util.Unit;
import com.mojang.datafixers.util.Either;
import io.papermc.paper.configuration.GlobalConfiguration;
import org.bukkit.craftbukkit.util.CraftDimensionUtil;
import net.minecraft.network.protocol.game.ClientboundPlayerRotationPacket;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import net.minecraft.network.protocol.game.ClientboundPlayerAbilitiesPacket;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.network.protocol.game.ClientboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import ca.spottedleaf.moonrise.common.util.TickThread;
import org.bukkit.Bukkit;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.block.EndGateway;
import com.destroystokyo.paper.event.player.PlayerTeleportEndGatewayEvent;
import org.bukkit.World;
import org.bukkit.craftbukkit.block.CraftEndGateway;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.event.Event;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.entity.NeutralMob;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.GlobalPos;
import net.minecraft.stats.Stat;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.scores.Team;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import io.papermc.paper.adventure.PaperAdventure;
import java.util.Collection;
import org.bukkit.entity.Item;
import java.util.ArrayList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.bukkit.event.entity.PlayerDeathEvent;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import com.universeprojects.util.AttributeModifiers;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.item.MapItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.CrashReport;
import org.bukkit.craftbukkit.CraftWorldBorder;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.bukkit.event.inventory.InventoryCloseEvent;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.item.ServerItemCooldowns;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEndPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatEnterPacket;
import net.minecraft.util.Mth;
import java.util.Iterator;
import java.util.Optional;
import org.bukkit.event.entity.EntityRemoveEvent;
import java.util.UUID;
import net.minecraft.world.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.GameMode;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Position;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import java.util.function.Consumer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
import org.bukkit.command.CommandSender;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.inventory.ResultSlot;
import java.util.Objects;
import net.minecraft.world.inventory.RemoteSlot;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.util.HashOps;
import com.google.common.hash.HashCode;
import com.mojang.serialization.DynamicOps;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.CacheBuilder;
import net.minecraft.core.component.TypedDataComponent;
import com.google.common.cache.LoadingCache;
import java.util.HashSet;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;
import com.mojang.authlib.GameProfile;
import org.bukkit.WeatherType;
import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import org.bukkit.event.player.PlayerQuitEvent;
import com.destroystokyo.paper.event.entity.PlayerNaturallySpawnCreaturesEvent;
import org.bukkit.Location;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.commands.CommandSource;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import java.util.Set;
import net.minecraft.world.entity.player.Input;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.warden.WardenSpawnTracker;
import net.minecraft.server.network.TextFilter;
import net.minecraft.core.SectionPos;
import java.util.Locale;
import net.minecraft.world.phys.Vec3;
import net.minecraft.stats.ServerRecipeBook;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.chunk_system.player.ChunkSystemServerPlayer;
import net.minecraft.world.entity.player.Player;

public class ServerPlayer extends Player implements ChunkSystemServerPlayer
{
    private static final Logger LOGGER;
    public long lastSave;
    private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_XZ = 32;
    private static final int NEUTRAL_MOB_DEATH_NOTIFICATION_RADII_Y = 10;
    private static final int FLY_STAT_RECORDING_SPEED = 25;
    public static final double BLOCK_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 1.0;
    public static final double ENTITY_INTERACTION_DISTANCE_VERIFICATION_BUFFER = 3.0;
    public static final int ENDER_PEARL_TICKET_RADIUS = 2;
    public static final String ENDER_PEARLS_TAG = "ender_pearls";
    public static final String ENDER_PEARL_DIMENSION_TAG = "ender_pearl_dimension";
    public static final String TAG_DIMENSION = "Dimension";
    private static final AttributeModifier CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER;
    private static final AttributeModifier CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER;
    private static final Component SPAWN_SET_MESSAGE;
    private static final AttributeModifier WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER;
    private static final boolean DEFAULT_SEEN_CREDITS = false;
    private static final boolean DEFAULT_SPAWN_EXTRA_PARTICLES_ON_FALL = false;
    public ServerGamePacketListenerImpl connection;
    private final MinecraftServer server;
    public final ServerPlayerGameMode gameMode;
    private final PlayerAdvancements advancements;
    private final ServerStatsCounter stats;
    private float lastRecordedHealthAndAbsorption;
    private int lastRecordedFoodLevel;
    private int lastRecordedAirLevel;
    private int lastRecordedArmor;
    private int lastRecordedLevel;
    private int lastRecordedExperience;
    private float lastSentHealth;
    private int lastSentFood;
    private boolean lastFoodSaturationZero;
    public int lastSentExp;
    private ChatVisiblity chatVisibility;
    public ParticleStatus particleStatus;
    private boolean canChatColor;
    private long lastActionTime;
    private Entity camera;
    public boolean isChangingDimension;
    public boolean seenCredits;
    private final ServerRecipeBook recipeBook;
    private Vec3 levitationStartPos;
    private int levitationStartTime;
    private boolean disconnected;
    private int requestedViewDistance;
    public String language;
    public Locale adventure$locale;
    private Vec3 startingToFallPosition;
    private Vec3 enteredNetherPosition;
    private Vec3 enteredLavaOnVehiclePosition;
    private SectionPos lastSectionPos;
    private ChunkTrackingView chunkTrackingView;
    private RespawnConfig respawnConfig;
    private final TextFilter textFilter;
    private boolean textFilteringEnabled;
    private boolean allowsListing;
    private boolean spawnExtraParticlesOnFall;
    public WardenSpawnTracker wardenSpawnTracker;
    private BlockPos raidOmenPosition;
    private Vec3 lastKnownClientMovement;
    private Input lastClientInput;
    private final Set<ThrownEnderpearl> enderPearls;
    private long timeEntitySatOnShoulder;
    private CompoundTag shoulderEntityLeft;
    private CompoundTag shoulderEntityRight;
    public final ContainerSynchronizer containerSynchronizer;
    private final ContainerListener containerListener;
    private RemoteChatSession chatSession;
    public final Object object;
    private final CommandSource commandSource;
    private Set<DebugSubscription<?>> requestedDebugSubscriptions;
    private int containerCounter;
    public boolean wonGame;
    public int containerUpdateDelay;
    public long loginTime;
    public int patrolSpawnDelay;
    public boolean queueHealthUpdatePacket;
    public ClientboundSetHealthPacket queuedHealthUpdatePacket;
    public static final int MOBCATEGORY_TOTAL_ENUMS;
    public final int[] mobCounts;
    public final int[] mobBackoffCounts;
    public String lastKnownName;
    public String displayName;
    public net.kyori.adventure.text.Component adventure$displayName;
    public Component listName;
    public int listOrder;
    public Location compassTarget;
    public int newExp;
    public int newLevel;
    public int newTotalExp;
    public boolean keepLevel;
    public double maxHealthCache;
    public boolean joining;
    public boolean sentListPacket;
    public boolean suppressTrackerForLogin;
    public boolean isRealPlayer;
    public PlayerNaturallySpawnCreaturesEvent playerNaturallySpawnedEvent;
    public PlayerQuitEvent.QuitReason quitReason;
    private RegionizedPlayerChunkLoader.PlayerChunkLoaderData chunkLoader;
    private final RegionizedPlayerChunkLoader.ViewDistanceHolder viewDistanceHolder;
    public boolean hasTickedAtLeastOnceInNewWorld;
    public boolean ramBar;
    public boolean tpsBar;
    public float cachedFloatHealth;
    private boolean spoofSwimmingHunger;
    private boolean exitedSwimmableWater;
    public long timeOffset;
    public boolean relativeTime;
    public WeatherType weatherType;
    private float pluginRainPosition;
    private float pluginRainPositionPrevious;
    
    @Override
    public final boolean moonrise$isRealPlayer() {
        return this.isRealPlayer;
    }
    
    @Override
    public final void moonrise$setRealPlayer(final boolean real) {
        this.isRealPlayer = real;
    }
    
    @Override
    public final RegionizedPlayerChunkLoader.PlayerChunkLoaderData moonrise$getChunkLoader() {
        return this.chunkLoader;
    }
    
    @Override
    public final void moonrise$setChunkLoader(final RegionizedPlayerChunkLoader.PlayerChunkLoaderData loader) {
        this.chunkLoader = loader;
    }
    
    @Override
    public final RegionizedPlayerChunkLoader.ViewDistanceHolder moonrise$getViewDistanceHolder() {
        return this.viewDistanceHolder;
    }
    
    public ServerPlayer(final MinecraftServer server, final ServerLevel level, final GameProfile gameProfile, final ClientInformation clientInformation) {
        super(level, gameProfile);
        this.lastSave = MinecraftServer.currentTick;
        this.lastRecordedHealthAndAbsorption = Float.MIN_VALUE;
        this.lastRecordedFoodLevel = Integer.MIN_VALUE;
        this.lastRecordedAirLevel = Integer.MIN_VALUE;
        this.lastRecordedArmor = Integer.MIN_VALUE;
        this.lastRecordedLevel = Integer.MIN_VALUE;
        this.lastRecordedExperience = Integer.MIN_VALUE;
        this.lastSentHealth = -1.0E8f;
        this.lastSentFood = -99999999;
        this.lastFoodSaturationZero = true;
        this.lastSentExp = -99999999;
        this.chatVisibility = ChatVisiblity.FULL;
        this.particleStatus = ParticleStatus.ALL;
        this.canChatColor = true;
        this.lastActionTime = Util.getMillis();
        this.seenCredits = false;
        this.requestedViewDistance = 2;
        this.language = null;
        this.adventure$locale = Locale.US;
        this.lastSectionPos = SectionPos.of(0, 0, 0);
        this.chunkTrackingView = ChunkTrackingView.EMPTY;
        this.spawnExtraParticlesOnFall = false;
        this.wardenSpawnTracker = new WardenSpawnTracker();
        this.lastKnownClientMovement = Vec3.ZERO;
        this.lastClientInput = Input.EMPTY;
        this.enderPearls = new HashSet<ThrownEnderpearl>();
        this.shoulderEntityLeft = new CompoundTag();
        this.shoulderEntityRight = new CompoundTag();
        this.containerSynchronizer = new ContainerSynchronizer() {
            private final LoadingCache<TypedDataComponent<?>, Integer> cache = CacheBuilder.newBuilder().maximumSize(256L).build((CacheLoader<? super TypedDataComponent<?>, Integer>)new CacheLoader<TypedDataComponent<?>, Integer>() {
                private final DynamicOps<HashCode> registryHashOps = ServerPlayer.this.registryAccess().createSerializationContext((DynamicOps<Object>)HashOps.CRC32C_INSTANCE);
                
                @Override
                public Integer load(final TypedDataComponent<?> component) {
                    return component.encodeValue(this.registryHashOps).getOrThrow(string -> new IllegalArgumentException("Failed to hash " + String.valueOf(component) + ": " + string)).asInt();
                }
            });
            
            @Override
            public void sendInitialData(final AbstractContainerMenu container, final List<ItemStack> items, final ItemStack carried, final int[] remoteDataSlots) {
                ServerPlayer.this.connection.send(new ClientboundContainerSetContentPacket(container.containerId, container.incrementStateId(), items, carried));
                for (int i = 0; i < remoteDataSlots.length; ++i) {
                    this.broadcastDataValue(container, i, remoteDataSlots[i]);
                }
            }
            
            @Override
            public void sendOffHandSlotChange() {
                this.sendSlotChange(ServerPlayer.this.inventoryMenu, 45, ServerPlayer.this.inventoryMenu.getSlot(45).getItem().copyForPacket());
            }
            
            @Override
            public void sendSlotChange(final AbstractContainerMenu container, final int slot, final ItemStack stack) {
                ServerPlayer.this.connection.send(new ClientboundContainerSetSlotPacket(container.containerId, container.incrementStateId(), slot, stack));
            }
            
            @Override
            public void sendCarriedChange(final AbstractContainerMenu containerMenu, final ItemStack stack) {
                ServerPlayer.this.connection.send(new ClientboundSetCursorItemPacket(stack));
            }
            
            @Override
            public void sendDataChange(final AbstractContainerMenu container, final int id, final int value) {
                this.broadcastDataValue(container, id, value);
            }
            
            private void broadcastDataValue(final AbstractContainerMenu container, final int id, final int value) {
                ServerPlayer.this.connection.send(new ClientboundContainerSetDataPacket(container.containerId, id, value));
            }
            
            @Override
            public RemoteSlot createSlot() {
                final LoadingCache<TypedDataComponent<?>, Integer> cache = this.cache;
                Objects.requireNonNull(cache);
                return new RemoteSlot.Synchronized(cache::getUnchecked);
            }
        };
        this.containerListener = new ContainerListener() {
            @Override
            public void slotChanged(final AbstractContainerMenu containerToSend, final int dataSlotIndex, final ItemStack stack) {
                final Slot slot = containerToSend.getSlot(dataSlotIndex);
                if (!(slot instanceof ResultSlot) && slot.container == ServerPlayer.this.getInventory()) {
                    CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                }
            }
            
            @Override
            public void slotChanged(final AbstractContainerMenu containerToSend, final int dataSlotIndex, final ItemStack oldStack, final ItemStack stack) {
                final Slot slot = containerToSend.getSlot(dataSlotIndex);
                if (!(slot instanceof ResultSlot) && slot.container == ServerPlayer.this.getInventory()) {
                    if (PlayerInventorySlotChangeEvent.getHandlerList().getRegisteredListeners().length == 0) {
                        CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                        return;
                    }
                    final PlayerInventorySlotChangeEvent event = new PlayerInventorySlotChangeEvent(ServerPlayer.this.getBukkitEntity(), dataSlotIndex, CraftItemStack.asBukkitCopy(oldStack), CraftItemStack.asBukkitCopy(stack));
                    event.callEvent();
                    if (event.shouldTriggerAdvancements()) {
                        CriteriaTriggers.INVENTORY_CHANGED.trigger(ServerPlayer.this, ServerPlayer.this.getInventory(), stack);
                    }
                }
            }
            
            @Override
            public void dataChanged(final AbstractContainerMenu containerMenu, final int dataSlotIndex, final int value) {
            }
        };
        this.commandSource = new CommandSource() {
            @Override
            public boolean acceptsSuccess() {
                return ServerPlayer.this.level().getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK);
            }
            
            @Override
            public boolean acceptsFailure() {
                return true;
            }
            
            @Override
            public boolean shouldInformAdmins() {
                return true;
            }
            
            @Override
            public void sendSystemMessage(final Component message) {
                ServerPlayer.this.sendSystemMessage(message);
            }
            
            @Override
            public CommandSender getBukkitSender(final CommandSourceStack wrapper) {
                return ServerPlayer.this.getBukkitEntity();
            }
        };
        this.requestedDebugSubscriptions = Set.of();
        this.mobCounts = new int[ServerPlayer.MOBCATEGORY_TOTAL_ENUMS];
        this.mobBackoffCounts = new int[ServerPlayer.MOBCATEGORY_TOTAL_ENUMS];
        this.listOrder = 0;
        this.newExp = 0;
        this.newLevel = 0;
        this.newTotalExp = 0;
        this.keepLevel = false;
        this.joining = true;
        this.sentListPacket = false;
        this.suppressTrackerForLogin = false;
        this.quitReason = null;
        this.viewDistanceHolder = new RegionizedPlayerChunkLoader.ViewDistanceHolder();
        this.ramBar = false;
        this.tpsBar = false;
        this.cachedFloatHealth = 20.0f;
        this.spoofSwimmingHunger = false;
        this.exitedSwimmableWater = false;
        this.timeOffset = 0L;
        this.relativeTime = true;
        this.weatherType = null;
        this.server = server;
        this.textFilter = server.createTextFilterForPlayer(this);
        (this.gameMode = server.createGameModeForPlayer(this)).setGameModeForPlayer(this.calculateGameModeForNewPlayer(null), null);
        this.recipeBook = new ServerRecipeBook((recipe, output) -> server.getRecipeManager().listDisplaysForRecipe(recipe, output));
        this.stats = server.getPlayerList().getPlayerStats(this);
        this.advancements = server.getPlayerList().getPlayerAdvancements(this);
        this.updateOptionsNoEvents(clientInformation);
        this.object = null;
        this.displayName = this.getScoreboardName();
        this.adventure$displayName = net.kyori.adventure.text.Component.text(this.getScoreboardName());
        super.bukkitPickUpLoot = true;
        this.maxHealthCache = this.getMaxHealth();
    }
    
    @Override
    public BlockPos adjustSpawnLocation(final ServerLevel level, final BlockPos pos) {
        final CompletableFuture<Vec3> completableFuture = PlayerSpawnFinder.findSpawn(level, pos);
        final ServerChunkCache.MainThreadExecutor mainThreadProcessor = level.chunkSource.mainThreadProcessor;
        final CompletableFuture<Vec3> obj = completableFuture;
        Objects.requireNonNull(obj);
        mainThreadProcessor.managedBlock(obj::isDone);
        return BlockPos.containing(completableFuture.join());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.wardenSpawnTracker = input.read("warden_spawn_tracker", WardenSpawnTracker.CODEC).orElseGet(WardenSpawnTracker::new);
        this.enteredNetherPosition = input.read("entered_nether_pos", Vec3.CODEC).orElse(null);
        this.seenCredits = input.getBooleanOr("seenCredits", false);
        input.read("recipeBook", ServerRecipeBook.Packed.CODEC).ifPresent(packed -> this.recipeBook.loadUntrusted(packed, key -> this.server.getRecipeManager().byKey(key).isPresent()));
        this.getBukkitEntity().readExtraData(input);
        if (this.isSleeping()) {
            this.stopSleeping();
        }
        this.respawnConfig = input.read("respawn", RespawnConfig.CODEC).orElse(null);
        this.spawnExtraParticlesOnFall = input.getBooleanOr("spawn_extra_particles_on_fall", false);
        this.raidOmenPosition = input.read("raid_omen_position", BlockPos.CODEC).orElse(null);
        this.tpsBar = input.getBooleanOr("Universe.TPSBar", false);
        this.ramBar = input.getBooleanOr("Universe.RamBar", false);
        this.loadGameTypes(input);
    }
    
    private void loadGameTypes(final ValueInput input) {
        if (this.server.getForcedGameType() != null && this.server.getForcedGameType() != readPlayerMode(input, "playerGameType")) {
            if (new PlayerGameModeChangeEvent(this.getBukkitEntity(), GameMode.getByValue(this.server.getDefaultGameType().getId()), PlayerGameModeChangeEvent.Cause.DEFAULT_GAMEMODE, null).callEvent()) {
                this.gameMode.setGameModeForPlayer(this.server.getForcedGameType(), GameType.DEFAULT_MODE);
            }
            else {
                this.gameMode.setGameModeForPlayer(readPlayerMode(input, "playerGameType"), readPlayerMode(input, "previousPlayerGameType"));
            }
            return;
        }
        this.gameMode.setGameModeForPlayer(this.calculateGameModeForNewPlayer(readPlayerMode(input, "playerGameType")), readPlayerMode(input, "previousPlayerGameType"));
        this.setShoulderEntityLeft(input.read("ShoulderEntityLeft", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        this.setShoulderEntityRight(input.read("ShoulderEntityRight", CompoundTag.CODEC).orElseGet(CompoundTag::new));
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("warden_spawn_tracker", WardenSpawnTracker.CODEC, this.wardenSpawnTracker);
        this.storeGameTypes(output);
        output.putBoolean("seenCredits", this.seenCredits);
        output.storeNullable("entered_nether_pos", Vec3.CODEC, this.enteredNetherPosition);
        this.saveParentVehicle(output);
        output.store("recipeBook", ServerRecipeBook.Packed.CODEC, this.recipeBook.pack());
        output.putString("Dimension", this.level().dimension().identifier().toString());
        output.storeNullable("respawn", RespawnConfig.CODEC, this.respawnConfig);
        output.putBoolean("spawn_extra_particles_on_fall", this.spawnExtraParticlesOnFall);
        output.storeNullable("raid_omen_position", BlockPos.CODEC, this.raidOmenPosition);
        this.saveEnderPearls(output);
        output.putBoolean("Universe.TPSBar", this.tpsBar);
        output.putBoolean("Universe.RamBar", this.ramBar);
        if (!this.getShoulderEntityLeft().isEmpty()) {
            output.store("ShoulderEntityLeft", CompoundTag.CODEC, this.getShoulderEntityLeft());
        }
        if (!this.getShoulderEntityRight().isEmpty()) {
            output.store("ShoulderEntityRight", CompoundTag.CODEC, this.getShoulderEntityRight());
        }
        this.getBukkitEntity().setExtraData(output);
    }
    
    private void saveParentVehicle(final ValueOutput output) {
        final Entity rootVehicle = this.getRootVehicle();
        final Entity vehicle = this.getVehicle();
        boolean persistVehicle = true;
        if (vehicle != null) {
            for (Entity topVehicle = vehicle; topVehicle != null; topVehicle = topVehicle.getVehicle()) {
                if (!topVehicle.persist) {
                    persistVehicle = false;
                    break;
                }
            }
        }
        if (persistVehicle && vehicle != null && rootVehicle != this && rootVehicle.hasExactlyOnePlayerPassenger() && !rootVehicle.isRemoved()) {
            final ValueOutput valueOutput = output.child("RootVehicle");
            valueOutput.store("Attach", UUIDUtil.CODEC, vehicle.getUUID());
            rootVehicle.save(valueOutput.child("Entity"));
        }
    }
    
    public void loadAndSpawnParentVehicle(final ValueInput input) {
        final Optional<ValueInput> optional = input.child("RootVehicle");
        if (!optional.isEmpty()) {
            final ServerLevel serverLevel = this.level();
            Entity entity2 = null;
            final Entity entity = EntityType.loadEntityRecursive(optional.get().childOrEmpty("Entity"), serverLevel, EntitySpawnReason.LOAD, entity2 -> serverLevel.addWithUUID(entity2, CreatureSpawnEvent.SpawnReason.MOUNT) ? entity2 : null);
            if (entity != null) {
                final UUID uuid = optional.get().read("Attach", UUIDUtil.CODEC).orElse(null);
                if (entity.getUUID().equals(uuid)) {
                    this.startRiding(entity, true, false);
                }
                else {
                    final Iterator<Entity> iterator = entity.getIndirectPassengers().iterator();
                    while (iterator.hasNext()) {
                        entity2 = iterator.next();
                        if (entity2.getUUID().equals(uuid)) {
                            this.startRiding(entity2, true, false);
                            break;
                        }
                    }
                }
                if (!this.isPassenger()) {
                    ServerPlayer.LOGGER.warn("Couldn't reattach entity to player");
                    entity.discard(null);
                    for (final Entity entity1x : entity.getIndirectPassengers()) {
                        entity1x.discard(null);
                    }
                }
            }
        }
    }
    
    private void saveEnderPearls(final ValueOutput output) {
        if (!this.enderPearls.isEmpty()) {
            final ValueOutput.ValueOutputList valueOutputList = output.childrenList("ender_pearls");
            for (final ThrownEnderpearl thrownEnderpearl : this.enderPearls) {
                if (thrownEnderpearl.level().paperConfig().misc.legacyEnderPearlBehavior) {
                    continue;
                }
                if (thrownEnderpearl.isRemoved()) {
                    ServerPlayer.LOGGER.warn("Trying to save removed ender pearl, skipping");
                }
                else {
                    final ValueOutput valueOutput = valueOutputList.addChild();
                    thrownEnderpearl.save(valueOutput);
                    valueOutput.store("ender_pearl_dimension", Level.RESOURCE_KEY_CODEC, thrownEnderpearl.level().dimension());
                }
            }
        }
    }
    
    public void loadAndSpawnEnderPearls(final ValueInput input) {
        input.childrenListOrEmpty("ender_pearls").forEach(this::loadAndSpawnEnderPearl);
    }
    
    private void loadAndSpawnEnderPearl(final ValueInput input) {
        final Optional<ResourceKey<Level>> optional = input.read("ender_pearl_dimension", Level.RESOURCE_KEY_CODEC);
        if (!optional.isEmpty()) {
            final ServerLevel level = this.level().getServer().getLevel(optional.get());
            if (level != null) {
                final Entity entity = EntityType.loadEntityRecursive(input, level, EntitySpawnReason.LOAD, entity1 -> level.addWithUUID(entity1) ? entity1 : null);
                if (entity != null) {
                    placeEnderPearlTicket(level, entity.chunkPosition());
                }
                else {
                    ServerPlayer.LOGGER.warn("Failed to spawn player ender pearl in level ({}), skipping", optional.get());
                }
            }
            else {
                ServerPlayer.LOGGER.warn("Trying to load ender pearl without level ({}) being loaded, skipping", optional.get());
            }
        }
    }
    
    public void spawnIn(final ServerLevel level) {
        if (level == null) {
            throw new IllegalArgumentException("level can't be null");
        }
        this.setLevel(level);
        this.gameMode.setLevel(level);
    }
    
    public void setExperiencePoints(final int experiencePoints) {
        final float f = (float)this.getXpNeededForNextLevel();
        final float f2 = (f - 1.0f) / f;
        final float f3 = Mth.clamp(experiencePoints / f, 0.0f, f2);
        if (f3 != super.experienceProgress) {
            super.experienceProgress = f3;
            this.lastSentExp = -1;
        }
    }
    
    public void setExperienceLevels(final int level) {
        if (level != super.experienceLevel) {
            super.experienceLevel = level;
            this.lastSentExp = -1;
        }
    }
    
    @Override
    public void giveExperienceLevels(final int levels) {
        if (levels != 0) {
            super.giveExperienceLevels(levels);
            this.lastSentExp = -1;
        }
    }
    
    @Override
    public void onEnchantmentPerformed(final ItemStack enchantedItem, final int cost) {
        super.onEnchantmentPerformed(enchantedItem, cost);
        this.lastSentExp = -1;
    }
    
    public void initMenu(final AbstractContainerMenu menu) {
        menu.addSlotListener(this.containerListener);
        menu.setSynchronizer(this.containerSynchronizer);
    }
    
    public void initInventoryMenu() {
        this.initMenu(super.inventoryMenu);
    }
    
    @Override
    public void onEnterCombat() {
        super.onEnterCombat();
        this.connection.send(ClientboundPlayerCombatEnterPacket.INSTANCE);
    }
    
    @Override
    public void onLeaveCombat() {
        super.onLeaveCombat();
        this.connection.send(new ClientboundPlayerCombatEndPacket(this.getCombatTracker()));
    }
    
    public void onInsideBlock(final BlockState state) {
        CriteriaTriggers.ENTER_BLOCK.trigger(this, state);
    }
    
    @Override
    protected ItemCooldowns createItemCooldowns() {
        return new ServerItemCooldowns(this);
    }
    
    @Override
    public void postTick() {
    }
    
    @Override
    public float getHealth() {
        return this.cachedFloatHealth;
    }
    
    @Override
    public void tick() {
        this.hasTickedAtLeastOnceInNewWorld = true;
        if (this.joining) {
            this.joining = false;
        }
        this.connection.tickClientLoadTimeout();
        this.gameMode.tick();
        if (!UniverseConfig.disableWardenSpawnTracking) {
            this.wardenSpawnTracker.tick();
        }
        if (super.invulnerableTime > 0) {
            --super.invulnerableTime;
        }
        if (--this.containerUpdateDelay <= 0) {
            super.containerMenu.broadcastChanges();
            if (super.containerMenu != super.inventoryMenu) {
                super.inventoryMenu.broadcastNonContainerSlotChanges();
            }
            this.containerUpdateDelay = this.level().paperConfig().tickRates.containerUpdate;
        }
        if (super.containerMenu != super.inventoryMenu && (this.isImmobile() || !super.containerMenu.stillValid(this))) {
            this.closeContainer(InventoryCloseEvent.Reason.CANT_USE);
            super.containerMenu = super.inventoryMenu;
        }
        final Entity camera = this.getCamera();
        if (camera != this) {
            if (camera.isAlive()) {
                this.absSnapTo(camera.getX(), camera.getY(), camera.getZ(), camera.getYRot(), camera.getXRot());
                this.level().getChunkSource().move(this);
                if (this.wantsToStopRiding()) {
                    this.setCamera(this);
                }
            }
            else {
                this.setCamera(this);
            }
        }
        CriteriaTriggers.TICK.trigger(this);
        if (this.levitationStartPos != null) {
            CriteriaTriggers.LEVITATION.trigger(this, this.levitationStartPos, super.tickCount - this.levitationStartTime);
        }
        this.trackStartFallingPosition();
        this.trackEnteredOrExitedLavaOnVehicle();
        this.updatePlayerAttributes();
        this.advancements.flushDirty(this, true);
    }
    
    private void updatePlayerAttributes() {
        final AttributeInstance attribute = this.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if (attribute != null) {
            if (this.isCreative()) {
                attribute.addOrUpdateTransientModifier(ServerPlayer.CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
            }
            else {
                attribute.removeModifier(ServerPlayer.CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER);
            }
        }
        final AttributeInstance attribute2 = this.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if (attribute2 != null) {
            if (this.isCreative()) {
                attribute2.addOrUpdateTransientModifier(ServerPlayer.CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
            }
            else {
                attribute2.removeModifier(ServerPlayer.CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER);
            }
        }
        final AttributeInstance attribute3 = this.getAttribute(Attributes.WAYPOINT_TRANSMIT_RANGE);
        if (attribute3 != null) {
            if (this.isCrouching()) {
                attribute3.addOrUpdateTransientModifier(ServerPlayer.WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER);
            }
            else {
                attribute3.removeModifier(ServerPlayer.WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER);
            }
        }
    }
    
    public void doTick() {
        try {
            if ((super.valid && !this.isSpectator()) || !this.touchingUnloadedChunk()) {
                super.tick();
                if (!super.containerMenu.stillValid(this)) {
                    this.closeContainer(InventoryCloseEvent.Reason.CANT_USE);
                    super.containerMenu = super.inventoryMenu;
                }
                super.foodData.tick(this);
                if (super.tickCount % 20 == 0) {
                    this.awardStat(Stats.PLAY_TIME, 20);
                    this.awardStat(Stats.TOTAL_WORLD_TIME, 20);
                    if (this.isAlive()) {
                        this.awardStat(Stats.TIME_SINCE_DEATH, 20);
                    }
                    if (this.isDiscrete()) {
                        this.awardStat(Stats.CROUCH_TIME, 20);
                    }
                    if (!this.isSleeping()) {
                        this.awardStat(Stats.TIME_SINCE_REST, 20);
                    }
                }
            }
            final ItemStack mainHand = this.getMainHandItem();
            if (!mainHand.isEmpty()) {
                this.synchronizeSpecialItemUpdates(mainHand);
            }
            final ItemStack offHand = this.getOffhandItem();
            if (!offHand.isEmpty()) {
                this.synchronizeSpecialItemUpdates(offHand);
            }
            if (this.getHealth() != this.lastSentHealth || this.lastSentFood != super.foodData.getFoodLevel() || super.foodData.getSaturationLevel() == 0.0f != this.lastFoodSaturationZero || this.spoofSwimmingHunger || this.exitedSwimmableWater) {
                this.connection.send(new ClientboundSetHealthPacket(this.getBukkitEntity().getScaledHealth(), this.spoofSwimmingHunger ? 5 : super.foodData.getFoodLevel(), this.spoofSwimmingHunger ? 0.0f : super.foodData.getSaturationLevel()));
                this.lastSentHealth = this.getHealth();
                this.lastSentFood = super.foodData.getFoodLevel();
                this.lastFoodSaturationZero = (super.foodData.getSaturationLevel() == 0.0f);
            }
            if (this.getHealth() + this.getAbsorptionAmount() != this.lastRecordedHealthAndAbsorption) {
                this.lastRecordedHealthAndAbsorption = this.getHealth() + this.getAbsorptionAmount();
                this.updateScoreForCriteria(ObjectiveCriteria.HEALTH, Mth.ceil(this.lastRecordedHealthAndAbsorption));
            }
            if (super.foodData.getFoodLevel() != this.lastRecordedFoodLevel) {
                this.lastRecordedFoodLevel = super.foodData.getFoodLevel();
                this.updateScoreForCriteria(ObjectiveCriteria.FOOD, Mth.ceil((float)this.lastRecordedFoodLevel));
            }
            if (this.getAirSupply() != this.lastRecordedAirLevel) {
                this.lastRecordedAirLevel = this.getAirSupply();
                this.updateScoreForCriteria(ObjectiveCriteria.AIR, Mth.ceil((float)this.lastRecordedAirLevel));
            }
            if (this.getArmorValue() != this.lastRecordedArmor) {
                this.lastRecordedArmor = this.getArmorValue();
                this.updateScoreForCriteria(ObjectiveCriteria.ARMOR, Mth.ceil((float)this.lastRecordedArmor));
            }
            if (super.totalExperience != this.lastRecordedExperience) {
                this.lastRecordedExperience = super.totalExperience;
                this.updateScoreForCriteria(ObjectiveCriteria.EXPERIENCE, Mth.ceil((float)this.lastRecordedExperience));
            }
            if (this.maxHealthCache != this.getMaxHealth()) {
                this.getBukkitEntity().updateScaledHealth();
            }
            if (super.experienceLevel != this.lastRecordedLevel) {
                this.lastRecordedLevel = super.experienceLevel;
                this.updateScoreForCriteria(ObjectiveCriteria.LEVEL, Mth.ceil((float)this.lastRecordedLevel));
            }
            if (super.totalExperience != this.lastSentExp) {
                this.lastSentExp = super.totalExperience;
                this.connection.send(new ClientboundSetExperiencePacket(super.experienceProgress, super.totalExperience, super.experienceLevel));
            }
            if (super.tickCount % 20 == 0) {
                CriteriaTriggers.LOCATION.trigger(this);
            }
            if (super.oldLevel == -1) {
                super.oldLevel = super.experienceLevel;
            }
            if (super.oldLevel != super.experienceLevel) {
                CraftEventFactory.callPlayerLevelChangeEvent(this.getBukkitEntity(), super.oldLevel, super.experienceLevel);
                super.oldLevel = super.experienceLevel;
            }
            if (this.getBukkitEntity().hasClientWorldBorder()) {
                ((CraftWorldBorder)this.getBukkitEntity().getWorldBorder()).getHandle().tick();
            }
        }
        catch (final Throwable var4) {
            final CrashReport crashReport = CrashReport.forThrowable(var4, "Ticking player");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Player being ticked");
            this.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }
    
    private void synchronizeSpecialItemUpdates(final ItemStack stack) {
        final MapId mapId = stack.get((DataComponentType<? extends MapId>)DataComponents.MAP_ID);
        final MapItemSavedData savedData = MapItem.getSavedData(mapId, this.level());
        if (savedData != null) {
            final Packet<?> updatePacket = savedData.getUpdatePacket(mapId, this);
            if (updatePacket != null) {
                this.connection.send(updatePacket);
            }
        }
    }
    
    @Override
    protected void tickRegeneration() {
        if (this.level().getDifficulty() == Difficulty.PEACEFUL && this.level().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION)) {
            if (super.tickCount % 20 == 0) {
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(1.0f, EntityRegainHealthEvent.RegainReason.REGEN);
                }
                final float saturationLevel = super.foodData.getSaturationLevel();
                if (saturationLevel < 20.0f) {
                    super.foodData.setSaturation(saturationLevel + 1.0f);
                }
            }
            if (super.tickCount % 10 == 0 && super.foodData.needsFood()) {
                super.foodData.setFoodLevel(super.foodData.getFoodLevel() + 1);
            }
        }
    }
    
    @Override
    public void updateSwimming() {
        if (UniverseConfig.disableSwimmingPose) {
            FluidState fluid = null;
            if (this.isInWater() && this.isAffectedByFluids() && !this.canStandOnFluid(fluid = this.level().getFluidState(this.blockPosition()))) {
                final AttributeInstance movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);
                if (!movementSpeed.hasModifier(AttributeModifiers.WATER_SPRINT_MODIFIER.id())) {
                    movementSpeed.addTransientModifier(AttributeModifiers.WATER_SPRINT_MODIFIER);
                }
            }
            else {
                this.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(AttributeModifiers.WATER_SPRINT_MODIFIER.id());
            }
            if (this.isUnderWater() && !this.isPassenger() && ((fluid == null) ? this.level().getFluidState(this.blockPosition()) : fluid).is(FluidTags.WATER)) {
                this.setSharedFlag(4, false, true);
                this.setSharedFlag(3, false, true);
                this.spoofSwimmingHunger = true;
            }
            else if (this.spoofSwimmingHunger) {
                this.exitedSwimmableWater = true;
                this.spoofSwimmingHunger = false;
            }
            else {
                this.exitedSwimmableWater = false;
            }
            return;
        }
        this.spoofSwimmingHunger = false;
        super.updateSwimming();
    }
    
    @Override
    public void handleShoulderEntities() {
        final CompoundTag leftShoulder = this.getShoulderEntityLeft();
        final CompoundTag rightShoulder = this.getShoulderEntityRight();
        if (leftShoulder.isEmpty() && rightShoulder.isEmpty()) {
            return;
        }
        if (!UniverseConfig.disableShoulderEntityAmbientSound) {
            this.playShoulderEntityAmbientSound(leftShoulder);
            this.playShoulderEntityAmbientSound(rightShoulder);
        }
        if ((super.fallDistance > 0.5 || this.isInWater() || this.getAbilities().flying || this.isSleeping() || super.isInPowderSnow) && !this.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) {
            this.removeEntitiesOnShoulder();
        }
    }
    
    private void playShoulderEntityAmbientSound(final CompoundTag tag) {
        if (!tag.getBooleanOr("Silent", false) && super.random.nextInt(200) == 0) {
            final EntityType<?> entityType = tag.read("id", EntityType.CODEC).orElse(null);
            if (entityType == EntityType.PARROT && !Parrot.imitateNearbyMobs(this.level(), this)) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), Parrot.getAmbient(this.level(), super.random), this.getSoundSource(), 1.0f, Parrot.getPitch(super.random));
            }
        }
    }
    
    public boolean setEntityOnShoulder(final CompoundTag tag) {
        if (this.isPassenger() || !this.onGround() || this.isInWater() || super.isInPowderSnow) {
            return false;
        }
        if (this.getShoulderEntityLeft().isEmpty()) {
            this.setShoulderEntityLeft(tag);
            this.timeEntitySatOnShoulder = this.level().getGameTime();
            return true;
        }
        if (this.getShoulderEntityRight().isEmpty()) {
            this.setShoulderEntityRight(tag);
            this.timeEntitySatOnShoulder = this.level().getGameTime();
            return true;
        }
        return false;
    }
    
    @Override
    public void removeEntitiesOnShoulder() {
        if (this.timeEntitySatOnShoulder + 20L < this.level().getGameTime()) {
            if (this.respawnEntityOnShoulder(this.getShoulderEntityLeft())) {
                this.setShoulderEntityLeft(new CompoundTag());
            }
            if (this.respawnEntityOnShoulder(this.getShoulderEntityRight())) {
                this.setShoulderEntityRight(new CompoundTag());
            }
        }
    }
    
    public Entity releaseLeftShoulderEntity() {
        final Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityLeft());
        if (entity != null) {
            this.setShoulderEntityLeft(new CompoundTag());
        }
        return entity;
    }
    
    public Entity releaseRightShoulderEntity() {
        final Entity entity = this.respawnEntityOnShoulder0(this.getShoulderEntityRight());
        if (entity != null) {
            this.setShoulderEntityRight(new CompoundTag());
        }
        return entity;
    }
    
    private boolean respawnEntityOnShoulder(final CompoundTag tag) {
        return this.respawnEntityOnShoulder0(tag) != null;
    }
    
    private Entity respawnEntityOnShoulder0(final CompoundTag tag) {
        final ServerLevel scopedCollector = this.level();
        if (scopedCollector instanceof ServerLevel) {
            final ServerLevel serverLevel = scopedCollector;
            if (!tag.isEmpty()) {
                try (final ProblemReporter.ScopedCollector scopedCollectorx = new ProblemReporter.ScopedCollector(this.problemPath(), ServerPlayer.LOGGER)) {
                    return EntityType.create(TagValueInput.create(scopedCollectorx.forChild(() -> ".shoulder"), serverLevel.registryAccess(), tag), serverLevel, EntitySpawnReason.LOAD).map(entity -> {
                        if (entity instanceof final TamableAnimal tamableAnimal) {
                            tamableAnimal.setOwner(this);
                        }
                        entity.setPos(this.getX(), this.getY() + 0.699999988079071, this.getZ());
                        return serverLevel.addWithUUID(entity, CreatureSpawnEvent.SpawnReason.SHOULDER_ENTITY) ? entity : null;
                    }).orElse(null);
                }
            }
        }
        return null;
    }
    
    @Override
    public void resetFallDistance() {
        if (this.getHealth() > 0.0f && this.startingToFallPosition != null) {
            CriteriaTriggers.FALL_FROM_HEIGHT.trigger(this, this.startingToFallPosition);
        }
        this.startingToFallPosition = null;
        super.resetFallDistance();
    }
    
    public void trackStartFallingPosition() {
        if (super.fallDistance > 0.0 && this.startingToFallPosition == null) {
            this.startingToFallPosition = this.position();
            if (super.currentImpulseImpactPos != null && super.currentImpulseImpactPos.y <= this.startingToFallPosition.y) {
                CriteriaTriggers.FALL_AFTER_EXPLOSION.trigger(this, super.currentImpulseImpactPos, super.currentExplosionCause);
            }
        }
    }
    
    public void trackEnteredOrExitedLavaOnVehicle() {
        if (this.getVehicle() != null && this.getVehicle().isInLava()) {
            if (this.enteredLavaOnVehiclePosition == null) {
                this.enteredLavaOnVehiclePosition = this.position();
            }
            else {
                CriteriaTriggers.RIDE_ENTITY_IN_LAVA_TRIGGER.trigger(this, this.enteredLavaOnVehiclePosition);
            }
        }
        if (this.enteredLavaOnVehiclePosition != null && (this.getVehicle() == null || !this.getVehicle().isInLava())) {
            this.enteredLavaOnVehiclePosition = null;
        }
    }
    
    private void updateScoreForCriteria(final ObjectiveCriteria criteria, final int points) {
        this.level().getCraftServer().getScoreboardManager().forAllObjectives(criteria, this, scoreAccess -> scoreAccess.set(points));
    }
    
    private static boolean shouldKeepDeathEventItem(final PlayerDeathEvent event, final ItemStack item) {
        final List<org.bukkit.inventory.ItemStack> itemsToKeep = event.getItemsToKeep();
        if (EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP) || itemsToKeep.isEmpty() || item.isEmpty()) {
            return false;
        }
        final org.bukkit.inventory.ItemStack bukkitStack = item.getBukkitStack();
        final Iterator<org.bukkit.inventory.ItemStack> iterator = itemsToKeep.iterator();
        while (iterator.hasNext()) {
            final org.bukkit.inventory.ItemStack itemStack = iterator.next();
            if (bukkitStack.equals(itemStack)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
    
    private void sendClientboundPlayerCombatKillPacket(final boolean displayMessage, final Component deathMessage) {
        if (displayMessage && deathMessage != CommonComponents.EMPTY) {
            this.connection.send(new ClientboundPlayerCombatKillPacket(this.getId(), deathMessage), PacketSendListener.exceptionallySend(() -> {
                final int i = 256;
                final String string = deathMessage.getString(256);
                final Component component = Component.translatable("death.attack.message_too_long", Component.literal(string).withStyle(ChatFormatting.YELLOW));
                final Component component2 = Component.translatable("death.attack.even_more_magic", this.getDisplayName()).withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(component)));
                return new ClientboundPlayerCombatKillPacket(this.getId(), component2);
            }));
        }
        else {
            this.connection.send(new ClientboundPlayerCombatKillPacket(this.getId(), CommonComponents.EMPTY));
        }
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        final boolean showDeathMessage;
        final boolean flag = showDeathMessage = this.level().getGameRules().get(GameRules.SHOW_DEATH_MESSAGES);
        if (this.isRemoved()) {
            return;
        }
        final List<DefaultDrop> loot = new ArrayList<DefaultDrop>(this.getInventory().getContainerSize());
        final boolean keepInventory = this.level().getGameRules().get(GameRules.KEEP_INVENTORY) || this.isSpectator();
        if (!keepInventory) {
            for (final ItemStack item : this.getInventory().getContents()) {
                if (!item.isEmpty() && !EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                    loot.add(new DefaultDrop(item, stack -> this.drop(stack, true, false, false, null, UniverseConfig.oldDeathItemDropBehavior)));
                }
            }
        }
        if (!this.isSpectator() && this.shouldDropLoot(this.level())) {
            this.dropFromLootTable(this.level(), damageSource, super.lastHurtByPlayerMemoryTime > 0);
            loot.addAll(super.drops);
            super.drops.clear();
        }
        final Component defaultMessage = this.getCombatTracker().getDeathMessage();
        final String deathmessage = defaultMessage.getString();
        this.keepLevel = keepInventory;
        final PlayerDeathEvent event = CraftEventFactory.callPlayerDeathEvent(this, damageSource, loot, PaperAdventure.asAdventure(defaultMessage), showDeathMessage, keepInventory);
        if (event.isCancelled()) {
            if (this.getHealth() <= 0.0f) {
                this.setHealth((float)event.getReviveHealth());
            }
            return;
        }
        this.gameEvent(GameEvent.ENTITY_DIE);
        if (super.containerMenu != super.inventoryMenu) {
            this.closeContainer(InventoryCloseEvent.Reason.DEATH);
        }
        final net.kyori.adventure.text.Component apiDeathMessage = (event.deathMessage() != null) ? event.deathMessage() : net.kyori.adventure.text.Component.empty();
        final Component deathScreenMessage = PaperAdventure.asVanilla((event.deathScreenMessageOverride() != null) ? event.deathScreenMessageOverride() : apiDeathMessage);
        if (apiDeathMessage != null && apiDeathMessage != net.kyori.adventure.text.Component.empty() && event.getShowDeathMessages()) {
            final Component deathMessage = PaperAdventure.asVanilla(apiDeathMessage);
            this.sendClientboundPlayerCombatKillPacket(event.getShowDeathMessages(), deathScreenMessage);
            final Team team = this.getTeam();
            if (team == null || team.getDeathMessageVisibility() == Team.Visibility.ALWAYS) {
                this.server.getPlayerList().broadcastSystemMessage(deathMessage, false);
            }
            else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OTHER_TEAMS) {
                this.server.getPlayerList().broadcastSystemToTeam(this, deathMessage);
            }
            else if (team.getDeathMessageVisibility() == Team.Visibility.HIDE_FOR_OWN_TEAM) {
                this.server.getPlayerList().broadcastSystemToAllExceptTeam(this, deathMessage);
            }
        }
        else {
            this.sendClientboundPlayerCombatKillPacket(event.getShowDeathMessages(), deathScreenMessage);
        }
        this.removeEntitiesOnShoulder();
        if (this.level().getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
            this.tellNeutralMobsThatIDied();
        }
        if (event.shouldDropExperience()) {
            this.dropExperience(this.level(), damageSource.getEntity());
        }
        if (!event.getKeepInventory()) {
            for (int i = 0; i < this.getInventory().getNonEquipmentItems().size(); ++i) {
                if (!shouldKeepDeathEventItem(event, this.getInventory().getNonEquipmentItems().get(i))) {
                    this.getInventory().getNonEquipmentItems().set(i, ItemStack.EMPTY);
                }
            }
            for (final EquipmentSlot value : EquipmentSlot.VALUES) {
                if (this.getInventory().equipment.has(value) && !shouldKeepDeathEventItem(event, this.getInventory().equipment.get(value))) {
                    this.getInventory().equipment.set(value, ItemStack.EMPTY);
                }
            }
            if (!event.getItemsToKeep().isEmpty()) {
                for (final org.bukkit.inventory.ItemStack itemStack : event.getItemsToKeep()) {
                    event.getEntity().getInventory().addItem(itemStack);
                }
            }
        }
        this.setCamera(this);
        this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.DEATH_COUNT, this, ScoreAccess::increment);
        final LivingEntity killCredit = this.getKillCredit();
        if (killCredit != null) {
            this.awardStat(Stats.ENTITY_KILLED_BY.get(killCredit.getType()));
            killCredit.awardKillScore(this, damageSource);
            this.createWitherRose(killCredit);
        }
        this.level().broadcastEntityEvent(this, (byte)3);
        this.awardStat(Stats.DEATHS);
        this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        this.clearFire();
        this.setTicksFrozen(0);
        this.setSharedFlagOnFire(false);
        this.getCombatTracker().recheckStatus();
        this.setLastDeathLocation(Optional.of(GlobalPos.of(this.level().dimension(), this.blockPosition())));
        this.connection.markClientUnloadedAfterDeath();
    }
    
    private void tellNeutralMobsThatIDied() {
        final AABB aabb = new AABB(this.blockPosition()).inflate(32.0, 10.0, 32.0);
        final List<Mob> mobs = this.level().getEntitiesOfClass(Mob.class, aabb, (Predicate<? super Mob>)EntitySelector.NO_SPECTATORS);
        for (int itr = 0, len = mobs.size(); itr < len; ++itr) {
            final Mob value = mobs.get(itr);
            if (value instanceof final NeutralMob neutralMob) {
                neutralMob.playerDied(this.level(), this);
            }
        }
    }
    
    @Override
    public void awardKillScore(final Entity entity, final DamageSource damageSource) {
        if (entity != this) {
            super.awardKillScore(entity, damageSource);
            final Scoreboard scoreboard = this.level().getScoreboard();
            this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.KILL_COUNT_ALL, this, ScoreAccess::increment);
            if (entity instanceof Player) {
                this.awardStat(Stats.PLAYER_KILLS);
                this.level().getCraftServer().getScoreboardManager().forAllObjectives(ObjectiveCriteria.KILL_COUNT_PLAYERS, this, ScoreAccess::increment);
            }
            else {
                this.awardStat(Stats.MOB_KILLS);
            }
            this.handleTeamKill(this, entity, ObjectiveCriteria.TEAM_KILL);
            this.handleTeamKill(entity, this, ObjectiveCriteria.KILLED_BY_TEAM);
            CriteriaTriggers.PLAYER_KILLED_ENTITY.trigger(this, entity, damageSource);
        }
    }
    
    private void handleTeamKill(final ScoreHolder scoreHolder, final ScoreHolder teamMember, final ObjectiveCriteria[] criteria) {
        final PlayerTeam playersTeam = this.getBukkitEntity().getScoreboard().getHandle().getPlayersTeam(teamMember.getScoreboardName());
        if (playersTeam != null) {
            final int id = playersTeam.getColor().getId();
            if (id >= 0 && id < criteria.length) {
                this.level().getCraftServer().getScoreboardManager().forAllObjectives(criteria[id], scoreHolder, ScoreAccess::increment);
            }
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        final Entity entity = damageSource.getEntity();
        if (entity instanceof final Player player) {
            if (!this.canHarmPlayer(player)) {
                return false;
            }
        }
        if (entity instanceof final AbstractArrow abstractArrow) {
            final Entity owner = abstractArrow.getOwner();
            if (owner instanceof final Player player2) {
                if (!this.canHarmPlayer(player2)) {
                    return false;
                }
            }
        }
        this.queueHealthUpdatePacket = true;
        final boolean damaged = super.hurtServer(level, damageSource, amount);
        this.queueHealthUpdatePacket = false;
        if (this.queuedHealthUpdatePacket != null) {
            this.connection.send(this.queuedHealthUpdatePacket);
            this.queuedHealthUpdatePacket = null;
        }
        return damaged;
    }
    
    @Override
    public boolean canHarmPlayer(final Player other) {
        return this.isPvpAllowed() && super.canHarmPlayer(other);
    }
    
    private boolean isPvpAllowed() {
        return this.level().isPvpAllowed();
    }
    
    public TeleportTransition findRespawnPositionAndUseSpawnBlock(final boolean useCharge, final TeleportTransition.PostTeleportTransition postTeleportTransition, final PlayerRespawnEvent.RespawnReason respawnReason) {
        final RespawnResult result = this.findRespawnPositionAndUseSpawnBlock0(useCharge, postTeleportTransition, respawnReason);
        return (result == null) ? null : result.transition();
    }
    
    public RespawnResult findRespawnPositionAndUseSpawnBlock0(final boolean useCharge, final TeleportTransition.PostTeleportTransition postTeleportTransition, final PlayerRespawnEvent.RespawnReason respawnReason) {
        boolean isBedSpawn = false;
        boolean isAnchorSpawn = false;
        Runnable consumeAnchorCharge = null;
        final RespawnConfig respawnConfig = this.getRespawnConfig();
        final ServerLevel level = this.server.getLevel(RespawnConfig.getDimensionOrDefault(respawnConfig));
        TeleportTransition teleportTransition;
        if (level != null && respawnConfig != null) {
            final Optional<RespawnPosAngle> optional = findRespawnAndUseSpawnBlock(level, respawnConfig, useCharge);
            if (optional.isPresent()) {
                final RespawnPosAngle respawnPosAngle = optional.get();
                isBedSpawn = respawnPosAngle.isBedSpawn();
                isAnchorSpawn = respawnPosAngle.isAnchorSpawn();
                consumeAnchorCharge = respawnPosAngle.consumeAnchorCharge();
                teleportTransition = new TeleportTransition(level, respawnPosAngle.position(), Vec3.ZERO, respawnPosAngle.yaw(), respawnPosAngle.pitch(), postTeleportTransition);
            }
            else {
                teleportTransition = TeleportTransition.missingRespawnBlock(this, postTeleportTransition);
            }
        }
        else {
            teleportTransition = TeleportTransition.createDefault(this, postTeleportTransition);
        }
        final org.bukkit.entity.Player respawnPlayer = this.getBukkitEntity();
        Location location = CraftLocation.toBukkit(teleportTransition.position(), teleportTransition.newLevel(), teleportTransition.yRot(), teleportTransition.xRot());
        final PlayerRespawnEvent respawnEvent = new PlayerRespawnEvent(respawnPlayer, location, isBedSpawn, isAnchorSpawn, teleportTransition.missingRespawnBlock(), respawnReason);
        this.level().getCraftServer().getPluginManager().callEvent(respawnEvent);
        if (this.connection.isDisconnected()) {
            return null;
        }
        if (location.equals(respawnEvent.getRespawnLocation()) && consumeAnchorCharge != null) {
            consumeAnchorCharge.run();
        }
        location = respawnEvent.getRespawnLocation();
        return new RespawnResult(new TeleportTransition(((CraftWorld)location.getWorld()).getHandle(), CraftLocation.toVec3(location), teleportTransition.deltaMovement(), location.getYaw(), location.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), teleportTransition.relatives(), teleportTransition.postTeleportTransition(), teleportTransition.cause()), isBedSpawn, isAnchorSpawn);
    }
    
    public boolean isReceivingWaypoints() {
        return this.getAttributeValue(Attributes.WAYPOINT_RECEIVE_RANGE) > 0.0;
    }
    
    @Override
    protected void onAttributeUpdated(final Holder<Attribute> attribute) {
        if (attribute.is(Attributes.WAYPOINT_RECEIVE_RANGE) && this.level().isLocatorBarEnabled) {
            final ServerWaypointManager waypointManager = this.level().getWaypointManager();
            if (this.getAttributes().getValue(attribute) > 0.0) {
                waypointManager.addPlayer(this);
            }
            else {
                waypointManager.removePlayer(this);
            }
        }
        super.onAttributeUpdated(attribute);
    }
    
    public static Optional<RespawnPosAngle> findRespawnAndUseSpawnBlock(final ServerLevel level, final RespawnConfig respawnConfig, final boolean useCharge) {
        final LevelData.RespawnData respawnData = respawnConfig.respawnData;
        final BlockPos blockPos = respawnData.pos();
        final float yaw = respawnData.yaw();
        final float pitch = respawnData.pitch();
        final boolean flag = respawnConfig.forced;
        final BlockState blockState = level.getBlockState(blockPos);
        final Block block = blockState.getBlock();
        if (block instanceof RespawnAnchorBlock && (flag || blockState.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) > 0) && RespawnAnchorBlock.canSetSpawn(level, blockPos)) {
            final Optional<Vec3> optional = RespawnAnchorBlock.findStandUpPosition(EntityType.PLAYER, level, blockPos);
            Runnable consumeAnchorCharge = null;
            if (!flag && useCharge && optional.isPresent()) {
                consumeAnchorCharge = (() -> level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)RespawnAnchorBlock.CHARGE, blockState.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) - 1), 3));
            }
            final Runnable finalConsumeAnchorCharge = consumeAnchorCharge;
            return optional.map(pos -> RespawnPosAngle.of(pos, blockPos, 0.0f, false, true, finalConsumeAnchorCharge));
        }
        if (block instanceof BedBlock && level.environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, blockPos).canSetSpawn(level)) {
            return BedBlock.findStandUpPosition(EntityType.PLAYER, level, blockPos, blockState.getValue(HorizontalDirectionalBlock.FACING), yaw).map(pos -> RespawnPosAngle.of(pos, blockPos, 0.0f, true, false, null));
        }
        if (!flag) {
            return Optional.empty();
        }
        final boolean isPossibleToRespawnInThis = block.isPossibleToRespawnInThis(blockState);
        final BlockState blockState2 = level.getBlockState(blockPos.above());
        final boolean isPossibleToRespawnInThis2 = blockState2.getBlock().isPossibleToRespawnInThis(blockState2);
        return (isPossibleToRespawnInThis && isPossibleToRespawnInThis2) ? Optional.of(new RespawnPosAngle(new Vec3(blockPos.getX() + 0.5, blockPos.getY() + 0.1, blockPos.getZ() + 0.5), yaw, pitch, false, false, null)) : Optional.empty();
    }
    
    public void showEndCredits() {
        this.unRide();
        this.level().removePlayerImmediately(this, RemovalReason.CHANGED_DIMENSION);
        if (!this.wonGame) {
            this.wonGame = true;
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.WIN_GAME, 0.0f));
            this.seenCredits = true;
        }
    }
    
    @Override
    public ServerPlayer teleport(TeleportTransition teleportTransition) {
        if (this.isSleeping()) {
            return null;
        }
        if (this.isRemoved()) {
            return null;
        }
        if (teleportTransition.missingRespawnBlock()) {
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE, 0.0f));
        }
        ServerLevel level = teleportTransition.newLevel();
        final ServerLevel serverLevel = this.level();
        final ResourceKey<LevelStem> resourceKey = serverLevel.getTypeKey();
        final Location enter = this.getBukkitEntity().getLocation();
        final PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this), PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
        final Location exit = CraftLocation.toBukkit(absolutePosition.position(), level, absolutePosition.yRot(), absolutePosition.xRot());
        PlayerTeleportEvent tpEvent = null;
        Label_0223: {
            if (super.portalProcess != null && super.portalProcess.isSamePortal((Portal)Blocks.END_GATEWAY)) {
                final BlockEntity blockEntity = this.level().getBlockEntity(super.portalProcess.getEntryPosition());
                if (blockEntity instanceof final TheEndGatewayBlockEntity theEndGatewayBlockEntity) {
                    tpEvent = new PlayerTeleportEndGatewayEvent(this.getBukkitEntity(), enter, exit.clone(), new CraftEndGateway(this.level().getWorld(), theEndGatewayBlockEntity));
                    break Label_0223;
                }
            }
            tpEvent = new PlayerTeleportEvent(this.getBukkitEntity(), enter, exit.clone(), teleportTransition.cause());
        }
        Bukkit.getServer().getPluginManager().callEvent(tpEvent);
        final Location newExit = tpEvent.getTo();
        if (tpEvent.isCancelled()) {
            return null;
        }
        if (!newExit.equals(exit)) {
            level = ((CraftWorld)newExit.getWorld()).getHandle();
            teleportTransition = new TeleportTransition(level, CraftLocation.toVec3(newExit), Vec3.ZERO, newExit.getYaw(), newExit.getPitch(), teleportTransition.missingRespawnBlock(), teleportTransition.asPassenger(), Set.of(), teleportTransition.postTeleportTransition(), teleportTransition.cause());
        }
        if (!teleportTransition.asPassenger()) {
            this.removeVehicle();
        }
        if (level.dimension() == serverLevel.dimension()) {
            this.connection.internalTeleport(PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
            this.connection.resetPosition();
            teleportTransition.postTeleportTransition().onTransition(this);
            return this;
        }
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureOnlyTickThread("Cannot change dimension of a player off-main, from world " + serverLevel.getWorld().getName() + " to world " + serverLevel.getWorld().getName());
        }
        this.isChangingDimension = true;
        final LevelData levelData = level.getLevelData();
        this.connection.send(new ClientboundRespawnPacket(this.createCommonSpawnInfo(level), (byte)3));
        this.connection.send(new ClientboundChangeDifficultyPacket(levelData.getDifficulty(), levelData.isDifficultyLocked()));
        final PlayerList playerList = this.server.getPlayerList();
        playerList.sendPlayerPermissionLevel(this);
        super.portalProcess = null;
        serverLevel.removePlayerImmediately(this, RemovalReason.CHANGED_DIMENSION);
        this.unsetRemoved();
        if (resourceKey == LevelStem.OVERWORLD && level.getTypeKey() == LevelStem.NETHER) {
            this.enteredNetherPosition = this.position();
        }
        if (this.level().purpurConfig.playerFixStuckPortal) {
            super.portalPos = CraftLocation.toBlockPosition(exit);
        }
        this.setServerLevel(level);
        this.connection.internalTeleport(PositionMoveRotation.of(teleportTransition), teleportTransition.relatives());
        this.connection.resetPosition();
        level.addDuringTeleport(this);
        this.triggerDimensionChangeTriggers(serverLevel);
        this.stopUsingItem();
        this.connection.send(new ClientboundPlayerAbilitiesPacket(this.getAbilities()));
        playerList.sendLevelInfo(this, level);
        playerList.sendAllPlayerInfo(this);
        playerList.sendActivePlayerEffects(this);
        teleportTransition.postTeleportTransition().onTransition(this);
        this.lastSentExp = -1;
        this.lastSentHealth = -1.0f;
        this.lastSentFood = -1;
        this.teleportSpectators(teleportTransition, serverLevel);
        final PlayerChangedWorldEvent changeEvent = new PlayerChangedWorldEvent(this.getBukkitEntity(), serverLevel.getWorld());
        this.level().getCraftServer().getPluginManager().callEvent(changeEvent);
        if (this.isBlocking()) {
            this.stopUsingItem();
        }
        return this;
    }
    
    @Override
    public void forceSetRotation(final float yRot, final boolean yRelative, final float xRot, final boolean xRelative) {
        super.forceSetRotation(yRot, yRelative, xRot, xRelative);
        this.connection.send(new ClientboundPlayerRotationPacket(yRot, yRelative, xRot, xRelative));
    }
    
    public void triggerDimensionChangeTriggers(final ServerLevel level) {
        final ResourceKey<Level> resourceKey = level.dimension();
        final ResourceKey<Level> resourceKey2 = this.level().dimension();
        ResourceKey<Level> maindimensionkey = CraftDimensionUtil.getMainDimensionKey(level);
        ResourceKey<Level> maindimensionkey2 = CraftDimensionUtil.getMainDimensionKey(this.level());
        if (GlobalConfiguration.get().misc.strictAdvancementDimensionCheck) {
            maindimensionkey = resourceKey;
            maindimensionkey2 = resourceKey2;
        }
        CriteriaTriggers.CHANGED_DIMENSION.trigger(this, maindimensionkey, maindimensionkey2);
        if (maindimensionkey != resourceKey || maindimensionkey2 != resourceKey2) {
            CriteriaTriggers.CHANGED_DIMENSION.trigger(this, resourceKey, resourceKey2);
        }
        if (maindimensionkey == Level.NETHER && maindimensionkey2 == Level.OVERWORLD && this.enteredNetherPosition != null) {
            CriteriaTriggers.NETHER_TRAVEL.trigger(this, this.enteredNetherPosition);
        }
        if (maindimensionkey2 != Level.NETHER) {
            this.enteredNetherPosition = null;
        }
    }
    
    @Override
    public boolean broadcastToPlayer(final ServerPlayer player) {
        return player.isSpectator() ? (this.getCamera() == this) : (!this.isSpectator() && super.broadcastToPlayer(player));
    }
    
    @Override
    public void take(final Entity entity, final int quantity) {
        super.take(entity, quantity);
        super.containerMenu.broadcastChanges();
    }
    
    private Either<BedSleepingProblem, Unit> getBedResult(final BlockPos bedPos, final Direction direction) {
        final BedRule bedRule = this.level().environmentAttributes().getValue(EnvironmentAttributes.BED_RULE, bedPos);
        if (bedRule.explodes()) {
            return Either.left(BedSleepingProblem.EXPLOSION);
        }
        if (this.isSleeping() || !this.isAlive()) {
            return Either.left(BedSleepingProblem.OTHER_PROBLEM);
        }
        final boolean canSleep = bedRule.canSleep(this.level());
        final boolean canSetSpawn = bedRule.canSetSpawn(this.level());
        if (!canSetSpawn && !canSleep) {
            return Either.left(bedRule.asProblem());
        }
        if (!this.bedInRange(bedPos, direction)) {
            return Either.left(BedSleepingProblem.TOO_FAR_AWAY);
        }
        if (this.bedBlocked(bedPos, direction)) {
            return Either.left(BedSleepingProblem.OBSTRUCTED);
        }
        if (canSetSpawn) {
            this.setRespawnPosition(new RespawnConfig(LevelData.RespawnData.of(this.level().dimension(), bedPos, this.getYRot(), this.getXRot()), false), true, PlayerSetSpawnEvent.Cause.BED);
        }
        if (!canSleep) {
            return Either.left(bedRule.asProblem());
        }
        if (!this.isCreative()) {
            final double d = 8.0;
            final double d2 = 5.0;
            final Vec3 vec3 = Vec3.atBottomCenterOf(bedPos);
            final List<Monster> entitiesOfClass = this.level().getEntitiesOfClass(Monster.class, new AABB(vec3.x() - 8.0, vec3.y() - 5.0, vec3.z() - 8.0, vec3.x() + 8.0, vec3.y() + 5.0, vec3.z() + 8.0), monster -> monster.isPreventingPlayerRest(this.level(), this));
            if (!entitiesOfClass.isEmpty()) {
                return Either.left(BedSleepingProblem.NOT_SAFE);
            }
        }
        return Either.right(Unit.INSTANCE);
    }
    
    @Override
    public Either<BedSleepingProblem, Unit> startSleepInBed(final BlockPos bedPos, final boolean force) {
        final Direction direction = this.level().getBlockState(bedPos).getValue(HorizontalDirectionalBlock.FACING);
        Either<BedSleepingProblem, Unit> bedResult = this.getBedResult(bedPos, direction);
        if (bedResult.left().orElse(null) == BedSleepingProblem.OTHER_PROBLEM) {
            return bedResult;
        }
        if (force) {
            bedResult = Either.right(Unit.INSTANCE);
        }
        bedResult = CraftEventFactory.callPlayerBedEnterEvent(this, bedPos, bedResult);
        if (bedResult.left().isPresent()) {
            return bedResult;
        }
        final Either<BedSleepingProblem, Unit> either = super.startSleepInBed(bedPos, force).ifRight(unit -> {
            this.awardStat(Stats.SLEEP_IN_BED);
            CriteriaTriggers.SLEPT_IN_BED.trigger(this);
            return;
        });
        if (!this.level().canSleepThroughNights()) {
            this.displayClientMessage(Component.translatable("sleep.not_possible"), true);
        }
        this.level().updateSleepingPlayerList();
        return either;
    }
    
    @Override
    public void startSleeping(final BlockPos pos) {
        this.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        super.startSleeping(pos);
    }
    
    private boolean bedInRange(final BlockPos pos, final Direction direction) {
        return this.isReachableBedBlock(pos) || this.isReachableBedBlock(pos.relative(direction.getOpposite()));
    }
    
    private boolean isReachableBedBlock(final BlockPos pos) {
        final Vec3 vec3 = Vec3.atBottomCenterOf(pos);
        return Math.abs(this.getX() - vec3.x()) <= 3.0 && Math.abs(this.getY() - vec3.y()) <= 2.0 && Math.abs(this.getZ() - vec3.z()) <= 3.0;
    }
    
    private boolean bedBlocked(final BlockPos pos, final Direction direction) {
        final BlockPos blockPos = pos.above();
        return !this.freeAt(blockPos) || !this.freeAt(blockPos.relative(direction.getOpposite()));
    }
    
    @Override
    public void stopSleepInBed(final boolean wakeImmediately, final boolean updateLevelForSleepingPlayers) {
        if (!this.isSleeping()) {
            return;
        }
        final org.bukkit.block.Block bed = CraftBlock.at(this.level(), this.getSleepingPos().orElse(this.blockPosition()));
        final PlayerBedLeaveEvent event = new PlayerBedLeaveEvent(this.getBukkitEntity(), bed, true);
        if (!event.callEvent()) {
            return;
        }
        if (this.isSleeping()) {
            this.level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(this, 2));
        }
        super.stopSleepInBed(wakeImmediately, updateLevelForSleepingPlayers);
        if (this.connection != null) {
            this.connection.teleport(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot(), PlayerTeleportEvent.TeleportCause.EXIT_BED);
        }
    }
    
    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource damageSource) {
        return super.isInvulnerableTo(level, damageSource) || (this.isChangingDimension() && !damageSource.is(DamageTypes.ENDER_PEARL)) || !this.connection.hasClientLoaded() || (!this.level().paperConfig().collisions.allowPlayerCrammingDamage && damageSource.is(DamageTypes.CRAMMING));
    }
    
    @Override
    protected void onChangedBlock(final ServerLevel level, final BlockPos pos) {
        if (!this.isSpectator()) {
            super.onChangedBlock(level, pos);
        }
    }
    
    @Override
    protected void checkFallDamage(final double y, final boolean onGround, final BlockState state, final BlockPos pos) {
        if (this.spawnExtraParticlesOnFall && onGround && super.fallDistance > 0.0) {
            final Vec3 vec3 = pos.getCenter().add(0.0, 0.5, 0.0);
            final int i = (int)Mth.clamp(50.0 * super.fallDistance, 0.0, 200.0);
            this.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), vec3.x, vec3.y, vec3.z, i, 0.30000001192092896, 0.30000001192092896, 0.30000001192092896, 0.15000000596046448);
            this.spawnExtraParticlesOnFall = false;
        }
        super.checkFallDamage(y, onGround, state, pos);
    }
    
    @Override
    public void onExplosionHit(final Entity entity) {
        super.onExplosionHit(entity);
        super.currentImpulseImpactPos = this.position();
        super.currentExplosionCause = entity;
        this.setIgnoreFallDamageFromCurrentImpulse(entity != null && entity.getType() == EntityType.WIND_CHARGE);
    }
    
    @Override
    protected void pushEntities() {
        if (this.level().tickRateManager().runsNormally()) {
            super.pushEntities();
        }
    }
    
    @Override
    public void openTextEdit(final SignBlockEntity signEntity, final boolean isFrontText) {
        this.connection.send(new ClientboundBlockUpdatePacket(this.level(), signEntity.getBlockPos()));
        this.connection.send(new ClientboundOpenSignEditorPacket(signEntity.getBlockPos(), isFrontText));
    }
    
    @Override
    public void openDialog(final Holder<Dialog> dialog) {
        this.connection.send(new ClientboundShowDialogPacket(dialog));
    }
    
    public int nextContainerCounter() {
        return this.containerCounter = this.containerCounter % 100 + 1;
    }
    
    @Override
    public OptionalInt openMenu(final MenuProvider menu) {
        if (menu == null) {
            return OptionalInt.empty();
        }
        this.nextContainerCounter();
        AbstractContainerMenu abstractContainerMenu = menu.createMenu(this.containerCounter, this.getInventory(), this);
        Component title = null;
        if (abstractContainerMenu != null) {
            abstractContainerMenu.setTitle(menu.getDisplayName());
            final boolean cancelled = false;
            final Pair<net.kyori.adventure.text.Component, AbstractContainerMenu> result = CraftEventFactory.callInventoryOpenEventWithTitle(this, abstractContainerMenu, cancelled);
            abstractContainerMenu = result.getSecond();
            title = PaperAdventure.asVanilla(result.getFirst());
            if (abstractContainerMenu == null && !cancelled) {
                if (menu instanceof final Container container) {
                    container.stopOpen(this);
                }
                else if (menu instanceof final ChestBlock.DoubleInventory doubleInventory) {
                    doubleInventory.container.stopOpen(this);
                }
                else if (!super.enderChestInventory.isActiveChest(null)) {
                    super.enderChestInventory.stopOpen(this);
                }
                return OptionalInt.empty();
            }
        }
        if (abstractContainerMenu == null) {
            if (this.isSpectator()) {
                this.displayClientMessage(Component.translatable("container.spectatorCantOpen").withStyle(ChatFormatting.RED), true);
            }
            return OptionalInt.empty();
        }
        if (UniverseConfig.enableParallelWorldTicking && !this.hasTickedAtLeastOnceInNewWorld) {
            return OptionalInt.empty();
        }
        super.containerMenu = abstractContainerMenu;
        if (!this.isImmobile()) {
            final ServerGamePacketListenerImpl connection = this.connection;
            final int containerId = abstractContainerMenu.containerId;
            final MenuType<?> type = abstractContainerMenu.getType();
            final Component obj = title;
            final AbstractContainerMenu obj2 = abstractContainerMenu;
            Objects.requireNonNull(obj2);
            connection.send(new ClientboundOpenScreenPacket(containerId, type, Objects.requireNonNullElseGet(obj, obj2::getTitle)));
        }
        this.initMenu(abstractContainerMenu);
        return OptionalInt.of(this.containerCounter);
    }
    
    @Override
    public void sendMerchantOffers(final int containerId, final MerchantOffers offers, final int level, final int xp, final boolean showProgress, final boolean canRestock) {
        this.connection.send(new ClientboundMerchantOffersPacket(containerId, offers, level, xp, showProgress, canRestock));
    }
    
    @Override
    public void openHorseInventory(final AbstractHorse horse, final Container inventory) {
        this.nextContainerCounter();
        AbstractContainerMenu container = new HorseInventoryMenu(this.containerCounter, this.getInventory(), inventory, horse, horse.getInventoryColumns());
        container.setTitle(horse.getDisplayName());
        container = CraftEventFactory.callInventoryOpenEvent(this, container);
        if (container == null) {
            inventory.stopOpen(this);
            return;
        }
        if (super.containerMenu != super.inventoryMenu) {
            this.closeContainer(InventoryCloseEvent.Reason.OPEN_NEW);
        }
        final int inventoryColumns = horse.getInventoryColumns();
        this.connection.send(new ClientboundMountScreenOpenPacket(this.containerCounter, inventoryColumns, horse.getId()));
        this.initMenu(super.containerMenu = container);
    }
    
    @Override
    public void openNautilusInventory(final AbstractNautilus nautilus, final Container inventory) {
        this.nextContainerCounter();
        AbstractContainerMenu menu = new NautilusInventoryMenu(this.containerCounter, this.getInventory(), inventory, nautilus, nautilus.getInventoryColumns());
        menu.setTitle(nautilus.getDisplayName());
        menu = CraftEventFactory.callInventoryOpenEvent(this, menu);
        if (menu == null) {
            inventory.stopOpen(this);
            return;
        }
        if (super.containerMenu != super.inventoryMenu) {
            this.closeContainer();
        }
        final int inventoryColumns = nautilus.getInventoryColumns();
        this.connection.send(new ClientboundMountScreenOpenPacket(this.containerCounter, inventoryColumns, nautilus.getId()));
        this.initMenu(super.containerMenu = menu);
    }
    
    @Override
    public void openItemGui(final ItemStack stack, final InteractionHand hand) {
        if (stack.has(DataComponents.WRITTEN_BOOK_CONTENT)) {
            if (WrittenBookContent.resolveForItem(stack, this.createCommandSourceStack(), this)) {
                super.containerMenu.broadcastChanges();
            }
            this.connection.send(new ClientboundOpenBookPacket(hand));
        }
    }
    
    @Override
    public void openCommandBlock(final CommandBlockEntity commandBlock) {
        this.connection.send(ClientboundBlockEntityDataPacket.create(commandBlock, BlockEntity::saveCustomOnly));
    }
    
    @Override
    public void closeContainer() {
        this.closeContainer(InventoryCloseEvent.Reason.UNKNOWN);
    }
    
    @Override
    public void closeContainer(final InventoryCloseEvent.Reason reason) {
        CraftEventFactory.handleInventoryCloseEvent(this, reason);
        this.connection.send(new ClientboundContainerClosePacket(super.containerMenu.containerId));
        this.doCloseContainer();
    }
    
    @Override
    public void closeUnloadedInventory(final InventoryCloseEvent.Reason reason) {
        CraftEventFactory.handleInventoryCloseEvent(this, reason);
        this.connection.send(new ClientboundContainerClosePacket(super.containerMenu.containerId));
        super.containerMenu = super.inventoryMenu;
    }
    
    public void doCloseContainer() {
        super.containerMenu.removed(this);
        super.inventoryMenu.transferState(super.containerMenu);
        super.containerMenu = super.inventoryMenu;
    }
    
    @Override
    public void rideTick() {
        final double x = this.getX();
        final double y = this.getY();
        final double z = this.getZ();
        super.rideTick();
        this.checkRidingStatistics(this.getX() - x, this.getY() - y, this.getZ() - z);
    }
    
    public void checkMovementStatistics(final double dx, final double dy, final double dz) {
        if (!this.isPassenger() && !didNotMove(dx, dy, dz)) {
            if (this.isSwimming()) {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 100.0f);
                if (rounded > 0) {
                    this.awardStat(Stats.SWIM_ONE_CM, rounded);
                    this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.SWIM);
                }
            }
            else if (super.isEyeInWater) {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 100.0f);
                if (rounded > 0) {
                    this.awardStat(Stats.WALK_UNDER_WATER_ONE_CM, rounded);
                    this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.WALK_UNDERWATER);
                }
            }
            else if (this.isInWater()) {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dz * dz) * 100.0f);
                if (rounded > 0) {
                    this.awardStat(Stats.WALK_ON_WATER_ONE_CM, rounded);
                    this.causeFoodExhaustion(this.level().spigotConfig.swimMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.WALK_ON_WATER);
                }
            }
            else if (this.onClimbable()) {
                if (dy > 0.0) {
                    this.awardStat(Stats.CLIMB_ONE_CM, (int)Math.round(dy * 100.0));
                }
            }
            else if (this.onGround()) {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dz * dz) * 100.0f);
                if (rounded > 0) {
                    if (this.isSprinting()) {
                        this.awardStat(Stats.SPRINT_ONE_CM, rounded);
                        this.causeFoodExhaustion(this.level().spigotConfig.sprintMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.SPRINT);
                    }
                    else if (this.isCrouching()) {
                        this.awardStat(Stats.CROUCH_ONE_CM, rounded);
                        this.causeFoodExhaustion(this.level().spigotConfig.otherMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.CROUCH);
                    }
                    else {
                        this.awardStat(Stats.WALK_ONE_CM, rounded);
                        this.causeFoodExhaustion(this.level().spigotConfig.otherMultiplier * rounded * 0.01f, EntityExhaustionEvent.ExhaustionReason.WALK);
                    }
                }
            }
            else if (this.isFallFlying()) {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 100.0f);
                this.awardStat(Stats.AVIATE_ONE_CM, rounded);
            }
            else {
                final int rounded = Math.round((float)Math.sqrt(dx * dx + dz * dz) * 100.0f);
                if (rounded > 25) {
                    this.awardStat(Stats.FLY_ONE_CM, rounded);
                }
            }
        }
    }
    
    private void checkRidingStatistics(final double dx, final double dy, final double dz) {
        if (this.isPassenger() && !didNotMove(dx, dy, dz)) {
            final int rounded = Math.round((float)Math.sqrt(dx * dx + dy * dy + dz * dz) * 100.0f);
            final Entity vehicle = this.getVehicle();
            if (vehicle instanceof AbstractMinecart) {
                this.awardStat(Stats.MINECART_ONE_CM, rounded);
            }
            else if (vehicle instanceof AbstractBoat) {
                this.awardStat(Stats.BOAT_ONE_CM, rounded);
            }
            else if (vehicle instanceof Pig) {
                this.awardStat(Stats.PIG_ONE_CM, rounded);
            }
            else if (vehicle instanceof AbstractHorse) {
                this.awardStat(Stats.HORSE_ONE_CM, rounded);
            }
            else if (vehicle instanceof Strider) {
                this.awardStat(Stats.STRIDER_ONE_CM, rounded);
            }
            else if (vehicle instanceof HappyGhast) {
                this.awardStat(Stats.HAPPY_GHAST_ONE_CM, rounded);
            }
            else if (vehicle instanceof AbstractNautilus) {
                this.awardStat(Stats.NAUTILUS_ONE_CM, rounded);
            }
        }
    }
    
    private static boolean didNotMove(final double dx, final double dy, final double dz) {
        return dx == 0.0 && dy == 0.0 && dz == 0.0;
    }
    
    @Override
    public void awardStat(final Stat<?> stat, final int amount) {
        if (UniverseConfig.disablePlayerStats) {
            return;
        }
        this.stats.increment(this, stat, amount);
        this.level().getCraftServer().getScoreboardManager().forAllObjectives(stat, this, scoreAccess -> scoreAccess.add(amount));
    }
    
    @Override
    public void resetStat(final Stat<?> stat) {
        this.stats.setValue(this, stat, 0);
        this.level().getCraftServer().getScoreboardManager().forAllObjectives(stat, this, ScoreAccess::reset);
    }
    
    @Override
    public int awardRecipes(final Collection<RecipeHolder<?>> recipes) {
        return this.recipeBook.addRecipes(recipes, this);
    }
    
    @Override
    public void triggerRecipeCrafted(final RecipeHolder<?> recipe, final List<ItemStack> items) {
        CriteriaTriggers.RECIPE_CRAFTED.trigger(this, recipe.id(), items);
    }
    
    @Override
    public void awardRecipesByKey(final List<ResourceKey<Recipe<?>>> recipes) {
        final List<RecipeHolder<?>> list = recipes.stream().flatMap(key -> this.server.getRecipeManager().byKey(key).stream()).collect((Collector<? super Object, ?, List<RecipeHolder<?>>>)Collectors.toList());
        this.awardRecipes(list);
    }
    
    @Override
    public int resetRecipes(final Collection<RecipeHolder<?>> recipes) {
        return this.recipeBook.removeRecipes(recipes, this);
    }
    
    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
        this.awardStat(Stats.JUMP);
        if (this.isSprinting()) {
            this.causeFoodExhaustion(this.level().spigotConfig.jumpSprintExhaustion, EntityExhaustionEvent.ExhaustionReason.JUMP_SPRINT);
        }
        else {
            this.causeFoodExhaustion(this.level().spigotConfig.jumpWalkExhaustion, EntityExhaustionEvent.ExhaustionReason.JUMP);
        }
    }
    
    @Override
    public void giveExperiencePoints(final int xpPoints) {
        if (xpPoints != 0) {
            super.giveExperiencePoints(xpPoints);
            this.lastSentExp = -1;
        }
    }
    
    public void disconnect() {
        this.disconnected = true;
        this.ejectPassengers();
        if (this.isPassenger() && this.getVehicle() instanceof ServerPlayer) {
            this.stopRiding();
        }
        if (this.isSleeping()) {
            this.stopSleepInBed(true, false);
        }
    }
    
    public boolean hasDisconnected() {
        return this.disconnected;
    }
    
    public void resetSentInfo() {
        this.lastSentHealth = -1.0E8f;
        this.lastSentExp = -1;
    }
    
    @Override
    public void displayClientMessage(final Component message, final boolean overlay) {
        this.sendSystemMessage(message, overlay);
    }
    
    @Override
    public void completeUsingItem() {
        if (!super.useItem.isEmpty() && this.isUsingItem()) {
            this.connection.send(new ClientboundEntityEventPacket(this, (byte)9));
            super.completeUsingItem();
        }
    }
    
    @Override
    public void lookAt(final EntityAnchorArgument.Anchor anchor, final Vec3 target) {
        super.lookAt(anchor, target);
        this.connection.send(new ClientboundPlayerLookAtPacket(anchor, target.x, target.y, target.z));
    }
    
    public void lookAt(final EntityAnchorArgument.Anchor fromAnchor, final Entity entity, final EntityAnchorArgument.Anchor toAnchor) {
        final Vec3 vec3 = toAnchor.apply(entity);
        super.lookAt(fromAnchor, vec3);
        this.connection.send(new ClientboundPlayerLookAtPacket(fromAnchor, entity, toAnchor));
    }
    
    public void restoreFrom(final ServerPlayer that, final boolean keepEverything) {
        this.wardenSpawnTracker = that.wardenSpawnTracker;
        this.chatSession = that.chatSession;
        this.gameMode.setGameModeForPlayer(that.gameMode.getGameModeForPlayer(), that.gameMode.getPreviousGameModeForPlayer());
        this.onUpdateAbilities();
        this.getAttributes().assignBaseValues(that.getAttributes());
        if (keepEverything) {
            this.setHealth(that.getHealth());
            super.foodData = that.foodData;
            for (MobEffectInstance mobEffectInstance : that.getActiveEffects()) {}
            this.transferInventoryXpAndScore(that);
            super.portalProcess = that.portalProcess;
        }
        else if (this.level().getGameRules().get(GameRules.KEEP_INVENTORY) || that.isSpectator()) {
            this.transferInventoryXpAndScore(that);
        }
        super.enchantmentSeed = that.enchantmentSeed;
        super.enderChestInventory = that.enderChestInventory;
        this.getEntityData().set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, (Byte)that.getEntityData().get((EntityDataAccessor<T>)Avatar.DATA_PLAYER_MODE_CUSTOMISATION));
        this.lastSentExp = -1;
        this.lastSentHealth = -1.0f;
        this.lastSentFood = -1;
        this.seenCredits = that.seenCredits;
        this.enteredNetherPosition = that.enteredNetherPosition;
        this.chunkTrackingView = that.chunkTrackingView;
        this.requestedDebugSubscriptions = that.requestedDebugSubscriptions;
        this.setShoulderEntityLeft(that.getShoulderEntityLeft());
        this.setShoulderEntityRight(that.getShoulderEntityRight());
        this.setLastDeathLocation(that.getLastDeathLocation());
        this.waypointIcon().copyFrom(that.waypointIcon());
    }
    
    private void transferInventoryXpAndScore(final Player player) {
        this.getInventory().replaceWith(player.getInventory());
        super.experienceLevel = player.experienceLevel;
        super.totalExperience = player.totalExperience;
        super.experienceProgress = player.experienceProgress;
        this.setScore(player.getScore());
    }
    
    @Override
    protected void onEffectAdded(final MobEffectInstance effectInstance, final Entity entity) {
        super.onEffectAdded(effectInstance, entity);
        this.connection.send(new ClientboundUpdateMobEffectPacket(this.getId(), effectInstance, true));
        if (effectInstance.is(MobEffects.LEVITATION)) {
            this.levitationStartTime = super.tickCount;
            this.levitationStartPos = this.position();
        }
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, entity);
    }
    
    @Override
    protected void onEffectUpdated(final MobEffectInstance effectInstance, final boolean forced, final Entity entity) {
        super.onEffectUpdated(effectInstance, forced, entity);
        this.connection.send(new ClientboundUpdateMobEffectPacket(this.getId(), effectInstance, false));
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, entity);
    }
    
    @Override
    protected void onEffectsRemoved(final Collection<MobEffectInstance> effects) {
        super.onEffectsRemoved(effects);
        for (final MobEffectInstance mobEffectInstance : effects) {
            this.connection.send(new ClientboundRemoveMobEffectPacket(this.getId(), mobEffectInstance.getEffect()));
            if (mobEffectInstance.is(MobEffects.LEVITATION)) {
                this.levitationStartPos = null;
            }
        }
        CriteriaTriggers.EFFECTS_CHANGED.trigger(this, (Entity)null);
    }
    
    @Override
    public void dismountTo(final double x, final double y, final double z) {
        this.teleportTo(x, y, z, PlayerTeleportEvent.TeleportCause.DISMOUNT);
    }
    
    @Override
    public void teleportTo(final double x, final double y, final double z) {
        this.teleportTo(x, y, z, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public void teleportTo(final double x, final double y, final double z, final PlayerTeleportEvent.TeleportCause cause) {
        this.connection.teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, 0.0f, 0.0f), Relative.union(Relative.DELTA, Relative.ROTATION), cause);
    }
    
    @Override
    public void teleportRelative(final double dx, final double dy, final double dz) {
        this.connection.teleport(new PositionMoveRotation(new Vec3(dx, dy, dz), Vec3.ZERO, 0.0f, 0.0f), Relative.ALL);
    }
    
    @Override
    public boolean teleportTo(final ServerLevel level, final double x, final double y, final double z, final Set<Relative> relativeMovements, final float yaw, final float pitch, final boolean setCamera, final PlayerTeleportEvent.TeleportCause cause) {
        if (this.isSleeping()) {
            this.stopSleepInBed(true, true);
        }
        if (setCamera) {
            this.setCamera(this);
        }
        final boolean flag = super.teleportTo(level, x, y, z, relativeMovements, yaw, pitch, setCamera, cause);
        if (flag) {
            this.setYHeadRot(relativeMovements.contains(Relative.Y_ROT) ? (this.getYHeadRot() + yaw) : yaw);
            this.connection.resetFlyingTicks();
        }
        return flag;
    }
    
    @Override
    public void snapTo(final double x, final double y, final double z) {
        super.snapTo(x, y, z);
        this.connection.resetPosition();
    }
    
    @Override
    public void crit(final Entity target) {
        this.level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(target, 4));
    }
    
    @Override
    public void magicCrit(final Entity target) {
        this.level().getChunkSource().sendToTrackingPlayersAndSelf(this, new ClientboundAnimatePacket(target, 5));
    }
    
    @Override
    public void onUpdateAbilities() {
        if (this.connection != null) {
            this.connection.send(new ClientboundPlayerAbilitiesPacket(this.getAbilities()));
            this.updateInvisibilityStatus();
        }
    }
    
    @Override
    public ServerLevel level() {
        return (ServerLevel)super.level();
    }
    
    public boolean setGameMode(final GameType gameMode) {
        final PlayerGameModeChangeEvent event = this.setGameMode(gameMode, PlayerGameModeChangeEvent.Cause.UNKNOWN, null);
        return event != null && !event.isCancelled();
    }
    
    public PlayerGameModeChangeEvent setGameMode(final GameType gameMode, final PlayerGameModeChangeEvent.Cause cause, final net.kyori.adventure.text.Component message) {
        final boolean isSpectator = this.isSpectator();
        final PlayerGameModeChangeEvent event = this.gameMode.changeGameModeForPlayer(gameMode, cause, message);
        if (event == null) {
            return null;
        }
        if (event.isCancelled()) {
            return event;
        }
        this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.CHANGE_GAME_MODE, (float)gameMode.getId()));
        if (gameMode == GameType.SPECTATOR) {
            this.removeEntitiesOnShoulder();
            this.stopRiding();
            this.stopUsingItem();
            EnchantmentHelper.stopLocationBasedEffects(this);
        }
        else {
            this.setCamera(this);
            if (isSpectator) {
                EnchantmentHelper.runLocationChangedEffects(this.level(), this);
            }
        }
        this.onUpdateAbilities();
        this.updateEffectVisibility();
        return event;
    }
    
    @Override
    public GameType gameMode() {
        return this.gameMode.getGameModeForPlayer();
    }
    
    public CommandSource commandSource() {
        return this.commandSource;
    }
    
    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(this.commandSource(), this.position(), this.getRotationVector(), this.level(), this.permissions(), this.getPlainTextName(), this.getDisplayName(), this.server, this);
    }
    
    public void sendSystemMessage(final Component message) {
        this.sendSystemMessage(message, false);
    }
    
    public void sendSystemMessage(final Component message, final boolean overlay) {
        if (this.acceptsSystemMessages(overlay)) {
            this.connection.send(new ClientboundSystemChatPacket(message, overlay), PacketSendListener.exceptionallySend(() -> {
                if (this.acceptsSystemMessages(false)) {
                    final int i = 256;
                    final String string = message.getString(256);
                    final Component component = Component.literal(string).withStyle(ChatFormatting.YELLOW);
                    new ClientboundSystemChatPacket(Component.translatable("multiplayer.message_not_delivered", component).withStyle(ChatFormatting.RED), false);
                    return;
                }
                else {
                    return null;
                }
            }));
        }
    }
    
    public void sendChatMessage(final OutgoingChatMessage message, final boolean filtered, final ChatType.Bound boundChatType) {
        this.sendChatMessage(message, filtered, boundChatType, null);
    }
    
    public void sendChatMessage(final OutgoingChatMessage message, final boolean filtered, final ChatType.Bound boundChatType, final Component unsigned) {
        if (this.acceptsChatMessages()) {
            message.sendToPlayer(this, filtered, boundChatType, unsigned);
        }
    }
    
    public String getIpAddress() {
        final SocketAddress remoteAddress = this.connection.getRemoteAddress();
        String addrString;
        if (remoteAddress instanceof final InetSocketAddress inetSocketAddress) {
            addrString = InetAddresses.toAddrString(inetSocketAddress.getAddress());
        }
        else {
            addrString = "<unknown>";
        }
        return addrString;
    }
    
    public void updateOptions(final ClientInformation clientInformation) {
        new PlayerClientOptionsChangeEvent(this.getBukkitEntity(), Util.make(new IdentityHashMap(), map -> {
            map.put(ClientOption.LOCALE, clientInformation.language());
            map.put(ClientOption.VIEW_DISTANCE, clientInformation.viewDistance());
            map.put(ClientOption.CHAT_VISIBILITY, ClientOption.ChatVisibility.valueOf(clientInformation.chatVisibility().name()));
            map.put(ClientOption.CHAT_COLORS_ENABLED, clientInformation.chatColors());
            map.put(ClientOption.SKIN_PARTS, new PaperSkinParts(clientInformation.modelCustomisation()));
            map.put(ClientOption.MAIN_HAND, (clientInformation.mainHand() == HumanoidArm.LEFT) ? MainHand.LEFT : MainHand.RIGHT);
            map.put(ClientOption.TEXT_FILTERING_ENABLED, clientInformation.textFilteringEnabled());
            map.put(ClientOption.ALLOW_SERVER_LISTINGS, clientInformation.allowsListing());
            map.put(ClientOption.PARTICLE_VISIBILITY, ClientOption.ParticleVisibility.valueOf(clientInformation.particleStatus().name()));
            return;
        })).callEvent();
        if (this.getMainArm() != clientInformation.mainHand()) {
            final PlayerChangedMainHandEvent event = new PlayerChangedMainHandEvent(this.getBukkitEntity(), (clientInformation.mainHand() == HumanoidArm.LEFT) ? MainHand.LEFT : MainHand.RIGHT);
            this.server.server.getPluginManager().callEvent(event);
        }
        if (this.language == null || !this.language.equals(clientInformation.language())) {
            final PlayerLocaleChangeEvent event2 = new PlayerLocaleChangeEvent(this.getBukkitEntity(), clientInformation.language());
            this.server.server.getPluginManager().callEvent(event2);
        }
        this.updateOptionsNoEvents(clientInformation);
    }
    
    public void updateOptionsNoEvents(final ClientInformation clientInformation) {
        this.language = clientInformation.language();
        this.adventure$locale = Objects.requireNonNullElse(Translator.parseLocale(this.language), Locale.US);
        this.requestedViewDistance = clientInformation.viewDistance();
        this.chatVisibility = clientInformation.chatVisibility();
        this.canChatColor = clientInformation.chatColors();
        this.textFilteringEnabled = clientInformation.textFilteringEnabled();
        this.allowsListing = clientInformation.allowsListing();
        this.particleStatus = clientInformation.particleStatus();
        this.getEntityData().set(Avatar.DATA_PLAYER_MODE_CUSTOMISATION, (byte)clientInformation.modelCustomisation());
        this.getEntityData().set(Avatar.DATA_PLAYER_MAIN_HAND, clientInformation.mainHand());
    }
    
    public ClientInformation clientInformation() {
        final int i = this.getEntityData().get(Avatar.DATA_PLAYER_MODE_CUSTOMISATION);
        return new ClientInformation(this.language, this.requestedViewDistance, this.chatVisibility, this.canChatColor, i, this.getMainArm(), this.textFilteringEnabled, this.allowsListing, this.particleStatus);
    }
    
    public boolean canChatInColor() {
        return this.canChatColor;
    }
    
    public ChatVisiblity getChatVisibility() {
        return this.chatVisibility;
    }
    
    private boolean acceptsSystemMessages(final boolean overlay) {
        return this.chatVisibility != ChatVisiblity.HIDDEN || overlay;
    }
    
    private boolean acceptsChatMessages() {
        return this.chatVisibility == ChatVisiblity.FULL;
    }
    
    public int requestedViewDistance() {
        return this.requestedViewDistance;
    }
    
    public void sendServerStatus(final ServerStatus serverStatus) {
        this.connection.send(new ClientboundServerDataPacket(serverStatus.description(), serverStatus.favicon().map((Function<? super ServerStatus.Favicon, ? extends byte[]>)ServerStatus.Favicon::iconBytes)));
    }
    
    @Override
    public PermissionSet permissions() {
        return this.server.getProfilePermissions(this.nameAndId());
    }
    
    public void resetLastActionTime() {
        this.lastActionTime = Util.getMillis();
    }
    
    public ServerStatsCounter getStats() {
        return this.stats;
    }
    
    public ServerRecipeBook getRecipeBook() {
        return this.recipeBook;
    }
    
    @Override
    protected void updateInvisibilityStatus() {
        if (this.isSpectator()) {
            this.removeEffectParticles();
            this.setInvisible(true);
        }
        else {
            super.updateInvisibilityStatus();
        }
    }
    
    public Entity getCamera() {
        return (this.camera == null) ? this : this.camera;
    }
    
    public void setCamera(final Entity entityToSpectate) {
        final Entity camera = this.getCamera();
        this.camera = ((entityToSpectate == null) ? this : entityToSpectate);
        if (camera != this.camera) {
            if (this.camera == this) {
                final PlayerStopSpectatingEntityEvent playerStopSpectatingEntityEvent = new PlayerStopSpectatingEntityEvent(this.getBukkitEntity(), camera.getBukkitEntity());
                if (!playerStopSpectatingEntityEvent.callEvent()) {
                    this.camera = camera;
                    return;
                }
            }
            else {
                final PlayerStartSpectatingEntityEvent playerStartSpectatingEntityEvent = new PlayerStartSpectatingEntityEvent(this.getBukkitEntity(), camera.getBukkitEntity(), entityToSpectate.getBukkitEntity());
                if (!playerStartSpectatingEntityEvent.callEvent()) {
                    this.camera = camera;
                    return;
                }
            }
            final Level level = this.camera.level();
            if (level instanceof final ServerLevel serverLevel) {
                this.teleportTo(serverLevel, this.camera.getX(), this.camera.getY(), this.camera.getZ(), Set.of(), this.getYRot(), this.getXRot(), false, PlayerTeleportEvent.TeleportCause.SPECTATE);
            }
            if (entityToSpectate != null) {
                this.level().getChunkSource().move(this);
            }
            this.connection.send(new ClientboundSetCameraPacket(this.camera));
            this.connection.resetPosition();
        }
    }
    
    @Override
    protected void processPortalCooldown() {
        if (!this.isChangingDimension) {
            super.processPortalCooldown();
        }
    }
    
    @Override
    public void attack(final Entity target) {
        if (this.isSpectator()) {
            this.setCamera(target);
        }
        else {
            super.attack(target);
        }
    }
    
    public long getLastActionTime() {
        return this.lastActionTime;
    }
    
    public Component getTabListDisplayName() {
        return this.listName;
    }
    
    public int getTabListOrder() {
        return this.listOrder;
    }
    
    @Override
    public void swing(final InteractionHand hand) {
        super.swing(hand);
        if (!UniverseConfig.fixRightClickOffhandCooldown || hand == InteractionHand.MAIN_HAND) {
            this.resetAttackStrengthTicker();
        }
    }
    
    public boolean isChangingDimension() {
        return this.isChangingDimension;
    }
    
    public void hasChangedDimension() {
        this.isChangingDimension = false;
    }
    
    public PlayerAdvancements getAdvancements() {
        return this.advancements;
    }
    
    public RespawnConfig getRespawnConfig() {
        return this.respawnConfig;
    }
    
    public void copyRespawnPosition(final ServerPlayer player) {
        this.setRespawnPosition(player.respawnConfig, false);
    }
    
    public void setRespawnPosition(final RespawnConfig respawnConfig, final boolean displayInChat) {
        this.setRespawnPosition(respawnConfig, displayInChat, PlayerSetSpawnEvent.Cause.UNKNOWN);
    }
    
    public boolean setRespawnPosition(RespawnConfig respawnConfig, final boolean displayInChat, final PlayerSetSpawnEvent.Cause cause) {
        Location spawnLoc = null;
        boolean actuallyDisplayInChat = false;
        if (respawnConfig != null) {
            actuallyDisplayInChat = (displayInChat && !respawnConfig.isSamePosition(this.respawnConfig));
            spawnLoc = CraftLocation.toBukkit(respawnConfig.respawnData().pos(), this.server.getLevel(respawnConfig.respawnData().dimension()));
            spawnLoc.setYaw(respawnConfig.respawnData().yaw());
            spawnLoc.setPitch(respawnConfig.respawnData().pitch());
        }
        final PlayerSpawnChangeEvent dumbEvent = new PlayerSpawnChangeEvent(this.getBukkitEntity(), spawnLoc, respawnConfig != null && respawnConfig.forced(), (cause == PlayerSetSpawnEvent.Cause.PLAYER_RESPAWN) ? PlayerSpawnChangeEvent.Cause.RESET : PlayerSpawnChangeEvent.Cause.valueOf(cause.name()));
        dumbEvent.callEvent();
        final PlayerSetSpawnEvent event = new PlayerSetSpawnEvent(this.getBukkitEntity(), cause, dumbEvent.getNewSpawn(), dumbEvent.isForced(), actuallyDisplayInChat, actuallyDisplayInChat ? PaperAdventure.asAdventure(ServerPlayer.SPAWN_SET_MESSAGE) : null);
        event.setCancelled(dumbEvent.isCancelled());
        if (!event.callEvent()) {
            return false;
        }
        if (event.getLocation() != null) {
            respawnConfig = new RespawnConfig(LevelData.RespawnData.of(((CraftWorld)event.getLocation().getWorld()).getHandle().dimension(), CraftLocation.toBlockPosition(event.getLocation()), event.getLocation().getYaw(), event.getLocation().getPitch()), event.isForced());
            if (event.willNotifyPlayer() && event.getNotification() != null) {
                this.sendSystemMessage(PaperAdventure.asVanilla(event.getNotification()));
            }
        }
        this.respawnConfig = respawnConfig;
        return true;
    }
    
    public SectionPos getLastSectionPos() {
        return this.lastSectionPos;
    }
    
    public void setLastSectionPos(final SectionPos sectionPos) {
        this.lastSectionPos = sectionPos;
    }
    
    public ChunkTrackingView getChunkTrackingView() {
        return this.chunkTrackingView;
    }
    
    public void setChunkTrackingView(final ChunkTrackingView chunkTrackingView) {
        this.chunkTrackingView = chunkTrackingView;
    }
    
    @Override
    public ItemEntity drop(final ItemStack droppedItem, final boolean dropAround, final boolean traceItem, final boolean callEvent, final Consumer<Item> entityOperation) {
        return this.drop(droppedItem, dropAround, traceItem, callEvent, entityOperation, false);
    }
    
    @Override
    public ItemEntity drop(final ItemStack droppedItem, final boolean dropAround, final boolean traceItem, final boolean callEvent, final Consumer<Item> entityOperation, final boolean oldDropBehavior) {
        final ItemEntity itemEntity = super.drop(droppedItem, dropAround, traceItem, callEvent, entityOperation, oldDropBehavior);
        final ItemStack itemStack = (itemEntity != null) ? itemEntity.getItem() : ItemStack.EMPTY;
        if (traceItem && !itemStack.isEmpty()) {
            this.awardStat(Stats.ITEM_DROPPED.get(itemStack.getItem()), itemStack.getCount());
            this.awardStat(Stats.DROP);
        }
        if (itemStack.is(Items.FILLED_MAP)) {
            final MapItemSavedData mapData = MapItem.getSavedData(itemStack, this.level());
            if (mapData != null) {
                mapData.tickCarriedBy(this, itemStack);
            }
        }
        return itemEntity;
    }
    
    public TextFilter getTextFilter() {
        return this.textFilter;
    }
    
    public void setServerLevel(final ServerLevel level) {
        this.setLevel(level);
        this.gameMode.setLevel(level);
    }
    
    private static GameType readPlayerMode(final ValueInput input, final String key) {
        return input.read(key, GameType.LEGACY_ID_CODEC).orElse(null);
    }
    
    private GameType calculateGameModeForNewPlayer(final GameType gameType) {
        final GameType forcedGameType = this.server.getForcedGameType();
        if (forcedGameType != null) {
            return forcedGameType;
        }
        return (gameType != null) ? gameType : this.server.getDefaultGameType();
    }
    
    private void storeGameTypes(final ValueOutput output) {
        output.store("playerGameType", GameType.LEGACY_ID_CODEC, this.gameMode.getGameModeForPlayer());
        final GameType previousGameModeForPlayer = this.gameMode.getPreviousGameModeForPlayer();
        output.storeNullable("previousPlayerGameType", GameType.LEGACY_ID_CODEC, previousGameModeForPlayer);
    }
    
    @Override
    public boolean isTextFilteringEnabled() {
        return this.textFilteringEnabled;
    }
    
    public boolean shouldFilterMessageTo(final ServerPlayer player) {
        return player != this && (this.textFilteringEnabled || player.textFilteringEnabled);
    }
    
    @Override
    public boolean mayInteract(final ServerLevel level, final BlockPos pos) {
        return super.mayInteract(level, pos) && level.mayInteract(this, pos);
    }
    
    @Override
    protected void updateUsingItem(final ItemStack usingItem) {
        CriteriaTriggers.USING_ITEM.trigger(this, usingItem);
        super.updateUsingItem(usingItem);
    }
    
    public boolean drop(final boolean dropStack) {
        final Inventory inventory = this.getInventory();
        final ItemStack itemStack = inventory.removeFromSelected(dropStack);
        super.containerMenu.findSlot(inventory, inventory.getSelectedSlot()).ifPresent(slot -> super.containerMenu.setRemoteSlot(slot, inventory.getSelectedItem()));
        if (super.useItem.isEmpty()) {
            this.stopUsingItem();
        }
        return this.drop(itemStack, false, true) != null;
    }
    
    @Override
    public void handleExtraItemsCreatedOnUse(final ItemStack stack) {
        if (!this.getInventory().add(stack)) {
            this.drop(stack, false);
        }
    }
    
    public boolean allowsListing() {
        return this.allowsListing;
    }
    
    @Override
    public Optional<WardenSpawnTracker> getWardenSpawnTracker() {
        return Optional.of(this.wardenSpawnTracker);
    }
    
    public void setSpawnExtraParticlesOnFall(final boolean spawnExtraParticlesOnFall) {
        this.spawnExtraParticlesOnFall = spawnExtraParticlesOnFall;
    }
    
    @Override
    public void onItemPickup(final ItemEntity itemEntity) {
        super.onItemPickup(itemEntity);
        final Entity owner = itemEntity.getOwner();
        if (owner != null) {
            CriteriaTriggers.THROWN_ITEM_PICKED_UP_BY_PLAYER.trigger(this, itemEntity.getItem(), owner);
        }
    }
    
    public void setChatSession(final RemoteChatSession chatSession) {
        this.chatSession = chatSession;
    }
    
    public RemoteChatSession getChatSession() {
        return (this.chatSession != null && this.chatSession.hasExpired()) ? null : this.chatSession;
    }
    
    @Override
    public void indicateDamage(final double xDistance, final double zDistance) {
        super.hurtDir = (float)(Mth.atan2(zDistance, xDistance) * 180.0 / 3.1415927410125732 - this.getYRot());
        this.connection.send(new ClientboundHurtAnimationPacket(this));
    }
    
    @Override
    public boolean startRiding(final Entity entity, final boolean force, final boolean triggerEvents) {
        if (super.startRiding(entity, force, triggerEvents)) {
            entity.positionRider(this);
            this.connection.teleport(new PositionMoveRotation(this.position(), Vec3.ZERO, 0.0f, 0.0f), Relative.ROTATION);
            if (entity instanceof final LivingEntity livingEntity) {
                this.server.getPlayerList().sendActiveEffects(livingEntity, this.connection);
            }
            this.connection.send(new ClientboundSetPassengersPacket(entity));
            return true;
        }
        return false;
    }
    
    @Override
    public void removeVehicle(final boolean suppressCancellation) {
        final Entity vehicle = this.getVehicle();
        super.removeVehicle(suppressCancellation);
        if (vehicle instanceof final LivingEntity livingEntity) {
            for (final MobEffectInstance mobEffectInstance : livingEntity.getActiveEffects()) {
                this.connection.send(new ClientboundRemoveMobEffectPacket(vehicle.getId(), mobEffectInstance.getEffect()));
            }
        }
        if (vehicle != null) {
            this.connection.send(new ClientboundSetPassengersPacket(vehicle));
        }
    }
    
    public CommonPlayerSpawnInfo createCommonSpawnInfo(final ServerLevel level) {
        return new CommonPlayerSpawnInfo(level.dimensionTypeRegistration(), level.dimension(), BiomeManager.obfuscateSeed(level.getSeed()), this.gameMode.getGameModeForPlayer(), this.gameMode.getPreviousGameModeForPlayer(), level.isDebug(), level.isFlat(), this.getLastDeathLocation(), this.getPortalCooldown(), level.getSeaLevel());
    }
    
    public void setRaidOmenPosition(final BlockPos raidOmenPosition) {
        this.raidOmenPosition = raidOmenPosition;
    }
    
    public void clearRaidOmenPosition() {
        this.raidOmenPosition = null;
    }
    
    public BlockPos getRaidOmenPosition() {
        return this.raidOmenPosition;
    }
    
    @Override
    public Vec3 getKnownMovement() {
        final Entity vehicle = this.getVehicle();
        return (vehicle != null && vehicle.getControllingPassenger() != this) ? vehicle.getKnownMovement() : this.lastKnownClientMovement;
    }
    
    @Override
    public Vec3 getKnownSpeed() {
        final Entity vehicle = this.getVehicle();
        return (vehicle != null && vehicle.getControllingPassenger() != this) ? vehicle.getKnownSpeed() : this.lastKnownClientMovement;
    }
    
    public void setKnownMovement(final Vec3 knownMovement) {
        this.lastKnownClientMovement = knownMovement;
    }
    
    @Override
    protected float getEnchantedDamage(final Entity entity, final float damage, final DamageSource damageSource) {
        return EnchantmentHelper.modifyDamage(this.level(), this.getWeaponItem(), entity, damageSource, damage);
    }
    
    @Override
    public void onEquippedItemBroken(final net.minecraft.world.item.Item item, final EquipmentSlot slot) {
        super.onEquippedItemBroken(item, slot);
        this.awardStat(Stats.ITEM_BROKEN.get(item));
    }
    
    public Input getLastClientInput() {
        return this.lastClientInput;
    }
    
    public void setLastClientInput(final Input lastClientInput) {
        this.lastClientInput = lastClientInput;
    }
    
    public Vec3 getLastClientMoveIntent() {
        final float f = (this.lastClientInput.left() == this.lastClientInput.right()) ? 0.0f : (this.lastClientInput.left() ? 1.0f : -1.0f);
        final float f2 = (this.lastClientInput.forward() == this.lastClientInput.backward()) ? 0.0f : (this.lastClientInput.forward() ? 1.0f : -1.0f);
        return Entity.getInputVector(new Vec3(f, 0.0, f2), 1.0f, this.getYRot());
    }
    
    public void registerEnderPearl(final ThrownEnderpearl enderPearl) {
        this.enderPearls.add(enderPearl);
    }
    
    public void deregisterEnderPearl(final ThrownEnderpearl enderPearl) {
        this.enderPearls.remove(enderPearl);
    }
    
    public Set<ThrownEnderpearl> getEnderPearls() {
        return this.enderPearls;
    }
    
    public CompoundTag getShoulderEntityLeft() {
        return this.shoulderEntityLeft;
    }
    
    public void setShoulderEntityLeft(final CompoundTag tag) {
        this.shoulderEntityLeft = tag;
        this.setShoulderParrotLeft(Player.extractParrotVariant(tag));
    }
    
    public CompoundTag getShoulderEntityRight() {
        return this.shoulderEntityRight;
    }
    
    public void setShoulderEntityRight(final CompoundTag tag) {
        this.shoulderEntityRight = tag;
        this.setShoulderParrotRight(Player.extractParrotVariant(tag));
    }
    
    public long registerAndUpdateEnderPearlTicket(final ThrownEnderpearl enderPearl) {
        final Level level = enderPearl.level();
        if (level instanceof final ServerLevel serverLevel) {
            final ChunkPos chunkPos = enderPearl.chunkPosition();
            this.registerEnderPearl(enderPearl);
            serverLevel.resetEmptyTime();
            return placeEnderPearlTicket(serverLevel, chunkPos) - 1L;
        }
        return 0L;
    }
    
    public static long placeEnderPearlTicket(final ServerLevel level, final ChunkPos pos) {
        if (!level.paperConfig().misc.legacyEnderPearlBehavior) {
            level.getChunkSource().addTicketWithRadius(TicketType.ENDER_PEARL, pos, 2);
        }
        return TicketType.ENDER_PEARL.timeout();
    }
    
    public void requestDebugSubscriptions(final Set<DebugSubscription<?>> subscriptions) {
        this.requestedDebugSubscriptions = Set.copyOf((Collection<? extends DebugSubscription<?>>)subscriptions);
    }
    
    public Set<DebugSubscription<?>> debugSubscriptions() {
        return this.server.debugSubscribers().hasRequiredPermissions(this) ? this.requestedDebugSubscriptions : Set.of();
    }
    
    public long getPlayerTime() {
        if (this.relativeTime) {
            return this.level().getDayTime() + this.timeOffset;
        }
        return this.level().getDayTime() - this.level().getDayTime() % 24000L + this.timeOffset;
    }
    
    public void setPlayerWeather(final WeatherType type, final boolean plugin) {
        if (!plugin && this.weatherType != null) {
            return;
        }
        if (plugin) {
            this.weatherType = type;
        }
        if (type == WeatherType.DOWNFALL) {
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0f));
        }
        else {
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0f));
        }
    }
    
    public void updateWeather(final float oldRain, final float newRain, final float oldThunder, final float newThunder) {
        if (this.weatherType == null) {
            if (oldRain != newRain) {
                this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, newRain));
            }
        }
        else if (this.pluginRainPositionPrevious != this.pluginRainPosition) {
            this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, this.pluginRainPosition));
        }
        if (oldThunder != newThunder) {
            if (this.weatherType == WeatherType.DOWNFALL || this.weatherType == null) {
                this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, newThunder));
            }
            else {
                this.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 0.0f));
            }
        }
    }
    
    public void tickWeather() {
        if (this.weatherType == null) {
            return;
        }
        this.pluginRainPositionPrevious = this.pluginRainPosition;
        if (this.weatherType == WeatherType.DOWNFALL) {
            this.pluginRainPosition += 0.01f;
        }
        else {
            this.pluginRainPosition -= 0.01f;
        }
        this.pluginRainPosition = Mth.clamp(this.pluginRainPosition, 0.0f, 1.0f);
    }
    
    public void resetPlayerWeather() {
        this.weatherType = null;
        this.setPlayerWeather(this.level().getLevelData().isRaining() ? WeatherType.DOWNFALL : WeatherType.CLEAR, false);
    }
    
    @Override
    public String toString() {
        return super.toString() + "(" + this.getScoreboardName() + " at " + this.getX() + "," + this.getY() + "," + this.getZ();
    }
    
    public boolean isImmobile() {
        return super.isImmobile() || (this.connection != null && this.connection.isDisconnected());
    }
    
    public void reset() {
        float exp = 0.0f;
        if (this.keepLevel) {
            exp = super.experienceProgress;
            this.newTotalExp = super.totalExperience;
            this.newLevel = super.experienceLevel;
        }
        this.setHealth(this.getMaxHealth());
        this.stopUsingItem();
        this.setAirSupply(this.getMaxAirSupply());
        this.setRemainingFireTicks(0);
        super.fallDistance = 0.0;
        super.foodData = new FoodData();
        super.experienceLevel = this.newLevel;
        super.totalExperience = this.newTotalExp;
        super.experienceProgress = 0.0f;
        this.setStingerCount(super.deathTime = 0);
        this.setArrowCount(super.removeStingerTime = 0, true);
        super.removeArrowTime = 0;
        this.removeAllEffects(EntityPotionEffectEvent.Cause.DEATH);
        super.effectsDirty = true;
        super.containerMenu = super.inventoryMenu;
        super.lastHurtByPlayer = null;
        super.lastHurtByMob = null;
        super.combatTracker = new CombatTracker(this);
        this.lastSentExp = -1;
        if (this.keepLevel) {
            super.experienceProgress = exp;
        }
        else {
            this.giveExperiencePoints(this.newExp);
        }
        this.keepLevel = false;
        this.setDeltaMovement(0.0, 0.0, 0.0);
        super.skipDropExperience = false;
    }
    
    @Override
    public CraftPlayer getBukkitEntity() {
        return (CraftPlayer)super.getBukkitEntity();
    }
    
    public final void execute(final Runnable task) {
        this.level().execute(task);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CREATIVE_BLOCK_INTERACTION_RANGE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("creative_mode_block_range"), 0.5, AttributeModifier.Operation.ADD_VALUE);
        CREATIVE_ENTITY_INTERACTION_RANGE_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("creative_mode_entity_range"), 2.0, AttributeModifier.Operation.ADD_VALUE);
        SPAWN_SET_MESSAGE = Component.translatable("block.minecraft.set_spawn");
        WAYPOINT_TRANSMIT_RANGE_CROUCH_MODIFIER = new AttributeModifier(Identifier.withDefaultNamespace("waypoint_transmit_range_crouch"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        MOBCATEGORY_TOTAL_ENUMS = MobCategory.values().length;
    }
    
    record RespawnResult(TeleportTransition transition, boolean isBedSpawn, boolean isAnchorSpawn) {}
    
    record RespawnConfig(LevelData.RespawnData respawnData, boolean forced) {
        public static final Codec<RespawnConfig> CODEC;
        
        static ResourceKey<Level> getDimensionOrDefault(final RespawnConfig respawnConfig) {
            return (respawnConfig != null) ? respawnConfig.respawnData().dimension() : Level.OVERWORLD;
        }
        
        public boolean isSamePosition(final RespawnConfig respawnConfig) {
            return respawnConfig != null && this.respawnData.globalPos().equals(respawnConfig.respawnData.globalPos());
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(LevelData.RespawnData.MAP_CODEC.forGetter(RespawnConfig::respawnData), Codec.BOOL.optionalFieldOf("forced", false).forGetter(RespawnConfig::forced)).apply(instance, RespawnConfig::new));
        }
    }
    
    record RespawnPosAngle(Vec3 position, float yaw, float pitch, boolean isBedSpawn, boolean isAnchorSpawn, Runnable consumeAnchorCharge) {
        public static RespawnPosAngle of(final Vec3 position, final BlockPos towardsPos, final float pitch, final boolean isBedSpawn, final boolean isAnchorSpawn, final Runnable consumeAnchorCharge) {
            return new RespawnPosAngle(position, calculateLookAtYaw(position, towardsPos), pitch, isBedSpawn, isAnchorSpawn, consumeAnchorCharge);
        }
        
        private static float calculateLookAtYaw(final Vec3 position, final BlockPos towardsPos) {
            final Vec3 vec3 = Vec3.atBottomCenterOf(towardsPos).subtract(position).normalize();
            return (float)Mth.wrapDegrees(Mth.atan2(vec3.z, vec3.x) * 180.0 / 3.1415927410125732 - 90.0);
        }
    }
    
    record SavedPosition(Optional<ResourceKey<Level>> dimension, Optional<Vec3> position, Optional<Vec2> rotation) {
        public static final MapCodec<SavedPosition> MAP_CODEC;
        public static final SavedPosition EMPTY;
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Level.RESOURCE_KEY_CODEC.optionalFieldOf("Dimension").forGetter(SavedPosition::dimension), Vec3.CODEC.optionalFieldOf("Pos").forGetter(SavedPosition::position), Vec2.CODEC.optionalFieldOf("Rotation").forGetter(SavedPosition::rotation)).apply(instance, SavedPosition::new));
            EMPTY = new SavedPosition(Optional.empty(), Optional.empty(), Optional.empty());
        }
    }
}
