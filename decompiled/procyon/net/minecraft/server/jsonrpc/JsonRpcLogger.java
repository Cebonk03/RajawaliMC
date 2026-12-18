// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import org.slf4j.Logger;

public class JsonRpcLogger
{
    private static final Logger LOGGER;
    private static final String PREFIX = "RPC Connection #{}: ";
    
    public void log(final ClientInfo client, final String message, final Object... args) {
        if (args.length == 0) {
            JsonRpcLogger.LOGGER.info("RPC Connection #{}: " + message, (Object)client.connectionId());
        }
        else {
            final List<Object> list = new ArrayList<Object>(Arrays.asList(args));
            list.addFirst(client.connectionId());
            JsonRpcLogger.LOGGER.info("RPC Connection #{}: " + message, list.toArray());
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
