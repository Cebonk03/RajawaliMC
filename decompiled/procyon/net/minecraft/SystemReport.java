// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft;

import com.mojang.logging.LogUtils;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.nio.file.FileStore;
import java.nio.file.InvalidPathException;
import java.nio.file.Files;
import java.nio.file.Path;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GraphicsCard;
import oshi.hardware.GlobalMemory;
import oshi.hardware.VirtualMemory;
import java.util.Iterator;
import java.util.Objects;
import oshi.hardware.PhysicalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import java.util.function.Supplier;
import java.util.List;
import java.util.Locale;
import java.lang.management.ManagementFactory;
import java.util.function.Predicate;
import oshi.SystemInfo;
import com.google.common.collect.Maps;
import java.util.Map;
import org.slf4j.Logger;

public class SystemReport
{
    public static final long BYTES_PER_MEBIBYTE = 1048576L;
    private static final long ONE_GIGA = 1000000000L;
    private static final Logger LOGGER;
    private static final String OPERATING_SYSTEM;
    private static final String JAVA_VERSION;
    private static final String JAVA_VM_VERSION;
    private final Map<String, String> entries;
    
    public SystemReport() {
        this.entries = (Map<String, String>)Maps.newLinkedHashMap();
        this.setDetail("Minecraft Version", SharedConstants.getCurrentVersion().name());
        this.setDetail("Minecraft Version ID", SharedConstants.getCurrentVersion().id());
        this.setDetail("Operating System", SystemReport.OPERATING_SYSTEM);
        this.setDetail("Java Version", SystemReport.JAVA_VERSION);
        this.setDetail("Java VM Version", SystemReport.JAVA_VM_VERSION);
        this.setDetail("Memory", () -> {
            final Runtime runtime = Runtime.getRuntime();
            final long l = runtime.maxMemory();
            final long l2 = runtime.totalMemory();
            final long l3 = runtime.freeMemory();
            final long l4 = l / 1048576L;
            final long l5 = l2 / 1048576L;
            final long l6 = l3 / 1048576L;
            return l3 + " bytes (" + l6 + " MiB) / " + l2 + " bytes (" + l5 + " MiB) up to " + l + " bytes (" + l4 + " MiB)";
        });
        this.setDetail("CPUs", () -> String.valueOf(Runtime.getRuntime().availableProcessors()));
        this.ignoreErrors("hardware", () -> this.putHardware(new SystemInfo()));
        this.setDetail("JVM Flags", () -> printJvmFlags(string -> string.startsWith("-X")));
        this.setDetail("Debug Flags", () -> printJvmFlags(string -> string.startsWith("-DMC_DEBUG_")));
    }
    
    private static String printJvmFlags(final Predicate<String> typePredicate) {
        final List<String> inputArguments = ManagementFactory.getRuntimeMXBean().getInputArguments();
        final List<String> list = inputArguments.stream().filter(typePredicate).toList();
        return String.format(Locale.ROOT, "%d total; %s", list.size(), String.join(" ", list));
    }
    
    public void setDetail(final String identifier, final String value) {
        this.entries.put(identifier, value);
    }
    
    public void setDetail(final String identifier, final Supplier<String> valueSupplier) {
        try {
            this.setDetail(identifier, valueSupplier.get());
        }
        catch (final Exception var4) {
            SystemReport.LOGGER.warn("Failed to get system info for {}", identifier, var4);
            this.setDetail(identifier, "ERR");
        }
    }
    
    private void putHardware(final SystemInfo info) {
        final HardwareAbstractionLayer hardware = info.getHardware();
        this.ignoreErrors("processor", () -> this.putProcessor(hardware.getProcessor()));
        this.ignoreErrors("graphics", () -> this.putGraphics(hardware.getGraphicsCards()));
        this.ignoreErrors("memory", () -> this.putMemory(hardware.getMemory()));
        this.ignoreErrors("storage", this::putStorage);
    }
    
    private void ignoreErrors(final String groupIdentifier, final Runnable executor) {
        try {
            executor.run();
        }
        catch (final Throwable var4) {
            SystemReport.LOGGER.warn("Failed retrieving info for group {}", groupIdentifier, var4);
        }
    }
    
    public static float sizeInMiB(final long bytes) {
        return bytes / 1048576.0f;
    }
    
    private void putPhysicalMemory(final List<PhysicalMemory> memorySlots) {
        int i = 0;
        for (PhysicalMemory physicalMemory : memorySlots) {
            final String string = String.format(Locale.ROOT, "Memory slot #%d ", i++);
            this.setDetail(string + "capacity (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(physicalMemory.getCapacity())));
            this.setDetail(string + "clockSpeed (GHz)", () -> String.format(Locale.ROOT, "%.2f", physicalMemory.getClockSpeed() / 1.0E9f));
            final String identifier = string + "type";
            final PhysicalMemory obj = physicalMemory;
            Objects.requireNonNull(obj);
            this.setDetail(identifier, obj::getMemoryType);
        }
    }
    
    private void putVirtualMemory(final VirtualMemory memory) {
        this.setDetail("Virtual memory max (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(memory.getVirtualMax())));
        this.setDetail("Virtual memory used (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(memory.getVirtualInUse())));
        this.setDetail("Swap memory total (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(memory.getSwapTotal())));
        this.setDetail("Swap memory used (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(memory.getSwapUsed())));
    }
    
    private void putMemory(final GlobalMemory memory) {
        this.ignoreErrors("physical memory", () -> this.putPhysicalMemory(memory.getPhysicalMemory()));
        this.ignoreErrors("virtual memory", () -> this.putVirtualMemory(memory.getVirtualMemory()));
    }
    
    private void putGraphics(final List<GraphicsCard> gpus) {
        int i = 0;
        for (GraphicsCard graphicsCard : gpus) {
            final String string = String.format(Locale.ROOT, "Graphics card #%d ", i++);
            final String identifier = string + "name";
            final GraphicsCard obj = graphicsCard;
            Objects.requireNonNull(obj);
            this.setDetail(identifier, obj::getName);
            final String identifier2 = string + "vendor";
            final GraphicsCard obj2 = graphicsCard;
            Objects.requireNonNull(obj2);
            this.setDetail(identifier2, obj2::getVendor);
            this.setDetail(string + "VRAM (MiB)", () -> String.format(Locale.ROOT, "%.2f", sizeInMiB(graphicsCard.getVRam())));
            final String identifier3 = string + "deviceId";
            final GraphicsCard obj3 = graphicsCard;
            Objects.requireNonNull(obj3);
            this.setDetail(identifier3, obj3::getDeviceId);
            final String identifier4 = string + "versionInfo";
            final GraphicsCard obj4 = graphicsCard;
            Objects.requireNonNull(obj4);
            this.setDetail(identifier4, obj4::getVersionInfo);
        }
    }
    
    private void putProcessor(final CentralProcessor cpu) {
        final CentralProcessor.ProcessorIdentifier processorIdentifier = cpu.getProcessorIdentifier();
        final String identifier = "Processor Vendor";
        final CentralProcessor.ProcessorIdentifier obj = processorIdentifier;
        Objects.requireNonNull(obj);
        this.setDetail(identifier, obj::getVendor);
        final String identifier2 = "Processor Name";
        final CentralProcessor.ProcessorIdentifier obj2 = processorIdentifier;
        Objects.requireNonNull(obj2);
        this.setDetail(identifier2, obj2::getName);
        final String identifier3 = "Identifier";
        final CentralProcessor.ProcessorIdentifier obj3 = processorIdentifier;
        Objects.requireNonNull(obj3);
        this.setDetail(identifier3, obj3::getIdentifier);
        final String identifier4 = "Microarchitecture";
        final CentralProcessor.ProcessorIdentifier obj4 = processorIdentifier;
        Objects.requireNonNull(obj4);
        this.setDetail(identifier4, obj4::getMicroarchitecture);
        this.setDetail("Frequency (GHz)", () -> String.format(Locale.ROOT, "%.2f", processorIdentifier.getVendorFreq() / 1.0E9f));
        this.setDetail("Number of physical packages", () -> String.valueOf(cpu.getPhysicalPackageCount()));
        this.setDetail("Number of physical CPUs", () -> String.valueOf(cpu.getPhysicalProcessorCount()));
        this.setDetail("Number of logical CPUs", () -> String.valueOf(cpu.getLogicalProcessorCount()));
    }
    
    private void putStorage() {
        this.putSpaceForProperty("jna.tmpdir");
        this.putSpaceForProperty("org.lwjgl.system.SharedLibraryExtractPath");
        this.putSpaceForProperty("io.netty.native.workdir");
        this.putSpaceForProperty("java.io.tmpdir");
        this.putSpaceForPath("workdir", () -> "");
    }
    
    private void putSpaceForProperty(final String property) {
        this.putSpaceForPath(property, () -> System.getProperty(property));
    }
    
    private void putSpaceForPath(final String property, final Supplier<String> valueSupplier) {
        final String string = "Space in storage for " + property + " (MiB)";
        try {
            final String string2 = valueSupplier.get();
            if (string2 == null) {
                this.setDetail(string, "<path not set>");
                return;
            }
            final FileStore fileStore = Files.getFileStore(Path.of(string2, new String[0]));
            this.setDetail(string, String.format(Locale.ROOT, "available: %.2f, total: %.2f", sizeInMiB(fileStore.getUsableSpace()), sizeInMiB(fileStore.getTotalSpace())));
        }
        catch (final InvalidPathException var6) {
            SystemReport.LOGGER.warn("{} is not a path", property, var6);
            this.setDetail(string, "<invalid path>");
        }
        catch (final Exception var7) {
            SystemReport.LOGGER.warn("Failed retrieving storage space for {}", property, var7);
            this.setDetail(string, "ERR");
        }
    }
    
    public void appendToCrashReportString(final StringBuilder reportAppender) {
        reportAppender.append("-- ").append("System Details").append(" --\n");
        reportAppender.append("Details:");
        this.entries.forEach((string, string1) -> {
            reportAppender.append("\n\t");
            reportAppender.append(string);
            reportAppender.append(": ");
            reportAppender.append(string1);
        });
    }
    
    public String toLineSeparatedString() {
        return this.entries.entrySet().stream().map(entry -> (String)entry.getKey() + ": " + (String)entry.getValue()).collect((Collector<? super Object, ?, String>)Collectors.joining(System.lineSeparator()));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        OPERATING_SYSTEM = System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
        JAVA_VERSION = System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
        JAVA_VM_VERSION = System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
    }
}
