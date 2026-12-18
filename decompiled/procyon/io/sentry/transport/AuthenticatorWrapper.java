// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import org.jetbrains.annotations.NotNull;
import java.net.Authenticator;

final class AuthenticatorWrapper
{
    private static final AuthenticatorWrapper instance;
    
    public static AuthenticatorWrapper getInstance() {
        return AuthenticatorWrapper.instance;
    }
    
    private AuthenticatorWrapper() {
    }
    
    public void setDefault(@NotNull final Authenticator authenticator) {
        Authenticator.setDefault(authenticator);
    }
    
    static {
        instance = new AuthenticatorWrapper();
    }
}
