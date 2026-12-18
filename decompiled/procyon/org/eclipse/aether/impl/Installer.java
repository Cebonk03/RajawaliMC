// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.impl;

import org.eclipse.aether.installation.InstallationException;
import org.eclipse.aether.installation.InstallResult;
import org.eclipse.aether.installation.InstallRequest;
import org.eclipse.aether.RepositorySystemSession;

public interface Installer
{
    InstallResult install(final RepositorySystemSession p0, final InstallRequest p1) throws InstallationException;
}
