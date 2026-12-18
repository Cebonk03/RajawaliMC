// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import net.minecraft.world.item.Items;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import io.papermc.paper.util.sanitizer.ItemObfuscationBinding;
import java.util.concurrent.ThreadPoolExecutor;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.configuration.type.number.DoubleOr;
import io.papermc.paper.configuration.constraint.Constraints;
import java.util.Objects;
import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.network.protocol.Packet;
import java.util.Map;
import ca.spottedleaf.moonrise.common.util.MoonriseCommon;
import java.util.Set;
import io.papermc.paper.util.sanitizer.OversizedItemComponentSanitizer;
import java.util.OptionalInt;
import io.papermc.paper.configuration.type.number.IntOr;
import org.spongepowered.configurate.objectmapping.meta.PostProcess;
import org.spigotmc.SpigotConfig;
import org.bukkit.Bukkit;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import com.mojang.logging.LogUtils;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import org.slf4j.Logger;

public class GlobalConfiguration extends ConfigurationPart
{
    private static final Logger LOGGER;
    static final int CURRENT_VERSION = 31;
    private static GlobalConfiguration instance;
    public static boolean isFirstStart;
    public ChunkLoadingBasic chunkLoadingBasic;
    public ChunkLoadingAdvanced chunkLoadingAdvanced;
    @Setting("_version")
    public int version;
    public Messages messages;
    public Spark spark;
    public Proxies proxies;
    public Console console;
    public Watchdog watchdog;
    public SpamLimiter spamLimiter;
    public UnsupportedSettings unsupportedSettings;
    public Commands commands;
    public Logging logging;
    public Scoreboards scoreboards;
    public ChunkSystem chunkSystem;
    public ItemValidation itemValidation;
    public PacketLimiter packetLimiter;
    public Collisions collisions;
    public PlayerAutoSave playerAutoSave;
    public Misc misc;
    public BlockUpdates blockUpdates;
    public Anticheat anticheat;
    public UpdateChecker updateChecker;
    
    public GlobalConfiguration() {
        this.version = 31;
    }
    
    public static GlobalConfiguration get() {
        return GlobalConfiguration.instance;
    }
    
    static void set(final GlobalConfiguration instance) {
        GlobalConfiguration.instance = instance;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        GlobalConfiguration.isFirstStart = false;
    }
    
    public class ChunkLoadingBasic extends ConfigurationPart
    {
        @Comment("The maximum rate in chunks per second that the server will send to any individual player. Set to -1 to disable this limit.")
        public double playerMaxChunkSendRate;
        @Comment("The maximum rate at which chunks will load for any individual player. Note that this setting also affects chunk generations, since a chunk load is always first issued to test if achunk is already generated. Set to -1 to disable this limit.")
        public double playerMaxChunkLoadRate;
        @Comment("The maximum rate at which chunks will generate for any individual player. Set to -1 to disable this limit.")
        public double playerMaxChunkGenerateRate;
        
        public ChunkLoadingBasic(final GlobalConfiguration this$0) {
            this.playerMaxChunkSendRate = 75.0;
            this.playerMaxChunkLoadRate = 100.0;
            this.playerMaxChunkGenerateRate = -1.0;
        }
    }
    
    public class ChunkLoadingAdvanced extends ConfigurationPart
    {
        @Comment("Set to true if the server will match the chunk send radius that clients have configuredin their view distance settings if the client is less-than the server's send distance.")
        public boolean autoConfigSendDistance;
        @Comment("Specifies the maximum amount of concurrent chunk loads that an individual player can have.Set to 0 to let the server configure it automatically per player, or set it to -1 to disable the limit.")
        public int playerMaxConcurrentChunkLoads;
        @Comment("Specifies the maximum amount of concurrent chunk generations that an individual player can have.Set to 0 to let the server configure it automatically per player, or set it to -1 to disable the limit.")
        public int playerMaxConcurrentChunkGenerates;
        
        public ChunkLoadingAdvanced(final GlobalConfiguration this$0) {
            this.autoConfigSendDistance = true;
            this.playerMaxConcurrentChunkLoads = 0;
            this.playerMaxConcurrentChunkGenerates = 0;
        }
    }
    
    public class Messages extends ConfigurationPart
    {
        public Kick kick;
        public Component noPermission;
        public boolean useDisplayNameInQuitMessage;
        
        public Messages(final GlobalConfiguration this$0) {
            this.noPermission = Component.text("I'm sorry, but you do not have permission to perform this command. Please contact the server administrators if you believe that this is in error.", NamedTextColor.RED);
            this.useDisplayNameInQuitMessage = false;
        }
        
        public class Kick extends ConfigurationPart
        {
            public Component authenticationServersDown;
            public Component connectionThrottle;
            public Component flyingPlayer;
            public Component flyingVehicle;
            
            public Kick(final Messages this$1) {
                this.authenticationServersDown = Component.translatable("multiplayer.disconnect.authservers_down");
                this.connectionThrottle = Component.text("Connection throttled! Please wait before reconnecting.");
                this.flyingPlayer = Component.translatable("multiplayer.disconnect.flying");
                this.flyingVehicle = Component.translatable("multiplayer.disconnect.flying");
            }
        }
    }
    
    public class Spark extends ConfigurationPart
    {
        public boolean enabled;
        public boolean enableImmediately;
        
        public Spark(final GlobalConfiguration this$0) {
            this.enabled = true;
            this.enableImmediately = false;
        }
    }
    
    public class Proxies extends ConfigurationPart
    {
        public BungeeCord bungeeCord;
        public Velocity velocity;
        public boolean proxyProtocol;
        
        public Proxies(final GlobalConfiguration this$0) {
            this.proxyProtocol = false;
        }
        
        public boolean isProxyOnlineMode() {
            return Bukkit.getOnlineMode() || (SpigotConfig.bungee && this.bungeeCord.onlineMode) || (this.velocity.enabled && this.velocity.onlineMode);
        }
        
        public class BungeeCord extends ConfigurationPart
        {
            public boolean onlineMode;
            
            public BungeeCord(final Proxies this$1) {
                this.onlineMode = true;
            }
        }
        
        public class Velocity extends ConfigurationPart
        {
            public boolean enabled;
            public boolean onlineMode;
            public String secret;
            
            public Velocity(final Proxies this$1) {
                this.enabled = false;
                this.onlineMode = true;
                this.secret = "";
            }
            
            @PostProcess
            private void postProcess() {
                if (!this.enabled) {
                    return;
                }
                final String environmentSourcedVelocitySecret = System.getenv("PAPER_VELOCITY_SECRET");
                if (environmentSourcedVelocitySecret != null && !environmentSourcedVelocitySecret.isEmpty()) {
                    this.secret = environmentSourcedVelocitySecret;
                }
                if (this.secret.isEmpty()) {
                    GlobalConfiguration.LOGGER.error("Velocity is enabled, but no secret key was specified. A secret key is required. Disabling velocity...");
                    this.enabled = false;
                }
            }
        }
    }
    
    public class Console extends ConfigurationPart
    {
        public boolean enableBrigadierHighlighting;
        public boolean enableBrigadierCompletions;
        public boolean hasAllPermissions;
        
        public Console(final GlobalConfiguration this$0) {
            this.enableBrigadierHighlighting = true;
            this.enableBrigadierCompletions = true;
            this.hasAllPermissions = false;
        }
    }
    
    public class Watchdog extends ConfigurationPart
    {
        public int earlyWarningEvery;
        public int earlyWarningDelay;
        
        public Watchdog(final GlobalConfiguration this$0) {
            this.earlyWarningEvery = 5000;
            this.earlyWarningDelay = 10000;
        }
    }
    
    public class SpamLimiter extends ConfigurationPart
    {
        public int tabSpamIncrement;
        public int tabSpamLimit;
        public int recipeSpamIncrement;
        public int recipeSpamLimit;
        public IntOr.Disabled incomingPacketThreshold;
        
        public SpamLimiter(final GlobalConfiguration this$0) {
            this.tabSpamIncrement = 1;
            this.tabSpamLimit = 500;
            this.recipeSpamIncrement = 1;
            this.recipeSpamLimit = 20;
            this.incomingPacketThreshold = new IntOr.Disabled(OptionalInt.of(300));
        }
    }
    
    public class UnsupportedSettings extends ConfigurationPart
    {
        @Comment("This setting allows for exploits related to end portals, for example sand duping")
        public boolean allowUnsafeEndPortalTeleportation;
        @Comment("This setting controls the ability to enable dupes related to tripwires.")
        public boolean skipTripwireHookPlacementValidation;
        @Comment("This setting controls if players should be able to break bedrock, end portals and other intended to be permanent blocks.")
        public boolean allowPermanentBlockBreakExploits;
        @Comment("This setting controls if player should be able to use TNT duplication, but this also allows duplicating carpet, rails and potentially other items")
        public boolean allowPistonDuplication;
        public boolean performUsernameValidation;
        @Comment("This setting controls if players should be able to create headless pistons.")
        public boolean allowHeadlessPistons;
        @Comment("This setting controls if the vanilla damage tick should be skipped if damage was blocked via a shield.")
        public boolean skipVanillaDamageTickWhenShieldBlocked;
        @Comment("This setting controls what compression format is used for region files.")
        public CompressionFormat compressionFormat;
        @Comment("This setting controls if equipment should be updated when handling certain player actions.")
        public boolean updateEquipmentOnPlayerActions;
        @Comment("This setting controls what item data components don't need to be sanitized in oversized item obfuscation. Adding them re-enables exploits, but may be needed for certain resource packs. (Expected: minecraft:container, minecraft:charged_projectiles and minecraft:bundle_contents)")
        public OversizedItemComponentSanitizer.AssetOversizedItemComponentSanitizerConfiguration oversizedItemComponentSanitizer;
        
        public UnsupportedSettings(final GlobalConfiguration this$0) {
            this.allowUnsafeEndPortalTeleportation = false;
            this.skipTripwireHookPlacementValidation = false;
            this.allowPermanentBlockBreakExploits = false;
            this.allowPistonDuplication = false;
            this.performUsernameValidation = true;
            this.allowHeadlessPistons = false;
            this.skipVanillaDamageTickWhenShieldBlocked = false;
            this.compressionFormat = CompressionFormat.ZLIB;
            this.updateEquipmentOnPlayerActions = true;
            this.oversizedItemComponentSanitizer = new OversizedItemComponentSanitizer.AssetOversizedItemComponentSanitizerConfiguration(Set.of());
        }
        
        public enum CompressionFormat
        {
            GZIP, 
            ZLIB, 
            LZ4, 
            NONE;
        }
    }
    
    public class Commands extends ConfigurationPart
    {
        public boolean suggestPlayerNamesWhenNullTabCompletions;
        public boolean timeCommandAffectsAllWorlds;
        @Comment("Allow mounting entities to a player in the Vanilla '/ride' command.")
        public boolean rideCommandAllowPlayerAsVehicle;
        
        public Commands(final GlobalConfiguration this$0) {
            this.suggestPlayerNamesWhenNullTabCompletions = true;
            this.timeCommandAffectsAllWorlds = false;
            this.rideCommandAllowPlayerAsVehicle = false;
        }
    }
    
    public class Logging extends ConfigurationPart
    {
        public boolean deobfuscateStacktraces;
        
        public Logging(final GlobalConfiguration this$0) {
            this.deobfuscateStacktraces = true;
        }
    }
    
    public class Scoreboards extends ConfigurationPart
    {
        public boolean trackPluginScoreboards;
        public boolean saveEmptyScoreboardTeams;
        
        public Scoreboards(final GlobalConfiguration this$0) {
            this.trackPluginScoreboards = false;
            this.saveEmptyScoreboardTeams = true;
        }
    }
    
    public class ChunkSystem extends ConfigurationPart
    {
        public int ioThreads;
        public int workerThreads;
        
        public ChunkSystem(final GlobalConfiguration this$0) {
            this.ioThreads = -1;
            this.workerThreads = -1;
        }
        
        @PostProcess
        private void postProcess() {
            MoonriseCommon.adjustWorkerThreads(this.workerThreads, this.ioThreads);
        }
    }
    
    public class ItemValidation extends ConfigurationPart
    {
        public int displayName;
        public int loreLine;
        public Book book;
        public BookSize bookSize;
        public boolean resolveSelectorsInBooks;
        
        public ItemValidation(final GlobalConfiguration this$0) {
            this.displayName = 8192;
            this.loreLine = 8192;
            this.resolveSelectorsInBooks = false;
        }
        
        public class Book extends ConfigurationPart
        {
            public int title;
            public int author;
            public int page;
            
            public Book(final ItemValidation this$1) {
                this.title = 8192;
                this.author = 8192;
                this.page = 16384;
            }
        }
        
        public class BookSize extends ConfigurationPart
        {
            public IntOr.Disabled pageMax;
            public double totalMultiplier;
            
            public BookSize(final ItemValidation this$1) {
                this.pageMax = new IntOr.Disabled(OptionalInt.of(2560));
                this.totalMultiplier = 0.98;
            }
        }
    }
    
    public class PacketLimiter extends ConfigurationPart
    {
        public Component kickMessage;
        public PacketLimit allPackets;
        public Map<Class<? extends Packet<?>>, PacketLimit> overrides;
        
        public PacketLimiter(final GlobalConfiguration this$0) {
            this.kickMessage = Component.translatable("disconnect.exceeded_packet_rate", NamedTextColor.RED);
            this.allPackets = new PacketLimit(7.0, 500.0, PacketLimit.ViolateAction.KICK);
            this.overrides = (Map<Class<? extends Packet<?>>, PacketLimit>)Map.of(ServerboundPlaceRecipePacket.class, new PacketLimit(4.0, 5.0, PacketLimit.ViolateAction.DROP));
        }
        
        @ConfigSerializable
        record PacketLimit(double interval, double maxPacketRate, ViolateAction action) {
            public PacketLimit(@Required final double interval, @Required final double maxPacketRate, final ViolateAction action) {
                this.interval = interval;
                this.maxPacketRate = maxPacketRate;
                this.action = Objects.requireNonNullElse(action, ViolateAction.KICK);
            }
            
            public boolean isEnabled() {
                return this.interval > 0.0 && this.maxPacketRate > 0.0;
            }
            
            public enum ViolateAction
            {
                KICK, 
                DROP;
            }
        }
    }
    
    public class Collisions extends ConfigurationPart
    {
        public boolean enablePlayerCollisions;
        public boolean sendFullPosForHardCollidingEntities;
        
        public Collisions(final GlobalConfiguration this$0) {
            this.enablePlayerCollisions = true;
            this.sendFullPosForHardCollidingEntities = true;
        }
    }
    
    public class PlayerAutoSave extends ConfigurationPart
    {
        public int rate;
        private int maxPerTick;
        
        public PlayerAutoSave(final GlobalConfiguration this$0) {
            this.rate = -1;
            this.maxPerTick = -1;
        }
        
        public int maxPerTick() {
            if (this.maxPerTick < 0) {
                return (this.rate == 1 || this.rate > 100) ? 10 : 20;
            }
            return this.maxPerTick;
        }
    }
    
    public class Misc extends ConfigurationPart
    {
        public ChatThreads chatThreads;
        public int maxJoinsPerTick;
        public boolean sendFullPosForItemEntities;
        public boolean loadPermissionsYmlBeforePlugins;
        @Constraints.Min(4)
        public int regionFileCacheSize;
        @Comment("See https://luckformula.emc.gs")
        public boolean useAlternativeLuckFormula;
        public boolean useDimensionTypeForCustomSpawners;
        public boolean strictAdvancementDimensionCheck;
        public IntOr.Default compressionLevel;
        @Comment("Defines the leniency distance added on the server to the interaction range of a player when validating interact packets.")
        public DoubleOr.Default clientInteractionLeniencyDistance;
        @Comment("Defines how many orbs groups can exist in an area.")
        @Constraints.Min(1)
        public IntOr.Default xpOrbGroupsPerArea;
        @Comment("See Fix MC-163962; prevent villager demand from going negative.")
        public boolean preventNegativeVillagerDemand;
        @Comment("Whether the nether dimension is enabled and will be loaded.")
        public boolean enableNether;
        @Comment("Keeps Paper's fix for MC-159283 enabled. Disable to use vanilla End ring terrain.")
        public boolean fixFarEndTerrainGeneration;
        
        public Misc(final GlobalConfiguration this$0) {
            this.maxJoinsPerTick = 5;
            this.sendFullPosForItemEntities = false;
            this.loadPermissionsYmlBeforePlugins = true;
            this.regionFileCacheSize = 256;
            this.useAlternativeLuckFormula = false;
            this.useDimensionTypeForCustomSpawners = false;
            this.strictAdvancementDimensionCheck = false;
            this.compressionLevel = IntOr.Default.USE_DEFAULT;
            this.clientInteractionLeniencyDistance = DoubleOr.Default.USE_DEFAULT;
            this.xpOrbGroupsPerArea = IntOr.Default.USE_DEFAULT;
            this.preventNegativeVillagerDemand = false;
            this.enableNether = true;
            this.fixFarEndTerrainGeneration = true;
        }
        
        public class ChatThreads extends ConfigurationPart
        {
            private int chatExecutorCoreSize;
            private int chatExecutorMaxSize;
            
            public ChatThreads(final Misc this$1) {
                this.chatExecutorCoreSize = -1;
                this.chatExecutorMaxSize = -1;
            }
            
            @PostProcess
            private void postProcess() {
                if (MinecraftServer.getServer() == null || UniverseConfig.enableChatSchedulerVirtualThreads) {
                    return;
                }
                int _chatExecutorMaxSize = (this.chatExecutorMaxSize <= 0) ? Integer.MAX_VALUE : this.chatExecutorMaxSize;
                final int _chatExecutorCoreSize = Math.max(this.chatExecutorCoreSize, 0);
                if (_chatExecutorMaxSize < _chatExecutorCoreSize) {
                    _chatExecutorMaxSize = _chatExecutorCoreSize;
                }
                final ThreadPoolExecutor executor = (ThreadPoolExecutor)MinecraftServer.getServer().chatExecutor;
                executor.setCorePoolSize(_chatExecutorCoreSize);
                executor.setMaximumPoolSize(_chatExecutorMaxSize);
            }
        }
    }
    
    public class BlockUpdates extends ConfigurationPart
    {
        public boolean disableNoteblockUpdates;
        public boolean disableTripwireUpdates;
        public boolean disableChorusPlantUpdates;
        public boolean disableMushroomBlockUpdates;
        
        public BlockUpdates(final GlobalConfiguration this$0) {
            this.disableNoteblockUpdates = false;
            this.disableTripwireUpdates = false;
            this.disableChorusPlantUpdates = false;
            this.disableMushroomBlockUpdates = false;
        }
    }
    
    public class Anticheat extends ConfigurationPart
    {
        public Obfuscation obfuscation;
        
        public Anticheat(final GlobalConfiguration this$0) {
        }
        
        public class Obfuscation extends ConfigurationPart
        {
            public Items items;
            
            public Obfuscation(final Anticheat this$1) {
            }
            
            public class Items extends ConfigurationPart
            {
                public boolean enableItemObfuscation;
                public ItemObfuscationBinding.AssetObfuscationConfiguration allModels;
                public Map<Identifier, ItemObfuscationBinding.AssetObfuscationConfiguration> modelOverrides;
                public transient ItemObfuscationBinding binding;
                
                public Items(final Obfuscation this$2) {
                    this.enableItemObfuscation = false;
                    this.allModels = new ItemObfuscationBinding.AssetObfuscationConfiguration(true, (Set<DataComponentType<?>>)Set.of(DataComponents.LODESTONE_TRACKER), Set.of());
                    this.modelOverrides = Map.of(Objects.requireNonNull((Identifier)net.minecraft.world.item.Items.ELYTRA.components().get((DataComponentType<? extends T>)DataComponents.ITEM_MODEL)), new ItemObfuscationBinding.AssetObfuscationConfiguration(true, (Set<DataComponentType<?>>)Set.of(DataComponents.DAMAGE), Set.of()));
                }
                
                @PostProcess
                public void bindDataSanitizer() {
                    this.binding = new ItemObfuscationBinding(this);
                }
            }
        }
    }
    
    public class UpdateChecker extends ConfigurationPart
    {
        public boolean enabled;
        
        public UpdateChecker(final GlobalConfiguration this$0) {
            this.enabled = true;
        }
    }
}
