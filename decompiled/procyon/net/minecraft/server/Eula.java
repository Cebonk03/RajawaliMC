// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import net.minecraft.util.CommonLinks;
import java.io.InputStream;
import java.util.Properties;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import net.minecraft.SharedConstants;
import java.nio.file.Path;
import org.slf4j.Logger;

public class Eula
{
    private static final Logger LOGGER;
    private final Path file;
    private final boolean agreed;
    
    public Eula(final Path file) {
        this.file = file;
        this.agreed = (SharedConstants.IS_RUNNING_IN_IDE || this.readFile());
    }
    
    private boolean readFile() {
        try {
            boolean var3;
            try (final InputStream inputStream = Files.newInputStream(this.file, new OpenOption[0])) {
                final Properties map = new Properties();
                map.load(inputStream);
                var3 = Boolean.parseBoolean(map.getProperty("eula", "false"));
            }
            return var3;
        }
        catch (final Exception var4) {
            Eula.LOGGER.warn("Failed to load {}", this.file);
            this.saveDefaults();
            return false;
        }
    }
    
    public boolean hasAgreedToEULA() {
        return this.agreed;
    }
    
    private void saveDefaults() {
        if (!SharedConstants.IS_RUNNING_IN_IDE) {
            try {
                final OutputStream outputStream = Files.newOutputStream(this.file, new OpenOption[0]);
                try {
                    final Properties map = new Properties();
                    map.setProperty("eula", "false");
                    map.store(outputStream, "By changing the setting below to TRUE you are indicating your agreement to our EULA (" + String.valueOf(CommonLinks.EULA) + ").");
                    if (outputStream != null) {
                        outputStream.close();
                    }
                }
                catch (final Throwable t) {
                    if (outputStream != null) {
                        try {
                            outputStream.close();
                        }
                        catch (final Throwable exception) {
                            t.addSuppressed(exception);
                        }
                    }
                    throw t;
                }
            }
            catch (final Exception var6) {
                Eula.LOGGER.warn("Failed to save {}", this.file, var6);
            }
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
