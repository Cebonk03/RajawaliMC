// 
// Decompiled by Procyon v0.6.0
// 

package org.eclipse.aether.internal.impl.synccontext.named;

import java.util.Iterator;
import java.util.List;
import org.eclipse.aether.MultiRuntimeException;
import java.util.ArrayList;
import org.eclipse.aether.util.ConfigUtils;
import org.eclipse.aether.RepositorySystemSession;
import java.util.Objects;
import javax.inject.Inject;
import org.eclipse.aether.impl.RepositorySystemLifecycle;
import org.eclipse.aether.spi.locator.ServiceLocator;
import org.slf4j.LoggerFactory;
import java.util.Collections;
import org.eclipse.aether.named.providers.FileLockNamedLockFactory;
import org.eclipse.aether.named.providers.LocalSemaphoreNamedLockFactory;
import org.eclipse.aether.named.providers.LocalReadWriteLockNamedLockFactory;
import org.eclipse.aether.named.providers.NoopNamedLockFactory;
import java.util.HashMap;
import org.eclipse.aether.named.NamedLockFactory;
import java.util.Map;
import org.slf4j.Logger;
import javax.inject.Named;
import javax.inject.Singleton;
import org.eclipse.aether.spi.locator.Service;

@Singleton
@Named
public class NamedLockFactoryAdapterFactoryImpl implements NamedLockFactoryAdapterFactory, Service
{
    private static final String DEFAULT_FACTORY_NAME = "rwlock-local";
    private static final String DEFAULT_NAME_MAPPER_NAME = "gav";
    protected static final String FACTORY_KEY = "aether.syncContext.named.factory";
    protected static final String NAME_MAPPER_KEY = "aether.syncContext.named.nameMapper";
    protected final Logger logger;
    protected final Map<String, NamedLockFactory> factories;
    protected final String defaultFactoryName;
    protected final Map<String, NameMapper> nameMappers;
    protected final String defaultNameMapperName;
    
    private static Map<String, NamedLockFactory> getManuallyCreatedFactories() {
        final HashMap<String, NamedLockFactory> factories = new HashMap<String, NamedLockFactory>();
        factories.put("noop", new NoopNamedLockFactory());
        factories.put("rwlock-local", new LocalReadWriteLockNamedLockFactory());
        factories.put("semaphore-local", new LocalSemaphoreNamedLockFactory());
        factories.put("file-lock", new FileLockNamedLockFactory());
        return Collections.unmodifiableMap((Map<? extends String, ? extends NamedLockFactory>)factories);
    }
    
    private static Map<String, NameMapper> getManuallyCreatedNameMappers() {
        final HashMap<String, NameMapper> mappers = new HashMap<String, NameMapper>();
        mappers.put("static", NameMappers.staticNameMapper());
        mappers.put("gav", NameMappers.gavNameMapper());
        mappers.put("discriminating", NameMappers.discriminatingNameMapper());
        mappers.put("file-gav", NameMappers.fileGavNameMapper());
        mappers.put("file-hgav", NameMappers.fileHashingGavNameMapper());
        return Collections.unmodifiableMap((Map<? extends String, ? extends NameMapper>)mappers);
    }
    
    @Deprecated
    public NamedLockFactoryAdapterFactoryImpl() {
        this.logger = LoggerFactory.getLogger(this.getClass());
        this.factories = getManuallyCreatedFactories();
        this.defaultFactoryName = "rwlock-local";
        this.nameMappers = getManuallyCreatedNameMappers();
        this.defaultNameMapperName = "gav";
    }
    
    @Override
    public void initService(final ServiceLocator locator) {
        locator.getService(RepositorySystemLifecycle.class).addOnSystemEndedHandler(this::shutdown);
    }
    
    @Inject
    public NamedLockFactoryAdapterFactoryImpl(final Map<String, NamedLockFactory> factories, final Map<String, NameMapper> nameMappers, final RepositorySystemLifecycle lifecycle) {
        this(factories, "rwlock-local", nameMappers, "gav", lifecycle);
    }
    
    public NamedLockFactoryAdapterFactoryImpl(final Map<String, NamedLockFactory> factories, final String defaultFactoryName, final Map<String, NameMapper> nameMappers, final String defaultNameMapperName, final RepositorySystemLifecycle lifecycle) {
        this.logger = LoggerFactory.getLogger(this.getClass());
        this.factories = Objects.requireNonNull(factories);
        this.defaultFactoryName = Objects.requireNonNull(defaultFactoryName);
        this.nameMappers = Objects.requireNonNull(nameMappers);
        this.defaultNameMapperName = Objects.requireNonNull(defaultNameMapperName);
        lifecycle.addOnSystemEndedHandler(this::shutdown);
        this.logger.debug("Created adapter factory; available factories {}; available name mappers {}", factories.keySet(), nameMappers.keySet());
    }
    
    @Override
    public NamedLockFactoryAdapter getAdapter(final RepositorySystemSession session) {
        return this.createAdapter(session);
    }
    
    protected NamedLockFactoryAdapter createAdapter(final RepositorySystemSession session) {
        final String nameMapperName = Objects.requireNonNull(this.getNameMapperName(session));
        final String factoryName = Objects.requireNonNull(this.getFactoryName(session));
        final NameMapper nameMapper = this.selectNameMapper(nameMapperName);
        final NamedLockFactory factory = this.selectFactory(factoryName);
        this.logger.debug("Creating adapter using nameMapper '{}' and factory '{}'", nameMapperName, factoryName);
        return new NamedLockFactoryAdapter(nameMapper, factory);
    }
    
    protected String getFactoryName(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, this.getDefaultFactoryName(), "aether.syncContext.named.factory");
    }
    
    protected String getDefaultFactoryName() {
        return this.defaultFactoryName;
    }
    
    protected String getNameMapperName(final RepositorySystemSession session) {
        return ConfigUtils.getString(session, this.getDefaultNameMapperName(), "aether.syncContext.named.nameMapper");
    }
    
    protected String getDefaultNameMapperName() {
        return this.defaultNameMapperName;
    }
    
    protected NamedLockFactory selectFactory(final String factoryName) {
        final NamedLockFactory factory = this.factories.get(factoryName);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown NamedLockFactory name: '" + factoryName + "', known ones: " + this.factories.keySet());
        }
        return factory;
    }
    
    protected NameMapper selectNameMapper(final String nameMapperName) {
        final NameMapper nameMapper = this.nameMappers.get(nameMapperName);
        if (nameMapper == null) {
            throw new IllegalArgumentException("Unknown NameMapper name: '" + nameMapperName + "', known ones: " + this.nameMappers.keySet());
        }
        return nameMapper;
    }
    
    protected void shutdown() {
        this.logger.debug("Shutting down adapter factory; available factories {}; available name mappers {}", this.factories.keySet(), this.nameMappers.keySet());
        final ArrayList<Exception> exceptions = new ArrayList<Exception>();
        for (final Map.Entry<String, NamedLockFactory> entry : this.factories.entrySet()) {
            try {
                this.logger.debug("Shutting down '{}' factory", entry.getKey());
                entry.getValue().shutdown();
            }
            catch (final Exception e) {
                exceptions.add(e);
            }
        }
        MultiRuntimeException.mayThrow("Problem shutting down factories", (List)exceptions);
    }
}
