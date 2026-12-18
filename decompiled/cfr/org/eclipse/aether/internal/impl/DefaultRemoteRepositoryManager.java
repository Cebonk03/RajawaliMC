/*
 * Decompiled with CFR 0.152.
 */
package org.eclipse.aether.internal.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.RepositoryCache;
import org.eclipse.aether.RepositorySystemSession;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import org.eclipse.aether.impl.UpdatePolicyAnalyzer;
import org.eclipse.aether.repository.Authentication;
import org.eclipse.aether.repository.AuthenticationSelector;
import org.eclipse.aether.repository.MirrorSelector;
import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.ProxySelector;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.repository.RepositoryPolicy;
import org.eclipse.aether.spi.connector.checksum.ChecksumPolicyProvider;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Named
public class DefaultRemoteRepositoryManager
implements RemoteRepositoryManager,
Service {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultRemoteRepositoryManager.class);
    private UpdatePolicyAnalyzer updatePolicyAnalyzer;
    private ChecksumPolicyProvider checksumPolicyProvider;
    private static transient /* synthetic */ String xUbByIPLby = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public DefaultRemoteRepositoryManager() {
    }

    @Inject
    public DefaultRemoteRepositoryManager(UpdatePolicyAnalyzer updatePolicyAnalyzer, ChecksumPolicyProvider checksumPolicyProvider) {
        this.setUpdatePolicyAnalyzer(updatePolicyAnalyzer);
        this.setChecksumPolicyProvider(checksumPolicyProvider);
    }

    @Override
    public void initService(ServiceLocator locator) {
        this.setUpdatePolicyAnalyzer(locator.getService(UpdatePolicyAnalyzer.class));
        this.setChecksumPolicyProvider(locator.getService(ChecksumPolicyProvider.class));
    }

    public DefaultRemoteRepositoryManager setUpdatePolicyAnalyzer(UpdatePolicyAnalyzer updatePolicyAnalyzer) {
        this.updatePolicyAnalyzer = Objects.requireNonNull(updatePolicyAnalyzer, "update policy analyzer cannot be null");
        return this;
    }

    public DefaultRemoteRepositoryManager setChecksumPolicyProvider(ChecksumPolicyProvider checksumPolicyProvider) {
        this.checksumPolicyProvider = Objects.requireNonNull(checksumPolicyProvider, "checksum policy provider cannot be null");
        return this;
    }

    @Override
    public List<RemoteRepository> aggregateRepositories(RepositorySystemSession session, List<RemoteRepository> dominantRepositories, List<RemoteRepository> recessiveRepositories, boolean recessiveIsRaw) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(dominantRepositories, "dominantRepositories cannot be null");
        Objects.requireNonNull(recessiveRepositories, "recessiveRepositories cannot be null");
        if (recessiveRepositories.isEmpty()) {
            return dominantRepositories;
        }
        MirrorSelector mirrorSelector = session.getMirrorSelector();
        AuthenticationSelector authSelector = session.getAuthenticationSelector();
        ProxySelector proxySelector = session.getProxySelector();
        ArrayList<RemoteRepository> result = new ArrayList<RemoteRepository>(dominantRepositories);
        Iterator<RemoteRepository> iterator = recessiveRepositories.iterator();
        block0: while (iterator.hasNext()) {
            RemoteRepository mirrorRepository;
            RemoteRepository recessiveRepository;
            RemoteRepository repository = recessiveRepository = iterator.next();
            if (recessiveIsRaw && (mirrorRepository = mirrorSelector.getMirror(recessiveRepository)) != null) {
                this.logMirror(session, recessiveRepository, mirrorRepository);
                repository = mirrorRepository;
            }
            String key = this.getKey(repository);
            ListIterator<RemoteRepository> it = result.listIterator();
            while (it.hasNext()) {
                RemoteRepository mergedRepository;
                RemoteRepository dominantRepository = (RemoteRepository)it.next();
                if (!key.equals(this.getKey(dominantRepository))) continue;
                if (dominantRepository.getMirroredRepositories().isEmpty() || repository.getMirroredRepositories().isEmpty() || (mergedRepository = this.mergeMirrors(session, dominantRepository, repository)) == dominantRepository) continue block0;
                it.set(mergedRepository);
                continue block0;
            }
            if (recessiveIsRaw) {
                Proxy proxy;
                RemoteRepository.Builder builder = null;
                Authentication auth = authSelector.getAuthentication(repository);
                if (auth != null) {
                    builder = new RemoteRepository.Builder(repository);
                    builder.setAuthentication(auth);
                }
                if ((proxy = proxySelector.getProxy(repository)) != null) {
                    if (builder == null) {
                        builder = new RemoteRepository.Builder(repository);
                    }
                    builder.setProxy(proxy);
                }
                if (builder != null) {
                    repository = builder.build();
                }
            }
            result.add(repository);
        }
        return result;
    }

    private void logMirror(RepositorySystemSession session, RemoteRepository original, RemoteRepository mirror) {
        if (!LOGGER.isDebugEnabled()) {
            return;
        }
        RepositoryCache cache = session.getCache();
        if (cache != null) {
            LoggedMirror key = new LoggedMirror(original, mirror);
            if (cache.get(session, key) != null) {
                return;
            }
            cache.put(session, key, Boolean.TRUE);
        }
        LOGGER.debug("Using mirror {} ({}) for {} ({}).", mirror.getId(), mirror.getUrl(), original.getId(), original.getUrl());
    }

    private String getKey(RemoteRepository repository) {
        return repository.getId();
    }

    private RemoteRepository mergeMirrors(RepositorySystemSession session, RemoteRepository dominant, RemoteRepository recessive) {
        RemoteRepository.Builder merged = null;
        RepositoryPolicy releases = null;
        RepositoryPolicy snapshots = null;
        block0: for (RemoteRepository rec : recessive.getMirroredRepositories()) {
            String recKey = this.getKey(rec);
            for (RemoteRepository dom : dominant.getMirroredRepositories()) {
                if (!recKey.equals(this.getKey(dom))) continue;
                continue block0;
            }
            if (merged == null) {
                merged = new RemoteRepository.Builder(dominant);
                releases = dominant.getPolicy(false);
                snapshots = dominant.getPolicy(true);
            }
            releases = this.merge(session, releases, rec.getPolicy(false), false);
            snapshots = this.merge(session, snapshots, rec.getPolicy(true), false);
            merged.addMirroredRepository(rec);
        }
        if (merged == null) {
            return dominant;
        }
        return merged.setReleasePolicy(releases).setSnapshotPolicy(snapshots).build();
    }

    @Override
    public RepositoryPolicy getPolicy(RepositorySystemSession session, RemoteRepository repository, boolean releases, boolean snapshots) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        RepositoryPolicy policy1 = releases ? repository.getPolicy(false) : null;
        RepositoryPolicy policy2 = snapshots ? repository.getPolicy(true) : null;
        return this.merge(session, policy1, policy2, true);
    }

    private RepositoryPolicy merge(RepositorySystemSession session, RepositoryPolicy policy1, RepositoryPolicy policy2, boolean globalPolicy) {
        RepositoryPolicy policy;
        if (policy2 == null) {
            policy = globalPolicy ? this.merge(policy1, session.getUpdatePolicy(), session.getChecksumPolicy()) : policy1;
        } else if (policy1 == null) {
            policy = globalPolicy ? this.merge(policy2, session.getUpdatePolicy(), session.getChecksumPolicy()) : policy2;
        } else if (!policy2.isEnabled()) {
            policy = globalPolicy ? this.merge(policy1, session.getUpdatePolicy(), session.getChecksumPolicy()) : policy1;
        } else if (!policy1.isEnabled()) {
            policy = globalPolicy ? this.merge(policy2, session.getUpdatePolicy(), session.getChecksumPolicy()) : policy2;
        } else {
            String checksums = session.getChecksumPolicy();
            if (!globalPolicy || checksums == null || checksums.isEmpty()) {
                checksums = this.checksumPolicyProvider.getEffectiveChecksumPolicy(session, policy1.getChecksumPolicy(), policy2.getChecksumPolicy());
            }
            String updates = session.getUpdatePolicy();
            if (!globalPolicy || updates == null || updates.isEmpty()) {
                updates = this.updatePolicyAnalyzer.getEffectiveUpdatePolicy(session, policy1.getUpdatePolicy(), policy2.getUpdatePolicy());
            }
            policy = new RepositoryPolicy(true, updates, checksums);
        }
        return policy;
    }

    private RepositoryPolicy merge(RepositoryPolicy policy, String updates, String checksums) {
        if (policy != null) {
            if (updates == null || updates.isEmpty()) {
                updates = policy.getUpdatePolicy();
            }
            if (checksums == null || checksums.isEmpty()) {
                checksums = policy.getChecksumPolicy();
            }
            if (!policy.getUpdatePolicy().equals(updates) || !policy.getChecksumPolicy().equals(checksums)) {
                policy = new RepositoryPolicy(policy.isEnabled(), updates, checksums);
            }
        }
        return policy;
    }

    private static final class LoggedMirror {
        private final Object[] keys;

        LoggedMirror(RemoteRepository original, RemoteRepository mirror) {
            this.keys = new Object[]{mirror.getId(), mirror.getUrl(), original.getId(), original.getUrl()};
        }

        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof LoggedMirror)) {
                return false;
            }
            LoggedMirror that = (LoggedMirror)obj;
            return Arrays.equals(this.keys, that.keys);
        }

        public int hashCode() {
            return Arrays.hashCode(this.keys);
        }
    }
}

