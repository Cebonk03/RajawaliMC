// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.command.CommandSender;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.commands.execution.TraceCallbacks;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandExceptionType;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.Level;
import java.util.Set;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.context.CommandContext;
import java.util.function.Function;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import java.util.stream.Stream;
import com.google.common.collect.Lists;
import org.bukkit.entity.Player;
import java.util.Collection;
import java.util.Iterator;
import org.spigotmc.SpigotConfig;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.ChatFormatting;
import java.util.function.Supplier;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.BooleanSupplier;
import net.minecraft.server.permissions.Permission;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.util.Mth;
import net.minecraft.world.level.dimension.DimensionType;
import java.util.function.BinaryOperator;
import java.util.Objects;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.Location;
import java.util.concurrent.Executor;
import net.minecraft.util.TaskChainer;
import net.minecraft.world.phys.Vec2;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import io.papermc.paper.command.brigadier.PaperCommandSourceStack;

public class CommandSourceStack implements ExecutionCommandSource<CommandSourceStack>, SharedSuggestionProvider, PaperCommandSourceStack
{
    public static final SimpleCommandExceptionType ERROR_NOT_PLAYER;
    public static final SimpleCommandExceptionType ERROR_NOT_ENTITY;
    public final CommandSource source;
    private final Vec3 worldPosition;
    private final ServerLevel level;
    private final PermissionSet permissions;
    private final String textName;
    private final Component displayName;
    private final MinecraftServer server;
    private final boolean silent;
    private final Entity entity;
    private final CommandResultCallback resultCallback;
    private final EntityAnchorArgument.Anchor anchor;
    private final Vec2 rotation;
    private final CommandSigningContext signingContext;
    private final TaskChainer chatMessageChainer;
    public boolean bypassSelectorPermissions;
    
    public CommandSourceStack(final CommandSource source, final Vec3 worldPosition, final Vec2 rotation, final ServerLevel level, final PermissionSet permissions, final String textName, final Component displayName, final MinecraftServer server, final Entity entity) {
        this(source, worldPosition, rotation, level, permissions, textName, displayName, server, entity, false, CommandResultCallback.EMPTY, EntityAnchorArgument.Anchor.FEET, CommandSigningContext.ANONYMOUS, TaskChainer.immediate(server));
    }
    
    private CommandSourceStack(final CommandSource source, final Vec3 worldPosition, final Vec2 rotation, final ServerLevel level, final PermissionSet permissions, final String textName, final Component displayName, final MinecraftServer server, final Entity entity, final boolean silent, final CommandResultCallback resultCallback, final EntityAnchorArgument.Anchor anchor, final CommandSigningContext signingContext, final TaskChainer chatMessageChainer) {
        this.bypassSelectorPermissions = false;
        this.source = source;
        this.worldPosition = worldPosition;
        this.level = level;
        this.silent = silent;
        this.entity = entity;
        this.permissions = permissions;
        this.textName = textName;
        this.displayName = displayName;
        this.server = server;
        this.resultCallback = resultCallback;
        this.anchor = anchor;
        this.rotation = rotation;
        this.signingContext = signingContext;
        this.chatMessageChainer = chatMessageChainer;
    }
    
    public CommandSourceStack withSource(final CommandSource source) {
        return (this.source == source) ? this : new CommandSourceStack(source, this.worldPosition, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withEntity(final Entity entity) {
        return (this.entity == entity) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, this.permissions, entity.getPlainTextName(), entity.getDisplayName(), this.server, entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withPosition(final Vec3 pos) {
        return this.worldPosition.equals(pos) ? this : new CommandSourceStack(this.source, pos, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    @Override
    public CommandSourceStack withLocation(final Location location) {
        return this.getLocation().equals(location) ? this : new CommandSourceStack(this.source, new Vec3(location.x(), location.y(), location.z()), new Vec2(location.getPitch(), location.getYaw()), ((CraftWorld)location.getWorld()).getHandle(), this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withRotation(final Vec2 rotation) {
        return this.rotation.equals(rotation) ? this : new CommandSourceStack(this.source, this.worldPosition, rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    @Override
    public CommandSourceStack withCallback(final CommandResultCallback callback) {
        return Objects.equals(this.resultCallback, callback) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, callback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withCallback(final CommandResultCallback callback, final BinaryOperator<CommandResultCallback> operator) {
        final CommandResultCallback commandResultCallback = operator.apply(this.resultCallback, callback);
        return this.withCallback(commandResultCallback);
    }
    
    public CommandSourceStack withSuppressedOutput() {
        return (this.silent || this.source.alwaysAccepts()) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, true, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withPermission(final PermissionSet permissions) {
        return (permissions == this.permissions) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withMaximumPermission(final PermissionSet permissions) {
        return this.withPermission(this.permissions.union(permissions));
    }
    
    public CommandSourceStack withAnchor(final EntityAnchorArgument.Anchor anchor) {
        return (anchor == this.anchor) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack withLevel(final ServerLevel level) {
        if (level == this.level) {
            return this;
        }
        final double teleportationScale = DimensionType.getTeleportationScale(this.level.dimensionType(), level.dimensionType());
        final Vec3 vec3 = new Vec3(this.worldPosition.x * teleportationScale, this.worldPosition.y, this.worldPosition.z * teleportationScale);
        return new CommandSourceStack(this.source, vec3, this.rotation, level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, this.signingContext, this.chatMessageChainer);
    }
    
    public CommandSourceStack facing(final Entity entity, final EntityAnchorArgument.Anchor anchor) {
        return this.facing(anchor.apply(entity));
    }
    
    public CommandSourceStack facing(final Vec3 lookPos) {
        final Vec3 vec3 = this.anchor.apply(this);
        final double d = lookPos.x - vec3.x;
        final double d2 = lookPos.y - vec3.y;
        final double d3 = lookPos.z - vec3.z;
        final double squareRoot = Math.sqrt(d * d + d3 * d3);
        final float f = Mth.wrapDegrees((float)(-(Mth.atan2(d2, squareRoot) * 180.0 / 3.1415927410125732)));
        final float f2 = Mth.wrapDegrees((float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f);
        return this.withRotation(new Vec2(f, f2));
    }
    
    public CommandSourceStack withSigningContext(final CommandSigningContext signingContext, final TaskChainer chatMessageChainer) {
        return (signingContext == this.signingContext && chatMessageChainer == this.chatMessageChainer) ? this : new CommandSourceStack(this.source, this.worldPosition, this.rotation, this.level, this.permissions, this.textName, this.displayName, this.server, this.entity, this.silent, this.resultCallback, this.anchor, signingContext, chatMessageChainer);
    }
    
    public Component getDisplayName() {
        return this.displayName;
    }
    
    public String getTextName() {
        return this.textName;
    }
    
    @Override
    public PermissionSet permissions() {
        return this.permissions;
    }
    
    private boolean forceRespectPermissionLevel() {
        if (this.source != CommandSource.NULL) {
            final CommandSource source = this.source;
            if (source instanceof final BaseCommandBlock commandBlock) {
                if (commandBlock.getLevel().paperConfig().commandBlocks.forceFollowPermLevel) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    public boolean hasPermission(final Permission permission, final String bukkitPermission) {
        final BooleanSupplier hasBukkitPerm = () -> this.source == CommandSource.NULL || this.getBukkitSender().hasPermission(bukkitPermission);
        if (this.getServer() != null && this.getServer().server.ignoreVanillaPermissions) {
            return hasBukkitPerm.getAsBoolean();
        }
        final boolean hasPermLevel = this.permissions.hasPermission(permission);
        if (this.forceRespectPermissionLevel()) {
            return hasPermLevel && hasBukkitPerm.getAsBoolean();
        }
        return hasPermLevel || hasBukkitPerm.getAsBoolean();
    }
    
    public Vec3 getPosition() {
        return this.worldPosition;
    }
    
    public ServerLevel getLevel() {
        return this.level;
    }
    
    public Entity getEntity() {
        return this.entity;
    }
    
    public Entity getEntityOrException() throws CommandSyntaxException {
        if (this.entity == null) {
            throw CommandSourceStack.ERROR_NOT_ENTITY.create();
        }
        return this.entity;
    }
    
    public ServerPlayer getPlayerOrException() throws CommandSyntaxException {
        final Entity entity = this.entity;
        if (entity instanceof final ServerPlayer serverPlayer) {
            return serverPlayer;
        }
        throw CommandSourceStack.ERROR_NOT_PLAYER.create();
    }
    
    public ServerPlayer getPlayer() {
        final Entity entity = this.entity;
        ServerPlayer serverPlayer2;
        if (entity instanceof final ServerPlayer serverPlayer3) {
            final ServerPlayer serverPlayer = serverPlayer2 = serverPlayer3;
        }
        else {
            serverPlayer2 = null;
        }
        return serverPlayer2;
    }
    
    public boolean isPlayer() {
        return this.entity instanceof ServerPlayer;
    }
    
    public Vec2 getRotation() {
        return this.rotation;
    }
    
    public MinecraftServer getServer() {
        return this.server;
    }
    
    public EntityAnchorArgument.Anchor getAnchor() {
        return this.anchor;
    }
    
    public CommandSigningContext getSigningContext() {
        return this.signingContext;
    }
    
    public TaskChainer getChatMessageChainer() {
        return this.chatMessageChainer;
    }
    
    public boolean shouldFilterMessageTo(final ServerPlayer receiver) {
        final ServerPlayer player = this.getPlayer();
        return receiver != player && ((player != null && player.isTextFilteringEnabled()) || receiver.isTextFilteringEnabled());
    }
    
    public void sendChatMessage(final OutgoingChatMessage message, final boolean shouldFilter, final ChatType.Bound boundChatType) {
        if (!this.silent) {
            final ServerPlayer player = this.getPlayer();
            if (player != null) {
                player.sendChatMessage(message, shouldFilter, boundChatType);
            }
            else {
                this.source.sendSystemMessage(boundChatType.decorate(message.content()));
            }
        }
    }
    
    public void sendSystemMessage(final Component message) {
        if (!this.silent) {
            final ServerPlayer player = this.getPlayer();
            if (player != null) {
                player.sendSystemMessage(message);
            }
            else {
                this.source.sendSystemMessage(message);
            }
        }
    }
    
    public void sendSuccess(final Supplier<Component> messageSupplier, final boolean allowLogging) {
        final boolean flag = this.source.acceptsSuccess() && !this.silent;
        final boolean flag2 = allowLogging && this.source.shouldInformAdmins() && !this.silent;
        if (flag || flag2) {
            final Component component = messageSupplier.get();
            if (flag) {
                this.source.sendSystemMessage(component);
            }
            if (flag2) {
                this.broadcastToAdmins(component);
            }
        }
    }
    
    private void broadcastToAdmins(final Component message) {
        final Component component = Component.translatable("chat.type.admin", this.getDisplayName(), message).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);
        final GameRules gameRules = this.level.getGameRules();
        if (gameRules.get(GameRules.SEND_COMMAND_FEEDBACK)) {
            for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
                if (serverPlayer.commandSource() != this.source && serverPlayer.getBukkitEntity().hasPermission("minecraft.admin.command_feedback")) {
                    serverPlayer.sendSystemMessage(component);
                }
            }
        }
        if (this.source != this.server && gameRules.get(GameRules.LOG_ADMIN_COMMANDS) && !SpigotConfig.silentCommandBlocks) {
            this.server.sendSystemMessage(component);
        }
    }
    
    public void sendFailure(final Component message) {
        this.sendFailure(message, true);
    }
    
    public void sendFailure(final Component message, final boolean withStyle) {
        if (this.source.acceptsFailure() && !this.silent) {
            this.source.sendSystemMessage(withStyle ? Component.empty().append(message).withStyle(ChatFormatting.RED) : message);
        }
    }
    
    @Override
    public CommandResultCallback callback() {
        return this.resultCallback;
    }
    
    @Override
    public Collection<String> getOnlinePlayerNames() {
        final Entity entity = this.entity;
        if (entity instanceof final ServerPlayer sourcePlayer) {
            if (!sourcePlayer.getBukkitEntity().hasPermission("paper.bypass-visibility.tab-completion")) {
                final Object o = this.getServer().getPlayerList().getPlayers().stream().filter(serverPlayer -> sourcePlayer.getBukkitEntity().canSee(serverPlayer.getBukkitEntity())).map(serverPlayer -> serverPlayer.getGameProfile().name()).toList();
                return (Collection<String>)o;
            }
        }
        final Object o = Lists.newArrayList(this.server.getPlayerNames());
        return (Collection<String>)o;
    }
    
    @Override
    public Collection<String> getAllTeams() {
        return this.server.getScoreboard().getTeamNames();
    }
    
    @Override
    public Stream<Identifier> getAvailableSounds() {
        return BuiltInRegistries.SOUND_EVENT.stream().map((Function<? super SoundEvent, ? extends Identifier>)SoundEvent::location);
    }
    
    @Override
    public CompletableFuture<Suggestions> customSuggestion(final CommandContext<?> context) {
        return Suggestions.empty();
    }
    
    @Override
    public CompletableFuture<Suggestions> suggestRegistryElements(final ResourceKey<? extends Registry<?>> registryKey, final ElementSuggestionType type, final SuggestionsBuilder builder, final CommandContext<?> context) {
        if (registryKey == Registries.RECIPE) {
            return SharedSuggestionProvider.suggestResource(this.server.getRecipeManager().getRecipes().stream().map(recipeHolder -> recipeHolder.id().identifier()), builder);
        }
        if (registryKey == Registries.ADVANCEMENT) {
            final Collection<AdvancementHolder> allAdvancements = this.server.getAdvancements().getAllAdvancements();
            return SharedSuggestionProvider.suggestResource(allAdvancements.stream().map((Function<? super AdvancementHolder, ? extends Identifier>)AdvancementHolder::id), builder);
        }
        return this.getLookup(registryKey).map(holderLookup -> {
            this.suggestRegistryElements(holderLookup, type, builder);
            return builder.buildFuture();
        }).orElseGet(Suggestions::empty);
    }
    
    private Optional<? extends HolderLookup<?>> getLookup(final ResourceKey<? extends Registry<?>> registryKey) {
        final Optional<? extends Registry<?>> optional = this.registryAccess().lookup(registryKey);
        return (Optional<? extends HolderLookup<?>>)(optional.isPresent() ? optional : this.server.reloadableRegistries().lookup().lookup(registryKey));
    }
    
    @Override
    public Set<ResourceKey<Level>> levels() {
        return this.server.levelKeys();
    }
    
    @Override
    public RegistryAccess registryAccess() {
        return this.server.registryAccess();
    }
    
    @Override
    public FeatureFlagSet enabledFeatures() {
        return this.level.enabledFeatures();
    }
    
    @Override
    public CommandDispatcher<CommandSourceStack> dispatcher() {
        return this.getServer().getFunctions().getDispatcher();
    }
    
    @Override
    public void handleError(final CommandExceptionType exceptionType, final Message message, final boolean success, final TraceCallbacks tracer) {
        if (tracer != null) {
            tracer.onError(message.getString());
        }
        if (!success) {
            this.sendFailure(ComponentUtils.fromMessage(message));
        }
    }
    
    @Override
    public boolean isSilent() {
        return this.silent;
    }
    
    @Override
    public CommandSourceStack getHandle() {
        return this;
    }
    
    @Override
    public CommandSender getBukkitSender() {
        return this.source.getBukkitSender(this);
    }
    
    static {
        ERROR_NOT_PLAYER = new SimpleCommandExceptionType(Component.translatable("permissions.requires.player"));
        ERROR_NOT_ENTITY = new SimpleCommandExceptionType(Component.translatable("permissions.requires.entity"));
    }
}
