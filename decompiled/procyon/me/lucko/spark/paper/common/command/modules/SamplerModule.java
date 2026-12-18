// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.command.modules;

import net.kyori.adventure.text.ComponentBuilder;
import me.lucko.spark.paper.common.sampler.source.ClassSourceLookup;
import me.lucko.spark.paper.common.sampler.java.MergeStrategy;
import com.google.common.collect.Iterables;
import java.nio.file.Path;
import me.lucko.spark.paper.proto.SparkSamplerProtos;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import me.lucko.spark.paper.common.activitylog.Activity;
import net.kyori.adventure.text.event.ClickEvent;
import me.lucko.spark.paper.lib.protobuf.AbstractMessageLite;
import java.util.Iterator;
import me.lucko.spark.paper.common.ws.ViewerSocket;
import me.lucko.spark.paper.lib.bytesocks.BytesocksClient;
import java.util.concurrent.CompletableFuture;
import me.lucko.spark.paper.common.tick.TickHook;
import java.util.function.Supplier;
import java.util.Set;
import me.lucko.spark.paper.common.sampler.Sampler;
import java.util.logging.Level;
import me.lucko.spark.paper.common.util.FormatUtil;
import me.lucko.spark.paper.common.sampler.async.AsyncSampler;
import net.kyori.adventure.text.TextComponent;
import java.util.concurrent.TimeUnit;
import me.lucko.spark.paper.common.sampler.SamplerBuilder;
import me.lucko.spark.paper.common.sampler.ThreadGrouper;
import me.lucko.spark.paper.common.sampler.ThreadDumper;
import me.lucko.spark.paper.common.sampler.SamplerMode;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.Component;
import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.sender.CommandSender;
import me.lucko.spark.paper.common.SparkPlatform;
import java.util.List;
import me.lucko.spark.paper.common.command.tabcomplete.CompletionSupplier;
import me.lucko.spark.paper.common.command.tabcomplete.TabCompleter;
import java.util.Collection;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import me.lucko.spark.paper.common.command.Command;
import java.util.function.Consumer;
import me.lucko.spark.paper.common.command.CommandModule;

public class SamplerModule implements CommandModule
{
    @Override
    public void registerCommands(final Consumer<Command> consumer) {
        consumer.accept(Command.builder().aliases("profiler", "sampler").allowSubCommand(true).argumentUsage("info", "", null).argumentUsage("open", "", null).argumentUsage("start", "timeout", "timeout seconds").argumentUsage("start", "thread *", null).argumentUsage("start", "thread", "thread name").argumentUsage("start", "only-ticks-over", "tick length millis").argumentUsage("start", "interval", "interval millis").argumentUsage("start", "alloc", null).argumentUsage("stop", "", null).argumentUsage("cancel", "", null).executor(this::profiler).tabCompleter((platform, sender, arguments) -> {
            List<String> opts = Collections.emptyList();
            if (arguments.size() > 0) {
                final String subCommand = arguments.get(0);
                if (subCommand.equals("stop") || subCommand.equals("upload")) {
                    new ArrayList(Arrays.asList("--comment", "--save-to-file"));
                    final ArrayList list2;
                    opts = list2;
                    opts.removeAll(arguments);
                }
                if (subCommand.equals("start")) {
                    new ArrayList(Arrays.asList("--timeout", "--regex", "--combine-all", "--not-combined", "--interval", "--only-ticks-over", "--force-java-sampler", "--alloc", "--alloc-live-only"));
                    final ArrayList list3;
                    opts = list3;
                    opts.removeAll(arguments);
                    opts.add("--thread");
                }
            }
            return TabCompleter.create().at(0, CompletionSupplier.startsWith((Collection)Arrays.asList("info", "start", "open", "stop", "cancel"))).from(1, CompletionSupplier.startsWith((Collection)opts)).complete(arguments);
        }).build());
    }
    
    private void profiler(final SparkPlatform platform, final CommandSender sender, final CommandResponseHandler resp, final Arguments arguments) {
        final String subCommand = (arguments.subCommand() == null) ? "" : arguments.subCommand();
        if (subCommand.equals("info") || arguments.boolFlag("info")) {
            this.profilerInfo(platform, resp);
            return;
        }
        if (subCommand.equals("open") || arguments.boolFlag("open")) {
            this.profilerOpen(platform, sender, resp, arguments);
            return;
        }
        if (subCommand.equals("trust-viewer") || arguments.boolFlag("trust-viewer")) {
            this.profilerTrustViewer(platform, sender, resp, arguments);
            return;
        }
        if (subCommand.equals("cancel") || arguments.boolFlag("cancel")) {
            this.profilerCancel(platform, resp);
            return;
        }
        if (subCommand.equals("stop") || subCommand.equals("upload") || arguments.boolFlag("stop") || arguments.boolFlag("upload")) {
            this.profilerStop(platform, sender, resp, arguments);
            return;
        }
        if (subCommand.equals("start") || arguments.boolFlag("start")) {
            this.profilerStart(platform, sender, resp, arguments);
            return;
        }
        if (arguments.raw().isEmpty()) {
            this.profilerInfo(platform, resp);
        }
        else {
            this.profilerStart(platform, sender, resp, arguments);
        }
    }
    
    private void profilerStart(final SparkPlatform platform, final CommandSender sender, final CommandResponseHandler resp, final Arguments arguments) {
        final Sampler previousSampler = platform.getSamplerContainer().getActiveSampler();
        if (previousSampler != null) {
            if (!previousSampler.isRunningInBackground()) {
                this.profilerInfo(platform, resp);
                return;
            }
            resp.replyPrefixed(Component.text("Stopping the background profiler before starting... please wait"));
            previousSampler.stop(true);
            platform.getSamplerContainer().unsetActiveSampler(previousSampler);
        }
        final int timeoutSeconds = arguments.intFlag("timeout");
        if (timeoutSeconds != -1 && timeoutSeconds <= 10) {
            resp.replyPrefixed(Component.text("The specified timeout is not long enough for accurate results to be formed. Please choose a value greater than 10.", NamedTextColor.RED));
            return;
        }
        if (timeoutSeconds != -1 && timeoutSeconds < 30) {
            resp.replyPrefixed(Component.text("The accuracy of the output will significantly improve when the profiler is able to run for longer periods. Consider setting a timeout value over 30 seconds."));
        }
        final SamplerMode mode = arguments.boolFlag("alloc") ? SamplerMode.ALLOCATION : SamplerMode.EXECUTION;
        final boolean allocLiveOnly = arguments.boolFlag("alloc-live-only");
        double interval = arguments.doubleFlag("interval");
        if (interval <= 0.0) {
            interval = mode.defaultInterval();
        }
        final boolean ignoreSleeping = arguments.boolFlag("ignore-sleeping");
        final boolean forceJavaSampler = arguments.boolFlag("force-java-sampler");
        final Set<String> threads = arguments.stringFlag("thread");
        ThreadDumper threadDumper;
        if (threads.isEmpty()) {
            threadDumper = platform.getPlugin().getDefaultThreadDumper();
        }
        else if (threads.contains("*")) {
            threadDumper = ThreadDumper.ALL;
        }
        else if (arguments.boolFlag("regex")) {
            threadDumper = new ThreadDumper.Regex(threads);
        }
        else {
            threadDumper = new ThreadDumper.Specific(threads);
        }
        Supplier<ThreadGrouper> threadGrouper;
        if (arguments.boolFlag("combine-all")) {
            threadGrouper = ThreadGrouper.AS_ONE;
        }
        else if (arguments.boolFlag("not-combined")) {
            threadGrouper = ThreadGrouper.BY_NAME;
        }
        else {
            threadGrouper = ThreadGrouper.BY_POOL;
        }
        final int ticksOver = arguments.intFlag("only-ticks-over");
        TickHook tickHook = null;
        if (ticksOver != -1) {
            tickHook = platform.getTickHook();
            if (tickHook == null) {
                resp.replyPrefixed(Component.text("Tick counting is not supported!", NamedTextColor.RED));
                return;
            }
        }
        resp.broadcastPrefixed(Component.text("Starting a new profiler, please wait..."));
        final SamplerBuilder builder = new SamplerBuilder();
        builder.mode(mode);
        builder.threadDumper(threadDumper);
        builder.threadGrouper(threadGrouper);
        if (timeoutSeconds != -1) {
            builder.completeAfter(timeoutSeconds, TimeUnit.SECONDS);
        }
        builder.samplingInterval(interval);
        builder.ignoreSleeping(ignoreSleeping);
        builder.forceJavaSampler(forceJavaSampler);
        builder.allocLiveOnly(allocLiveOnly);
        if (ticksOver != -1) {
            builder.ticksOver(ticksOver, tickHook);
        }
        Sampler sampler;
        try {
            sampler = builder.start(platform);
        }
        catch (final UnsupportedOperationException e) {
            resp.replyPrefixed(Component.text(e.getMessage(), NamedTextColor.RED));
            return;
        }
        platform.getSamplerContainer().setActiveSampler(sampler);
        resp.broadcastPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text(((mode == SamplerMode.ALLOCATION) ? "Allocation Profiler" : "Profiler") + " is now running!", NamedTextColor.GOLD))).append(Component.space())).append(Component.text("(" + ((sampler instanceof AsyncSampler) ? "async" : "built-in java") + ")", NamedTextColor.DARK_GRAY))).build());
        if (timeoutSeconds == -1) {
            resp.broadcastPrefixed(Component.text("It will run in the background until it is stopped by an admin."));
            resp.broadcastPrefixed(Component.text("To stop the profiler and upload the results, run:"));
            resp.broadcastPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler stop"));
            resp.broadcastPrefixed(Component.text("To view the profiler while it's running, run:"));
            resp.broadcastPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler open"));
        }
        else {
            resp.broadcastPrefixed(Component.text("The results will be automatically returned after the profiler has been running for " + FormatUtil.formatSeconds((long)timeoutSeconds) + "."));
        }
        final CompletableFuture<Sampler> future = sampler.getFuture();
        future.whenCompleteAsync((s, throwable) -> {
            if (throwable != null) {
                resp.broadcastPrefixed(Component.text("Profiler operation failed unexpectedly. Error: " + throwable, NamedTextColor.RED));
                platform.getPlugin().log(Level.SEVERE, "Profiler operation failed unexpectedly", throwable);
            }
            return;
        });
        sampler.getFuture().whenCompleteAsync((s, throwable) -> platform.getSamplerContainer().unsetActiveSampler(s));
        if (timeoutSeconds != -1) {
            final Sampler.ExportProps exportProps = this.getExportProps(platform, resp, arguments);
            final boolean saveToFile = arguments.boolFlag("save-to-file");
            future.thenAcceptAsync(s -> {
                resp.broadcastPrefixed(Component.text("The active profiler has completed! Uploading results..."));
                this.handleUpload(platform, resp, s, exportProps, saveToFile);
            });
        }
    }
    
    private void profilerInfo(final SparkPlatform platform, final CommandResponseHandler resp) {
        final Sampler sampler = platform.getSamplerContainer().getActiveSampler();
        if (sampler == null) {
            resp.replyPrefixed(Component.text("The profiler isn't running!"));
            resp.replyPrefixed(Component.text("To start a new one, run:"));
            resp.replyPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler start"));
        }
        else {
            resp.replyPrefixed(Component.text("Profiler is already running!", NamedTextColor.GOLD));
            final long runningTime = (System.currentTimeMillis() - sampler.getStartTime()) / 1000L;
            if (sampler.isRunningInBackground()) {
                resp.replyPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("It was started "))).append(Component.text("automatically", NamedTextColor.WHITE))).append(Component.text(" when spark enabled and has been running in the background for " + FormatUtil.formatSeconds(runningTime) + "."))).build());
            }
            else {
                resp.replyPrefixed(Component.text("So far, it has profiled for " + FormatUtil.formatSeconds(runningTime) + "."));
            }
            resp.replyPrefixed(Component.text("To view the profiler while it's running, run:"));
            resp.replyPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler open"));
            final long timeout = sampler.getAutoEndTime();
            if (timeout == -1L) {
                resp.replyPrefixed(Component.text("To stop the profiler and upload the results, run:"));
                resp.replyPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler stop"));
            }
            else {
                final long timeoutDiff = (timeout - System.currentTimeMillis()) / 1000L;
                resp.replyPrefixed(Component.text("It is due to complete automatically and upload results in " + FormatUtil.formatSeconds(timeoutDiff) + "."));
            }
            resp.replyPrefixed(Component.text("To cancel the profiler without uploading the results, run:"));
            resp.replyPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler cancel"));
        }
    }
    
    private void profilerOpen(final SparkPlatform platform, final CommandSender sender, final CommandResponseHandler resp, final Arguments arguments) {
        final BytesocksClient bytesocksClient = platform.getBytesocksClient();
        if (bytesocksClient == null) {
            resp.replyPrefixed(Component.text("The live viewer is not supported.", NamedTextColor.RED));
            return;
        }
        final Sampler sampler = platform.getSamplerContainer().getActiveSampler();
        if (sampler == null) {
            resp.replyPrefixed(Component.text("The profiler isn't running!"));
            resp.replyPrefixed(Component.text("To start a new one, run:"));
            resp.replyPrefixed(cmdPrompt("/" + platform.getPlugin().getCommandName() + " profiler start"));
            return;
        }
        final Sampler.ExportProps exportProps = this.getExportProps(platform, resp, arguments);
        this.handleOpen(platform, bytesocksClient, resp, sampler, exportProps);
    }
    
    private void profilerTrustViewer(final SparkPlatform platform, final CommandSender sender, final CommandResponseHandler resp, final Arguments arguments) {
        final Set<String> ids = arguments.stringFlag("id");
        if (ids.isEmpty()) {
            resp.replyPrefixed(Component.text("Please provide a client id with '--id <client id>'."));
            return;
        }
        for (final String id : ids) {
            final boolean success = platform.getTrustedKeyStore().trustPendingKey(id);
            if (success) {
                final Sampler sampler = platform.getSamplerContainer().getActiveSampler();
                if (sampler != null) {
                    for (final ViewerSocket socket : sampler.getAttachedSockets()) {
                        socket.sendClientTrustedMessage(id);
                    }
                }
                resp.replyPrefixed(Component.text("Client connected to the viewer using id '" + id + "' is now trusted."));
            }
            else {
                resp.replyPrefixed(Component.text("Unable to find pending client with id '" + id + "'."));
            }
        }
    }
    
    private void profilerCancel(final SparkPlatform platform, final CommandResponseHandler resp) {
        final Sampler sampler = platform.getSamplerContainer().getActiveSampler();
        if (sampler == null) {
            resp.replyPrefixed(Component.text("There isn't an active profiler running."));
        }
        else {
            platform.getSamplerContainer().stopActiveSampler(true);
            resp.broadcastPrefixed(Component.text("Profiler has been cancelled.", NamedTextColor.GOLD));
        }
    }
    
    private void profilerStop(final SparkPlatform platform, final CommandSender sender, final CommandResponseHandler resp, final Arguments arguments) {
        final Sampler sampler = platform.getSamplerContainer().getActiveSampler();
        if (sampler == null) {
            resp.replyPrefixed(Component.text("There isn't an active profiler running."));
        }
        else {
            platform.getSamplerContainer().unsetActiveSampler(sampler);
            sampler.stop(false);
            final boolean saveToFile = arguments.boolFlag("save-to-file");
            if (saveToFile) {
                resp.broadcastPrefixed(Component.text("Stopping the profiler & saving results, please wait..."));
            }
            else {
                resp.broadcastPrefixed(Component.text("Stopping the profiler & uploading results, please wait..."));
            }
            final Sampler.ExportProps exportProps = this.getExportProps(platform, resp, arguments);
            this.handleUpload(platform, resp, sampler, exportProps, saveToFile);
            if (platform.getBackgroundSamplerManager().restartBackgroundSampler()) {
                resp.broadcastPrefixed(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("Restarted the background profiler. "))).append(Component.text("(If you don't want this to happen, run: /" + platform.getPlugin().getCommandName() + " profiler cancel)", NamedTextColor.DARK_GRAY))).build());
            }
        }
    }
    
    private void handleUpload(final SparkPlatform platform, final CommandResponseHandler resp, final Sampler sampler, final Sampler.ExportProps exportProps, final boolean saveToFileFlag) {
        final SparkSamplerProtos.SamplerData output = sampler.toProto(platform, exportProps);
        boolean saveToFile = false;
        if (saveToFileFlag) {
            saveToFile = true;
        }
        else {
            try {
                final String key = platform.getBytebinClient().postContent((AbstractMessageLite<?, ?>)output, "application/x-spark-sampler").key();
                final String url = platform.getViewerUrl() + key;
                resp.broadcastPrefixed(Component.text("Profiler stopped & upload complete!", NamedTextColor.GOLD));
                resp.broadcast(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(url)).color((TextColor)NamedTextColor.GRAY)).clickEvent(ClickEvent.openUrl(url))).build());
                platform.getActivityLog().addToLog(Activity.urlActivity(resp.senderData(), System.currentTimeMillis(), "Profiler", url));
            }
            catch (final Exception e) {
                resp.broadcastPrefixed(Component.text("An error occurred whilst uploading the results. Attempting to save to disk instead.", NamedTextColor.RED));
                platform.getPlugin().log(Level.WARNING, "Error whilst uploading profiler results", e);
                saveToFile = true;
            }
        }
        if (saveToFile) {
            final Path file = platform.resolveSaveFile("profile", "sparkprofile");
            try {
                Files.write(file, output.toByteArray(), new OpenOption[0]);
                resp.broadcastPrefixed(Component.text("Profiler stopped & save complete!", NamedTextColor.GOLD));
                resp.broadcastPrefixed(Component.text("Data has been written to: " + file));
                resp.broadcastPrefixed(Component.text("You can view the profile file using the web app @ " + platform.getViewerUrl(), NamedTextColor.GRAY));
                platform.getActivityLog().addToLog(Activity.fileActivity(resp.senderData(), System.currentTimeMillis(), "Profiler", file.toString()));
            }
            catch (final IOException e2) {
                resp.broadcastPrefixed(Component.text("An error occurred whilst saving the data.", NamedTextColor.RED));
                platform.getPlugin().log(Level.WARNING, "Error whilst saving profiler results", e2);
            }
        }
    }
    
    private void handleOpen(final SparkPlatform platform, final BytesocksClient bytesocksClient, final CommandResponseHandler resp, final Sampler sampler, final Sampler.ExportProps exportProps) {
        try {
            final ViewerSocket socket = new ViewerSocket(platform, bytesocksClient, exportProps);
            sampler.attachSocket(socket);
            exportProps.channelInfo(socket.getPayload());
            final SparkSamplerProtos.SamplerData data = sampler.toProto(platform, exportProps);
            final String key = platform.getBytebinClient().postContent((AbstractMessageLite<?, ?>)data, "application/x-spark-sampler", "live").key();
            final String url = platform.getViewerUrl() + key;
            resp.broadcastPrefixed(Component.text("Profiler live viewer:", NamedTextColor.GOLD));
            resp.broadcast(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(url)).color((TextColor)NamedTextColor.GRAY)).clickEvent(ClickEvent.openUrl(url))).build());
            final String cmd = "/" + platform.getPlugin().getCommandName() + " profiler stop";
            resp.broadcast(Component.empty());
            resp.broadcast(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("(NOTE: this link is temporary and will expire after a short period of time. If you need a link to share with other people (e.g. in a bug report), please use ", NamedTextColor.GRAY))).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(cmd)).color((TextColor)NamedTextColor.WHITE)).clickEvent(ClickEvent.runCommand(cmd))).build())).append(Component.text(" instead.)", NamedTextColor.GRAY))).build());
            platform.getActivityLog().addToLog(Activity.urlActivity(resp.senderData(), System.currentTimeMillis(), "Profiler (live)", url));
        }
        catch (final Exception e) {
            resp.replyPrefixed(Component.text("An error occurred whilst opening the live profiler.", NamedTextColor.RED));
            platform.getPlugin().log(Level.WARNING, "Error whilst opening live profiler", e);
        }
    }
    
    private Sampler.ExportProps getExportProps(final SparkPlatform platform, final CommandResponseHandler resp, final Arguments arguments) {
        return new Sampler.ExportProps().creator(resp.senderData()).comment((String)Iterables.getFirst(arguments.stringFlag("comment"), (String)null)).mergeStrategy(arguments.boolFlag("separate-parent-calls") ? MergeStrategy.SEPARATE_PARENT_CALLS : MergeStrategy.SAME_METHOD).classSourceLookup(() -> ClassSourceLookup.create(platform));
    }
    
    private static Component cmdPrompt(final String cmd) {
        return ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text("  "))).append(((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content(cmd)).color((TextColor)NamedTextColor.WHITE)).clickEvent(ClickEvent.runCommand(cmd))).build())).build();
    }
}
