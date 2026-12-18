// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.transport.http;

import org.eclipse.aether.transfer.NoTransporterException;
import org.eclipse.aether.spi.connector.transport.Transporter;
import org.eclipse.aether.repository.RemoteRepository;
import org.eclipse.aether.RepositorySystemSession;
import javax.inject.Inject;
import java.util.Objects;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Named;
import org.eclipse.aether.spi.connector.transport.TransporterFactory;

@Named("http")
public final class HttpTransporterFactory implements TransporterFactory
{
    public static final String NAME = "http";
    private float priority;
    private final Map<String, ChecksumExtractor> extractors;
    
    private static Map<String, ChecksumExtractor> getManuallyCreatedExtractors() {
        final HashMap<String, ChecksumExtractor> map = new HashMap<String, ChecksumExtractor>();
        map.put("nexus2", new Nexus2ChecksumExtractor());
        map.put("x-checksum", new XChecksumChecksumExtractor());
        return Collections.unmodifiableMap((Map<? extends String, ? extends ChecksumExtractor>)map);
    }
    
    @Deprecated
    public HttpTransporterFactory() {
        this(getManuallyCreatedExtractors());
    }
    
    @Inject
    public HttpTransporterFactory(final Map<String, ChecksumExtractor> extractors) {
        this.priority = 5.0f;
        this.extractors = Objects.requireNonNull(extractors);
    }
    
    @Override
    public float getPriority() {
        return this.priority;
    }
    
    public HttpTransporterFactory setPriority(final float priority) {
        this.priority = priority;
        return this;
    }
    
    @Override
    public Transporter newInstance(final RepositorySystemSession session, final RemoteRepository repository) throws NoTransporterException {
        Objects.requireNonNull(session, "session cannot be null");
        Objects.requireNonNull(repository, "repository cannot be null");
        return (Transporter)new HttpTransporter((Map)this.extractors, repository, session);
    }
}
