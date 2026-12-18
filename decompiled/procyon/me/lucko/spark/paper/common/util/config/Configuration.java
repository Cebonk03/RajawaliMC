// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.util.config;

import java.util.List;

public interface Configuration
{
    default Configuration combining(final Configuration... configurations) {
        return new CombinedConfiguration(configurations);
    }
    
    void load();
    
    void save();
    
    String getString(final String p0, final String p1);
    
    boolean getBoolean(final String p0, final boolean p1);
    
    int getInteger(final String p0, final int p1);
    
    List<String> getStringList(final String p0);
    
    void setString(final String p0, final String p1);
    
    void setBoolean(final String p0, final boolean p1);
    
    void setInteger(final String p0, final int p1);
    
    void setStringList(final String p0, final List<String> p1);
    
    boolean contains(final String p0);
    
    void remove(final String p0);
}
