// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockRotProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.IdentifierException;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.core.SectionPos;
import org.bukkit.event.world.AsyncStructureGenerateEvent;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.resources.Identifier;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.arguments.TemplateMirrorArgument;
import net.minecraft.commands.arguments.TemplateRotationArgument;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.core.Holder;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class PlaceCommand
{
    private static final SimpleCommandExceptionType ERROR_FEATURE_FAILED;
    private static final SimpleCommandExceptionType ERROR_JIGSAW_FAILED;
    private static final SimpleCommandExceptionType ERROR_STRUCTURE_FAILED;
    private static final DynamicCommandExceptionType ERROR_TEMPLATE_INVALID;
    private static final SimpleCommandExceptionType ERROR_TEMPLATE_FAILED;
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_TEMPLATES;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("place").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("feature").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("feature", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.CONFIGURED_FEATURE)).executes(context -> placeFeature(context.getSource(), ResourceKeyArgument.getConfiguredFeature(context, "feature"), BlockPos.containing(context.getSource().getPosition()))).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> placeFeature(context.getSource(), ResourceKeyArgument.getConfiguredFeature(context, "feature"), BlockPosArgument.getLoadedBlockPos(context, "pos")))))).then(Commands.literal("jigsaw").then(Commands.argument("pool", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.TEMPLATE_POOL)).then(Commands.argument("target", (ArgumentType<Object>)IdentifierArgument.id()).then(Commands.argument("max_depth", (ArgumentType<Object>)IntegerArgumentType.integer(1, 20)).executes(context -> placeJigsaw(context.getSource(), ResourceKeyArgument.getStructureTemplatePool(context, "pool"), IdentifierArgument.getId(context, "target"), IntegerArgumentType.getInteger(context, "max_depth"), BlockPos.containing(context.getSource().getPosition()))).then(Commands.argument("position", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> placeJigsaw(context.getSource(), ResourceKeyArgument.getStructureTemplatePool(context, "pool"), IdentifierArgument.getId(context, "target"), IntegerArgumentType.getInteger(context, "max_depth"), BlockPosArgument.getLoadedBlockPos(context, "position")))))))).then(Commands.literal("structure").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("structure", (ArgumentType<Object>)ResourceKeyArgument.key((ResourceKey<? extends Registry<Object>>)Registries.STRUCTURE)).executes(context -> placeStructure(context.getSource(), ResourceKeyArgument.getStructure(context, "structure"), BlockPos.containing(context.getSource().getPosition()))).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> placeStructure(context.getSource(), ResourceKeyArgument.getStructure(context, "structure"), BlockPosArgument.getLoadedBlockPos(context, "pos")))))).then(Commands.literal("template").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("template", (ArgumentType<Object>)IdentifierArgument.id()).suggests(PlaceCommand.SUGGEST_TEMPLATES).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPos.containing(context.getSource().getPosition()), Rotation.NONE, Mirror.NONE, 1.0f, 0, false)).then(Commands.argument("pos", (ArgumentType<Object>)BlockPosArgument.blockPos()).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), Rotation.NONE, Mirror.NONE, 1.0f, 0, false)).then(Commands.argument("rotation", (ArgumentType<Object>)TemplateRotationArgument.templateRotation()).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), TemplateRotationArgument.getRotation(context, "rotation"), Mirror.NONE, 1.0f, 0, false)).then(Commands.argument("mirror", TemplateMirrorArgument.templateMirror()).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), TemplateRotationArgument.getRotation(context, "rotation"), TemplateMirrorArgument.getMirror(context, "mirror"), 1.0f, 0, false)).then(Commands.argument("integrity", (ArgumentType<Object>)FloatArgumentType.floatArg(0.0f, 1.0f)).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), TemplateRotationArgument.getRotation(context, "rotation"), TemplateMirrorArgument.getMirror(context, "mirror"), FloatArgumentType.getFloat(context, "integrity"), 0, false)).then(Commands.argument("seed", (ArgumentType<Object>)IntegerArgumentType.integer()).executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), TemplateRotationArgument.getRotation(context, "rotation"), TemplateMirrorArgument.getMirror(context, "mirror"), FloatArgumentType.getFloat(context, "integrity"), IntegerArgumentType.getInteger(context, "seed"), false)).then(Commands.literal("strict").executes(context -> placeTemplate(context.getSource(), IdentifierArgument.getId(context, "template"), BlockPosArgument.getLoadedBlockPos(context, "pos"), TemplateRotationArgument.getRotation(context, "rotation"), TemplateMirrorArgument.getMirror(context, "mirror"), FloatArgumentType.getFloat(context, "integrity"), IntegerArgumentType.getInteger(context, "seed"), true)))))))))));
    }
    
    public static int placeFeature(final CommandSourceStack source, final Holder.Reference<ConfiguredFeature<?, ?>> feature, final BlockPos pos) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        final ConfiguredFeature<?, ?> configuredFeature = feature.value();
        final ChunkPos chunkPos = new ChunkPos(pos);
        checkLoaded(level, new ChunkPos(chunkPos.x - 1, chunkPos.z - 1), new ChunkPos(chunkPos.x + 1, chunkPos.z + 1));
        if (!configuredFeature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), pos)) {
            throw PlaceCommand.ERROR_FEATURE_FAILED.create();
        }
        final String string = feature.key().identifier().toString();
        source.sendSuccess(() -> Component.translatable("commands.place.feature.success", string, pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }
    
    public static int placeJigsaw(final CommandSourceStack source, final Holder<StructureTemplatePool> templatePool, final Identifier target, final int maxDepth, final BlockPos pos) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        final ChunkPos chunkPos = new ChunkPos(pos);
        checkLoaded(level, chunkPos, chunkPos);
        if (!JigsawPlacement.generateJigsaw(level, templatePool, target, maxDepth, pos, false)) {
            throw PlaceCommand.ERROR_JIGSAW_FAILED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.place.jigsaw.success", pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }
    
    public static int placeStructure(final CommandSourceStack source, final Holder.Reference<Structure> structure, final BlockPos pos) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        final Structure structure2 = structure.value();
        final ChunkGenerator generator = level.getChunkSource().getGenerator();
        final StructureStart structureStart = structure2.generate(structure, level.dimension(), source.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(pos), 0, level, biome -> true);
        if (!structureStart.isValid()) {
            throw PlaceCommand.ERROR_STRUCTURE_FAILED.create();
        }
        structureStart.generationEventCause = AsyncStructureGenerateEvent.Cause.COMMAND;
        final BoundingBox boundingBox = structureStart.getBoundingBox();
        final ChunkPos chunkPos = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
        final ChunkPos chunkPos2 = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
        checkLoaded(level, chunkPos, chunkPos2);
        ChunkPos.rangeClosed(chunkPos, chunkPos2).forEach(chunkPos2 -> structureStart.placeInChunk(level, level.structureManager(), generator, level.getRandom(), new BoundingBox(chunkPos2.getMinBlockX(), level.getMinY(), chunkPos2.getMinBlockZ(), chunkPos2.getMaxBlockX(), level.getMaxY() + 1, chunkPos2.getMaxBlockZ()), chunkPos2));
        final String string = structure.key().identifier().toString();
        source.sendSuccess(() -> Component.translatable("commands.place.structure.success", string, pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }
    
    public static int placeTemplate(final CommandSourceStack source, final Identifier template, final BlockPos pos, final Rotation rotation, final Mirror mirror, final float integrity, final int seed, final boolean strict) throws CommandSyntaxException {
        final ServerLevel level = source.getLevel();
        final StructureTemplateManager structureManager = level.getStructureManager();
        Optional<StructureTemplate> optional;
        try {
            optional = structureManager.get(template);
        }
        catch (final IdentifierException var14) {
            throw PlaceCommand.ERROR_TEMPLATE_INVALID.create(template);
        }
        if (optional.isEmpty()) {
            throw PlaceCommand.ERROR_TEMPLATE_INVALID.create(template);
        }
        final StructureTemplate structureTemplate = optional.get();
        checkLoaded(level, new ChunkPos(pos), new ChunkPos(pos.offset(structureTemplate.getSize())));
        final StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setMirror(mirror).setRotation(rotation).setKnownShape(strict);
        if (integrity < 1.0f) {
            structurePlaceSettings.clearProcessors().addProcessor(new BlockRotProcessor(integrity)).setRandom(StructureBlockEntity.createRandom(seed));
        }
        final boolean flag = structureTemplate.placeInWorld(level, pos, pos, structurePlaceSettings, StructureBlockEntity.createRandom(seed), 0x2 | (strict ? 816 : 0));
        if (!flag) {
            throw PlaceCommand.ERROR_TEMPLATE_FAILED.create();
        }
        source.sendSuccess(() -> Component.translatable("commands.place.template.success", Component.translationArg(template), pos.getX(), pos.getY(), pos.getZ()), true);
        return 1;
    }
    
    private static void checkLoaded(final ServerLevel level, final ChunkPos start, final ChunkPos end) throws CommandSyntaxException {
        if (ChunkPos.rangeClosed(start, end).filter(chunkPos -> !level.isLoaded(chunkPos.getWorldPosition())).findAny().isPresent()) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
    }
    
    static {
        ERROR_FEATURE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.feature.failed"));
        ERROR_JIGSAW_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.jigsaw.failed"));
        ERROR_STRUCTURE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.structure.failed"));
        ERROR_TEMPLATE_INVALID = new DynamicCommandExceptionType(template -> Component.translatableEscape("commands.place.template.invalid", template));
        ERROR_TEMPLATE_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.place.template.failed"));
        SUGGEST_TEMPLATES = ((context, builder) -> {
            final StructureTemplateManager structureManager = context.getSource().getLevel().getStructureManager();
            return SharedSuggestionProvider.suggestResource(structureManager.listTemplates(), builder);
        });
    }
}
