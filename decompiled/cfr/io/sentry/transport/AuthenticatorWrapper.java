/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.transport;

import java.net.Authenticator;
import org.jetbrains.annotations.NotNull;

final class AuthenticatorWrapper {
    private static final AuthenticatorWrapper instance = new AuthenticatorWrapper();
    private static transient /* synthetic */ String PHVDwmzpiP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static AuthenticatorWrapper getInstance() {
        return instance;
    }

    private AuthenticatorWrapper() {
    }

    public void setDefault(@NotNull Authenticator authenticator) {
        Authenticator.setDefault(authenticator);
    }
}

