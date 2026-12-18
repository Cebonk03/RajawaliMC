// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data;

import net.minecraft.server.Bootstrap;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.Objects;
import com.google.common.base.Stopwatch;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.HashSet;
import net.minecraft.WorldVersion;
import java.util.Map;
import java.util.Set;
import java.nio.file.Path;
import org.slf4j.Logger;

public class DataGenerator
{
    private static final Logger LOGGER;
    private final Path rootOutputFolder;
    private final PackOutput vanillaPackOutput;
    final Set<String> allProviderIds;
    final Map<String, DataProvider> providersToRun;
    private final WorldVersion version;
    private final boolean alwaysGenerate;
    
    public DataGenerator(final Path rootOutputFolder, final WorldVersion version, final boolean alwaysGenerate) {
        this.allProviderIds = new HashSet<String>();
        this.providersToRun = new LinkedHashMap<String, DataProvider>();
        this.rootOutputFolder = rootOutputFolder;
        this.vanillaPackOutput = new PackOutput(this.rootOutputFolder);
        this.version = version;
        this.alwaysGenerate = alwaysGenerate;
    }
    
    public void run() throws IOException {
        final HashCache hashCache = new HashCache(this.rootOutputFolder, this.allProviderIds, this.version);
        final Stopwatch stopwatch = Stopwatch.createStarted();
        final Stopwatch stopwatch2 = Stopwatch.createUnstarted();
        this.providersToRun.forEach((providerName, dataProvider) -> {
            if (!this.alwaysGenerate && !hashCache.shouldRunInThisVersion(providerName)) {
                DataGenerator.LOGGER.debug("Generator {} already run for version {}", providerName, this.version.name());
            }
            else {
                DataGenerator.LOGGER.info("Starting provider: {}", providerName);
                stopwatch1.start();
                Objects.requireNonNull(dataProvider);
                hashCache.applyUpdate(hashCache.generateUpdate(providerName, dataProvider::run).join());
                stopwatch1.stop();
                DataGenerator.LOGGER.info("{} finished after {} ms", providerName, stopwatch1.elapsed(TimeUnit.MILLISECONDS));
                stopwatch1.reset();
            }
            return;
        });
        DataGenerator.LOGGER.info("All providers took: {} ms", (Object)stopwatch.elapsed(TimeUnit.MILLISECONDS));
        hashCache.purgeStaleAndWrite();
    }
    
    public PackGenerator getVanillaPack(final boolean toRun) {
        return new PackGenerator(toRun, "vanilla", this.vanillaPackOutput);
    }
    
    public PackGenerator getBuiltinDatapack(final boolean toRun, final String providerPrefix) {
        final Path path = this.vanillaPackOutput.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("minecraft").resolve("datapacks").resolve(providerPrefix);
        return new PackGenerator(toRun, providerPrefix, new PackOutput(path));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        Bootstrap.bootStrap();
    }
    
    public class PackGenerator
    {
        private final boolean toRun;
        private final String providerPrefix;
        private final PackOutput output;
        
        PackGenerator(final boolean toRun, final String providerPrefix, final PackOutput output) {
            this.toRun = toRun;
            this.providerPrefix = providerPrefix;
            this.output = output;
        }
        
        public <T extends DataProvider> T addProvider(final DataProvider.Factory<T> factory) {
            final T dataProvider = factory.create(this.output);
            final String string = this.providerPrefix + "/" + dataProvider.getName();
            if (!DataGenerator.this.allProviderIds.add(string)) {
                throw new IllegalStateException("Duplicate provider: " + string);
            }
            if (this.toRun) {
                DataGenerator.this.providersToRun.put(string, dataProvider);
            }
            return dataProvider;
        }
    }
}
