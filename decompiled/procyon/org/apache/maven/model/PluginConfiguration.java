// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class PluginConfiguration extends PluginContainer implements Serializable, Cloneable
{
    private PluginManagement pluginManagement;
    
    @Override
    public PluginConfiguration clone() {
        try {
            final PluginConfiguration copy = (PluginConfiguration)super.clone();
            if (this.pluginManagement != null) {
                copy.pluginManagement = this.pluginManagement.clone();
            }
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
    
    public PluginManagement getPluginManagement() {
        return this.pluginManagement;
    }
    
    public void setPluginManagement(final PluginManagement pluginManagement) {
        this.pluginManagement = pluginManagement;
    }
    
    @Override
    public String toString() {
        return "PluginConfiguration {" + super.toString() + "}";
    }
}
