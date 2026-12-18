// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Map;
import java.net.URI;
import java.util.HashMap;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;

final class RequestDetailsResolver
{
    private static final String USER_AGENT = "User-Agent";
    private static final String SENTRY_AUTH = "X-Sentry-Auth";
    @NotNull
    private final SentryOptions options;
    
    public RequestDetailsResolver(@NotNull final SentryOptions options) {
        this.options = Objects.requireNonNull(options, "options is required");
    }
    
    @NotNull
    RequestDetails resolve() {
        final Dsn dsn = new Dsn(this.options.getDsn());
        final URI sentryUri = dsn.getSentryUri();
        final String envelopeUrl = sentryUri.resolve(sentryUri.getPath() + "/envelope/").toString();
        final String publicKey = dsn.getPublicKey();
        final String secretKey = dsn.getSecretKey();
        final String authHeader = "Sentry sentry_version=7,sentry_client=" + this.options.getSentryClientName() + ",sentry_key=" + publicKey + ((secretKey != null && secretKey.length() > 0) ? (",sentry_secret=" + secretKey) : "");
        final String userAgent = this.options.getSentryClientName();
        final Map<String, String> headers = new HashMap<String, String>();
        headers.put("User-Agent", userAgent);
        headers.put("X-Sentry-Auth", authHeader);
        return new RequestDetails(envelopeUrl, headers);
    }
}
