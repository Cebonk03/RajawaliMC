/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.channels.spi.AbstractInterruptibleChannel;
import org.jetbrains.annotations.NotNull;

public class FileUtil {
    private static transient /* synthetic */ String nfLquEbHov = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean copy(@NotNull File inFile, @NotNull File outFile) {
        if (!inFile.exists()) {
            return false;
        }
        FileChannel in = null;
        AbstractInterruptibleChannel out = null;
        try {
            in = new FileInputStream(inFile).getChannel();
            out = new FileOutputStream(outFile).getChannel();
            long size = in.size();
            for (long pos = 0L; pos < size; pos += in.transferTo(pos, 0xA00000L, (WritableByteChannel)((Object)out))) {
            }
        }
        catch (IOException ioe) {
            boolean bl = false;
            return bl;
        }
        finally {
            try {
                if (in != null) {
                    in.close();
                }
                if (out != null) {
                    out.close();
                }
            }
            catch (IOException ioe) {
                return false;
            }
        }
        return true;
    }
}

