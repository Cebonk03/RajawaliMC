package io.sentry;

import io.sentry.util.Objects;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

final class RequestDetailsResolver {
   private static final String USER_AGENT = "User-Agent";
   private static final String SENTRY_AUTH = "X-Sentry-Auth";
   @NotNull
   private final SentryOptions options;

   public RequestDetailsResolver(@NotNull SentryOptions options) {
      this.options = Objects.requireNonNull(options, "options is required");
   }

   @NotNull
   RequestDetails resolve() {
      Dsn dsn = new Dsn(this.options.getDsn());
      URI sentryUri = dsn.getSentryUri();
      String envelopeUrl = sentryUri.resolve(sentryUri.getPath() + "/envelope/").toString();
      String publicKey = dsn.getPublicKey();
      String secretKey = dsn.getSecretKey();
      String authHeader = "Sentry sentry_version=7,sentry_client="
         + this.options.getSentryClientName()
         + ",sentry_key="
         + publicKey
         + (secretKey != null && secretKey.length() > 0 ? ",sentry_secret=" + secretKey : "");
      String userAgent = this.options.getSentryClientName();
      Map<String, String> headers = new HashMap<>();
      headers.put("User-Agent", userAgent);
      headers.put("X-Sentry-Auth", authHeader);
      return new RequestDetails(envelopeUrl, headers);
   }
}
