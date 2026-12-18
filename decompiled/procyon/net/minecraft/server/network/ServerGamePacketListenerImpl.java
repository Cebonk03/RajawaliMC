// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.network;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.concurrent.Executors;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.universeprojects.util.thread.Threads;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import io.papermc.paper.connection.PaperCommonConnection;
import io.papermc.paper.connection.DisconnectionReason;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import io.papermc.paper.event.player.PlayerClientLoadedWorldEvent;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.network.protocol.game.ServerboundClientTickEndPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundDebugSubscriptionRequestPacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.event.connection.configuration.PlayerConnectionReconfigureEvent;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.util.SignatureValidator;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundLockDifficultyPacket;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.network.protocol.game.ServerboundChangeGameModePacket;
import net.minecraft.network.protocol.game.ServerboundChangeDifficultyPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.kyori.adventure.translation.Translator;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.network.protocol.common.ServerboundClientInformationPacket;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import io.papermc.paper.event.packet.UncheckedSignChangeEvent;
import org.bukkit.block.sign.Side;
import java.util.stream.Stream;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetCursorItemPacket;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import org.bukkit.event.inventory.InventoryCreativeEvent;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import org.bukkit.NamespacedKey;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.Keyed;
import com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.bukkit.inventory.Recipe;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryView;
import net.minecraft.network.HashedStack;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import io.papermc.paper.event.player.CartographyItemEvent;
import org.bukkit.inventory.CartographyInventory;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.BundleItem;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.ClickType;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import org.bukkit.event.inventory.InventoryCloseEvent;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.craftbukkit.util.CraftVector;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.Leashable;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.game.ClientboundStartConfigurationPacket;
import java.net.InetSocketAddress;
import java.net.InetAddress;
import java.net.SocketAddress;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.chat.ChatType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.PlayerRideableJumping;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import org.bukkit.util.RayTraceResult;
import io.papermc.paper.event.player.PlayerArmSwingEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.level.GameType;
import org.bukkit.FluidCollisionMode;
import org.bukkit.World;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import io.papermc.paper.adventure.ChatProcessor;
import org.bukkit.Bukkit;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.entity.player.ChatVisiblity;
import com.mojang.brigadier.CommandDispatcher;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.network.chat.MessageSignature;
import java.util.HashMap;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.commands.arguments.ArgumentSignatures;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.commands.Commands;
import net.minecraft.util.TaskChainer;
import net.minecraft.commands.CommandSigningContext;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.chat.SignableCommand;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import net.minecraft.network.protocol.game.ServerboundChatCommandPacket;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import org.bukkit.event.player.PlayerItemHeldEvent;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.network.protocol.game.ServerboundPaddleBoatPacket;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import org.bukkit.event.player.PlayerInteractEvent;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import io.papermc.paper.util.MCUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.BucketItem;
import gg.hoplite.silvera.event.player.AttackCooldownUpdateEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.InteractionHand;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import io.papermc.paper.util.TraceUtil;
import org.spigotmc.AsyncCatcher;
import org.bukkit.craftbukkit.entity.CraftEntity;
import java.util.EnumSet;
import io.papermc.paper.entity.TeleportFlag;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import java.util.function.Predicate;
import java.util.function.BiPredicate;
import ca.spottedleaf.moonrise.patches.collisions.CollisionUtil;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.ArrayList;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.effect.MobEffects;
import net.imaginefun.paperif.event.player.PlayerInitialMoveEvent;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import java.util.Collections;
import net.minecraft.world.entity.PositionMoveRotation;
import io.papermc.paper.event.player.PlayerFailMoveEvent;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundBlockEntityTagQueryPacket;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.inventory.CrafterMenu;
import net.minecraft.network.protocol.game.ServerboundContainerSlotStateChangedPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundTagQueryPacket;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.network.protocol.game.ServerboundEntityTagQueryPacket;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import io.papermc.paper.configuration.type.number.IntOr;
import java.util.Collection;
import java.util.function.Consumer;
import com.google.common.collect.Lists;
import java.nio.charset.StandardCharsets;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.protocol.game.ServerboundEditBookPacket;
import org.bukkit.event.inventory.TradeSelectEvent;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.network.protocol.game.ServerboundSelectTradePacket;
import net.minecraft.network.protocol.game.ServerboundJigsawGeneratePacket;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.network.protocol.game.ServerboundSetJigsawBlockPacket;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.game.ClientboundTestInstanceBlockStatus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.network.protocol.game.ServerboundTestInstanceBlockActionPacket;
import net.minecraft.world.level.block.entity.TestBlockEntity;
import net.minecraft.network.protocol.game.ServerboundSetTestBlockPacket;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.network.protocol.game.ServerboundSetStructureBlockPacket;
import net.minecraft.world.inventory.BeaconMenu;
import net.minecraft.network.protocol.game.ServerboundSetBeaconPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import io.papermc.paper.event.player.PlayerPickItemEvent;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import org.bukkit.block.Block;
import io.papermc.paper.event.player.PlayerPickBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import io.papermc.paper.event.player.PlayerPickEntityEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.network.protocol.game.ServerboundPickItemFromBlockPacket;
import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.network.protocol.game.ServerboundSetCommandBlockPacket;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.ParseResults;
import io.papermc.paper.brigadier.TagParseCommandSyntaxException;
import java.util.Iterator;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.Message;
import io.papermc.paper.adventure.PaperAdventure;
import com.google.common.primitives.Ints;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.google.common.collect.ImmutableList;
import org.bukkit.command.CommandSender;
import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.mojang.brigadier.StringReader;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.network.protocol.game.ServerboundRecipeBookChangeSettingsPacket;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.network.protocol.game.ServerboundRecipeBookSeenRecipePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.LivingEntity;
import org.spigotmc.SpigotConfig;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import com.google.common.primitives.Floats;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.Event;
import org.bukkit.Input;
import org.bukkit.event.player.PlayerInputEvent;
import org.bukkit.craftbukkit.CraftInput;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.util.Mth;
import org.bukkit.event.player.PlayerKickEvent;
import java.util.concurrent.TimeUnit;
import net.minecraft.util.Util;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockChangedAckPacket;
import net.kyori.adventure.audience.Audience;
import io.papermc.paper.connection.PlayerCommonConnection;
import java.util.UUID;
import org.bukkit.entity.Player;
import java.util.concurrent.Executor;
import java.util.Objects;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import java.util.concurrent.ExecutorService;
import io.papermc.paper.connection.PaperPlayerGameConnection;
import io.papermc.paper.event.packet.ClientTickEndEvent;
import net.minecraft.util.FutureChain;
import net.minecraft.network.chat.MessageSignatureCache;
import net.minecraft.network.chat.LastSeenMessagesValidator;
import net.minecraft.network.chat.SignedMessageChain;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.TickThrottler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.network.protocol.game.GameProtocols;

public class ServerGamePacketListenerImpl extends ServerCommonPacketListenerImpl implements GameProtocols.Context, ServerGamePacketListener, ServerPlayerConnection, TickablePacketListener
{
    static final Logger LOGGER;
    private static final int NO_BLOCK_UPDATES_TO_ACK = -1;
    private static final int TRACKED_MESSAGE_DISCONNECT_THRESHOLD = 4096;
    private static final int MAXIMUM_FLYING_TICKS = 80;
    private static final int ATTACK_INDICATOR_TOLERANCE_TICKS = 5;
    public static final int CLIENT_LOADED_TIMEOUT_TIME = 60;
    private static final Component CHAT_VALIDATION_FAILED;
    private static final Component INVALID_COMMAND_SIGNATURE;
    private static final int MAX_COMMAND_SUGGESTIONS = 1000;
    public ServerPlayer player;
    public final PlayerChunkSender chunkSender;
    private int tickCount;
    private int ackBlockChangesUpTo;
    private final TickThrottler chatSpamThrottler;
    private final TickThrottler tabSpamThrottler;
    private final TickThrottler dropSpamThrottler;
    private final TickThrottler recipeSpamPackets;
    private double firstGoodX;
    private double firstGoodY;
    private double firstGoodZ;
    private double lastGoodX;
    private double lastGoodY;
    private double lastGoodZ;
    private Entity lastVehicle;
    private double vehicleFirstGoodX;
    private double vehicleFirstGoodY;
    private double vehicleFirstGoodZ;
    private double vehicleLastGoodX;
    private double vehicleLastGoodY;
    private double vehicleLastGoodZ;
    private Vec3 awaitingPositionFromClient;
    private int awaitingTeleport;
    private int awaitingTeleportTime;
    private boolean clientIsFloating;
    private int aboveGroundTickCount;
    private boolean clientVehicleIsFloating;
    private int aboveGroundVehicleTickCount;
    private int receivedMovePacketCount;
    private int knownMovePacketCount;
    private boolean receivedMovementThisTick;
    private int lastTick;
    private int allowedPlayerTicks;
    private int lastDropTick;
    private int lastBookTick;
    private int dropCount;
    private boolean hasMoved;
    private double lastPosX;
    private double lastPosY;
    private double lastPosZ;
    private float lastPitch;
    private float lastYaw;
    private boolean justTeleported;
    private boolean hasStepped;
    private RemoteChatSession chatSession;
    private boolean hasLoggedExpiry;
    private SignedMessageChain.Decoder signedMessageDecoder;
    private final LastSeenMessagesValidator lastSeenMessages;
    private int nextChatIndex;
    private final MessageSignatureCache messageSignatureCache;
    private final FutureChain chatMessageChain;
    private boolean waitingForSwitchToConfig;
    private boolean waitingForRespawn;
    private int clientLoadedTimeoutTimer;
    private static final int MAX_SIGN_LINE_LENGTH;
    private final ClientTickEndEvent tickEndEvent;
    public final PaperPlayerGameConnection playerGameConnection;
    private static final ExecutorService TAB_COMPLETE_EXECUTOR;
    private int limitedPackets;
    private long lastLimitedPacket;
    
    public ServerGamePacketListenerImpl(final MinecraftServer server, final Connection connection, final ServerPlayer player, final CommonListenerCookie cookie) {
        super(server, connection, cookie);
        this.ackBlockChangesUpTo = -1;
        this.chatSpamThrottler = new TickThrottler(20, 200);
        this.tabSpamThrottler = new TickThrottler(GlobalConfiguration.get().spamLimiter.tabSpamIncrement, GlobalConfiguration.get().spamLimiter.tabSpamLimit);
        this.dropSpamThrottler = new TickThrottler(20, 1480);
        this.recipeSpamPackets = new TickThrottler(GlobalConfiguration.get().spamLimiter.recipeSpamIncrement, GlobalConfiguration.get().spamLimiter.recipeSpamLimit);
        this.lastTick = MinecraftServer.currentTick;
        this.allowedPlayerTicks = 1;
        this.lastDropTick = MinecraftServer.currentTick;
        this.lastBookTick = MinecraftServer.currentTick;
        this.dropCount = 0;
        this.hasMoved = false;
        this.lastPosX = Double.MAX_VALUE;
        this.lastPosY = Double.MAX_VALUE;
        this.lastPosZ = Double.MAX_VALUE;
        this.lastPitch = Float.MAX_VALUE;
        this.lastYaw = Float.MAX_VALUE;
        this.justTeleported = false;
        this.hasLoggedExpiry = false;
        this.lastSeenMessages = new LastSeenMessagesValidator(20);
        this.messageSignatureCache = MessageSignatureCache.createDefault();
        this.lastLimitedPacket = -1L;
        this.restartClientLoadTimerAfterRespawn();
        this.chunkSender = new PlayerChunkSender(connection.isMemoryConnection());
        this.player = player;
        player.connection = this;
        player.getTextFilter().join();
        final UUID uuid = player.getUUID();
        Objects.requireNonNull(server);
        this.signedMessageDecoder = SignedMessageChain.Decoder.unsigned(uuid, server::enforceSecureProfile);
        this.chatMessageChain = new FutureChain(server.chatExecutor);
        this.tickEndEvent = new ClientTickEndEvent(player.getBukkitEntity());
        this.playerGameConnection = new PaperPlayerGameConnection(this);
    }
    
    @Override
    public PlayerCommonConnection getApiConnection() {
        return this.playerGameConnection;
    }
    
    @Override
    public Audience getAudience() {
        return this.getCraftPlayer();
    }
    
    @Override
    public void tick() {
        if (this.isDisconnected()) {
            return;
        }
        if (this.ackBlockChangesUpTo > -1) {
            this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
            this.ackBlockChangesUpTo = -1;
        }
        if (super.server.isPaused() || !this.tickPlayer()) {
            this.keepConnectionAlive();
            this.chatSpamThrottler.tick();
            this.dropSpamThrottler.tick();
            this.tabSpamThrottler.tick();
            this.recipeSpamPackets.tick();
            if (this.player.getLastActionTime() > 0L && super.server.playerIdleTimeout() > 0 && Util.getMillis() - this.player.getLastActionTime() > TimeUnit.MINUTES.toMillis(super.server.playerIdleTimeout()) && !this.player.wonGame) {
                this.disconnect(Component.translatable("multiplayer.disconnect.idling"), PlayerKickEvent.Cause.IDLING);
            }
        }
    }
    
    private boolean tickPlayer() {
        this.resetPosition();
        this.player.xo = this.player.getX();
        this.player.yo = this.player.getY();
        this.player.zo = this.player.getZ();
        this.player.doTick();
        this.player.absSnapTo(this.firstGoodX, this.firstGoodY, this.firstGoodZ, this.player.getYRot(), this.player.getXRot());
        ++this.tickCount;
        this.knownMovePacketCount = this.receivedMovePacketCount;
        if (this.clientIsFloating && !this.player.isSleeping() && !this.player.isPassenger() && !this.player.isDeadOrDying()) {
            if (++this.aboveGroundTickCount > this.getMaximumFlyingTicks(this.player)) {
                this.disconnect(GlobalConfiguration.get().messages.kick.flyingPlayer, PlayerKickEvent.Cause.FLYING_PLAYER);
                return true;
            }
        }
        else {
            this.clientIsFloating = false;
            this.aboveGroundTickCount = 0;
        }
        this.lastVehicle = this.player.getRootVehicle();
        if (this.lastVehicle != this.player && this.lastVehicle.getControllingPassenger() == this.player) {
            this.vehicleFirstGoodX = this.lastVehicle.getX();
            this.vehicleFirstGoodY = this.lastVehicle.getY();
            this.vehicleFirstGoodZ = this.lastVehicle.getZ();
            this.vehicleLastGoodX = this.lastVehicle.getX();
            this.vehicleLastGoodY = this.lastVehicle.getY();
            this.vehicleLastGoodZ = this.lastVehicle.getZ();
            if (this.clientVehicleIsFloating && this.lastVehicle.getControllingPassenger() == this.player) {
                if (++this.aboveGroundVehicleTickCount > this.getMaximumFlyingTicks(this.lastVehicle)) {
                    this.disconnect(GlobalConfiguration.get().messages.kick.flyingVehicle, PlayerKickEvent.Cause.FLYING_VEHICLE);
                    return true;
                }
            }
            else {
                this.clientVehicleIsFloating = false;
                this.aboveGroundVehicleTickCount = 0;
            }
        }
        else {
            this.lastVehicle = null;
            this.clientVehicleIsFloating = false;
            this.aboveGroundVehicleTickCount = 0;
        }
        if (!this.hasLoggedExpiry && this.chatSession != null && this.chatSession.profilePublicKey().data().hasExpired()) {
            ServerGamePacketListenerImpl.LOGGER.info("Player profile key for {} has expired!", this.player.getPlainTextName());
            this.hasLoggedExpiry = true;
        }
        return false;
    }
    
    private int getMaximumFlyingTicks(final Entity entity) {
        final double gravity = entity.getGravity();
        if (gravity < 9.999999747378752E-6) {
            return Integer.MAX_VALUE;
        }
        final double d = 0.08 / gravity;
        return Mth.ceil(80.0 * Math.max(d, 1.0));
    }
    
    public void resetFlyingTicks() {
        this.aboveGroundTickCount = 0;
        this.aboveGroundVehicleTickCount = 0;
    }
    
    public void resetPosition() {
        this.firstGoodX = this.player.getX();
        this.firstGoodY = this.player.getY();
        this.firstGoodZ = this.player.getZ();
        this.lastGoodX = this.player.getX();
        this.lastGoodY = this.player.getY();
        this.lastGoodZ = this.player.getZ();
    }
    
    @Override
    public boolean isAcceptingMessages() {
        return super.connection.isConnected() && !this.waitingForSwitchToConfig;
    }
    
    @Override
    public boolean shouldHandleMessage(final Packet<?> packet) {
        return super.shouldHandleMessage(packet) || (this.waitingForSwitchToConfig && super.connection.isConnected() && packet instanceof ServerboundConfigurationAcknowledgedPacket);
    }
    
    @Override
    protected GameProfile playerProfile() {
        return this.player.getGameProfile();
    }
    
    private <T, R> CompletableFuture<R> filterTextPacket(final T message, final BiFunction<TextFilter, T, CompletableFuture<R>> processor) {
        return processor.apply(this.player.getTextFilter(), message).thenApply(result -> {
            if (!this.isAcceptingMessages()) {
                ServerGamePacketListenerImpl.LOGGER.debug("Ignoring packet due to disconnection");
                throw new CancellationException("disconnected");
            }
            else {
                return result;
            }
        });
    }
    
    private CompletableFuture<FilteredText> filterTextPacket(final String text) {
        return this.filterTextPacket(text, TextFilter::processStreamMessage);
    }
    
    private CompletableFuture<List<FilteredText>> filterTextPacket(final List<String> texts) {
        return this.filterTextPacket(texts, TextFilter::processMessageBundle);
    }
    
    @Override
    public void handlePlayerInput(final ServerboundPlayerInputPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!packet.input().equals(this.player.getLastClientInput())) {
            final PlayerInputEvent event = new PlayerInputEvent(this.player.getBukkitEntity(), new CraftInput(packet.input()));
            super.cserver.getPluginManager().callEvent(event);
        }
        final net.minecraft.world.entity.player.Input lastInput = this.player.getLastClientInput();
        if (lastInput.shift() != packet.input().shift()) {
            final PlayerToggleSneakEvent event2 = new PlayerToggleSneakEvent(this.getCraftPlayer(), packet.input().shift());
            super.cserver.getPluginManager().callEvent(event2);
            if (!event2.isCancelled() && this.hasClientLoaded()) {
                this.player.setShiftKeyDown(packet.input().shift());
            }
        }
        this.player.setLastClientInput(packet.input());
        if (this.hasClientLoaded()) {
            this.player.resetLastActionTime();
        }
        if (packet.input().shift() && this.player.level().paperConfig().entities.behavior.parrotsAreUnaffectedByPlayerMovement) {
            this.player.removeEntitiesOnShoulder();
        }
    }
    
    private static boolean containsInvalidValues(final double x, final double y, final double z, final float yRot, final float xRot) {
        return Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z) || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Floats.isFinite(xRot) || !Floats.isFinite(yRot);
    }
    
    private static double clampHorizontal(final double value) {
        return Mth.clamp(value, -3.0E7, 3.0E7);
    }
    
    private static double clampVertical(final double value) {
        return Mth.clamp(value, -2.0E7, 2.0E7);
    }
    
    @Override
    public void handleMoveVehicle(final ServerboundMoveVehiclePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (containsInvalidValues(packet.position().x(), packet.position().y(), packet.position().z(), packet.yRot(), packet.xRot())) {
            this.disconnect(Component.translatable("multiplayer.disconnect.invalid_vehicle_movement"), PlayerKickEvent.Cause.INVALID_VEHICLE_MOVEMENT);
        }
        else if (!this.updateAwaitingTeleport() && this.hasClientLoaded()) {
            final Entity rootVehicle = this.player.getRootVehicle();
            if (this.awaitingPositionFromClient != null || this.player.isImmobile() || rootVehicle.isRemoved()) {
                return;
            }
            if (rootVehicle != this.player && rootVehicle.getControllingPassenger() == this.player && rootVehicle == this.lastVehicle) {
                final ServerLevel serverLevel = this.player.level();
                final double prevX = this.player.getX();
                final double prevY = this.player.getY();
                final double prevZ = this.player.getZ();
                final float prevYaw = this.player.getYRot();
                final float prevPitch = this.player.getXRot();
                final double x = rootVehicle.getX();
                final double y = rootVehicle.getY();
                final double z = rootVehicle.getZ();
                final double toX;
                final double d = toX = clampHorizontal(packet.position().x());
                final double toY;
                final double d2 = toY = clampVertical(packet.position().y());
                final double toZ;
                final double d3 = toZ = clampHorizontal(packet.position().z());
                final float f = Mth.wrapDegrees(packet.yRot());
                final float f2 = Mth.wrapDegrees(packet.xRot());
                double d4 = d - this.vehicleFirstGoodX;
                double d5 = d2 - this.vehicleFirstGoodY;
                double d6 = d3 - this.vehicleFirstGoodZ;
                final double d7 = rootVehicle.getDeltaMovement().lengthSqr();
                double d8 = d4 * d4 + d5 * d5 + d6 * d6;
                final double currDeltaX = toX - x;
                final double currDeltaY = toY - y;
                final double currDeltaZ = toZ - z;
                d8 = Math.max(d8, currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ - 1.0);
                final double otherFieldX = toX - this.vehicleLastGoodX;
                final double otherFieldY = toY - this.vehicleLastGoodY;
                final double otherFieldZ = toZ - this.vehicleLastGoodZ;
                d8 = Math.max(d8, otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ - 1.0);
                this.allowedPlayerTicks += (int)(System.currentTimeMillis() / 50L - this.lastTick);
                this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                this.lastTick = (int)(System.currentTimeMillis() / 50L);
                ++this.receivedMovePacketCount;
                int i = this.receivedMovePacketCount - this.knownMovePacketCount;
                if (i > Math.max(this.allowedPlayerTicks, 5)) {
                    ServerGamePacketListenerImpl.LOGGER.debug(this.player.getScoreboardName() + " is sending move packets too frequently (" + i + " packets since last tick)");
                    i = 1;
                }
                if (d8 > 0.0) {
                    --this.allowedPlayerTicks;
                }
                else {
                    this.allowedPlayerTicks = 20;
                }
                double speed;
                if (this.player.getAbilities().flying) {
                    speed = this.player.getAbilities().flyingSpeed * 20.0f;
                }
                else {
                    speed = this.player.getAbilities().walkingSpeed * 10.0f;
                }
                speed *= 2.0;
                if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (!serverLevel.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position()))) || !serverLevel.areChunksLoadedForMove(rootVehicle.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(rootVehicle.position()))))) {
                    super.connection.send(ClientboundMoveVehiclePacket.fromEntity(rootVehicle));
                    return;
                }
                if (d8 - d7 > Math.max(100.0, Mth.square(SpigotConfig.movedTooQuicklyMultiplier * (float)i * speed)) && !this.isSingleplayerOwner()) {
                    ServerGamePacketListenerImpl.LOGGER.warn("{} (vehicle of {}) moved too quickly! {},{},{}", rootVehicle.getPlainTextName(), this.player.getPlainTextName(), d4, d5, d6);
                    this.send(ClientboundMoveVehiclePacket.fromEntity(rootVehicle));
                    return;
                }
                final AABB boundingBox = rootVehicle.getBoundingBox();
                d4 = d - this.vehicleLastGoodX;
                d5 = d2 - this.vehicleLastGoodY;
                d6 = d3 - this.vehicleLastGoodZ;
                final boolean flag = rootVehicle.verticalCollisionBelow;
                if (rootVehicle instanceof final LivingEntity livingEntity) {
                    if (livingEntity.onClimbable()) {
                        livingEntity.resetFallDistance();
                    }
                }
                rootVehicle.move(MoverType.PLAYER, new Vec3(d4, d5, d6));
                final boolean didCollide = toX != rootVehicle.getX() || toY != rootVehicle.getY() || toZ != rootVehicle.getZ();
                final double verticalDelta = d5;
                d4 = d - rootVehicle.getX();
                d5 = d2 - rootVehicle.getY();
                if (d5 > -0.5 || d5 < 0.5) {
                    d5 = 0.0;
                }
                d6 = d3 - rootVehicle.getZ();
                d8 = d4 * d4 + d5 * d5 + d6 * d6;
                boolean flag2 = false;
                if (d8 > SpigotConfig.movedWronglyThreshold) {
                    flag2 = true;
                    ServerGamePacketListenerImpl.LOGGER.warn("{} (vehicle of {}) moved wrongly! {}", rootVehicle.getPlainTextName(), this.player.getPlainTextName(), Math.sqrt(d8));
                }
                boolean teleportBack = flag2;
                if (!teleportBack) {
                    final AABB newBox = rootVehicle.getBoundingBox();
                    if (didCollide || !boundingBox.equals(newBox)) {
                        teleportBack = this.hasNewCollision(serverLevel, rootVehicle, boundingBox, newBox);
                    }
                }
                if (teleportBack) {
                    rootVehicle.absSnapTo(x, y, z, f, f2);
                    this.send(ClientboundMoveVehiclePacket.fromEntity(rootVehicle));
                    rootVehicle.removeLatestMovementRecording();
                    return;
                }
                rootVehicle.absSnapTo(d, d2, d3, f, f2);
                this.player.absSnapTo(d, d2, d3, this.player.getYRot(), this.player.getXRot());
                final Player player = this.getCraftPlayer();
                if (!this.hasMoved) {
                    this.lastPosX = prevX;
                    this.lastPosY = prevY;
                    this.lastPosZ = prevZ;
                    this.lastYaw = prevYaw;
                    this.lastPitch = prevPitch;
                    this.hasMoved = true;
                }
                final Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYaw, this.lastPitch);
                final Location to = CraftLocation.toBukkit(packet.position(), player.getWorld(), packet.yRot(), packet.xRot());
                final double delta = Mth.square(this.lastPosX - to.getX()) + Mth.square(this.lastPosY - to.getY()) + Mth.square(this.lastPosZ - to.getZ());
                final float deltaAngle = Math.abs(this.lastYaw - to.getYaw()) + Math.abs(this.lastPitch - to.getPitch());
                if ((delta > 0.00390625 || deltaAngle > 10.0f) && !this.player.isImmobile()) {
                    this.lastPosX = to.getX();
                    this.lastPosY = to.getY();
                    this.lastPosZ = to.getZ();
                    this.lastYaw = to.getYaw();
                    this.lastPitch = to.getPitch();
                    final Location oldTo = to.copy();
                    final PlayerMoveEvent event = new PlayerMoveEvent(player, from, to);
                    super.cserver.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        this.internalTeleport(from);
                        return;
                    }
                    if (!oldTo.equals(event.getTo()) && !event.isCancelled()) {
                        this.player.getBukkitEntity().teleport(event.getTo(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                        return;
                    }
                    if (!from.equals(this.getCraftPlayer().getLocation()) && this.justTeleported) {
                        this.justTeleported = false;
                        return;
                    }
                }
                this.player.level().getChunkSource().move(this.player);
                final Vec3 vec3 = new Vec3(rootVehicle.getX() - x, rootVehicle.getY() - y, rootVehicle.getZ() - z);
                this.handlePlayerKnownMovement(vec3);
                rootVehicle.setOnGroundWithMovement(packet.onGround(), vec3);
                rootVehicle.doCheckFallDamage(vec3.x, vec3.y, vec3.z, packet.onGround());
                this.player.checkMovementStatistics(vec3.x, vec3.y, vec3.z);
                this.clientVehicleIsFloating = (verticalDelta >= -0.03125 && !flag && !super.server.allowFlight() && !rootVehicle.isFlyingVehicle() && !rootVehicle.isNoGravity() && this.noBlocksAround(rootVehicle));
                this.vehicleLastGoodX = rootVehicle.getX();
                this.vehicleLastGoodY = rootVehicle.getY();
                this.vehicleLastGoodZ = rootVehicle.getZ();
            }
        }
    }
    
    private boolean noBlocksAround(final Entity entity) {
        final AABB box = entity.getBoundingBox().inflate(0.0625).expandTowards(0.0, -0.55, 0.0);
        final int minX = Mth.floor(box.minX);
        final int minY = Mth.floor(box.minY);
        final int minZ = Mth.floor(box.minZ);
        final int maxX = Mth.floor(box.maxX);
        final int maxY = Mth.floor(box.maxY);
        final int maxZ = Mth.floor(box.maxZ);
        final Level level = entity.level();
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; ++y) {
            for (int z = minZ; z <= maxZ; ++z) {
                for (int x = minX; x <= maxX; ++x) {
                    pos.set(x, y, z);
                    final BlockState blockState = level.getBlockStateIfLoaded(pos);
                    if (blockState != null && !blockState.isAir()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    @Override
    public void handleAcceptTeleportPacket(final ServerboundAcceptTeleportationPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (packet.getId() == this.awaitingTeleport) {
            if (this.awaitingPositionFromClient == null) {
                this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT);
                return;
            }
            this.player.absSnapTo(this.awaitingPositionFromClient.x, this.awaitingPositionFromClient.y, this.awaitingPositionFromClient.z, this.player.getYRot(), this.player.getXRot());
            this.lastGoodX = this.awaitingPositionFromClient.x;
            this.lastGoodY = this.awaitingPositionFromClient.y;
            this.lastGoodZ = this.awaitingPositionFromClient.z;
            this.player.hasChangedDimension();
            this.awaitingPositionFromClient = null;
            this.player.level().getChunkSource().move(this.player);
        }
    }
    
    @Override
    public void handleAcceptPlayerLoad(final ServerboundPlayerLoadedPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.markClientLoaded(false);
    }
    
    @Override
    public void handleRecipeBookSeenRecipePacket(final ServerboundRecipeBookSeenRecipePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final RecipeManager.ServerDisplayInfo recipeFromDisplay = super.server.getRecipeManager().getRecipeFromDisplay(packet.recipe());
        if (recipeFromDisplay != null) {
            this.player.getRecipeBook().removeHighlight(recipeFromDisplay.parent().id());
        }
    }
    
    @Override
    public void handleBundleItemSelectedPacket(final ServerboundSelectBundleItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.player.containerMenu.setSelectedBundleItemIndex(packet.slotId(), packet.selectedItemIndex());
    }
    
    @Override
    public void handleRecipeBookChangeSettingsPacket(final ServerboundRecipeBookChangeSettingsPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        CraftEventFactory.callRecipeBookSettingsEvent(this.player, packet.getBookType(), packet.isOpen(), packet.isFiltering());
        this.player.getRecipeBook().setBookSetting(packet.getBookType(), packet.isOpen(), packet.isFiltering());
    }
    
    @Override
    public void handleSeenAdvancements(final ServerboundSeenAdvancementsPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (packet.getAction() == ServerboundSeenAdvancementsPacket.Action.OPENED_TAB) {
            final Identifier identifier = Objects.requireNonNull(packet.getTab());
            final AdvancementHolder advancementHolder = super.server.getAdvancements().get(identifier);
            if (advancementHolder != null) {
                this.player.getAdvancements().setSelectedTab(advancementHolder);
            }
        }
    }
    
    @Override
    public void handleCustomCommandSuggestions(final ServerboundCommandSuggestionPacket packet) {
        if (!this.tabSpamThrottler.isIncrementAndUnderThreshold() && !super.server.getPlayerList().isOp(this.player.nameAndId()) && !super.server.isSingleplayerOwner(this.player.nameAndId())) {
            this.disconnectAsync(Component.translatable("disconnect.spam"), PlayerKickEvent.Cause.SPAM);
            return;
        }
        if (SpigotConfig.tabComplete < 0) {
            return;
        }
        final int index;
        if (packet.getCommand().length() > 64 && ((index = packet.getCommand().indexOf(32)) == -1 || index >= 64)) {
            this.disconnectAsync(Component.translatable("disconnect.spam"), PlayerKickEvent.Cause.SPAM);
            return;
        }
        ServerGamePacketListenerImpl.TAB_COMPLETE_EXECUTOR.execute(() -> this.handleCustomCommandSuggestions0(packet));
    }
    
    private void handleCustomCommandSuggestions0(final ServerboundCommandSuggestionPacket packet) {
        final StringReader stringReader = new StringReader(packet.getCommand());
        if (stringReader.canRead() && stringReader.peek() == '/') {
            stringReader.skip();
        }
        final AsyncTabCompleteEvent event = new AsyncTabCompleteEvent(this.getCraftPlayer(), packet.getCommand(), true, null);
        event.callEvent();
        final List<AsyncTabCompleteEvent.Completion> completions = (List<AsyncTabCompleteEvent.Completion>)(event.isCancelled() ? ImmutableList.of() : event.completions());
        if (!event.isHandled()) {
            if (event.isCancelled()) {
                return;
            }
            super.server.scheduleOnMain(() -> this.sendServerSuggestions(packet, stringReader));
        }
        else if (!completions.isEmpty()) {
            final SuggestionsBuilder builder0 = new SuggestionsBuilder(packet.getCommand(), stringReader.getTotalLength());
            final SuggestionsBuilder builder2 = builder0.createOffset(builder0.getInput().lastIndexOf(32) + 1);
            for (final AsyncTabCompleteEvent.Completion completion : completions) {
                final Integer intSuggestion = Ints.tryParse(completion.suggestion());
                if (intSuggestion != null) {
                    builder2.suggest(intSuggestion, PaperAdventure.asVanilla(completion.tooltip()));
                }
                else {
                    builder2.suggest(completion.suggestion(), PaperAdventure.asVanilla(completion.tooltip()));
                }
            }
            final Suggestions suggestions = builder2.buildFuture().join();
            final AsyncPlayerSendSuggestionsEvent suggestEvent = new AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.getCommand());
            suggestEvent.setCancelled(suggestions.isEmpty());
            if (suggestEvent.callEvent()) {
                super.connection.send(new ClientboundCommandSuggestionsPacket(packet.getId(), limitTo(suggestEvent.getSuggestions(), 1000)));
            }
        }
    }
    
    private static Suggestions limitTo(final Suggestions suggestions, final int size) {
        return (suggestions.getList().size() <= size) ? suggestions : new Suggestions(suggestions.getRange(), (List)suggestions.getList().subList(0, size));
    }
    
    private void sendServerSuggestions(final ServerboundCommandSuggestionPacket packet, final StringReader stringReader) {
        final ParseResults<CommandSourceStack> parseResults = super.server.getCommands().getDispatcher().parse(stringReader, this.player.createCommandSourceStack());
        if (!parseResults.getExceptions().isEmpty() && parseResults.getExceptions().values().stream().anyMatch(e -> e instanceof TagParseCommandSyntaxException)) {
            this.disconnect(Component.translatable("disconnect.spam"), PlayerKickEvent.Cause.SPAM);
            return;
        }
        super.server.getCommands().getDispatcher().getCompletionSuggestions(parseResults).thenAccept(suggestions -> {
            if (!SpigotConfig.sendNamespaced && suggestions.getRange().getStart() <= 1) {
                suggestions.getList().removeIf(suggestion -> suggestion.getText().contains(":"));
            }
            final AsyncPlayerSendSuggestionsEvent suggestEvent = new AsyncPlayerSendSuggestionsEvent(this.getCraftPlayer(), suggestions, packet.getCommand());
            suggestEvent.setCancelled(suggestions.isEmpty());
            if (suggestEvent.callEvent()) {
                this.send(new ClientboundCommandSuggestionsPacket(packet.getId(), limitTo(suggestEvent.getSuggestions(), 1000)));
            }
        });
    }
    
    @Override
    public void handleSetCommandBlock(final ServerboundSetCommandBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) {
            this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
        }
        else {
            BaseCommandBlock baseCommandBlock = null;
            CommandBlockEntity commandBlockEntity = null;
            final BlockPos pos = packet.getPos();
            final BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
            if (blockEntity instanceof final CommandBlockEntity commandBlockEntity3) {
                final CommandBlockEntity commandBlockEntity2 = commandBlockEntity = commandBlockEntity3;
                baseCommandBlock = commandBlockEntity2.getCommandBlock();
            }
            final String command = packet.getCommand();
            final boolean isTrackOutput = packet.isTrackOutput();
            if (baseCommandBlock != null) {
                final CommandBlockEntity.Mode mode = commandBlockEntity.getMode();
                final BlockState blockState = this.player.level().getBlockState(pos);
                final Direction direction = blockState.getValue(CommandBlock.FACING);
                final BlockState blockState2 = switch (packet.getMode()) {
                    case SEQUENCE -> Blocks.CHAIN_COMMAND_BLOCK.defaultBlockState();
                    case AUTO -> Blocks.REPEATING_COMMAND_BLOCK.defaultBlockState();
                    default -> Blocks.COMMAND_BLOCK.defaultBlockState();
                };
                final BlockState blockState3 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState2).setValue(CommandBlock.FACING, direction)).setValue((Property<Comparable>)CommandBlock.CONDITIONAL, packet.isConditional());
                if (blockState3 != blockState) {
                    this.player.level().setBlock(pos, blockState3, 2);
                    blockEntity.setBlockState(blockState3);
                    this.player.level().getChunkAt(pos).setBlockEntity(blockEntity);
                }
                baseCommandBlock.setCommand(command);
                baseCommandBlock.setTrackOutput(isTrackOutput);
                if (!isTrackOutput) {
                    baseCommandBlock.setLastOutput(null);
                }
                commandBlockEntity.setAutomatic(packet.isAutomatic());
                if (mode != packet.getMode()) {
                    commandBlockEntity.onModeSwitch();
                }
                if (this.player.level().isCommandBlockEnabled()) {
                    baseCommandBlock.onUpdated(this.player.level());
                }
                if (!StringUtil.isNullOrEmpty(command)) {
                    this.player.sendSystemMessage(Component.translatable(this.player.level().isCommandBlockEnabled() ? "advMode.setCommand.success" : "advMode.setCommand.disabled", command));
                }
            }
        }
    }
    
    @Override
    public void handleSetCommandMinecart(final ServerboundSetCommandMinecartPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!this.player.canUseGameMasterBlocks() && (!this.player.isCreative() || !this.player.getBukkitEntity().hasPermission("minecraft.commandblock"))) {
            this.player.sendSystemMessage(Component.translatable("advMode.notAllowed"));
        }
        else {
            final BaseCommandBlock commandBlock = packet.getCommandBlock(this.player.level());
            if (commandBlock != null) {
                final String command = packet.getCommand();
                commandBlock.setCommand(command);
                commandBlock.setTrackOutput(packet.isTrackOutput());
                if (!packet.isTrackOutput()) {
                    commandBlock.setLastOutput(null);
                }
                final boolean isCommandBlockEnabled = this.player.level().isCommandBlockEnabled();
                if (isCommandBlockEnabled) {
                    commandBlock.onUpdated(this.player.level());
                }
                if (!StringUtil.isNullOrEmpty(command)) {
                    this.player.sendSystemMessage(Component.translatable(isCommandBlockEnabled ? "advMode.setCommand.success" : "advMode.setCommand.disabled", command));
                }
            }
        }
    }
    
    @Override
    public void handlePickItemFromBlock(final ServerboundPickItemFromBlockPacket packet) {
        final ServerLevel serverLevel = this.player.level();
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, serverLevel);
        final BlockPos blockPos = packet.pos();
        if (this.player.isWithinBlockInteractionRange(blockPos, 1.0) && serverLevel.isLoaded(blockPos)) {
            final BlockState blockState = serverLevel.getBlockState(blockPos);
            final boolean flag = this.player.hasInfiniteMaterials() && packet.includeData();
            final ItemStack cloneItemStack = blockState.getCloneItemStack(serverLevel, blockPos, flag);
            if (!cloneItemStack.isEmpty()) {
                if (flag && this.player.getBukkitEntity().hasPermission("minecraft.nbt.copy")) {
                    addBlockDataToItem(blockState, serverLevel, blockPos, cloneItemStack);
                }
                this.tryPickItem(cloneItemStack, blockPos, null, packet.includeData());
            }
        }
    }
    
    private static void addBlockDataToItem(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack) {
        final BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        if (blockEntity != null) {
            try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(blockEntity.problemPath(), ServerGamePacketListenerImpl.LOGGER)) {
                final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, level.registryAccess());
                blockEntity.saveCustomOnly(tagValueOutput);
                blockEntity.removeComponentsFromTag(tagValueOutput);
                BlockItem.setBlockEntityData(stack, blockEntity.getType(), tagValueOutput);
                stack.applyComponents(blockEntity.collectComponents());
            }
        }
    }
    
    @Override
    public void handlePickItemFromEntity(final ServerboundPickItemFromEntityPacket packet) {
        final ServerLevel serverLevel = this.player.level();
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, serverLevel);
        final Entity entityOrPart = serverLevel.getEntityOrPart(packet.id());
        if (entityOrPart != null && this.player.isWithinEntityInteractionRange(entityOrPart, 3.0)) {
            final ItemStack pickResult = entityOrPart.getPickResult();
            if (pickResult != null && !pickResult.isEmpty()) {
                this.tryPickItem(pickResult, null, entityOrPart, packet.includeData());
            }
        }
    }
    
    private void tryPickItem(final ItemStack stack, final BlockPos blockPos, final Entity entity, final boolean includeData) {
        if (stack.isItemEnabled(this.player.level().enabledFeatures())) {
            final Inventory inventory = this.player.getInventory();
            final int sourceSlot;
            int i = sourceSlot = inventory.findSlotMatchingItem(stack);
            final int targetSlot = Inventory.isHotbarSlot(sourceSlot) ? sourceSlot : inventory.getSuitableHotbarSlot();
            final Player bukkitPlayer = this.player.getBukkitEntity();
            final PlayerPickItemEvent event = (entity != null) ? new PlayerPickEntityEvent(bukkitPlayer, entity.getBukkitEntity(), includeData, targetSlot, sourceSlot) : new PlayerPickBlockEvent(bukkitPlayer, CraftBlock.at(this.player.level(), blockPos), includeData, targetSlot, sourceSlot);
            if (!event.callEvent()) {
                return;
            }
            i = event.getSourceSlot();
            if (i != -1) {
                if (Inventory.isHotbarSlot(i) && Inventory.isHotbarSlot(event.getTargetSlot())) {
                    inventory.setSelectedSlot(event.getTargetSlot());
                }
                else {
                    inventory.pickSlot(i, event.getTargetSlot());
                }
            }
            else if (this.player.hasInfiniteMaterials()) {
                inventory.addAndPickItem(stack, event.getTargetSlot());
            }
            this.send(new ClientboundSetHeldSlotPacket(inventory.getSelectedSlot()));
            this.player.inventoryMenu.broadcastChanges();
            if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                this.player.detectEquipmentUpdates();
            }
        }
    }
    
    @Override
    public void handleRenameItem(final ServerboundRenameItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final AbstractContainerMenu containerMenu = this.player.containerMenu;
        if (containerMenu instanceof final AnvilMenu anvilMenu) {
            if (!anvilMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, anvilMenu);
                return;
            }
            anvilMenu.setItemName(packet.getName());
        }
    }
    
    @Override
    public void handleSetBeaconPacket(final ServerboundSetBeaconPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final AbstractContainerMenu containerMenu = this.player.containerMenu;
        if (containerMenu instanceof final BeaconMenu beaconMenu) {
            if (!this.player.containerMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
                return;
            }
            beaconMenu.updateEffects(packet.primary(), packet.secondary());
        }
    }
    
    @Override
    public void handleSetStructureBlock(final ServerboundSetStructureBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.canUseGameMasterBlocks()) {
            final BlockPos pos = packet.getPos();
            final BlockState blockState = this.player.level().getBlockState(pos);
            final BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
            if (blockEntity instanceof final StructureBlockEntity structureBlockEntity) {
                structureBlockEntity.setMode(packet.getMode());
                structureBlockEntity.setStructureName(packet.getName());
                structureBlockEntity.setStructurePos(packet.getOffset());
                structureBlockEntity.setStructureSize(packet.getSize());
                structureBlockEntity.setMirror(packet.getMirror());
                structureBlockEntity.setRotation(packet.getRotation());
                structureBlockEntity.setMetaData(packet.getData());
                structureBlockEntity.setIgnoreEntities(packet.isIgnoreEntities());
                structureBlockEntity.setStrict(packet.isStrict());
                structureBlockEntity.setShowAir(packet.isShowAir());
                structureBlockEntity.setShowBoundingBox(packet.isShowBoundingBox());
                structureBlockEntity.setIntegrity(packet.getIntegrity());
                structureBlockEntity.setSeed(packet.getSeed());
                if (structureBlockEntity.hasStructureName()) {
                    final String structureName = structureBlockEntity.getStructureName();
                    if (packet.getUpdateType() == StructureBlockEntity.UpdateType.SAVE_AREA) {
                        if (structureBlockEntity.saveStructure()) {
                            this.player.displayClientMessage(Component.translatable("structure_block.save_success", structureName), false);
                        }
                        else {
                            this.player.displayClientMessage(Component.translatable("structure_block.save_failure", structureName), false);
                        }
                    }
                    else if (packet.getUpdateType() == StructureBlockEntity.UpdateType.LOAD_AREA) {
                        if (!structureBlockEntity.isStructureLoadable()) {
                            this.player.displayClientMessage(Component.translatable("structure_block.load_not_found", structureName), false);
                        }
                        else if (structureBlockEntity.placeStructureIfSameSize(this.player.level())) {
                            this.player.displayClientMessage(Component.translatable("structure_block.load_success", structureName), false);
                        }
                        else {
                            this.player.displayClientMessage(Component.translatable("structure_block.load_prepare", structureName), false);
                        }
                    }
                    else if (packet.getUpdateType() == StructureBlockEntity.UpdateType.SCAN_AREA) {
                        if (structureBlockEntity.detectSize()) {
                            this.player.displayClientMessage(Component.translatable("structure_block.size_success", structureName), false);
                        }
                        else {
                            this.player.displayClientMessage(Component.translatable("structure_block.size_failure"), false);
                        }
                    }
                }
                else {
                    this.player.displayClientMessage(Component.translatable("structure_block.invalid_structure_name", packet.getName()), false);
                }
                structureBlockEntity.setChanged();
                this.player.level().sendBlockUpdated(pos, blockState, blockState, 3);
            }
        }
    }
    
    @Override
    public void handleSetTestBlock(final ServerboundSetTestBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.canUseGameMasterBlocks()) {
            final BlockPos blockPos = packet.position();
            final BlockState blockState = this.player.level().getBlockState(blockPos);
            final BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
            if (blockEntity instanceof final TestBlockEntity testBlockEntity) {
                testBlockEntity.setMode(packet.mode());
                testBlockEntity.setMessage(packet.message());
                testBlockEntity.setChanged();
                this.player.level().sendBlockUpdated(blockPos, blockState, testBlockEntity.getBlockState(), 3);
            }
        }
    }
    
    @Override
    public void handleTestInstanceBlockAction(final ServerboundTestInstanceBlockActionPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final BlockPos blockPos = packet.pos();
        if (this.player.canUseGameMasterBlocks()) {
            final BlockEntity blockEntity = this.player.level().getBlockEntity(blockPos);
            if (blockEntity instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
                if (packet.action() != ServerboundTestInstanceBlockActionPacket.Action.QUERY && packet.action() != ServerboundTestInstanceBlockActionPacket.Action.INIT) {
                    testInstanceBlockEntity.set(packet.data());
                    if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.RESET) {
                        final TestInstanceBlockEntity testInstanceBlockEntity2 = testInstanceBlockEntity;
                        final ServerPlayer player = this.player;
                        Objects.requireNonNull(player);
                        testInstanceBlockEntity2.resetTest(player::sendSystemMessage);
                    }
                    else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.SAVE) {
                        final TestInstanceBlockEntity testInstanceBlockEntity3 = testInstanceBlockEntity;
                        final ServerPlayer player2 = this.player;
                        Objects.requireNonNull(player2);
                        testInstanceBlockEntity3.saveTest(player2::sendSystemMessage);
                    }
                    else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.EXPORT) {
                        final TestInstanceBlockEntity testInstanceBlockEntity4 = testInstanceBlockEntity;
                        final ServerPlayer player3 = this.player;
                        Objects.requireNonNull(player3);
                        testInstanceBlockEntity4.exportTest(player3::sendSystemMessage);
                    }
                    else if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.RUN) {
                        final TestInstanceBlockEntity testInstanceBlockEntity5 = testInstanceBlockEntity;
                        final ServerPlayer player4 = this.player;
                        Objects.requireNonNull(player4);
                        testInstanceBlockEntity5.runTest(player4::sendSystemMessage);
                    }
                    final BlockState blockState = this.player.level().getBlockState(blockPos);
                    this.player.level().sendBlockUpdated(blockPos, Blocks.AIR.defaultBlockState(), blockState, 3);
                }
                else {
                    final Registry<GameTestInstance> registry = this.player.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends GameTestInstance>>)Registries.TEST_INSTANCE);
                    final Optional<ResourceKey<GameTestInstance>> test = packet.data().test();
                    final Registry<GameTestInstance> obj = registry;
                    Objects.requireNonNull(obj);
                    final Optional<Holder.Reference<GameTestInstance>> optional = (Optional<Holder.Reference<GameTestInstance>>)test.flatMap((Function<? super ResourceKey<GameTestInstance>, ? extends Optional<?>>)obj::get);
                    Component component;
                    if (optional.isPresent()) {
                        component = optional.get().value().describe();
                    }
                    else {
                        component = Component.translatable("test_instance.description.no_test").withStyle(ChatFormatting.RED);
                    }
                    Optional<Vec3i> optional2;
                    if (packet.action() == ServerboundTestInstanceBlockActionPacket.Action.QUERY) {
                        optional2 = packet.data().test().flatMap(resourceKey -> TestInstanceBlockEntity.getStructureSize(this.player.level(), resourceKey));
                    }
                    else {
                        optional2 = Optional.empty();
                    }
                    super.connection.send(new ClientboundTestInstanceBlockStatus(component, optional2));
                }
            }
        }
    }
    
    @Override
    public void handleSetJigsawBlock(final ServerboundSetJigsawBlockPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.canUseGameMasterBlocks()) {
            final BlockPos pos = packet.getPos();
            final BlockState blockState = this.player.level().getBlockState(pos);
            final BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
            if (blockEntity instanceof final JigsawBlockEntity jigsawBlockEntity) {
                jigsawBlockEntity.setName(packet.getName());
                jigsawBlockEntity.setTarget(packet.getTarget());
                jigsawBlockEntity.setPool(ResourceKey.create((ResourceKey<? extends Registry<StructureTemplatePool>>)Registries.TEMPLATE_POOL, packet.getPool()));
                jigsawBlockEntity.setFinalState(packet.getFinalState());
                jigsawBlockEntity.setJoint(packet.getJoint());
                jigsawBlockEntity.setPlacementPriority(packet.getPlacementPriority());
                jigsawBlockEntity.setSelectionPriority(packet.getSelectionPriority());
                jigsawBlockEntity.setChanged();
                this.player.level().sendBlockUpdated(pos, blockState, blockState, 3);
            }
        }
    }
    
    @Override
    public void handleJigsawGenerate(final ServerboundJigsawGeneratePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.canUseGameMasterBlocks()) {
            final BlockPos pos = packet.getPos();
            final BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
            if (blockEntity instanceof final JigsawBlockEntity jigsawBlockEntity) {
                jigsawBlockEntity.generate(this.player.level(), packet.levels(), packet.keepJigsaws());
            }
        }
    }
    
    @Override
    public void handleSelectTrade(final ServerboundSelectTradePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final int item = packet.getItem();
        final AbstractContainerMenu containerMenu = this.player.containerMenu;
        if (containerMenu instanceof final MerchantMenu merchantMenu) {
            final TradeSelectEvent tradeSelectEvent = CraftEventFactory.callTradeSelectEvent(item, merchantMenu);
            if (tradeSelectEvent.isCancelled()) {
                this.player.containerMenu.sendAllDataToRemote();
                return;
            }
            if (!merchantMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, merchantMenu);
                return;
            }
            merchantMenu.setSelectionHint(item);
            merchantMenu.tryMoveItems(item);
        }
    }
    
    @Override
    public void handleEditBook(final ServerboundEditBookPacket packet) {
        if (UniverseConfig.disableBooks) {
            return;
        }
        final IntOr.Disabled pageMax = GlobalConfiguration.get().itemValidation.bookSize.pageMax;
        if (!super.cserver.isPrimaryThread() && pageMax.enabled()) {
            final List<String> pageList = packet.pages();
            long byteTotal = 0L;
            final int maxBookPageSize = pageMax.intValue();
            final double multiplier = Math.clamp(GlobalConfiguration.get().itemValidation.bookSize.totalMultiplier, 0.3, 1.0);
            long byteAllowed = maxBookPageSize;
            for (final String page : pageList) {
                final int byteLength = page.getBytes(StandardCharsets.UTF_8).length;
                byteTotal += byteLength;
                final int length = page.length();
                int multiByteCharacters = 0;
                if (byteLength != length) {
                    for (final char c : page.toCharArray()) {
                        if (c > '\u007f') {
                            ++multiByteCharacters;
                        }
                    }
                }
                byteAllowed += (long)(maxBookPageSize * Math.clamp(length / 255.0, 0.1, 1.0) * multiplier);
                if (multiByteCharacters > 1) {
                    byteAllowed -= multiByteCharacters;
                }
            }
            if (byteTotal > byteAllowed) {
                ServerGamePacketListenerImpl.LOGGER.warn("{} tried to send a book too large. Book size: {} - Allowed: {} - Pages: {}", this.player.getScoreboardName(), byteTotal, byteAllowed, pageList.size());
                this.disconnectAsync(Component.literal("Book too large!"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
                return;
            }
        }
        if (this.lastBookTick + 20 > MinecraftServer.currentTick) {
            this.disconnectAsync(Component.literal("Book edited too quickly!"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
            return;
        }
        this.lastBookTick = MinecraftServer.currentTick;
        final int slot = packet.slot();
        if (Inventory.isHotbarSlot(slot) || slot == 40) {
            final List<String> list = (List<String>)Lists.newArrayList();
            final Optional<String> title;
            final Optional<String> optional = title = packet.title();
            final List<String> obj = list;
            Objects.requireNonNull(obj);
            title.ifPresent(obj::add);
            list.addAll(packet.pages());
            final Consumer<List<FilteredText>> consumer = optional.isPresent() ? (texts -> this.signBook(texts.get(0), texts.subList(1, texts.size()), slot)) : (list1 -> this.updateBookContents(list1, slot));
            this.filterTextPacket(list).thenAcceptAsync((Consumer<? super List<FilteredText>>)consumer, (Executor)super.server);
        }
    }
    
    private void updateBookContents(final List<FilteredText> pages, final int index) {
        final ItemStack handItem = this.player.getInventory().getItem(index);
        final ItemStack item = handItem.copy();
        if (item.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
            final List<Filterable<String>> list = pages.stream().map((Function<? super Object, ? extends Filterable<String>>)this::filterableFromOutgoing).toList();
            item.set(DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(list));
            this.player.getInventory().setItem(index, CraftEventFactory.handleEditBookEvent(this.player, index, handItem, item));
        }
    }
    
    private void signBook(final FilteredText title, final List<FilteredText> pages, final int index) {
        final ItemStack item = this.player.getInventory().getItem(index);
        if (item.has(DataComponents.WRITABLE_BOOK_CONTENT)) {
            final ItemStack itemStack = item.transmuteCopy(Items.WRITTEN_BOOK);
            itemStack.remove((DataComponentType<?>)DataComponents.WRITABLE_BOOK_CONTENT);
            final List<Filterable<Component>> list = pages.stream().map(filteredText -> this.filterableFromOutgoing(filteredText).map(Component::literal)).toList();
            itemStack.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(this.filterableFromOutgoing(title), this.player.getPlainTextName(), 0, list, true));
            CraftEventFactory.handleEditBookEvent(this.player, index, item, itemStack);
            this.player.getInventory().setItem(index, item);
        }
    }
    
    private Filterable<String> filterableFromOutgoing(final FilteredText filteredText) {
        return this.player.isTextFilteringEnabled() ? Filterable.passThrough(filteredText.filteredOrEmpty()) : Filterable.from(filteredText);
    }
    
    @Override
    public void handleEntityTagQuery(final ServerboundEntityTagQueryPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            final Entity entity = this.player.level().getEntity(packet.getEntityId());
            if (entity != null) {
                try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(entity.problemPath(), ServerGamePacketListenerImpl.LOGGER)) {
                    final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, entity.registryAccess());
                    entity.saveWithoutId(tagValueOutput);
                    final CompoundTag compoundTag = tagValueOutput.buildResult();
                    this.send(new ClientboundTagQueryPacket(packet.getTransactionId(), compoundTag));
                }
            }
        }
    }
    
    @Override
    public void handleContainerSlotStateChanged(final ServerboundContainerSlotStateChangedPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!this.player.isSpectator() && packet.containerId() == this.player.containerMenu.containerId) {
            final AbstractContainerMenu containerMenu = this.player.containerMenu;
            if (containerMenu instanceof final CrafterMenu crafterMenu) {
                final Container container = crafterMenu.getContainer();
                if (container instanceof final CrafterBlockEntity crafterBlockEntity) {
                    crafterBlockEntity.setSlotState(packet.slotId(), packet.newState());
                }
            }
        }
    }
    
    @Override
    public void handleBlockEntityTagQuery(final ServerboundBlockEntityTagQueryPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            final BlockEntity blockEntity = this.player.level().getBlockEntity(packet.getPos());
            final CompoundTag compoundTag = (blockEntity != null) ? blockEntity.saveWithoutMetadata(this.player.registryAccess()) : null;
            this.send(new ClientboundTagQueryPacket(packet.getTransactionId(), compoundTag));
        }
    }
    
    @Override
    public void handleMovePlayer(final ServerboundMovePlayerPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (containsInvalidValues(packet.getX(0.0), packet.getY(0.0), packet.getZ(0.0), packet.getYRot(0.0f), packet.getXRot(0.0f))) {
            this.disconnect(Component.translatable("multiplayer.disconnect.invalid_player_movement"), PlayerKickEvent.Cause.INVALID_PLAYER_MOVEMENT);
        }
        else {
            final ServerLevel serverLevel = this.player.level();
            if (!this.player.wonGame && !this.player.isImmobile()) {
                if (this.tickCount == 0) {
                    this.resetPosition();
                }
                if (this.hasClientLoaded()) {
                    final float toYaw;
                    final float f = toYaw = Mth.wrapDegrees(packet.getYRot(this.player.getYRot()));
                    final float toPitch;
                    final float f2 = toPitch = Mth.wrapDegrees(packet.getXRot(this.player.getXRot()));
                    if (this.updateAwaitingTeleport()) {
                        this.player.absSnapRotationTo(f, f2);
                    }
                    else {
                        final double toX;
                        final double d = toX = clampHorizontal(packet.getX(this.player.getX()));
                        final double toY;
                        final double d2 = toY = clampVertical(packet.getY(this.player.getY()));
                        final double toZ;
                        final double d3 = toZ = clampHorizontal(packet.getZ(this.player.getZ()));
                        if (this.player.isPassenger()) {
                            this.player.absSnapTo(this.player.getX(), this.player.getY(), this.player.getZ(), f, f2);
                            this.player.level().getChunkSource().move(this.player);
                            this.allowedPlayerTicks = 20;
                        }
                        else {
                            final ChunkPos playerStartChunkPosition = this.player.chunkPosition();
                            final double prevX = this.player.getX();
                            final double prevY = this.player.getY();
                            final double prevZ = this.player.getZ();
                            final float prevYaw = this.player.getYRot();
                            final float prevPitch = this.player.getXRot();
                            final double x = this.player.getX();
                            final double y = this.player.getY();
                            final double z = this.player.getZ();
                            double d4 = d - this.firstGoodX;
                            double d5 = d2 - this.firstGoodY;
                            double d6 = d3 - this.firstGoodZ;
                            final double d7 = this.player.getDeltaMovement().lengthSqr();
                            double d8 = d4 * d4 + d5 * d5 + d6 * d6;
                            final double currDeltaX = toX - prevX;
                            final double currDeltaY = toY - prevY;
                            final double currDeltaZ = toZ - prevZ;
                            d8 = Math.max(d8, currDeltaX * currDeltaX + currDeltaY * currDeltaY + currDeltaZ * currDeltaZ - 1.0);
                            final double otherFieldX = d - this.lastGoodX;
                            final double otherFieldY = d2 - this.lastGoodY;
                            final double otherFieldZ = d3 - this.lastGoodZ;
                            d8 = Math.max(d8, otherFieldX * otherFieldX + otherFieldY * otherFieldY + otherFieldZ * otherFieldZ - 1.0);
                            if (this.player.isSleeping()) {
                                if (d8 > 1.0) {
                                    this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), f, f2);
                                }
                            }
                            else {
                                final boolean isFallFlying = this.player.isFallFlying();
                                if (serverLevel.tickRateManager().runsNormally()) {
                                    ++this.receivedMovePacketCount;
                                    int i = this.receivedMovePacketCount - this.knownMovePacketCount;
                                    this.allowedPlayerTicks += (int)(System.currentTimeMillis() / 50L - this.lastTick);
                                    this.allowedPlayerTicks = Math.max(this.allowedPlayerTicks, 1);
                                    this.lastTick = (int)(System.currentTimeMillis() / 50L);
                                    if (i > Math.max(this.allowedPlayerTicks, 5)) {
                                        ServerGamePacketListenerImpl.LOGGER.debug("{} is sending move packets too frequently ({} packets since last tick)", this.player.getPlainTextName(), i);
                                        i = 1;
                                    }
                                    if (packet.hasRot || d8 > 0.0) {
                                        --this.allowedPlayerTicks;
                                    }
                                    else {
                                        this.allowedPlayerTicks = 20;
                                    }
                                    double speed;
                                    if (this.player.getAbilities().flying) {
                                        speed = this.player.getAbilities().flyingSpeed * 20.0f;
                                    }
                                    else {
                                        speed = this.player.getAbilities().walkingSpeed * 10.0f;
                                    }
                                    if (this.player.level().paperConfig().chunks.preventMovingIntoUnloadedChunks && (this.player.getX() != toX || this.player.getZ() != toZ) && !serverLevel.areChunksLoadedForMove(this.player.getBoundingBox().expandTowards(new Vec3(toX, toY, toZ).subtract(this.player.position())))) {
                                        final PlayerFailMoveEvent event = this.fireFailMove(PlayerFailMoveEvent.FailReason.MOVED_INTO_UNLOADED_CHUNK, toX, toY, toZ, toYaw, toPitch, false);
                                        if (!event.isAllowed()) {
                                            this.internalTeleport(PositionMoveRotation.of(this.player), Collections.emptySet());
                                            return;
                                        }
                                    }
                                    if (this.shouldCheckPlayerMovement(isFallFlying)) {
                                        final float f3 = isFallFlying ? 300.0f : 100.0f;
                                        if (d8 - d7 > Math.max(f3, Mth.square(SpigotConfig.movedTooQuicklyMultiplier * (float)i * speed))) {
                                            final PlayerFailMoveEvent event2 = this.fireFailMove(PlayerFailMoveEvent.FailReason.MOVED_TOO_QUICKLY, toX, toY, toZ, toYaw, toPitch, true);
                                            if (!event2.isAllowed()) {
                                                if (event2.getLogWarning()) {
                                                    ServerGamePacketListenerImpl.LOGGER.warn("{} moved too quickly! {},{},{}", this.player.getPlainTextName(), d4, d5, d6);
                                                }
                                                this.teleport(this.player.getX(), this.player.getY(), this.player.getZ(), this.player.getYRot(), this.player.getXRot());
                                                return;
                                            }
                                        }
                                    }
                                }
                                final AABB boundingBox = this.player.getBoundingBox();
                                d4 = d - this.lastGoodX;
                                d5 = d2 - this.lastGoodY;
                                d6 = d3 - this.lastGoodZ;
                                final boolean flag = d5 > UniverseConfig.minJumpVerticalDeltaThreshold;
                                if (this.player.onGround() && !packet.isOnGround() && flag) {
                                    final Player player = this.getCraftPlayer();
                                    Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYaw, this.lastPitch);
                                    final Location to = player.getLocation().copy();
                                    if (packet.hasPos) {
                                        to.setX(packet.x);
                                        to.setY(packet.y);
                                        to.setZ(packet.z);
                                    }
                                    if (packet.hasRot) {
                                        to.setYaw(packet.yRot);
                                        to.setPitch(packet.xRot);
                                    }
                                    final PlayerJumpEvent event3 = new PlayerJumpEvent(player, from, to);
                                    if (!event3.callEvent()) {
                                        from = event3.getFrom();
                                        this.internalTeleport(new PositionMoveRotation(CraftLocation.toVec3(from), Vec3.ZERO, from.getYaw(), from.getPitch()), Collections.emptySet());
                                        return;
                                    }
                                    this.player.jumpFromGround();
                                }
                                final boolean flag2 = this.player.verticalCollisionBelow;
                                this.player.move(MoverType.PLAYER, new Vec3(d4, d5, d6));
                                this.player.onGround = packet.isOnGround();
                                final boolean didCollide = toX != this.player.getX() || toY != this.player.getY() || toZ != this.player.getZ();
                                if (this.awaitingPositionFromClient != null) {
                                    return;
                                }
                                final double verticalDelta = d5;
                                d4 = d - this.player.getX();
                                d5 = d2 - this.player.getY();
                                if (d5 > -0.5 || d5 < 0.5) {
                                    d5 = 0.0;
                                }
                                d6 = d3 - this.player.getZ();
                                d8 = d4 * d4 + d5 * d5 + d6 * d6;
                                boolean movedWrongly = false;
                                if (!this.player.isChangingDimension() && d8 > SpigotConfig.movedWronglyThreshold && !this.player.isSleeping() && !this.player.isCreative() && !this.player.isSpectator() && !this.player.isInPostImpulseGraceTime()) {
                                    final PlayerFailMoveEvent event4 = this.fireFailMove(PlayerFailMoveEvent.FailReason.MOVED_WRONGLY, toX, toY, toZ, toYaw, toPitch, true);
                                    if (!event4.isAllowed()) {
                                        movedWrongly = true;
                                        if (event4.getLogWarning()) {
                                            ServerGamePacketListenerImpl.LOGGER.warn("{} moved wrongly!", this.player.getPlainTextName());
                                        }
                                    }
                                }
                                boolean allowMovement = this.player.noPhysics || this.player.isSleeping() || !movedWrongly;
                                this.player.absSnapTo(d, d2, d3, f, f2);
                                if (!this.player.noPhysics && !this.player.isSleeping() && allowMovement) {
                                    final AABB newBox = this.player.getBoundingBox();
                                    if (didCollide || !boundingBox.equals(newBox)) {
                                        allowMovement = !this.hasNewCollision(serverLevel, this.player, boundingBox, newBox);
                                    }
                                }
                                if (!allowMovement) {
                                    final PlayerFailMoveEvent event5 = this.fireFailMove(PlayerFailMoveEvent.FailReason.CLIPPED_INTO_BLOCK, toX, toY, toZ, toYaw, toPitch, false);
                                    if (event5.isAllowed()) {
                                        allowMovement = true;
                                    }
                                }
                                if (allowMovement) {
                                    this.player.absSnapTo(prevX, prevY, prevZ, prevYaw, prevPitch);
                                    final Player player2 = this.getCraftPlayer();
                                    if (!this.hasMoved) {
                                        this.lastPosX = prevX;
                                        this.lastPosY = prevY;
                                        this.lastPosZ = prevZ;
                                        this.lastYaw = prevYaw;
                                        this.lastPitch = prevPitch;
                                        this.hasMoved = true;
                                    }
                                    final Location from2 = new Location(player2.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYaw, this.lastPitch);
                                    final Location to2 = player2.getLocation().copy();
                                    if (packet.hasPos) {
                                        to2.setX(packet.x);
                                        to2.setY(packet.y);
                                        to2.setZ(packet.z);
                                    }
                                    if (packet.hasRot) {
                                        to2.setYaw(packet.yRot);
                                        to2.setPitch(packet.xRot);
                                    }
                                    final double delta = Mth.square(this.lastPosX - to2.getX()) + Mth.square(this.lastPosY - to2.getY()) + Mth.square(this.lastPosZ - to2.getZ());
                                    final float deltaAngle = Math.abs(this.lastYaw - to2.getYaw()) + Math.abs(this.lastPitch - to2.getPitch());
                                    if ((delta > 0.00390625 || deltaAngle > 10.0f) && !this.player.isImmobile()) {
                                        this.lastPosX = to2.getX();
                                        this.lastPosY = to2.getY();
                                        this.lastPosZ = to2.getZ();
                                        this.lastYaw = to2.getYaw();
                                        this.lastPitch = to2.getPitch();
                                        final Location oldTo = to2.copy();
                                        final PlayerMoveEvent event6 = new PlayerMoveEvent(player2, from2, to2);
                                        super.cserver.getPluginManager().callEvent(event6);
                                        if (event6.isCancelled()) {
                                            this.internalTeleport(from2);
                                            return;
                                        }
                                        if (!this.hasStepped && (from2.getX() != to2.getX() || from2.getY() != to2.getY() || from2.getZ() != to2.getZ())) {
                                            new PlayerInitialMoveEvent(player2).callEvent();
                                            this.hasStepped = true;
                                        }
                                        if (!oldTo.equals(event6.getTo()) && !event6.isCancelled()) {
                                            this.player.getBukkitEntity().teleport(event6.getTo(), PlayerTeleportEvent.TeleportCause.PLUGIN);
                                            return;
                                        }
                                        if (!from2.equals(this.getCraftPlayer().getLocation()) && this.justTeleported) {
                                            this.justTeleported = false;
                                            return;
                                        }
                                    }
                                    this.player.absSnapTo(d, d2, d3, f, f2);
                                    final boolean isAutoSpinAttack = this.player.isAutoSpinAttack();
                                    this.clientIsFloating = (verticalDelta >= -0.03125 && !flag2 && !this.player.isSpectator() && !super.server.allowFlight() && !this.player.getAbilities().mayfly && !this.player.hasEffect(MobEffects.LEVITATION) && !isFallFlying && !isAutoSpinAttack && this.noBlocksAround(this.player));
                                    if (!UniverseConfig.reducePlayerChunkSourceUpdates || this.player.level() != serverLevel || this.player.chunkPosition() != playerStartChunkPosition) {
                                        this.player.level().getChunkSource().move(this.player);
                                    }
                                    final Vec3 vec3 = new Vec3(this.player.getX() - x, this.player.getY() - y, this.player.getZ() - z);
                                    this.player.setOnGroundWithMovement(packet.isOnGround(), packet.horizontalCollision(), vec3);
                                    this.player.doCheckFallDamage(vec3.x, vec3.y, vec3.z, packet.isOnGround());
                                    this.handlePlayerKnownMovement(vec3);
                                    if (flag) {
                                        this.player.resetFallDistance();
                                    }
                                    if (packet.isOnGround() || this.player.hasLandedInLiquid() || this.player.onClimbable() || this.player.isSpectator() || isFallFlying || isAutoSpinAttack) {
                                        this.player.tryResetCurrentImpulseContext();
                                    }
                                    this.player.checkMovementStatistics(this.player.getX() - x, this.player.getY() - y, this.player.getZ() - z);
                                    this.lastGoodX = this.player.getX();
                                    this.lastGoodY = this.player.getY();
                                    this.lastGoodZ = this.player.getZ();
                                }
                                else {
                                    this.internalTeleport(x, y, z, f, f2);
                                    this.player.doCheckFallDamage(this.player.getX() - x, this.player.getY() - y, this.player.getZ() - z, packet.isOnGround());
                                    this.player.removeLatestMovementRecording();
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private boolean shouldCheckPlayerMovement(final boolean isElytraMovement) {
        if (this.isSingleplayerOwner()) {
            return false;
        }
        if (this.player.isChangingDimension()) {
            return false;
        }
        final GameRules gameRules = this.player.level().getGameRules();
        return gameRules.get(GameRules.PLAYER_MOVEMENT_CHECK) && (!isElytraMovement || gameRules.get(GameRules.ELYTRA_MOVEMENT_CHECK));
    }
    
    private boolean updateAwaitingTeleport() {
        if (this.awaitingPositionFromClient != null) {
            this.allowedPlayerTicks = 20;
            return true;
        }
        this.awaitingTeleportTime = this.tickCount;
        return false;
    }
    
    private boolean hasNewCollision(final ServerLevel level, final Entity entity, final AABB oldBox, final AABB newBox) {
        final List<AABB> collisionsBB = new ArrayList<AABB>();
        final List<VoxelShape> collisionsVoxel = new ArrayList<VoxelShape>();
        CollisionUtil.getCollisions(level, entity, newBox, collisionsVoxel, collisionsBB, 6, null, null);
        for (int i = 0, len = collisionsBB.size(); i < len; ++i) {
            final AABB box = collisionsBB.get(i);
            if (!CollisionUtil.voxelShapeIntersect(box, oldBox)) {
                return true;
            }
        }
        for (int i = 0, len = collisionsVoxel.size(); i < len; ++i) {
            final VoxelShape voxel = collisionsVoxel.get(i);
            if (!CollisionUtil.voxelShapeIntersectNoEmpty(voxel, oldBox)) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isEntityCollidingWithAnythingNew(final LevelReader level, final Entity entity, final AABB box, final double x, final double y, final double z) {
        final AABB aabb = entity.getBoundingBox().move(x - entity.getX(), y - entity.getY(), z - entity.getZ());
        final Iterable<VoxelShape> preMoveCollisions = level.getPreMoveCollisions(entity, aabb.deflate(9.999999747378752E-6), box.getBottomCenter());
        final VoxelShape voxelShape = Shapes.create(box.deflate(9.999999747378752E-6));
        for (final VoxelShape voxelShape2 : preMoveCollisions) {
            if (!Shapes.joinIsNotEmpty(voxelShape2, voxelShape, BooleanOp.AND)) {
                return true;
            }
        }
        return false;
    }
    
    public void teleport(final double x, final double y, final double z, final float yRot, final float xRot) {
        this.teleport(x, y, z, yRot, xRot, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public boolean teleport(final double x, final double y, final double z, final float yRot, final float xRot, final PlayerTeleportEvent.TeleportCause cause) {
        return this.teleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet(), cause);
    }
    
    public void teleport(final PositionMoveRotation posMoveRotation, final Set<Relative> relatives) {
        this.teleport(posMoveRotation, relatives, PlayerTeleportEvent.TeleportCause.UNKNOWN);
    }
    
    public boolean teleport(PositionMoveRotation posMoveRotation, Set<Relative> relatives, final PlayerTeleportEvent.TeleportCause cause) {
        final Player player = this.getCraftPlayer();
        final Location from = player.getLocation();
        final PositionMoveRotation absolutePosition = PositionMoveRotation.calculateAbsolute(PositionMoveRotation.of(this.player), posMoveRotation, relatives);
        Location to = CraftLocation.toBukkit(absolutePosition.position(), this.player.level(), absolutePosition.yRot(), absolutePosition.xRot());
        if (from.equals(to)) {
            this.internalTeleport(posMoveRotation, relatives);
            return true;
        }
        final Set<TeleportFlag.Relative> relativeFlags = EnumSet.noneOf(TeleportFlag.Relative.class);
        for (final Relative relativeArgument : relatives) {
            final TeleportFlag.Relative flag = CraftEntity.deltaRelativeToAPI(relativeArgument);
            if (flag != null) {
                relativeFlags.add(flag);
            }
        }
        final PlayerTeleportEvent event = new PlayerTeleportEvent(player, from.copy(), to.copy(), cause, Set.copyOf((Collection<? extends TeleportFlag.Relative>)relativeFlags));
        super.cserver.getPluginManager().callEvent(event);
        if (event.isCancelled() || !to.equals(event.getTo())) {
            relatives = Set.of();
            to = (event.isCancelled() ? event.getFrom() : event.getTo());
            posMoveRotation = new PositionMoveRotation(CraftLocation.toVec3(to), Vec3.ZERO, to.getYaw(), to.getPitch());
        }
        this.internalTeleport(posMoveRotation, relatives);
        return !event.isCancelled();
    }
    
    public void internalTeleport(final Location dest) {
        this.internalTeleport(dest.getX(), dest.getY(), dest.getZ(), dest.getYaw(), dest.getPitch());
    }
    
    public void internalTeleport(final double x, final double y, final double z, final float yRot, final float xRot) {
        this.internalTeleport(new PositionMoveRotation(new Vec3(x, y, z), Vec3.ZERO, yRot, xRot), Collections.emptySet());
    }
    
    public void internalTeleport(PositionMoveRotation posMoveRotation, final Set<Relative> relatives) {
        AsyncCatcher.catchOp("teleport");
        if (this.player.isRemoved()) {
            ServerGamePacketListenerImpl.LOGGER.info("Attempt to teleport removed player {} restricted", this.player.getScoreboardName());
            if (super.server.isDebugging()) {
                TraceUtil.dumpTraceForThread("Attempt to teleport removed player");
            }
            return;
        }
        if (Float.isNaN(posMoveRotation.yRot())) {
            posMoveRotation = new PositionMoveRotation(posMoveRotation.position(), posMoveRotation.deltaMovement(), 0.0f, posMoveRotation.xRot());
        }
        if (Float.isNaN(posMoveRotation.xRot())) {
            posMoveRotation = new PositionMoveRotation(posMoveRotation.position(), posMoveRotation.deltaMovement(), posMoveRotation.yRot(), 0.0f);
        }
        this.justTeleported = true;
        this.awaitingTeleportTime = this.tickCount;
        if (++this.awaitingTeleport == Integer.MAX_VALUE) {
            this.awaitingTeleport = 0;
        }
        this.player.teleportSetPosition(posMoveRotation, relatives);
        this.awaitingPositionFromClient = this.player.position();
        this.lastPosX = this.awaitingPositionFromClient.x;
        this.lastPosY = this.awaitingPositionFromClient.y;
        this.lastPosZ = this.awaitingPositionFromClient.z;
        this.lastYaw = this.player.getYRot();
        this.lastPitch = this.player.getXRot();
        this.send(ClientboundPlayerPositionPacket.of(this.awaitingTeleport, posMoveRotation, relatives));
    }
    
    @Override
    public void handlePlayerAction(final ServerboundPlayerActionPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        if (!this.hasClientLoaded()) {
            return;
        }
        final BlockPos pos = packet.getPos();
        this.player.resetLastActionTime();
        final ServerboundPlayerActionPacket.Action action = packet.getAction();
        switch (action) {
            case STAB: {
                if (this.player.isSpectator()) {
                    return;
                }
                final ItemStack itemInHand = this.player.getItemInHand(InteractionHand.MAIN_HAND);
                if (this.player.cannotAttackWithItem(itemInHand, 5)) {
                    return;
                }
                final PiercingWeapon piercingWeapon = itemInHand.get((DataComponentType<? extends PiercingWeapon>)DataComponents.PIERCING_WEAPON);
                if (piercingWeapon != null) {
                    piercingWeapon.attack(this.player, EquipmentSlot.MAINHAND);
                }
                return;
            }
            case SWAP_ITEM_WITH_OFFHAND: {
                if (!this.player.isSpectator()) {
                    final ItemStack itemInHand2 = this.player.getItemInHand(InteractionHand.OFF_HAND);
                    final CraftItemStack mainHand = CraftItemStack.asCraftMirror(itemInHand2);
                    final CraftItemStack offHand = CraftItemStack.asCraftMirror(this.player.getItemInHand(InteractionHand.MAIN_HAND));
                    final PlayerSwapHandItemsEvent swapItemsEvent = new PlayerSwapHandItemsEvent(this.getCraftPlayer(), mainHand.clone(), offHand.clone());
                    super.cserver.getPluginManager().callEvent(swapItemsEvent);
                    if (swapItemsEvent.isCancelled()) {
                        return;
                    }
                    if (swapItemsEvent.getOffHandItem().equals(offHand)) {
                        this.player.setItemInHand(InteractionHand.OFF_HAND, this.player.getItemInHand(InteractionHand.MAIN_HAND));
                    }
                    else {
                        this.player.setItemInHand(InteractionHand.OFF_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getOffHandItem()));
                    }
                    if (swapItemsEvent.getMainHandItem().equals(mainHand)) {
                        this.player.setItemInHand(InteractionHand.MAIN_HAND, itemInHand2);
                    }
                    else {
                        this.player.setItemInHand(InteractionHand.MAIN_HAND, CraftItemStack.asNMSCopy(swapItemsEvent.getMainHandItem()));
                    }
                    this.player.stopUsingItem();
                    if (AttackCooldownUpdateEvent.getHandlerList().getRegisteredListeners().length > 0) {
                        final AttackCooldownUpdateEvent attackCooldownUpdateEvent = new AttackCooldownUpdateEvent(this.player.getBukkitEntity());
                        if (attackCooldownUpdateEvent.callEvent()) {
                            this.player.resetAttackStrengthTicker();
                        }
                    }
                    if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        this.player.detectEquipmentUpdates();
                    }
                }
                return;
            }
            case DROP_ITEM: {
                if (!this.player.isSpectator()) {
                    if (this.lastDropTick != MinecraftServer.currentTick) {
                        this.dropCount = 0;
                        this.lastDropTick = MinecraftServer.currentTick;
                    }
                    else {
                        ++this.dropCount;
                        if (this.dropCount >= 20) {
                            ServerGamePacketListenerImpl.LOGGER.warn(this.player.getScoreboardName() + " dropped their items too quickly!");
                            this.disconnect(Component.literal("You dropped your items too quickly (Hacking?)"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
                            return;
                        }
                    }
                    this.player.drop(false);
                    if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        this.player.detectEquipmentUpdates();
                    }
                }
                return;
            }
            case DROP_ALL_ITEMS: {
                if (!this.player.isSpectator()) {
                    this.player.drop(true);
                    if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        this.player.detectEquipmentUpdates();
                    }
                }
                return;
            }
            case RELEASE_USE_ITEM: {
                this.player.releaseUsingItem();
                if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                    this.player.detectEquipmentUpdates();
                }
                return;
            }
            case START_DESTROY_BLOCK:
            case ABORT_DESTROY_BLOCK:
            case STOP_DESTROY_BLOCK: {
                if (this.player.level().getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4) == null || !this.player.isWithinBlockInteractionRange(pos, 1.0)) {
                    this.player.connection.ackBlockChangesUpTo(packet.getSequence());
                    return;
                }
                this.player.gameMode.capturedBlockEntity = false;
                this.player.gameMode.captureSentBlockEntities = true;
                this.player.gameMode.handleBlockBreakAction(pos, action, packet.getDirection(), this.player.level().getMaxY(), packet.getSequence());
                this.ackBlockChangesUpTo(packet.getSequence());
                this.player.gameMode.captureSentBlockEntities = false;
                if (this.player.gameMode.capturedBlockEntity) {
                    this.send(new ClientboundBlockChangedAckPacket(this.ackBlockChangesUpTo));
                    this.player.connection.ackBlockChangesUpTo = -1;
                    this.player.gameMode.capturedBlockEntity = false;
                    final BlockEntity blockEntity = this.player.level().getBlockEntity(pos);
                    if (blockEntity != null) {
                        this.player.connection.send(blockEntity.getUpdatePacket());
                    }
                }
                if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                    this.player.detectEquipmentUpdates();
                }
                return;
            }
            default: {
                throw new IllegalArgumentException("Invalid player action");
            }
        }
    }
    
    private static boolean wasBlockPlacementAttempt(final ServerPlayer player, final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        final Item item = stack.getItem();
        if (!(item instanceof BlockItem)) {
            if (!(item instanceof BucketItem)) {
                return false;
            }
            final BucketItem bucketItem = (BucketItem)item;
            if (bucketItem.getContent() == Fluids.EMPTY) {
                return false;
            }
        }
        if (!player.getCooldowns().isOnCooldown(stack)) {
            return true;
        }
        return false;
    }
    
    private boolean checkLimit(final long timestamp) {
        if (!GlobalConfiguration.get().spamLimiter.incomingPacketThreshold.enabled()) {
            return true;
        }
        final int threshold = GlobalConfiguration.get().spamLimiter.incomingPacketThreshold.intValue();
        if (this.lastLimitedPacket != -1L && timestamp - this.lastLimitedPacket < threshold && this.limitedPackets++ >= 8) {
            return false;
        }
        if (this.lastLimitedPacket == -1L || timestamp - this.lastLimitedPacket >= threshold) {
            this.lastLimitedPacket = timestamp;
            this.limitedPackets = 0;
            return true;
        }
        return true;
    }
    
    @Override
    public void handleUseItemOn(final ServerboundUseItemOnPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        if (!this.checkLimit(packet.timestamp)) {
            return;
        }
        if (this.hasClientLoaded()) {
            this.ackBlockChangesUpTo(packet.getSequence());
            final ServerLevel serverLevel = this.player.level();
            final InteractionHand hand = packet.getHand();
            final ItemStack itemInHand = this.player.getItemInHand(hand);
            if (itemInHand.isItemEnabled(serverLevel.enabledFeatures())) {
                final BlockHitResult hitResult = packet.getHitResult();
                final Vec3 location = hitResult.getLocation();
                if (!Double.isFinite(location.x()) || !Double.isFinite(location.y()) || !Double.isFinite(location.z())) {
                    return;
                }
                final BlockPos blockPos = hitResult.getBlockPos();
                if (this.player.isWithinBlockInteractionRange(blockPos, 1.0)) {
                    final Vec3 vec3 = location.subtract(Vec3.atCenterOf(blockPos));
                    final double d = 1.0000001;
                    if (Math.abs(vec3.x()) < 1.0000001 && Math.abs(vec3.y()) < 1.0000001 && Math.abs(vec3.z()) < 1.0000001) {
                        final Direction direction = hitResult.getDirection();
                        this.player.resetLastActionTime();
                        final int maxY = this.player.level().getMaxY();
                        if (blockPos.getY() <= maxY) {
                            if (this.awaitingPositionFromClient == null && (serverLevel.mayInteract(this.player, blockPos) || (serverLevel.paperConfig().spawn.allowUsingSignsInsideSpawnProtection && serverLevel.getBlockState(blockPos).getBlock() instanceof SignBlock))) {
                                this.player.stopUsingItem();
                                final InteractionResult interactionResult = this.player.gameMode.useItemOn(this.player, serverLevel, itemInHand, hand, hitResult);
                                if (interactionResult.consumesAction()) {
                                    CriteriaTriggers.ANY_BLOCK_USE.trigger(this.player, hitResult.getBlockPos(), itemInHand.copy());
                                }
                                if (direction == Direction.UP && !interactionResult.consumesAction() && blockPos.getY() >= maxY && wasBlockPlacementAttempt(this.player, itemInHand)) {
                                    final Component component = Component.translatable("build.tooHigh", maxY).withStyle(ChatFormatting.RED);
                                    this.player.sendSystemMessage(component, true);
                                }
                                else if (interactionResult instanceof final InteractionResult.Success success) {
                                    if (success.swingSource() == InteractionResult.SwingSource.SERVER && !this.player.gameMode.interactResult) {
                                        this.player.swing(hand, true);
                                    }
                                }
                            }
                            else if (super.server.isUnderSpawnProtection(serverLevel, blockPos, this.player)) {
                                if (MCUtil.clientPredictsInteraction(this.player, serverLevel.getBlockState(blockPos), itemInHand)) {
                                    this.player.containerMenu.sendAllDataToRemote();
                                }
                                else {
                                    this.player.containerMenu.forceHeldSlot(hand);
                                }
                            }
                        }
                        else {
                            final Component component2 = Component.translatable("build.tooHigh", maxY).withStyle(ChatFormatting.RED);
                            this.player.sendSystemMessage(component2, true);
                        }
                        this.send(new ClientboundBlockUpdatePacket(serverLevel, blockPos));
                        this.send(new ClientboundBlockUpdatePacket(serverLevel, blockPos.relative(direction)));
                        if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                            this.player.detectEquipmentUpdates();
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void handleUseItem(final ServerboundUseItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        if (!this.checkLimit(packet.timestamp)) {
            return;
        }
        if (this.hasClientLoaded()) {
            this.ackBlockChangesUpTo(packet.getSequence());
            final ServerLevel serverLevel = this.player.level();
            final InteractionHand hand = packet.getHand();
            ItemStack itemInHand = this.player.getItemInHand(hand);
            this.player.resetLastActionTime();
            if (!itemInHand.isEmpty() && itemInHand.isItemEnabled(serverLevel.enabledFeatures())) {
                final float f = Mth.wrapDegrees(packet.getYRot());
                final float f2 = Mth.wrapDegrees(packet.getXRot());
                if (f2 != this.player.getXRot() || f != this.player.getYRot()) {
                    this.player.absSnapRotationTo(f, f2);
                }
                final double x = this.player.getX();
                final double eyeY = this.player.getEyeY();
                final double z = this.player.getZ();
                final Vec3 from = new Vec3(x, eyeY, z);
                final float f3 = Mth.cos(-f * 0.017453292f - 3.1415927f);
                final float f4 = Mth.sin(-f * 0.017453292f - 3.1415927f);
                final float f5 = -Mth.cos(-f2 * 0.017453292f);
                final float f6 = Mth.sin(-f2 * 0.017453292f);
                final float f7 = f4 * f5;
                final float f8 = f3 * f5;
                final double d3 = this.player.blockInteractionRange();
                final Vec3 to = from.add(f7 * d3, f6 * d3, f8 * d3);
                final BlockHitResult hitResult = this.player.level().clip(new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.player));
                boolean cancelled;
                if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK) {
                    final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_AIR, itemInHand, hand, InteractSource.INTERACT_AIR);
                    cancelled = (event.useItemInHand() == Event.Result.DENY);
                }
                else {
                    if (this.player.gameMode.firedInteract && this.player.gameMode.interactPosition.equals(hitResult.getBlockPos()) && this.player.gameMode.interactHand == hand && ItemStack.isSameItemSameComponents(this.player.gameMode.interactItemStack, itemInHand)) {
                        cancelled = this.player.gameMode.interactResult;
                    }
                    else {
                        final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.RIGHT_CLICK_BLOCK, hitResult.getBlockPos(), hitResult.getDirection(), itemInHand, true, hand, hitResult.getLocation(), InteractSource.INTERACT_BLOCK);
                        cancelled = (event.useItemInHand() == Event.Result.DENY);
                    }
                    this.player.gameMode.firedInteract = false;
                }
                if (cancelled) {
                    this.player.resyncUsingItem(this.player);
                    if (MCUtil.clientPredictsInteraction(this.player, Blocks.AIR.defaultBlockState(), itemInHand)) {
                        this.player.containerMenu.sendAllDataToRemote();
                    }
                    else {
                        this.player.containerMenu.forceHeldSlotAndArmor(hand);
                    }
                    return;
                }
                itemInHand = this.player.getItemInHand(hand);
                if (itemInHand.isEmpty()) {
                    return;
                }
                final InteractionResult useItem = this.player.gameMode.useItem(this.player, serverLevel, itemInHand, hand);
                if (useItem instanceof final InteractionResult.Success success) {
                    if (success.swingSource() == InteractionResult.SwingSource.SERVER) {
                        this.player.swing(hand, true);
                    }
                }
            }
        }
    }
    
    @Override
    public void handleTeleportToEntityPacket(final ServerboundTeleportToEntityPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isSpectator()) {
            for (final ServerLevel serverLevel : super.server.levelsArray) {
                final Entity entity = packet.getEntity(serverLevel);
                if (entity != null) {
                    this.player.teleportTo(serverLevel, entity.getX(), entity.getY(), entity.getZ(), Set.of(), entity.getYRot(), entity.getXRot(), true, PlayerTeleportEvent.TeleportCause.SPECTATE);
                    return;
                }
            }
        }
    }
    
    @Override
    public void handlePaddleBoat(final ServerboundPaddleBoatPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final Entity controlledVehicle = this.player.getControlledVehicle();
        if (controlledVehicle instanceof final AbstractBoat abstractBoat) {
            abstractBoat.setPaddleState(packet.getLeft(), packet.getRight());
        }
    }
    
    @Override
    public void onDisconnect(final DisconnectionDetails details) {
        if (super.processedDisconnect) {
            return;
        }
        super.processedDisconnect = true;
        ServerGamePacketListenerImpl.LOGGER.info("{} lost connection: {}", this.player.getPlainTextName(), details.reason().getString());
        final net.kyori.adventure.text.Component quitMessage = details.quitMessage().map((Function<? super Component, ? extends net.kyori.adventure.text.Component>)PaperAdventure::asAdventure).orElse(null);
        this.removePlayerFromWorld(quitMessage);
        super.onDisconnect(details);
    }
    
    private void removePlayerFromWorld() {
        this.removePlayerFromWorld(null);
    }
    
    private void removePlayerFromWorld(net.kyori.adventure.text.Component quitMessage) {
        this.chatMessageChain.close();
        this.player.disconnect();
        quitMessage = ((quitMessage == null) ? super.server.getPlayerList().remove(this.player) : super.server.getPlayerList().remove(this.player, quitMessage));
        if (!UniverseConfig.disableJoinQuitMessage && quitMessage != null && !quitMessage.equals(net.kyori.adventure.text.Component.empty())) {
            super.server.getPlayerList().broadcastSystemMessage(PaperAdventure.asVanilla(quitMessage), false);
        }
        this.player.getTextFilter().leave();
    }
    
    public void ackBlockChangesUpTo(final int sequence) {
        if (sequence < 0) {
            this.disconnect(Component.literal("Expected packet sequence nr >= 0"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
            throw new IllegalArgumentException("Expected packet sequence nr >= 0");
        }
        this.ackBlockChangesUpTo = Math.max(sequence, this.ackBlockChangesUpTo);
    }
    
    @Override
    public void handleSetCarriedItem(final ServerboundSetCarriedItemPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        if (packet.getSlot() >= 0 && packet.getSlot() < Inventory.getSelectionSize()) {
            if (packet.getSlot() == this.player.getInventory().getSelectedSlot()) {
                return;
            }
            final PlayerItemHeldEvent event = new PlayerItemHeldEvent(this.getCraftPlayer(), this.player.getInventory().getSelectedSlot(), packet.getSlot());
            super.cserver.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                this.send(new ClientboundSetHeldSlotPacket(this.player.getInventory().getSelectedSlot()));
                this.player.resetLastActionTime();
                return;
            }
            if (this.player.getInventory().getSelectedSlot() != packet.getSlot() && this.player.getUsedItemHand() == InteractionHand.MAIN_HAND) {
                this.player.stopUsingItem();
                if (AttackCooldownUpdateEvent.getHandlerList().getRegisteredListeners().length > 0) {
                    final AttackCooldownUpdateEvent attackCooldownUpdateEvent = new AttackCooldownUpdateEvent(this.player.getBukkitEntity());
                    if (attackCooldownUpdateEvent.callEvent()) {
                        this.player.resetAttackStrengthTicker();
                    }
                }
            }
            this.player.getInventory().setSelectedSlot(packet.getSlot());
            this.player.resetLastActionTime();
            if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                this.player.detectEquipmentUpdates();
            }
        }
        else {
            ServerGamePacketListenerImpl.LOGGER.warn("{} tried to set an invalid carried item", this.player.getPlainTextName());
            this.disconnect(Component.literal("Invalid hotbar selection (Hacking?)"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
        }
    }
    
    @Override
    public void handleChat(final ServerboundChatPacket packet) {
        if (super.server.isStopped()) {
            return;
        }
        final Optional<LastSeenMessages> optional = this.unpackAndApplyLastSeen(packet.lastSeenMessages());
        if (!optional.isEmpty()) {
            this.tryHandleChat(packet.message(), false, () -> {
                PlayerChatMessage signedMessage;
                try {
                    signedMessage = this.getSignedMessage(packet, optional.get());
                }
                catch (final SignedMessageChain.DecodeException var6) {
                    this.handleMessageDecodeFailure(var6);
                    return;
                }
                final CompletableFuture<FilteredText> completableFuture = this.filterTextPacket(signedMessage.signedContent()).thenApplyAsync((Function<? super FilteredText, ? extends FilteredText>)Function.identity(), (Executor)super.server.chatExecutor);
                final CompletableFuture<Component> componentFuture = super.server.getChatDecorator().decorate(this.player, null, signedMessage.decoratedContent());
                this.chatMessageChain.append(CompletableFuture.allOf(completableFuture, componentFuture), $ -> {
                    final PlayerChatMessage playerChatMessage = signedMessage.withUnsignedContent(componentFuture.join()).filter(completableFuture.join().mask());
                    this.broadcastChatMessage(playerChatMessage);
                });
            }, false);
        }
    }
    
    @Override
    public void handleChatCommand(final ServerboundChatCommandPacket packet) {
        this.tryHandleChat(packet.command(), true, () -> {
            if (!this.player.hasDisconnected()) {
                this.performUnsignedChatCommand(packet.command());
                this.detectRateSpam("/" + packet.command());
            }
        }, true);
    }
    
    private void performUnsignedChatCommand(String command) {
        final String prefixedCommand = "/" + command;
        if (SpigotConfig.logCommands) {
            if (UniverseConfig.enableCommandLoggingVirtualThreads) {
                Thread.ofVirtual().name("universe-command-thread").start(() -> ServerGamePacketListenerImpl.LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), prefixedCommand));
            }
            else {
                ServerGamePacketListenerImpl.LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), prefixedCommand);
            }
        }
        final PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), prefixedCommand, new LazyPlayerSet(super.server));
        super.cserver.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        command = event.getMessage().substring(1);
        final ParseResults<CommandSourceStack> parseResults = this.parseCommand(command);
        if (super.server.enforceSecureProfile() && SignableCommand.hasSignableArguments(parseResults)) {
            ServerGamePacketListenerImpl.LOGGER.error("Received unsigned command packet from {}, but the command requires signable arguments: {}", this.player.getGameProfile().name(), command);
            this.player.sendSystemMessage(ServerGamePacketListenerImpl.INVALID_COMMAND_SIGNATURE);
        }
        else {
            super.server.getCommands().performCommand(parseResults, command);
        }
    }
    
    @Override
    public void handleSignedChatCommand(final ServerboundChatCommandSignedPacket packet) {
        final Optional<LastSeenMessages> optional = this.unpackAndApplyLastSeen(packet.lastSeenMessages());
        if (!optional.isEmpty()) {
            this.tryHandleChat(packet.command(), true, () -> {
                if (!this.player.hasDisconnected()) {
                    this.performSignedChatCommand(packet, optional.get());
                    this.detectRateSpam("/" + packet.command());
                }
            }, true);
        }
    }
    
    private void performSignedChatCommand(final ServerboundChatCommandSignedPacket packet, final LastSeenMessages lastSeenMessages) {
        String command = "/" + packet.command();
        if (SpigotConfig.logCommands) {
            if (UniverseConfig.enableCommandLoggingVirtualThreads) {
                Thread.ofVirtual().name("universe-command-thread").start(() -> ServerGamePacketListenerImpl.LOGGER.info("{} issued server command: {}", (Object)this.player.getScoreboardName(), "/" + packet.command()));
            }
            else {
                ServerGamePacketListenerImpl.LOGGER.info("{} issued server command: {}", this.player.getScoreboardName(), command);
            }
        }
        final PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(this.getCraftPlayer(), command, new LazyPlayerSet(super.server));
        super.cserver.getPluginManager().callEvent(event);
        command = event.getMessage().substring(1);
        ParseResults<CommandSourceStack> parseResults = this.parseCommand(packet.command());
        Map<String, PlayerChatMessage> map;
        try {
            map = this.collectSignedArguments(packet, (SignableCommand<Object>)SignableCommand.of((ParseResults<S>)parseResults), lastSeenMessages);
        }
        catch (final SignedMessageChain.DecodeException var6) {
            this.handleMessageDecodeFailure(var6);
            return;
        }
        if (event.isCancelled()) {
            return;
        }
        if (!command.equals(packet.command())) {
            parseResults = this.parseCommand(command);
            map = Collections.emptyMap();
        }
        final CommandSigningContext commandSigningContext = new CommandSigningContext.SignedArguments(map);
        parseResults = Commands.mapSource(parseResults, commandSourceStack -> commandSourceStack.withSigningContext(commandSigningContext, this.chatMessageChain));
        super.server.getCommands().performCommand(parseResults, command);
    }
    
    private void handleMessageDecodeFailure(final SignedMessageChain.DecodeException exception) {
        ServerGamePacketListenerImpl.LOGGER.warn("Failed to update secure chat state for {}: '{}'", this.player.getGameProfile().name(), exception.getComponent().getString());
        this.player.sendSystemMessage(exception.getComponent().copy().withStyle(ChatFormatting.RED));
    }
    
    private <S> Map<String, PlayerChatMessage> collectSignedArguments(final ServerboundChatCommandSignedPacket packet, final SignableCommand<S> command, final LastSeenMessages lastSeenMessages) throws SignedMessageChain.DecodeException {
        final List<ArgumentSignatures.Entry> list = packet.argumentSignatures().entries();
        final List<SignableCommand.Argument<S>> list2 = command.arguments();
        if (list.isEmpty()) {
            return this.collectUnsignedArguments(list2);
        }
        final Map<String, PlayerChatMessage> map = new Object2ObjectOpenHashMap<String, PlayerChatMessage>();
        for (final ArgumentSignatures.Entry entry : list) {
            final SignableCommand.Argument<S> argument = command.getArgument(entry.name());
            if (argument == null) {
                this.signedMessageDecoder.setChainBroken();
                throw createSignedArgumentMismatchException(packet.command(), list, list2);
            }
            final SignedMessageBody signedMessageBody = new SignedMessageBody(argument.value(), packet.timeStamp(), packet.salt(), lastSeenMessages);
            map.put(argument.name(), this.signedMessageDecoder.unpack(entry.signature(), signedMessageBody));
        }
        for (final SignableCommand.Argument<S> argument2 : list2) {
            if (!map.containsKey(argument2.name())) {
                throw createSignedArgumentMismatchException(packet.command(), list, list2);
            }
        }
        return map;
    }
    
    private <S> Map<String, PlayerChatMessage> collectUnsignedArguments(final List<SignableCommand.Argument<S>> arguments) throws SignedMessageChain.DecodeException {
        final Map<String, PlayerChatMessage> map = new HashMap<String, PlayerChatMessage>();
        for (final SignableCommand.Argument<S> argument : arguments) {
            final SignedMessageBody signedMessageBody = SignedMessageBody.unsigned(argument.value());
            map.put(argument.name(), this.signedMessageDecoder.unpack(null, signedMessageBody));
        }
        return map;
    }
    
    private static <S> SignedMessageChain.DecodeException createSignedArgumentMismatchException(final String command, final List<ArgumentSignatures.Entry> signedArguments, final List<SignableCommand.Argument<S>> unsignedArguments) {
        final String string = signedArguments.stream().map((Function<? super Object, ?>)ArgumentSignatures.Entry::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
        final String string2 = unsignedArguments.stream().map((Function<? super Object, ?>)SignableCommand.Argument::name).collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
        ServerGamePacketListenerImpl.LOGGER.error("Signed command mismatch between server and client ('{}'): got [{}] from client, but expected [{}]", command, string, string2);
        return new SignedMessageChain.DecodeException(ServerGamePacketListenerImpl.INVALID_COMMAND_SIGNATURE);
    }
    
    private ParseResults<CommandSourceStack> parseCommand(final String command) {
        final CommandDispatcher<CommandSourceStack> dispatcher = super.server.getCommands().getDispatcher();
        return dispatcher.parse(command, this.player.createCommandSourceStack());
    }
    
    private void tryHandleChat(final String message, final boolean bypassHiddenChat, final Runnable handler, final boolean sync) {
        if (isChatMessageIllegal(message)) {
            this.disconnectAsync(Component.translatable("multiplayer.disconnect.illegal_characters"), PlayerKickEvent.Cause.ILLEGAL_CHARACTERS);
        }
        else if (this.player.isRemoved() || (!bypassHiddenChat && this.player.getChatVisibility() == ChatVisiblity.HIDDEN)) {
            this.send(new ClientboundSystemChatPacket(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED), false));
        }
        else {
            this.player.resetLastActionTime();
            if (sync) {
                super.server.execute(handler);
            }
            else {
                handler.run();
            }
        }
    }
    
    private Optional<LastSeenMessages> unpackAndApplyLastSeen(final LastSeenMessages.Update update) {
        synchronized (this.lastSeenMessages) {
            Optional var10000;
            try {
                final LastSeenMessages lastSeenMessages = this.lastSeenMessages.applyUpdate(update);
                var10000 = Optional.of(lastSeenMessages);
            }
            catch (final LastSeenMessagesValidator.ValidationException var10001) {
                ServerGamePacketListenerImpl.LOGGER.error("Failed to validate message acknowledgements from {}: {}", this.player.getPlainTextName(), var10001.getMessage());
                this.disconnectAsync(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED);
                return Optional.empty();
            }
            return var10000;
        }
    }
    
    public static boolean isChatMessageIllegal(final String message) {
        for (int i = 0; i < message.length(); ++i) {
            if (!StringUtil.isAllowedChatCharacter(message.charAt(i))) {
                return true;
            }
        }
        return false;
    }
    
    public void chat(final String msg, final PlayerChatMessage original, final boolean async) {
        if (msg.isEmpty() || this.player.getChatVisibility() == ChatVisiblity.HIDDEN) {
            return;
        }
        if (this.player.getChatVisibility() != ChatVisiblity.SYSTEM) {
            if (!async && !Bukkit.isPrimaryThread()) {
                AsyncCatcher.catchOp("Asynchronous player chat is not allowed here");
            }
            new ChatProcessor(super.server, this.player, original, async).process();
        }
    }
    
    @Deprecated
    public void handleCommand(String command) {
        if (command.startsWith("/")) {
            command = command.substring(1);
        }
        this.performUnsignedChatCommand(command);
    }
    
    private PlayerChatMessage getSignedMessage(final ServerboundChatPacket packet, final LastSeenMessages lastSeenMessages) throws SignedMessageChain.DecodeException {
        final SignedMessageBody signedMessageBody = new SignedMessageBody(packet.message(), packet.timeStamp(), packet.salt(), lastSeenMessages);
        return this.signedMessageDecoder.unpack(packet.signature(), signedMessageBody);
    }
    
    private void broadcastChatMessage(final PlayerChatMessage message) {
        final String rawMessage = message.signedContent();
        if (rawMessage.isEmpty()) {
            ServerGamePacketListenerImpl.LOGGER.warn("{} tried to send an empty message", this.player.getScoreboardName());
        }
        else if (this.getCraftPlayer().isConversing()) {
            final String conversationInput = rawMessage;
            super.server.processQueue.add(() -> this.getCraftPlayer().acceptConversationInput(conversationInput));
        }
        else if (this.player.getChatVisibility() == ChatVisiblity.SYSTEM) {
            this.send(new ClientboundSystemChatPacket(Component.translatable("chat.cannotSend").withStyle(ChatFormatting.RED), false));
        }
        else {
            this.chat(rawMessage, message, true);
        }
        this.detectRateSpam(rawMessage);
    }
    
    private void detectRateSpam(final String message) {
        if (SpigotConfig.enableSpamExclusions) {
            for (final String exclude : SpigotConfig.spamExclusions) {
                if (exclude != null && message.startsWith(exclude)) {
                    return;
                }
            }
        }
        if (!this.chatSpamThrottler.isIncrementAndUnderThreshold() && !super.server.getPlayerList().isOp(this.player.nameAndId()) && !super.server.isSingleplayerOwner(this.player.nameAndId())) {
            this.disconnectAsync(Component.translatable("disconnect.spam"), PlayerKickEvent.Cause.SPAM);
        }
    }
    
    @Override
    public void handleChatAck(final ServerboundChatAckPacket packet) {
        synchronized (this.lastSeenMessages) {
            try {
                this.lastSeenMessages.applyOffset(packet.offset());
            }
            catch (final LastSeenMessagesValidator.ValidationException var5) {
                ServerGamePacketListenerImpl.LOGGER.error("Failed to validate message acknowledgement offset from {}: {}", this.player.getPlainTextName(), var5.getMessage());
                this.disconnectAsync(ServerGamePacketListenerImpl.CHAT_VALIDATION_FAILED, PlayerKickEvent.Cause.CHAT_VALIDATION_FAILED);
            }
        }
    }
    
    @Override
    public void handleAnimate(final ServerboundSwingPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        this.player.resetLastActionTime();
        final float f1 = this.player.getXRot();
        final float f2 = this.player.getYRot();
        final double d0 = this.player.getX();
        final double d2 = this.player.getY() + this.player.getEyeHeight();
        final double d3 = this.player.getZ();
        final Location origin = new Location(this.player.level().getWorld(), d0, d2, d3, f2, f1);
        final double d4 = Math.max(this.player.blockInteractionRange(), this.player.entityInteractionRange());
        final RayTraceResult result = this.player.level().getWorld().rayTrace(origin, origin.getDirection(), d4, FluidCollisionMode.NEVER, false, 0.0, entity -> {
            final Entity handle = ((CraftEntity)entity).getHandle();
            return entity != this.player.getBukkitEntity() && this.player.getBukkitEntity().canSee(entity) && !handle.isSpectator() && handle.isPickable() && !handle.isPassengerOfSameVehicle(this.player);
        });
        if (result == null) {
            CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND, InteractSource.SWING_ANIMATION);
        }
        else {
            final GameType gameType = this.player.gameMode.getGameModeForPlayer();
            if (gameType == GameType.ADVENTURE && result.getHitBlock() != null) {
                CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, ((CraftBlock)result.getHitBlock()).getPosition(), CraftBlock.blockFaceToNotch(result.getHitBlockFace()), this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND, InteractSource.SWING_ANIMATION);
            }
            else if (gameType != GameType.CREATIVE && result.getHitEntity() != null && origin.toVector().distanceSquared(result.getHitPosition()) > this.player.entityInteractionRange() * this.player.entityInteractionRange()) {
                CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_AIR, this.player.getInventory().getSelectedItem(), InteractionHand.MAIN_HAND, InteractSource.SWING_ANIMATION);
            }
        }
        final PlayerArmSwingEvent event = new PlayerArmSwingEvent(this.getCraftPlayer(), CraftEquipmentSlot.getHand(packet.getHand()));
        super.cserver.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }
        this.player.swing(packet.getHand());
    }
    
    @Override
    public void handlePlayerCommand(final ServerboundPlayerCommandPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.hasClientLoaded()) {
            if (this.player.isRemoved()) {
                return;
            }
            switch (packet.getAction()) {
                case START_SPRINTING:
                case STOP_SPRINTING: {
                    final PlayerToggleSprintEvent event = new PlayerToggleSprintEvent(this.getCraftPlayer(), packet.getAction() == ServerboundPlayerCommandPacket.Action.START_SPRINTING);
                    super.cserver.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    break;
                }
            }
            this.player.resetLastActionTime();
            switch (packet.getAction()) {
                case START_SPRINTING: {
                    this.player.setSprinting(true);
                    break;
                }
                case STOP_SPRINTING: {
                    this.player.setSprinting(false);
                    break;
                }
                case STOP_SLEEPING: {
                    if (this.player.isSleeping()) {
                        this.player.stopSleepInBed(false, true);
                        this.awaitingPositionFromClient = this.player.position();
                        break;
                    }
                    break;
                }
                case START_RIDING_JUMP: {
                    final Entity controlledVehicle = this.player.getControlledVehicle();
                    if (controlledVehicle instanceof final PlayerRideableJumping playerRideableJumping) {
                        final int data = packet.getData();
                        if (playerRideableJumping.canJump() && data > 0) {
                            playerRideableJumping.handleStartJump(data);
                        }
                    }
                    break;
                }
                case STOP_RIDING_JUMP: {
                    final Entity controlledVehicle2 = this.player.getControlledVehicle();
                    if (controlledVehicle2 instanceof final PlayerRideableJumping playerRideableJumping) {
                        playerRideableJumping.handleStopJump();
                    }
                    break;
                }
                case OPEN_INVENTORY: {
                    final Entity vehicle = this.player.getVehicle();
                    if (vehicle instanceof final HasCustomInventoryScreen hasCustomInventoryScreen) {
                        hasCustomInventoryScreen.openCustomInventoryScreen(this.player);
                    }
                    break;
                }
                case START_FALL_FLYING: {
                    if (!this.player.tryToStartFallFlying()) {
                        this.player.stopFallFlying();
                        break;
                    }
                    break;
                }
                default: {
                    throw new IllegalArgumentException("Invalid client command!");
                }
            }
        }
    }
    
    public void sendPlayerChatMessage(final PlayerChatMessage chatMessage, final ChatType.Bound boundChatType) {
        if (!this.getCraftPlayer().canSeePlayer(chatMessage.link().sender())) {
            this.sendDisguisedChatMessage(chatMessage.decoratedContent(), boundChatType);
            return;
        }
        synchronized (this.messageSignatureCache) {
            this.send(new ClientboundPlayerChatPacket(this.nextChatIndex++, chatMessage.link().sender(), chatMessage.link().index(), chatMessage.signature(), chatMessage.signedBody().pack(this.messageSignatureCache), chatMessage.unsignedContent(), chatMessage.filterMask(), boundChatType));
            final MessageSignature messageSignature = chatMessage.signature();
            if (messageSignature != null) {
                this.messageSignatureCache.push(chatMessage.signedBody(), chatMessage.signature());
                if (UniverseConfig.disableUnacknowledgedChatKick) {
                    return;
                }
                final int i;
                synchronized (this.lastSeenMessages) {
                    this.lastSeenMessages.addPending(messageSignature);
                    i = this.lastSeenMessages.trackedMessagesCount();
                }
                if (i > 4096) {
                    this.disconnectAsync(Component.translatable("multiplayer.disconnect.too_many_pending_chats"), PlayerKickEvent.Cause.TOO_MANY_PENDING_CHATS);
                }
            }
        }
    }
    
    public void sendDisguisedChatMessage(final Component message, final ChatType.Bound boundChatType) {
        this.send(new ClientboundDisguisedChatPacket(message, boundChatType));
    }
    
    public SocketAddress getRemoteAddress() {
        return super.connection.getRemoteAddress();
    }
    
    public SocketAddress getRawAddress() {
        if (super.connection.channel.remoteAddress() == null) {
            return new InetSocketAddress(InetAddress.getLoopbackAddress(), 0);
        }
        return super.connection.channel.remoteAddress();
    }
    
    public void switchToConfig() {
        this.waitingForSwitchToConfig = true;
        this.removePlayerFromWorld();
        this.send(ClientboundStartConfigurationPacket.INSTANCE);
        super.connection.setupOutboundProtocol(ConfigurationProtocols.CLIENTBOUND);
    }
    
    @Override
    public void handlePingRequest(final ServerboundPingRequestPacket packet) {
        super.connection.send(new ClientboundPongResponsePacket(packet.getTime()));
    }
    
    @Override
    public void handleInteract(final ServerboundInteractPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        if (this.hasClientLoaded()) {
            final ServerLevel serverLevel = this.player.level();
            final Entity target = packet.getTarget(serverLevel);
            if (target == this.player && !this.player.isSpectator()) {
                this.disconnect(Component.literal("Cannot interact with self!"), PlayerKickEvent.Cause.SELF_INTERACTION);
                return;
            }
            this.player.resetLastActionTime();
            this.player.setShiftKeyDown(packet.isUsingSecondaryAction());
            if (target != null) {
                if (!serverLevel.getWorldBorder().isWithinBounds(target.blockPosition())) {
                    return;
                }
                final AABB boundingBox = target.getBoundingBox();
                if (packet.isWithinRange(this.player, boundingBox, GlobalConfiguration.get().misc.clientInteractionLeniencyDistance.or(3.0))) {
                    packet.dispatch(new ServerboundInteractPacket.Handler() {
                        private void performInteraction(final InteractionHand hand, final EntityInteraction entityInteraction, final PlayerInteractEntityEvent event) {
                            final ItemStack itemInHand = ServerGamePacketListenerImpl.this.player.getItemInHand(hand);
                            if (itemInHand.isItemEnabled(serverLevel.enabledFeatures())) {
                                final ItemStack itemStack = itemInHand.copy();
                                final Item itemType = itemInHand.getItem();
                                final boolean triggerLeashUpdate = itemStack.is(Items.LEAD) && target instanceof Leashable;
                                ServerGamePacketListenerImpl.this.cserver.getPluginManager().callEvent(event);
                                final boolean resendData = event.isCancelled() || !ServerGamePacketListenerImpl.this.player.getItemInHand(hand).is(itemType);
                                if (itemType == Items.WATER_BUCKET && target instanceof Bucketable && target instanceof LivingEntity && resendData) {
                                    target.resendPossiblyDesyncedEntityData(ServerGamePacketListenerImpl.this.player);
                                }
                                if (resendData) {
                                    if (MCUtil.clientPredictsInteraction(ServerGamePacketListenerImpl.this.player, target, itemInHand)) {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote();
                                    }
                                    else {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.forceHeldSlot(hand);
                                    }
                                }
                                if (triggerLeashUpdate && resendData) {
                                    ServerGamePacketListenerImpl.this.send(new ClientboundSetEntityLinkPacket(target, ((Leashable)target).getLeashHolder()));
                                }
                                if (resendData) {
                                    target.refreshEntityData(ServerGamePacketListenerImpl.this.player);
                                    if (target instanceof Allay || target instanceof AbstractHorse) {
                                        ServerGamePacketListenerImpl.this.send(new ClientboundSetEquipmentPacket(target.getId(), (List<Pair<EquipmentSlot, ItemStack>>)Arrays.stream(EquipmentSlot.values()).map(slot -> {
                                            final Object val$target = target;
                                            return Pair.of(slot, ((LivingEntity)target).getItemBySlot(slot).copy());
                                        }).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), true));
                                        ServerGamePacketListenerImpl.this.player.containerMenu.sendAllDataToRemote();
                                    }
                                    else {
                                        ServerGamePacketListenerImpl.this.player.containerMenu.forceHeldSlot(hand);
                                    }
                                }
                                if (event.isCancelled()) {
                                    return;
                                }
                                final InteractionResult result = entityInteraction.run(ServerGamePacketListenerImpl.this.player, target, hand);
                                if (result instanceof final InteractionResult.Success success) {
                                    final ItemStack itemStack2 = success.wasItemInteraction() ? itemStack : ItemStack.EMPTY;
                                    CriteriaTriggers.PLAYER_INTERACTED_WITH_ENTITY.trigger(ServerGamePacketListenerImpl.this.player, itemStack2, target);
                                    if (success.swingSource() == InteractionResult.SwingSource.SERVER) {
                                        ServerGamePacketListenerImpl.this.player.swing(hand, true);
                                    }
                                }
                            }
                        }
                        
                        @Override
                        public void onInteraction(final InteractionHand hand) {
                            this.performInteraction(hand, net.minecraft.world.entity.player.Player::interactOn, new PlayerInteractEntityEvent(ServerGamePacketListenerImpl.this.getCraftPlayer(), target.getBukkitEntity(), CraftEquipmentSlot.getHand(hand)));
                        }
                        
                        @Override
                        public void onInteraction(final InteractionHand hand, final Vec3 interactionLocation) {
                            this.performInteraction(hand, (player, entity, interactionHand) -> entity.interactAt(player, interactionLocation, interactionHand), new PlayerInteractAtEntityEvent(ServerGamePacketListenerImpl.this.getCraftPlayer(), target.getBukkitEntity(), CraftVector.toBukkit(interactionLocation), CraftEquipmentSlot.getHand(hand)));
                        }
                        
                        @Override
                        public void onAttack() {
                            Label_0164: {
                                if (!(target instanceof ItemEntity) && !(target instanceof ExperienceOrb) && (target != ServerGamePacketListenerImpl.this.player || ServerGamePacketListenerImpl.this.player.isSpectator())) {
                                    if (target instanceof final AbstractArrow abstractArrow) {
                                        if (!abstractArrow.isAttackable()) {
                                            break Label_0164;
                                        }
                                    }
                                    final ItemStack itemInHand = ServerGamePacketListenerImpl.this.player.getItemInHand(InteractionHand.MAIN_HAND);
                                    if (itemInHand.isItemEnabled(serverLevel.enabledFeatures()) && !ServerGamePacketListenerImpl.this.player.cannotAttackWithItem(itemInHand, 5)) {
                                        final PiercingWeapon piercingWeapon = itemInHand.get((DataComponentType<? extends PiercingWeapon>)DataComponents.PIERCING_WEAPON);
                                        if (piercingWeapon != null) {
                                            piercingWeapon.attack(ServerGamePacketListenerImpl.this.player, EquipmentSlot.MAINHAND);
                                        }
                                        else {
                                            ServerGamePacketListenerImpl.this.player.attack(target);
                                        }
                                    }
                                    return;
                                }
                            }
                            ServerGamePacketListenerImpl.this.disconnect(Component.translatable("multiplayer.disconnect.invalid_entity_attacked"), PlayerKickEvent.Cause.INVALID_ENTITY_ATTACKED);
                            ServerGamePacketListenerImpl.LOGGER.warn("Player {} tried to attack an invalid entity", ServerGamePacketListenerImpl.this.player.getPlainTextName());
                        }
                    });
                }
            }
            else {
                packet.dispatch(new ServerboundInteractPacket.Handler() {
                    @Override
                    public void onInteraction(final InteractionHand hand) {
                        CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, hand, null);
                    }
                    
                    @Override
                    public void onInteraction(final InteractionHand hand, final Vec3 pos) {
                        CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, hand, pos);
                    }
                    
                    @Override
                    public void onAttack() {
                        CraftEventFactory.callPlayerUseUnknownEntityEvent(ServerGamePacketListenerImpl.this.player, packet, InteractionHand.MAIN_HAND, null);
                    }
                });
            }
            if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                this.player.detectEquipmentUpdates();
            }
        }
    }
    
    @Override
    public void handleClientCommand(final ServerboundClientCommandPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.player.resetLastActionTime();
        final ServerboundClientCommandPacket.Action action = packet.getAction();
        switch (action) {
            case PERFORM_RESPAWN: {
                if (this.player.wonGame) {
                    this.player.wonGame = false;
                    this.player = super.server.getPlayerList().respawn(this.player, true, Entity.RemovalReason.CHANGED_DIMENSION, PlayerRespawnEvent.RespawnReason.END_PORTAL);
                    this.resetPosition();
                    this.restartClientLoadTimerAfterRespawn();
                    CriteriaTriggers.CHANGED_DIMENSION.trigger(this.player, Level.END, Level.OVERWORLD);
                    break;
                }
                if (this.player.getHealth() > 0.0f) {
                    return;
                }
                this.player = super.server.getPlayerList().respawn(this.player, false, Entity.RemovalReason.KILLED, PlayerRespawnEvent.RespawnReason.DEATH);
                this.resetPosition();
                this.restartClientLoadTimerAfterRespawn();
                if (super.server.isHardcore()) {
                    this.player.setGameMode(GameType.SPECTATOR, PlayerGameModeChangeEvent.Cause.HARDCORE_DEATH, null);
                    this.player.level().getGameRules().set(GameRules.SPECTATORS_GENERATE_CHUNKS, false, this.player.level());
                    break;
                }
                break;
            }
            case REQUEST_STATS: {
                this.player.getStats().sendStats(this.player);
                break;
            }
        }
    }
    
    @Override
    public void handleContainerClose(final ServerboundContainerClosePacket packet) {
        this.handleContainerClose(packet, InventoryCloseEvent.Reason.PLAYER);
    }
    
    public void handleContainerClose(final ServerboundContainerClosePacket packet, final InventoryCloseEvent.Reason reason) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        CraftEventFactory.handleInventoryCloseEvent(this.player, reason);
        this.player.doCloseContainer();
    }
    
    @Override
    public void handleContainerClick(final ServerboundContainerClickPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        this.player.resetLastActionTime();
        if (this.player.containerMenu.containerId == packet.containerId() && this.player.containerMenu.stillValid(this.player)) {
            final boolean cancelled = this.player.isSpectator();
            if (!this.player.containerMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            }
            else {
                final int slotNum = packet.slotNum();
                if (!this.player.containerMenu.isValidSlotIndex(slotNum)) {
                    ServerGamePacketListenerImpl.LOGGER.debug("Player {} clicked invalid slot index: {}, available slots: {}", this.player.getPlainTextName(), slotNum, this.player.containerMenu.slots.size());
                }
                else {
                    final boolean flag = packet.stateId() != this.player.containerMenu.getStateId();
                    this.player.containerMenu.suppressRemoteUpdates();
                    if (slotNum < -1 && slotNum != -999) {
                        return;
                    }
                    final InventoryView inventory = this.player.containerMenu.getBukkitView();
                    final InventoryType.SlotType type = inventory.getSlotType(slotNum);
                    ClickType click = ClickType.UNKNOWN;
                    InventoryAction action = InventoryAction.UNKNOWN;
                    switch (packet.clickType()) {
                        case PICKUP: {
                            if (packet.buttonNum() == 0) {
                                click = ClickType.LEFT;
                            }
                            else if (packet.buttonNum() == 1) {
                                click = ClickType.RIGHT;
                            }
                            if (packet.buttonNum() != 0 && packet.buttonNum() != 1) {
                                break;
                            }
                            action = InventoryAction.NOTHING;
                            if (slotNum == -999) {
                                if (!this.player.containerMenu.getCarried().isEmpty()) {
                                    action = ((packet.buttonNum() == 0) ? InventoryAction.DROP_ALL_CURSOR : InventoryAction.DROP_ONE_CURSOR);
                                    break;
                                }
                                break;
                            }
                            else {
                                if (slotNum < 0) {
                                    action = InventoryAction.NOTHING;
                                    break;
                                }
                                final Slot slot = this.player.containerMenu.getSlot(slotNum);
                                if (slot != null) {
                                    final ItemStack clickedItem = slot.getItem();
                                    final ItemStack cursor = this.player.containerMenu.getCarried();
                                    if (clickedItem.isEmpty()) {
                                        if (!cursor.isEmpty()) {
                                            if (cursor.getItem() instanceof BundleItem && cursor.has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() != 0) {
                                                action = (cursor.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS).isEmpty() ? InventoryAction.NOTHING : InventoryAction.PLACE_FROM_BUNDLE);
                                            }
                                            else {
                                                action = ((packet.buttonNum() == 0) ? InventoryAction.PLACE_ALL : InventoryAction.PLACE_ONE);
                                            }
                                        }
                                    }
                                    else if (slot.mayPickup(this.player)) {
                                        if (cursor.isEmpty()) {
                                            if (slot.getItem().getItem() instanceof BundleItem && slot.getItem().has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() != 0) {
                                                action = (slot.getItem().get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS).isEmpty() ? InventoryAction.NOTHING : InventoryAction.PICKUP_FROM_BUNDLE);
                                            }
                                            else {
                                                action = ((packet.buttonNum() == 0) ? InventoryAction.PICKUP_ALL : InventoryAction.PICKUP_HALF);
                                            }
                                        }
                                        else if (slot.mayPlace(cursor)) {
                                            if (ItemStack.isSameItemSameComponents(clickedItem, cursor)) {
                                                int toPlace = (packet.buttonNum() == 0) ? cursor.getCount() : 1;
                                                toPlace = Math.min(toPlace, clickedItem.getMaxStackSize() - clickedItem.getCount());
                                                toPlace = Math.min(toPlace, slot.container.getMaxStackSize() - clickedItem.getCount());
                                                if (toPlace == 1) {
                                                    action = InventoryAction.PLACE_ONE;
                                                }
                                                else if (toPlace == cursor.getCount()) {
                                                    action = InventoryAction.PLACE_ALL;
                                                }
                                                else if (toPlace < 0) {
                                                    action = ((toPlace != -1) ? InventoryAction.PICKUP_SOME : InventoryAction.PICKUP_ONE);
                                                }
                                                else if (toPlace != 0) {
                                                    action = InventoryAction.PLACE_SOME;
                                                }
                                            }
                                            else if (cursor.getCount() <= slot.getMaxStackSize()) {
                                                if (cursor.getItem() instanceof BundleItem && cursor.has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() == 0) {
                                                    final int toPickup = cursor.get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS).getMaxAmountToAdd(slot.getItem());
                                                    if (toPickup >= slot.getItem().getCount()) {
                                                        action = InventoryAction.PICKUP_ALL_INTO_BUNDLE;
                                                    }
                                                    else if (toPickup == 0) {
                                                        action = InventoryAction.NOTHING;
                                                    }
                                                    else {
                                                        action = InventoryAction.PICKUP_SOME_INTO_BUNDLE;
                                                    }
                                                }
                                                else if (slot.getItem().getItem() instanceof BundleItem && slot.getItem().has(DataComponents.BUNDLE_CONTENTS) && packet.buttonNum() == 0) {
                                                    final int toPickup = slot.getItem().get((DataComponentType<? extends BundleContents>)DataComponents.BUNDLE_CONTENTS).getMaxAmountToAdd(cursor);
                                                    if (toPickup >= cursor.getCount()) {
                                                        action = InventoryAction.PLACE_ALL_INTO_BUNDLE;
                                                    }
                                                    else if (toPickup == 0) {
                                                        action = InventoryAction.NOTHING;
                                                    }
                                                    else {
                                                        action = InventoryAction.PLACE_SOME_INTO_BUNDLE;
                                                    }
                                                }
                                                else {
                                                    action = InventoryAction.SWAP_WITH_CURSOR;
                                                }
                                            }
                                        }
                                        else if (ItemStack.isSameItemSameComponents(cursor, clickedItem) && clickedItem.getCount() >= 0 && clickedItem.getCount() + cursor.getCount() <= cursor.getMaxStackSize()) {
                                            action = InventoryAction.PICKUP_ALL;
                                        }
                                    }
                                }
                                break;
                            }
                            break;
                        }
                        case QUICK_MOVE: {
                            if (packet.buttonNum() == 0) {
                                click = ClickType.SHIFT_LEFT;
                            }
                            else if (packet.buttonNum() == 1) {
                                click = ClickType.SHIFT_RIGHT;
                            }
                            if (packet.buttonNum() != 0 && packet.buttonNum() != 1) {
                                break;
                            }
                            if (slotNum < 0) {
                                action = InventoryAction.NOTHING;
                                break;
                            }
                            final Slot slot = this.player.containerMenu.getSlot(slotNum);
                            if (slot != null && slot.mayPickup(this.player) && slot.hasItem()) {
                                action = InventoryAction.MOVE_TO_OTHER_INVENTORY;
                            }
                            else {
                                action = InventoryAction.NOTHING;
                            }
                            break;
                        }
                        case SWAP: {
                            if ((packet.buttonNum() < 0 || packet.buttonNum() >= 9) && packet.buttonNum() != 40) {
                                break;
                            }
                            if (slotNum < 0) {
                                action = InventoryAction.NOTHING;
                                break;
                            }
                            click = ((packet.buttonNum() == 40) ? ClickType.SWAP_OFFHAND : ClickType.NUMBER_KEY);
                            final Slot clickedSlot = this.player.containerMenu.getSlot(slotNum);
                            if (clickedSlot.mayPickup(this.player)) {
                                final ItemStack hotbar = this.player.getInventory().getItem(packet.buttonNum());
                                if ((!hotbar.isEmpty() && clickedSlot.mayPlace(hotbar)) || (hotbar.isEmpty() && clickedSlot.hasItem())) {
                                    action = InventoryAction.HOTBAR_SWAP;
                                }
                                else {
                                    action = InventoryAction.NOTHING;
                                }
                            }
                            else {
                                action = InventoryAction.NOTHING;
                            }
                            break;
                        }
                        case CLONE: {
                            if (packet.buttonNum() != 2) {
                                click = ClickType.UNKNOWN;
                                action = InventoryAction.UNKNOWN;
                                break;
                            }
                            click = ClickType.MIDDLE;
                            if (slotNum < 0) {
                                action = InventoryAction.NOTHING;
                                break;
                            }
                            final Slot slot = this.player.containerMenu.getSlot(slotNum);
                            if (slot != null && slot.hasItem() && this.player.getAbilities().instabuild && this.player.containerMenu.getCarried().isEmpty()) {
                                action = InventoryAction.CLONE_STACK;
                            }
                            else {
                                action = InventoryAction.NOTHING;
                            }
                            break;
                        }
                        case THROW: {
                            if (slotNum < 0) {
                                click = ClickType.LEFT;
                                if (packet.buttonNum() == 1) {
                                    click = ClickType.RIGHT;
                                }
                                action = InventoryAction.NOTHING;
                                break;
                            }
                            if (packet.buttonNum() == 0) {
                                click = ClickType.DROP;
                                final Slot slot = this.player.containerMenu.getSlot(slotNum);
                                if (slot != null && slot.hasItem() && slot.mayPickup(this.player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Items.AIR) {
                                    action = InventoryAction.DROP_ONE_SLOT;
                                }
                                else {
                                    action = InventoryAction.NOTHING;
                                }
                                break;
                            }
                            if (packet.buttonNum() == 1) {
                                click = ClickType.CONTROL_DROP;
                                final Slot slot = this.player.containerMenu.getSlot(slotNum);
                                if (slot != null && slot.hasItem() && slot.mayPickup(this.player) && !slot.getItem().isEmpty() && slot.getItem().getItem() != Items.AIR) {
                                    action = InventoryAction.DROP_ALL_SLOT;
                                }
                                else {
                                    action = InventoryAction.NOTHING;
                                }
                                break;
                            }
                            break;
                        }
                        case QUICK_CRAFT: {
                            final AbstractContainerMenu containerMenu = this.player.containerMenu;
                            final int currentStatus = this.player.containerMenu.quickcraftStatus;
                            final int newStatus = AbstractContainerMenu.getQuickcraftHeader(packet.buttonNum());
                            if (currentStatus == 1) {
                                if (newStatus == 2 || currentStatus == newStatus) {
                                    if (!containerMenu.getCarried().isEmpty()) {
                                        if (newStatus != 0) {
                                            if (newStatus != 1) {
                                                if (newStatus == 2 && !this.player.containerMenu.quickcraftSlots.isEmpty() && this.player.containerMenu.quickcraftSlots.size() == 1) {
                                                    final int index = containerMenu.quickcraftSlots.iterator().next().index;
                                                    containerMenu.resetQuickCraft();
                                                    this.handleContainerClick(new ServerboundContainerClickPacket(packet.containerId(), packet.stateId(), (short)index, (byte)containerMenu.quickcraftType, net.minecraft.world.inventory.ClickType.PICKUP, packet.changedSlots(), packet.carriedItem()));
                                                    return;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            this.player.containerMenu.clicked(slotNum, packet.buttonNum(), packet.clickType(), this.player);
                            break;
                        }
                        case PICKUP_ALL: {
                            click = ClickType.DOUBLE_CLICK;
                            action = InventoryAction.NOTHING;
                            if (slotNum >= 0 && !this.player.containerMenu.getCarried().isEmpty()) {
                                final ItemStack cursor2 = this.player.containerMenu.getCarried();
                                action = InventoryAction.NOTHING;
                                if (inventory.getTopInventory().contains(CraftItemType.minecraftToBukkit(cursor2.getItem())) || inventory.getBottomInventory().contains(CraftItemType.minecraftToBukkit(cursor2.getItem()))) {
                                    action = InventoryAction.COLLECT_TO_CURSOR;
                                }
                                break;
                            }
                            break;
                        }
                    }
                    if (packet.clickType() != net.minecraft.world.inventory.ClickType.QUICK_CRAFT) {
                        if (this.player.containerMenu.quickcraftStatus != 0) {
                            action = InventoryAction.NOTHING;
                        }
                        InventoryClickEvent event;
                        if (click == ClickType.NUMBER_KEY) {
                            event = new InventoryClickEvent(inventory, type, slotNum, click, action, packet.buttonNum());
                        }
                        else {
                            event = new InventoryClickEvent(inventory, type, slotNum, click, action);
                        }
                        final org.bukkit.inventory.Inventory top = inventory.getTopInventory();
                        if (slotNum == 0 && top instanceof CraftingInventory) {
                            final CraftingInventory craftingInv = (CraftingInventory)top;
                            final Recipe recipe = craftingInv.getRecipe();
                            if (recipe != null) {
                                if (click == ClickType.NUMBER_KEY) {
                                    event = new CraftItemEvent(recipe, inventory, type, slotNum, click, action, packet.buttonNum());
                                }
                                else {
                                    event = new CraftItemEvent(recipe, inventory, type, slotNum, click, action);
                                }
                            }
                        }
                        if (slotNum == 3 && top instanceof SmithingInventory) {
                            final SmithingInventory smithingInv = (SmithingInventory)top;
                            final org.bukkit.inventory.ItemStack result = smithingInv.getResult();
                            if (result != null) {
                                if (click == ClickType.NUMBER_KEY) {
                                    event = new SmithItemEvent(inventory, type, slotNum, click, action, packet.buttonNum());
                                }
                                else {
                                    event = new SmithItemEvent(inventory, type, slotNum, click, action);
                                }
                            }
                        }
                        if (slotNum == 2 && top instanceof CartographyInventory) {
                            final CartographyInventory cartographyInventory = (CartographyInventory)top;
                            final org.bukkit.inventory.ItemStack result = cartographyInventory.getResult();
                            if (result != null && !result.isEmpty()) {
                                if (click == ClickType.NUMBER_KEY) {
                                    event = new CartographyItemEvent(inventory, type, slotNum, click, action, packet.buttonNum());
                                }
                                else {
                                    event = new CartographyItemEvent(inventory, type, slotNum, click, action);
                                }
                            }
                        }
                        event.setCancelled(cancelled);
                        final AbstractContainerMenu oldContainer = this.player.containerMenu;
                        super.cserver.getPluginManager().callEvent(event);
                        if (this.player.containerMenu != oldContainer) {
                            this.player.containerMenu.resumeRemoteUpdates();
                            this.player.containerMenu.broadcastFullState();
                            return;
                        }
                        if (event.getResult() != Event.Result.DENY) {
                            this.player.containerMenu.clicked(slotNum, packet.buttonNum(), packet.clickType(), this.player);
                        }
                        if (event instanceof CraftItemEvent || event instanceof SmithItemEvent) {
                            this.player.containerMenu.sendAllDataToRemote();
                        }
                    }
                    for (final Int2ObjectMap.Entry<HashedStack> entry : Int2ObjectMaps.fastIterable(packet.changedSlots())) {
                        this.player.containerMenu.setRemoteSlotUnsafe(entry.getIntKey(), entry.getValue());
                    }
                    this.player.containerMenu.setRemoteCarried(packet.carriedItem());
                    this.player.containerMenu.resumeRemoteUpdates();
                    if (flag) {
                        this.player.containerMenu.broadcastFullState();
                    }
                    else {
                        this.player.containerMenu.broadcastChanges();
                    }
                    if (packet.buttonNum() == 40 && this.player.containerMenu != this.player.inventoryMenu) {
                        this.player.containerSynchronizer.sendOffHandSlotChange();
                    }
                    if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                        this.player.detectEquipmentUpdates();
                    }
                }
            }
        }
    }
    
    @Override
    public void handlePlaceRecipe(final ServerboundPlaceRecipePacket packet) {
        if (!Bukkit.isPrimaryThread() && !this.recipeSpamPackets.isIncrementAndUnderThreshold()) {
            this.disconnectAsync(Component.translatable("disconnect.spam"), PlayerKickEvent.Cause.SPAM);
            return;
        }
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.player.resetLastActionTime();
        if (!this.player.isSpectator() && this.player.containerMenu.containerId == packet.containerId()) {
            if (!this.player.containerMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            }
            else {
                final RecipeManager.ServerDisplayInfo recipeFromDisplay = super.server.getRecipeManager().getRecipeFromDisplay(packet.recipe());
                if (recipeFromDisplay != null) {
                    RecipeHolder<?> recipeHolder = recipeFromDisplay.parent();
                    if (this.player.getRecipeBook().contains(recipeHolder.id())) {
                        final AbstractContainerMenu containerMenu = this.player.containerMenu;
                        if (containerMenu instanceof final RecipeBookMenu recipeBookMenu) {
                            if (((net.minecraft.world.item.crafting.Recipe)recipeHolder.value()).placementInfo().isImpossibleToPlace()) {
                                ServerGamePacketListenerImpl.LOGGER.debug("Player {} tried to place impossible recipe {}", this.player, recipeHolder.id().identifier());
                                return;
                            }
                            NamespacedKey recipeName = CraftNamespacedKey.fromMinecraft(recipeHolder.id().identifier());
                            boolean makeAll = packet.useMaxItems();
                            final PlayerRecipeBookClickEvent paperEvent = new PlayerRecipeBookClickEvent(this.player.getBukkitEntity(), recipeName, makeAll);
                            if (!paperEvent.callEvent()) {
                                return;
                            }
                            recipeName = paperEvent.getRecipe();
                            makeAll = paperEvent.isMakeAll();
                            if (org.bukkit.event.player.PlayerRecipeBookClickEvent.getHandlerList().getRegisteredListeners().length > 0) {
                                final Recipe recipe = super.cserver.getRecipe(recipeName);
                                if (recipe == null) {
                                    return;
                                }
                                final org.bukkit.event.player.PlayerRecipeBookClickEvent event = CraftEventFactory.callRecipeBookClickEvent(this.player, recipe, makeAll);
                                recipeName = ((Keyed)event.getRecipe()).getKey();
                                makeAll = event.isShiftClick();
                            }
                            if (!(this.player.containerMenu instanceof RecipeBookMenu)) {
                                return;
                            }
                            recipeHolder = super.server.getRecipeManager().byKey(ResourceKey.create((ResourceKey<? extends Registry<net.minecraft.world.item.crafting.Recipe<?>>>)Registries.RECIPE, CraftNamespacedKey.toMinecraft(recipeName))).orElse(null);
                            if (recipeHolder == null) {
                                return;
                            }
                            final RecipeBookMenu.PostPlaceAction postPlaceAction = recipeBookMenu.handlePlacement(makeAll, this.player.isCreative(), recipeHolder, this.player.level(), this.player.getInventory());
                            if (postPlaceAction == RecipeBookMenu.PostPlaceAction.PLACE_GHOST_RECIPE) {
                                this.send(new ClientboundPlaceGhostRecipePacket(this.player.containerMenu.containerId, recipeFromDisplay.display().display()));
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Override
    public void handleContainerButtonClick(final ServerboundContainerButtonClickPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.isImmobile()) {
            return;
        }
        this.player.resetLastActionTime();
        if (this.player.containerMenu.containerId == packet.containerId() && !this.player.isSpectator()) {
            if (!this.player.containerMenu.stillValid(this.player)) {
                ServerGamePacketListenerImpl.LOGGER.debug("Player {} interacted with invalid menu {}", this.player, this.player.containerMenu);
            }
            else {
                final boolean flag = this.player.containerMenu.clickMenuButton(this.player, packet.buttonId());
                if (flag) {
                    this.player.containerMenu.broadcastChanges();
                }
                if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                    this.player.detectEquipmentUpdates();
                }
            }
        }
    }
    
    @Override
    public void handleSetCreativeModeSlot(final ServerboundSetCreativeModeSlotPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.hasInfiniteMaterials()) {
            final boolean flag = packet.slotNum() < 0;
            ItemStack itemStack = packet.itemStack();
            if (!itemStack.isItemEnabled(this.player.level().enabledFeatures())) {
                return;
            }
            final boolean flag2 = packet.slotNum() >= 1 && packet.slotNum() <= 45;
            boolean flag3 = itemStack.isEmpty() || itemStack.getCount() <= itemStack.getMaxStackSize();
            if (flag || (flag2 && !ItemStack.matches(this.player.inventoryMenu.getSlot(packet.slotNum()).getItem(), packet.itemStack()))) {
                final InventoryView inventory = this.player.inventoryMenu.getBukkitView();
                final org.bukkit.inventory.ItemStack item = CraftItemStack.asBukkitCopy(packet.itemStack());
                InventoryType.SlotType type = InventoryType.SlotType.QUICKBAR;
                if (flag) {
                    type = InventoryType.SlotType.OUTSIDE;
                }
                else if (packet.slotNum() < 36) {
                    if (packet.slotNum() >= 5 && packet.slotNum() < 9) {
                        type = InventoryType.SlotType.ARMOR;
                    }
                    else {
                        type = InventoryType.SlotType.CONTAINER;
                    }
                }
                final InventoryCreativeEvent event = new InventoryCreativeEvent(inventory, type, flag ? -999 : packet.slotNum(), item);
                super.cserver.getPluginManager().callEvent(event);
                itemStack = CraftItemStack.asNMSCopy(event.getCursor());
                switch (event.getResult()) {
                    case ALLOW: {
                        flag3 = true;
                    }
                    case DENY: {
                        if (packet.slotNum() >= 0) {
                            this.player.connection.send(new ClientboundContainerSetSlotPacket(this.player.inventoryMenu.containerId, this.player.inventoryMenu.incrementStateId(), packet.slotNum(), this.player.inventoryMenu.getSlot(packet.slotNum()).getItem()));
                            this.player.connection.send(new ClientboundSetCursorItemPacket(ItemStack.EMPTY.copy()));
                        }
                        return;
                    }
                }
            }
            if (flag2 && flag3) {
                this.player.inventoryMenu.getSlot(packet.slotNum()).setByPlayer(itemStack);
                this.player.inventoryMenu.setRemoteSlot(packet.slotNum(), itemStack);
                this.player.inventoryMenu.broadcastChanges();
                if (GlobalConfiguration.get().unsupportedSettings.updateEquipmentOnPlayerActions) {
                    this.player.detectEquipmentUpdates();
                }
            }
            else if (flag && flag3) {
                if (this.dropSpamThrottler.isUnderThreshold()) {
                    this.dropSpamThrottler.increment();
                    this.player.drop(itemStack, true);
                }
                else {
                    ServerGamePacketListenerImpl.LOGGER.warn("Player {} was dropping items too fast in creative mode, ignoring.", this.player.getPlainTextName());
                }
            }
        }
    }
    
    @Override
    public void handleSignUpdate(final ServerboundSignUpdatePacket packet) {
        final String[] lines = packet.getLines();
        for (int i = 0; i < lines.length; ++i) {
            if (ServerGamePacketListenerImpl.MAX_SIGN_LINE_LENGTH > 0 && lines[i].length() > ServerGamePacketListenerImpl.MAX_SIGN_LINE_LENGTH) {
                final int offset = lines[i].codePoints().limit(ServerGamePacketListenerImpl.MAX_SIGN_LINE_LENGTH).map(Character::charCount).sum();
                if (offset < lines[i].length()) {
                    lines[i] = lines[i].substring(0, offset);
                }
            }
        }
        final List<String> list = Stream.of(lines).map((Function<? super String, ?>)ChatFormatting::stripFormatting).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
        this.filterTextPacket(list).thenAcceptAsync(texts -> this.updateSignText(packet, texts), (Executor)super.server);
    }
    
    private void updateSignText(final ServerboundSignUpdatePacket packet, final List<FilteredText> filteredText) {
        if (this.player.isImmobile()) {
            return;
        }
        this.player.resetLastActionTime();
        final ServerLevel serverLevel = this.player.level();
        final BlockPos pos = packet.getPos();
        if (serverLevel.hasChunkAt(pos)) {
            if (!new UncheckedSignChangeEvent(this.player.getBukkitEntity(), MCUtil.toPosition(pos), packet.isFrontText() ? Side.FRONT : Side.BACK, filteredText.stream().map(line -> net.kyori.adventure.text.Component.text(line.raw())).toList()).callEvent()) {
                return;
            }
            final BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
            if (!(blockEntity instanceof SignBlockEntity)) {
                return;
            }
            final SignBlockEntity signBlockEntity = (SignBlockEntity)blockEntity;
            signBlockEntity.updateSignText(this.player, packet.isFrontText(), filteredText);
        }
    }
    
    @Override
    public void handlePlayerAbilities(final ServerboundPlayerAbilitiesPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.getAbilities().mayfly && this.player.getAbilities().flying != packet.isFlying()) {
            final PlayerToggleFlightEvent event = new PlayerToggleFlightEvent(this.player.getBukkitEntity(), packet.isFlying());
            super.cserver.getPluginManager().callEvent(event);
            if (!event.isCancelled()) {
                this.player.getAbilities().flying = packet.isFlying();
            }
            else {
                this.player.onUpdateAbilities();
            }
        }
    }
    
    @Override
    public void handleClientInformation(final ServerboundClientInformationPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (packet.information().viewDistance() < 0) {
            ServerGamePacketListenerImpl.LOGGER.warn("Disconnecting {} for invalid view distance: {}", this.player.getScoreboardName(), packet.information().viewDistance());
            this.disconnect(Component.literal("Invalid client settings"), PlayerKickEvent.Cause.ILLEGAL_ACTION);
            return;
        }
        final boolean isModelPartShown = this.player.isModelPartShown(PlayerModelPart.HAT);
        this.player.updateOptions(packet.information());
        super.connection.channel.attr(PaperAdventure.LOCALE_ATTRIBUTE).set(Translator.parseLocale(packet.information().language()));
        if (this.player.isModelPartShown(PlayerModelPart.HAT) != isModelPartShown) {
            super.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_HAT, this.player));
        }
    }
    
    @Override
    public void handleChangeDifficulty(final ServerboundChangeDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) && !this.isSingleplayerOwner()) {
            ServerGamePacketListenerImpl.LOGGER.warn("Player {} tried to change difficulty to {} without required permissions", this.player.getGameProfile().name(), packet.difficulty().getDisplayName());
        }
    }
    
    @Override
    public void handleChangeGameMode(final ServerboundChangeGameModePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (!GameModeCommand.PERMISSION_CHECK.check(this.player.permissions())) {
            ServerGamePacketListenerImpl.LOGGER.warn("Player {} tried to change game mode to {} without required permissions", this.player.getGameProfile().name(), packet.mode().getShortDisplayName().getString());
        }
        else {
            GameModeCommand.setGameMode(this.player.createCommandSourceStack(), this.player, packet.mode(), PlayerGameModeChangeEvent.Cause.GAMEMODE_SWITCHER);
        }
    }
    
    @Override
    public void handleLockDifficulty(final ServerboundLockDifficultyPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        if (this.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) || this.isSingleplayerOwner()) {
            super.server.setDifficultyLocked(packet.isLocked());
        }
    }
    
    @Override
    public void handleChatSessionUpdate(final ServerboundChatSessionUpdatePacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        final RemoteChatSession.Data data = packet.chatSession();
        final ProfilePublicKey.Data data2 = (this.chatSession != null) ? this.chatSession.profilePublicKey().data() : null;
        final ProfilePublicKey.Data data3 = data.profilePublicKey();
        if (!Objects.equals(data2, data3)) {
            if (data2 != null && data3.expiresAt().isBefore(data2.expiresAt())) {
                this.disconnect(ProfilePublicKey.EXPIRED_PROFILE_PUBLIC_KEY, PlayerKickEvent.Cause.EXPIRED_PROFILE_PUBLIC_KEY);
            }
            else {
                try {
                    final SignatureValidator signatureValidator = super.server.services().profileKeySignatureValidator();
                    if (signatureValidator == null) {
                        ServerGamePacketListenerImpl.LOGGER.warn("Ignoring chat session from {} due to missing Services public key", this.player.getGameProfile().name());
                        return;
                    }
                    this.resetPlayerChatState(data.validate(this.player.getGameProfile(), signatureValidator));
                }
                catch (final ProfilePublicKey.ValidationException var6) {
                    this.disconnect(var6.getComponent(), var6.kickCause);
                }
            }
        }
    }
    
    @Override
    public void handleConfigurationAcknowledged(final ServerboundConfigurationAcknowledgedPacket packet) {
        if (!this.waitingForSwitchToConfig) {
            throw new IllegalStateException("Client acknowledged config, but none was requested");
        }
        final ServerConfigurationPacketListenerImpl listener = new ServerConfigurationPacketListenerImpl(super.server, super.connection, this.createCookie(this.player.clientInformation()));
        super.connection.setupInboundProtocol(ConfigurationProtocols.SERVERBOUND, listener);
        new PlayerConnectionReconfigureEvent(listener.paperConnection).callEvent();
    }
    
    @Override
    public void handleChunkBatchReceived(final ServerboundChunkBatchReceivedPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.chunkSender.onChunkBatchReceivedByClient(packet.desiredChunksPerTick());
    }
    
    @Override
    public void handleDebugSubscriptionRequest(final ServerboundDebugSubscriptionRequestPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.player.requestDebugSubscriptions(packet.subscriptions());
    }
    
    private void resetPlayerChatState(final RemoteChatSession chatSession) {
        this.chatSession = chatSession;
        this.hasLoggedExpiry = false;
        if (!UniverseConfig.disableChatReporting) {
            this.signedMessageDecoder = chatSession.createMessageDecoder(this.player.getUUID());
        }
        this.chatMessageChain.append(() -> super.server.executeBlocking(() -> {
            this.player.setChatSession(chatSession);
            super.server.getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.INITIALIZE_CHAT), List.of(this.player)), this.player);
        }));
    }
    
    @Override
    public void handleCustomPayload(final ServerboundCustomPayloadPacket packet) {
        super.handleCustomPayload(packet);
    }
    
    @Override
    public void handleClientTickEnd(final ServerboundClientTickEndPacket packet) {
        PacketUtils.ensureRunningOnSameThread((Packet<ServerGamePacketListenerImpl>)packet, this, this.player.level());
        this.tickEndEvent.callEvent();
        if (!this.receivedMovementThisTick) {
            this.player.setKnownMovement(Vec3.ZERO);
        }
        this.receivedMovementThisTick = false;
    }
    
    private void handlePlayerKnownMovement(final Vec3 movement) {
        if (movement.lengthSqr() > 9.999999747378752E-6) {
            this.player.resetLastActionTime();
        }
        this.player.setKnownMovement(movement);
        this.receivedMovementThisTick = true;
    }
    
    @Override
    public boolean hasInfiniteMaterials() {
        return this.player.hasInfiniteMaterials();
    }
    
    @Override
    public ServerPlayer getPlayer() {
        return this.player;
    }
    
    public boolean hasClientLoaded() {
        return !this.waitingForRespawn && this.clientLoadedTimeoutTimer <= 0;
    }
    
    public void tickClientLoadTimeout() {
        if (this.clientLoadedTimeoutTimer > 1) {
            --this.clientLoadedTimeoutTimer;
        }
        else if (this.clientLoadedTimeoutTimer == 1) {
            this.markClientLoaded(true);
        }
    }
    
    @Deprecated
    @DoNotUse
    private void markClientLoaded() {
        this.markClientLoaded(false);
    }
    
    private void markClientLoaded(final boolean timeout) {
        if (!this.hasClientLoaded()) {
            final PlayerClientLoadedWorldEvent event = new PlayerClientLoadedWorldEvent(this.player.getBukkitEntity(), timeout);
            event.callEvent();
        }
        this.clientLoadedTimeoutTimer = 0;
    }
    
    public void markClientUnloadedAfterDeath() {
        this.waitingForRespawn = true;
    }
    
    public void restartClientLoadTimerAfterRespawn() {
        this.waitingForRespawn = false;
        this.clientLoadedTimeoutTimer = 60;
    }
    
    private PlayerFailMoveEvent fireFailMove(final PlayerFailMoveEvent.FailReason failReason, final double toX, final double toY, final double toZ, final float toYaw, final float toPitch, final boolean logWarning) {
        final Player player = this.getCraftPlayer();
        final Location from = new Location(player.getWorld(), this.lastPosX, this.lastPosY, this.lastPosZ, this.lastYaw, this.lastPitch);
        final Location to = new Location(player.getWorld(), toX, toY, toZ, toYaw, toPitch);
        final PlayerFailMoveEvent event = new PlayerFailMoveEvent(player, failReason, false, logWarning, from, to);
        event.callEvent();
        return event;
    }
    
    public CraftPlayer getCraftPlayer() {
        return (this.player == null) ? null : this.player.getBukkitEntity();
    }
    
    @Override
    public void disconnectAsync(final DisconnectionDetails disconnectionInfo) {
        if (super.cserver.isPrimaryThread()) {
            this.disconnect(disconnectionInfo);
            return;
        }
        super.connection.setReadOnly();
        super.server.scheduleOnMain(() -> {
            this.disconnect(disconnectionInfo);
            if (this.player.quitReason == null) {
                super.connection.enableAutoRead();
            }
        });
    }
    
    public final boolean isDisconnected() {
        return (!this.player.joining && !super.connection.isConnected()) || super.processedDisconnect;
    }
    
    @Override
    public void handleResourcePackResponse(final ServerboundResourcePackPacket packet) {
        super.handleResourcePackResponse(packet);
        final PlayerResourcePackStatusEvent.Status packStatus = PlayerResourcePackStatusEvent.Status.values()[packet.action().ordinal()];
        super.connection.resourcePackStatus = packStatus;
        super.cserver.getPluginManager().callEvent(new PlayerResourcePackStatusEvent(this.getCraftPlayer(), packet.id(), packStatus));
    }
    
    public void disconnect(final net.kyori.adventure.text.Component reason) {
        this.disconnect(reason, PlayerKickEvent.Cause.UNKNOWN);
    }
    
    public void disconnect(final net.kyori.adventure.text.Component reason, final PlayerKickEvent.Cause cause) {
        this.disconnect(PaperAdventure.asVanilla(reason), DisconnectionReason.game(cause));
    }
    
    public void disconnect(final Component reason, final PlayerKickEvent.Cause cause) {
        this.disconnect(reason, DisconnectionReason.game(cause));
    }
    
    public void disconnectAsync(final net.kyori.adventure.text.Component reason, final PlayerKickEvent.Cause cause) {
        this.disconnectAsync(PaperAdventure.asVanilla(reason), cause);
    }
    
    public void disconnectAsync(final Component reason, final PlayerKickEvent.Cause cause) {
        this.disconnectAsync(reason, DisconnectionReason.game(cause));
    }
    
    @Override
    public PaperPlayerGameConnection paperConnection() {
        return this.playerGameConnection;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CHAT_VALIDATION_FAILED = Component.translatable("multiplayer.disconnect.chat_validation_failed");
        INVALID_COMMAND_SIGNATURE = Component.translatable("chat.disabled.invalid_command_signature").withStyle(ChatFormatting.RED);
        MAX_SIGN_LINE_LENGTH = Integer.getInteger("Paper.maxSignLength", 80);
        TAB_COMPLETE_EXECUTOR = (UniverseConfig.enableTabCompletingVirtualThreads ? Threads.TAB_COMPLETE_EXECUTOR : Executors.newFixedThreadPool(4, new ThreadFactoryBuilder().setDaemon(true).setNameFormat("Async Tab Complete Thread - #%d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build()));
    }
    
    @FunctionalInterface
    interface EntityInteraction
    {
        InteractionResult run(final ServerPlayer p0, final Entity p1, final InteractionHand p2);
    }
}
