// 
// Decompiled by Procyon v0.6.0
// 

package oshi.software.os;

import java.util.Collections;
import oshi.driver.unix.Xwininfo;
import oshi.driver.unix.Who;
import java.util.ArrayList;
import oshi.util.UserGroupInfo;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.Objects;
import java.util.function.Function;
import java.util.Collection;
import java.util.Comparator;
import java.util.function.Predicate;
import java.util.List;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public interface OperatingSystem
{
    String getFamily();
    
    String getManufacturer();
    
    OperatingSystem.OSVersionInfo getVersionInfo();
    
    FileSystem getFileSystem();
    
    InternetProtocolStats getInternetProtocolStats();
    
    default List<OSProcess> getProcesses() {
        return this.getProcesses(null, null, 0);
    }
    
    List<OSProcess> getProcesses(final Predicate<OSProcess> p0, final Comparator<OSProcess> p1, final int p2);
    
    default List<OSProcess> getProcesses(final Collection<Integer> pids) {
        return pids.stream().map((Function<? super Integer, ?>)this::getProcess).filter(Objects::nonNull).filter(OperatingSystem.ProcessFiltering.VALID_PROCESS).collect((Collector<? super Object, ?, List<OSProcess>>)Collectors.toList());
    }
    
    OSProcess getProcess(final int p0);
    
    List<OSProcess> getChildProcesses(final int p0, final Predicate<OSProcess> p1, final Comparator<OSProcess> p2, final int p3);
    
    List<OSProcess> getDescendantProcesses(final int p0, final Predicate<OSProcess> p1, final Comparator<OSProcess> p2, final int p3);
    
    int getProcessId();
    
    default OSProcess getCurrentProcess() {
        return this.getProcess(this.getProcessId());
    }
    
    int getProcessCount();
    
    int getThreadId();
    
    OSThread getCurrentThread();
    
    int getThreadCount();
    
    int getBitness();
    
    long getSystemUptime();
    
    long getSystemBootTime();
    
    default boolean isElevated() {
        return UserGroupInfo.isElevated();
    }
    
    NetworkParams getNetworkParams();
    
    default List<OSService> getServices() {
        return new ArrayList<OSService>();
    }
    
    default List<OSSession> getSessions() {
        return Who.queryWho();
    }
    
    default List<OSDesktopWindow> getDesktopWindows(final boolean visibleOnly) {
        return Xwininfo.queryXWindows(visibleOnly);
    }
    
    default List<ApplicationInfo> getInstalledApplications() {
        return Collections.emptyList();
    }
}
