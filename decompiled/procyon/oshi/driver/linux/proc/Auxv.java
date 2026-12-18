// 
// Decompiled by Procyon v0.6.0
// 

package oshi.driver.linux.proc;

import java.nio.ByteBuffer;
import java.util.HashMap;
import oshi.util.FileUtil;
import oshi.util.platform.linux.ProcPath;
import java.util.Map;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public final class Auxv
{
    public static final int AT_PAGESZ = 6;
    public static final int AT_HWCAP = 16;
    public static final int AT_CLKTCK = 17;
    
    private Auxv() {
    }
    
    public static Map<Integer, Long> queryAuxv() {
        final ByteBuffer buff = FileUtil.readAllBytesAsBuffer(ProcPath.AUXV);
        final Map<Integer, Long> auxvMap = new HashMap<Integer, Long>();
        int key;
        do {
            key = FileUtil.readNativeLongFromBuffer(buff).intValue();
            if (key > 0) {
                auxvMap.put(key, FileUtil.readNativeLongFromBuffer(buff).longValue());
            }
        } while (key > 0);
        return auxvMap;
    }
}
