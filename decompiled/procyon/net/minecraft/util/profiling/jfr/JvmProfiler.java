// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.jfr;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import jdk.jfr.FlightRecorder;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.chunk.storage.RegionFileVersion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import java.net.SocketAddress;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.ConnectionProtocol;
import java.nio.file.Path;

public interface JvmProfiler
{
    public static final JvmProfiler INSTANCE = (Runtime.class.getModule().getLayer().findModule("jdk.jfr").isPresent() && FlightRecorder.isAvailable()) ? JfrProfiler.getInstance() : new NoOpProfiler();
    
    boolean start(final Environment p0);
    
    Path stop();
    
    boolean isRunning();
    
    boolean isAvailable();
    
    void onServerTick(final float p0);
    
    void onClientTick(final int p0);
    
    void onPacketReceived(final ConnectionProtocol p0, final PacketType<?> p1, final SocketAddress p2, final int p3);
    
    void onPacketSent(final ConnectionProtocol p0, final PacketType<?> p1, final SocketAddress p2, final int p3);
    
    void onRegionFileRead(final RegionStorageInfo p0, final ChunkPos p1, final RegionFileVersion p2, final int p3);
    
    void onRegionFileWrite(final RegionStorageInfo p0, final ChunkPos p1, final RegionFileVersion p2, final int p3);
    
    ProfiledDuration onWorldLoadedStarted();
    
    ProfiledDuration onChunkGenerate(final ChunkPos p0, final ResourceKey<Level> p1, final String p2);
    
    ProfiledDuration onStructureGenerate(final ChunkPos p0, final ResourceKey<Level> p1, final Holder<Structure> p2);
    
    public static class NoOpProfiler implements JvmProfiler
    {
        private static final Logger LOGGER;
        static final ProfiledDuration noOpCommit;
        
        @Override
        public boolean start(final Environment environment) {
            NoOpProfiler.LOGGER.warn("Attempted to start Flight Recorder, but it's not supported on this JVM");
            return false;
        }
        
        @Override
        public Path stop() {
            throw new IllegalStateException("Attempted to stop Flight Recorder, but it's not supported on this JVM");
        }
        
        @Override
        public boolean isRunning() {
            return false;
        }
        
        @Override
        public boolean isAvailable() {
            return false;
        }
        
        @Override
        public void onPacketReceived(final ConnectionProtocol protocol, final PacketType<?> packetType, final SocketAddress address, final int size) {
        }
        
        @Override
        public void onPacketSent(final ConnectionProtocol protocol, final PacketType<?> packetType, final SocketAddress address, final int size) {
        }
        
        @Override
        public void onRegionFileRead(final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        }
        
        @Override
        public void onRegionFileWrite(final RegionStorageInfo regionStorageInfo, final ChunkPos chunkPos, final RegionFileVersion version, final int bytes) {
        }
        
        @Override
        public void onServerTick(final float currentAverageTickTime) {
        }
        
        @Override
        public void onClientTick(final int fps) {
        }
        
        @Override
        public ProfiledDuration onWorldLoadedStarted() {
            return NoOpProfiler.noOpCommit;
        }
        
        @Override
        public ProfiledDuration onChunkGenerate(final ChunkPos chunkPos, final ResourceKey<Level> level, final String name) {
            return null;
        }
        
        @Override
        public ProfiledDuration onStructureGenerate(final ChunkPos chunkPos, final ResourceKey<Level> level, final Holder<Structure> structure) {
            return NoOpProfiler.noOpCommit;
        }
        
        static {
            LOGGER = LogUtils.getLogger();
            noOpCommit = (success -> {});
        }
    }
}
