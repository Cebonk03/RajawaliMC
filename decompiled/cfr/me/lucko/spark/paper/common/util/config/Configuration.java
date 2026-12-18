/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper.common.util.config;

import java.util.List;
import me.lucko.spark.paper.common.util.config.CombinedConfiguration;

public interface Configuration {
    public static Configuration combining(Configuration ... configurations) {
        return new CombinedConfiguration(configurations);
    }

    public void load();

    public void save();

    public String getString(String var1, String var2);

    public boolean getBoolean(String var1, boolean var2);

    public int getInteger(String var1, int var2);

    public List<String> getStringList(String var1);

    public void setString(String var1, String var2);

    public void setBoolean(String var1, boolean var2);

    public void setInteger(String var1, int var2);

    public void setStringList(String var1, List<String> var2);

    public boolean contains(String var1);

    public void remove(String var1);
}

