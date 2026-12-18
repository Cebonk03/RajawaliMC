package org.eclipse.aether.repository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RemoteRepository implements ArtifactRepository {
   private static final Pattern URL_PATTERN = Pattern.compile("([^:/]+(:[^:/]{2,}+(?=://))?):(//([^@/]*@)?([^/:]+))?.*");
   private final String id;
   private final String type;
   private final String url;
   private final String host;
   private final String protocol;
   private final RepositoryPolicy releasePolicy;
   private final RepositoryPolicy snapshotPolicy;
   private final Proxy proxy;
   private final Authentication authentication;
   private final List<RemoteRepository> mirroredRepositories;
   private final boolean repositoryManager;
   private final boolean blocked;

   RemoteRepository(RemoteRepository.Builder builder) {
      if (builder.prototype != null) {
         this.id = (builder.delta & 1) != 0 ? builder.id : builder.prototype.id;
         this.type = (builder.delta & 2) != 0 ? builder.type : builder.prototype.type;
         this.url = (builder.delta & 4) != 0 ? builder.url : builder.prototype.url;
         this.releasePolicy = (builder.delta & 8) != 0 ? builder.releasePolicy : builder.prototype.releasePolicy;
         this.snapshotPolicy = (builder.delta & 16) != 0 ? builder.snapshotPolicy : builder.prototype.snapshotPolicy;
         this.proxy = (builder.delta & 32) != 0 ? builder.proxy : builder.prototype.proxy;
         this.authentication = (builder.delta & 64) != 0 ? builder.authentication : builder.prototype.authentication;
         this.repositoryManager = (builder.delta & 256) != 0 ? builder.repositoryManager : builder.prototype.repositoryManager;
         this.blocked = (builder.delta & 512) != 0 ? builder.blocked : builder.prototype.blocked;
         this.mirroredRepositories = (builder.delta & 128) != 0 ? copy(builder.mirroredRepositories) : builder.prototype.mirroredRepositories;
      } else {
         this.id = builder.id;
         this.type = builder.type;
         this.url = builder.url;
         this.releasePolicy = builder.releasePolicy;
         this.snapshotPolicy = builder.snapshotPolicy;
         this.proxy = builder.proxy;
         this.authentication = builder.authentication;
         this.repositoryManager = builder.repositoryManager;
         this.blocked = builder.blocked;
         this.mirroredRepositories = copy(builder.mirroredRepositories);
      }

      Matcher m = URL_PATTERN.matcher(this.url);
      if (m.matches()) {
         this.protocol = m.group(1);
         String host = m.group(5);
         this.host = host != null ? host : "";
      } else {
         this.protocol = "";
         this.host = "";
      }
   }

   private static List<RemoteRepository> copy(List<RemoteRepository> repos) {
      return repos != null && !repos.isEmpty() ? Collections.unmodifiableList(Arrays.asList(repos.toArray(new RemoteRepository[0]))) : Collections.emptyList();
   }

   @Override
   public String getId() {
      return this.id;
   }

   @Override
   public String getContentType() {
      return this.type;
   }

   public String getUrl() {
      return this.url;
   }

   public String getProtocol() {
      return this.protocol;
   }

   public String getHost() {
      return this.host;
   }

   public RepositoryPolicy getPolicy(boolean snapshot) {
      return snapshot ? this.snapshotPolicy : this.releasePolicy;
   }

   public Proxy getProxy() {
      return this.proxy;
   }

   public Authentication getAuthentication() {
      return this.authentication;
   }

   public List<RemoteRepository> getMirroredRepositories() {
      return this.mirroredRepositories;
   }

   public boolean isRepositoryManager() {
      return this.repositoryManager;
   }

   public boolean isBlocked() {
      return this.blocked;
   }

   @Override
   public String toString() {
      StringBuilder buffer = new StringBuilder(256);
      buffer.append(this.getId());
      buffer.append(" (").append(this.getUrl());
      buffer.append(", ").append(this.getContentType());
      boolean r = this.getPolicy(false).isEnabled();
      boolean s = this.getPolicy(true).isEnabled();
      if (r && s) {
         buffer.append(", releases+snapshots");
      } else if (r) {
         buffer.append(", releases");
      } else if (s) {
         buffer.append(", snapshots");
      } else {
         buffer.append(", disabled");
      }

      if (this.isRepositoryManager()) {
         buffer.append(", managed");
      }

      if (this.isBlocked()) {
         buffer.append(", blocked");
      }

      buffer.append(")");
      return buffer.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass().equals(obj.getClass())) {
         RemoteRepository that = (RemoteRepository)obj;
         return Objects.equals(this.url, that.url)
            && Objects.equals(this.type, that.type)
            && Objects.equals(this.id, that.id)
            && Objects.equals(this.releasePolicy, that.releasePolicy)
            && Objects.equals(this.snapshotPolicy, that.snapshotPolicy)
            && Objects.equals(this.proxy, that.proxy)
            && Objects.equals(this.authentication, that.authentication)
            && Objects.equals(this.mirroredRepositories, that.mirroredRepositories)
            && this.repositoryManager == that.repositoryManager;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int hash = 17;
      hash = hash * 31 + hash(this.url);
      hash = hash * 31 + hash(this.type);
      hash = hash * 31 + hash(this.id);
      hash = hash * 31 + hash(this.releasePolicy);
      hash = hash * 31 + hash(this.snapshotPolicy);
      hash = hash * 31 + hash(this.proxy);
      hash = hash * 31 + hash(this.authentication);
      hash = hash * 31 + hash(this.mirroredRepositories);
      return hash * 31 + (this.repositoryManager ? 1 : 0);
   }

   private static int hash(Object obj) {
      return obj != null ? obj.hashCode() : 0;
   }

   public static final class Builder {
      private static final RepositoryPolicy DEFAULT_POLICY = new RepositoryPolicy();
      static final int ID = 1;
      static final int TYPE = 2;
      static final int URL = 4;
      static final int RELEASES = 8;
      static final int SNAPSHOTS = 16;
      static final int PROXY = 32;
      static final int AUTH = 64;
      static final int MIRRORED = 128;
      static final int REPOMAN = 256;
      static final int BLOCKED = 512;
      int delta;
      RemoteRepository prototype;
      String id;
      String type;
      String url;
      RepositoryPolicy releasePolicy = DEFAULT_POLICY;
      RepositoryPolicy snapshotPolicy = DEFAULT_POLICY;
      Proxy proxy;
      Authentication authentication;
      List<RemoteRepository> mirroredRepositories;
      boolean repositoryManager;
      boolean blocked;

      public Builder(String id, String type, String url) {
         this.id = id != null ? id : "";
         this.type = type != null ? type : "";
         this.url = url != null ? url : "";
      }

      public Builder(RemoteRepository prototype) {
         this.prototype = Objects.requireNonNull(prototype, "remote repository prototype cannot be null");
      }

      public RemoteRepository build() {
         return this.prototype != null && this.delta == 0 ? this.prototype : new RemoteRepository(this);
      }

      private <T> void delta(int flag, T builder, T prototype) {
         boolean equal = Objects.equals(builder, prototype);
         if (equal) {
            this.delta &= ~flag;
         } else {
            this.delta |= flag;
         }
      }

      public RemoteRepository.Builder setId(String id) {
         this.id = id != null ? id : "";
         if (this.prototype != null) {
            this.delta(1, this.id, this.prototype.getId());
         }

         return this;
      }

      public RemoteRepository.Builder setContentType(String type) {
         this.type = type != null ? type : "";
         if (this.prototype != null) {
            this.delta(2, this.type, this.prototype.getContentType());
         }

         return this;
      }

      public RemoteRepository.Builder setUrl(String url) {
         this.url = url != null ? url : "";
         if (this.prototype != null) {
            this.delta(4, this.url, this.prototype.getUrl());
         }

         return this;
      }

      public RemoteRepository.Builder setPolicy(RepositoryPolicy policy) {
         this.releasePolicy = policy != null ? policy : DEFAULT_POLICY;
         this.snapshotPolicy = policy != null ? policy : DEFAULT_POLICY;
         if (this.prototype != null) {
            this.delta(8, this.releasePolicy, this.prototype.getPolicy(false));
            this.delta(16, this.snapshotPolicy, this.prototype.getPolicy(true));
         }

         return this;
      }

      public RemoteRepository.Builder setReleasePolicy(RepositoryPolicy releasePolicy) {
         this.releasePolicy = releasePolicy != null ? releasePolicy : DEFAULT_POLICY;
         if (this.prototype != null) {
            this.delta(8, this.releasePolicy, this.prototype.getPolicy(false));
         }

         return this;
      }

      public RemoteRepository.Builder setSnapshotPolicy(RepositoryPolicy snapshotPolicy) {
         this.snapshotPolicy = snapshotPolicy != null ? snapshotPolicy : DEFAULT_POLICY;
         if (this.prototype != null) {
            this.delta(16, this.snapshotPolicy, this.prototype.getPolicy(true));
         }

         return this;
      }

      public RemoteRepository.Builder setProxy(Proxy proxy) {
         this.proxy = proxy;
         if (this.prototype != null) {
            this.delta(32, this.proxy, this.prototype.getProxy());
         }

         return this;
      }

      public RemoteRepository.Builder setAuthentication(Authentication authentication) {
         this.authentication = authentication;
         if (this.prototype != null) {
            this.delta(64, this.authentication, this.prototype.getAuthentication());
         }

         return this;
      }

      public RemoteRepository.Builder setMirroredRepositories(List<RemoteRepository> mirroredRepositories) {
         if (this.mirroredRepositories == null) {
            this.mirroredRepositories = new ArrayList<>();
         } else {
            this.mirroredRepositories.clear();
         }

         if (mirroredRepositories != null) {
            this.mirroredRepositories.addAll(mirroredRepositories);
         }

         if (this.prototype != null) {
            this.delta(128, this.mirroredRepositories, this.prototype.getMirroredRepositories());
         }

         return this;
      }

      public RemoteRepository.Builder addMirroredRepository(RemoteRepository mirroredRepository) {
         if (mirroredRepository != null) {
            if (this.mirroredRepositories == null) {
               this.mirroredRepositories = new ArrayList<>();
               if (this.prototype != null) {
                  this.mirroredRepositories.addAll(this.prototype.getMirroredRepositories());
               }
            }

            this.mirroredRepositories.add(mirroredRepository);
            if (this.prototype != null) {
               this.delta |= 128;
            }
         }

         return this;
      }

      public RemoteRepository.Builder setRepositoryManager(boolean repositoryManager) {
         this.repositoryManager = repositoryManager;
         if (this.prototype != null) {
            this.delta(256, this.repositoryManager, this.prototype.isRepositoryManager());
         }

         return this;
      }

      public RemoteRepository.Builder setBlocked(boolean blocked) {
         this.blocked = blocked;
         if (this.prototype != null) {
            this.delta(512, this.blocked, this.prototype.isBlocked());
         }

         return this;
      }
   }
}
