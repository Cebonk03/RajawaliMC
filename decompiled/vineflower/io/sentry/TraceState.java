package io.sentry;

import io.sentry.protocol.SentryId;
import io.sentry.protocol.User;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public final class TraceState {
   @NotNull
   private SentryId traceId;
   @NotNull
   private String publicKey;
   @Nullable
   private String release;
   @Nullable
   private String environment;
   @Nullable
   private TraceState.TraceStateUser user;
   @Nullable
   private String transaction;

   TraceState(@NotNull SentryId traceId, @NotNull String publicKey) {
      this(traceId, publicKey, null, null, null, null);
   }

   TraceState(
      @NotNull SentryId traceId,
      @NotNull String publicKey,
      @Nullable String release,
      @Nullable String environment,
      @Nullable TraceState.TraceStateUser user,
      @Nullable String transaction
   ) {
      this.traceId = traceId;
      this.publicKey = publicKey;
      this.release = release;
      this.environment = environment;
      this.user = user;
      this.transaction = transaction;
   }

   TraceState(@NotNull ITransaction transaction, @Nullable User user, @NotNull SentryOptions sentryOptions) {
      this(
         transaction.getSpanContext().getTraceId(),
         new Dsn(sentryOptions.getDsn()).getPublicKey(),
         sentryOptions.getRelease(),
         sentryOptions.getEnvironment(),
         user != null ? new TraceState.TraceStateUser(user) : null,
         transaction.getName()
      );
   }

   @NotNull
   public SentryId getTraceId() {
      return this.traceId;
   }

   @NotNull
   public String getPublicKey() {
      return this.publicKey;
   }

   @Nullable
   public String getRelease() {
      return this.release;
   }

   @Nullable
   public String getEnvironment() {
      return this.environment;
   }

   @Nullable
   public TraceState.TraceStateUser getUser() {
      return this.user;
   }

   @Nullable
   public String getTransaction() {
      return this.transaction;
   }

   static final class TraceStateUser {
      @Nullable
      private String id;
      @Nullable
      private String segment;

      TraceStateUser(@Nullable String id, @Nullable String segment) {
         this.id = id;
         this.segment = segment;
      }

      public TraceStateUser(@Nullable User protocolUser) {
         if (protocolUser != null) {
            this.id = protocolUser.getId();
            this.segment = getSegment(protocolUser);
         }
      }

      @Nullable
      private static String getSegment(@NotNull User user) {
         Map<String, String> others = user.getOthers();
         return others != null ? others.get("segment") : null;
      }

      @Nullable
      public String getId() {
         return this.id;
      }

      @Nullable
      public String getSegment() {
         return this.segment;
      }
   }
}
