// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.storage;

import com.mojang.logging.LogUtils;
import java.nio.file.Paths;
import java.time.temporal.TemporalAccessor;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Iterator;
import java.io.Writer;
import org.apache.commons.io.IOUtils;
import java.util.stream.Stream;
import net.minecraft.util.CsvOutput;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;
import java.util.stream.Collector;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.util.profiling.metrics.MetricCategory;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import net.minecraft.util.profiling.ProfileResults;
import java.util.List;
import java.util.Map;
import net.minecraft.util.profiling.metrics.MetricSampler;
import java.util.Set;
import org.slf4j.Logger;
import java.nio.file.Path;

public class MetricsPersister
{
    public static final Path PROFILING_RESULTS_DIR;
    public static final String METRICS_DIR_NAME = "metrics";
    public static final String DEVIATIONS_DIR_NAME = "deviations";
    public static final String PROFILING_RESULT_FILENAME = "profiling.txt";
    private static final Logger LOGGER;
    private final String rootFolderName;
    
    public MetricsPersister(final String rootFolderName) {
        this.rootFolderName = rootFolderName;
    }
    
    public Path saveReports(final Set<MetricSampler> samplers, final Map<MetricSampler, List<RecordedDeviation>> deviations, final ProfileResults results) {
        try {
            Files.createDirectories(MetricsPersister.PROFILING_RESULTS_DIR, (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException var8) {
            throw new UncheckedIOException(var8);
        }
        try {
            final Path path = Files.createTempDirectory("minecraft-profiling", (FileAttribute<?>[])new FileAttribute[0]);
            path.toFile().deleteOnExit();
            Files.createDirectories(MetricsPersister.PROFILING_RESULTS_DIR, (FileAttribute<?>[])new FileAttribute[0]);
            final Path path2 = path.resolve(this.rootFolderName);
            final Path path3 = path2.resolve("metrics");
            this.saveMetrics(samplers, path3);
            if (!deviations.isEmpty()) {
                this.saveDeviations(deviations, path2.resolve("deviations"));
            }
            this.saveProfilingTaskExecutionResult(results, path2);
            return path;
        }
        catch (final IOException var9) {
            throw new UncheckedIOException(var9);
        }
    }
    
    private void saveMetrics(final Set<MetricSampler> samplers, final Path path) {
        if (samplers.isEmpty()) {
            throw new IllegalArgumentException("Expected at least one sampler to persist");
        }
        final Map<MetricCategory, List<MetricSampler>> map = samplers.stream().collect((Collector<? super Object, ?, Map<MetricCategory, List<MetricSampler>>>)Collectors.groupingBy((Function<? super Object, ? extends MetricCategory>)MetricSampler::getCategory));
        map.forEach((metricCategory, list) -> this.saveCategory(metricCategory, list, path));
    }
    
    private void saveCategory(final MetricCategory category, final List<MetricSampler> samplers, final Path path) {
        final Path path2 = path.resolve(Util.sanitizeName(category.getDescription(), Identifier::validPathChar) + ".csv");
        Writer writer = null;
        try {
            Files.createDirectories(path2.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
            writer = Files.newBufferedWriter(path2, StandardCharsets.UTF_8, new OpenOption[0]);
            final CsvOutput.Builder builder = CsvOutput.builder();
            builder.addColumn("@tick");
            for (final MetricSampler metricSampler : samplers) {
                builder.addColumn(metricSampler.getName());
            }
            final CsvOutput csvOutput = builder.build(writer);
            final List<MetricSampler.SamplerResult> list = samplers.stream().map((Function<? super Object, ?>)MetricSampler::result).collect((Collector<? super Object, ?, List<MetricSampler.SamplerResult>>)Collectors.toList());
            final int min = list.stream().mapToInt(MetricSampler.SamplerResult::getFirstTick).summaryStatistics().getMin();
            for (int max = list.stream().mapToInt(MetricSampler.SamplerResult::getLastTick).summaryStatistics().getMax(), i = min; i <= max; ++i) {
                final int i2 = i;
                final Stream<String> stream = list.stream().map(samplerResult -> String.valueOf(samplerResult.valueAtTick(i1)));
                final Object[] objects = Stream.concat((Stream<?>)Stream.of(String.valueOf(i)), (Stream<?>)stream).toArray(String[]::new);
                csvOutput.writeRow(objects);
            }
            MetricsPersister.LOGGER.info("Flushed metrics to {}", path2);
        }
        catch (final Exception var18) {
            MetricsPersister.LOGGER.error("Could not save profiler results to {}", path2, var18);
        }
        finally {
            IOUtils.closeQuietly(writer);
        }
    }
    
    private void saveDeviations(final Map<MetricSampler, List<RecordedDeviation>> deviations, final Path path) {
        final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS", Locale.UK).withZone(ZoneId.systemDefault());
        deviations.forEach((metricSampler, list) -> list.forEach(recordedDeviation -> {
            final String string = dateTimeFormatter.format(recordedDeviation.timestamp);
            final Path path2 = path.resolve(Util.sanitizeName(metricSampler.getName(), Identifier::validPathChar)).resolve(String.format(Locale.ROOT, "%d@%s.txt", recordedDeviation.tick, string));
            recordedDeviation.profilerResultAtTick.saveResults(path2);
        }));
    }
    
    private void saveProfilingTaskExecutionResult(final ProfileResults results, final Path outputPath) {
        results.saveResults(outputPath.resolve("profiling.txt"));
    }
    
    static {
        PROFILING_RESULTS_DIR = Paths.get("debug/profiling", new String[0]);
        LOGGER = LogUtils.getLogger();
    }
}
