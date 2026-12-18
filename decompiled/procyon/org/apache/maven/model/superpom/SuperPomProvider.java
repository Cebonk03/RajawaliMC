// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.superpom;

import org.apache.maven.model.Model;

public interface SuperPomProvider
{
    Model getSuperModel(final String p0);
}
