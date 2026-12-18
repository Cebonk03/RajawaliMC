/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.jsonrpc;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import org.slf4j.Logger;

public class JsonRpcLogger {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PREFIX = "RPC Connection #{}: ";
    private static transient /* synthetic */ String ErHVSQXftQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public void log(ClientInfo client, String message, Object ... args) {
        if (args.length == 0) {
            LOGGER.info(PREFIX + message, (Object)client.connectionId());
        } else {
            ArrayList<Object> list = new ArrayList<Object>(Arrays.asList(args));
            list.addFirst(client.connectionId());
            LOGGER.info(PREFIX + message, list.toArray());
        }
    }
}

