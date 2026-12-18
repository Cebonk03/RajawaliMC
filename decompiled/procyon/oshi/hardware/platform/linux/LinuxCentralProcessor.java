// 
// Decompiled by Procyon v0.6.0
// 

package oshi.hardware.platform.linux;

import org.slf4j.LoggerFactory;
import java.nio.file.attribute.BasicFileAttributes;
import oshi.jna.platform.linux.LinuxLibc;
import java.io.File;
import java.util.Arrays;
import java.util.stream.LongStream;
import oshi.driver.linux.proc.CpuStat;
import java.util.Collections;
import java.util.Optional;
import oshi.util.Util;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.FileVisitOption;
import java.nio.file.Paths;
import oshi.util.platform.linux.SysPath;
import java.util.Set;
import com.sun.jna.platform.linux.Udev;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import oshi.driver.linux.proc.CpuInfo;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.Map;
import oshi.software.os.linux.LinuxOperatingSystem;
import oshi.util.tuples.Quartet;
import java.util.Iterator;
import java.util.List;
import oshi.util.ExecutingCommand;
import oshi.driver.linux.Lshw;
import java.util.Locale;
import oshi.util.ParseUtil;
import oshi.util.FileUtil;
import oshi.util.platform.linux.ProcPath;
import oshi.hardware.CentralProcessor;
import org.slf4j.Logger;
import oshi.annotation.concurrent.ThreadSafe;
import oshi.hardware.common.AbstractCentralProcessor;

@ThreadSafe
final class LinuxCentralProcessor extends AbstractCentralProcessor
{
    private static final Logger LOG;
    
    @Override
    protected CentralProcessor.ProcessorIdentifier queryProcessorId() {
        String cpuVendor = "";
        String cpuName = "";
        String cpuFamily = "";
        String cpuModel = "";
        String cpuStepping = "";
        long cpuFreq = 0L;
        boolean cpu64bit = false;
        final StringBuilder armStepping = new StringBuilder();
        String[] flags = new String[0];
        final List<String> cpuInfo = FileUtil.readFile(ProcPath.CPUINFO);
        for (final String line : cpuInfo) {
            final String[] splitLine = ParseUtil.whitespacesColonWhitespace.split(line);
            if (splitLine.length < 2) {
                if (!line.startsWith("CPU architecture: ")) {
                    continue;
                }
                cpuFamily = line.replace("CPU architecture: ", "").trim();
            }
            else {
                final String lowerCase = splitLine[0].toLowerCase(Locale.ROOT);
                switch (lowerCase) {
                    case "vendor_id":
                    case "cpu implementer": {
                        cpuVendor = splitLine[1];
                        continue;
                    }
                    case "model name":
                    case "processor": {
                        if (!splitLine[1].matches("[0-9]+")) {
                            cpuName = splitLine[1];
                            continue;
                        }
                        continue;
                    }
                    case "flags": {
                        final String[] split;
                        flags = (split = splitLine[1].toLowerCase(Locale.ROOT).split(" "));
                        for (final String flag : split) {
                            if ("lm".equals(flag)) {
                                cpu64bit = true;
                                break;
                            }
                        }
                        continue;
                    }
                    case "stepping": {
                        cpuStepping = splitLine[1];
                        continue;
                    }
                    case "cpu variant": {
                        if (!armStepping.toString().startsWith("r")) {
                            final int rev = ParseUtil.parseLastInt(splitLine[1], 0);
                            armStepping.insert(0, "r" + rev);
                            continue;
                        }
                        continue;
                    }
                    case "cpu revision": {
                        if (!armStepping.toString().contains("p")) {
                            armStepping.append('p').append(splitLine[1]);
                            continue;
                        }
                        continue;
                    }
                    case "model":
                    case "cpu part": {
                        cpuModel = splitLine[1];
                        continue;
                    }
                    case "cpu family": {
                        cpuFamily = splitLine[1];
                        continue;
                    }
                    case "cpu mhz": {
                        cpuFreq = ParseUtil.parseHertz(splitLine[1]);
                        continue;
                    }
                }
            }
        }
        if (cpuName.isEmpty()) {
            cpuName = FileUtil.getStringFromFile(ProcPath.MODEL).trim();
        }
        if (cpuName.contains("Hz")) {
            cpuFreq = -1L;
        }
        else {
            final long cpuCapacity = Lshw.queryCpuCapacity();
            if (cpuCapacity > cpuFreq) {
                cpuFreq = cpuCapacity;
            }
        }
        if (cpuStepping.isEmpty()) {
            cpuStepping = armStepping.toString();
        }
        final String processorID = getProcessorID(cpuVendor, cpuStepping, cpuModel, cpuFamily, flags);
        if (cpuVendor.startsWith("0x") || cpuModel.isEmpty() || cpuName.isEmpty()) {
            final List<String> lscpu = ExecutingCommand.runNative("lscpu");
            for (final String line2 : lscpu) {
                if (line2.startsWith("Architecture:") && cpuVendor.startsWith("0x")) {
                    cpuVendor = line2.replace("Architecture:", "").trim();
                }
                else if (line2.startsWith("Vendor ID:")) {
                    cpuVendor = line2.replace("Vendor ID:", "").trim();
                }
                else {
                    if (!line2.startsWith("Model name:")) {
                        continue;
                    }
                    final String modelName = line2.replace("Model name:", "").trim();
                    cpuModel = (cpuModel.isEmpty() ? modelName : cpuModel);
                    cpuName = (cpuName.isEmpty() ? modelName : cpuName);
                }
            }
        }
        return new CentralProcessor.ProcessorIdentifier(cpuVendor, cpuName, cpuFamily, cpuModel, cpuStepping, processorID, cpu64bit, cpuFreq);
    }
    
    @Override
    protected Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.PhysicalProcessor>, List<CentralProcessor.ProcessorCache>, List<String>> initProcessorCounts() {
        Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>> topology = LinuxOperatingSystem.HAS_UDEV ? readTopologyFromUdev() : readTopologyFromSysfs();
        if (topology.getA().isEmpty()) {
            topology = readTopologyFromCpuinfo();
        }
        final List<CentralProcessor.LogicalProcessor> logProcs = topology.getA();
        final List<CentralProcessor.ProcessorCache> caches = topology.getB();
        final Map<Integer, Integer> coreEfficiencyMap = topology.getC();
        final Map<Integer, String> modAliasMap = topology.getD();
        if (logProcs.isEmpty()) {
            logProcs.add(new CentralProcessor.LogicalProcessor(0, 0, 0));
        }
        if (coreEfficiencyMap.isEmpty()) {
            coreEfficiencyMap.put(0, 0);
        }
        logProcs.sort(Comparator.comparingInt(CentralProcessor.LogicalProcessor::getProcessorNumber));
        final List<CentralProcessor.PhysicalProcessor> physProcs = coreEfficiencyMap.entrySet().stream().sorted((Comparator<? super Object>)Map.Entry.comparingByKey()).map(e -> {
            final int pkgId = e.getKey() >> 16;
            final int coreId = e.getKey() & 0xFFFF;
            return new CentralProcessor.PhysicalProcessor(pkgId, coreId, e.getValue(), modAliasMap.getOrDefault(e.getKey(), ""));
        }).collect((Collector<? super Object, ?, List<CentralProcessor.PhysicalProcessor>>)Collectors.toList());
        final List<String> featureFlags = CpuInfo.queryFeatureFlags();
        return new Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.PhysicalProcessor>, List<CentralProcessor.ProcessorCache>, List<String>>(logProcs, physProcs, caches, featureFlags);
    }
    
    private static Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>> readTopologyFromUdev() {
        final List<CentralProcessor.LogicalProcessor> logProcs = new ArrayList<CentralProcessor.LogicalProcessor>();
        final Set<CentralProcessor.ProcessorCache> caches = new HashSet<CentralProcessor.ProcessorCache>();
        final Map<Integer, Integer> coreEfficiencyMap = new HashMap<Integer, Integer>();
        final Map<Integer, String> modAliasMap = new HashMap<Integer, String>();
        final Udev.UdevContext udev = Udev.INSTANCE.udev_new();
        try {
            final Udev.UdevEnumerate enumerate = udev.enumerateNew();
            try {
                enumerate.addMatchSubsystem("cpu");
                enumerate.scanDevices();
                for (Udev.UdevListEntry entry = enumerate.getListEntry(); entry != null; entry = entry.getNext()) {
                    final String syspath = entry.getName();
                    final Udev.UdevDevice device = udev.deviceNewFromSyspath(syspath);
                    String modAlias = null;
                    if (device != null) {
                        try {
                            modAlias = device.getPropertyValue("MODALIAS");
                        }
                        finally {
                            device.unref();
                        }
                    }
                    logProcs.add(getLogicalProcessorFromSyspath(syspath, caches, modAlias, coreEfficiencyMap, modAliasMap));
                }
            }
            finally {
                enumerate.unref();
            }
        }
        finally {
            udev.unref();
        }
        return new Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>>(logProcs, AbstractCentralProcessor.orderedProcCaches(caches), coreEfficiencyMap, modAliasMap);
    }
    
    private static Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>> readTopologyFromSysfs() {
        final List<CentralProcessor.LogicalProcessor> logProcs = new ArrayList<CentralProcessor.LogicalProcessor>();
        final Set<CentralProcessor.ProcessorCache> caches = new HashSet<CentralProcessor.ProcessorCache>();
        final Map<Integer, Integer> coreEfficiencyMap = new HashMap<Integer, Integer>();
        final Map<Integer, String> modAliasMap = new HashMap<Integer, String>();
        try (final Stream<Path> cpuFiles = Files.find(Paths.get(SysPath.CPU, new String[0]), Integer.MAX_VALUE, (path, basicFileAttributes) -> path.toFile().getName().matches("cpu\\d+"), new FileVisitOption[0])) {
            cpuFiles.forEach(cpu -> {
                final String syspath = cpu.toString();
                final Map<String, String> uevent = FileUtil.getKeyValueMapFromFile(syspath + "/uevent", "=");
                final String modAlias = uevent.get("MODALIAS");
                logProcs.add(getLogicalProcessorFromSyspath(syspath, caches, modAlias, coreEfficiencyMap, modAliasMap));
                return;
            });
        }
        catch (final IOException e) {
            LinuxCentralProcessor.LOG.warn("Unable to find CPU information in sysfs at path {}", SysPath.CPU);
        }
        return new Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>>(logProcs, AbstractCentralProcessor.orderedProcCaches(caches), coreEfficiencyMap, modAliasMap);
    }
    
    private static CentralProcessor.LogicalProcessor getLogicalProcessorFromSyspath(final String syspath, final Set<CentralProcessor.ProcessorCache> caches, final String modAlias, final Map<Integer, Integer> coreEfficiencyMap, final Map<Integer, String> modAliasMap) {
        final int processor = ParseUtil.getFirstIntValue(syspath);
        final int coreId = FileUtil.getIntFromFile(syspath + "/topology/core_id");
        final int pkgId = FileUtil.getIntFromFile(syspath + "/topology/physical_package_id");
        final int pkgCoreKey = (pkgId << 16) + coreId;
        coreEfficiencyMap.put(pkgCoreKey, FileUtil.getIntFromFile(syspath + "/cpu_capacity"));
        if (!Util.isBlank(modAlias)) {
            modAliasMap.put(pkgCoreKey, modAlias);
        }
        int nodeId = 0;
        final String nodePrefix = syspath + "/node";
        try (final Stream<Path> path = Files.list(Paths.get(syspath, new String[0]))) {
            final Optional<Path> first = path.filter(p -> p.toString().startsWith(nodePrefix)).findFirst();
            if (first.isPresent()) {
                nodeId = ParseUtil.getFirstIntValue(first.get().getFileName().toString());
            }
        }
        catch (final IOException ex) {}
        final String cachePath = syspath + "/cache";
        final String indexPrefix = cachePath + "/index";
        try (final Stream<Path> path2 = Files.list(Paths.get(cachePath, new String[0]))) {
            path2.filter(p -> p.toString().startsWith(indexPrefix)).forEach(c -> {
                final int level = FileUtil.getIntFromFile(c + "/level");
                final CentralProcessor.ProcessorCache.Type type = parseCacheType(FileUtil.getStringFromFile(c + "/type"));
                final int associativity = FileUtil.getIntFromFile(c + "/ways_of_associativity");
                final int lineSize = FileUtil.getIntFromFile(c + "/coherency_line_size");
                final long size = ParseUtil.parseDecimalMemorySizeToBinary(FileUtil.getStringFromFile(c + "/size"));
                caches.add(new CentralProcessor.ProcessorCache(level, associativity, lineSize, size, type));
                return;
            });
        }
        catch (final IOException ex2) {}
        return new CentralProcessor.LogicalProcessor(processor, coreId, pkgId, nodeId);
    }
    
    private static CentralProcessor.ProcessorCache.Type parseCacheType(final String type) {
        try {
            return CentralProcessor.ProcessorCache.Type.valueOf(type.toUpperCase(Locale.ROOT));
        }
        catch (final IllegalArgumentException e) {
            return CentralProcessor.ProcessorCache.Type.UNIFIED;
        }
    }
    
    private static Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>> readTopologyFromCpuinfo() {
        final List<CentralProcessor.LogicalProcessor> logProcs = new ArrayList<CentralProcessor.LogicalProcessor>();
        final Set<CentralProcessor.ProcessorCache> caches = mapCachesFromLscpu();
        final Map<Integer, Integer> numaNodeMap = mapNumaNodesFromLscpu();
        final Map<Integer, Integer> coreEfficiencyMap = new HashMap<Integer, Integer>();
        final List<String> procCpu = FileUtil.readFile(ProcPath.CPUINFO);
        int currentProcessor = 0;
        int currentCore = 0;
        int currentPackage = 0;
        boolean first = true;
        for (final String cpu : procCpu) {
            if (cpu.startsWith("processor")) {
                if (first) {
                    first = false;
                }
                else {
                    logProcs.add(new CentralProcessor.LogicalProcessor(currentProcessor, currentCore, currentPackage, numaNodeMap.getOrDefault(currentProcessor, 0)));
                    coreEfficiencyMap.put((currentPackage << 16) + currentCore, 0);
                }
                currentProcessor = ParseUtil.parseLastInt(cpu, 0);
            }
            else if (cpu.startsWith("core id") || cpu.startsWith("cpu number")) {
                currentCore = ParseUtil.parseLastInt(cpu, 0);
            }
            else {
                if (!cpu.startsWith("physical id")) {
                    continue;
                }
                currentPackage = ParseUtil.parseLastInt(cpu, 0);
            }
        }
        logProcs.add(new CentralProcessor.LogicalProcessor(currentProcessor, currentCore, currentPackage, numaNodeMap.getOrDefault(currentProcessor, 0)));
        coreEfficiencyMap.put((currentPackage << 16) + currentCore, 0);
        return new Quartet<List<CentralProcessor.LogicalProcessor>, List<CentralProcessor.ProcessorCache>, Map<Integer, Integer>, Map<Integer, String>>(logProcs, AbstractCentralProcessor.orderedProcCaches(caches), coreEfficiencyMap, Collections.emptyMap());
    }
    
    private static Map<Integer, Integer> mapNumaNodesFromLscpu() {
        final Map<Integer, Integer> numaNodeMap = new HashMap<Integer, Integer>();
        final List<String> lscpu = ExecutingCommand.runNative("lscpu -p=cpu,node");
        for (final String line : lscpu) {
            if (!line.startsWith("#")) {
                final int pos = line.indexOf(44);
                if (pos <= 0 || pos >= line.length()) {
                    continue;
                }
                numaNodeMap.put(ParseUtil.parseIntOrDefault(line.substring(0, pos), 0), ParseUtil.parseIntOrDefault(line.substring(pos + 1), 0));
            }
        }
        return numaNodeMap;
    }
    
    private static Set<CentralProcessor.ProcessorCache> mapCachesFromLscpu() {
        final Set<CentralProcessor.ProcessorCache> caches = new HashSet<CentralProcessor.ProcessorCache>();
        int level = 0;
        CentralProcessor.ProcessorCache.Type type = null;
        int associativity = 0;
        int lineSize = 0;
        long size = 0L;
        final List<String> lscpu = ExecutingCommand.runNative("lscpu -B -C --json");
        for (final String line : lscpu) {
            final String s = line.trim();
            if (s.startsWith("}")) {
                if (level > 0 && type != null) {
                    caches.add(new CentralProcessor.ProcessorCache(level, associativity, lineSize, size, type));
                }
                level = 0;
                type = null;
                associativity = 0;
                lineSize = 0;
                size = 0L;
            }
            else if (s.contains("one-size")) {
                final String[] split = ParseUtil.notDigits.split(s);
                if (split.length <= 1) {
                    continue;
                }
                size = ParseUtil.parseLongOrDefault(split[1], 0L);
            }
            else if (s.contains("ways")) {
                final String[] split = ParseUtil.notDigits.split(s);
                if (split.length <= 1) {
                    continue;
                }
                associativity = ParseUtil.parseIntOrDefault(split[1], 0);
            }
            else if (s.contains("type")) {
                final String[] split = s.split("\"");
                if (split.length <= 2) {
                    continue;
                }
                type = parseCacheType(split[split.length - 2]);
            }
            else if (s.contains("level")) {
                final String[] split = ParseUtil.notDigits.split(s);
                if (split.length <= 1) {
                    continue;
                }
                level = ParseUtil.parseIntOrDefault(split[1], 0);
            }
            else {
                if (!s.contains("coherency-size")) {
                    continue;
                }
                final String[] split = ParseUtil.notDigits.split(s);
                if (split.length <= 1) {
                    continue;
                }
                lineSize = ParseUtil.parseIntOrDefault(split[1], 0);
            }
        }
        return caches;
    }
    
    public long[] querySystemCpuLoadTicks() {
        long[] ticks = CpuStat.getSystemCpuLoadTicks();
        if (LongStream.of(ticks).sum() == 0L) {
            ticks = CpuStat.getSystemCpuLoadTicks();
        }
        final long hz = LinuxOperatingSystem.getHz();
        for (int i = 0; i < ticks.length; ++i) {
            ticks[i] = ticks[i] * 1000L / hz;
        }
        return ticks;
    }
    
    public long[] queryCurrentFreq() {
        final long[] freqs = new long[this.getLogicalProcessorCount()];
        long max = 0L;
        final Udev.UdevContext udev = Udev.INSTANCE.udev_new();
        try {
            final Udev.UdevEnumerate enumerate = udev.enumerateNew();
            try {
                enumerate.addMatchSubsystem("cpu");
                enumerate.scanDevices();
                for (Udev.UdevListEntry entry = enumerate.getListEntry(); entry != null; entry = entry.getNext()) {
                    final String syspath = entry.getName();
                    final int cpu = ParseUtil.getFirstIntValue(syspath);
                    if (cpu >= 0 && cpu < freqs.length) {
                        freqs[cpu] = FileUtil.getLongFromFile(syspath + "/cpufreq/scaling_cur_freq");
                        if (freqs[cpu] == 0L) {
                            freqs[cpu] = FileUtil.getLongFromFile(syspath + "/cpufreq/cpuinfo_cur_freq");
                        }
                    }
                    if (max < freqs[cpu]) {
                        max = freqs[cpu];
                    }
                }
                if (max > 0L) {
                    for (int i = 0; i < freqs.length; ++i) {
                        final long[] array = freqs;
                        final int n = i;
                        array[n] *= 1000L;
                    }
                    return freqs;
                }
            }
            finally {
                enumerate.unref();
            }
        }
        finally {
            udev.unref();
        }
        Arrays.fill(freqs, -1L);
        final List<String> cpuInfo = FileUtil.readFile(ProcPath.CPUINFO);
        int proc = 0;
        for (final String s : cpuInfo) {
            if (s.toLowerCase(Locale.ROOT).contains("cpu mhz")) {
                freqs[proc] = Math.round(ParseUtil.parseLastDouble(s, 0.0) * 1000000.0);
                if (++proc >= freqs.length) {
                    break;
                }
                continue;
            }
        }
        return freqs;
    }
    
    public long queryMaxFreq() {
        long policyMax = -1L;
        final Udev.UdevContext udev = Udev.INSTANCE.udev_new();
        try {
            final Udev.UdevEnumerate enumerate = udev.enumerateNew();
            try {
                enumerate.addMatchSubsystem("cpu");
                enumerate.scanDevices();
                final Udev.UdevListEntry entry = enumerate.getListEntry();
                if (entry != null) {
                    final String syspath = entry.getName();
                    final String cpuFreqPath = syspath.substring(0, syspath.lastIndexOf(File.separatorChar)) + "/cpufreq";
                    final String policyPrefix = cpuFreqPath + "/policy";
                    try (final Stream<Path> path = Files.list(Paths.get(cpuFreqPath, new String[0]))) {
                        final Optional<Long> maxPolicy = path.filter(p -> p.toString().startsWith(policyPrefix)).map(p -> {
                            long freq = FileUtil.getLongFromFile(p.toString() + "/scaling_max_freq");
                            if (freq == 0L) {
                                freq = FileUtil.getLongFromFile(p.toString() + "/cpuinfo_max_freq");
                            }
                            return freq;
                        }).max(Long::compare);
                        if (maxPolicy.isPresent()) {
                            policyMax = maxPolicy.get() * 1000L;
                        }
                    }
                    catch (final IOException ex) {}
                }
            }
            finally {
                enumerate.unref();
            }
        }
        finally {
            udev.unref();
        }
        final long lshwMax = Lshw.queryCpuCapacity();
        return LongStream.concat(LongStream.of(policyMax, lshwMax), Arrays.stream(this.getCurrentFreq())).max().orElse(-1L);
    }
    
    @Override
    public double[] getSystemLoadAverage(final int nelem) {
        if (nelem < 1 || nelem > 3) {
            throw new IllegalArgumentException("Must include from one to three elements.");
        }
        final double[] average = new double[nelem];
        final int retval = LinuxLibc.INSTANCE.getloadavg(average, nelem);
        if (retval < nelem) {
            for (int i = Math.max(retval, 0); i < average.length; ++i) {
                average[i] = -1.0;
            }
        }
        return average;
    }
    
    public long[][] queryProcessorCpuLoadTicks() {
        long[][] ticks = CpuStat.getProcessorCpuLoadTicks(this.getLogicalProcessorCount());
        if (LongStream.of(ticks[0]).sum() == 0L) {
            ticks = CpuStat.getProcessorCpuLoadTicks(this.getLogicalProcessorCount());
        }
        final long hz = LinuxOperatingSystem.getHz();
        for (int i = 0; i < ticks.length; ++i) {
            for (int j = 0; j < ticks[i].length; ++j) {
                ticks[i][j] = ticks[i][j] * 1000L / hz;
            }
        }
        return ticks;
    }
    
    private static String getProcessorID(final String vendor, final String stepping, final String model, final String family, final String[] flags) {
        boolean procInfo = false;
        String marker = "Processor Information";
        for (final String checkLine : ExecutingCommand.runNative("dmidecode -t 4")) {
            if (!procInfo && checkLine.contains(marker)) {
                marker = "ID:";
                procInfo = true;
            }
            else {
                if (procInfo && checkLine.contains(marker)) {
                    return checkLine.split(marker)[1].trim();
                }
                continue;
            }
        }
        marker = "eax=";
        for (final String checkLine : ExecutingCommand.runNative("cpuid -1r")) {
            if (checkLine.contains(marker) && checkLine.trim().startsWith("0x00000001")) {
                String eax = "";
                String edx = "";
                for (final String register : ParseUtil.whitespaces.split(checkLine)) {
                    if (register.startsWith("eax=")) {
                        eax = ParseUtil.removeMatchingString(register, "eax=0x");
                    }
                    else if (register.startsWith("edx=")) {
                        edx = ParseUtil.removeMatchingString(register, "edx=0x");
                    }
                }
                return edx + eax;
            }
        }
        if (vendor.startsWith("0x")) {
            return createMIDR(vendor, stepping, model, family) + "00000000";
        }
        return AbstractCentralProcessor.createProcessorID(stepping, model, family, flags);
    }
    
    private static String createMIDR(final String vendor, final String stepping, final String model, final String family) {
        int midrBytes = 0;
        if (stepping.startsWith("r") && stepping.contains("p")) {
            final String[] rev = stepping.substring(1).split("p");
            midrBytes |= ParseUtil.parseLastInt(rev[1], 0);
            midrBytes |= ParseUtil.parseLastInt(rev[0], 0) << 20;
        }
        midrBytes |= ParseUtil.parseLastInt(model, 0) << 4;
        midrBytes |= ParseUtil.parseLastInt(family, 0) << 16;
        midrBytes |= ParseUtil.parseLastInt(vendor, 0) << 24;
        return String.format(Locale.ROOT, "%08X", midrBytes);
    }
    
    public long queryContextSwitches() {
        return CpuStat.getContextSwitches();
    }
    
    public long queryInterrupts() {
        return CpuStat.getInterrupts();
    }
    
    static {
        LOG = LoggerFactory.getLogger(LinuxCentralProcessor.class);
    }
}
