// 
// Decompiled by Procyon v0.6.0
// 

package oshi.software.os.linux;

import oshi.driver.linux.proc.CpuStat;
import oshi.driver.linux.proc.Auxv;
import com.sun.jna.platform.linux.Udev;
import oshi.util.GlobalConfig;
import org.slf4j.LoggerFactory;
import java.util.Comparator;
import java.util.function.Predicate;
import oshi.software.os.OSService;
import java.util.Properties;
import oshi.software.os.NetworkParams;
import oshi.driver.linux.proc.UpTime;
import com.sun.jna.Native;
import com.sun.jna.platform.linux.LibC;
import oshi.jna.Struct;
import oshi.software.os.OSThread;
import java.io.IOException;
import java.nio.file.Files;
import oshi.jna.platform.linux.LinuxLibc;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Set;
import java.io.File;
import java.util.HashSet;
import oshi.driver.linux.proc.ProcessStat;
import oshi.software.os.OSProcess;
import oshi.driver.linux.Who;
import oshi.software.os.OSSession;
import oshi.software.os.InternetProtocolStats;
import oshi.software.os.FileSystem;
import oshi.util.ExecutingCommand;
import oshi.util.tuples.Triplet;
import oshi.util.ParseUtil;
import oshi.util.FileUtil;
import oshi.util.platform.linux.ProcPath;
import oshi.software.os.OperatingSystem;
import oshi.util.tuples.Pair;
import oshi.util.Memoizer;
import oshi.software.os.ApplicationInfo;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import oshi.annotation.concurrent.ThreadSafe;
import oshi.software.common.AbstractOperatingSystem;

@ThreadSafe
public class LinuxOperatingSystem extends AbstractOperatingSystem
{
    private static final Logger LOG;
    private static final String OS_RELEASE_LOG = "os-release: {}";
    private static final String LSB_RELEASE_A_LOG = "lsb_release -a: {}";
    private static final String LSB_RELEASE_LOG = "lsb-release: {}";
    private static final String RELEASE_DELIM = " release ";
    private static final String DOUBLE_QUOTES = "(?:^\")|(?:\"$)";
    private static final String FILENAME_PROPERTIES = "oshi.linux.filename.properties";
    public static final boolean HAS_UDEV;
    public static final boolean HAS_GETTID;
    public static final boolean HAS_SYSCALL_GETTID;
    private final Supplier<List<ApplicationInfo>> installedAppsSupplier;
    private static final long USER_HZ;
    private static final long PAGE_SIZE;
    private static final String OS_NAME;
    static final long BOOTTIME;
    private static final int[] PPID_INDEX;
    
    public LinuxOperatingSystem() {
        this.installedAppsSupplier = (Supplier<List<ApplicationInfo>>)Memoizer.memoize(LinuxInstalledApps::queryInstalledApps, Memoizer.installedAppsExpiration());
        super.getVersionInfo();
    }
    
    public String queryManufacturer() {
        return LinuxOperatingSystem.OS_NAME;
    }
    
    public Pair<String, OperatingSystem.OSVersionInfo> queryFamilyVersionInfo() {
        final Triplet<String, String, String> familyVersionCodename = queryFamilyVersionCodenameFromReleaseFiles();
        String buildNumber = null;
        final List<String> procVersion = FileUtil.readFile(ProcPath.VERSION);
        if (!procVersion.isEmpty()) {
            final String[] split2;
            final String[] split = split2 = ParseUtil.whitespaces.split(procVersion.get(0));
            for (final String s : split2) {
                if (!"Linux".equals(s) && !"version".equals(s)) {
                    buildNumber = s;
                    break;
                }
            }
        }
        final OperatingSystem.OSVersionInfo versionInfo = new OperatingSystem.OSVersionInfo((String)familyVersionCodename.getB(), (String)familyVersionCodename.getC(), buildNumber);
        return new Pair<String, OperatingSystem.OSVersionInfo>(familyVersionCodename.getA(), versionInfo);
    }
    
    @Override
    protected int queryBitness(final int jvmBitness) {
        if (jvmBitness < 64 && !ExecutingCommand.getFirstAnswer("uname -m").contains("64")) {
            return jvmBitness;
        }
        return 64;
    }
    
    @Override
    public FileSystem getFileSystem() {
        return (FileSystem)new LinuxFileSystem();
    }
    
    @Override
    public InternetProtocolStats getInternetProtocolStats() {
        return (InternetProtocolStats)new LinuxInternetProtocolStats();
    }
    
    @Override
    public List<OSSession> getSessions() {
        return LinuxOperatingSystem.USE_WHO_COMMAND ? super.getSessions() : Who.queryUtxent();
    }
    
    @Override
    public OSProcess getProcess(final int pid) {
        final OSProcess proc = (OSProcess)new LinuxOSProcess(pid, this);
        if (!proc.getState().equals((Object)OSProcess.State.INVALID)) {
            return proc;
        }
        return null;
    }
    
    public List<OSProcess> queryAllProcesses() {
        return this.queryChildProcesses(-1);
    }
    
    public List<OSProcess> queryChildProcesses(final int parentPid) {
        final File[] pidFiles = ProcessStat.getPidFiles();
        if (parentPid >= 0) {
            return this.queryProcessList(AbstractOperatingSystem.getChildrenOrDescendants(getParentPidsFromProcFiles(pidFiles), parentPid, false));
        }
        final Set<Integer> descendantPids = new HashSet<Integer>();
        for (final File procFile : pidFiles) {
            final int pid = ParseUtil.parseIntOrDefault(procFile.getName(), -2);
            if (pid != -2) {
                descendantPids.add(pid);
            }
        }
        return this.queryProcessList(descendantPids);
    }
    
    public List<OSProcess> queryDescendantProcesses(final int parentPid) {
        final File[] pidFiles = ProcessStat.getPidFiles();
        return this.queryProcessList(AbstractOperatingSystem.getChildrenOrDescendants(getParentPidsFromProcFiles(pidFiles), parentPid, true));
    }
    
    private List<OSProcess> queryProcessList(final Set<Integer> descendantPids) {
        final List<OSProcess> procs = new ArrayList<OSProcess>();
        for (final int pid : descendantPids) {
            final OSProcess proc = (OSProcess)new LinuxOSProcess(pid, this);
            if (!proc.getState().equals((Object)OSProcess.State.INVALID)) {
                procs.add(proc);
            }
        }
        return procs;
    }
    
    private static Map<Integer, Integer> getParentPidsFromProcFiles(final File[] pidFiles) {
        final Map<Integer, Integer> parentPidMap = new HashMap<Integer, Integer>();
        for (final File procFile : pidFiles) {
            final int pid = ParseUtil.parseIntOrDefault(procFile.getName(), 0);
            parentPidMap.put(pid, getParentPidFromProcFile(pid));
        }
        return parentPidMap;
    }
    
    private static int getParentPidFromProcFile(final int pid) {
        final String stat = FileUtil.getStringFromFile(String.format(Locale.ROOT, "/proc/%d/stat", pid));
        if (stat.isEmpty()) {
            return 0;
        }
        final long[] statArray = ParseUtil.parseStringToLongArray(stat, LinuxOperatingSystem.PPID_INDEX, ProcessStat.PROC_PID_STAT_LENGTH, ' ');
        return (int)statArray[0];
    }
    
    @Override
    public int getProcessId() {
        return LinuxLibc.INSTANCE.getpid();
    }
    
    @Override
    public int getProcessCount() {
        return ProcessStat.getPidFiles().length;
    }
    
    @Override
    public int getThreadId() {
        if (LinuxOperatingSystem.HAS_SYSCALL_GETTID) {
            return LinuxOperatingSystem.HAS_GETTID ? LinuxLibc.INSTANCE.gettid() : LinuxLibc.INSTANCE.syscall(LinuxLibc.SYS_GETTID, new Object[0]).intValue();
        }
        try {
            return ParseUtil.parseIntOrDefault(Files.readSymbolicLink(new File(ProcPath.THREAD_SELF).toPath()).getFileName().toString(), 0);
        }
        catch (final IOException e) {
            return 0;
        }
    }
    
    @Override
    public OSThread getCurrentThread() {
        return (OSThread)new LinuxOSThread(this.getProcessId(), this.getThreadId());
    }
    
    @Override
    public int getThreadCount() {
        try (final Struct.CloseableSysinfo info = new Struct.CloseableSysinfo()) {
            if (0 != LibC.INSTANCE.sysinfo((LibC.Sysinfo)info)) {
                LinuxOperatingSystem.LOG.error("Failed to get process thread count. Error code: {}", (Object)Native.getLastError());
                final int n = 0;
                info.close();
                return n;
            }
            return info.procs;
        }
        catch (final UnsatisfiedLinkError | NoClassDefFoundError e) {
            LinuxOperatingSystem.LOG.error("Failed to get procs from sysinfo. {}", e.getMessage());
            return 0;
        }
    }
    
    @Override
    public long getSystemUptime() {
        return (long)UpTime.getSystemUptimeSeconds();
    }
    
    @Override
    public long getSystemBootTime() {
        return LinuxOperatingSystem.BOOTTIME;
    }
    
    @Override
    public NetworkParams getNetworkParams() {
        return (NetworkParams)new LinuxNetworkParams();
    }
    
    @Override
    public List<ApplicationInfo> getInstalledApplications() {
        return this.installedAppsSupplier.get();
    }
    
    private static Triplet<String, String, String> queryFamilyVersionCodenameFromReleaseFiles() {
        Triplet<String, String, String> familyVersionCodename;
        if ((familyVersionCodename = readDistribRelease("/etc/system-release")) != null) {
            return familyVersionCodename;
        }
        if ((familyVersionCodename = readOsRelease()) != null) {
            return familyVersionCodename;
        }
        if ((familyVersionCodename = execLsbRelease()) != null) {
            return familyVersionCodename;
        }
        if ((familyVersionCodename = readLsbRelease()) != null) {
            return familyVersionCodename;
        }
        final String etcDistribRelease = getReleaseFilename();
        if ((familyVersionCodename = readDistribRelease(etcDistribRelease)) != null) {
            return familyVersionCodename;
        }
        final String family = filenameToFamily(etcDistribRelease.replace("/etc/", "").replace("release", "").replace("version", "").replace("-", "").replace("_", ""));
        return new Triplet<String, String, String>(family, "unknown", "unknown");
    }
    
    private static Triplet<String, String, String> readOsRelease() {
        String family = null;
        String versionId = "unknown";
        String codeName = "unknown";
        final List<String> osRelease = FileUtil.readFile("/etc/os-release");
        for (String line : osRelease) {
            if (line.startsWith("VERSION=")) {
                LinuxOperatingSystem.LOG.debug("os-release: {}", line);
                line = line.replace("VERSION=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
                String[] split = line.split("[()]");
                if (split.length <= 1) {
                    split = line.split(", ");
                }
                if (split.length > 0) {
                    versionId = split[0].trim();
                }
                if (split.length <= 1) {
                    continue;
                }
                codeName = split[1].trim();
            }
            else if (line.startsWith("NAME=") && family == null) {
                LinuxOperatingSystem.LOG.debug("os-release: {}", line);
                family = line.replace("NAME=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
            }
            else {
                if (!line.startsWith("VERSION_ID=") || !versionId.equals("unknown")) {
                    continue;
                }
                LinuxOperatingSystem.LOG.debug("os-release: {}", line);
                versionId = line.replace("VERSION_ID=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
            }
        }
        return (family == null) ? null : new Triplet<String, String, String>(family, versionId, codeName);
    }
    
    private static Triplet<String, String, String> execLsbRelease() {
        String family = null;
        String versionId = "unknown";
        String codeName = "unknown";
        for (String line : ExecutingCommand.runNative("lsb_release -a")) {
            if (line.startsWith("Description:")) {
                LinuxOperatingSystem.LOG.debug("lsb_release -a: {}", line);
                line = line.replace("Description:", "").trim();
                if (!line.contains(" release ")) {
                    continue;
                }
                final Triplet<String, String, String> triplet = parseRelease(line, " release ");
                family = triplet.getA();
                if (versionId.equals("unknown")) {
                    versionId = triplet.getB();
                }
                if (!codeName.equals("unknown")) {
                    continue;
                }
                codeName = triplet.getC();
            }
            else if (line.startsWith("Distributor ID:") && family == null) {
                LinuxOperatingSystem.LOG.debug("lsb_release -a: {}", line);
                family = line.replace("Distributor ID:", "").trim();
            }
            else if (line.startsWith("Release:") && versionId.equals("unknown")) {
                LinuxOperatingSystem.LOG.debug("lsb_release -a: {}", line);
                versionId = line.replace("Release:", "").trim();
            }
            else {
                if (!line.startsWith("Codename:") || !codeName.equals("unknown")) {
                    continue;
                }
                LinuxOperatingSystem.LOG.debug("lsb_release -a: {}", line);
                codeName = line.replace("Codename:", "").trim();
            }
        }
        return (family == null) ? null : new Triplet<String, String, String>(family, versionId, codeName);
    }
    
    private static Triplet<String, String, String> readLsbRelease() {
        String family = null;
        String versionId = "unknown";
        String codeName = "unknown";
        final List<String> osRelease = FileUtil.readFile("/etc/lsb-release");
        for (String line : osRelease) {
            if (line.startsWith("DISTRIB_DESCRIPTION=")) {
                LinuxOperatingSystem.LOG.debug("lsb-release: {}", line);
                line = line.replace("DISTRIB_DESCRIPTION=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
                if (!line.contains(" release ")) {
                    continue;
                }
                final Triplet<String, String, String> triplet = parseRelease(line, " release ");
                family = triplet.getA();
                if (versionId.equals("unknown")) {
                    versionId = triplet.getB();
                }
                if (!codeName.equals("unknown")) {
                    continue;
                }
                codeName = triplet.getC();
            }
            else if (line.startsWith("DISTRIB_ID=") && family == null) {
                LinuxOperatingSystem.LOG.debug("lsb-release: {}", line);
                family = line.replace("DISTRIB_ID=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
            }
            else if (line.startsWith("DISTRIB_RELEASE=") && versionId.equals("unknown")) {
                LinuxOperatingSystem.LOG.debug("lsb-release: {}", line);
                versionId = line.replace("DISTRIB_RELEASE=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
            }
            else {
                if (!line.startsWith("DISTRIB_CODENAME=") || !codeName.equals("unknown")) {
                    continue;
                }
                LinuxOperatingSystem.LOG.debug("lsb-release: {}", line);
                codeName = line.replace("DISTRIB_CODENAME=", "").replaceAll("(?:^\")|(?:\"$)", "").trim();
            }
        }
        return (family == null) ? null : new Triplet<String, String, String>(family, versionId, codeName);
    }
    
    private static Triplet<String, String, String> readDistribRelease(final String filename) {
        if (new File(filename).exists()) {
            final List<String> osRelease = FileUtil.readFile(filename);
            for (final String line : osRelease) {
                LinuxOperatingSystem.LOG.debug("{}: {}", filename, line);
                if (line.contains(" release ")) {
                    return parseRelease(line, " release ");
                }
                if (line.contains(" VERSION ")) {
                    return parseRelease(line, " VERSION ");
                }
            }
        }
        return null;
    }
    
    private static Triplet<String, String, String> parseRelease(final String line, final String splitLine) {
        String[] split = line.split(splitLine);
        final String family = split[0].trim();
        String versionId = "unknown";
        String codeName = "unknown";
        if (split.length > 1) {
            split = split[1].split("[()]");
            if (split.length > 0) {
                versionId = split[0].trim();
            }
            if (split.length > 1) {
                codeName = split[1].trim();
            }
        }
        return new Triplet<String, String, String>(family, versionId, codeName);
    }
    
    protected static String getReleaseFilename() {
        final File etc = new File("/etc");
        final File[] matchingFiles = etc.listFiles(f -> (f.getName().endsWith("-release") || f.getName().endsWith("-version") || f.getName().endsWith("_release") || f.getName().endsWith("_version")) && !f.getName().endsWith("os-release") && !f.getName().endsWith("lsb-release") && !f.getName().endsWith("system-release"));
        if (matchingFiles != null && matchingFiles.length > 0) {
            return matchingFiles[0].getPath();
        }
        if (new File("/etc/release").exists()) {
            return "/etc/release";
        }
        return "/etc/issue";
    }
    
    private static String filenameToFamily(final String name) {
        if (name.isEmpty()) {
            return "Solaris";
        }
        if ("issue".equalsIgnoreCase(name)) {
            return "Unknown";
        }
        final Properties filenameProps = FileUtil.readPropertiesFromFilename("oshi.linux.filename.properties");
        final String family = filenameProps.getProperty(name.toLowerCase(Locale.ROOT));
        return (family != null) ? family : (name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1));
    }
    
    @Override
    public List<OSService> getServices() {
        final List<OSService> services = new ArrayList<OSService>();
        final Set<String> running = new HashSet<String>();
        for (final OSProcess p : this.getChildProcesses(1, OperatingSystem.ProcessFiltering.ALL_PROCESSES, OperatingSystem.ProcessSorting.PID_ASC, 0)) {
            final OSService s = new OSService(p.getName(), p.getProcessID(), OSService.State.RUNNING);
            services.add(s);
            running.add(p.getName());
        }
        boolean systemctlFound = false;
        final List<String> systemctl = ExecutingCommand.runNative("systemctl list-unit-files");
        String name = null;
        for (final String str : systemctl) {
            final String[] split = ParseUtil.whitespaces.split(str);
            if (split.length >= 2 && split[0].endsWith(".service") && "enabled".equals(split[1])) {
                name = split[0].substring(0, split[0].length() - 8);
                final int index = name.lastIndexOf(46);
                final String shortName = (index < 0 || index > name.length() - 2) ? name : name.substring(index + 1);
                if (running.contains(name) || running.contains(shortName)) {
                    continue;
                }
                final OSService s2 = new OSService(name, 0, OSService.State.STOPPED);
                services.add(s2);
                systemctlFound = true;
            }
        }
        if (!systemctlFound) {
            final File dir = new File("/etc/init");
            if (dir.exists() && dir.isDirectory()) {
                for (final File f : dir.listFiles((f, name) -> name.toLowerCase(Locale.ROOT).endsWith(".conf"))) {
                    final String name2 = f.getName().substring(0, f.getName().length() - 5);
                    final int index2 = name2.lastIndexOf(46);
                    final String shortName2 = (index2 < 0 || index2 > name2.length() - 2) ? name2 : name2.substring(index2 + 1);
                    if (!running.contains(name2) && !running.contains(shortName2)) {
                        final OSService s3 = new OSService(name2, 0, OSService.State.STOPPED);
                        services.add(s3);
                    }
                }
            }
            else {
                LinuxOperatingSystem.LOG.error("Directory: /etc/init does not exist");
            }
        }
        return services;
    }
    
    public static long getHz() {
        return LinuxOperatingSystem.USER_HZ;
    }
    
    public static long getPageSize() {
        return LinuxOperatingSystem.PAGE_SIZE;
    }
    
    static {
        LOG = LoggerFactory.getLogger(LinuxOperatingSystem.class);
        boolean hasUdev = false;
        boolean hasGettid = false;
        boolean hasSyscallGettid = false;
        try {
            if (GlobalConfig.get("oshi.os.linux.allowudev", true)) {
                try {
                    final Udev lib = Udev.INSTANCE;
                    hasUdev = true;
                }
                catch (final UnsatisfiedLinkError e) {
                    LinuxOperatingSystem.LOG.warn("Did not find udev library in operating system. Some features may not work.");
                }
            }
            else {
                LinuxOperatingSystem.LOG.info("Loading of udev not allowed by configuration. Some features may not work.");
            }
            try {
                LinuxLibc.INSTANCE.gettid();
                hasGettid = true;
            }
            catch (final UnsatisfiedLinkError e) {
                LinuxOperatingSystem.LOG.debug("Did not find gettid function in operating system. Using fallbacks.");
            }
            hasSyscallGettid = hasGettid;
            if (!hasGettid) {
                try {
                    hasSyscallGettid = (LinuxLibc.INSTANCE.syscall(LinuxLibc.SYS_GETTID, new Object[0]).intValue() > 0);
                }
                catch (final UnsatisfiedLinkError e) {
                    LinuxOperatingSystem.LOG.debug("Did not find working syscall gettid function in operating system. Using procfs");
                }
            }
        }
        catch (final NoClassDefFoundError e2) {
            LinuxOperatingSystem.LOG.error("Did not JNA classes. Investigate incompatible version or missing native dll.");
        }
        HAS_UDEV = hasUdev;
        HAS_GETTID = hasGettid;
        HAS_SYSCALL_GETTID = hasSyscallGettid;
        final Map<Integer, Long> auxv = Auxv.queryAuxv();
        final long hz = auxv.getOrDefault(17, 0L);
        if (hz > 0L) {
            USER_HZ = hz;
        }
        else {
            USER_HZ = ParseUtil.parseLongOrDefault(ExecutingCommand.getFirstAnswer("getconf CLK_TCK"), 100L);
        }
        final long pagesz = Auxv.queryAuxv().getOrDefault(6, 0L);
        if (pagesz > 0L) {
            PAGE_SIZE = pagesz;
        }
        else {
            PAGE_SIZE = ParseUtil.parseLongOrDefault(ExecutingCommand.getFirstAnswer("getconf PAGE_SIZE"), 4096L);
        }
        OS_NAME = ExecutingCommand.getFirstAnswer("uname -o");
        long tempBT = CpuStat.getBootTime();
        if (tempBT == 0L) {
            tempBT = System.currentTimeMillis() / 1000L - (long)UpTime.getSystemUptimeSeconds();
        }
        BOOTTIME = tempBT;
        PPID_INDEX = new int[] { 3 };
    }
}
