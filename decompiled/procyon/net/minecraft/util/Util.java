// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.io.File;
import java.util.concurrent.ThreadFactory;
import com.mojang.logging.LogUtils;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableList;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReport;
import com.mojang.serialization.Dynamic;
import java.util.function.UnaryOperator;
import com.mojang.datafixers.Typed;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.ReferenceList;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ReferenceImmutableList;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.function.ToIntFunction;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Executor;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.stream.Stream;
import com.mojang.datafixers.util.Pair;
import java.util.function.BiFunction;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.CharPredicate;
import net.minecraft.DefaultUncaughtExceptionHandler;
import java.util.stream.LongStream;
import java.util.Arrays;
import com.mojang.serialization.DataResult;
import java.util.stream.IntStream;
import java.nio.file.LinkOption;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.CopyOption;
import java.util.function.BooleanSupplier;
import java.nio.file.Path;
import java.time.temporal.Temporal;
import java.time.Duration;
import java.util.Optional;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.concurrent.CompletionStage;
import java.util.Objects;
import it.unimi.dsi.fastutil.objects.ObjectLists;
import java.util.concurrent.CompletableFuture;
import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.function.Supplier;
import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.net.URISyntaxException;
import java.net.URI;
import java.util.Locale;
import net.minecraft.SuppressForbidden;
import java.time.format.FormatStyle;
import net.minecraft.core.Registry;
import com.mojang.jtracy.Zone;
import com.mojang.datafixers.DataFixUtils;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.SharedConstants;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.DSL;
import net.minecraft.server.Bootstrap;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executors;
import ca.spottedleaf.concurrentutil.numa.OSNuma;
import java.util.concurrent.ExecutorService;
import java.util.function.Predicate;
import java.util.concurrent.TimeUnit;
import com.mojang.jtracy.TracyClient;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinWorkerThread;
import java.util.concurrent.atomic.AtomicInteger;
import com.google.common.util.concurrent.MoreExecutors;
import java.time.temporal.TemporalAccessor;
import java.time.ZonedDateTime;
import java.time.Instant;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.Property;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.stream.Collector;
import java.util.function.Consumer;
import java.nio.file.spi.FileSystemProvider;
import java.util.UUID;
import com.google.common.base.Ticker;
import java.util.Set;
import java.time.format.DateTimeFormatter;
import net.minecraft.TracingExecutor;
import org.slf4j.Logger;

public class Util
{
    static final Logger LOGGER;
    private static final int DEFAULT_MAX_THREADS = 255;
    private static final int DEFAULT_SAFE_FILE_OPERATION_RETRIES = 10;
    private static final String MAX_THREADS_SYSTEM_PROPERTY = "max.bg.threads";
    private static final TracingExecutor BACKGROUND_EXECUTOR;
    private static final TracingExecutor IO_POOL;
    public static final TracingExecutor DIMENSION_DATA_IO_POOL;
    private static final TracingExecutor DOWNLOAD_POOL;
    private static final DateTimeFormatter FILENAME_DATE_TIME_FORMATTER;
    public static final int LINEAR_LOOKUP_THRESHOLD = 8;
    private static final Set<String> ALLOWED_UNTRUSTED_LINK_PROTOCOLS;
    public static final long NANOS_PER_MILLI = 1000000L;
    public static TimeSource.NanoTimeSource timeSource;
    public static final Ticker TICKER;
    public static final UUID NIL_UUID;
    public static final FileSystemProvider ZIP_FILE_SYSTEM_PROVIDER;
    private static Consumer<String> thePauser;
    public static final double COLLISION_EPSILON = 1.0E-7;
    
    public static <K, V> Collector<Map.Entry<? extends K, ? extends V>, ?, Map<K, V>> toMap() {
        return Collectors.toMap((Function<? super Map.Entry<? extends K, ? extends V>, ? extends K>)Map.Entry::getKey, (Function<? super Map.Entry<? extends K, ? extends V>, ? extends V>)Map.Entry::getValue);
    }
    
    public static <T> Collector<T, ?, List<T>> toMutableList() {
        return (Collector<T, ?, List<T>>)Collectors.toCollection(Lists::newArrayList);
    }
    
    public static <T extends Comparable<T>> String getPropertyName(final Property<T> property, final Object value) {
        return property.getName((T)value);
    }
    
    public static String makeDescriptionId(final String type, final Identifier id) {
        return (id == null) ? (type + ".unregistered_sadface") : (type + "." + id.getNamespace() + "." + id.getPath().replace('/', '.'));
    }
    
    public static long getMillis() {
        return getNanos() / 1000000L;
    }
    
    public static long getNanos() {
        return System.nanoTime();
    }
    
    public static long getEpochMillis() {
        return Instant.now().toEpochMilli();
    }
    
    public static String getFilenameFormattedDateTime() {
        return Util.FILENAME_DATE_TIME_FORMATTER.format(ZonedDateTime.now());
    }
    
    private static TracingExecutor makeExecutor(final String name, final int priorityModifier) {
        final int i = maxAllowedExecutorThreads();
        ExecutorService directExecutorService;
        if (i <= 0) {
            directExecutorService = (ExecutorService)MoreExecutors.newDirectExecutorService();
        }
        else {
            final AtomicInteger atomicInteger = new AtomicInteger(1);
            directExecutorService = new ForkJoinPool(i, forkJoinPool -> {
                final String string = "Worker-" + name + "-" + atomicInteger.getAndIncrement();
                final ForkJoinWorkerThread forkJoinWorkerThread = new ForkJoinWorkerThread(forkJoinPool) {
                    final /* synthetic */ String val$string;
                    final /* synthetic */ String val$name;
                    
                    @Override
                    protected void onStart() {
                        TracyClient.setThreadName(this.val$string, this.val$name.hashCode());
                        super.onStart();
                    }
                    
                    @Override
                    protected void onTermination(final Throwable throwOnTermination) {
                        if (throwOnTermination != null) {
                            Util.LOGGER.warn("{} died", this.getName(), throwOnTermination);
                        }
                        else {
                            Util.LOGGER.debug("{} shutdown", this.getName());
                        }
                        super.onTermination(throwOnTermination);
                    }
                };
                forkJoinWorkerThread.setPriority(5 + priorityModifier);
                forkJoinWorkerThread.setName(string);
                return forkJoinWorkerThread;
            }, Util::onThreadException, true, 0, Integer.MAX_VALUE, 1, null, 365L, TimeUnit.DAYS);
        }
        return new TracingExecutor(directExecutorService);
    }
    
    public static int maxAllowedExecutorThreads() {
        final int cpus = OSNuma.getNativeInstance().getTotalCores() / 2;
        int maxExecutorThreads;
        if (cpus <= 4) {
            maxExecutorThreads = ((cpus <= 2) ? 1 : 2);
        }
        else if (cpus <= 8) {
            maxExecutorThreads = Math.max(3, cpus - 2);
        }
        else {
            maxExecutorThreads = cpus * 2 / 3;
        }
        maxExecutorThreads = Math.min(8, maxExecutorThreads);
        return Integer.getInteger("Paper.WorkerThreadCount", maxExecutorThreads);
    }
    
    private static int getMaxThreads() {
        final String property = System.getProperty("max.bg.threads");
        if (property != null) {
            try {
                final int i = Integer.parseInt(property);
                if (i >= 1 && i <= 255) {
                    return i;
                }
                Util.LOGGER.error("Wrong {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", property, 255);
            }
            catch (final NumberFormatException var2) {
                Util.LOGGER.error("Could not parse {} property value '{}'. Should be an integer value between 1 and {}.", "max.bg.threads", property, 255);
            }
        }
        return 255;
    }
    
    public static TracingExecutor backgroundExecutor() {
        return Util.BACKGROUND_EXECUTOR;
    }
    
    public static TracingExecutor ioPool() {
        return Util.IO_POOL;
    }
    
    public static TracingExecutor nonCriticalIoPool() {
        return Util.DOWNLOAD_POOL;
    }
    
    public static void shutdownExecutors() {
        Util.BACKGROUND_EXECUTOR.shutdownAndAwait(3L, TimeUnit.SECONDS);
        Util.IO_POOL.shutdownAndAwait(3L, TimeUnit.SECONDS);
    }
    
    private static TracingExecutor makeIoExecutor(final String name, final boolean daemon) {
        final AtomicInteger atomicInteger = new AtomicInteger(1);
        return new TracingExecutor(Executors.newCachedThreadPool(task -> {
            final Thread thread = new Thread(task);
            final String string = name + atomicInteger.getAndIncrement();
            TracyClient.setThreadName(string, name.hashCode());
            thread.setName(string);
            thread.setDaemon(daemon);
            thread.setUncaughtExceptionHandler(Util::onThreadException);
            return thread;
        }));
    }
    
    private static TracingExecutor makeExtraIoExecutor(final String namePrefix) {
        final AtomicInteger atomicInteger = new AtomicInteger(1);
        return new TracingExecutor(Executors.newFixedThreadPool(4, runnable -> {
            final Thread thread = new Thread(runnable);
            final String string2 = namePrefix + atomicInteger.getAndIncrement();
            TracyClient.setThreadName(string2, namePrefix.hashCode());
            thread.setName(string2);
            thread.setDaemon(false);
            thread.setUncaughtExceptionHandler(Util::onThreadException);
            return thread;
        }));
    }
    
    public static void throwAsRuntime(final Throwable throwable) {
        throw (throwable instanceof RuntimeException) ? throwable : new RuntimeException(throwable);
    }
    
    public static void onThreadException(final Thread thread, Throwable throwable) {
        pauseInIde(throwable);
        if (throwable instanceof CompletionException) {
            throwable = throwable.getCause();
        }
        if (throwable instanceof final ReportedException reportedException) {
            Bootstrap.realStdoutPrintln(reportedException.getReport().getFriendlyReport(ReportType.CRASH));
            System.exit(-1);
        }
        Util.LOGGER.error("Caught exception in thread {}", thread, throwable);
    }
    
    public static Type<?> fetchChoiceType(final DSL.TypeReference type, final String choiceName) {
        return SharedConstants.CHECK_DATA_FIXER_SCHEMA ? doFetchChoiceType(type, choiceName) : null;
    }
    
    private static Type<?> doFetchChoiceType(final DSL.TypeReference type, final String choiceName) {
        Type<?> type2 = null;
        try {
            type2 = DataFixers.getDataFixer().getSchema(DataFixUtils.makeKey(SharedConstants.getCurrentVersion().dataVersion().version())).getChoiceType(type, choiceName);
        }
        catch (final IllegalArgumentException var4) {
            Util.LOGGER.error("No data fixer registered for {}", choiceName);
            if (SharedConstants.IS_RUNNING_IN_IDE) {
                throw var4;
            }
        }
        return type2;
    }
    
    public static void runNamed(final Runnable task, final String name) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            final Thread thread = Thread.currentThread();
            final String name2 = thread.getName();
            thread.setName(name);
            try (final Zone zone = TracyClient.beginZone(name, SharedConstants.IS_RUNNING_IN_IDE)) {
                task.run();
            }
            finally {
                thread.setName(name2);
            }
        }
        else {
            try (final Zone zone2 = TracyClient.beginZone(name, SharedConstants.IS_RUNNING_IN_IDE)) {
                task.run();
            }
        }
    }
    
    public static <T> String getRegisteredName(final Registry<T> registry, final T value) {
        final Identifier key = registry.getKey(value);
        return (key == null) ? "[unregistered]" : key.toString();
    }
    
    public static <T> Predicate<T> allOf() {
        return input -> true;
    }
    
    public static <T> Predicate<T> allOf(final Predicate<? super T> predicate) {
        return (Predicate<T>)predicate;
    }
    
    public static <T> Predicate<T> allOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2) {
        return input -> predicate1.test(input) && predicate2.test(input);
    }
    
    public static <T> Predicate<T> allOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3) {
        return input -> predicate1.test(input) && predicate2.test(input) && predicate3.test(input);
    }
    
    public static <T> Predicate<T> allOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3, final Predicate<? super T> predicate4) {
        return input -> predicate1.test(input) && predicate2.test(input) && predicate3.test(input) && predicate4.test(input);
    }
    
    public static <T> Predicate<T> allOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3, final Predicate<? super T> predicate4, final Predicate<? super T> predicate5) {
        return input -> predicate1.test(input) && predicate2.test(input) && predicate3.test(input) && predicate4.test(input) && predicate5.test(input);
    }
    
    @SafeVarargs
    public static <T> Predicate<T> allOf(final Predicate<? super T>... predicates) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: invokedynamic   BootstrapMethod #14, test:([Ljava/util/function/Predicate;)Ljava/util/function/Predicate;
        //     6: areturn        
        //    Signature:
        //  <T:Ljava/lang/Object;>([Ljava/util/function/Predicate<-TT;>;)Ljava/util/function/Predicate<TT;>;
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.containsGenericParameters()" because the return value of "com.strobel.assembler.metadata.WildcardType.getSuperBound()" is null
        //     at com.strobel.assembler.metadata.WildcardType.containsGenericParameters(WildcardType.java:55)
        //     at com.strobel.assembler.metadata.TypeReference.containsGenericParameters(TypeReference.java:52)
        //     at com.strobel.assembler.metadata.MemberReference.containsGenericParameters(MemberReference.java:45)
        //     at com.strobel.assembler.metadata.MethodReference.containsGenericParameters(MethodReference.java:67)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2517)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferBinaryExpression(TypeAnalysis.java:2124)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1545)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1565)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:109)
        //     at com.strobel.decompiler.ast.AstOptimizer$InlineLambdasOptimization.tryInlineLambda(AstOptimizer.java:3643)
        //     at com.strobel.decompiler.ast.AstOptimizer$InlineLambdasOptimization.run(AstOptimizer.java:3510)
        //     at com.strobel.decompiler.ast.AstOptimizer.runOptimization(AstOptimizer.java:3899)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:220)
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
    
    public static <T> Predicate<T> allOf(final List<? extends Predicate<? super T>> predicates) {
        final int size = predicates.size();
        return switch (size) {
            case 0 -> t -> true;
            case 1 -> t -> predicates.get(0).test(t);
            case 2 -> t -> predicates.get(0).test(t) && predicates.get(1).test(t);
            case 3 -> t -> predicates.get(0).test(t) && predicates.get(1).test(t) && predicates.get(2).test(t);
            case 4 -> t -> predicates.get(0).test(t) && predicates.get(1).test(t) && predicates.get(2).test(t) && predicates.get(3).test(t);
            case 5 -> t -> predicates.get(0).test(t) && predicates.get(1).test(t) && predicates.get(2).test(t) && predicates.get(3).test(t) && predicates.get(4).test(t);
            default -> t -> {
                int itr = 0;
                while (itr < size) {
                    if (!predicates.get(itr).test(t)) {
                        return false;
                    }
                    else {
                        ++itr;
                    }
                }
                return true;
            };
        };
    }
    
    public static <T> Predicate<T> anyOf() {
        return input -> false;
    }
    
    public static <T> Predicate<T> anyOf(final Predicate<? super T> predicate) {
        return (Predicate<T>)predicate;
    }
    
    public static <T> Predicate<T> anyOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2) {
        return input -> predicate1.test(input) || predicate2.test(input);
    }
    
    public static <T> Predicate<T> anyOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3) {
        return input -> predicate1.test(input) || predicate2.test(input) || predicate3.test(input);
    }
    
    public static <T> Predicate<T> anyOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3, final Predicate<? super T> predicate4) {
        return input -> predicate1.test(input) || predicate2.test(input) || predicate3.test(input) || predicate4.test(input);
    }
    
    public static <T> Predicate<T> anyOf(final Predicate<? super T> predicate1, final Predicate<? super T> predicate2, final Predicate<? super T> predicate3, final Predicate<? super T> predicate4, final Predicate<? super T> predicate5) {
        return input -> predicate1.test(input) || predicate2.test(input) || predicate3.test(input) || predicate4.test(input) || predicate5.test(input);
    }
    
    @SafeVarargs
    public static <T> Predicate<T> anyOf(final Predicate<? super T>... predicates) {
        // 
        // This method could not be decompiled.
        // 
        // Original Bytecode:
        // 
        //     1: invokedynamic   BootstrapMethod #27, test:([Ljava/util/function/Predicate;)Ljava/util/function/Predicate;
        //     6: areturn        
        //    Signature:
        //  <T:Ljava/lang/Object;>([Ljava/util/function/Predicate<-TT;>;)Ljava/util/function/Predicate<TT;>;
        // 
        // The error that occurred was:
        // 
        // java.lang.NullPointerException: Cannot invoke "com.strobel.assembler.metadata.TypeReference.containsGenericParameters()" because the return value of "com.strobel.assembler.metadata.WildcardType.getSuperBound()" is null
        //     at com.strobel.assembler.metadata.WildcardType.containsGenericParameters(WildcardType.java:55)
        //     at com.strobel.assembler.metadata.TypeReference.containsGenericParameters(TypeReference.java:52)
        //     at com.strobel.assembler.metadata.MemberReference.containsGenericParameters(MemberReference.java:45)
        //     at com.strobel.assembler.metadata.MethodReference.containsGenericParameters(MethodReference.java:67)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferCall(TypeAnalysis.java:2517)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1040)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferBinaryExpression(TypeAnalysis.java:2124)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1545)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:790)
        //     at com.strobel.decompiler.ast.TypeAnalysis.doInferTypeForExpression(TypeAnalysis.java:1565)
        //     at com.strobel.decompiler.ast.TypeAnalysis.inferTypeForExpression(TypeAnalysis.java:815)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:684)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:667)
        //     at com.strobel.decompiler.ast.TypeAnalysis.runInference(TypeAnalysis.java:373)
        //     at com.strobel.decompiler.ast.TypeAnalysis.run(TypeAnalysis.java:95)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:109)
        //     at com.strobel.decompiler.ast.AstOptimizer$InlineLambdasOptimization.tryInlineLambda(AstOptimizer.java:3643)
        //     at com.strobel.decompiler.ast.AstOptimizer$InlineLambdasOptimization.run(AstOptimizer.java:3510)
        //     at com.strobel.decompiler.ast.AstOptimizer.runOptimization(AstOptimizer.java:3899)
        //     at com.strobel.decompiler.ast.AstOptimizer.optimize(AstOptimizer.java:220)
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
    
    public static <T> Predicate<T> anyOf(final List<? extends Predicate<? super T>> predicates) {
        return switch (predicates.size()) {
            case 0 -> anyOf();
            case 1 -> anyOf((Predicate<? super T>)predicates.get(0));
            case 2 -> anyOf((Predicate<? super T>)predicates.get(0), (Predicate<? super T>)predicates.get(1));
            case 3 -> anyOf((Predicate<? super T>)predicates.get(0), (Predicate<? super T>)predicates.get(1), (Predicate<? super T>)predicates.get(2));
            case 4 -> anyOf((Predicate<? super T>)predicates.get(0), (Predicate<? super T>)predicates.get(1), (Predicate<? super T>)predicates.get(2), (Predicate<? super T>)predicates.get(3));
            case 5 -> anyOf((Predicate<? super T>)predicates.get(0), (Predicate<? super T>)predicates.get(1), (Predicate<? super T>)predicates.get(2), (Predicate<? super T>)predicates.get(3), (Predicate<? super T>)predicates.get(4));
            default -> {
                final Predicate<? super T>[] predicates2 = predicates.toArray(Predicate[]::new);
                yield anyOf(predicates2);
            }
        };
    }
    
    public static <T> boolean isSymmetrical(final int width, final int height, final List<T> list) {
        if (width == 1) {
            return true;
        }
        final int i = width / 2;
        for (int i2 = 0; i2 < height; ++i2) {
            for (int i3 = 0; i3 < i; ++i3) {
                final int i4 = width - 1 - i3;
                final T object = list.get(i3 + i2 * width);
                final T object2 = list.get(i4 + i2 * width);
                if (!object.equals(object2)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    public static int growByHalf(final int value, final int minValue) {
        return (int)Math.max(Math.min(value + (long)(value >> 1), 2147483639L), minValue);
    }
    
    @SuppressForbidden(reason = "Intentional use of default locale for user-visible date")
    public static DateTimeFormatter localizedDateFormatter(final FormatStyle dateTimeStyle) {
        return DateTimeFormatter.ofLocalizedDateTime(dateTimeStyle);
    }
    
    public static OS getPlatform() {
        final String string = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (string.contains("win")) {
            return OS.WINDOWS;
        }
        if (string.contains("mac")) {
            return OS.OSX;
        }
        if (string.contains("solaris")) {
            return OS.SOLARIS;
        }
        if (string.contains("sunos")) {
            return OS.SOLARIS;
        }
        if (string.contains("linux")) {
            return OS.LINUX;
        }
        return string.contains("unix") ? OS.LINUX : OS.UNKNOWN;
    }
    
    public static boolean isAarch64() {
        final String string = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        return string.equals("aarch64");
    }
    
    public static URI parseAndValidateUntrustedUri(final String uri) throws URISyntaxException {
        final URI uri2 = new URI(uri);
        final String scheme = uri2.getScheme();
        if (scheme == null) {
            throw new URISyntaxException(uri, "Missing protocol in URI: " + uri);
        }
        final String string = scheme.toLowerCase(Locale.ROOT);
        if (!Util.ALLOWED_UNTRUSTED_LINK_PROTOCOLS.contains(string)) {
            throw new URISyntaxException(uri, "Unsupported protocol in URI: " + uri);
        }
        return uri2;
    }
    
    public static <T> T findNextInIterable(final Iterable<T> iterable, final T element) {
        final Iterator<T> iterator = iterable.iterator();
        final T object = iterator.next();
        if (element != null) {
            for (T object2 = object; object2 != element; object2 = iterator.next()) {
                if (iterator.hasNext()) {}
            }
            if (iterator.hasNext()) {
                return iterator.next();
            }
        }
        return object;
    }
    
    public static <T> T findPreviousInIterable(final Iterable<T> iterable, final T current) {
        final Iterator<T> iterator = iterable.iterator();
        T object = null;
        while (iterator.hasNext()) {
            final T object2 = iterator.next();
            if (object2 == current) {
                if (object == null) {
                    object = (iterator.hasNext() ? Iterators.getLast(iterator) : current);
                    break;
                }
                break;
            }
            else {
                object = object2;
            }
        }
        return object;
    }
    
    public static <T> T make(final Supplier<T> supplier) {
        return supplier.get();
    }
    
    public static <T> T make(final T object, final Consumer<? super T> consumer) {
        consumer.accept(object);
        return object;
    }
    
    public static <K extends Enum<K>, V> Map<K, V> makeEnumMap(final Class<K> enumClass, final Function<K, V> valueGetter) {
        final EnumMap<K, V> map = new EnumMap<K, V>(enumClass);
        for (final K _enum : enumClass.getEnumConstants()) {
            map.put(_enum, valueGetter.apply(_enum));
        }
        return map;
    }
    
    public static <K, V1, V2> Map<K, V2> mapValues(final Map<K, V1> map, final Function<? super V1, V2> mapper) {
        return map.entrySet().stream().collect(Collectors.toMap((Function<? super Object, ? extends K>)Map.Entry::getKey, entry -> mapper.apply(entry.getValue())));
    }
    
    public static <K, V1, V2> Map<K, V2> mapValuesLazy(final Map<K, V1> map, final com.google.common.base.Function<V1, V2> mapper) {
        return Maps.transformValues(map, mapper);
    }
    
    public static <V> CompletableFuture<List<V>> sequence(final List<? extends CompletableFuture<V>> futures) {
        if (futures.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }
        if (futures.size() == 1) {
            return ((CompletableFuture)futures.getFirst()).thenApply((Function<? super Object, ? extends List<V>>)ObjectLists::singleton);
        }
        final CompletableFuture<Void> completableFuture = CompletableFuture.allOf((CompletableFuture<?>[])futures.toArray(new CompletableFuture[0]));
        return completableFuture.thenApply(_void -> futures.stream().map(CompletableFuture::join).toList());
    }
    
    public static <V> CompletableFuture<List<V>> sequenceFailFast(final List<? extends CompletableFuture<? extends V>> completableFutures) {
        final CompletableFuture obj;
        final CompletableFuture<List<V>> completableFuture = obj = new CompletableFuture();
        Objects.requireNonNull(obj);
        return fallibleSequence((List<? extends CompletableFuture<?>>)completableFutures, obj::completeExceptionally).applyToEither((CompletionStage<? extends List<Object>>)completableFuture, (Function<? super List<Object>, List<V>>)Function.identity());
    }
    
    public static <V> CompletableFuture<List<V>> sequenceFailFastAndCancel(final List<? extends CompletableFuture<? extends V>> completableFutures) {
        final CompletableFuture<List<V>> completableFuture = new CompletableFuture<List<V>>();
        return fallibleSequence((List<? extends CompletableFuture<?>>)completableFutures, throwable -> {
            if (completableFuture.completeExceptionally(throwable)) {
                completableFutures.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final CompletableFuture<?> completableFuture2 = iterator.next();
                    completableFuture2.cancel(true);
                }
            }
        }).applyToEither((CompletionStage<? extends List<Object>>)completableFuture, (Function<? super List<Object>, List<V>>)Function.identity());
    }
    
    private static <V> CompletableFuture<List<V>> fallibleSequence(final List<? extends CompletableFuture<? extends V>> completableFutures, final Consumer<Throwable> throwableConsumer) {
        final ObjectArrayList<V> list = new ObjectArrayList<V>();
        list.size(completableFutures.size());
        final CompletableFuture<?>[] completableFutures2 = new CompletableFuture[completableFutures.size()];
        for (int i = 0; i < completableFutures.size(); ++i) {
            final int i2 = i;
            completableFutures2[i] = ((CompletableFuture)completableFutures.get(i)).whenComplete((result, throwable) -> {
                if (throwable != null) {
                    throwableConsumer.accept(throwable);
                }
                else {
                    list.set(i1, result);
                }
                return;
            });
        }
        return CompletableFuture.allOf(completableFutures2).thenApply(future -> list);
    }
    
    public static <T> Optional<T> ifElse(final Optional<T> optional, final Consumer<T> ifPresent, final Runnable ifEmpty) {
        if (optional.isPresent()) {
            ifPresent.accept(optional.get());
        }
        else {
            ifEmpty.run();
        }
        return optional;
    }
    
    public static <T> Supplier<T> name(final Supplier<T> item, final Supplier<String> nameSupplier) {
        if (SharedConstants.DEBUG_NAMED_RUNNABLES) {
            final String string = nameSupplier.get();
            return new Supplier<T>() {
                @Override
                public T get() {
                    return item.get();
                }
                
                @Override
                public String toString() {
                    return string;
                }
            };
        }
        return item;
    }
    
    public static Runnable name(final Runnable item, final Supplier<String> nameSupplier) {
        if (SharedConstants.DEBUG_NAMED_RUNNABLES) {
            final String string = nameSupplier.get();
            return new Runnable() {
                @Override
                public void run() {
                    item.run();
                }
                
                @Override
                public String toString() {
                    return string;
                }
            };
        }
        return item;
    }
    
    public static void logAndPauseIfInIde(final String message) {
        Util.LOGGER.error(message);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            doPause(message);
        }
    }
    
    public static void logAndPauseIfInIde(final String message, final Throwable error) {
        Util.LOGGER.error(message, error);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            doPause(message);
        }
    }
    
    public static <T extends Throwable> T pauseInIde(final T throwable) {
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            Util.LOGGER.error("Trying to throw a fatal exception, pausing in IDE", throwable);
            doPause(throwable.getMessage());
        }
        return throwable;
    }
    
    public static void setPause(final Consumer<String> thePauser) {
        Util.thePauser = thePauser;
    }
    
    private static void doPause(final String message) {
        final Instant instant = Instant.now();
        Util.LOGGER.warn("Did you remember to set a breakpoint here?");
        final boolean flag = Duration.between(instant, Instant.now()).toMillis() > 500L;
        if (!flag) {
            Util.thePauser.accept(message);
        }
    }
    
    public static String describeError(final Throwable throwable) {
        if (throwable.getCause() != null) {
            return describeError(throwable.getCause());
        }
        return (throwable.getMessage() != null) ? throwable.getMessage() : throwable.toString();
    }
    
    public static <T> T getRandom(final T[] selections, final RandomSource random) {
        return selections[random.nextInt(selections.length)];
    }
    
    public static int getRandom(final int[] selections, final RandomSource random) {
        return selections[random.nextInt(selections.length)];
    }
    
    public static <T> T getRandom(final List<T> selections, final RandomSource random) {
        return selections.get(random.nextInt(selections.size()));
    }
    
    public static <T> Optional<T> getRandomSafe(final List<T> selections, final RandomSource random) {
        return selections.isEmpty() ? Optional.empty() : Optional.of((T)getRandom((List<T>)selections, random));
    }
    
    private static BooleanSupplier createRenamer(final Path filePath, final Path newName) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                try {
                    Files.move(filePath, newName, new CopyOption[0]);
                    return true;
                }
                catch (final IOException var2) {
                    Util.LOGGER.error("Failed to rename", var2);
                    return false;
                }
            }
            
            @Override
            public String toString() {
                return "rename " + String.valueOf(filePath) + " to " + String.valueOf(newName);
            }
        };
    }
    
    private static BooleanSupplier createDeleter(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                try {
                    Files.deleteIfExists(filePath);
                    return true;
                }
                catch (final IOException var2) {
                    Util.LOGGER.warn("Failed to delete", var2);
                    return false;
                }
            }
            
            @Override
            public String toString() {
                return "delete old " + String.valueOf(filePath);
            }
        };
    }
    
    private static BooleanSupplier createFileDeletedCheck(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                return !Files.exists(filePath, new LinkOption[0]);
            }
            
            @Override
            public String toString() {
                return "verify that " + String.valueOf(filePath) + " is deleted";
            }
        };
    }
    
    private static BooleanSupplier createFileCreatedCheck(final Path filePath) {
        return new BooleanSupplier() {
            @Override
            public boolean getAsBoolean() {
                return Files.isRegularFile(filePath, new LinkOption[0]);
            }
            
            @Override
            public String toString() {
                return "verify that " + String.valueOf(filePath) + " is present";
            }
        };
    }
    
    private static boolean executeInSequence(final BooleanSupplier... suppliers) {
        for (final BooleanSupplier booleanSupplier : suppliers) {
            if (!booleanSupplier.getAsBoolean()) {
                Util.LOGGER.warn("Failed to execute {}", booleanSupplier);
                return false;
            }
        }
        return true;
    }
    
    private static boolean runWithRetries(final int maxTries, final String actionName, final BooleanSupplier... suppliers) {
        for (int i = 0; i < maxTries; ++i) {
            if (executeInSequence(suppliers)) {
                return true;
            }
            Util.LOGGER.error("Failed to {}, retrying {}/{}", actionName, i, maxTries);
        }
        Util.LOGGER.error("Failed to {}, aborting, progress might be lost", actionName);
        return false;
    }
    
    public static void safeReplaceFile(final Path current, final Path latest, final Path oldBackup) {
        safeReplaceOrMoveFile(current, latest, oldBackup, false);
    }
    
    public static boolean safeReplaceOrMoveFile(final Path current, final Path latest, final Path oldBackup, final boolean restore) {
        if (Files.exists(current, new LinkOption[0]) && !runWithRetries(10, "create backup " + String.valueOf(oldBackup), createDeleter(oldBackup), createRenamer(current, oldBackup), createFileCreatedCheck(oldBackup))) {
            return false;
        }
        if (!runWithRetries(10, "remove old " + String.valueOf(current), createDeleter(current), createFileDeletedCheck(current))) {
            return false;
        }
        if (!runWithRetries(10, "replace " + String.valueOf(current) + " with " + String.valueOf(latest), createRenamer(latest, current), createFileCreatedCheck(current)) && !restore) {
            runWithRetries(10, "restore " + String.valueOf(current) + " from " + String.valueOf(oldBackup), createRenamer(oldBackup, current), createFileCreatedCheck(current));
            return false;
        }
        return true;
    }
    
    public static int offsetByCodepoints(final String text, int cursorPos, final int direction) {
        final int len = text.length();
        if (direction >= 0) {
            for (int i = 0; cursorPos < len && i < direction; ++i) {
                if (Character.isHighSurrogate(text.charAt(cursorPos++)) && cursorPos < len && Character.isLowSurrogate(text.charAt(cursorPos))) {
                    ++cursorPos;
                }
            }
        }
        else {
            for (int ix = direction; cursorPos > 0 && ix < 0; ++ix) {
                --cursorPos;
                if (Character.isLowSurrogate(text.charAt(cursorPos)) && cursorPos > 0 && Character.isHighSurrogate(text.charAt(cursorPos - 1))) {
                    --cursorPos;
                }
            }
        }
        return cursorPos;
    }
    
    public static Consumer<String> prefix(final String prefix, final Consumer<String> expectedSize) {
        return string -> expectedSize.accept(prefix + string);
    }
    
    public static DataResult<int[]> fixedSize(final IntStream stream, final int size) {
        final int[] ints = stream.limit(size + 1).toArray();
        if (ints.length != size) {
            final Supplier<String> supplier = () -> "Input is not a list of " + size + " ints";
            return (ints.length >= size) ? DataResult.error(supplier, Arrays.copyOf(ints, size)) : DataResult.error(supplier);
        }
        return DataResult.success(ints);
    }
    
    public static DataResult<long[]> fixedSize(final LongStream stream, final int expectedSize) {
        final long[] longs = stream.limit(expectedSize + 1).toArray();
        if (longs.length != expectedSize) {
            final Supplier<String> supplier = () -> "Input is not a list of " + expectedSize + " longs";
            return (longs.length >= expectedSize) ? DataResult.error(supplier, Arrays.copyOf(longs, expectedSize)) : DataResult.error(supplier);
        }
        return DataResult.success(longs);
    }
    
    public static <T> DataResult<List<T>> fixedSize(final List<T> list, final int expectedSize) {
        if (list.size() != expectedSize) {
            final Supplier<String> supplier = () -> "Input is not a list of " + expectedSize + " elements";
            return (list.size() >= expectedSize) ? DataResult.error(supplier, list.subList(0, expectedSize)) : DataResult.error(supplier);
        }
        return DataResult.success(list);
    }
    
    public static void startTimerHackThread() {
        final Thread thread = new Thread("Timer hack thread") {
            @Override
            public void run() {
                try {
                    while (true) {
                        Thread.sleep(2147483647L);
                    }
                }
                catch (final InterruptedException var2) {
                    Util.LOGGER.warn("Timer hack thread interrupted, that really should not happen");
                }
            }
        };
        thread.setDaemon(true);
        thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(Util.LOGGER));
        thread.start();
    }
    
    public static void copyBetweenDirs(final Path fromDirectory, final Path toDirectory, final Path filePath) throws IOException {
        final Path path = fromDirectory.relativize(filePath);
        final Path path2 = toDirectory.resolve(path);
        Files.copy(filePath, path2, new CopyOption[0]);
    }
    
    public static String sanitizeName(final String fileName, final CharPredicate characterValidator) {
        return fileName.toLowerCase(Locale.ROOT).chars().mapToObj(i -> characterValidator.test((char)i) ? Character.toString((char)i) : "_").collect((Collector<? super Object, ?, String>)Collectors.joining());
    }
    
    public static <K, V> SingleKeyCache<K, V> singleKeyCache(final Function<K, V> computeValue) {
        return new SingleKeyCache<K, V>(computeValue);
    }
    
    public static <T, R> Function<T, R> memoize(final Function<T, R> memoFunction) {
        return new Function<T, R>() {
            private final Map<T, R> cache = new ConcurrentHashMap<T, R>();
            
            @Override
            public R apply(final T key) {
                return this.cache.computeIfAbsent(key, memoFunction);
            }
            
            @Override
            public String toString() {
                return "memoize/1[function=" + String.valueOf(memoFunction) + ", size=" + this.cache.size();
            }
        };
    }
    
    public static <T, U, R> BiFunction<T, U, R> memoize(final BiFunction<T, U, R> memoBiFunction) {
        return new BiFunction<T, U, R>() {
            private final Map<Pair<T, U>, R> cache = new ConcurrentHashMap<Pair<T, U>, R>();
            
            @Override
            public R apply(final T key1, final U key2) {
                return this.cache.computeIfAbsent(Pair.of(key1, key2), pair -> {
                    final Object val$memoBiFunction = memoBiFunction;
                    return memoBiFunction.apply(pair.getFirst(), pair.getSecond());
                });
            }
            
            @Override
            public String toString() {
                return "memoize/2[function=" + String.valueOf(memoBiFunction) + ", size=" + this.cache.size();
            }
        };
    }
    
    public static <T> List<T> toShuffledList(final Stream<T> stream, final RandomSource random) {
        final ObjectArrayList<T> list = stream.collect((Collector<? super T, ?, ObjectArrayList<T>>)ObjectArrayList.toList());
        shuffle(list, random);
        return list;
    }
    
    public static IntArrayList toShuffledList(final IntStream stream, final RandomSource random) {
        final IntArrayList list = IntArrayList.wrap(stream.toArray());
        int i;
        for (int size = i = list.size(); i > 1; --i) {
            final int randomInt = random.nextInt(i);
            list.set(i - 1, list.set(randomInt, list.getInt(i - 1)));
        }
        return list;
    }
    
    public static <T> List<T> shuffledCopy(final T[] array, final RandomSource random) {
        final ObjectArrayList<T> list = new ObjectArrayList<T>(array);
        shuffle(list, random);
        return list;
    }
    
    public static <T> List<T> shuffledCopy(final ObjectArrayList<T> list, final RandomSource random) {
        final ObjectArrayList<T> list2 = new ObjectArrayList<T>((ObjectList<? extends T>)list);
        shuffle(list2, random);
        return list2;
    }
    
    public static <T> void shuffle(final List<T> list, final RandomSource random) {
        int i;
        for (int size = i = list.size(); i > 1; --i) {
            final int randomInt = random.nextInt(i);
            list.set(i - 1, list.set(randomInt, list.get(i - 1)));
        }
    }
    
    public static <T> CompletableFuture<T> blockUntilDone(final Function<Executor, CompletableFuture<T>> task) {
        return blockUntilDone(task, CompletableFuture::isDone);
    }
    
    public static <T> T blockUntilDone(final Function<Executor, T> task, final Predicate<T> donePredicate) {
        final LinkedBlockingQueue obj;
        final BlockingQueue<Runnable> blockingQueue = obj = new LinkedBlockingQueue();
        Objects.requireNonNull(obj);
        final T object = task.apply(obj::add);
        while (!donePredicate.test(object)) {
            try {
                final Runnable runnable = blockingQueue.poll(100L, TimeUnit.MILLISECONDS);
                if (runnable == null) {
                    continue;
                }
                runnable.run();
                continue;
            }
            catch (final InterruptedException var5) {
                Util.LOGGER.warn("Interrupted wait");
            }
            break;
        }
        final int size = blockingQueue.size();
        if (size > 0) {
            Util.LOGGER.warn("Tasks left in queue: {}", (Object)size);
        }
        return object;
    }
    
    public static <T> ToIntFunction<T> createIndexLookup(final List<T> list) {
        final int size = list.size();
        if (size < 8) {
            Objects.requireNonNull(list);
            return list::indexOf;
        }
        final Object2IntMap<T> map = new Object2IntOpenHashMap<T>(size);
        map.defaultReturnValue(-1);
        for (int i = 0; i < size; ++i) {
            map.put(list.get(i), i);
        }
        return map;
    }
    
    public static <T> ToIntFunction<T> createIndexIdentityLookup(final List<T> list) {
        final int size = list.size();
        if (size < 8) {
            final ReferenceImmutableList obj;
            final ReferenceList<T> list2 = (ReferenceList<T>)(obj = new ReferenceImmutableList((Collection)list));
            Objects.requireNonNull(obj);
            return (ToIntFunction<T>)obj::indexOf;
        }
        final Reference2IntMap<T> map = new Reference2IntOpenHashMap<T>(size);
        map.defaultReturnValue(-1);
        for (int i = 0; i < size; ++i) {
            map.put(list.get(i), i);
        }
        return map;
    }
    
    public static <A, B> Typed<B> writeAndReadTypedOrThrow(final Typed<A> typed, final Type<B> type, final UnaryOperator<Dynamic<?>> operator) {
        final Dynamic<?> dynamic = typed.write().getOrThrow();
        return readTypedOrThrow(type, operator.apply(dynamic), true);
    }
    
    public static <T> Typed<T> readTypedOrThrow(final Type<T> type, final Dynamic<?> data) {
        return readTypedOrThrow(type, data, false);
    }
    
    public static <T> Typed<T> readTypedOrThrow(final Type<T> type, final Dynamic<?> data, final boolean partial) {
        final DataResult<Typed<T>> dataResult = type.readTyped(data).map((Function<? super Pair<com.mojang.datafixers.Typed<T>, ?>, ? extends Typed<T>>)Pair::getFirst);
        try {
            return (Typed<T>)(partial ? dataResult.getPartialOrThrow(IllegalStateException::new) : ((Typed)dataResult.getOrThrow(IllegalStateException::new)));
        }
        catch (final IllegalStateException var7) {
            final CrashReport crashReport = CrashReport.forThrowable(var7, "Reading type");
            final CrashReportCategory crashReportCategory = crashReport.addCategory("Info");
            crashReportCategory.setDetail("Data", data);
            crashReportCategory.setDetail("Type", type);
            throw new ReportedException(crashReport);
        }
    }
    
    public static <T> List<T> copyAndAdd(final List<T> list, final T value) {
        return ImmutableList.builderWithExpectedSize(list.size() + 1).addAll((Iterable<? extends T>)list).add(value).build();
    }
    
    public static <T> List<T> copyAndAdd(final T value, final List<T> list) {
        return ImmutableList.builderWithExpectedSize(list.size() + 1).add(value).addAll((Iterable<? extends T>)list).build();
    }
    
    public static <K, V> Map<K, V> copyAndPut(final Map<K, V> map, final K key, final V value) {
        return ImmutableMap.builderWithExpectedSize(map.size() + 1).putAll((Map<? extends K, ? extends V>)map).put(key, value).buildKeepingLast();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        BACKGROUND_EXECUTOR = makeExecutor("Main", -1);
        IO_POOL = makeIoExecutor("IO-Worker-", false);
        DIMENSION_DATA_IO_POOL = makeExtraIoExecutor("Dimension-Data-IO-Worker-");
        DOWNLOAD_POOL = new TracingExecutor(Executors.newFixedThreadPool(4, new ThreadFactory() {
            private final AtomicInteger count = new AtomicInteger();
            
            @Override
            public Thread newThread(final Runnable run) {
                final Thread ret = new Thread(run);
                ret.setDaemon(true);
                ret.setName("Download-" + this.count.getAndIncrement());
                ret.setUncaughtExceptionHandler((thread, throwable) -> Util.LOGGER.error("Uncaught exception in thread " + thread.getName(), throwable));
                return ret;
            }
        }));
        FILENAME_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss", Locale.ROOT);
        ALLOWED_UNTRUSTED_LINK_PROTOCOLS = Set.of("http", "https");
        Util.timeSource = System::nanoTime;
        TICKER = new Ticker() {
            @Override
            public long read() {
                return Util.timeSource.getAsLong();
            }
        };
        NIL_UUID = new UUID(0L, 0L);
        ZIP_FILE_SYSTEM_PROVIDER = FileSystemProvider.installedProviders().stream().filter(provider -> provider.getScheme().equalsIgnoreCase("jar")).findFirst().orElseThrow(() -> new IllegalStateException("No jar file system provider found"));
        Util.thePauser = (string -> {});
    }
    
    public enum OS permits Util$OS$1, Util$OS$2
    {
        LINUX("linux"), 
        SOLARIS("solaris"), 
        WINDOWS("windows") {
            @Override
            protected String[] getOpenUriArguments(final URI uri) {
                return new String[] { "rundll32", "url.dll,FileProtocolHandler", uri.toString() };
            }
        }, 
        OSX("mac") {
            @Override
            protected String[] getOpenUriArguments(final URI uri) {
                return new String[] { "open", uri.toString() };
            }
        }, 
        UNKNOWN("unknown");
        
        private final String telemetryName;
        
        private OS(final String telemetryName) {
            this.telemetryName = telemetryName;
        }
        
        public void openUri(final URI uri) {
            try {
                final Process process = Runtime.getRuntime().exec(this.getOpenUriArguments(uri));
                process.getInputStream().close();
                process.getErrorStream().close();
                process.getOutputStream().close();
            }
            catch (final IOException var3) {
                Util.LOGGER.error("Couldn't open location '{}'", uri, var3);
            }
        }
        
        public void openFile(final File file) {
            this.openUri(file.toURI());
        }
        
        public void openPath(final Path path) {
            this.openUri(path.toUri());
        }
        
        protected String[] getOpenUriArguments(final URI uri) {
            String string = uri.toString();
            if ("file".equals(uri.getScheme())) {
                string = string.replace("file:", "file://");
            }
            return new String[] { "xdg-open", string };
        }
        
        public void openUri(final String uri) {
            try {
                this.openUri(new URI(uri));
            }
            catch (final IllegalArgumentException | URISyntaxException var3) {
                Util.LOGGER.error("Couldn't open uri '{}'", uri, var3);
            }
        }
        
        public String telemetryName() {
            return this.telemetryName;
        }
    }
}
