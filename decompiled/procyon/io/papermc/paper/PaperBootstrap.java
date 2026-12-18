// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper;

import org.slf4j.LoggerFactory;
import java.util.List;
import net.minecraft.server.Main;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.SharedConstants;
import joptsimple.OptionSet;
import org.slf4j.Logger;

public final class PaperBootstrap
{
    private static final Logger LOGGER;
    
    private PaperBootstrap() {
    }
    
    public static void boot(final OptionSet options) {
        SharedConstants.tryDetectVersion();
        final List<String> startupVersionMessages = getStartupVersionMessages();
        final Logger logger = PaperBootstrap.LOGGER;
        Objects.requireNonNull(logger);
        startupVersionMessages.forEach(logger::info);
        Main.main(options);
    }
    
    private static List<String> getStartupVersionMessages() {
        final String javaSpecVersion = System.getProperty("java.specification.version");
        final String javaVmName = System.getProperty("java.vm.name");
        final String javaVmVersion = System.getProperty("java.vm.version");
        final String javaVendor = System.getProperty("java.vendor");
        final String javaVendorVersion = System.getProperty("java.vendor.version");
        final String osName = System.getProperty("os.name");
        final String osVersion = System.getProperty("os.version");
        final String osArch = System.getProperty("os.arch");
        final ServerBuildInfo bi = ServerBuildInfo.buildInfo();
        return List.of(String.format("Running Java %s (%s %s; %s %s) on %s %s (%s)", javaSpecVersion, javaVmName, javaVmVersion, javaVendor, javaVendorVersion, osName, osVersion, osArch), String.format("Loading %s %s for Minecraft %s", bi.brandName(), bi.asString(ServerBuildInfo.StringRepresentation.VERSION_FULL), bi.minecraftVersionId()));
    }
    
    static {
        LOGGER = LoggerFactory.getLogger("bootstrap");
    }
}
