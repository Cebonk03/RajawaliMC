// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.repository.internal;

import org.eclipse.aether.resolution.ArtifactDescriptorPolicy;
import org.eclipse.aether.resolution.ArtifactDescriptorPolicyRequest;
import org.eclipse.aether.RepositoryEvent;
import org.apache.maven.model.DistributionManagement;
import org.apache.maven.model.Relocation;
import java.util.Iterator;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.eclipse.aether.repository.WorkspaceReader;
import org.eclipse.aether.resolution.ArtifactResult;
import org.eclipse.aether.resolution.VersionResult;
import org.eclipse.aether.artifact.Artifact;
import java.util.Set;
import org.apache.maven.model.building.ModelBuildingException;
import org.apache.maven.model.resolution.UnresolvableModelException;
import org.apache.maven.model.building.ModelProblem;
import org.apache.maven.model.building.ModelSource;
import org.apache.maven.model.building.FileModelSource;
import org.eclipse.aether.repository.WorkspaceRepository;
import org.apache.maven.model.resolution.ModelResolver;
import java.util.Properties;
import org.apache.maven.model.building.DefaultModelBuildingRequest;
import org.eclipse.aether.resolution.ArtifactResolutionException;
import org.eclipse.aether.transfer.ArtifactNotFoundException;
import org.eclipse.aether.resolution.ArtifactRequest;
import org.eclipse.aether.RepositoryException;
import org.eclipse.aether.resolution.VersionResolutionException;
import org.eclipse.aether.resolution.VersionRequest;
import java.util.LinkedHashSet;
import org.eclipse.aether.RequestTrace;
import org.eclipse.aether.resolution.ArtifactDescriptorException;
import java.util.Map;
import org.apache.maven.model.Model;
import org.eclipse.aether.resolution.ArtifactDescriptorResult;
import org.eclipse.aether.resolution.ArtifactDescriptorRequest;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import org.apache.maven.model.building.DefaultModelBuilderFactory;
import org.eclipse.aether.spi.locator.ServiceLocator;
import javax.inject.Inject;
import org.apache.maven.model.building.ModelBuilder;
import org.eclipse.aether.impl.RepositoryEventDispatcher;
import org.eclipse.aether.impl.ArtifactResolver;
import org.eclipse.aether.impl.VersionRangeResolver;
import org.eclipse.aether.impl.VersionResolver;
import org.eclipse.aether.impl.RemoteRepositoryManager;
import javax.inject.Singleton;
import javax.inject.Named;
import org.eclipse.aether.spi.locator.Service;
import org.eclipse.aether.impl.ArtifactDescriptorReader;

@Named
@Singleton
public class DefaultArtifactDescriptorReader implements ArtifactDescriptorReader, Service
{
    private RemoteRepositoryManager remoteRepositoryManager;
    private VersionResolver versionResolver;
    private VersionRangeResolver versionRangeResolver;
    private ArtifactResolver artifactResolver;
    private RepositoryEventDispatcher repositoryEventDispatcher;
    private ModelBuilder modelBuilder;
    private ModelCacheFactory modelCacheFactory;
    private final ArtifactDescriptorReaderDelegate artifactDescriptorReaderDelegate;
    
    @Deprecated
    public DefaultArtifactDescriptorReader() {
        this.artifactDescriptorReaderDelegate = new ArtifactDescriptorReaderDelegate();
    }
    
    @Inject
    public DefaultArtifactDescriptorReader(final RemoteRepositoryManager remoteRepositoryManager, final VersionResolver versionResolver, final VersionRangeResolver versionRangeResolver, final ArtifactResolver artifactResolver, final ModelBuilder modelBuilder, final RepositoryEventDispatcher repositoryEventDispatcher, final ModelCacheFactory modelCacheFactory) {
        this.artifactDescriptorReaderDelegate = new ArtifactDescriptorReaderDelegate();
        this.setRemoteRepositoryManager(remoteRepositoryManager);
        this.setVersionResolver(versionResolver);
        this.setVersionRangeResolver(versionRangeResolver);
        this.setArtifactResolver(artifactResolver);
        this.setModelBuilder(modelBuilder);
        this.setRepositoryEventDispatcher(repositoryEventDispatcher);
        this.setModelCacheFactory(modelCacheFactory);
    }
    
    @Deprecated
    @Override
    public void initService(final ServiceLocator locator) {
        this.setRemoteRepositoryManager(locator.getService(RemoteRepositoryManager.class));
        this.setVersionResolver(locator.getService(VersionResolver.class));
        this.setVersionRangeResolver(locator.getService(VersionRangeResolver.class));
        this.setArtifactResolver(locator.getService(ArtifactResolver.class));
        this.modelBuilder = locator.getService(ModelBuilder.class);
        if (this.modelBuilder == null) {
            this.setModelBuilder(new DefaultModelBuilderFactory().newInstance());
        }
        this.setRepositoryEventDispatcher(locator.getService(RepositoryEventDispatcher.class));
        this.setModelCacheFactory(locator.getService(ModelCacheFactory.class));
    }
    
    public DefaultArtifactDescriptorReader setRemoteRepositoryManager(final RemoteRepositoryManager remoteRepositoryManager) {
        this.remoteRepositoryManager = Objects.requireNonNull(remoteRepositoryManager, "remoteRepositoryManager cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setVersionResolver(final VersionResolver versionResolver) {
        this.versionResolver = Objects.requireNonNull(versionResolver, "versionResolver cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setVersionRangeResolver(final VersionRangeResolver versionRangeResolver) {
        this.versionRangeResolver = Objects.requireNonNull(versionRangeResolver, "versionRangeResolver cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setArtifactResolver(final ArtifactResolver artifactResolver) {
        this.artifactResolver = Objects.requireNonNull(artifactResolver, "artifactResolver cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setRepositoryEventDispatcher(final RepositoryEventDispatcher repositoryEventDispatcher) {
        this.repositoryEventDispatcher = Objects.requireNonNull(repositoryEventDispatcher, "repositoryEventDispatcher cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setModelBuilder(final ModelBuilder modelBuilder) {
        this.modelBuilder = Objects.requireNonNull(modelBuilder, "modelBuilder cannot be null");
        return this;
    }
    
    public DefaultArtifactDescriptorReader setModelCacheFactory(final ModelCacheFactory modelCacheFactory) {
        this.modelCacheFactory = Objects.requireNonNull(modelCacheFactory, "modelCacheFactory cannot be null");
        return this;
    }
    
    @Override
    public ArtifactDescriptorResult readArtifactDescriptor(final RepositorySystemSession session, final ArtifactDescriptorRequest request) throws ArtifactDescriptorException {
        final ArtifactDescriptorResult result = new ArtifactDescriptorResult(request);
        final Model model = this.loadPom(session, request, result);
        if (model != null) {
            final Map<String, Object> config = session.getConfigProperties();
            ArtifactDescriptorReaderDelegate delegate = config.get(ArtifactDescriptorReaderDelegate.class.getName());
            if (delegate == null) {
                delegate = this.artifactDescriptorReaderDelegate;
            }
            delegate.populateResult(session, result, model);
        }
        return result;
    }
    
    private Model loadPom(final RepositorySystemSession session, final ArtifactDescriptorRequest request, final ArtifactDescriptorResult result) throws ArtifactDescriptorException {
        final RequestTrace trace = RequestTrace.newChild(request.getTrace(), (Object)request);
        final Set<String> visited = new LinkedHashSet<String>();
        Artifact a = request.getArtifact();
        while (true) {
            Artifact pomArtifact = ArtifactDescriptorUtils.toPomArtifact(a);
            try {
                VersionRequest versionRequest = new VersionRequest(a, request.getRepositories(), request.getRequestContext());
                versionRequest.setTrace(trace);
                VersionResult versionResult = this.versionResolver.resolveVersion(session, versionRequest);
                a = a.setVersion(versionResult.getVersion());
                versionRequest = new VersionRequest(pomArtifact, request.getRepositories(), request.getRequestContext());
                versionRequest.setTrace(trace);
                versionResult = this.versionResolver.resolveVersion(session, versionRequest);
                pomArtifact = pomArtifact.setVersion(versionResult.getVersion());
            }
            catch (final VersionResolutionException e) {
                result.addException((Exception)e);
                throw new ArtifactDescriptorException(result);
            }
            if (!visited.add(a.getGroupId() + ':' + a.getArtifactId() + ':' + a.getBaseVersion())) {
                final RepositoryException exception = new RepositoryException("Artifact relocations form a cycle: " + visited);
                this.invalidDescriptor(session, trace, a, exception);
                if ((this.getPolicy(session, a, request) & 0x2) != 0x0) {
                    return null;
                }
                result.addException((Exception)exception);
                throw new ArtifactDescriptorException(result);
            }
            else {
                ArtifactResult resolveResult;
                try {
                    final ArtifactRequest resolveRequest = new ArtifactRequest(pomArtifact, request.getRepositories(), request.getRequestContext());
                    resolveRequest.setTrace(trace);
                    resolveResult = this.artifactResolver.resolveArtifact(session, resolveRequest);
                    pomArtifact = resolveResult.getArtifact();
                    result.setRepository(resolveResult.getRepository());
                }
                catch (final ArtifactResolutionException e2) {
                    if (e2.getCause() instanceof ArtifactNotFoundException) {
                        this.missingDescriptor(session, trace, a, (Exception)e2.getCause());
                        if ((this.getPolicy(session, a, request) & 0x1) != 0x0) {
                            return null;
                        }
                    }
                    result.addException((Exception)e2);
                    throw new ArtifactDescriptorException(result);
                }
                final WorkspaceReader workspace = session.getWorkspaceReader();
                if (workspace instanceof MavenWorkspaceReader) {
                    final Model model = ((MavenWorkspaceReader)workspace).findModel(pomArtifact);
                    if (model != null) {
                        return model;
                    }
                }
                Model model;
                try {
                    final ModelBuildingRequest modelRequest = (ModelBuildingRequest)new DefaultModelBuildingRequest();
                    modelRequest.setValidationLevel(0);
                    modelRequest.setProcessPlugins(false);
                    modelRequest.setTwoPhaseBuilding(false);
                    modelRequest.setSystemProperties(this.toProperties(session.getUserProperties(), session.getSystemProperties()));
                    modelRequest.setUserProperties(new Properties());
                    modelRequest.setModelCache(this.modelCacheFactory.createCache(session));
                    modelRequest.setModelResolver((ModelResolver)new DefaultModelResolver(session, trace.newChild((Object)modelRequest), request.getRequestContext(), this.artifactResolver, this.versionRangeResolver, this.remoteRepositoryManager, request.getRepositories()));
                    if (resolveResult.getRepository() instanceof WorkspaceRepository) {
                        modelRequest.setPomFile(pomArtifact.getFile());
                    }
                    else {
                        modelRequest.setModelSource((ModelSource)new FileModelSource(pomArtifact.getFile()));
                    }
                    model = this.modelBuilder.build(modelRequest).getEffectiveModel();
                }
                catch (final ModelBuildingException e3) {
                    for (final ModelProblem problem : e3.getProblems()) {
                        if (problem.getException() instanceof UnresolvableModelException) {
                            result.addException(problem.getException());
                            throw new ArtifactDescriptorException(result);
                        }
                    }
                    this.invalidDescriptor(session, trace, a, e3);
                    if ((this.getPolicy(session, a, request) & 0x2) != 0x0) {
                        return null;
                    }
                    result.addException((Exception)e3);
                    throw new ArtifactDescriptorException(result);
                }
                final Relocation relocation = this.getRelocation(model);
                if (relocation == null) {
                    return model;
                }
                result.addRelocation(a);
                a = (Artifact)new RelocatedArtifact(a, relocation.getGroupId(), relocation.getArtifactId(), relocation.getVersion(), relocation.getMessage());
                result.setArtifact(a);
            }
        }
    }
    
    private Properties toProperties(final Map<String, String> dominant, final Map<String, String> recessive) {
        final Properties props = new Properties();
        if (recessive != null) {
            props.putAll(recessive);
        }
        if (dominant != null) {
            props.putAll(dominant);
        }
        return props;
    }
    
    private Relocation getRelocation(final Model model) {
        Relocation relocation = null;
        final DistributionManagement distMgmt = model.getDistributionManagement();
        if (distMgmt != null) {
            relocation = distMgmt.getRelocation();
        }
        return relocation;
    }
    
    private void missingDescriptor(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_DESCRIPTOR_MISSING);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setException(exception);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private void invalidDescriptor(final RepositorySystemSession session, final RequestTrace trace, final Artifact artifact, final Exception exception) {
        final RepositoryEvent.Builder event = new RepositoryEvent.Builder(session, RepositoryEvent.EventType.ARTIFACT_DESCRIPTOR_INVALID);
        event.setTrace(trace);
        event.setArtifact(artifact);
        event.setException(exception);
        this.repositoryEventDispatcher.dispatch(event.build());
    }
    
    private int getPolicy(final RepositorySystemSession session, final Artifact a, final ArtifactDescriptorRequest request) {
        final ArtifactDescriptorPolicy policy = session.getArtifactDescriptorPolicy();
        if (policy == null) {
            return 0;
        }
        return policy.getPolicy(session, new ArtifactDescriptorPolicyRequest(a, request.getRequestContext()));
    }
}
