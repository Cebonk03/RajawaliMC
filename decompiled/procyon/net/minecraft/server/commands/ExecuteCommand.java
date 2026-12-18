// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import net.minecraft.commands.arguments.item.FunctionArgument;
import net.minecraft.commands.execution.CustomModifierExecutor;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.Message;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.commands.arguments.HeightmapTypeArgument;
import net.minecraft.core.SectionPos;
import net.minecraft.commands.arguments.coordinates.RotationArgument;
import com.google.common.collect.Lists;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.arguments.coordinates.SwizzleArgument;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntTag;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.commands.arguments.blocks.BlockPredicateArgument;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemPredicateArgument;
import net.minecraft.commands.arguments.SlotsArgument;
import net.minecraft.commands.arguments.RangeArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.server.commands.data.DataCommands;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.Attackable;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.commands.execution.tasks.BuildContexts;
import net.minecraft.commands.execution.EntryAction;
import net.minecraft.commands.execution.tasks.IsolatedCall;
import net.minecraft.commands.execution.tasks.FallthroughTask;
import net.minecraft.commands.execution.tasks.CallFunction;
import net.minecraft.commands.FunctionInstantiationException;
import net.minecraft.commands.functions.InstantiatedFunction;
import java.util.ArrayList;
import net.minecraft.commands.ExecutionCommandSource;
import net.minecraft.commands.execution.ChainModifiers;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.execution.ExecutionControl;
import com.mojang.brigadier.context.ContextChain;
import java.util.function.IntPredicate;
import net.minecraft.world.entity.EntityType;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.List;
import com.mojang.brigadier.RedirectModifier;
import net.minecraft.world.entity.Entity;
import java.util.function.Function;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.ProblemReporter;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.OptionalInt;
import java.util.Collections;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.core.Holder;
import net.minecraft.world.Stopwatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Stopwatches;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.commands.arguments.ObjectiveArgument;
import net.minecraft.commands.arguments.ScoreHolderArgument;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.Command;
import net.minecraft.world.Container;
import net.minecraft.world.entity.SlotAccess;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.world.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.world.inventory.SlotRange;
import net.minecraft.world.entity.SlotProvider;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.Tag;
import java.util.function.IntFunction;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.server.commands.data.DataAccessor;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.world.scores.ScoreAccess;
import java.util.Iterator;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.commands.CommandResultCallback;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreHolder;
import java.util.Collection;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import org.slf4j.Logger;

public class ExecuteCommand
{
    private static final Logger LOGGER;
    private static final int MAX_TEST_AREA = 32768;
    private static final Dynamic2CommandExceptionType ERROR_AREA_TOO_LARGE;
    private static final SimpleCommandExceptionType ERROR_CONDITIONAL_FAILED;
    private static final DynamicCommandExceptionType ERROR_CONDITIONAL_FAILED_COUNT;
    @VisibleForTesting
    public static final Dynamic2CommandExceptionType ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: ldc             "execute"
        //     3: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //     6: getstatic       net/minecraft/commands/Commands.LEVEL_GAMEMASTERS:Lnet/minecraft/server/permissions/PermissionCheck;
        //     9: invokestatic    net/minecraft/commands/Commands.hasPermission:(Lnet/minecraft/server/permissions/PermissionCheck;)Lnet/minecraft/server/permissions/PermissionProviderCheck;
        //    12: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.requires:(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    15: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    18: invokevirtual   com/mojang/brigadier/CommandDispatcher.register:(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;
        //    21: astore_2        /* literalCommandNode */
        //    22: aload_0         /* dispatcher */
        //    23: ldc             "execute"
        //    25: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    28: getstatic       net/minecraft/commands/Commands.LEVEL_GAMEMASTERS:Lnet/minecraft/server/permissions/PermissionCheck;
        //    31: invokestatic    net/minecraft/commands/Commands.hasPermission:(Lnet/minecraft/server/permissions/PermissionCheck;)Lnet/minecraft/server/permissions/PermissionProviderCheck;
        //    34: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.requires:(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    37: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    40: ldc             "run"
        //    42: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    45: aload_0         /* dispatcher */
        //    46: invokevirtual   com/mojang/brigadier/CommandDispatcher.getRoot:()Lcom/mojang/brigadier/tree/RootCommandNode;
        //    49: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    52: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    55: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    58: aload_2         /* literalCommandNode */
        //    59: ldc             "if"
        //    61: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    64: iconst_1       
        //    65: aload_1         /* buildContext */
        //    66: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditionals:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;ZLnet/minecraft/commands/CommandBuildContext;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    69: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    72: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    75: aload_2         /* literalCommandNode */
        //    76: ldc             "unless"
        //    78: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    81: iconst_0       
        //    82: aload_1         /* buildContext */
        //    83: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditionals:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;ZLnet/minecraft/commands/CommandBuildContext;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    86: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    89: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    92: ldc             "as"
        //    94: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    97: ldc             "targets"
        //    99: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   102: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   105: aload_2         /* literalCommandNode */
        //   106: invokedynamic   BootstrapMethod #0, apply:()Lcom/mojang/brigadier/RedirectModifier;
        //   111: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   114: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   117: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   120: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   123: ldc             "at"
        //   125: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   128: ldc             "targets"
        //   130: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   133: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   136: aload_2         /* literalCommandNode */
        //   137: invokedynamic   BootstrapMethod #1, apply:()Lcom/mojang/brigadier/RedirectModifier;
        //   142: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   145: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   148: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   151: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   154: ldc             "store"
        //   156: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   159: aload_2         /* literalCommandNode */
        //   160: ldc             "result"
        //   162: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   165: iconst_1       
        //   166: invokestatic    net/minecraft/server/commands/ExecuteCommand.wrapStores:(Lcom/mojang/brigadier/tree/LiteralCommandNode;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;Z)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   169: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   172: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   175: aload_2         /* literalCommandNode */
        //   176: ldc             "success"
        //   178: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   181: iconst_0       
        //   182: invokestatic    net/minecraft/server/commands/ExecuteCommand.wrapStores:(Lcom/mojang/brigadier/tree/LiteralCommandNode;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;Z)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   185: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   188: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   191: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   194: ldc             "positioned"
        //   196: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   199: ldc             "pos"
        //   201: invokestatic    net/minecraft/commands/arguments/coordinates/Vec3Argument.vec3:()Lnet/minecraft/commands/arguments/coordinates/Vec3Argument;
        //   204: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   207: aload_2         /* literalCommandNode */
        //   208: invokedynamic   BootstrapMethod #2, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   213: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   216: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   219: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   222: ldc             "as"
        //   224: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   227: ldc             "targets"
        //   229: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   232: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   235: aload_2         /* literalCommandNode */
        //   236: invokedynamic   BootstrapMethod #3, apply:()Lcom/mojang/brigadier/RedirectModifier;
        //   241: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   244: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   247: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   250: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   253: ldc_w           "over"
        //   256: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   259: ldc_w           "heightmap"
        //   262: invokestatic    net/minecraft/commands/arguments/HeightmapTypeArgument.heightmap:()Lnet/minecraft/commands/arguments/HeightmapTypeArgument;
        //   265: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   268: aload_2         /* literalCommandNode */
        //   269: invokedynamic   BootstrapMethod #4, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   274: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   277: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   280: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   283: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   286: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   289: ldc_w           "rotated"
        //   292: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   295: ldc_w           "rot"
        //   298: invokestatic    net/minecraft/commands/arguments/coordinates/RotationArgument.rotation:()Lnet/minecraft/commands/arguments/coordinates/RotationArgument;
        //   301: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   304: aload_2         /* literalCommandNode */
        //   305: invokedynamic   BootstrapMethod #5, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   310: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   313: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   316: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   319: ldc             "as"
        //   321: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   324: ldc             "targets"
        //   326: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   329: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   332: aload_2         /* literalCommandNode */
        //   333: invokedynamic   BootstrapMethod #6, apply:()Lcom/mojang/brigadier/RedirectModifier;
        //   338: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   341: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   344: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   347: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   350: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   353: ldc_w           "facing"
        //   356: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   359: ldc_w           "entity"
        //   362: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   365: ldc             "targets"
        //   367: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   370: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   373: ldc_w           "anchor"
        //   376: invokestatic    net/minecraft/commands/arguments/EntityAnchorArgument.anchor:()Lnet/minecraft/commands/arguments/EntityAnchorArgument;
        //   379: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   382: aload_2         /* literalCommandNode */
        //   383: invokedynamic   BootstrapMethod #7, apply:()Lcom/mojang/brigadier/RedirectModifier;
        //   388: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   391: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   394: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   397: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   400: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   403: ldc             "pos"
        //   405: invokestatic    net/minecraft/commands/arguments/coordinates/Vec3Argument.vec3:()Lnet/minecraft/commands/arguments/coordinates/Vec3Argument;
        //   408: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   411: aload_2         /* literalCommandNode */
        //   412: invokedynamic   BootstrapMethod #8, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   417: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   420: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   423: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   426: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   429: ldc_w           "align"
        //   432: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   435: ldc_w           "axes"
        //   438: invokestatic    net/minecraft/commands/arguments/coordinates/SwizzleArgument.swizzle:()Lnet/minecraft/commands/arguments/coordinates/SwizzleArgument;
        //   441: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   444: aload_2         /* literalCommandNode */
        //   445: invokedynamic   BootstrapMethod #9, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   450: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   453: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   456: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   459: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   462: ldc_w           "anchored"
        //   465: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   468: ldc_w           "anchor"
        //   471: invokestatic    net/minecraft/commands/arguments/EntityAnchorArgument.anchor:()Lnet/minecraft/commands/arguments/EntityAnchorArgument;
        //   474: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   477: aload_2         /* literalCommandNode */
        //   478: invokedynamic   BootstrapMethod #10, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   483: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   486: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   489: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   492: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   495: ldc_w           "in"
        //   498: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   501: ldc_w           "dimension"
        //   504: invokestatic    net/minecraft/commands/arguments/DimensionArgument.dimension:()Lnet/minecraft/commands/arguments/DimensionArgument;
        //   507: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   510: aload_2         /* literalCommandNode */
        //   511: invokedynamic   BootstrapMethod #11, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   516: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   519: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   522: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   525: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   528: ldc_w           "summon"
        //   531: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   534: ldc_w           "entity"
        //   537: aload_1         /* buildContext */
        //   538: getstatic       net/minecraft/core/registries/Registries.ENTITY_TYPE:Lnet/minecraft/resources/ResourceKey;
        //   541: invokestatic    net/minecraft/commands/arguments/ResourceArgument.resource:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceArgument;
        //   544: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   547: getstatic       net/minecraft/commands/synchronization/SuggestionProviders.SUMMONABLE_ENTITIES:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   550: invokestatic    net/minecraft/commands/synchronization/SuggestionProviders.cast:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   553: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   556: aload_2         /* literalCommandNode */
        //   557: invokedynamic   BootstrapMethod #12, apply:()Lcom/mojang/brigadier/SingleRedirectModifier;
        //   562: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   565: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   568: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   571: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   574: aload_2         /* literalCommandNode */
        //   575: ldc_w           "on"
        //   578: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   581: invokestatic    net/minecraft/server/commands/ExecuteCommand.createRelationOperations:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   584: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   587: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   590: invokevirtual   com/mojang/brigadier/CommandDispatcher.register:(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;
        //   593: pop            
        //   594: return         
        //    Signature:
        //  (Lcom/mojang/brigadier/CommandDispatcher<Lnet/minecraft/commands/CommandSourceStack;>;Lnet/minecraft/commands/CommandBuildContext;)V
        // 
        // The error that occurred was:
        // 
        // java.lang.UnsupportedOperationException: The requested operation is not supported.
        //     at com.strobel.util.ContractUtils.unsupported(ContractUtils.java:27)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:284)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:279)
        //     at com.strobel.assembler.metadata.TypeReference.makeGenericType(TypeReference.java:154)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:267)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.TypeDefinition.accept(TypeDefinition.java:189)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitMethod(TypeSubstitutionVisitor.java:324)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2586)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:344)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> wrapStores(final LiteralCommandNode<CommandSourceStack> parent, final LiteralArgumentBuilder<CommandSourceStack> literal, final boolean storingResult) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: ldc_w           "score"
        //     4: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //     7: ldc             "targets"
        //     9: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolders:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //    12: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    15: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //    18: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    21: ldc_w           "objective"
        //    24: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //    27: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    30: aload_0         /* parent */
        //    31: iload_2         /* storingResult */
        //    32: invokedynamic   BootstrapMethod #13, apply:(Z)Lcom/mojang/brigadier/SingleRedirectModifier;
        //    37: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    40: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    43: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    46: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    49: pop            
        //    50: aload_1         /* literal */
        //    51: ldc_w           "bossbar"
        //    54: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    57: ldc_w           "id"
        //    60: invokestatic    net/minecraft/commands/arguments/IdentifierArgument.id:()Lnet/minecraft/commands/arguments/IdentifierArgument;
        //    63: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    66: getstatic       net/minecraft/server/commands/BossBarCommands.SUGGEST_BOSS_BAR:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //    69: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    72: ldc_w           "value"
        //    75: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    78: aload_0         /* parent */
        //    79: iload_2         /* storingResult */
        //    80: invokedynamic   BootstrapMethod #14, apply:(Z)Lcom/mojang/brigadier/SingleRedirectModifier;
        //    85: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    88: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    91: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    94: ldc_w           "max"
        //    97: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   100: aload_0         /* parent */
        //   101: iload_2         /* storingResult */
        //   102: invokedynamic   BootstrapMethod #15, apply:(Z)Lcom/mojang/brigadier/SingleRedirectModifier;
        //   107: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.redirect:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/SingleRedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   110: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   113: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   116: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   119: pop            
        //   120: getstatic       net/minecraft/server/commands/data/DataCommands.TARGET_PROVIDERS:Ljava/util/List;
        //   123: invokeinterface java/util/List.iterator:()Ljava/util/Iterator;
        //   128: astore_3       
        //   129: aload_3        
        //   130: invokeinterface java/util/Iterator.hasNext:()Z
        //   135: ifeq            170
        //   138: aload_3        
        //   139: invokeinterface java/util/Iterator.next:()Ljava/lang/Object;
        //   144: checkcast       Lnet/minecraft/server/commands/data/DataCommands$DataProvider;
        //   147: astore          dataProvider
        //   149: aload           dataProvider
        //   151: aload_1         /* literal */
        //   152: aload_0         /* parent */
        //   153: aload           dataProvider
        //   155: iload_2         /* storingResult */
        //   156: invokedynamic   BootstrapMethod #16, apply:(Lcom/mojang/brigadier/tree/LiteralCommandNode;Lnet/minecraft/server/commands/data/DataCommands$DataProvider;Z)Ljava/util/function/Function;
        //   161: invokeinterface net/minecraft/server/commands/data/DataCommands$DataProvider.wrap:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Ljava/util/function/Function;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   166: pop            
        //   167: goto            129
        //   170: aload_1         /* literal */
        //   171: areturn        
        //    Signature:
        //  (Lcom/mojang/brigadier/tree/LiteralCommandNode<Lnet/minecraft/commands/CommandSourceStack;>;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;>;Z)Lcom/mojang/brigadier/builder/ArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;*>;
        //    StackMapTable: 00 02 FC 00 81 07 01 DA FA 00 28
        // 
        // The error that occurred was:
        // 
        // java.lang.UnsupportedOperationException: The requested operation is not supported.
        //     at com.strobel.util.ContractUtils.unsupported(ContractUtils.java:27)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:284)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:279)
        //     at com.strobel.assembler.metadata.TypeReference.makeGenericType(TypeReference.java:154)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:267)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.TypeDefinition.accept(TypeDefinition.java:189)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitMethod(TypeSubstitutionVisitor.java:324)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2586)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2715)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1646)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1733)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2715)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:344)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private static CommandSourceStack storeValue(final CommandSourceStack source, final Collection<ScoreHolder> targets, final Objective objective, final boolean storingResult) {
        final Scoreboard scoreboard = source.getServer().getScoreboard();
        return source.withCallback((success, result) -> {
            targets.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ScoreHolder scoreHolder = iterator.next();
                final ScoreAccess playerScore = scoreboard.getOrCreatePlayerScore(scoreHolder, objective);
                final int i = storingResult ? result : (success ? 1 : 0);
                playerScore.set(i);
            }
        }, CommandResultCallback::chain);
    }
    
    private static CommandSourceStack storeValue(final CommandSourceStack source, final CustomBossEvent bar, final boolean storingValue, final boolean storingResult) {
        return source.withCallback((success, result) -> {
            final int i = storingResult ? result : (success ? 1 : 0);
            if (storingValue) {
                bar.setValue(i);
            }
            else {
                bar.setMax(i);
            }
        }, CommandResultCallback::chain);
    }
    
    private static CommandSourceStack storeData(final CommandSourceStack source, final DataAccessor accessor, final NbtPathArgument.NbtPath path, final IntFunction<Tag> tagConverter, final boolean storingResult) {
        return source.withCallback((success, result) -> {
            try {
                final CompoundTag data = accessor.getData();
                final int i = storingResult ? result : (success ? 1 : 0);
                path.set(data, tagConverter.apply(i));
                accessor.setData(data);
            }
            catch (final CommandSyntaxException ex) {}
        }, CommandResultCallback::chain);
    }
    
    private static boolean isChunkLoaded(final ServerLevel level, final BlockPos pos) {
        final ChunkPos chunkPos = new ChunkPos(pos);
        final LevelChunk chunkNow = level.getChunkSource().getChunkNow(chunkPos.x, chunkPos.z);
        return chunkNow != null && chunkNow.getFullStatus() == FullChunkStatus.ENTITY_TICKING && level.areEntitiesLoaded(chunkPos.toLong());
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> addConditionals(final CommandNode<CommandSourceStack> parent, final LiteralArgumentBuilder<CommandSourceStack> literal, final boolean isIf, final CommandBuildContext buildContext) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: ldc_w           "block"
        //     4: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //     7: ldc             "pos"
        //     9: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //    12: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    15: aload_0         /* parent */
        //    16: ldc_w           "block"
        //    19: aload_3         /* buildContext */
        //    20: invokestatic    net/minecraft/commands/arguments/blocks/BlockPredicateArgument.blockPredicate:(Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/arguments/blocks/BlockPredicateArgument;
        //    23: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    26: iload_2         /* isIf */
        //    27: invokedynamic   BootstrapMethod #21, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //    32: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    35: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    38: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    41: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    44: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    47: ldc_w           "biome"
        //    50: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    53: ldc             "pos"
        //    55: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //    58: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    61: aload_0         /* parent */
        //    62: ldc_w           "biome"
        //    65: aload_3         /* buildContext */
        //    66: getstatic       net/minecraft/core/registries/Registries.BIOME:Lnet/minecraft/resources/ResourceKey;
        //    69: invokestatic    net/minecraft/commands/arguments/ResourceOrTagArgument.resourceOrTag:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceOrTagArgument;
        //    72: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    75: iload_2         /* isIf */
        //    76: invokedynamic   BootstrapMethod #22, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //    81: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    84: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    87: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    90: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    93: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    96: ldc_w           "loaded"
        //    99: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   102: aload_0         /* parent */
        //   103: ldc             "pos"
        //   105: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //   108: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   111: iload_2         /* isIf */
        //   112: invokedynamic   BootstrapMethod #23, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   117: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   120: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   123: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   126: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   129: ldc_w           "dimension"
        //   132: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   135: aload_0         /* parent */
        //   136: ldc_w           "dimension"
        //   139: invokestatic    net/minecraft/commands/arguments/DimensionArgument.dimension:()Lnet/minecraft/commands/arguments/DimensionArgument;
        //   142: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   145: iload_2         /* isIf */
        //   146: invokedynamic   BootstrapMethod #24, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   151: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   154: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   157: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   160: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   163: ldc_w           "score"
        //   166: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   169: ldc_w           "target"
        //   172: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   175: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   178: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   181: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   184: ldc_w           "targetObjective"
        //   187: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   190: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   193: ldc_w           "="
        //   196: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   199: ldc_w           "source"
        //   202: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   205: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   208: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   211: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   214: aload_0         /* parent */
        //   215: ldc_w           "sourceObjective"
        //   218: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   221: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   224: iload_2         /* isIf */
        //   225: invokedynamic   BootstrapMethod #25, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   230: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   233: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   236: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   239: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   242: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   245: ldc_w           "<"
        //   248: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   251: ldc_w           "source"
        //   254: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   257: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   260: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   263: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   266: aload_0         /* parent */
        //   267: ldc_w           "sourceObjective"
        //   270: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   273: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   276: iload_2         /* isIf */
        //   277: invokedynamic   BootstrapMethod #26, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   282: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   285: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   288: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   291: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   294: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   297: ldc_w           "<="
        //   300: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   303: ldc_w           "source"
        //   306: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   309: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   312: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   315: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   318: aload_0         /* parent */
        //   319: ldc_w           "sourceObjective"
        //   322: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   325: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   328: iload_2         /* isIf */
        //   329: invokedynamic   BootstrapMethod #27, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   334: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   337: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   340: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   343: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   346: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   349: ldc_w           ">"
        //   352: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   355: ldc_w           "source"
        //   358: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   361: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   364: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   367: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   370: aload_0         /* parent */
        //   371: ldc_w           "sourceObjective"
        //   374: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   377: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   380: iload_2         /* isIf */
        //   381: invokedynamic   BootstrapMethod #28, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   386: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   389: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   392: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   395: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   398: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   401: ldc_w           ">="
        //   404: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   407: ldc_w           "source"
        //   410: invokestatic    net/minecraft/commands/arguments/ScoreHolderArgument.scoreHolder:()Lnet/minecraft/commands/arguments/ScoreHolderArgument;
        //   413: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   416: getstatic       net/minecraft/commands/arguments/ScoreHolderArgument.SUGGEST_SCORE_HOLDERS:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   419: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   422: aload_0         /* parent */
        //   423: ldc_w           "sourceObjective"
        //   426: invokestatic    net/minecraft/commands/arguments/ObjectiveArgument.objective:()Lnet/minecraft/commands/arguments/ObjectiveArgument;
        //   429: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   432: iload_2         /* isIf */
        //   433: invokedynamic   BootstrapMethod #29, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   438: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   441: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   444: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   447: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   450: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   453: ldc_w           "matches"
        //   456: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   459: aload_0         /* parent */
        //   460: ldc_w           "range"
        //   463: invokestatic    net/minecraft/commands/arguments/RangeArgument.intRange:()Lnet/minecraft/commands/arguments/RangeArgument$Ints;
        //   466: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   469: iload_2         /* isIf */
        //   470: invokedynamic   BootstrapMethod #30, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   475: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   478: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   481: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   484: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   487: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   490: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   493: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   496: ldc_w           "blocks"
        //   499: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   502: ldc_w           "start"
        //   505: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //   508: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   511: ldc_w           "end"
        //   514: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //   517: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   520: ldc_w           "destination"
        //   523: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //   526: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   529: aload_0         /* parent */
        //   530: ldc_w           "all"
        //   533: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   536: iload_2         /* isIf */
        //   537: iconst_0       
        //   538: invokestatic    net/minecraft/server/commands/ExecuteCommand.addIfBlocksConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZZ)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   541: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   544: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   547: aload_0         /* parent */
        //   548: ldc_w           "masked"
        //   551: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   554: iload_2         /* isIf */
        //   555: iconst_1       
        //   556: invokestatic    net/minecraft/server/commands/ExecuteCommand.addIfBlocksConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZZ)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   559: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   562: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   565: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   568: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   571: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   574: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   577: ldc_w           "entity"
        //   580: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   583: ldc_w           "entities"
        //   586: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   589: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   592: aload_0         /* parent */
        //   593: iload_2         /* isIf */
        //   594: invokedynamic   BootstrapMethod #31, apply:(Z)Lcom/mojang/brigadier/RedirectModifier;
        //   599: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   602: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   605: iload_2         /* isIf */
        //   606: invokedynamic   BootstrapMethod #32, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;
        //   611: invokestatic    net/minecraft/server/commands/ExecuteCommand.createNumericConditionalHandler:(ZLnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;)Lcom/mojang/brigadier/Command;
        //   614: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   617: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   620: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   623: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   626: ldc_w           "predicate"
        //   629: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   632: aload_0         /* parent */
        //   633: ldc_w           "predicate"
        //   636: aload_3         /* buildContext */
        //   637: invokestatic    net/minecraft/commands/arguments/ResourceOrIdArgument.lootPredicate:(Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/arguments/ResourceOrIdArgument$LootPredicateArgument;
        //   640: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   643: iload_2         /* isIf */
        //   644: invokedynamic   BootstrapMethod #33, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   649: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   652: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   655: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   658: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   661: ldc_w           "function"
        //   664: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   667: ldc_w           "name"
        //   670: invokestatic    net/minecraft/commands/arguments/item/FunctionArgument.functions:()Lnet/minecraft/commands/arguments/item/FunctionArgument;
        //   673: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   676: getstatic       net/minecraft/server/commands/FunctionCommand.SUGGEST_FUNCTION:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   679: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   682: aload_0         /* parent */
        //   683: new             Lnet/minecraft/server/commands/ExecuteCommand$ExecuteIfFunctionCustomModifier;
        //   686: dup            
        //   687: iload_2         /* isIf */
        //   688: invokespecial   net/minecraft/server/commands/ExecuteCommand$ExecuteIfFunctionCustomModifier.<init>:(Z)V
        //   691: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   694: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   697: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   700: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   703: ldc_w           "items"
        //   706: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   709: ldc_w           "entity"
        //   712: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   715: ldc_w           "entities"
        //   718: invokestatic    net/minecraft/commands/arguments/EntityArgument.entities:()Lnet/minecraft/commands/arguments/EntityArgument;
        //   721: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   724: ldc_w           "slots"
        //   727: invokestatic    net/minecraft/commands/arguments/SlotsArgument.slots:()Lnet/minecraft/commands/arguments/SlotsArgument;
        //   730: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   733: ldc_w           "item_predicate"
        //   736: aload_3         /* buildContext */
        //   737: invokestatic    net/minecraft/commands/arguments/item/ItemPredicateArgument.itemPredicate:(Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/arguments/item/ItemPredicateArgument;
        //   740: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   743: aload_0         /* parent */
        //   744: iload_2         /* isIf */
        //   745: invokedynamic   BootstrapMethod #34, apply:(Z)Lcom/mojang/brigadier/RedirectModifier;
        //   750: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   753: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   756: iload_2         /* isIf */
        //   757: invokedynamic   BootstrapMethod #35, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;
        //   762: invokestatic    net/minecraft/server/commands/ExecuteCommand.createNumericConditionalHandler:(ZLnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;)Lcom/mojang/brigadier/Command;
        //   765: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   768: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   771: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   774: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   777: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   780: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   783: ldc_w           "block"
        //   786: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   789: ldc             "pos"
        //   791: invokestatic    net/minecraft/commands/arguments/coordinates/BlockPosArgument.blockPos:()Lnet/minecraft/commands/arguments/coordinates/BlockPosArgument;
        //   794: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   797: ldc_w           "slots"
        //   800: invokestatic    net/minecraft/commands/arguments/SlotsArgument.slots:()Lnet/minecraft/commands/arguments/SlotsArgument;
        //   803: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   806: ldc_w           "item_predicate"
        //   809: aload_3         /* buildContext */
        //   810: invokestatic    net/minecraft/commands/arguments/item/ItemPredicateArgument.itemPredicate:(Lnet/minecraft/commands/CommandBuildContext;)Lnet/minecraft/commands/arguments/item/ItemPredicateArgument;
        //   813: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   816: aload_0         /* parent */
        //   817: iload_2         /* isIf */
        //   818: invokedynamic   BootstrapMethod #36, apply:(Z)Lcom/mojang/brigadier/RedirectModifier;
        //   823: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   826: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   829: iload_2         /* isIf */
        //   830: invokedynamic   BootstrapMethod #37, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;
        //   835: invokestatic    net/minecraft/server/commands/ExecuteCommand.createNumericConditionalHandler:(ZLnet/minecraft/server/commands/ExecuteCommand$CommandNumericPredicate;)Lcom/mojang/brigadier/Command;
        //   838: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   841: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   844: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   847: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   850: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   853: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   856: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   859: ldc_w           "stopwatch"
        //   862: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   865: ldc_w           "id"
        //   868: invokestatic    net/minecraft/commands/arguments/IdentifierArgument.id:()Lnet/minecraft/commands/arguments/IdentifierArgument;
        //   871: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   874: getstatic       net/minecraft/server/commands/StopwatchCommand.SUGGEST_STOPWATCHES:Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   877: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   880: aload_0         /* parent */
        //   881: ldc_w           "range"
        //   884: invokestatic    net/minecraft/commands/arguments/RangeArgument.floatRange:()Lnet/minecraft/commands/arguments/RangeArgument$Floats;
        //   887: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   890: iload_2         /* isIf */
        //   891: invokedynamic   BootstrapMethod #38, test:()Lnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;
        //   896: invokestatic    net/minecraft/server/commands/ExecuteCommand.addConditional:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/builder/ArgumentBuilder;ZLnet/minecraft/server/commands/ExecuteCommand$CommandPredicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   899: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   902: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   905: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   908: pop            
        //   909: getstatic       net/minecraft/server/commands/data/DataCommands.SOURCE_PROVIDERS:Ljava/util/List;
        //   912: invokeinterface java/util/List.iterator:()Ljava/util/Iterator;
        //   917: astore          4
        //   919: aload           4
        //   921: invokeinterface java/util/Iterator.hasNext:()Z
        //   926: ifeq            971
        //   929: aload           4
        //   931: invokeinterface java/util/Iterator.next:()Ljava/lang/Object;
        //   936: checkcast       Lnet/minecraft/server/commands/data/DataCommands$DataProvider;
        //   939: astore          dataProvider
        //   941: aload_1         /* literal */
        //   942: aload           dataProvider
        //   944: ldc_w           "data"
        //   947: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   950: aload_0         /* parent */
        //   951: iload_2         /* isIf */
        //   952: aload           dataProvider
        //   954: invokedynamic   BootstrapMethod #39, apply:(Lcom/mojang/brigadier/tree/CommandNode;ZLnet/minecraft/server/commands/data/DataCommands$DataProvider;)Ljava/util/function/Function;
        //   959: invokeinterface net/minecraft/server/commands/data/DataCommands$DataProvider.wrap:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Ljava/util/function/Function;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   964: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   967: pop            
        //   968: goto            919
        //   971: aload_1         /* literal */
        //   972: areturn        
        //    Signature:
        //  (Lcom/mojang/brigadier/tree/CommandNode<Lnet/minecraft/commands/CommandSourceStack;>;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;>;ZLnet/minecraft/commands/CommandBuildContext;)Lcom/mojang/brigadier/builder/ArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;*>;
        //    StackMapTable: 00 02 FC 03 97 07 01 DA FA 00 33
        // 
        // The error that occurred was:
        // 
        // java.lang.UnsupportedOperationException: The requested operation is not supported.
        //     at com.strobel.util.ContractUtils.unsupported(ContractUtils.java:27)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:284)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:279)
        //     at com.strobel.assembler.metadata.TypeReference.makeGenericType(TypeReference.java:154)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:267)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.TypeDefinition.accept(TypeDefinition.java:189)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitMethod(TypeSubstitutionVisitor.java:324)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2586)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2715)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2535)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:892)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:109)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private static int countItems(final Iterable<? extends SlotProvider> targets, final SlotRange slotRange, final Predicate<ItemStack> filter) {
        int i = 0;
        for (final SlotProvider slotProvider : targets) {
            final IntList list = slotRange.slots();
            for (int i2 = 0; i2 < list.size(); ++i2) {
                final int _int = list.getInt(i2);
                final SlotAccess slot = slotProvider.getSlot(_int);
                if (slot != null) {
                    final ItemStack itemStack = slot.get();
                    if (filter.test(itemStack)) {
                        i += itemStack.getCount();
                    }
                }
            }
        }
        return i;
    }
    
    private static int countItems(final CommandSourceStack source, final BlockPos pos, final SlotRange slotRange, final Predicate<ItemStack> filter) throws CommandSyntaxException {
        int i = 0;
        final Container container = ItemCommands.getContainer(source, pos, ItemCommands.ERROR_SOURCE_NOT_A_CONTAINER);
        final int containerSize = container.getContainerSize();
        final IntList list = slotRange.slots();
        for (int i2 = 0; i2 < list.size(); ++i2) {
            final int _int = list.getInt(i2);
            if (_int >= 0 && _int < containerSize) {
                final ItemStack item = container.getItem(_int);
                if (filter.test(item)) {
                    i += item.getCount();
                }
            }
        }
        return i;
    }
    
    private static Command<CommandSourceStack> createNumericConditionalHandler(final boolean isIf, final CommandNumericPredicate predicate) {
        return isIf ? (context -> {
            final int i = predicate.test(context);
            if (i > 0) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", i), false);
                return i;
            }
            else {
                throw ExecuteCommand.ERROR_CONDITIONAL_FAILED.create();
            }
        }) : (context -> {
            final int j = predicate.test(context);
            if (j == 0) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
                return 1;
            }
            else {
                throw ExecuteCommand.ERROR_CONDITIONAL_FAILED_COUNT.create(j);
            }
        });
    }
    
    private static int checkMatchingData(final DataAccessor accessor, final NbtPathArgument.NbtPath path) throws CommandSyntaxException {
        return path.countMatching(accessor.getData());
    }
    
    private static boolean checkScore(final CommandContext<CommandSourceStack> context, final IntBiPredicate predicate) throws CommandSyntaxException {
        final ScoreHolder name = ScoreHolderArgument.getName(context, "target");
        final Objective objective = ObjectiveArgument.getObjective(context, "targetObjective");
        final ScoreHolder name2 = ScoreHolderArgument.getName(context, "source");
        final Objective objective2 = ObjectiveArgument.getObjective(context, "sourceObjective");
        final Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        final ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(name, objective);
        final ReadOnlyScoreInfo playerScoreInfo2 = scoreboard.getPlayerScoreInfo(name2, objective2);
        return playerScoreInfo != null && playerScoreInfo2 != null && predicate.test(playerScoreInfo.value(), playerScoreInfo2.value());
    }
    
    private static boolean checkScore(final CommandContext<CommandSourceStack> context, final MinMaxBounds.Ints bounds) throws CommandSyntaxException {
        final ScoreHolder name = ScoreHolderArgument.getName(context, "target");
        final Objective objective = ObjectiveArgument.getObjective(context, "targetObjective");
        final Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        final ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(name, objective);
        return playerScoreInfo != null && bounds.matches(playerScoreInfo.value());
    }
    
    private static boolean checkStopwatch(final CommandContext<CommandSourceStack> context, final MinMaxBounds.Doubles bounds) throws CommandSyntaxException {
        final Identifier id = IdentifierArgument.getId(context, "id");
        final Stopwatches stopwatches = context.getSource().getServer().getStopwatches();
        final Stopwatch stopwatch = stopwatches.get(id);
        if (stopwatch == null) {
            throw StopwatchCommand.ERROR_DOES_NOT_EXIST.create(id);
        }
        final long l = Stopwatches.currentTime();
        final double d = stopwatch.elapsedSeconds(l);
        return bounds.matches(d);
    }
    
    private static boolean checkCustomPredicate(final CommandSourceStack source, final Holder<LootItemCondition> condition) {
        final ServerLevel level = source.getLevel();
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, source.getPosition()).withOptionalParameter(LootContextParams.THIS_ENTITY, source.getEntity()).create(LootContextParamSets.COMMAND);
        final LootContext lootContext = new LootContext.Builder(lootParams).create(Optional.empty());
        lootContext.pushVisitedElement(LootContext.createVisitedEntry(condition.value()));
        return condition.value().test(lootContext);
    }
    
    private static Collection<CommandSourceStack> expect(final CommandContext<CommandSourceStack> context, final boolean actual, final boolean expected) {
        return (Collection<CommandSourceStack>)((expected == actual) ? Collections.singleton(context.getSource()) : Collections.emptyList());
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> addConditional(final CommandNode<CommandSourceStack> commandNode, final ArgumentBuilder<CommandSourceStack, ?> builder, final boolean value, final CommandPredicate test) {
        return ((ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>)builder.fork(commandNode, context -> expect(context, value, test.test(context)))).executes(context -> {
            if (value == test.test(context)) {
                context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
                return 1;
            }
            else {
                throw ExecuteCommand.ERROR_CONDITIONAL_FAILED.create();
            }
        });
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> addIfBlocksConditional(final CommandNode<CommandSourceStack> commandNode, final ArgumentBuilder<CommandSourceStack, ?> literal, final boolean isIf, final boolean isMasked) {
        return ((ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>)literal.fork(commandNode, context -> expect(context, isIf, checkRegions(context, isMasked).isPresent()))).executes(isIf ? (context -> checkIfRegions(context, isMasked)) : (context -> checkUnlessRegions(context, isMasked)));
    }
    
    private static int checkIfRegions(final CommandContext<CommandSourceStack> context, final boolean isMasked) throws CommandSyntaxException {
        final OptionalInt optionalInt = checkRegions(context, isMasked);
        if (optionalInt.isPresent()) {
            context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass_count", optionalInt.getAsInt()), false);
            return optionalInt.getAsInt();
        }
        throw ExecuteCommand.ERROR_CONDITIONAL_FAILED.create();
    }
    
    private static int checkUnlessRegions(final CommandContext<CommandSourceStack> context, final boolean isMasked) throws CommandSyntaxException {
        final OptionalInt optionalInt = checkRegions(context, isMasked);
        if (optionalInt.isPresent()) {
            throw ExecuteCommand.ERROR_CONDITIONAL_FAILED_COUNT.create(optionalInt.getAsInt());
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.execute.conditional.pass"), false);
        return 1;
    }
    
    private static OptionalInt checkRegions(final CommandContext<CommandSourceStack> context, final boolean isMasked) throws CommandSyntaxException {
        return checkRegions(context.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(context, "start"), BlockPosArgument.getLoadedBlockPos(context, "end"), BlockPosArgument.getLoadedBlockPos(context, "destination"), isMasked);
    }
    
    private static OptionalInt checkRegions(final ServerLevel level, final BlockPos begin, final BlockPos end, final BlockPos destination, final boolean isMasked) throws CommandSyntaxException {
        final BoundingBox boundingBox = BoundingBox.fromCorners(begin, end);
        final BoundingBox boundingBox2 = BoundingBox.fromCorners(destination, destination.offset(boundingBox.getLength()));
        final BlockPos blockPos = new BlockPos(boundingBox2.minX() - boundingBox.minX(), boundingBox2.minY() - boundingBox.minY(), boundingBox2.minZ() - boundingBox.minZ());
        final int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
        if (i > 32768) {
            throw ExecuteCommand.ERROR_AREA_TOO_LARGE.create(32768, i);
        }
        int i2 = 0;
        final RegistryAccess registryAccess = level.registryAccess();
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ExecuteCommand.LOGGER)) {
            for (int z = boundingBox.minZ(); z <= boundingBox.maxZ(); ++z) {
                for (int y = boundingBox.minY(); y <= boundingBox.maxY(); ++y) {
                    for (int x = boundingBox.minX(); x <= boundingBox.maxX(); ++x) {
                        final BlockPos blockPos2 = new BlockPos(x, y, z);
                        final BlockPos blockPos3 = blockPos2.offset(blockPos);
                        final BlockState blockState = level.getBlockState(blockPos2);
                        if (!isMasked || !blockState.is(Blocks.AIR)) {
                            if (blockState != level.getBlockState(blockPos3)) {
                                final OptionalInt empty = OptionalInt.empty();
                                scopedCollector.close();
                                return empty;
                            }
                            final BlockEntity blockEntity = level.getBlockEntity(blockPos2);
                            final BlockEntity blockEntity2 = level.getBlockEntity(blockPos3);
                            if (blockEntity != null) {
                                if (blockEntity2 == null) {
                                    final OptionalInt empty2 = OptionalInt.empty();
                                    scopedCollector.close();
                                    return empty2;
                                }
                                if (blockEntity2.getType() != blockEntity.getType()) {
                                    final OptionalInt empty3 = OptionalInt.empty();
                                    scopedCollector.close();
                                    return empty3;
                                }
                                if (!blockEntity.components().equals(blockEntity2.components())) {
                                    final OptionalInt empty4 = OptionalInt.empty();
                                    scopedCollector.close();
                                    return empty4;
                                }
                                final TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector.forChild(blockEntity.problemPath()), registryAccess);
                                blockEntity.saveCustomOnly(tagValueOutput);
                                final CompoundTag compoundTag = tagValueOutput.buildResult();
                                final TagValueOutput tagValueOutput2 = TagValueOutput.createWithContext(scopedCollector.forChild(blockEntity2.problemPath()), registryAccess);
                                blockEntity2.saveCustomOnly(tagValueOutput2);
                                final CompoundTag compoundTag2 = tagValueOutput2.buildResult();
                                if (!compoundTag.equals(compoundTag2)) {
                                    final OptionalInt empty5 = OptionalInt.empty();
                                    scopedCollector.close();
                                    return empty5;
                                }
                            }
                            ++i2;
                        }
                    }
                }
            }
        }
        return OptionalInt.of(i2);
    }
    
    private static RedirectModifier<CommandSourceStack> expandOneToOneEntityRelation(final Function<Entity, Optional<Entity>> relation) {
        return commandContext -> {
            final CommandSourceStack commandSourceStack = commandContext.getSource();
            final Entity entity = commandSourceStack.getEntity();
            return (Collection<CommandSourceStack>)((entity == null) ? List.of() : ((Collection)relation.apply(entity).filter(entity1 -> !entity1.isRemoved()).map(entity1 -> List.of(commandSourceStack.withEntity(entity1))).orElse(List.of())));
        };
    }
    
    private static RedirectModifier<CommandSourceStack> expandOneToManyEntityRelation(final Function<Entity, Stream<Entity>> relation) {
        return commandContext -> {
            final CommandSourceStack commandSourceStack = commandContext.getSource();
            final Entity entity = commandSourceStack.getEntity();
            List<Object> list;
            if (entity == null) {
                list = List.of();
            }
            else {
                relation.apply(entity).filter(entity1 -> !entity1.isRemoved());
                final CommandSourceStack obj;
                Objects.requireNonNull(obj);
                final Stream stream;
                list = stream.map(obj::withEntity).toList();
            }
            return (Collection<CommandSourceStack>)list;
        };
    }
    
    private static LiteralArgumentBuilder<CommandSourceStack> createRelationOperations(final CommandNode<CommandSourceStack> node, final LiteralArgumentBuilder<CommandSourceStack> argumentBuilder) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: ldc_w           "owner"
        //     4: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //     7: aload_0         /* node */
        //     8: invokedynamic   BootstrapMethod #51, apply:()Ljava/util/function/Function;
        //    13: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //    16: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    19: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    22: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    25: ldc_w           "leasher"
        //    28: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    31: aload_0         /* node */
        //    32: invokedynamic   BootstrapMethod #52, apply:()Ljava/util/function/Function;
        //    37: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //    40: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    43: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    46: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    49: ldc_w           "target"
        //    52: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    55: aload_0         /* node */
        //    56: invokedynamic   BootstrapMethod #53, apply:()Ljava/util/function/Function;
        //    61: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //    64: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    67: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    70: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    73: ldc_w           "attacker"
        //    76: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    79: aload_0         /* node */
        //    80: invokedynamic   BootstrapMethod #54, apply:()Ljava/util/function/Function;
        //    85: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //    88: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    91: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    94: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    97: ldc_w           "vehicle"
        //   100: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   103: aload_0         /* node */
        //   104: invokedynamic   BootstrapMethod #55, apply:()Ljava/util/function/Function;
        //   109: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //   112: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   115: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   118: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   121: ldc_w           "controller"
        //   124: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   127: aload_0         /* node */
        //   128: invokedynamic   BootstrapMethod #56, apply:()Ljava/util/function/Function;
        //   133: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //   136: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   139: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   142: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   145: ldc_w           "origin"
        //   148: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   151: aload_0         /* node */
        //   152: invokedynamic   BootstrapMethod #57, apply:()Ljava/util/function/Function;
        //   157: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToOneEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //   160: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   163: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   166: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   169: ldc_w           "passengers"
        //   172: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   175: aload_0         /* node */
        //   176: invokedynamic   BootstrapMethod #58, apply:()Ljava/util/function/Function;
        //   181: invokestatic    net/minecraft/server/commands/ExecuteCommand.expandOneToManyEntityRelation:(Ljava/util/function/Function;)Lcom/mojang/brigadier/RedirectModifier;
        //   184: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.fork:(Lcom/mojang/brigadier/tree/CommandNode;Lcom/mojang/brigadier/RedirectModifier;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   187: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   190: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   193: areturn        
        //    Signature:
        //  (Lcom/mojang/brigadier/tree/CommandNode<Lnet/minecraft/commands/CommandSourceStack;>;Lcom/mojang/brigadier/builder/LiteralArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;>;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder<Lnet/minecraft/commands/CommandSourceStack;>;
        // 
        // The error that occurred was:
        // 
        // java.lang.UnsupportedOperationException: The requested operation is not supported.
        //     at com.strobel.util.ContractUtils.unsupported(ContractUtils.java:27)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:284)
        //     at com.strobel.assembler.metadata.TypeReference.getRawType(TypeReference.java:279)
        //     at com.strobel.assembler.metadata.TypeReference.makeGenericType(TypeReference.java:154)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:267)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitClassType(TypeSubstitutionVisitor.java:25)
        //     at com.strobel.assembler.metadata.TypeDefinition.accept(TypeDefinition.java:189)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visit(TypeSubstitutionVisitor.java:40)
        //     at com.strobel.assembler.metadata.TypeSubstitutionVisitor.visitMethod(TypeSubstitutionVisitor.java:324)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2586)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2689)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2483)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:782)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:778)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1510)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1670)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:344)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:42)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:206)
        //     at com.strobel.decompiler.languages.java.ast.AstMethodBodyBuilder.createMethodBody(AstMethodBodyBuilder.java:93)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethodBody(AstBuilder.java:868)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createMethod(AstBuilder.java:761)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addTypeMembers(AstBuilder.java:638)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeCore(AstBuilder.java:605)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createTypeNoCache(AstBuilder.java:195)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.createType(AstBuilder.java:162)
        //     at com.strobel.decompiler.languages.java.ast.AstBuilder.addType(AstBuilder.java:137)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.buildAst(JavaLanguage.java:71)
        //     at com.strobel.decompiler.languages.java.JavaLanguage.decompileType(JavaLanguage.java:59)
        //     at com.strobel.decompiler.DecompilerDriver.decompileType(DecompilerDriver.java:333)
        //     at com.strobel.decompiler.DecompilerDriver.decompileJar(DecompilerDriver.java:254)
        //     at com.strobel.decompiler.DecompilerDriver.main(DecompilerDriver.java:144)
        // 
        throw new IllegalStateException("An error occurred while decompiling this method.");
    }
    
    private static CommandSourceStack spawnEntityAndRedirect(final CommandSourceStack source, final Holder.Reference<EntityType<?>> entityType) throws CommandSyntaxException {
        final Entity entity = SummonCommand.createEntity(source, entityType, source.getPosition(), new CompoundTag(), true);
        return source.withEntity(entity);
    }
    
    public static <T extends ExecutionCommandSource<T>> void scheduleFunctionConditionsAndTest(final T originalSource, final List<T> sources, final Function<T, T> sourceModifier, final IntPredicate successCheck, final ContextChain<T> contextChain, final CompoundTag arguments, final ExecutionControl<T> executionControl, final InCommandFunction<CommandContext<T>, Collection<CommandFunction<T>>> functionsGetter, final ChainModifiers chainModifiers) {
        final List<T> list = new ArrayList<T>(sources.size());
        Collection<CommandFunction<T>> collection;
        try {
            collection = functionsGetter.apply(contextChain.getTopContext().copyFor(originalSource));
        }
        catch (final CommandSyntaxException var18) {
            originalSource.handleError(var18, chainModifiers.isForked(), executionControl.tracer());
            return;
        }
        final int size = collection.size();
        if (size != 0) {
            final List<InstantiatedFunction<T>> list2 = new ArrayList<InstantiatedFunction<T>>(size);
            try {
                for (final CommandFunction<T> commandFunction : collection) {
                    try {
                        list2.add(commandFunction.instantiate(arguments, originalSource.dispatcher()));
                    }
                    catch (final FunctionInstantiationException var19) {
                        throw ExecuteCommand.ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE.create(commandFunction.id(), var19.messageComponent());
                    }
                }
            }
            catch (final CommandSyntaxException var20) {
                originalSource.handleError(var20, chainModifiers.isForked(), executionControl.tracer());
            }
            for (final T executionCommandSource : sources) {
                final T executionCommandSource2 = sourceModifier.apply(executionCommandSource.clearCallbacks());
                final CommandResultCallback commandResultCallback = (success, result) -> {
                    if (successCheck.test(result)) {
                        list.add(executionCommandSource);
                    }
                    return;
                };
                executionControl.queueNext(new IsolatedCall<T>(executionControl1 -> {
                    list1.iterator();
                    final Iterator iterator3;
                    while (iterator3.hasNext()) {
                        final InstantiatedFunction<Object> instantiatedFunction = iterator3.next();
                        executionControl1.queueNext(new CallFunction<ExecutionCommandSource>((InstantiatedFunction<ExecutionCommandSource>)instantiatedFunction, executionControl1.currentFrame().returnValueConsumer(), true).bind(executionCommandSource1));
                    }
                    executionControl1.queueNext(FallthroughTask.instance());
                    return;
                }, commandResultCallback));
            }
            final ContextChain<T> contextChain2 = contextChain.nextStage();
            final String input = contextChain.getTopContext().getInput();
            executionControl.queueNext(new BuildContexts.Continuation<T>(input, contextChain2, chainModifiers, originalSource, list));
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_AREA_TOO_LARGE = new Dynamic2CommandExceptionType((maxBlocks, specifiedBlocks) -> Component.translatableEscape("commands.execute.blocks.toobig", maxBlocks, specifiedBlocks));
        ERROR_CONDITIONAL_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.execute.conditional.fail"));
        ERROR_CONDITIONAL_FAILED_COUNT = new DynamicCommandExceptionType(count -> Component.translatableEscape("commands.execute.conditional.fail_count", count));
        ERROR_FUNCTION_CONDITION_INSTANTATION_FAILURE = new Dynamic2CommandExceptionType((function, message) -> Component.translatableEscape("commands.execute.function.instantiationFailure", function, message));
    }
    
    static class ExecuteIfFunctionCustomModifier implements CustomModifierExecutor.ModifierAdapter<CommandSourceStack>
    {
        private final IntPredicate check;
        
        ExecuteIfFunctionCustomModifier(final boolean invert) {
            this.check = (invert ? (i -> i != 0) : (i -> i == 0));
        }
        
        @Override
        public void apply(final CommandSourceStack originalSource, final List<CommandSourceStack> sources, final ContextChain<CommandSourceStack> contextChain, final ChainModifiers chainModifiers, final ExecutionControl<CommandSourceStack> executionControl) {
            ExecuteCommand.scheduleFunctionConditionsAndTest(originalSource, sources, FunctionCommand::modifySenderForExecution, this.check, contextChain, (CompoundTag)null, executionControl, context -> FunctionArgument.getFunctions(context, "name"), chainModifiers);
        }
    }
    
    @FunctionalInterface
    interface CommandPredicate
    {
        boolean test(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
    }
    
    @FunctionalInterface
    interface CommandNumericPredicate
    {
        int test(final CommandContext<CommandSourceStack> p0) throws CommandSyntaxException;
    }
    
    @FunctionalInterface
    interface IntBiPredicate
    {
        boolean test(final int p0, final int p1);
    }
}
