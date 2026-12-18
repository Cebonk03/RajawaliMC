// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model;

import java.io.Serializable;

public class PluginManagement extends PluginContainer implements Serializable, Cloneable
{
    @Override
    public PluginManagement clone() {
        try {
            final PluginManagement copy = (PluginManagement)super.clone();
            return copy;
        }
        catch (final Exception ex) {
            throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
        }
    }
}
