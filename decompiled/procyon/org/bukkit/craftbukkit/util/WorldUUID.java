// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.UUID;
import java.io.File;
import org.slf4j.Logger;

public final class WorldUUID
{
    private static final Logger LOGGER;
    
    private WorldUUID() {
    }
    
    public static UUID getOrCreate(final File worldDir) {
        final File fileId = new File(worldDir, "uid.dat");
        if (fileId.exists()) {
            try (final DataInputStream inputStream = new DataInputStream(new FileInputStream(fileId))) {
                return new UUID(inputStream.readLong(), inputStream.readLong());
            }
            catch (final IOException ex) {
                WorldUUID.LOGGER.warn("Failed to read {}, generating new random UUID", fileId, ex);
            }
        }
        final UUID uuid = UUID.randomUUID();
        try (final DataOutputStream outputStream = new DataOutputStream(new FileOutputStream(fileId))) {
            outputStream.writeLong(uuid.getMostSignificantBits());
            outputStream.writeLong(uuid.getLeastSignificantBits());
        }
        catch (final IOException ex2) {
            WorldUUID.LOGGER.warn("Failed to write {}", fileId, ex2);
        }
        return uuid;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
