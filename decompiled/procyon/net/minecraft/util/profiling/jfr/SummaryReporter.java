// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr;

import net.minecraft.server.Bootstrap;
import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.nio.file.OpenOption;
import org.apache.commons.lang3.StringUtils;
import java.util.Objects;
import net.minecraft.util.profiling.jfr.parse.JfrStatsParser;
import java.nio.file.Path;
import org.slf4j.Logger;

public class SummaryReporter
{
    private static final Logger LOGGER;
    private final Runnable onDeregistration;
    
    protected SummaryReporter(final Runnable onDeregistration) {
        this.onDeregistration = onDeregistration;
    }
    
    public void recordingStopped(final Path outputPath) {
        if (outputPath != null) {
            this.onDeregistration.run();
            infoWithFallback(() -> "Dumped flight recorder profiling to " + String.valueOf(outputPath));
            JfrStatsResult jfrStatsResult;
            try {
                jfrStatsResult = JfrStatsParser.parse(outputPath);
            }
            catch (final Throwable var5) {
                warnWithFallback(() -> "Failed to parse JFR recording", var5);
                return;
            }
            try {
                final JfrStatsResult obj = jfrStatsResult;
                Objects.requireNonNull(obj);
                infoWithFallback(obj::asJson);
                final Path path = outputPath.resolveSibling("jfr-report-" + StringUtils.substringBefore(outputPath.getFileName().toString(), ".jfr") + ".json");
                Files.writeString(path, jfrStatsResult.asJson(), StandardOpenOption.CREATE);
                infoWithFallback(() -> "Dumped recording summary to " + String.valueOf(path));
            }
            catch (final Throwable var6) {
                warnWithFallback(() -> "Failed to output JFR report", var6);
            }
        }
    }
    
    private static void infoWithFallback(final Supplier<String> message) {
        if (LogUtils.isLoggerActive()) {
            SummaryReporter.LOGGER.info(message.get());
        }
        else {
            Bootstrap.realStdoutPrintln(message.get());
        }
    }
    
    private static void warnWithFallback(final Supplier<String> message, final Throwable throwable) {
        if (LogUtils.isLoggerActive()) {
            SummaryReporter.LOGGER.warn(message.get(), throwable);
        }
        else {
            Bootstrap.realStdoutPrintln(message.get());
            throwable.printStackTrace(Bootstrap.STDOUT);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
