// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import java.util.stream.Stream;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.Message;
import net.minecraft.commands.SharedSuggestionProvider;
import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.server.packs.repository.PackRepository;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Collection;
import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.BufferedWriter;
import java.util.Optional;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Comparator;
import net.minecraft.util.GsonHelper;
import java.io.Writer;
import com.google.gson.stream.JsonWriter;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.attribute.FileAttribute;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.PackType;
import net.minecraft.SharedConstants;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.minecraft.util.FileUtil;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.ComponentArgument;
import java.util.List;
import net.minecraft.server.packs.repository.Pack;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import org.slf4j.Logger;

public class DataPackCommand
{
    private static final Logger LOGGER;
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_PACK;
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_ENABLED;
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_DISABLED;
    private static final DynamicCommandExceptionType ERROR_CANNOT_DISABLE_FEATURE;
    private static final Dynamic2CommandExceptionType ERROR_PACK_FEATURES_NOT_ENABLED;
    private static final DynamicCommandExceptionType ERROR_PACK_INVALID_NAME;
    private static final DynamicCommandExceptionType ERROR_PACK_INVALID_FULL_NAME;
    private static final DynamicCommandExceptionType ERROR_PACK_ALREADY_EXISTS;
    private static final Dynamic2CommandExceptionType ERROR_PACK_METADATA_ENCODE_FAILURE;
    private static final DynamicCommandExceptionType ERROR_PACK_IO_FAILURE;
    private static final SuggestionProvider<CommandSourceStack> SELECTED_PACKS;
    private static final SuggestionProvider<CommandSourceStack> UNSELECTED_PACKS;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("datapack").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("enable").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("name", (ArgumentType<Object>)StringArgumentType.string()).suggests(DataPackCommand.UNSELECTED_PACKS).executes(context -> enablePack(context.getSource(), getPack(context, "name", true), (currentPacks, pack) -> pack.getDefaultPosition().insert(currentPacks, pack, Pack::selectionConfig, false))).then(Commands.literal("after").then(Commands.argument("existing", (ArgumentType<Object>)StringArgumentType.string()).suggests(DataPackCommand.SELECTED_PACKS).executes(commandContext -> enablePack(commandContext.getSource(), getPack(commandContext, "name", true), (currentPacks, pack) -> currentPacks.add(currentPacks.indexOf(getPack(commandContext, "existing", false)) + 1, pack))))).then(Commands.literal("before").then(Commands.argument("existing", (ArgumentType<Object>)StringArgumentType.string()).suggests(DataPackCommand.SELECTED_PACKS).executes(context -> enablePack(context.getSource(), getPack(context, "name", true), (currentPacks, pack) -> currentPacks.add(currentPacks.indexOf(getPack(context, "existing", false)), pack))))).then(Commands.literal("last").executes(context -> enablePack(context.getSource(), getPack(context, "name", true), List::add))).then(Commands.literal("first").executes(context -> enablePack(context.getSource(), getPack(context, "name", true), (currentPacks, pack) -> currentPacks.add(0, pack)))))).then(Commands.literal("disable").then(Commands.argument("name", (ArgumentType<Object>)StringArgumentType.string()).suggests(DataPackCommand.SELECTED_PACKS).executes(commandContext -> disablePack(commandContext.getSource(), getPack(commandContext, "name", false))))).then(Commands.literal("list").executes(commandContext -> listPacks(commandContext.getSource())).then(Commands.literal("available").executes(commandContext -> listAvailablePacks(commandContext.getSource()))).then(Commands.literal("enabled").executes(commandContext -> listEnabledPacks(commandContext.getSource())))).then(Commands.literal("create").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).then(Commands.argument("id", (ArgumentType<Object>)StringArgumentType.string()).then(Commands.argument("description", (ArgumentType<Object>)ComponentArgument.textComponent(buildContext)).executes(commandContext -> createPack(commandContext.getSource(), StringArgumentType.getString(commandContext, "id"), ComponentArgument.getResolvedComponent(commandContext, "description")))))));
    }
    
    private static int createPack(final CommandSourceStack source, final String id, final Component description) throws CommandSyntaxException {
        final Path worldPath = source.getServer().getWorldPath(LevelResource.DATAPACK_DIR);
        if (!FileUtil.isValidPathSegment(id)) {
            throw DataPackCommand.ERROR_PACK_INVALID_NAME.create(id);
        }
        if (!FileUtil.isPathPartPortable(id)) {
            throw DataPackCommand.ERROR_PACK_INVALID_FULL_NAME.create(id);
        }
        final Path path = worldPath.resolve(id);
        if (Files.exists(path, new LinkOption[0])) {
            throw DataPackCommand.ERROR_PACK_ALREADY_EXISTS.create(id);
        }
        final PackMetadataSection packMetadataSection = new PackMetadataSection(description, SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA).minorRange());
        final DataResult<JsonElement> dataResult = PackMetadataSection.SERVER_TYPE.codec().encodeStart((DynamicOps<JsonElement>)JsonOps.INSTANCE, packMetadataSection);
        final Optional<DataResult.Error<JsonElement>> optional = dataResult.error();
        if (optional.isPresent()) {
            throw DataPackCommand.ERROR_PACK_METADATA_ENCODE_FAILURE.create(id, optional.get().message());
        }
        final JsonObject jsonObject = new JsonObject();
        jsonObject.add(PackMetadataSection.SERVER_TYPE.name(), dataResult.getOrThrow());
        try {
            Files.createDirectory(path, (FileAttribute<?>[])new FileAttribute[0]);
            Files.createDirectory(path.resolve(PackType.SERVER_DATA.getDirectory()), (FileAttribute<?>[])new FileAttribute[0]);
            try (final BufferedWriter bufferedWriter = Files.newBufferedWriter(path.resolve("pack.mcmeta"), StandardCharsets.UTF_8, new OpenOption[0]);
                 final JsonWriter jsonWriter = new JsonWriter(bufferedWriter)) {
                jsonWriter.setSerializeNulls(false);
                jsonWriter.setIndent("  ");
                GsonHelper.writeValue(jsonWriter, jsonObject, null);
            }
        }
        catch (final IOException var17) {
            DataPackCommand.LOGGER.warn("Failed to create pack at {}", worldPath.toAbsolutePath(), var17);
            throw DataPackCommand.ERROR_PACK_IO_FAILURE.create(id);
        }
        source.sendSuccess(() -> Component.translatable("commands.datapack.create.success", id), true);
        return 1;
    }
    
    private static int enablePack(final CommandSourceStack source, final Pack pack, final Inserter priorityCallback) throws CommandSyntaxException {
        final PackRepository packRepository = source.getServer().getPackRepository();
        final List<Pack> list = (List<Pack>)Lists.newArrayList((Iterable<?>)packRepository.getSelectedPacks());
        priorityCallback.apply(list, pack);
        source.sendSuccess(() -> Component.translatable("commands.datapack.modify.enable", pack.getChatLink(true)), true);
        ReloadCommand.reloadPacks((Collection<String>)list.stream().map((Function<? super Object, ?>)Pack::getId).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), source);
        return list.size();
    }
    
    private static int disablePack(final CommandSourceStack source, final Pack pack) {
        final PackRepository packRepository = source.getServer().getPackRepository();
        final List<Pack> list = (List<Pack>)Lists.newArrayList((Iterable<?>)packRepository.getSelectedPacks());
        list.remove(pack);
        source.sendSuccess(() -> Component.translatable("commands.datapack.modify.disable", pack.getChatLink(true)), true);
        ReloadCommand.reloadPacks((Collection<String>)list.stream().map((Function<? super Object, ?>)Pack::getId).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()), source);
        return list.size();
    }
    
    private static int listPacks(final CommandSourceStack source) {
        return listEnabledPacks(source) + listAvailablePacks(source);
    }
    
    private static int listAvailablePacks(final CommandSourceStack source) {
        final PackRepository packRepository = source.getServer().getPackRepository();
        packRepository.reload();
        final Collection<Pack> selectedPacks = packRepository.getSelectedPacks();
        final Collection<Pack> availablePacks = packRepository.getAvailablePacks();
        final FeatureFlagSet featureFlagSet = source.enabledFeatures();
        final List<Pack> list = availablePacks.stream().filter(pack -> !selectedPacks.contains(pack) && pack.getRequestedFeatures().isSubsetOf(featureFlagSet)).toList();
        if (list.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.datapack.list.available.none"), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.datapack.list.available.success", list.size(), ComponentUtils.formatList(list, pack -> pack.getChatLink(false))), false);
        }
        return list.size();
    }
    
    private static int listEnabledPacks(final CommandSourceStack source) {
        final PackRepository packRepository = source.getServer().getPackRepository();
        packRepository.reload();
        final Collection<? extends Pack> selectedPacks = packRepository.getSelectedPacks();
        if (selectedPacks.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.datapack.list.enabled.none"), false);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.datapack.list.enabled.success", selectedPacks.size(), ComponentUtils.formatList(selectedPacks, pack -> pack.getChatLink(true))), false);
        }
        return selectedPacks.size();
    }
    
    private static Pack getPack(final CommandContext<CommandSourceStack> context, final String name, final boolean enabling) throws CommandSyntaxException {
        final String string = StringArgumentType.getString(context, name);
        final PackRepository packRepository = context.getSource().getServer().getPackRepository();
        final Pack pack = packRepository.getPack(string);
        if (pack == null) {
            throw DataPackCommand.ERROR_UNKNOWN_PACK.create(string);
        }
        final boolean flag = packRepository.getSelectedPacks().contains(pack);
        if (enabling && flag) {
            throw DataPackCommand.ERROR_PACK_ALREADY_ENABLED.create(string);
        }
        if (!enabling && !flag) {
            throw DataPackCommand.ERROR_PACK_ALREADY_DISABLED.create(string);
        }
        final FeatureFlagSet featureFlagSet = context.getSource().enabledFeatures();
        final FeatureFlagSet requestedFeatures = pack.getRequestedFeatures();
        if (!enabling && !requestedFeatures.isEmpty() && pack.getPackSource() == PackSource.FEATURE) {
            throw DataPackCommand.ERROR_CANNOT_DISABLE_FEATURE.create(string);
        }
        if (!requestedFeatures.isSubsetOf(featureFlagSet)) {
            throw DataPackCommand.ERROR_PACK_FEATURES_NOT_ENABLED.create(string, FeatureFlags.printMissingFlags(featureFlagSet, requestedFeatures));
        }
        return pack;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_UNKNOWN_PACK = new DynamicCommandExceptionType(pack -> Component.translatableEscape("commands.datapack.unknown", pack));
        ERROR_PACK_ALREADY_ENABLED = new DynamicCommandExceptionType(pack -> Component.translatableEscape("commands.datapack.enable.failed", pack));
        ERROR_PACK_ALREADY_DISABLED = new DynamicCommandExceptionType(pack -> Component.translatableEscape("commands.datapack.disable.failed", pack));
        ERROR_CANNOT_DISABLE_FEATURE = new DynamicCommandExceptionType(pack -> Component.translatableEscape("commands.datapack.disable.failed.feature", pack));
        ERROR_PACK_FEATURES_NOT_ENABLED = new Dynamic2CommandExceptionType((pack, flags) -> Component.translatableEscape("commands.datapack.enable.failed.no_flags", pack, flags));
        ERROR_PACK_INVALID_NAME = new DynamicCommandExceptionType(name -> Component.translatableEscape("commands.datapack.create.invalid_name", name));
        ERROR_PACK_INVALID_FULL_NAME = new DynamicCommandExceptionType(name -> Component.translatableEscape("commands.datapack.create.invalid_full_name", name));
        ERROR_PACK_ALREADY_EXISTS = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.datapack.create.already_exists", object));
        ERROR_PACK_METADATA_ENCODE_FAILURE = new Dynamic2CommandExceptionType((object, object1) -> Component.translatableEscape("commands.datapack.create.metadata_encode_failure", object, object1));
        ERROR_PACK_IO_FAILURE = new DynamicCommandExceptionType(object -> Component.translatableEscape("commands.datapack.create.io_failure", object));
        SELECTED_PACKS = ((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(commandContext.getSource().getServer().getPackRepository().getSelectedIds().stream().map((Function<? super String, ? extends String>)StringArgumentType::escapeIfRequired), suggestionsBuilder));
        UNSELECTED_PACKS = ((commandContext, suggestionsBuilder) -> {
            final PackRepository packRepository = commandContext.getSource().getServer().getPackRepository();
            final Collection<String> selectedIds = packRepository.getSelectedIds();
            final FeatureFlagSet featureFlagSet = commandContext.getSource().enabledFeatures();
            return SharedSuggestionProvider.suggest((Stream<String>)packRepository.getAvailablePacks().stream().filter(pack -> pack.getRequestedFeatures().isSubsetOf(featureFlagSet)).map((Function<? super Pack, ?>)Pack::getId).filter(string -> !selectedIds.contains(string)).map((Function<? super Object, ?>)StringArgumentType::escapeIfRequired), suggestionsBuilder);
        });
    }
    
    interface Inserter
    {
        void apply(final List<Pack> p0, final Pack p1) throws CommandSyntaxException;
    }
}
