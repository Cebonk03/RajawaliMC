// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.repository;

import java.util.Collection;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Arrays;
import java.util.Collections;
import java.util.regex.Matcher;
import java.util.List;
import java.util.regex.Pattern;

public final class RemoteRepository implements ArtifactRepository
{
    private static final Pattern URL_PATTERN;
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
    
    RemoteRepository(final Builder builder) {
        if (builder.prototype != null) {
            this.id = (((builder.delta & 0x1) != 0x0) ? builder.id : builder.prototype.id);
            this.type = (((builder.delta & 0x2) != 0x0) ? builder.type : builder.prototype.type);
            this.url = (((builder.delta & 0x4) != 0x0) ? builder.url : builder.prototype.url);
            this.releasePolicy = (((builder.delta & 0x8) != 0x0) ? builder.releasePolicy : builder.prototype.releasePolicy);
            this.snapshotPolicy = (((builder.delta & 0x10) != 0x0) ? builder.snapshotPolicy : builder.prototype.snapshotPolicy);
            this.proxy = (((builder.delta & 0x20) != 0x0) ? builder.proxy : builder.prototype.proxy);
            this.authentication = (((builder.delta & 0x40) != 0x0) ? builder.authentication : builder.prototype.authentication);
            this.repositoryManager = (((builder.delta & 0x100) != 0x0) ? builder.repositoryManager : builder.prototype.repositoryManager);
            this.blocked = (((builder.delta & 0x200) != 0x0) ? builder.blocked : builder.prototype.blocked);
            this.mirroredRepositories = (((builder.delta & 0x80) != 0x0) ? copy(builder.mirroredRepositories) : builder.prototype.mirroredRepositories);
        }
        else {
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
        final Matcher m = RemoteRepository.URL_PATTERN.matcher(this.url);
        if (m.matches()) {
            this.protocol = m.group(1);
            final String host = m.group(5);
            this.host = ((host != null) ? host : "");
        }
        else {
            this.protocol = "";
            this.host = "";
        }
    }
    
    private static List<RemoteRepository> copy(final List<RemoteRepository> repos) {
        if (repos == null || repos.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList((List<? extends RemoteRepository>)Arrays.asList((T[])repos.toArray((T[])new RemoteRepository[0])));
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
    
    public RepositoryPolicy getPolicy(final boolean snapshot) {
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
        final StringBuilder buffer = new StringBuilder(256);
        buffer.append(this.getId());
        buffer.append(" (").append(this.getUrl());
        buffer.append(", ").append(this.getContentType());
        final boolean r = this.getPolicy(false).isEnabled();
        final boolean s = this.getPolicy(true).isEnabled();
        if (r && s) {
            buffer.append(", releases+snapshots");
        }
        else if (r) {
            buffer.append(", releases");
        }
        else if (s) {
            buffer.append(", snapshots");
        }
        else {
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
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !this.getClass().equals(obj.getClass())) {
            return false;
        }
        final RemoteRepository that = (RemoteRepository)obj;
        return Objects.equals(this.url, that.url) && Objects.equals(this.type, that.type) && Objects.equals(this.id, that.id) && Objects.equals(this.releasePolicy, that.releasePolicy) && Objects.equals(this.snapshotPolicy, that.snapshotPolicy) && Objects.equals(this.proxy, that.proxy) && Objects.equals(this.authentication, that.authentication) && Objects.equals(this.mirroredRepositories, that.mirroredRepositories) && this.repositoryManager == that.repositoryManager;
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
        hash = hash * 31 + (this.repositoryManager ? 1 : 0);
        return hash;
    }
    
    private static int hash(final Object obj) {
        return (obj != null) ? obj.hashCode() : 0;
    }
    
    static {
        URL_PATTERN = Pattern.compile("([^:/]+(:[^:/]{2,}+(?=://))?):(//([^@/]*@)?([^/:]+))?.*");
    }
    
    public static final class Builder
    {
        private static final RepositoryPolicy DEFAULT_POLICY;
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
        RepositoryPolicy releasePolicy;
        RepositoryPolicy snapshotPolicy;
        Proxy proxy;
        Authentication authentication;
        List<RemoteRepository> mirroredRepositories;
        boolean repositoryManager;
        boolean blocked;
        
        public Builder(final String id, final String type, final String url) {
            this.releasePolicy = Builder.DEFAULT_POLICY;
            this.snapshotPolicy = Builder.DEFAULT_POLICY;
            this.id = ((id != null) ? id : "");
            this.type = ((type != null) ? type : "");
            this.url = ((url != null) ? url : "");
        }
        
        public Builder(final RemoteRepository prototype) {
            this.releasePolicy = Builder.DEFAULT_POLICY;
            this.snapshotPolicy = Builder.DEFAULT_POLICY;
            this.prototype = Objects.requireNonNull(prototype, "remote repository prototype cannot be null");
        }
        
        public RemoteRepository build() {
            if (this.prototype != null && this.delta == 0) {
                return this.prototype;
            }
            return new RemoteRepository(this);
        }
        
        private <T> void delta(final int flag, final T builder, final T prototype) {
            final boolean equal = Objects.equals(builder, prototype);
            if (equal) {
                this.delta &= ~flag;
            }
            else {
                this.delta |= flag;
            }
        }
        
        public Builder setId(final String id) {
            this.id = ((id != null) ? id : "");
            if (this.prototype != null) {
                this.delta(1, this.id, this.prototype.getId());
            }
            return this;
        }
        
        public Builder setContentType(final String type) {
            this.type = ((type != null) ? type : "");
            if (this.prototype != null) {
                this.delta(2, this.type, this.prototype.getContentType());
            }
            return this;
        }
        
        public Builder setUrl(final String url) {
            this.url = ((url != null) ? url : "");
            if (this.prototype != null) {
                this.delta(4, this.url, this.prototype.getUrl());
            }
            return this;
        }
        
        public Builder setPolicy(final RepositoryPolicy policy) {
            this.releasePolicy = ((policy != null) ? policy : Builder.DEFAULT_POLICY);
            this.snapshotPolicy = ((policy != null) ? policy : Builder.DEFAULT_POLICY);
            if (this.prototype != null) {
                this.delta(8, this.releasePolicy, this.prototype.getPolicy(false));
                this.delta(16, this.snapshotPolicy, this.prototype.getPolicy(true));
            }
            return this;
        }
        
        public Builder setReleasePolicy(final RepositoryPolicy releasePolicy) {
            this.releasePolicy = ((releasePolicy != null) ? releasePolicy : Builder.DEFAULT_POLICY);
            if (this.prototype != null) {
                this.delta(8, this.releasePolicy, this.prototype.getPolicy(false));
            }
            return this;
        }
        
        public Builder setSnapshotPolicy(final RepositoryPolicy snapshotPolicy) {
            this.snapshotPolicy = ((snapshotPolicy != null) ? snapshotPolicy : Builder.DEFAULT_POLICY);
            if (this.prototype != null) {
                this.delta(16, this.snapshotPolicy, this.prototype.getPolicy(true));
            }
            return this;
        }
        
        public Builder setProxy(final Proxy proxy) {
            this.proxy = proxy;
            if (this.prototype != null) {
                this.delta(32, this.proxy, this.prototype.getProxy());
            }
            return this;
        }
        
        public Builder setAuthentication(final Authentication authentication) {
            this.authentication = authentication;
            if (this.prototype != null) {
                this.delta(64, this.authentication, this.prototype.getAuthentication());
            }
            return this;
        }
        
        public Builder setMirroredRepositories(final List<RemoteRepository> mirroredRepositories) {
            if (this.mirroredRepositories == null) {
                this.mirroredRepositories = new ArrayList<RemoteRepository>();
            }
            else {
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
        
        public Builder addMirroredRepository(final RemoteRepository mirroredRepository) {
            if (mirroredRepository != null) {
                if (this.mirroredRepositories == null) {
                    this.mirroredRepositories = new ArrayList<RemoteRepository>();
                    if (this.prototype != null) {
                        this.mirroredRepositories.addAll(this.prototype.getMirroredRepositories());
                    }
                }
                this.mirroredRepositories.add(mirroredRepository);
                if (this.prototype != null) {
                    this.delta |= 0x80;
                }
            }
            return this;
        }
        
        public Builder setRepositoryManager(final boolean repositoryManager) {
            this.repositoryManager = repositoryManager;
            if (this.prototype != null) {
                this.delta(256, this.repositoryManager, this.prototype.isRepositoryManager());
            }
            return this;
        }
        
        public Builder setBlocked(final boolean blocked) {
            this.blocked = blocked;
            if (this.prototype != null) {
                this.delta(512, this.blocked, this.prototype.isBlocked());
            }
            return this;
        }
        
        static {
            DEFAULT_POLICY = new RepositoryPolicy();
        }
    }
}
