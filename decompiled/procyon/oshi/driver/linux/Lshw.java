// 
// Decompiled by Procyon v0.6.0
// 

package oshi.driver.linux;

import oshi.util.UserGroupInfo;
import java.util.Iterator;
import oshi.util.ParseUtil;
import oshi.util.ExecutingCommand;
import oshi.annotation.concurrent.ThreadSafe;

@ThreadSafe
public final class Lshw
{
    private static final String MODEL;
    private static final String SERIAL;
    private static final String UUID;
    
    private Lshw() {
    }
    
    public static String queryModel() {
        return Lshw.MODEL;
    }
    
    public static String querySerialNumber() {
        return Lshw.SERIAL;
    }
    
    public static String queryUUID() {
        return Lshw.UUID;
    }
    
    public static long queryCpuCapacity() {
        final String capacityMarker = "capacity:";
        for (final String checkLine : ExecutingCommand.runNative("lshw -class processor")) {
            if (checkLine.contains(capacityMarker)) {
                return ParseUtil.parseHertz(checkLine.split(capacityMarker)[1].trim());
            }
        }
        return -1L;
    }
    
    static {
        String model = null;
        String serial = null;
        String uuid = null;
        if (UserGroupInfo.isElevated()) {
            final String modelMarker = "product:";
            final String serialMarker = "serial:";
            final String uuidMarker = "uuid:";
            for (final String checkLine : ExecutingCommand.runNative("lshw -C system")) {
                if (checkLine.contains(modelMarker)) {
                    model = checkLine.split(modelMarker)[1].trim();
                }
                else if (checkLine.contains(serialMarker)) {
                    serial = checkLine.split(serialMarker)[1].trim();
                }
                else {
                    if (!checkLine.contains(uuidMarker)) {
                        continue;
                    }
                    uuid = checkLine.split(uuidMarker)[1].trim();
                }
            }
        }
        MODEL = model;
        SERIAL = serial;
        UUID = uuid;
    }
}
