// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.gametest.framework;

import com.mojang.brigadier.Message;
import net.minecraft.commands.arguments.ResourceSelectorArgument;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameTestHighlightPosPacket;
import net.minecraft.network.chat.Style;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.Identifier;
import java.util.Optional;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Function;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.InCommandFunction;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.Mth;
import java.util.Locale;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import org.apache.commons.lang3.mutable.MutableInt;
import java.util.Collection;
import net.minecraft.world.level.block.Rotation;
import java.util.ArrayList;
import java.util.stream.Stream;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class TestCommand
{
    public static final int TEST_NEARBY_SEARCH_RADIUS = 15;
    public static final int TEST_FULL_SEARCH_RADIUS = 250;
    public static final int VERIFY_TEST_GRID_AXIS_SIZE = 10;
    public static final int VERIFY_TEST_BATCH_SIZE = 100;
    private static final int DEFAULT_CLEAR_RADIUS = 250;
    private static final int MAX_CLEAR_RADIUS = 1024;
    private static final int TEST_POS_Z_OFFSET_FROM_PLAYER = 3;
    private static final int DEFAULT_X_SIZE = 5;
    private static final int DEFAULT_Y_SIZE = 5;
    private static final int DEFAULT_Z_SIZE = 5;
    private static final SimpleCommandExceptionType CLEAR_NO_TESTS;
    private static final SimpleCommandExceptionType RESET_NO_TESTS;
    private static final SimpleCommandExceptionType TEST_INSTANCE_COULD_NOT_BE_FOUND;
    private static final SimpleCommandExceptionType NO_STRUCTURES_TO_EXPORT;
    private static final SimpleCommandExceptionType NO_TEST_INSTANCES;
    private static final Dynamic3CommandExceptionType NO_TEST_CONTAINING;
    private static final DynamicCommandExceptionType TOO_LARGE;
    
    private static int reset(final TestFinder testFinder) throws CommandSyntaxException {
        stopTests();
        final int size = toGameTestInfos(testFinder.source(), RetryOptions.noRetries(), testFinder).map(gameTestInfo -> resetGameTestInfo(testFinder.source(), gameTestInfo)).toList().size();
        if (size == 0) {
            throw TestCommand.CLEAR_NO_TESTS.create();
        }
        testFinder.source().sendSuccess(() -> Component.translatable("commands.test.reset.success", size), true);
        return size;
    }
    
    private static int clear(final TestFinder testFinder) throws CommandSyntaxException {
        stopTests();
        final CommandSourceStack commandSourceStack = testFinder.source();
        final ServerLevel level = commandSourceStack.getLevel();
        final List<TestInstanceBlockEntity> list = testFinder.findTestPos().flatMap(blockPos -> level.getBlockEntity(blockPos, BlockEntityType.TEST_INSTANCE_BLOCK).stream()).toList();
        for (final TestInstanceBlockEntity testInstanceBlockEntity : list) {
            StructureUtils.clearSpaceForStructure(testInstanceBlockEntity.getStructureBoundingBox(), level);
            testInstanceBlockEntity.removeBarriers();
            level.destroyBlock(testInstanceBlockEntity.getBlockPos(), false);
        }
        if (list.isEmpty()) {
            throw TestCommand.CLEAR_NO_TESTS.create();
        }
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.test.clear.success", list.size()), true);
        return list.size();
    }
    
    private static int export(final TestFinder testFinder) throws CommandSyntaxException {
        final CommandSourceStack commandSourceStack = testFinder.source();
        final ServerLevel level = commandSourceStack.getLevel();
        int i = 0;
        boolean flag = true;
        for (final BlockPos blockPos : testFinder.findTestPos()) {
            final BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (!(blockEntity instanceof TestInstanceBlockEntity)) {
                throw TestCommand.TEST_INSTANCE_COULD_NOT_BE_FOUND.create();
            }
            final TestInstanceBlockEntity testInstanceBlockEntity2;
            final TestInstanceBlockEntity testInstanceBlockEntity = testInstanceBlockEntity2 = (TestInstanceBlockEntity)blockEntity;
            final CommandSourceStack obj = commandSourceStack;
            Objects.requireNonNull(obj);
            if (!testInstanceBlockEntity2.exportTest(obj::sendSystemMessage)) {
                flag = false;
            }
            ++i;
        }
        if (i == 0) {
            throw TestCommand.NO_STRUCTURES_TO_EXPORT.create();
        }
        final String string = "Exported " + i + " structures";
        testFinder.source().sendSuccess(() -> Component.literal(string), true);
        return flag ? 0 : 1;
    }
    
    private static int verify(final TestFinder testFinder) {
        stopTests();
        final CommandSourceStack commandSourceStack = testFinder.source();
        final ServerLevel level = commandSourceStack.getLevel();
        final BlockPos blockPos = createTestPositionAround(commandSourceStack);
        final Collection<GameTestInfo> collection = (Collection<GameTestInfo>)Stream.concat((Stream<?>)toGameTestInfos(commandSourceStack, RetryOptions.noRetries(), testFinder), (Stream<?>)toGameTestInfo(commandSourceStack, RetryOptions.noRetries(), testFinder, 0)).toList();
        FailedTestTracker.forgetFailedTests();
        final Collection<GameTestBatch> collection2 = new ArrayList<GameTestBatch>();
        for (final GameTestInfo gameTestInfo : collection) {
            for (final Rotation rotation : Rotation.values()) {
                final Collection<GameTestInfo> collection3 = new ArrayList<GameTestInfo>();
                for (int i = 0; i < 100; ++i) {
                    final GameTestInfo gameTestInfo2 = new GameTestInfo(gameTestInfo.getTestHolder(), rotation, level, new RetryOptions(1, true));
                    gameTestInfo2.setTestBlockPos(gameTestInfo.getTestBlockPos());
                    collection3.add(gameTestInfo2);
                }
                final GameTestBatch gameTestBatch = GameTestBatchFactory.toGameTestBatch(collection3, gameTestInfo.getTest().batch(), rotation.ordinal());
                collection2.add(gameTestBatch);
            }
        }
        final StructureGridSpawner structureGridSpawner = new StructureGridSpawner(blockPos, 10, true);
        final GameTestRunner gameTestRunner = GameTestRunner.Builder.fromBatches(collection2, level).batcher(GameTestBatchFactory.fromGameTestInfo(100)).newStructureSpawner(structureGridSpawner).existingStructureSpawner(structureGridSpawner).haltOnError().clearBetweenBatches().build();
        return trackAndStartRunner(commandSourceStack, gameTestRunner);
    }
    
    private static int run(final TestFinder testFinder, final RetryOptions retryOptions, final int rotationSteps, final int testsPerRow) {
        stopTests();
        final CommandSourceStack commandSourceStack = testFinder.source();
        final ServerLevel level = commandSourceStack.getLevel();
        final BlockPos blockPos = createTestPositionAround(commandSourceStack);
        final Collection<GameTestInfo> collection = (Collection<GameTestInfo>)Stream.concat((Stream<?>)toGameTestInfos(commandSourceStack, retryOptions, testFinder), (Stream<?>)toGameTestInfo(commandSourceStack, retryOptions, testFinder, rotationSteps)).toList();
        if (collection.isEmpty()) {
            commandSourceStack.sendSuccess(() -> Component.translatable("commands.test.no_tests"), false);
            return 0;
        }
        FailedTestTracker.forgetFailedTests();
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.test.run.running", collection.size()), false);
        final GameTestRunner gameTestRunner = GameTestRunner.Builder.fromInfo(collection, level).newStructureSpawner(new StructureGridSpawner(blockPos, testsPerRow, false)).build();
        return trackAndStartRunner(commandSourceStack, gameTestRunner);
    }
    
    private static int locate(final TestFinder testFinder) throws CommandSyntaxException {
        testFinder.source().sendSystemMessage(Component.translatable("commands.test.locate.started"));
        final MutableInt mutableInt = new MutableInt(0);
        final BlockPos blockPos = BlockPos.containing(testFinder.source().getPosition());
        testFinder.findTestPos().forEach(pos -> {
            final BlockEntity patt0$temp = testFinder.source().getLevel().getBlockEntity(pos);
            if (patt0$temp instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
                final Direction var13 = testInstanceBlockEntity.getRotation().rotate(Direction.NORTH);
                final BlockPos blockPos2 = testInstanceBlockEntity.getBlockPos().relative(var13, 2);
                final int i2 = (int)var13.getOpposite().toYRot();
                final String string = String.format(Locale.ROOT, "/tp @s %d %d %d %d 0", blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), i2);
                final int i3 = blockPos.getX() - pos.getX();
                final int i4 = blockPos.getZ() - pos.getZ();
                final int floor = Mth.floor(Mth.sqrt((float)(i3 * i3 + i4 * i4)));
                final MutableComponent component = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", pos.getX(), pos.getY(), pos.getZ())).withStyle(style -> style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand(string)).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip"))));
                testFinder.source().sendSuccess(() -> Component.translatable("commands.test.locate.found", component, floor), false);
                mutableInt.increment();
            }
            return;
        });
        final int i = mutableInt.intValue();
        if (i == 0) {
            throw TestCommand.NO_TEST_INSTANCES.create();
        }
        testFinder.source().sendSuccess(() -> Component.translatable("commands.test.locate.done", i), true);
        return i;
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finderGetter, final Function<ArgumentBuilder<CommandSourceStack, ?>, ArgumentBuilder<CommandSourceStack, ?>> modifier) {
        return ((ArgumentBuilder<Object, ArgumentBuilder<CommandSourceStack, ?>>)argumentBuilder.executes(context -> run(finderGetter.apply(context), RetryOptions.noRetries(), 0, 8))).then(Commands.argument("numberOfTimes", (ArgumentType<Object>)IntegerArgumentType.integer(0)).executes(context -> run(finderGetter.apply(context), new RetryOptions(IntegerArgumentType.getInteger(context, "numberOfTimes"), false), 0, 8)).then(modifier.apply(Commands.argument("untilFailed", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> run(finderGetter.apply(context), new RetryOptions(IntegerArgumentType.getInteger(context, "numberOfTimes"), BoolArgumentType.getBool(context, "untilFailed")), 0, 8)))));
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptions(final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finderGetter) {
        return runWithRetryOptions(argumentBuilder, finderGetter, argumentBuilder1 -> argumentBuilder1);
    }
    
    private static ArgumentBuilder<CommandSourceStack, ?> runWithRetryOptionsAndBuildInfo(final ArgumentBuilder<CommandSourceStack, ?> argumentBuilder, final InCommandFunction<CommandContext<CommandSourceStack>, TestFinder> finderGetter) {
        return runWithRetryOptions(argumentBuilder, finderGetter, argumentBuilder1 -> argumentBuilder1.then(Commands.argument("rotationSteps", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(context -> run(finderGetter.apply(context), new RetryOptions(IntegerArgumentType.getInteger(context, "numberOfTimes"), BoolArgumentType.getBool(context, "untilFailed")), IntegerArgumentType.getInteger(context, "rotationSteps"), 8)).then(Commands.argument("testsPerRow", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(context -> run(finderGetter.apply(context), new RetryOptions(IntegerArgumentType.getInteger(context, "numberOfTimes"), BoolArgumentType.getBool(context, "untilFailed")), IntegerArgumentType.getInteger(context, "rotationSteps"), IntegerArgumentType.getInteger(context, "testsPerRow"))))));
    }
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     3: invokestatic    com/mojang/brigadier/arguments/BoolArgumentType.bool:()Lcom/mojang/brigadier/arguments/BoolArgumentType;
        //     6: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //     9: invokedynamic   BootstrapMethod #16, apply:()Lnet/minecraft/server/commands/InCommandFunction;
        //    14: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptionsAndBuildInfo:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    17: astore_2        /* argumentBuilder */
        //    18: ldc_w           "test"
        //    21: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    24: getstatic       net/minecraft/commands/Commands.LEVEL_GAMEMASTERS:Lnet/minecraft/server/permissions/PermissionCheck;
        //    27: invokestatic    net/minecraft/commands/Commands.hasPermission:(Lnet/minecraft/server/permissions/PermissionCheck;)Lnet/minecraft/server/permissions/PermissionProviderCheck;
        //    30: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.requires:(Ljava/util/function/Predicate;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    33: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    36: ldc_w           "run"
        //    39: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    42: ldc_w           "tests"
        //    45: aload_1         /* buildContext */
        //    46: getstatic       net/minecraft/core/registries/Registries.TEST_INSTANCE:Lnet/minecraft/resources/ResourceKey;
        //    49: invokestatic    net/minecraft/commands/arguments/ResourceSelectorArgument.resourceSelector:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceSelectorArgument;
        //    52: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    55: invokedynamic   BootstrapMethod #17, apply:()Lnet/minecraft/server/commands/InCommandFunction;
        //    60: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptionsAndBuildInfo:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    63: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    66: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    69: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    72: ldc_w           "runmultiple"
        //    75: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //    78: ldc_w           "tests"
        //    81: aload_1         /* buildContext */
        //    82: getstatic       net/minecraft/core/registries/Registries.TEST_INSTANCE:Lnet/minecraft/resources/ResourceKey;
        //    85: invokestatic    net/minecraft/commands/arguments/ResourceSelectorArgument.resourceSelector:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceSelectorArgument;
        //    88: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //    91: invokedynamic   BootstrapMethod #18, run:()Lcom/mojang/brigadier/Command;
        //    96: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //    99: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   102: ldc_w           "amount"
        //   105: invokestatic    com/mojang/brigadier/arguments/IntegerArgumentType.integer:()Lcom/mojang/brigadier/arguments/IntegerArgumentType;
        //   108: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   111: invokedynamic   BootstrapMethod #19, run:()Lcom/mojang/brigadier/Command;
        //   116: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   119: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   122: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   125: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   128: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   131: ldc_w           "runthese"
        //   134: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   137: invokestatic    net/minecraft/gametest/framework/TestFinder.builder:()Lnet/minecraft/gametest/framework/TestFinder$Builder;
        //   140: dup            
        //   141: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //   144: pop            
        //   145: invokedynamic   BootstrapMethod #20, apply:(Lnet/minecraft/gametest/framework/TestFinder$Builder;)Lnet/minecraft/server/commands/InCommandFunction;
        //   150: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptions:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   153: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   156: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   159: ldc_w           "runclosest"
        //   162: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   165: invokestatic    net/minecraft/gametest/framework/TestFinder.builder:()Lnet/minecraft/gametest/framework/TestFinder$Builder;
        //   168: dup            
        //   169: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //   172: pop            
        //   173: invokedynamic   BootstrapMethod #21, apply:(Lnet/minecraft/gametest/framework/TestFinder$Builder;)Lnet/minecraft/server/commands/InCommandFunction;
        //   178: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptions:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   181: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   184: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   187: ldc_w           "runthat"
        //   190: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   193: invokestatic    net/minecraft/gametest/framework/TestFinder.builder:()Lnet/minecraft/gametest/framework/TestFinder$Builder;
        //   196: dup            
        //   197: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //   200: pop            
        //   201: invokedynamic   BootstrapMethod #22, apply:(Lnet/minecraft/gametest/framework/TestFinder$Builder;)Lnet/minecraft/server/commands/InCommandFunction;
        //   206: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptions:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   209: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   212: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   215: ldc_w           "runfailed"
        //   218: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   221: aload_2         /* argumentBuilder */
        //   222: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   225: invokestatic    net/minecraft/gametest/framework/TestFinder.builder:()Lnet/minecraft/gametest/framework/TestFinder$Builder;
        //   228: dup            
        //   229: invokestatic    java/util/Objects.requireNonNull:(Ljava/lang/Object;)Ljava/lang/Object;
        //   232: pop            
        //   233: invokedynamic   BootstrapMethod #23, apply:(Lnet/minecraft/gametest/framework/TestFinder$Builder;)Lnet/minecraft/server/commands/InCommandFunction;
        //   238: invokestatic    net/minecraft/gametest/framework/TestCommand.runWithRetryOptionsAndBuildInfo:(Lcom/mojang/brigadier/builder/ArgumentBuilder;Lnet/minecraft/server/commands/InCommandFunction;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   241: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   244: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   247: ldc_w           "verify"
        //   250: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   253: ldc_w           "tests"
        //   256: aload_1         /* buildContext */
        //   257: getstatic       net/minecraft/core/registries/Registries.TEST_INSTANCE:Lnet/minecraft/resources/ResourceKey;
        //   260: invokestatic    net/minecraft/commands/arguments/ResourceSelectorArgument.resourceSelector:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceSelectorArgument;
        //   263: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   266: invokedynamic   BootstrapMethod #24, run:()Lcom/mojang/brigadier/Command;
        //   271: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   274: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   277: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   280: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   283: ldc_w           "locate"
        //   286: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   289: ldc_w           "tests"
        //   292: aload_1         /* buildContext */
        //   293: getstatic       net/minecraft/core/registries/Registries.TEST_INSTANCE:Lnet/minecraft/resources/ResourceKey;
        //   296: invokestatic    net/minecraft/commands/arguments/ResourceSelectorArgument.resourceSelector:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceSelectorArgument;
        //   299: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   302: invokedynamic   BootstrapMethod #25, run:()Lcom/mojang/brigadier/Command;
        //   307: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   310: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   313: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   316: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   319: ldc_w           "resetclosest"
        //   322: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   325: invokedynamic   BootstrapMethod #26, run:()Lcom/mojang/brigadier/Command;
        //   330: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   333: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   336: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   339: ldc_w           "resetthese"
        //   342: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   345: invokedynamic   BootstrapMethod #27, run:()Lcom/mojang/brigadier/Command;
        //   350: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   353: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   356: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   359: ldc_w           "resetthat"
        //   362: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   365: invokedynamic   BootstrapMethod #28, run:()Lcom/mojang/brigadier/Command;
        //   370: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   373: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   376: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   379: ldc_w           "clearthat"
        //   382: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   385: invokedynamic   BootstrapMethod #29, run:()Lcom/mojang/brigadier/Command;
        //   390: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   393: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   396: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   399: ldc_w           "clearthese"
        //   402: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   405: invokedynamic   BootstrapMethod #30, run:()Lcom/mojang/brigadier/Command;
        //   410: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   413: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   416: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   419: ldc_w           "clearall"
        //   422: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   425: invokedynamic   BootstrapMethod #31, run:()Lcom/mojang/brigadier/Command;
        //   430: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   433: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   436: ldc_w           "radius"
        //   439: invokestatic    com/mojang/brigadier/arguments/IntegerArgumentType.integer:()Lcom/mojang/brigadier/arguments/IntegerArgumentType;
        //   442: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   445: invokedynamic   BootstrapMethod #32, run:()Lcom/mojang/brigadier/Command;
        //   450: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   453: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   456: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   459: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   462: ldc_w           "stop"
        //   465: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   468: invokedynamic   BootstrapMethod #33, run:()Lcom/mojang/brigadier/Command;
        //   473: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   476: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   479: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   482: ldc_w           "pos"
        //   485: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   488: invokedynamic   BootstrapMethod #34, run:()Lcom/mojang/brigadier/Command;
        //   493: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   496: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   499: ldc_w           "var"
        //   502: invokestatic    com/mojang/brigadier/arguments/StringArgumentType.word:()Lcom/mojang/brigadier/arguments/StringArgumentType;
        //   505: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   508: invokedynamic   BootstrapMethod #35, run:()Lcom/mojang/brigadier/Command;
        //   513: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   516: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   519: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   522: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   525: ldc_w           "create"
        //   528: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   531: ldc_w           "id"
        //   534: invokestatic    net/minecraft/commands/arguments/IdentifierArgument.id:()Lnet/minecraft/commands/arguments/IdentifierArgument;
        //   537: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   540: invokedynamic   BootstrapMethod #36, getSuggestions:()Lcom/mojang/brigadier/suggestion/SuggestionProvider;
        //   545: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.suggests:(Lcom/mojang/brigadier/suggestion/SuggestionProvider;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   548: invokedynamic   BootstrapMethod #37, run:()Lcom/mojang/brigadier/Command;
        //   553: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   556: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   559: ldc_w           "width"
        //   562: invokestatic    com/mojang/brigadier/arguments/IntegerArgumentType.integer:()Lcom/mojang/brigadier/arguments/IntegerArgumentType;
        //   565: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   568: invokedynamic   BootstrapMethod #38, run:()Lcom/mojang/brigadier/Command;
        //   573: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   576: checkcast       Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   579: ldc_w           "height"
        //   582: invokestatic    com/mojang/brigadier/arguments/IntegerArgumentType.integer:()Lcom/mojang/brigadier/arguments/IntegerArgumentType;
        //   585: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   588: ldc_w           "depth"
        //   591: invokestatic    com/mojang/brigadier/arguments/IntegerArgumentType.integer:()Lcom/mojang/brigadier/arguments/IntegerArgumentType;
        //   594: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   597: invokedynamic   BootstrapMethod #39, run:()Lcom/mojang/brigadier/Command;
        //   602: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   605: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   608: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   611: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   614: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   617: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   620: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   623: astore_3        /* literalArgumentBuilder */
        //   624: getstatic       net/minecraft/SharedConstants.IS_RUNNING_IN_IDE:Z
        //   627: ifeq            728
        //   630: aload_3         /* literalArgumentBuilder */
        //   631: ldc_w           "export"
        //   634: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   637: ldc_w           "test"
        //   640: aload_1         /* buildContext */
        //   641: getstatic       net/minecraft/core/registries/Registries.TEST_INSTANCE:Lnet/minecraft/resources/ResourceKey;
        //   644: invokestatic    net/minecraft/commands/arguments/ResourceArgument.resource:(Lnet/minecraft/commands/CommandBuildContext;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/commands/arguments/ResourceArgument;
        //   647: invokestatic    net/minecraft/commands/Commands.argument:(Ljava/lang/String;Lcom/mojang/brigadier/arguments/ArgumentType;)Lcom/mojang/brigadier/builder/RequiredArgumentBuilder;
        //   650: invokedynamic   BootstrapMethod #40, run:()Lcom/mojang/brigadier/Command;
        //   655: invokevirtual   com/mojang/brigadier/builder/RequiredArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   658: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   661: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   664: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   667: ldc_w           "exportclosest"
        //   670: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   673: invokedynamic   BootstrapMethod #41, run:()Lcom/mojang/brigadier/Command;
        //   678: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   681: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   684: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   687: ldc_w           "exportthese"
        //   690: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   693: invokedynamic   BootstrapMethod #42, run:()Lcom/mojang/brigadier/Command;
        //   698: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   701: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   704: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   707: ldc_w           "exportthat"
        //   710: invokestatic    net/minecraft/commands/Commands.literal:(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   713: invokedynamic   BootstrapMethod #43, run:()Lcom/mojang/brigadier/Command;
        //   718: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.executes:(Lcom/mojang/brigadier/Command;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   721: invokevirtual   com/mojang/brigadier/builder/LiteralArgumentBuilder.then:(Lcom/mojang/brigadier/builder/ArgumentBuilder;)Lcom/mojang/brigadier/builder/ArgumentBuilder;
        //   724: checkcast       Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;
        //   727: astore_3        /* literalArgumentBuilder */
        //   728: aload_0         /* dispatcher */
        //   729: aload_3         /* literalArgumentBuilder */
        //   730: invokevirtual   com/mojang/brigadier/CommandDispatcher.register:(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;
        //   733: pop            
        //   734: return         
        //    Signature:
        //  (Lcom/mojang/brigadier/CommandDispatcher<Lnet/minecraft/commands/CommandSourceStack;>;Lnet/minecraft/commands/CommandBuildContext;)V
        //    StackMapTable: 00 01 FD 02 D8 07 02 20 07 02 8E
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
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:892)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypesForVariables(TypeAnalysis.java:593)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:405)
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
    
    public static CompletableFuture<Suggestions> suggestTestFunction(final CommandContext<CommandSourceStack> context, final SuggestionsBuilder builder) {
        final Stream<String> stream = context.getSource().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TEST_FUNCTION).listElements().map((Function<? super Holder.Reference<Object>, ? extends String>)Holder::getRegisteredName);
        return SharedSuggestionProvider.suggest(stream, builder);
    }
    
    private static int resetGameTestInfo(final CommandSourceStack source, final GameTestInfo testInfo) {
        final TestInstanceBlockEntity testInstanceBlockEntity2;
        final TestInstanceBlockEntity testInstanceBlockEntity = testInstanceBlockEntity2 = testInfo.getTestInstanceBlockEntity();
        Objects.requireNonNull(source);
        testInstanceBlockEntity2.resetTest(source::sendSystemMessage);
        return 1;
    }
    
    private static Stream<GameTestInfo> toGameTestInfos(final CommandSourceStack source, final RetryOptions retryOptions, final TestPosFinder posFinder) {
        return posFinder.findTestPos().map(pos -> createGameTestInfo(pos, source, retryOptions)).flatMap((Function<? super Object, ? extends Stream<? extends GameTestInfo>>)Optional::stream);
    }
    
    private static Stream<GameTestInfo> toGameTestInfo(final CommandSourceStack source, final RetryOptions retryOptions, final TestInstanceFinder finder, final int rotationSteps) {
        return finder.findTests().filter(test -> verifyStructureExists(source, test.value().structure())).map(test -> new GameTestInfo(test, StructureUtils.getRotationForRotationSteps(rotationSteps), source.getLevel(), retryOptions));
    }
    
    private static Optional<GameTestInfo> createGameTestInfo(final BlockPos pos, final CommandSourceStack source, final RetryOptions retryOptions) {
        final ServerLevel level = source.getLevel();
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof TestInstanceBlockEntity)) {
            source.sendFailure(Component.translatable("commands.test.error.test_instance_not_found.position", pos.getX(), pos.getY(), pos.getZ()));
            return Optional.empty();
        }
        final TestInstanceBlockEntity testInstanceBlockEntity = (TestInstanceBlockEntity)blockEntity;
        final Optional<ResourceKey<GameTestInstance>> test = testInstanceBlockEntity.test();
        final Registry<Object> lookupOrThrow = source.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.TEST_INSTANCE);
        Objects.requireNonNull(lookupOrThrow);
        final Optional<Holder.Reference<GameTestInstance>> optional = (Optional<Holder.Reference<GameTestInstance>>)test.flatMap((Function<? super ResourceKey<GameTestInstance>, ? extends Optional<?>>)lookupOrThrow::get);
        if (optional.isEmpty()) {
            source.sendFailure(Component.translatable("commands.test.error.non_existant_test", testInstanceBlockEntity.getTestName()));
            return Optional.empty();
        }
        final Holder.Reference<GameTestInstance> reference = optional.get();
        final GameTestInfo gameTestInfo = new GameTestInfo(reference, testInstanceBlockEntity.getRotation(), level, retryOptions);
        gameTestInfo.setTestBlockPos(pos);
        return verifyStructureExists(source, gameTestInfo.getStructure()) ? Optional.of(gameTestInfo) : Optional.empty();
    }
    
    private static int createNewStructure(final CommandSourceStack source, final Identifier id, final int width, final int height, final int depth) throws CommandSyntaxException {
        if (width <= 48 && height <= 48 && depth <= 48) {
            final ServerLevel level = source.getLevel();
            final BlockPos blockPos = createTestPositionAround(source);
            final TestInstanceBlockEntity testInstanceBlockEntity = StructureUtils.createNewEmptyTest(id, blockPos, new Vec3i(width, height, depth), Rotation.NONE, level);
            final BlockPos structurePos = testInstanceBlockEntity.getStructurePos();
            final BlockPos blockPos2 = structurePos.offset(width - 1, 0, depth - 1);
            BlockPos.betweenClosedStream(structurePos, blockPos2).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.BEDROCK.defaultBlockState()));
            source.sendSuccess(() -> Component.translatable("commands.test.create.success", testInstanceBlockEntity.getTestName()), true);
            return 1;
        }
        throw TestCommand.TOO_LARGE.create(48);
    }
    
    private static int showPos(final CommandSourceStack source, final String variableName) throws CommandSyntaxException {
        final ServerPlayer playerOrException = source.getPlayerOrException();
        final BlockHitResult blockHitResult = (BlockHitResult)playerOrException.pick(10.0, 1.0f, false);
        final BlockPos blockPos = blockHitResult.getBlockPos();
        final ServerLevel level = source.getLevel();
        Optional<BlockPos> optional = StructureUtils.findTestContainingPos(blockPos, 15, level);
        if (optional.isEmpty()) {
            optional = StructureUtils.findTestContainingPos(blockPos, 250, level);
        }
        if (optional.isEmpty()) {
            throw TestCommand.NO_TEST_CONTAINING.create(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }
        final BlockEntity blockEntity = level.getBlockEntity(optional.get());
        if (blockEntity instanceof final TestInstanceBlockEntity testInstanceBlockEntity) {
            final BlockPos var13 = testInstanceBlockEntity.getStructurePos();
            final BlockPos blockPos2 = blockPos.subtract(var13);
            final String string = blockPos2.getX() + ", " + blockPos2.getY() + ", " + blockPos2.getZ();
            final String string2 = testInstanceBlockEntity.getTestName().getString();
            final MutableComponent component = Component.translatable("commands.test.coordinates", blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()).setStyle(Style.EMPTY.withBold(true).withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent.ShowText(Component.translatable("commands.test.coordinates.copy"))).withClickEvent(new ClickEvent.CopyToClipboard("final BlockPos " + variableName + " = new BlockPos(" + string + ");")));
            source.sendSuccess(() -> Component.translatable("commands.test.relative_position", string1, component), false);
            playerOrException.connection.send(new ClientboundGameTestHighlightPosPacket(blockPos, blockPos2));
            return 1;
        }
        throw TestCommand.TEST_INSTANCE_COULD_NOT_BE_FOUND.create();
    }
    
    private static int stopTests() {
        GameTestTicker.SINGLETON.clear();
        return 1;
    }
    
    public static int trackAndStartRunner(final CommandSourceStack source, final GameTestRunner testRunner) {
        testRunner.addListener(new TestBatchSummaryDisplayer(source));
        final MultipleTestTracker multipleTestTracker = new MultipleTestTracker(testRunner.getTestInfos());
        multipleTestTracker.addListener(new TestSummaryDisplayer(source, multipleTestTracker));
        multipleTestTracker.addFailureListener(gameTestInfo -> FailedTestTracker.rememberFailedTest(gameTestInfo.getTestHolder()));
        testRunner.start();
        return 1;
    }
    
    private static int exportTestStructure(final CommandSourceStack source, final Holder<GameTestInstance> testInstance) {
        final ServerLevel level = source.getLevel();
        final Identifier structure = testInstance.value().structure();
        Objects.requireNonNull(source);
        return TestInstanceBlockEntity.export(level, structure, source::sendSystemMessage) ? 1 : 0;
    }
    
    private static boolean verifyStructureExists(final CommandSourceStack source, final Identifier structure) {
        if (source.getLevel().getStructureManager().get(structure).isEmpty()) {
            source.sendFailure(Component.translatable("commands.test.error.structure_not_found", Component.translationArg(structure)));
            return false;
        }
        return true;
    }
    
    private static BlockPos createTestPositionAround(final CommandSourceStack source) {
        final BlockPos blockPos = BlockPos.containing(source.getPosition());
        final int y = source.getLevel().getHeightmapPos(Heightmap.Types.WORLD_SURFACE, blockPos).getY();
        return new BlockPos(blockPos.getX(), y, blockPos.getZ() + 3);
    }
    
    static {
        CLEAR_NO_TESTS = new SimpleCommandExceptionType(Component.translatable("commands.test.clear.error.no_tests"));
        RESET_NO_TESTS = new SimpleCommandExceptionType(Component.translatable("commands.test.reset.error.no_tests"));
        TEST_INSTANCE_COULD_NOT_BE_FOUND = new SimpleCommandExceptionType(Component.translatable("commands.test.error.test_instance_not_found"));
        NO_STRUCTURES_TO_EXPORT = new SimpleCommandExceptionType(Component.literal("Could not find any structures to export"));
        NO_TEST_INSTANCES = new SimpleCommandExceptionType(Component.translatable("commands.test.error.no_test_instances"));
        NO_TEST_CONTAINING = new Dynamic3CommandExceptionType((x, y, z) -> Component.translatableEscape("commands.test.error.no_test_containing_pos", x, y, z));
        TOO_LARGE = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.test.error.too_large", object));
    }
    
    record TestBatchSummaryDisplayer(CommandSourceStack source) implements GameTestBatchListener {
        @Override
        public void testBatchStarting(final GameTestBatch batch) {
            this.source.sendSuccess(() -> Component.translatable("commands.test.batch.starting", batch.environment().getRegisteredName(), batch.index()), true);
        }
        
        @Override
        public void testBatchFinished(final GameTestBatch batch) {
        }
    }
    
    record TestSummaryDisplayer(CommandSourceStack source, MultipleTestTracker tracker) implements GameTestListener {
        @Override
        public void testStructureLoaded(final GameTestInfo testInfo) {
        }
        
        @Override
        public void testPassed(final GameTestInfo test, final GameTestRunner runner) {
            this.showTestSummaryIfAllDone();
        }
        
        @Override
        public void testFailed(final GameTestInfo test, final GameTestRunner runner) {
            this.showTestSummaryIfAllDone();
        }
        
        @Override
        public void testAddedForRerun(final GameTestInfo oldTest, final GameTestInfo newTest, final GameTestRunner runner) {
            this.tracker.addTestToTrack(newTest);
        }
        
        private void showTestSummaryIfAllDone() {
            if (this.tracker.isDone()) {
                this.source.sendSuccess(() -> Component.translatable("commands.test.summary", this.tracker.getTotalCount()).withStyle(ChatFormatting.WHITE), true);
                if (this.tracker.hasFailedRequired()) {
                    this.source.sendFailure(Component.translatable("commands.test.summary.failed", this.tracker.getFailedRequiredCount()));
                }
                else {
                    this.source.sendSuccess(() -> Component.translatable("commands.test.summary.all_required_passed").withStyle(ChatFormatting.GREEN), true);
                }
                if (this.tracker.hasFailedOptional()) {
                    this.source.sendSystemMessage(Component.translatable("commands.test.summary.optional_failed", this.tracker.getFailedOptionalCount()));
                }
            }
        }
    }
}
