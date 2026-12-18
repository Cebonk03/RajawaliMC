// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.monitor;

import java.util.Collections;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;

public enum LinuxProc
{
    CPUINFO("/proc/cpuinfo"), 
    MEMINFO("/proc/meminfo"), 
    NET_DEV("/proc/net/dev"), 
    OSINFO("/etc/os-release");
    
    private final Path path;
    
    private LinuxProc(final String path) {
        this.path = resolvePath(path);
    }
    
    private static Path resolvePath(final String path) {
        try {
            final Path p = Paths.get(path, new String[0]);
            if (Files.isReadable(p)) {
                return p;
            }
        }
        catch (final Exception ex) {}
        return null;
    }
    
    public List<String> read() {
        if (this.path != null) {
            try {
                return Files.readAllLines(this.path, StandardCharsets.UTF_8);
            }
            catch (final IOException ex) {}
        }
        return Collections.emptyList();
    }
}
