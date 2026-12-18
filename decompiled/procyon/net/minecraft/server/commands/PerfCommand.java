// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.profiling.EmptyProfileResults;
import org.apache.commons.io.FileUtils;
import net.minecraft.SystemReport;
import java.nio.file.Paths;
import net.minecraft.util.FileZipper;
import java.io.IOException;
import net.minecraft.util.FileUtil;
import net.minecraft.util.profiling.metrics.storage.MetricsPersister;
import net.minecraft.SharedConstants;
import net.minecraft.util.Util;
import java.util.Locale;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.nio.file.Path;
import net.minecraft.util.profiling.ProfileResults;
import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.network.chat.Component;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import org.slf4j.Logger;

public class PerfCommand
{
    private static final Logger LOGGER;
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING;
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("perf").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).then(Commands.literal("start").executes(commandContext -> startProfilingDedicatedServer(commandContext.getSource()))).then(Commands.literal("stop").executes(context -> stopProfilingDedicatedServer(context.getSource()))));
    }
    
    private static int startProfilingDedicatedServer(final CommandSourceStack source) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        if (server.isRecordingMetrics()) {
            throw PerfCommand.ERROR_ALREADY_RUNNING.create();
        }
        final Consumer<ProfileResults> consumer = profileResults -> whenStopped(source, profileResults);
        final Consumer<Path> consumer2 = path -> saveResults(source, path, server);
        server.startRecordingMetrics(consumer, consumer2);
        source.sendSuccess(() -> Component.translatable("commands.perf.started"), false);
        return 0;
    }
    
    private static int stopProfilingDedicatedServer(final CommandSourceStack source) throws CommandSyntaxException {
        final MinecraftServer server = source.getServer();
        if (!server.isRecordingMetrics()) {
            throw PerfCommand.ERROR_NOT_RUNNING.create();
        }
        server.finishRecordingMetrics();
        return 0;
    }
    
    private static void saveResults(final CommandSourceStack source, final Path path, final MinecraftServer server) {
        final String string = String.format(Locale.ROOT, "%s-%s-%s", Util.getFilenameFormattedDateTime(), server.getWorldData().getLevelName(), SharedConstants.getCurrentVersion().id());
        String string2;
        try {
            string2 = FileUtil.findAvailableName(MetricsPersister.PROFILING_RESULTS_DIR, string, ".zip");
        }
        catch (final IOException var11) {
            source.sendFailure(Component.translatable("commands.perf.reportFailed"));
            PerfCommand.LOGGER.error("Failed to create report name", var11);
            return;
        }
        try (final FileZipper fileZipper = new FileZipper(MetricsPersister.PROFILING_RESULTS_DIR.resolve(string2))) {
            fileZipper.add(Paths.get("system.txt", new String[0]), server.fillSystemReport(new SystemReport()).toLineSeparatedString());
            fileZipper.add(path);
        }
        try {
            FileUtils.forceDelete(path.toFile());
        }
        catch (final IOException var12) {
            PerfCommand.LOGGER.warn("Failed to delete temporary profiling file {}", path, var12);
        }
        source.sendSuccess(() -> Component.translatable("commands.perf.reportSaved", string1), false);
    }
    
    private static void whenStopped(final CommandSourceStack source, final ProfileResults results) {
        if (results != EmptyProfileResults.EMPTY) {
            final int tickDuration = results.getTickDuration();
            final double d = results.getNanoDuration() / (double)TimeUtil.NANOSECONDS_PER_SECOND;
            source.sendSuccess(() -> Component.translatable("commands.perf.stopped", String.format(Locale.ROOT, "%.2f", d), tickDuration, String.format(Locale.ROOT, "%.2f", tickDuration / d)), false);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ERROR_NOT_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.perf.notRunning"));
        ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(Component.translatable("commands.perf.alreadyRunning"));
    }
}
