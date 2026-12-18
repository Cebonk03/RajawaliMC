// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.logging.LogUtils;
import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.core.Vec3i;
import java.time.Duration;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.biome.Biome;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import com.mojang.datafixers.util.Pair;
import com.google.common.base.Stopwatch;
import net.minecraft.util.Util;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import com.mojang.datafixers.util.Either;
import net.minecraft.tags.TagKey;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceOrTagKeyArgument;
import net.minecraft.core.registries.Registries;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import org.slf4j.Logger;

public class LocateCommand
{
    private static final Logger LOGGER;
    private static final DynamicCommandExceptionType ERROR_STRUCTURE_NOT_FOUND;
    private static final DynamicCommandExceptionType ERROR_STRUCTURE_INVALID;
    private static final DynamicCommandExceptionType ERROR_BIOME_NOT_FOUND;
    private static final DynamicCommandExceptionType ERROR_POI_NOT_FOUND;
    private static final int MAX_STRUCTURE_SEARCH_RADIUS = 100;
    private static final int MAX_BIOME_SEARCH_RADIUS = 6400;
    private static final int BIOME_SAMPLE_RESOLUTION_HORIZONTAL = 32;
    private static final int BIOME_SAMPLE_RESOLUTION_VERTICAL = 64;
    private static final int POI_SEARCH_RADIUS = 256;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("locate").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("structure").then(Commands.argument("structure", (ArgumentType<Object>)ResourceOrTagKeyArgument.resourceOrTagKey((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE)).executes(commandContext -> locateStructure(commandContext.getSource(), ResourceOrTagKeyArgument.getResourceOrTagKey(commandContext, "structure", Registries.STRUCTURE, LocateCommand.ERROR_STRUCTURE_INVALID))))).then(Commands.literal("biome").then(Commands.argument("biome", (ArgumentType<Object>)ResourceOrTagArgument.resourceOrTag(context, (ResourceKey<? extends Registry<Object>>)Registries.BIOME)).executes(context1 -> locateBiome(context1.getSource(), ResourceOrTagArgument.getResourceOrTag(context1, "biome", Registries.BIOME))))).then(Commands.literal("poi").then(Commands.argument("poi", (ArgumentType<Object>)ResourceOrTagArgument.resourceOrTag(context, (ResourceKey<? extends Registry<Object>>)Registries.POINT_OF_INTEREST_TYPE)).executes(context1 -> locatePoi(context1.getSource(), ResourceOrTagArgument.getResourceOrTag(context1, "poi", Registries.POINT_OF_INTEREST_TYPE))))));
    }
    
    private static Optional<? extends HolderSet.ListBacked<Structure>> getHolders(final ResourceOrTagKeyArgument.Result<Structure> structure, final Registry<Structure> structureRegistry) {
        final Either<ResourceKey<Structure>, TagKey<Structure>> unwrap = structure.unwrap();
        final Function<Object, Optional> function = resourceKey -> structureRegistry.get(resourceKey).map(holder -> HolderSet.direct(holder));
        Objects.requireNonNull(structureRegistry);
        return (Optional<? extends HolderSet.ListBacked<Structure>>)unwrap.map((Function<? super ResourceKey<Structure>, ?>)function, (Function<? super TagKey<Structure>, ?>)structureRegistry::get);
    }
    
    private static int locateStructure(final CommandSourceStack source, final ResourceOrTagKeyArgument.Result<Structure> structure) throws CommandSyntaxException {
        final Registry<Structure> registry = source.getLevel().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Structure>>)Registries.STRUCTURE);
        final HolderSet<Structure> holderSet = (HolderSet<Structure>)getHolders(structure, registry).orElseThrow(() -> LocateCommand.ERROR_STRUCTURE_INVALID.create(structure.asPrintable()));
        final BlockPos blockPos = BlockPos.containing(source.getPosition());
        final ServerLevel level = source.getLevel();
        final Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        final Pair<BlockPos, Holder<Structure>> pair = level.getChunkSource().getGenerator().findNearestMapStructure(level, holderSet, blockPos, 100, false);
        stopwatch.stop();
        if (pair == null) {
            throw LocateCommand.ERROR_STRUCTURE_NOT_FOUND.create(structure.asPrintable());
        }
        return showLocateResult(source, structure, blockPos, pair, "commands.locate.structure.success", false, stopwatch.elapsed());
    }
    
    private static int locateBiome(final CommandSourceStack source, final ResourceOrTagArgument.Result<Biome> biome) throws CommandSyntaxException {
        final BlockPos blockPos = BlockPos.containing(source.getPosition());
        final Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        final Pair<BlockPos, Holder<Biome>> pair = source.getLevel().findClosestBiome3d(biome, blockPos, 6400, 32, 64);
        stopwatch.stop();
        if (pair == null) {
            throw LocateCommand.ERROR_BIOME_NOT_FOUND.create(biome.asPrintable());
        }
        return showLocateResult(source, biome, blockPos, pair, "commands.locate.biome.success", true, stopwatch.elapsed());
    }
    
    private static int locatePoi(final CommandSourceStack source, final ResourceOrTagArgument.Result<PoiType> poiType) throws CommandSyntaxException {
        final BlockPos blockPos = BlockPos.containing(source.getPosition());
        final ServerLevel level = source.getLevel();
        final Stopwatch stopwatch = Stopwatch.createStarted(Util.TICKER);
        final Optional<Pair<Holder<PoiType>, BlockPos>> optional = level.getPoiManager().findClosestWithType(poiType, blockPos, 256, PoiManager.Occupancy.ANY);
        stopwatch.stop();
        if (optional.isEmpty()) {
            throw LocateCommand.ERROR_POI_NOT_FOUND.create(poiType.asPrintable());
        }
        return showLocateResult(source, poiType, blockPos, optional.get().swap(), "commands.locate.poi.success", false, stopwatch.elapsed());
    }
    
    public static int showLocateResult(final CommandSourceStack source, final ResourceOrTagArgument.Result<?> result, final BlockPos sourcePosition, final Pair<BlockPos, ? extends Holder<?>> resultWithPosition, final String translationKey, final boolean absoluteY, final Duration duration) {
        final String string = result.unwrap().map(reference -> result.asPrintable(), named -> result.asPrintable() + " (" + resultWithPosition.getSecond().getRegisteredName());
        return showLocateResult(source, sourcePosition, resultWithPosition, translationKey, absoluteY, string, duration);
    }
    
    public static int showLocateResult(final CommandSourceStack source, final ResourceOrTagKeyArgument.Result<?> result, final BlockPos sourcePosition, final Pair<BlockPos, ? extends Holder<?>> resultWithPosition, final String translationKey, final boolean absoluteY, final Duration duration) {
        final String string = result.unwrap().map(resourceKey -> resourceKey.identifier().toString(), tagKey -> "#" + String.valueOf(tagKey.location()) + " (" + resultWithPosition.getSecond().getRegisteredName());
        return showLocateResult(source, sourcePosition, resultWithPosition, translationKey, absoluteY, string, duration);
    }
    
    private static int showLocateResult(final CommandSourceStack source, final BlockPos sourcePosition, final Pair<BlockPos, ? extends Holder<?>> resultWithoutPosition, final String translationKey, final boolean absoluteY, final String elementName, final Duration duration) {
        final BlockPos blockPos = resultWithoutPosition.getFirst();
        final int i = absoluteY ? Mth.floor(Mth.sqrt((float)sourcePosition.distSqr(blockPos))) : Mth.floor(dist(sourcePosition.getX(), sourcePosition.getZ(), blockPos.getX(), blockPos.getZ()));
        final String string = absoluteY ? String.valueOf(blockPos.getY()) : "~";
        final Component component = ComponentUtils.wrapInSquareBrackets(Component.translatable("chat.coordinates", blockPos.getX(), string, blockPos.getZ())).withStyle(style -> style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent.SuggestCommand("/tp @s " + blockPos.getX() + " " + string + " " + blockPos.getZ())).withHoverEvent(new HoverEvent.ShowText(Component.translatable("chat.coordinates.tooltip"))));
        source.sendSuccess(() -> Component.translatable(translationKey, elementName, component, i), false);
        LocateCommand.LOGGER.info("Locating element {} took {} ms", elementName, duration.toMillis());
        return i;
    }
    
    private static float dist(final int x1, final int z1, final int x2, final int z2) {
        final int i = x2 - x1;
        final int i2 = z2 - z1;
        return (float)Math.hypot(i, i2);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_STRUCTURE_NOT_FOUND = new DynamicCommandExceptionType(structureType -> Component.translatableEscape("commands.locate.structure.not_found", structureType));
        ERROR_STRUCTURE_INVALID = new DynamicCommandExceptionType(structureType -> Component.translatableEscape("commands.locate.structure.invalid", structureType));
        ERROR_BIOME_NOT_FOUND = new DynamicCommandExceptionType(biomeType -> Component.translatableEscape("commands.locate.biome.not_found", biomeType));
        ERROR_POI_NOT_FOUND = new DynamicCommandExceptionType(biomeType -> Component.translatableEscape("commands.locate.poi.not_found", biomeType));
    }
}
