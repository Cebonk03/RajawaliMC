// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.datafixers;

import com.mojang.datafixers.types.Type;
import java.util.Iterator;
import it.unimi.dsi.fastutil.ints.IntIterator;
import java.time.temporal.Temporal;
import java.time.Duration;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.Set;
import org.slf4j.LoggerFactory;
import java.util.Collection;
import java.util.function.BiFunction;
import it.unimi.dsi.fastutil.ints.IntAVLTreeSet;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.List;
import com.mojang.datafixers.schemas.Schema;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import org.slf4j.Logger;

public class DataFixerBuilder
{
    private static final Logger LOGGER;
    private final int dataVersion;
    private final Int2ObjectSortedMap<Schema> schemas;
    private final List<DataFix> globalList;
    private final IntSortedSet fixerVersions;
    private final int minDataFixPrecacheVersion;
    
    public DataFixerBuilder(final int dataVersion) {
        this.schemas = new Int2ObjectAVLTreeMap<Schema>();
        this.globalList = new ArrayList<DataFix>();
        this.fixerVersions = new IntAVLTreeSet();
        this.minDataFixPrecacheVersion = Integer.getInteger("Paper.minPrecachedDatafixVersion", dataVersion + 1) * 10;
        this.dataVersion = dataVersion;
    }
    
    public Schema addSchema(final int version, final BiFunction<Integer, Schema, Schema> factory) {
        return this.addSchema(version, 0, factory);
    }
    
    public Schema addSchema(final int version, final int subVersion, final BiFunction<Integer, Schema, Schema> factory) {
        final int key = DataFixUtils.makeKey(version, subVersion);
        final Schema parent = this.schemas.isEmpty() ? null : this.schemas.get(DataFixerUpper.getLowestSchemaSameVersion(this.schemas, key - 1));
        final Schema schema = factory.apply(DataFixUtils.makeKey(version, subVersion), parent);
        this.addSchema(schema);
        return schema;
    }
    
    public void addSchema(final Schema schema) {
        this.schemas.put(schema.getVersionKey(), schema);
    }
    
    public void addFixer(final DataFix fix) {
        final int version = DataFixUtils.getVersion(fix.getVersionKey());
        if (version > this.dataVersion) {
            DataFixerBuilder.LOGGER.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", (Object)version, this.dataVersion);
            return;
        }
        this.globalList.add(fix);
        this.fixerVersions.add(fix.getVersionKey());
    }
    
    public Result build() {
        final DataFixerUpper fixer = new DataFixerUpper(new Int2ObjectAVLTreeMap<Schema>(this.schemas), new ArrayList<DataFix>(this.globalList), new IntAVLTreeSet(this.fixerVersions));
        return new Result(fixer);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DataFixerBuilder.class);
    }
    
    public class Result
    {
        private final DataFixerUpper fixerUpper;
        
        public Result(final DataFixerUpper fixerUpper) {
            this.fixerUpper = fixerUpper;
        }
        
        public DataFixer fixer() {
            return this.fixerUpper;
        }
        
        public CompletableFuture<?> optimize(final Set<DSL.TypeReference> requiredTypes, final Executor executor) {
            final Instant started = Instant.now();
            final List<CompletableFuture<?>> doneFutures = new ArrayList<CompletableFuture<?>>();
            final List<CompletableFuture<?>> failFutures = new ArrayList<CompletableFuture<?>>();
            final Set<String> requiredTypeNames = requiredTypes.stream().map((Function<? super Object, ?>)DSL.TypeReference::typeName).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
            final IntIterator iterator = this.fixerUpper.fixerVersions().iterator();
            while (iterator.hasNext()) {
                final int versionKey = iterator.nextInt();
                if (versionKey < DataFixerBuilder.this.minDataFixPrecacheVersion) {
                    continue;
                }
                final Schema schema = DataFixerBuilder.this.schemas.get(versionKey);
                for (final String typeName : schema.types()) {
                    if (!requiredTypeNames.contains(typeName)) {
                        continue;
                    }
                    final CompletableFuture<Void> doneFuture = CompletableFuture.runAsync(() -> {
                        final Type<?> dataType = schema.getType(() -> typeName);
                        final TypeRewriteRule rule = this.fixerUpper.getRule(DataFixUtils.getVersion(versionKey), DataFixerBuilder.this.dataVersion);
                        dataType.rewrite(rule, DataFixerUpper.OPTIMIZATION_RULE);
                        return;
                    }, executor);
                    doneFutures.add(doneFuture);
                    final CompletableFuture<?> failFuture = new CompletableFuture<Object>();
                    doneFuture.exceptionally(e -> {
                        failFuture.completeExceptionally(e);
                        return null;
                    });
                    failFutures.add(failFuture);
                }
            }
            final CompletableFuture<?> doneFuture2 = CompletableFuture.allOf((CompletableFuture<?>[])doneFutures.toArray(CompletableFuture[]::new)).thenAccept(ignored -> DataFixerBuilder.LOGGER.info("{} Datafixer optimizations took {} milliseconds", (Object)doneFutures.size(), Duration.between(started, Instant.now()).toMillis()));
            final CompletableFuture<?> failFuture2 = CompletableFuture.anyOf((CompletableFuture<?>[])failFutures.toArray(CompletableFuture[]::new));
            return CompletableFuture.anyOf(doneFuture2, failFuture2);
        }
    }
}
