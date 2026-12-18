/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.SharedConstants;
import net.minecraft.util.CommonLinks;
import org.slf4j.Logger;

public class Eula {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path file;
    private final boolean agreed;
    private static transient /* synthetic */ String tgYmITEzjU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public Eula(Path file) {
        this.file = file;
        this.agreed = SharedConstants.IS_RUNNING_IN_IDE || this.readFile();
    }

    private boolean readFile() {
        try {
            boolean var3;
            try (InputStream inputStream = Files.newInputStream(this.file, new OpenOption[0]);){
                Properties map = new Properties();
                map.load(inputStream);
                var3 = Boolean.parseBoolean(map.getProperty("eula", "false"));
            }
            return var3;
        }
        catch (Exception var6) {
            LOGGER.warn("Failed to load {}", (Object)this.file);
            this.saveDefaults();
            return false;
        }
    }

    public boolean hasAgreedToEULA() {
        return this.agreed;
    }

    private void saveDefaults() {
        if (!SharedConstants.IS_RUNNING_IN_IDE) {
            try (OutputStream outputStream = Files.newOutputStream(this.file, new OpenOption[0]);){
                Properties map = new Properties();
                map.setProperty("eula", "false");
                map.store(outputStream, "By changing the setting below to TRUE you are indicating your agreement to our EULA (" + String.valueOf(CommonLinks.EULA) + ").");
            }
            catch (Exception var6) {
                LOGGER.warn("Failed to save {}", (Object)this.file, (Object)var6);
            }
        }
    }
}

