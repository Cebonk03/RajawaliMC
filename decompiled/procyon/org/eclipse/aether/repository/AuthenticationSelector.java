// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.repository;

public interface AuthenticationSelector
{
    Authentication getAuthentication(final RemoteRepository p0);
}
