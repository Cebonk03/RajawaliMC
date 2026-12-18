// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl;

import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.aether.SessionData;
import java.util.Map;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.repository.Proxy;
import org.eclipse.aether.repository.AuthenticationDigest;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeSet;
import java.util.Collections;
import org.eclipse.aether.transfer.MetadataNotFoundException;
import org.eclipse.aether.transfer.MetadataTransferException;
import org.eclipse.aether.metadata.Metadata;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import java.util.Properties;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositoryException;
import java.io.File;
import org.eclipse.aether.transfer.ArtifactTransferException;
import org.eclipse.aether.artifact.Artifact;
import org.eclipse.aether.impl.UpdateCheck;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.eclipse.aether.impl.UpdatePolicyAnalyzer;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.UpdateCheckManager;

@Singleton
@Named
public class DefaultUpdateCheckManager implements UpdateCheckManager, Service
{
    private static final Logger LOGGER;
    private TrackingFileManager trackingFileManager;
    private UpdatePolicyAnalyzer updatePolicyAnalyzer;
    private static final String UPDATED_KEY_SUFFIX = ".lastUpdated";
    private static final String ERROR_KEY_SUFFIX = ".error";
    private static final String NOT_FOUND = "";
    static final Object SESSION_CHECKS;
    static final String CONFIG_PROP_SESSION_STATE = "aether.updateCheckManager.sessionState";
    private static final int STATE_ENABLED = 0;
    private static final int STATE_BYPASS = 1;
    private static final int STATE_DISABLED = 2;
    private static final long TS_NEVER = 0L;
    private static final long TS_UNKNOWN = 1L;
    
    @Deprecated
    public DefaultUpdateCheckManager() {
    }
    
    @Inject
    public DefaultUpdateCheckManager(final TrackingFileManager trackingFileManager, final UpdatePolicyAnalyzer updatePolicyAnalyzer) {
        this.setTrackingFileManager(trackingFileManager);
        this.setUpdatePolicyAnalyzer(updatePolicyAnalyzer);
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        this.setTrackingFileManager(locator.getService(TrackingFileManager.class));
        this.setUpdatePolicyAnalyzer(locator.getService(UpdatePolicyAnalyzer.class));
    }
    
    public DefaultUpdateCheckManager setTrackingFileManager(final TrackingFileManager trackingFileManager) {
        this.trackingFileManager = Objects.requireNonNull(trackingFileManager);
        return this;
    }
    
    public DefaultUpdateCheckManager setUpdatePolicyAnalyzer(final UpdatePolicyAnalyzer updatePolicyAnalyzer) {
        this.updatePolicyAnalyzer = Objects.requireNonNull(updatePolicyAnalyzer, "update policy analyzer cannot be null");
        return this;
    }
    
    @Override
    public void checkArtifact(final RepositorySystemSession session, final UpdateCheck<Artifact, ArtifactTransferException> check) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(check, "check cannot be null");
        if (check.getLocalLastUpdated() != 0L && !this.isUpdatedRequired(session, check.getLocalLastUpdated(), check.getPolicy())) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {}, locally installed artifact up-to-date", check.getItem());
            check.setRequired(false);
            return;
        }
        final Artifact artifact = (Artifact)check.getItem();
        final RemoteRepository repository = check.getRepository();
        final File artifactFile = Objects.requireNonNull(check.getFile(), String.format("The artifact '%s' has no file attached", artifact));
        final boolean fileExists = check.isFileValid() && artifactFile.exists();
        final File touchFile = this.getArtifactTouchFile(artifactFile);
        final Properties props = this.read(touchFile);
        final String updateKey = this.getUpdateKey(session, artifactFile, repository);
        final String dataKey = this.getDataKey(repository);
        final String error = this.getError(props, dataKey);
        long lastUpdated;
        if (error == null) {
            if (fileExists) {
                lastUpdated = artifactFile.lastModified();
            }
            else {
                lastUpdated = 0L;
            }
        }
        else if (error.isEmpty()) {
            lastUpdated = this.getLastUpdated(props, dataKey);
        }
        else {
            final String transferKey = this.getTransferKey(session, repository);
            lastUpdated = this.getLastUpdated(props, transferKey);
        }
        if (lastUpdated == 0L) {
            check.setRequired(true);
        }
        else if (this.isAlreadyUpdated(session, updateKey)) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {}, already updated during this session", check.getItem());
            check.setRequired(false);
            if (error != null) {
                check.setException((RepositoryException)this.newException(error, artifact, repository));
            }
        }
        else if (this.isUpdatedRequired(session, lastUpdated, check.getPolicy())) {
            check.setRequired(true);
        }
        else if (fileExists) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {}, locally cached artifact up-to-date", check.getItem());
            check.setRequired(false);
        }
        else {
            final int errorPolicy = Utils.getPolicy(session, artifact, repository);
            final int cacheFlag = getCacheFlag(error);
            if ((errorPolicy & cacheFlag) != 0x0) {
                check.setRequired(false);
                check.setException((RepositoryException)this.newException(error, artifact, repository));
            }
            else {
                check.setRequired(true);
            }
        }
    }
    
    private static int getCacheFlag(final String error) {
        if (error == null || error.isEmpty()) {
            return 1;
        }
        return 2;
    }
    
    private ArtifactTransferException newException(final String error, final Artifact artifact, final RemoteRepository repository) {
        if (error == null || error.isEmpty()) {
            return new ArtifactNotFoundException(artifact, repository, artifact + " was not found in " + repository.getUrl() + " during a previous attempt. This failure was cached in the local repository and resolution is not reattempted until the update interval of " + repository.getId() + " has elapsed or updates are forced", true);
        }
        return new ArtifactTransferException(artifact, repository, artifact + " failed to transfer from " + repository.getUrl() + " during a previous attempt. This failure was cached in the local repository and resolution is not reattempted until the update interval of " + repository.getId() + " has elapsed or updates are forced. Original error: " + error, true);
    }
    
    @Override
    public void checkMetadata(final RepositorySystemSession session, final UpdateCheck<Metadata, MetadataTransferException> check) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(check, "check cannot be null");
        if (check.getLocalLastUpdated() != 0L && !this.isUpdatedRequired(session, check.getLocalLastUpdated(), check.getPolicy())) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {} locally installed metadata up-to-date", check.getItem());
            check.setRequired(false);
            return;
        }
        final Metadata metadata = (Metadata)check.getItem();
        final RemoteRepository repository = check.getRepository();
        final File metadataFile = Objects.requireNonNull(check.getFile(), String.format("The metadata '%s' has no file attached", metadata));
        final boolean fileExists = check.isFileValid() && metadataFile.exists();
        final File touchFile = this.getMetadataTouchFile(metadataFile);
        final Properties props = this.read(touchFile);
        final String updateKey = this.getUpdateKey(session, metadataFile, repository);
        final String dataKey = this.getDataKey(metadataFile);
        final String error = this.getError(props, dataKey);
        long lastUpdated;
        if (error == null) {
            if (fileExists) {
                lastUpdated = this.getLastUpdated(props, dataKey);
            }
            else {
                lastUpdated = 0L;
            }
        }
        else if (error.isEmpty()) {
            lastUpdated = this.getLastUpdated(props, dataKey);
        }
        else {
            final String transferKey = this.getTransferKey(session, metadataFile, repository);
            lastUpdated = this.getLastUpdated(props, transferKey);
        }
        if (lastUpdated == 0L) {
            check.setRequired(true);
        }
        else if (this.isAlreadyUpdated(session, updateKey)) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {}, already updated during this session", check.getItem());
            check.setRequired(false);
            if (error != null) {
                check.setException((RepositoryException)this.newException(error, metadata, repository));
            }
        }
        else if (this.isUpdatedRequired(session, lastUpdated, check.getPolicy())) {
            check.setRequired(true);
        }
        else if (fileExists) {
            DefaultUpdateCheckManager.LOGGER.debug("Skipped remote request for {}, locally cached metadata up-to-date", check.getItem());
            check.setRequired(false);
        }
        else {
            final int errorPolicy = Utils.getPolicy(session, metadata, repository);
            final int cacheFlag = getCacheFlag(error);
            if ((errorPolicy & cacheFlag) != 0x0) {
                check.setRequired(false);
                check.setException((RepositoryException)this.newException(error, metadata, repository));
            }
            else {
                check.setRequired(true);
            }
        }
    }
    
    private MetadataTransferException newException(final String error, final Metadata metadata, final RemoteRepository repository) {
        if (error == null || error.isEmpty()) {
            return new MetadataNotFoundException(metadata, repository, metadata + " was not found in " + repository.getUrl() + " during a previous attempt. This failure was cached in the local repository and resolution is not be reattempted until the update interval of " + repository.getId() + " has elapsed or updates are forced", true);
        }
        return new MetadataTransferException(metadata, repository, metadata + " failed to transfer from " + repository.getUrl() + " during a previous attempt. This failure was cached in the local repository and resolution will not be reattempted until the update interval of " + repository.getId() + " has elapsed or updates are forced. Original error: " + error, true);
    }
    
    private long getLastUpdated(final Properties props, final String key) {
        final String value = props.getProperty(key + ".lastUpdated", "");
        try {
            return (value.length() > 0) ? Long.parseLong(value) : 1L;
        }
        catch (final NumberFormatException e) {
            DefaultUpdateCheckManager.LOGGER.debug("Cannot parse last updated date {}, ignoring it", value, e);
            return 1L;
        }
    }
    
    private String getError(final Properties props, final String key) {
        return props.getProperty(key + ".error");
    }
    
    private File getArtifactTouchFile(final File artifactFile) {
        return new File(artifactFile.getPath() + ".lastUpdated");
    }
    
    private File getMetadataTouchFile(final File metadataFile) {
        return new File(metadataFile.getParent(), "resolver-status.properties");
    }
    
    private String getDataKey(final RemoteRepository repository) {
        Set<String> mirroredUrls = Collections.emptySet();
        if (repository.isRepositoryManager()) {
            mirroredUrls = new TreeSet<String>();
            for (final RemoteRepository mirroredRepository : repository.getMirroredRepositories()) {
                mirroredUrls.add(this.normalizeRepoUrl(mirroredRepository.getUrl()));
            }
        }
        final StringBuilder buffer = new StringBuilder(1024);
        buffer.append(this.normalizeRepoUrl(repository.getUrl()));
        for (final String mirroredUrl : mirroredUrls) {
            buffer.append('+').append(mirroredUrl);
        }
        return buffer.toString();
    }
    
    private String getTransferKey(final RepositorySystemSession session, final RemoteRepository repository) {
        return this.getRepoKey(session, repository);
    }
    
    private String getDataKey(final File metadataFile) {
        return metadataFile.getName();
    }
    
    private String getTransferKey(final RepositorySystemSession session, final File metadataFile, final RemoteRepository repository) {
        return metadataFile.getName() + '/' + this.getRepoKey(session, repository);
    }
    
    private String getRepoKey(final RepositorySystemSession session, final RemoteRepository repository) {
        final StringBuilder buffer = new StringBuilder(128);
        final Proxy proxy = repository.getProxy();
        if (proxy != null) {
            buffer.append(AuthenticationDigest.forProxy(session, repository)).append('@');
            buffer.append(proxy.getHost()).append(':').append(proxy.getPort()).append('>');
        }
        buffer.append(AuthenticationDigest.forRepository(session, repository)).append('@');
        buffer.append(repository.getContentType()).append('-');
        buffer.append(repository.getId()).append('-');
        buffer.append(this.normalizeRepoUrl(repository.getUrl()));
        return buffer.toString();
    }
    
    private String normalizeRepoUrl(final String url) {
        String result = url;
        if (url != null && url.length() > 0 && !url.endsWith("/")) {
            result = url + '/';
        }
        return result;
    }
    
    private String getUpdateKey(final RepositorySystemSession session, final File file, final RemoteRepository repository) {
        return file.getAbsolutePath() + '|' + this.getRepoKey(session, repository);
    }
    
    private int getSessionState(final RepositorySystemSession session) {
        final String mode = ConfigUtils.getString(session, "enabled", "aether.updateCheckManager.sessionState");
        if (Boolean.parseBoolean(mode) || "enabled".equalsIgnoreCase(mode)) {
            return 0;
        }
        if ("bypass".equalsIgnoreCase(mode)) {
            return 1;
        }
        return 2;
    }
    
    private boolean isAlreadyUpdated(final RepositorySystemSession session, final Object updateKey) {
        if (this.getSessionState(session) >= 1) {
            return false;
        }
        final SessionData data = session.getData();
        final Object checkedFiles = data.get(DefaultUpdateCheckManager.SESSION_CHECKS);
        return checkedFiles instanceof Map && ((Map)checkedFiles).containsKey(updateKey);
    }
    
    private void setUpdated(final RepositorySystemSession session, final Object updateKey) {
        if (this.getSessionState(session) >= 2) {
            return;
        }
        final SessionData data = session.getData();
        final Object checkedFiles = data.computeIfAbsent(DefaultUpdateCheckManager.SESSION_CHECKS, () -> new ConcurrentHashMap(256));
        ((Map)checkedFiles).put(updateKey, Boolean.TRUE);
    }
    
    private boolean isUpdatedRequired(final RepositorySystemSession session, final long lastModified, final String policy) {
        return this.updatePolicyAnalyzer.isUpdatedRequired(session, lastModified, policy);
    }
    
    private Properties read(final File touchFile) {
        final Properties props = this.trackingFileManager.read(touchFile);
        return (props != null) ? props : new Properties();
    }
    
    @Override
    public void touchArtifact(final RepositorySystemSession session, final UpdateCheck<Artifact, ArtifactTransferException> check) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(check, "check cannot be null");
        final File artifactFile = check.getFile();
        final File touchFile = this.getArtifactTouchFile(artifactFile);
        final String updateKey = this.getUpdateKey(session, artifactFile, check.getRepository());
        final String dataKey = this.getDataKey(check.getAuthoritativeRepository());
        final String transferKey = this.getTransferKey(session, check.getRepository());
        this.setUpdated(session, updateKey);
        final Properties props = this.write(touchFile, dataKey, transferKey, check.getException());
        if (artifactFile.exists() && !this.hasErrors(props)) {
            touchFile.delete();
        }
    }
    
    private boolean hasErrors(final Properties props) {
        for (final Object key : props.keySet()) {
            if (key.toString().endsWith(".error")) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public void touchMetadata(final RepositorySystemSession session, final UpdateCheck<Metadata, MetadataTransferException> check) {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(check, "check cannot be null");
        final File metadataFile = check.getFile();
        final File touchFile = this.getMetadataTouchFile(metadataFile);
        final String updateKey = this.getUpdateKey(session, metadataFile, check.getRepository());
        final String dataKey = this.getDataKey(metadataFile);
        final String transferKey = this.getTransferKey(session, metadataFile, check.getRepository());
        this.setUpdated(session, updateKey);
        this.write(touchFile, dataKey, transferKey, check.getException());
    }
    
    private Properties write(final File touchFile, final String dataKey, final String transferKey, final Exception error) {
        final Map<String, String> updates = new HashMap<String, String>();
        final String timestamp = Long.toString(System.currentTimeMillis());
        if (error == null) {
            updates.put(dataKey + ".error", null);
            updates.put(dataKey + ".lastUpdated", timestamp);
            updates.put(transferKey + ".lastUpdated", null);
        }
        else if (error instanceof ArtifactNotFoundException || error instanceof MetadataNotFoundException) {
            updates.put(dataKey + ".error", "");
            updates.put(dataKey + ".lastUpdated", timestamp);
            updates.put(transferKey + ".lastUpdated", null);
        }
        else {
            String msg = error.getMessage();
            if (msg == null || msg.isEmpty()) {
                msg = error.getClass().getSimpleName();
            }
            updates.put(dataKey + ".error", msg);
            updates.put(dataKey + ".lastUpdated", null);
            updates.put(transferKey + ".lastUpdated", timestamp);
        }
        return this.trackingFileManager.update(touchFile, updates);
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(DefaultUpdatePolicyAnalyzer.class);
        SESSION_CHECKS = new Object() {
            @Override
            public String toString() {
                return "updateCheckManager.checks";
            }
        };
    }
}
