// 
// Decompiled by Procyon v0.6.0
// 

package oshi.hardware.common;

import org.slf4j.LoggerFactory;
import java.util.function.BiFunction;
import java.util.HashMap;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.Map;
import java.util.Locale;
import oshi.driver.linux.proc.Auxv;
import com.sun.jna.Platform;
import oshi.util.ParseUtil;
import java.util.Arrays;
import java.util.Iterator;
import oshi.util.tuples.Quartet;
import java.util.HashSet;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Collections;
import oshi.util.Memoizer;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import oshi.annotation.concurrent.ThreadSafe;
import oshi.hardware.CentralProcessor;

@ThreadSafe
public abstract class AbstractCentralProcessor implements CentralProcessor
{
    private static final Logger LOG;
    private final Supplier<ProcessorIdentifier> cpuid;
    private final Supplier<Long> maxFreq;
    private final Supplier<long[]> currentFreq;
    private final Supplier<Long> contextSwitches;
    private final Supplier<Long> interrupts;
    private final Supplier<long[]> systemCpuLoadTicks;
    private final Supplier<long[][]> processorCpuLoadTicks;
    private final int physicalPackageCount;
    private final int physicalProcessorCount;
    private final int logicalProcessorCount;
    private final List<LogicalProcessor> logicalProcessors;
    private final List<PhysicalProcessor> physicalProcessors;
    private final List<ProcessorCache> processorCaches;
    private final List<String> featureFlags;
    
    protected AbstractCentralProcessor() {
        this.cpuid = Memoizer.memoize(this::queryProcessorId);
        this.maxFreq = Memoizer.memoize(this::queryMaxFreq, Memoizer.defaultExpiration());
        this.currentFreq = Memoizer.memoize(this::queryCurrentFreq, Memoizer.defaultExpiration() / 2L);
        this.contextSwitches = Memoizer.memoize(this::queryContextSwitches, Memoizer.defaultExpiration());
        this.interrupts = Memoizer.memoize(this::queryInterrupts, Memoizer.defaultExpiration());
        this.systemCpuLoadTicks = Memoizer.memoize(this::querySystemCpuLoadTicks, Memoizer.defaultExpiration());
        this.processorCpuLoadTicks = Memoizer.memoize(this::queryProcessorCpuLoadTicks, Memoizer.defaultExpiration());
        final Quartet<List<LogicalProcessor>, List<PhysicalProcessor>, List<ProcessorCache>, List<String>> processorLists = this.initProcessorCounts();
        this.logicalProcessors = Collections.unmodifiableList((List<? extends LogicalProcessor>)processorLists.getA());
        if (processorLists.getB() == null) {
            final Set<Integer> pkgCoreKeys = this.logicalProcessors.stream().map(p -> (p.getPhysicalPackageNumber() << 16) + p.getPhysicalProcessorNumber()).collect((Collector<? super Object, ?, Set<Integer>>)Collectors.toSet());
            final List<PhysicalProcessor> physProcs = pkgCoreKeys.stream().sorted().map(k -> new PhysicalProcessor(k >> 16, k & 0xFFFF)).collect((Collector<? super Object, ?, List<PhysicalProcessor>>)Collectors.toList());
            this.physicalProcessors = Collections.unmodifiableList((List<? extends PhysicalProcessor>)physProcs);
        }
        else {
            this.physicalProcessors = Collections.unmodifiableList((List<? extends PhysicalProcessor>)processorLists.getB());
        }
        this.processorCaches = ((processorLists.getC() == null) ? Collections.emptyList() : Collections.unmodifiableList((List<? extends ProcessorCache>)processorLists.getC()));
        final Set<Integer> physPkgs = new HashSet<Integer>();
        for (final LogicalProcessor logProc : this.logicalProcessors) {
            final int pkg = logProc.getPhysicalPackageNumber();
            physPkgs.add(pkg);
        }
        this.logicalProcessorCount = this.logicalProcessors.size();
        this.physicalProcessorCount = this.physicalProcessors.size();
        this.physicalPackageCount = physPkgs.size();
        this.featureFlags = Collections.unmodifiableList((List<? extends String>)processorLists.getD());
    }
    
    protected abstract Quartet<List<LogicalProcessor>, List<PhysicalProcessor>, List<ProcessorCache>, List<String>> initProcessorCounts();
    
    protected abstract ProcessorIdentifier queryProcessorId();
    
    @Override
    public ProcessorIdentifier getProcessorIdentifier() {
        return this.cpuid.get();
    }
    
    @Override
    public long getMaxFreq() {
        return this.maxFreq.get();
    }
    
    protected long queryMaxFreq() {
        return Arrays.stream(this.getCurrentFreq()).max().orElse(-1L);
    }
    
    @Override
    public long[] getCurrentFreq() {
        final long[] freq = this.currentFreq.get();
        if (freq.length == this.getLogicalProcessorCount()) {
            return freq;
        }
        final long[] freqs = new long[this.getLogicalProcessorCount()];
        Arrays.fill(freqs, freq[0]);
        return freqs;
    }
    
    protected abstract long[] queryCurrentFreq();
    
    @Override
    public long getContextSwitches() {
        return this.contextSwitches.get();
    }
    
    protected abstract long queryContextSwitches();
    
    @Override
    public long getInterrupts() {
        return this.interrupts.get();
    }
    
    protected abstract long queryInterrupts();
    
    @Override
    public List<LogicalProcessor> getLogicalProcessors() {
        return this.logicalProcessors;
    }
    
    @Override
    public List<PhysicalProcessor> getPhysicalProcessors() {
        return this.physicalProcessors;
    }
    
    @Override
    public List<ProcessorCache> getProcessorCaches() {
        return this.processorCaches;
    }
    
    @Override
    public List<String> getFeatureFlags() {
        return this.featureFlags;
    }
    
    @Override
    public long[] getSystemCpuLoadTicks() {
        return this.systemCpuLoadTicks.get();
    }
    
    protected abstract long[] querySystemCpuLoadTicks();
    
    @Override
    public long[][] getProcessorCpuLoadTicks() {
        return this.processorCpuLoadTicks.get();
    }
    
    protected abstract long[][] queryProcessorCpuLoadTicks();
    
    @Override
    public double getSystemCpuLoadBetweenTicks(final long[] oldTicks) {
        if (oldTicks.length != CentralProcessor.TickType.values().length) {
            throw new IllegalArgumentException("Provited tick array length " + oldTicks.length + " should have " + CentralProcessor.TickType.values().length + " elements");
        }
        final long[] ticks = this.getSystemCpuLoadTicks();
        long total = 0L;
        for (int i = 0; i < ticks.length; ++i) {
            total += ticks[i] - oldTicks[i];
        }
        final long idle = ticks[CentralProcessor.TickType.IDLE.getIndex()] + ticks[CentralProcessor.TickType.IOWAIT.getIndex()] - oldTicks[CentralProcessor.TickType.IDLE.getIndex()] - oldTicks[CentralProcessor.TickType.IOWAIT.getIndex()];
        AbstractCentralProcessor.LOG.trace("Total ticks: {}  Idle ticks: {}", (Object)total, idle);
        return (total > 0L) ? ((total - idle) / (double)total) : 0.0;
    }
    
    @Override
    public double[] getProcessorCpuLoadBetweenTicks(final long[][] oldTicks) {
        final long[][] ticks = this.getProcessorCpuLoadTicks();
        if (oldTicks.length != ticks.length || oldTicks[0].length != CentralProcessor.TickType.values().length) {
            throw new IllegalArgumentException("Provided tick array length " + oldTicks.length + " should be " + ticks.length + ", each subarray having " + CentralProcessor.TickType.values().length + " elements");
        }
        final double[] load = new double[ticks.length];
        for (int cpu = 0; cpu < ticks.length; ++cpu) {
            long total = 0L;
            for (int i = 0; i < ticks[cpu].length; ++i) {
                total += ticks[cpu][i] - oldTicks[cpu][i];
            }
            final long idle = ticks[cpu][CentralProcessor.TickType.IDLE.getIndex()] + ticks[cpu][CentralProcessor.TickType.IOWAIT.getIndex()] - oldTicks[cpu][CentralProcessor.TickType.IDLE.getIndex()] - oldTicks[cpu][CentralProcessor.TickType.IOWAIT.getIndex()];
            AbstractCentralProcessor.LOG.trace("CPU: {}  Total ticks: {}  Idle ticks: {}", cpu, total, idle);
            load[cpu] = ((total > 0L && idle >= 0L) ? ((total - idle) / (double)total) : 0.0);
        }
        return load;
    }
    
    @Override
    public int getLogicalProcessorCount() {
        return this.logicalProcessorCount;
    }
    
    @Override
    public int getPhysicalProcessorCount() {
        return this.physicalProcessorCount;
    }
    
    @Override
    public int getPhysicalPackageCount() {
        return this.physicalPackageCount;
    }
    
    protected static String createProcessorID(final String stepping, final String model, final String family, final String[] flags) {
        long processorIdBytes = 0L;
        final long steppingL = ParseUtil.parseLongOrDefault(stepping, 0L);
        final long modelL = ParseUtil.parseLongOrDefault(model, 0L);
        final long familyL = ParseUtil.parseLongOrDefault(family, 0L);
        processorIdBytes |= (steppingL & 0xFL);
        processorIdBytes |= (modelL & 0xFL) << 4;
        processorIdBytes |= (modelL & 0xF0L) << 12;
        processorIdBytes |= (familyL & 0xFL) << 8;
        processorIdBytes |= (familyL & 0xFF0L) << 16;
        long hwcap = 0L;
        if (Platform.isLinux()) {
            hwcap = Auxv.queryAuxv().getOrDefault(16, 0L);
        }
        if (hwcap > 0L) {
            processorIdBytes |= hwcap << 32;
        }
        else {
            for (final String s : flags) {
                final String flag = s;
                switch (s) {
                    case "fpu": {
                        processorIdBytes |= 0x100000000L;
                        break;
                    }
                    case "vme": {
                        processorIdBytes |= 0x200000000L;
                        break;
                    }
                    case "de": {
                        processorIdBytes |= 0x400000000L;
                        break;
                    }
                    case "pse": {
                        processorIdBytes |= 0x800000000L;
                        break;
                    }
                    case "tsc": {
                        processorIdBytes |= 0x1000000000L;
                        break;
                    }
                    case "msr": {
                        processorIdBytes |= 0x2000000000L;
                        break;
                    }
                    case "pae": {
                        processorIdBytes |= 0x4000000000L;
                        break;
                    }
                    case "mce": {
                        processorIdBytes |= 0x8000000000L;
                        break;
                    }
                    case "cx8": {
                        processorIdBytes |= 0x10000000000L;
                        break;
                    }
                    case "apic": {
                        processorIdBytes |= 0x20000000000L;
                        break;
                    }
                    case "sep": {
                        processorIdBytes |= 0x80000000000L;
                        break;
                    }
                    case "mtrr": {
                        processorIdBytes |= 0x100000000000L;
                        break;
                    }
                    case "pge": {
                        processorIdBytes |= 0x200000000000L;
                        break;
                    }
                    case "mca": {
                        processorIdBytes |= 0x400000000000L;
                        break;
                    }
                    case "cmov": {
                        processorIdBytes |= 0x800000000000L;
                        break;
                    }
                    case "pat": {
                        processorIdBytes |= 0x1000000000000L;
                        break;
                    }
                    case "pse-36": {
                        processorIdBytes |= 0x2000000000000L;
                        break;
                    }
                    case "psn": {
                        processorIdBytes |= 0x4000000000000L;
                        break;
                    }
                    case "clfsh": {
                        processorIdBytes |= 0x8000000000000L;
                        break;
                    }
                    case "ds": {
                        processorIdBytes |= 0x20000000000000L;
                        break;
                    }
                    case "acpi": {
                        processorIdBytes |= 0x40000000000000L;
                        break;
                    }
                    case "mmx": {
                        processorIdBytes |= 0x80000000000000L;
                        break;
                    }
                    case "fxsr": {
                        processorIdBytes |= 0x100000000000000L;
                        break;
                    }
                    case "sse": {
                        processorIdBytes |= 0x200000000000000L;
                        break;
                    }
                    case "sse2": {
                        processorIdBytes |= 0x400000000000000L;
                        break;
                    }
                    case "ss": {
                        processorIdBytes |= 0x800000000000000L;
                        break;
                    }
                    case "htt": {
                        processorIdBytes |= 0x1000000000000000L;
                        break;
                    }
                    case "tm": {
                        processorIdBytes |= 0x2000000000000000L;
                        break;
                    }
                    case "ia64": {
                        processorIdBytes |= 0x4000000000000000L;
                        break;
                    }
                    case "pbe": {
                        processorIdBytes |= Long.MIN_VALUE;
                        break;
                    }
                }
            }
        }
        return String.format(Locale.ROOT, "%016X", processorIdBytes);
    }
    
    protected List<PhysicalProcessor> createProcListFromDmesg(final List<LogicalProcessor> logProcs, final Map<Integer, String> dmesg) {
        final boolean isHybrid = dmesg.values().stream().distinct().count() > 1L;
        final List<PhysicalProcessor> physProcs = new ArrayList<PhysicalProcessor>();
        final Set<Integer> pkgCoreKeys = new HashSet<Integer>();
        for (final LogicalProcessor logProc : logProcs) {
            final int pkgId = logProc.getPhysicalPackageNumber();
            final int coreId = logProc.getPhysicalProcessorNumber();
            final int pkgCoreKey = (pkgId << 16) + coreId;
            if (!pkgCoreKeys.contains(pkgCoreKey)) {
                pkgCoreKeys.add(pkgCoreKey);
                final String idStr = dmesg.getOrDefault(logProc.getProcessorNumber(), "");
                int efficiency = 0;
                if (isHybrid && ((idStr.startsWith("ARM Cortex") && ParseUtil.getFirstIntValue(idStr) >= 70) || (idStr.startsWith("Apple") && (idStr.contains("Firestorm") || idStr.contains("Avalanche"))))) {
                    efficiency = 1;
                }
                physProcs.add(new PhysicalProcessor(pkgId, coreId, efficiency, idStr));
            }
        }
        physProcs.sort(Comparator.comparingInt(PhysicalProcessor::getPhysicalPackageNumber).thenComparingInt(PhysicalProcessor::getPhysicalProcessorNumber));
        return physProcs;
    }
    
    public static List<ProcessorCache> orderedProcCaches(final Set<ProcessorCache> caches) {
        return caches.stream().sorted(Comparator.comparing(c -> -1000 * c.getLevel() + 100 * c.getType().ordinal() - Integer.highestOneBit(c.getCacheSize()))).collect((Collector<? super Object, ?, List<ProcessorCache>>)Collectors.toList());
    }
    
    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder(this.getProcessorIdentifier().getName());
        sb.append("\n ").append(this.getPhysicalPackageCount()).append(" physical CPU package(s)");
        sb.append("\n ").append(this.getPhysicalProcessorCount()).append(" physical CPU core(s)");
        final Map<Integer, Integer> efficiencyCount = new HashMap<Integer, Integer>();
        int maxEfficiency = 0;
        for (final PhysicalProcessor cpu : this.getPhysicalProcessors()) {
            final int eff = cpu.getEfficiency();
            efficiencyCount.merge(eff, 1, Integer::sum);
            if (eff > maxEfficiency) {
                maxEfficiency = eff;
            }
        }
        final int pCores = efficiencyCount.getOrDefault(maxEfficiency, 0);
        final int eCores = this.getPhysicalProcessorCount() - pCores;
        if (eCores > 0) {
            sb.append(" (").append(pCores).append(" performance + ").append(eCores).append(" efficiency)");
        }
        sb.append("\n ").append(this.getLogicalProcessorCount()).append(" logical CPU(s)");
        sb.append('\n').append("Identifier: ").append(this.getProcessorIdentifier().getIdentifier());
        sb.append('\n').append("ProcessorID: ").append(this.getProcessorIdentifier().getProcessorID());
        sb.append('\n').append("Microarchitecture: ").append(this.getProcessorIdentifier().getMicroarchitecture());
        return sb.toString();
    }
    
    static {
        LOG = LoggerFactory.getLogger(AbstractCentralProcessor.class);
    }
}
