// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.commands;

import com.mojang.brigadier.Message;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.kyori.adventure.text.ComponentBuilder;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import net.minecraft.DefaultUncaughtExceptionHandlerWithName;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import net.minecraft.server.permissions.Permissions;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.PermissionSetSupplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import java.util.Set;
import net.minecraft.commands.synchronization.ArgumentUtils;
import com.mojang.brigadier.AmbiguityConsumer;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import java.util.function.Function;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.stream.Stream;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.HolderLookup;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import org.bukkit.event.player.PlayerCommandSendEvent;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import org.bukkit.entity.Player;
import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent;
import java.util.LinkedHashSet;
import java.util.HashMap;
import net.minecraft.network.protocol.Packet;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.function.Consumer;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import org.bukkit.event.command.UnknownCommandEvent;
import org.spigotmc.SpigotConfig;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.TextComponent;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Util;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.ContextChain;
import org.spigotmc.AsyncCatcher;
import com.mojang.brigadier.context.CommandContextBuilder;
import java.util.function.UnaryOperator;
import com.mojang.brigadier.ParseResults;
import java.util.Iterator;
import java.util.function.Predicate;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.PaperBrigadier;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.server.permissions.PermissionProviderCheck;
import org.bukkit.craftbukkit.command.VanillaCommandWrapper;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import purpur.command.rambar.RamCommand;
import purpur.command.rambar.RamBarCommand;
import purpur.command.tpsbar.TPSBarCommand;
import net.minecraft.server.commands.PublishCommand;
import net.minecraft.server.commands.WhitelistCommand;
import net.minecraft.server.commands.TransferCommand;
import net.minecraft.server.commands.StopCommand;
import net.minecraft.server.commands.SetPlayerIdleTimeoutCommand;
import net.minecraft.server.commands.SaveOnCommand;
import net.minecraft.server.commands.SaveOffCommand;
import net.minecraft.server.commands.SaveAllCommand;
import net.minecraft.server.commands.PerfCommand;
import net.minecraft.server.commands.PardonIpCommand;
import net.minecraft.server.commands.PardonCommand;
import net.minecraft.server.commands.OpCommand;
import net.minecraft.server.commands.DeOpCommands;
import net.minecraft.server.commands.BanPlayerCommands;
import net.minecraft.server.commands.BanListCommands;
import net.minecraft.server.commands.BanIpCommands;
import net.minecraft.server.commands.DebugConfigCommand;
import net.minecraft.server.commands.ServerPackCommand;
import net.minecraft.server.commands.SpawnArmorTrimsCommand;
import net.minecraft.server.commands.WardenSpawnTrackerCommand;
import net.minecraft.server.commands.DebugMobSpawningCommand;
import net.minecraft.server.commands.DebugPathCommand;
import net.minecraft.server.commands.RaidCommand;
import net.minecraft.server.commands.ChaseCommand;
import net.minecraft.SharedConstants;
import net.minecraft.server.commands.WorldBorderCommand;
import net.minecraft.server.commands.WeatherCommand;
import net.minecraft.server.commands.WaypointCommand;
import net.minecraft.server.commands.TriggerCommand;
import net.minecraft.server.commands.TitleCommand;
import net.minecraft.server.commands.TimeCommand;
import net.minecraft.server.commands.TickCommand;
import net.minecraft.gametest.framework.TestCommand;
import net.minecraft.server.commands.TellRawCommand;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.commands.TeamMsgCommand;
import net.minecraft.server.commands.TeamCommand;
import net.minecraft.server.commands.TagCommand;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.commands.StopwatchCommand;
import net.minecraft.server.commands.StopSoundCommand;
import net.minecraft.server.commands.SpreadPlayersCommand;
import net.minecraft.server.commands.SpectateCommand;
import net.minecraft.server.commands.SetWorldSpawnCommand;
import net.minecraft.server.commands.SetSpawnCommand;
import net.minecraft.server.commands.SetBlockCommand;
import net.minecraft.server.commands.VersionCommand;
import net.minecraft.server.commands.SeedCommand;
import net.minecraft.server.commands.ScoreboardCommand;
import net.minecraft.server.commands.ScheduleCommand;
import net.minecraft.server.commands.SayCommand;
import net.minecraft.server.commands.RotateCommand;
import net.minecraft.server.commands.RideCommand;
import net.minecraft.server.commands.ReturnCommand;
import net.minecraft.server.commands.FetchProfileCommand;
import net.minecraft.server.commands.RecipeCommand;
import net.minecraft.server.commands.ReloadCommand;
import net.minecraft.server.commands.RandomCommand;
import net.minecraft.server.commands.PlaySoundCommand;
import net.minecraft.server.commands.PlaceCommand;
import net.minecraft.server.commands.ParticleCommand;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.commands.LootCommand;
import net.minecraft.server.commands.LocateCommand;
import net.minecraft.server.commands.ListPlayersCommand;
import net.minecraft.server.commands.KillCommand;
import net.minecraft.server.commands.KickCommand;
import net.minecraft.server.commands.ItemCommands;
import net.minecraft.server.commands.HelpCommand;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.commands.GameRuleCommand;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.commands.FunctionCommand;
import net.minecraft.server.commands.ForceLoadCommand;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.commands.FillCommand;
import net.minecraft.server.commands.ExperienceCommand;
import net.minecraft.server.commands.EnchantCommand;
import net.minecraft.server.commands.EmoteCommands;
import net.minecraft.server.commands.EffectCommands;
import net.minecraft.server.commands.DifficultyCommand;
import net.minecraft.server.commands.DialogCommand;
import net.minecraft.server.commands.DefaultGameModeCommands;
import net.minecraft.server.commands.DebugCommand;
import net.minecraft.server.commands.DataPackCommand;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.server.commands.DamageCommand;
import net.minecraft.server.commands.CloneCommands;
import net.minecraft.server.commands.ClearInventoryCommands;
import net.minecraft.server.commands.BossBarCommands;
import net.minecraft.server.commands.ExecuteCommand;
import net.minecraft.server.commands.AttributeCommand;
import net.minecraft.server.commands.AdvancementCommands;
import java.util.concurrent.ExecutorService;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import net.minecraft.server.permissions.PermissionCheck;
import org.slf4j.Logger;
import net.minecraft.commands.execution.ExecutionContext;

public class Commands
{
    public static final String COMMAND_PREFIX = "/";
    private static final ThreadLocal<ExecutionContext<CommandSourceStack>> CURRENT_EXECUTION_CONTEXT;
    private static final Logger LOGGER;
    public static final PermissionCheck LEVEL_ALL;
    public static final PermissionCheck LEVEL_MODERATORS;
    public static final PermissionCheck LEVEL_GAMEMASTERS;
    public static final PermissionCheck LEVEL_ADMINS;
    public static final PermissionCheck LEVEL_OWNERS;
    private static final ClientboundCommandsPacket.NodeInspector<CommandSourceStack> COMMAND_NODE_INSPECTOR;
    private final CommandDispatcher<CommandSourceStack> dispatcher;
    public static final ExecutorService COMMAND_SENDING_POOL;
    
    public Commands(final CommandSelection selection, final CommandBuildContext context) {
        this(selection, context, false);
    }
    
    public Commands(final CommandSelection selection, final CommandBuildContext context, final boolean modern) {
        AdvancementCommands.register(this.dispatcher = new CommandDispatcher<CommandSourceStack>());
        AttributeCommand.register(this.dispatcher, context);
        ExecuteCommand.register(this.dispatcher, context);
        BossBarCommands.register(this.dispatcher, context);
        ClearInventoryCommands.register(this.dispatcher, context);
        CloneCommands.register(this.dispatcher, context);
        DamageCommand.register(this.dispatcher, context);
        DataCommands.register(this.dispatcher);
        DataPackCommand.register(this.dispatcher, context);
        DebugCommand.register(this.dispatcher);
        DefaultGameModeCommands.register(this.dispatcher);
        DialogCommand.register(this.dispatcher, context);
        DifficultyCommand.register(this.dispatcher);
        EffectCommands.register(this.dispatcher, context);
        EmoteCommands.register(this.dispatcher);
        EnchantCommand.register(this.dispatcher, context);
        ExperienceCommand.register(this.dispatcher);
        FillCommand.register(this.dispatcher, context);
        FillBiomeCommand.register(this.dispatcher, context);
        ForceLoadCommand.register(this.dispatcher);
        FunctionCommand.register(this.dispatcher);
        GameModeCommand.register(this.dispatcher);
        GameRuleCommand.register(this.dispatcher, context);
        GiveCommand.register(this.dispatcher, context);
        HelpCommand.register(this.dispatcher);
        ItemCommands.register(this.dispatcher, context);
        KickCommand.register(this.dispatcher);
        KillCommand.register(this.dispatcher);
        ListPlayersCommand.register(this.dispatcher);
        LocateCommand.register(this.dispatcher, context);
        LootCommand.register(this.dispatcher, context);
        MsgCommand.register(this.dispatcher);
        ParticleCommand.register(this.dispatcher, context);
        PlaceCommand.register(this.dispatcher);
        PlaySoundCommand.register(this.dispatcher);
        RandomCommand.register(this.dispatcher);
        ReloadCommand.register(this.dispatcher);
        RecipeCommand.register(this.dispatcher);
        FetchProfileCommand.register(this.dispatcher);
        ReturnCommand.register(this.dispatcher);
        RideCommand.register(this.dispatcher);
        RotateCommand.register(this.dispatcher);
        SayCommand.register(this.dispatcher);
        ScheduleCommand.register(this.dispatcher);
        ScoreboardCommand.register(this.dispatcher, context);
        SeedCommand.register(this.dispatcher, selection != CommandSelection.INTEGRATED);
        VersionCommand.register(this.dispatcher, selection != CommandSelection.INTEGRATED);
        SetBlockCommand.register(this.dispatcher, context);
        SetSpawnCommand.register(this.dispatcher);
        SetWorldSpawnCommand.register(this.dispatcher);
        SpectateCommand.register(this.dispatcher);
        SpreadPlayersCommand.register(this.dispatcher);
        StopSoundCommand.register(this.dispatcher);
        StopwatchCommand.register(this.dispatcher);
        SummonCommand.register(this.dispatcher, context);
        TagCommand.register(this.dispatcher);
        TeamCommand.register(this.dispatcher, context);
        TeamMsgCommand.register(this.dispatcher);
        TeleportCommand.register(this.dispatcher);
        TellRawCommand.register(this.dispatcher, context);
        TestCommand.register(this.dispatcher, context);
        TickCommand.register(this.dispatcher);
        TimeCommand.register(this.dispatcher);
        TitleCommand.register(this.dispatcher, context);
        TriggerCommand.register(this.dispatcher);
        WaypointCommand.register(this.dispatcher, context);
        WeatherCommand.register(this.dispatcher);
        WorldBorderCommand.register(this.dispatcher);
        if (SharedConstants.DEBUG_CHASE_COMMAND) {
            ChaseCommand.register(this.dispatcher);
        }
        if (SharedConstants.DEBUG_DEV_COMMANDS || SharedConstants.IS_RUNNING_IN_IDE) {
            RaidCommand.register(this.dispatcher, context);
            DebugPathCommand.register(this.dispatcher);
            DebugMobSpawningCommand.register(this.dispatcher);
            WardenSpawnTrackerCommand.register(this.dispatcher);
            SpawnArmorTrimsCommand.register(this.dispatcher);
            ServerPackCommand.register(this.dispatcher);
            if (selection.includeDedicated) {
                DebugConfigCommand.register(this.dispatcher, context);
            }
        }
        if (selection.includeDedicated) {
            BanIpCommands.register(this.dispatcher);
            BanListCommands.register(this.dispatcher);
            BanPlayerCommands.register(this.dispatcher);
            DeOpCommands.register(this.dispatcher);
            OpCommand.register(this.dispatcher);
            PardonCommand.register(this.dispatcher);
            PardonIpCommand.register(this.dispatcher);
            PerfCommand.register(this.dispatcher);
            SaveAllCommand.register(this.dispatcher);
            SaveOffCommand.register(this.dispatcher);
            SaveOnCommand.register(this.dispatcher);
            SetPlayerIdleTimeoutCommand.register(this.dispatcher);
            StopCommand.register(this.dispatcher);
            TransferCommand.register(this.dispatcher);
            WhitelistCommand.register(this.dispatcher);
        }
        if (selection.includeIntegrated) {
            PublishCommand.register(this.dispatcher);
        }
        TPSBarCommand.register(this.dispatcher);
        RamBarCommand.register(this.dispatcher);
        RamCommand.register(this.dispatcher);
        for (final CommandNode<CommandSourceStack> node : this.dispatcher.getRoot().getChildren()) {
            if (node.getRequirement() == ArgumentBuilder.defaultRequirement()) {
                node.requirement = (Predicate<CommandSourceStack>)(stack -> stack.source == CommandSource.NULL || stack.getBukkitSender().hasPermission(VanillaCommandWrapper.getPermission(node)));
            }
            else {
                final Predicate<CommandSourceStack> requirement = node.getRequirement();
                if (!(requirement instanceof PermissionProviderCheck)) {
                    continue;
                }
                final PermissionProviderCheck<CommandSourceStack> check = (PermissionProviderCheck<CommandSourceStack>)requirement;
                check.vanillaNode().set(node);
            }
        }
        for (CommandNode<CommandSourceStack> node : new ArrayList(this.dispatcher.getRoot().getChildren())) {
            if (modern) {
                this.dispatcher.getRoot().addChild((CommandNode<CommandSourceStack>)PaperBrigadier.copyLiteral("minecraft:" + node.getName(), (LiteralCommandNode<Object>)(LiteralCommandNode)node));
            }
            else {
                CommandNode<CommandSourceStack> flattenedAliasTarget;
                for (flattenedAliasTarget = node; flattenedAliasTarget.getRedirect() != null; flattenedAliasTarget = flattenedAliasTarget.getRedirect()) {}
                this.dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)LiteralArgumentBuilder.literal("minecraft:" + node.getName()).executes((Command<Object>)flattenedAliasTarget.getCommand()).requires(flattenedAliasTarget.getRequirement()).redirect(flattenedAliasTarget));
            }
        }
        this.dispatcher.setConsumer(ExecutionCommandSource.resultConsumer());
    }
    
    public static <S> ParseResults<S> mapSource(final ParseResults<S> parseResults, final UnaryOperator<S> mapper) {
        final CommandContextBuilder<S> context = parseResults.getContext();
        final CommandContextBuilder<S> commandContextBuilder = context.withSource(mapper.apply(context.getSource()));
        return new ParseResults<S>(commandContextBuilder, parseResults.getReader(), parseResults.getExceptions());
    }
    
    public void performPrefixedCommand(final CommandSourceStack source, String command) {
        command = trimOptionalPrefix(command);
        this.performCommand(this.dispatcher.parse(command, source), command);
    }
    
    public static String trimOptionalPrefix(final String command) {
        return command.startsWith("/") ? command.substring(1) : command;
    }
    
    public void performCommand(final ParseResults<CommandSourceStack> parseResults, final String command) {
        this.performCommand(parseResults, command, false);
    }
    
    public void performCommand(final ParseResults<CommandSourceStack> parseResults, final String command, final boolean throwCommandError) {
        AsyncCatcher.catchOp("Cannot perform command async");
        final CommandSourceStack commandSourceStack = parseResults.getContext().getSource();
        final ContextChain<CommandSourceStack> contextChain = finishParsing(parseResults, command, commandSourceStack);
        try {
            if (contextChain != null) {
                executeCommandInContext(commandSourceStack, executionContext -> ExecutionContext.queueInitialCommandExecution(executionContext, command, contextChain, commandSourceStack, CommandResultCallback.EMPTY));
            }
        }
        catch (final Throwable var12) {
            if (throwCommandError) {
                throw var12;
            }
            final MutableComponent mutableComponent = Component.literal((var12.getMessage() == null) ? var12.getClass().getName() : var12.getMessage());
            Commands.LOGGER.error("Command exception: /{}", command, var12);
            if (commandSourceStack.getServer().isDebugging() || Commands.LOGGER.isDebugEnabled()) {
                final StackTraceElement[] stackTrace = var12.getStackTrace();
                for (int i = 0; i < Math.min(stackTrace.length, 3); ++i) {
                    mutableComponent.append("\n\n").append(stackTrace[i].getMethodName()).append("\n ").append(stackTrace[i].getFileName()).append(":").append(String.valueOf(stackTrace[i].getLineNumber()));
                }
            }
            commandSourceStack.sendFailure(Component.translatable("command.failed").withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(mutableComponent))));
            if (SharedConstants.DEBUG_VERBOSE_COMMAND_ERRORS || SharedConstants.IS_RUNNING_IN_IDE) {
                commandSourceStack.sendFailure(Component.literal(Util.describeError(var12)));
                Commands.LOGGER.error("'/{}' threw an exception", command, var12);
            }
        }
    }
    
    private static ContextChain<CommandSourceStack> finishParsing(final ParseResults<CommandSourceStack> parseResults, final String command, final CommandSourceStack source) {
        try {
            validateParseResults(parseResults);
            return ContextChain.tryFlatten(parseResults.getContext().build(command)).orElseThrow(() -> CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(parseResults.getReader()));
        }
        catch (final CommandSyntaxException var7) {
            final TextComponent.Builder builder = net.kyori.adventure.text.Component.text();
            ((ComponentBuilder<C, TextComponent.Builder>)builder).color((TextColor)NamedTextColor.RED).append(((ComponentSerializer<I, net.kyori.adventure.text.Component, Message>)MessageComponentSerializer.message()).deserialize(var7.getRawMessage()));
            if (var7.getInput() != null && var7.getCursor() >= 0) {
                final int min = Math.min(var7.getInput().length(), var7.getCursor());
                final MutableComponent mutableComponent = Component.empty().withStyle(ChatFormatting.GRAY).withStyle(style -> style.withClickEvent(new ClickEvent.SuggestCommand("/" + command)));
                if (min > 10) {
                    mutableComponent.append(CommonComponents.ELLIPSIS);
                }
                mutableComponent.append(var7.getInput().substring(Math.max(0, min - 10), min));
                if (min < var7.getInput().length()) {
                    final Component component = Component.literal(var7.getInput().substring(min)).withStyle(ChatFormatting.RED, ChatFormatting.UNDERLINE);
                    mutableComponent.append(component);
                }
                mutableComponent.append(Component.translatable("command.context.here").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
                ((ComponentBuilder<C, TextComponent.Builder>)builder).append(net.kyori.adventure.text.Component.newline()).append(PaperAdventure.asAdventure(mutableComponent));
            }
            final UnknownCommandEvent event = new UnknownCommandEvent(source, command, SpigotConfig.unknownCommandMessage.isEmpty() ? null : ((ComponentBuilder<net.kyori.adventure.text.Component, B>)builder).build());
            Bukkit.getServer().getPluginManager().callEvent(event);
            if (event.message() != null) {
                source.sendFailure(PaperAdventure.asVanilla(event.message()), false);
            }
            return null;
        }
    }
    
    public static void executeCommandInContext(final CommandSourceStack source, final Consumer<ExecutionContext<CommandSourceStack>> contextConsumer) {
        final ExecutionContext<CommandSourceStack> executionContext = Commands.CURRENT_EXECUTION_CONTEXT.get();
        final boolean flag = executionContext == null;
        if (flag) {
            final GameRules gameRules = source.getLevel().getGameRules();
            final int max = Math.max(1, gameRules.get(GameRules.MAX_COMMAND_SEQUENCE_LENGTH));
            final int i = gameRules.get(GameRules.MAX_COMMAND_FORKS);
            try (final ExecutionContext<CommandSourceStack> executionContext2 = new ExecutionContext<CommandSourceStack>(max, i, null)) {
                Commands.CURRENT_EXECUTION_CONTEXT.set(executionContext2);
                contextConsumer.accept(executionContext2);
                executionContext2.runCommandQueue();
            }
            finally {
                Commands.CURRENT_EXECUTION_CONTEXT.set(null);
            }
        }
        else {
            contextConsumer.accept(executionContext);
        }
    }
    
    public void sendCommands(final ServerPlayer player) {
        if (SpigotConfig.tabComplete < 0) {
            player.connection.send(new ClientboundCommandsPacket((RootCommandNode<S>)new RootCommandNode<Object>(), (ClientboundCommandsPacket.NodeInspector<S>)Commands.COMMAND_NODE_INSPECTOR));
            return;
        }
        final Collection<CommandNode<CommandSourceStack>> commandNodes = new ArrayList<CommandNode<CommandSourceStack>>((Collection<? extends CommandNode<CommandSourceStack>>)this.dispatcher.getRoot().getChildren());
        Commands.COMMAND_SENDING_POOL.execute(() -> this.sendAsync(player, commandNodes));
    }
    
    private void sendAsync(final ServerPlayer player, final Collection<CommandNode<CommandSourceStack>> dispatcherRootChildren) {
        final Map<CommandNode<CommandSourceStack>, CommandNode<CommandSourceStack>> map = new HashMap<CommandNode<CommandSourceStack>, CommandNode<CommandSourceStack>>();
        final RootCommandNode<CommandSourceStack> rootCommandNode = new RootCommandNode<CommandSourceStack>();
        map.put(this.dispatcher.getRoot(), rootCommandNode);
        fillUsableCommands(dispatcherRootChildren, rootCommandNode, player.createCommandSourceStack(), map);
        final Collection<String> bukkit = new LinkedHashSet<String>();
        for (final CommandNode node : rootCommandNode.getChildren()) {
            bukkit.add(node.getName());
        }
        new AsyncPlayerSendCommandsEvent<Object>(player.getBukkitEntity(), rootCommandNode, false).callEvent();
        MinecraftServer.getServer().execute(() -> this.runSync(player, bukkit, rootCommandNode));
    }
    
    private void runSync(final ServerPlayer player, final Collection<String> bukkit, final RootCommandNode<CommandSourceStack> rootCommandNode) {
        new AsyncPlayerSendCommandsEvent<Object>(player.getBukkitEntity(), rootCommandNode, true).callEvent();
        if (PlayerCommandSendEvent.getHandlerList().getRegisteredListeners().length > 0) {
            final PlayerCommandSendEvent event = new PlayerCommandSendEvent(player.getBukkitEntity(), new LinkedHashSet<String>(bukkit));
            event.getPlayer().getServer().getPluginManager().callEvent(event);
            for (final String orig : bukkit) {
                if (!event.getCommands().contains(orig)) {
                    rootCommandNode.removeCommand(orig);
                }
            }
        }
        player.connection.send(new ClientboundCommandsPacket((RootCommandNode<S>)rootCommandNode, (ClientboundCommandsPacket.NodeInspector<S>)Commands.COMMAND_NODE_INSPECTOR));
    }
    
    private static <S> void fillUsableCommands(final Collection<CommandNode<S>> children, final CommandNode<S> current, final S source, final Map<CommandNode<S>, CommandNode<S>> output) {
        for (CommandNode<S> commandNode : children) {
            if (commandNode.clientNode != null) {
                commandNode = commandNode.clientNode;
            }
            if (!SpigotConfig.sendNamespaced && commandNode.getName().contains(":")) {
                continue;
            }
            if (!commandNode.canUse(source)) {
                continue;
            }
            ArgumentBuilder<S, ?> argumentBuilder = commandNode.createBuilder();
            if (argumentBuilder.getRedirect() != null && output.get(argumentBuilder.getRedirect()) == null) {
                final CommandNode<S> redirect = argumentBuilder.getRedirect();
                final LiteralArgumentBuilder<S> builder = LiteralArgumentBuilder.literal(commandNode.getName());
                builder.requires((Predicate<S>)redirect.getRequirement());
                if (redirect.getCommand() != null) {
                    builder.executes((Command<S>)redirect.getCommand());
                }
                for (final CommandNode<S> child : redirect.getChildren()) {
                    builder.then((CommandNode<S>)child);
                }
                argumentBuilder = (ArgumentBuilder<S, ?>)builder;
            }
            if (argumentBuilder.getRedirect() != null) {
                argumentBuilder.redirect(output.get(argumentBuilder.getRedirect()));
            }
            final CommandNode<S> commandNode2 = argumentBuilder.build();
            output.put(commandNode, commandNode2);
            current.addChild(commandNode2);
            if (commandNode.getChildren().isEmpty()) {
                continue;
            }
            fillUsableCommands((Collection<CommandNode<Object>>)commandNode.getChildren(), (CommandNode<Object>)commandNode2, source, (Map<CommandNode<Object>, CommandNode<Object>>)output);
        }
    }
    
    public static LiteralArgumentBuilder<CommandSourceStack> literal(final String name) {
        return LiteralArgumentBuilder.literal(name);
    }
    
    public static <T> RequiredArgumentBuilder<CommandSourceStack, T> argument(final String name, final ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }
    
    public static Predicate<String> createValidator(final ParseFunction parser) {
        return string -> {
            try {
                parser.parse(new StringReader(string));
                return true;
            }
            catch (final CommandSyntaxException var3) {
                return false;
            }
        };
    }
    
    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return this.dispatcher;
    }
    
    public static <S> void validateParseResults(final ParseResults<S> parseResults) throws CommandSyntaxException {
        final CommandSyntaxException parseException = getParseException(parseResults);
        if (parseException != null) {
            throw parseException;
        }
    }
    
    public static <S> CommandSyntaxException getParseException(final ParseResults<S> result) {
        if (!result.getReader().canRead()) {
            return null;
        }
        if (result.getExceptions().size() == 1) {
            return result.getExceptions().values().iterator().next();
        }
        return result.getContext().getRange().isEmpty() ? CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownCommand().createWithContext(result.getReader()) : CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(result.getReader());
    }
    
    public static CommandBuildContext createValidationContext(final HolderLookup.Provider provider) {
        return new CommandBuildContext() {
            @Override
            public FeatureFlagSet enabledFeatures() {
                return FeatureFlags.REGISTRY.allFlags();
            }
            
            @Override
            public Stream<ResourceKey<? extends Registry<?>>> listRegistryKeys() {
                return provider.listRegistryKeys();
            }
            
            @Override
            public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
                return provider.lookup((ResourceKey<? extends Registry<?>>)registryKey).map((Function<? super HolderLookup.RegistryLookup<Object>, ? extends HolderLookup.RegistryLookup<T>>)this::createLookup);
            }
            
            private <T> HolderLookup.RegistryLookup.Delegate<T> createLookup(final HolderLookup.RegistryLookup<T> registryLookup) {
                return new HolderLookup.RegistryLookup.Delegate<T>(this) {
                    @Override
                    public HolderLookup.RegistryLookup<T> parent() {
                        return registryLookup;
                    }
                    
                    @Override
                    public Optional<HolderSet.Named<T>> get(final TagKey<T> tagKey) {
                        return Optional.of(this.getOrThrow(tagKey));
                    }
                    
                    @Override
                    public HolderSet.Named<T> getOrThrow(final TagKey<T> tagKey) {
                        final Optional<HolderSet.Named<T>> optional = this.parent().get(tagKey);
                        return optional.orElseGet(() -> HolderSet.emptyNamed(this.parent(), tagKey));
                    }
                };
            }
        };
    }
    
    public static void validate() {
        final CommandBuildContext commandBuildContext = createValidationContext(VanillaRegistries.createLookup());
        final CommandDispatcher<CommandSourceStack> dispatcher = new Commands(CommandSelection.ALL, commandBuildContext).getDispatcher();
        final RootCommandNode<CommandSourceStack> root = dispatcher.getRoot();
        dispatcher.findAmbiguities((com.mojang.brigadier.AmbiguityConsumer<CommandSourceStack>)((commandNode, commandNode1, commandNode2, collection) -> Commands.LOGGER.warn("Ambiguity between arguments {} and {} with inputs: {}", dispatcher.getPath(commandNode1), dispatcher.getPath(commandNode2), collection)));
        final Set<ArgumentType<?>> set = ArgumentUtils.findUsedArgumentTypes(root);
        final Set<ArgumentType<?>> set2 = set.stream().filter(argumentType -> !ArgumentTypeInfos.isClassRecognized(argumentType.getClass())).collect((Collector<? super Object, ?, Set<ArgumentType<?>>>)Collectors.toSet());
        if (!set2.isEmpty()) {
            Commands.LOGGER.warn("Missing type registration for following arguments:\n {}", set2.stream().map(argumentType -> "\t" + String.valueOf(argumentType)).collect((Collector<? super Object, ?, String>)Collectors.joining(",\n")));
            throw new IllegalStateException("Unregistered argument types");
        }
    }
    
    public static <T extends PermissionSetSupplier> PermissionProviderCheck<T> hasPermission(final PermissionCheck check) {
        return new PermissionProviderCheck<T>(check);
    }
    
    public static CommandSourceStack createCompilationContext(final PermissionSet permissions) {
        return new CommandSourceStack(CommandSource.NULL, Vec3.ZERO, Vec2.ZERO, null, permissions, "", CommonComponents.EMPTY, null, null);
    }
    
    static {
        CURRENT_EXECUTION_CONTEXT = new ThreadLocal<ExecutionContext<CommandSourceStack>>();
        LOGGER = LogUtils.getLogger();
        LEVEL_ALL = PermissionCheck.AlwaysPass.INSTANCE;
        LEVEL_MODERATORS = new PermissionCheck.Require(Permissions.COMMANDS_MODERATOR);
        LEVEL_GAMEMASTERS = new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER);
        LEVEL_ADMINS = new PermissionCheck.Require(Permissions.COMMANDS_ADMIN);
        LEVEL_OWNERS = new PermissionCheck.Require(Permissions.COMMANDS_OWNER);
        COMMAND_NODE_INSPECTOR = new ClientboundCommandsPacket.NodeInspector<CommandSourceStack>() {
            private final CommandSourceStack noPermissionSource = Commands.createCompilationContext(PermissionSet.NO_PERMISSIONS);
            
            @Override
            public Identifier suggestionId(final ArgumentCommandNode<CommandSourceStack, ?> node) {
                final SuggestionProvider<CommandSourceStack> customSuggestions = node.getCustomSuggestions();
                return (customSuggestions != null) ? SuggestionProviders.getName(customSuggestions) : null;
            }
            
            @Override
            public boolean isExecutable(final CommandNode<CommandSourceStack> node) {
                return node.getCommand() != null;
            }
            
            @Override
            public boolean isRestricted(final CommandNode<CommandSourceStack> node) {
                if (node.getRequirement() instanceof RestrictedMarker) {
                    return true;
                }
                final Predicate<CommandSourceStack> requirement = node.getRequirement();
                return !requirement.test(this.noPermissionSource);
            }
        };
        COMMAND_SENDING_POOL = new ThreadPoolExecutor(2, 2, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<Runnable>(), new ThreadFactoryBuilder().setNameFormat("Paper Async Command Builder Thread Pool - %1$d").setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandlerWithName(MinecraftServer.LOGGER)).build(), new ThreadPoolExecutor.DiscardPolicy());
    }
    
    public enum CommandSelection
    {
        ALL(true, true), 
        DEDICATED(false, true), 
        INTEGRATED(true, false);
        
        final boolean includeIntegrated;
        final boolean includeDedicated;
        
        private CommandSelection(final boolean includeIntegrated, final boolean includeDedicated) {
            this.includeIntegrated = includeIntegrated;
            this.includeDedicated = includeDedicated;
        }
    }
    
    @FunctionalInterface
    public interface ParseFunction
    {
        void parse(final StringReader p0) throws CommandSyntaxException;
    }
    
    public interface RestrictedMarker
    {
    }
}
