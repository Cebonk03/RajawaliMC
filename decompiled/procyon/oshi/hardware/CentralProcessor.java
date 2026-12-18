// 
// Decompiled by Procyon v0.6.0
// 

package oshi.hardware;

import java.util.Properties;
import oshi.util.FileUtil;
import java.util.regex.Matcher;
import oshi.util.ParseUtil;
import java.util.regex.Pattern;
import oshi.util.Memoizer;
import java.util.function.Supplier;
import java.util.Locale;
import java.util.Objects;
import oshi.annotation.concurrent.Immutable;
import oshi.util.Util;
import java.util.List;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public interface CentralProcessor
{
    ProcessorIdentifier getProcessorIdentifier();
    
    long getMaxFreq();
    
    long[] getCurrentFreq();
    
    List<LogicalProcessor> getLogicalProcessors();
    
    List<PhysicalProcessor> getPhysicalProcessors();
    
    List<ProcessorCache> getProcessorCaches();
    
    List<String> getFeatureFlags();
    
    double getSystemCpuLoadBetweenTicks(final long[] p0);
    
    long[] getSystemCpuLoadTicks();
    
    double[] getSystemLoadAverage(final int p0);
    
    default double getSystemCpuLoad(final long delay) {
        final long start = System.nanoTime();
        final long[] oldTicks = this.getSystemCpuLoadTicks();
        final long toWait = delay - (System.nanoTime() - start) / 1000000L;
        if (toWait > 0L) {
            Util.sleep(delay);
        }
        return this.getSystemCpuLoadBetweenTicks(oldTicks);
    }
    
    default double[] getProcessorCpuLoad(final long delay) {
        final long start = System.nanoTime();
        final long[][] oldTicks = this.getProcessorCpuLoadTicks();
        final long toWait = delay - (System.nanoTime() - start) / 1000000L;
        if (toWait > 0L) {
            Util.sleep(delay);
        }
        return this.getProcessorCpuLoadBetweenTicks(oldTicks);
    }
    
    double[] getProcessorCpuLoadBetweenTicks(final long[][] p0);
    
    long[][] getProcessorCpuLoadTicks();
    
    int getLogicalProcessorCount();
    
    int getPhysicalProcessorCount();
    
    int getPhysicalPackageCount();
    
    long getContextSwitches();
    
    long getInterrupts();
    
    @Immutable
    public static class LogicalProcessor
    {
        private final int processorNumber;
        private final int physicalProcessorNumber;
        private final int physicalPackageNumber;
        private final int numaNode;
        private final int processorGroup;
        
        public LogicalProcessor(final int processorNumber, final int physicalProcessorNumber, final int physicalPackageNumber) {
            this(processorNumber, physicalProcessorNumber, physicalPackageNumber, 0, 0);
        }
        
        public LogicalProcessor(final int processorNumber, final int physicalProcessorNumber, final int physicalPackageNumber, final int numaNode) {
            this(processorNumber, physicalProcessorNumber, physicalPackageNumber, numaNode, 0);
        }
        
        public LogicalProcessor(final int processorNumber, final int physicalProcessorNumber, final int physicalPackageNumber, final int numaNode, final int processorGroup) {
            this.processorNumber = processorNumber;
            this.physicalProcessorNumber = physicalProcessorNumber;
            this.physicalPackageNumber = physicalPackageNumber;
            this.numaNode = numaNode;
            this.processorGroup = processorGroup;
        }
        
        public int getProcessorNumber() {
            return this.processorNumber;
        }
        
        public int getPhysicalProcessorNumber() {
            return this.physicalProcessorNumber;
        }
        
        public int getPhysicalPackageNumber() {
            return this.physicalPackageNumber;
        }
        
        public int getNumaNode() {
            return this.numaNode;
        }
        
        public int getProcessorGroup() {
            return this.processorGroup;
        }
        
        @Override
        public String toString() {
            return "LogicalProcessor [processorNumber=" + this.processorNumber + ", coreNumber=" + this.physicalProcessorNumber + ", packageNumber=" + this.physicalPackageNumber + ", numaNode=" + this.numaNode + ", processorGroup=" + this.processorGroup + "]";
        }
    }
    
    @Immutable
    public static class PhysicalProcessor
    {
        private final int physicalPackageNumber;
        private final int physicalProcessorNumber;
        private final int efficiency;
        private final String idString;
        
        public PhysicalProcessor(final int physicalPackageNumber, final int physicalProcessorNumber) {
            this(physicalPackageNumber, physicalProcessorNumber, 0, "");
        }
        
        public PhysicalProcessor(final int physicalPackageNumber, final int physicalProcessorNumber, final int efficiency, final String idString) {
            this.physicalPackageNumber = physicalPackageNumber;
            this.physicalProcessorNumber = physicalProcessorNumber;
            this.efficiency = efficiency;
            this.idString = idString;
        }
        
        public int getPhysicalPackageNumber() {
            return this.physicalPackageNumber;
        }
        
        public int getPhysicalProcessorNumber() {
            return this.physicalProcessorNumber;
        }
        
        public int getEfficiency() {
            return this.efficiency;
        }
        
        public String getIdString() {
            return this.idString;
        }
        
        @Override
        public String toString() {
            return "PhysicalProcessor [package/core=" + this.physicalPackageNumber + "/" + this.physicalProcessorNumber + ", efficiency=" + this.efficiency + ", idString=" + this.idString + "]";
        }
    }
    
    @Immutable
    public static class ProcessorCache
    {
        private final byte level;
        private final byte associativity;
        private final short lineSize;
        private final int cacheSize;
        private final Type type;
        
        public ProcessorCache(final byte level, final byte associativity, final short lineSize, final int cacheSize, final Type type) {
            this.level = level;
            this.associativity = associativity;
            this.lineSize = lineSize;
            this.cacheSize = cacheSize;
            this.type = type;
        }
        
        public ProcessorCache(final int level, final int associativity, final int lineSize, final long cacheSize, final Type type) {
            this((byte)level, (byte)associativity, (short)lineSize, (int)cacheSize, type);
        }
        
        public byte getLevel() {
            return this.level;
        }
        
        public byte getAssociativity() {
            return this.associativity;
        }
        
        public short getLineSize() {
            return this.lineSize;
        }
        
        public int getCacheSize() {
            return this.cacheSize;
        }
        
        public Type getType() {
            return this.type;
        }
        
        @Override
        public String toString() {
            return "ProcessorCache [L" + this.level + " " + this.type + ", cacheSize=" + this.cacheSize + ", " + ((this.associativity > 0) ? (this.associativity + "-way") : "unknown") + " associativity, lineSize=" + this.lineSize + "]";
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || !(obj instanceof ProcessorCache)) {
                return false;
            }
            final ProcessorCache other = (ProcessorCache)obj;
            return this.associativity == other.associativity && this.cacheSize == other.cacheSize && this.level == other.level && this.lineSize == other.lineSize && this.type == other.type;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.associativity, this.cacheSize, this.level, this.lineSize, this.type);
        }
        
        public enum Type
        {
            UNIFIED, 
            INSTRUCTION, 
            DATA, 
            TRACE;
            
            @Override
            public String toString() {
                return this.name().substring(0, 1) + this.name().substring(1).toLowerCase(Locale.ROOT);
            }
        }
    }
    
    @Immutable
    public static final class ProcessorIdentifier
    {
        private static final String OSHI_ARCHITECTURE_PROPERTIES = "oshi.architecture.properties";
        private final String cpuVendor;
        private final String cpuName;
        private final String cpuFamily;
        private final String cpuModel;
        private final String cpuStepping;
        private final String processorID;
        private final String cpuIdentifier;
        private final boolean cpu64bit;
        private final long cpuVendorFreq;
        private final Supplier<String> microArchictecture;
        
        public ProcessorIdentifier(final String cpuVendor, final String cpuName, final String cpuFamily, final String cpuModel, final String cpuStepping, final String processorID, final boolean cpu64bit) {
            this(cpuVendor, cpuName, cpuFamily, cpuModel, cpuStepping, processorID, cpu64bit, -1L);
        }
        
        public ProcessorIdentifier(final String cpuVendor, final String cpuName, final String cpuFamily, final String cpuModel, final String cpuStepping, final String processorID, final boolean cpu64bit, final long vendorFreq) {
            this.microArchictecture = Memoizer.memoize(this::queryMicroarchitecture);
            this.cpuVendor = (cpuVendor.startsWith("0x") ? this.queryVendorFromImplementer(cpuVendor) : cpuVendor);
            this.cpuName = cpuName;
            this.cpuFamily = cpuFamily;
            this.cpuModel = cpuModel;
            this.cpuStepping = cpuStepping;
            this.processorID = processorID;
            this.cpu64bit = cpu64bit;
            final StringBuilder sb = new StringBuilder();
            if (cpuVendor.contentEquals("GenuineIntel")) {
                sb.append(cpu64bit ? "Intel64" : "x86");
            }
            else {
                sb.append(cpuVendor);
            }
            sb.append(" Family ").append(cpuFamily);
            sb.append(" Model ").append(cpuModel);
            sb.append(" Stepping ").append(cpuStepping);
            this.cpuIdentifier = sb.toString();
            if (vendorFreq > 0L) {
                this.cpuVendorFreq = vendorFreq;
            }
            else {
                final Pattern pattern = Pattern.compile("@ (.*)$");
                final Matcher matcher = pattern.matcher(cpuName);
                if (matcher.find()) {
                    final String unit = matcher.group(1);
                    this.cpuVendorFreq = ParseUtil.parseHertz(unit);
                }
                else {
                    this.cpuVendorFreq = -1L;
                }
            }
        }
        
        public String getVendor() {
            return this.cpuVendor;
        }
        
        public String getName() {
            return this.cpuName;
        }
        
        public String getFamily() {
            return this.cpuFamily;
        }
        
        public String getModel() {
            return this.cpuModel;
        }
        
        public String getStepping() {
            return this.cpuStepping;
        }
        
        public String getProcessorID() {
            return this.processorID;
        }
        
        public String getIdentifier() {
            return this.cpuIdentifier;
        }
        
        public boolean isCpu64bit() {
            return this.cpu64bit;
        }
        
        public long getVendorFreq() {
            return this.cpuVendorFreq;
        }
        
        public String getMicroarchitecture() {
            return this.microArchictecture.get();
        }
        
        private String queryMicroarchitecture() {
            String arch = null;
            final Properties archProps = FileUtil.readPropertiesFromFilename("oshi.architecture.properties");
            final StringBuilder sb = new StringBuilder();
            final String ucVendor = this.cpuVendor.toUpperCase(Locale.ROOT);
            if (ucVendor.contains("AMD")) {
                sb.append("amd.");
            }
            else if (ucVendor.contains("ARM")) {
                sb.append("arm.");
            }
            else if (ucVendor.contains("IBM")) {
                final int powerIdx = this.cpuName.indexOf("_POWER");
                if (powerIdx > 0) {
                    arch = this.cpuName.substring(powerIdx + 1);
                }
            }
            else if (ucVendor.contains("APPLE")) {
                sb.append("apple.");
            }
            if (Util.isBlank(arch) && !sb.toString().equals("arm.")) {
                sb.append(this.cpuFamily);
                arch = archProps.getProperty(sb.toString());
            }
            if (Util.isBlank(arch)) {
                sb.append('.').append(this.cpuModel);
                arch = archProps.getProperty(sb.toString());
            }
            if (Util.isBlank(arch)) {
                sb.append('.').append(this.cpuStepping);
                arch = archProps.getProperty(sb.toString());
            }
            return Util.isBlank(arch) ? "unknown" : arch;
        }
        
        private String queryVendorFromImplementer(final String cpuVendor) {
            final Properties archProps = FileUtil.readPropertiesFromFilename("oshi.architecture.properties");
            return archProps.getProperty("hw_impl." + cpuVendor, cpuVendor);
        }
        
        @Override
        public String toString() {
            return this.getIdentifier();
        }
    }
}
