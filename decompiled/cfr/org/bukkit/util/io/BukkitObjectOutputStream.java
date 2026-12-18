/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.util.io;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.io.Serializable;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.util.io.Wrapper;

@Deprecated(since="1.21")
public class BukkitObjectOutputStream
extends ObjectOutputStream {
    private static transient /* synthetic */ String YUBgekJtkK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    protected BukkitObjectOutputStream() throws IOException, SecurityException {
        super.enableReplaceObject(true);
    }

    public BukkitObjectOutputStream(OutputStream out) throws IOException {
        super(out);
        super.enableReplaceObject(true);
    }

    @Override
    protected Object replaceObject(Object obj) throws IOException {
        if (!(obj instanceof Serializable) && obj instanceof ConfigurationSerializable) {
            obj = Wrapper.newWrapper((ConfigurationSerializable)((Object)obj));
        }
        return super.replaceObject(obj);
    }
}

