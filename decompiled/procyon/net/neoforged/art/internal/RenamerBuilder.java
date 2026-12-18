// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.Iterator;
import java.util.Collection;
import java.util.Objects;
import java.io.IOException;
import net.neoforged.srgutils.IMappingFile;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.api.ClassProvider;
import java.io.File;
import java.util.List;
import net.neoforged.art.api.Renamer;

public class RenamerBuilder implements Renamer.Builder
{
    private final List<File> libraries;
    private final List<ClassProvider> classProviders;
    private final List<Transformer.Factory> transformerFactories;
    private int threads;
    private boolean withJvmClasspath;
    private Consumer<String> logger;
    private Consumer<String> debug;
    private boolean collectAbstractParams;
    
    public RenamerBuilder() {
        this.libraries = new ArrayList<File>();
        this.classProviders = new ArrayList<ClassProvider>();
        this.transformerFactories = new ArrayList<Transformer.Factory>();
        this.threads = Runtime.getRuntime().availableProcessors();
        this.withJvmClasspath = false;
        this.logger = System.out::println;
        this.debug = (s -> {});
        this.collectAbstractParams = true;
    }
    
    @Override
    public Renamer.Builder lib(final File value) {
        this.libraries.add(value);
        return this;
    }
    
    @Override
    public Renamer.Builder map(final File value) {
        try {
            this.add(Transformer.renamerFactory(IMappingFile.load(value), this.collectAbstractParams));
        }
        catch (final IOException e) {
            throw new RuntimeException("Could not map file: " + value.getAbsolutePath(), e);
        }
        return this;
    }
    
    @Override
    public Renamer.Builder addClassProvider(final ClassProvider classProvider) {
        this.classProviders.add(classProvider);
        return this;
    }
    
    @Override
    public Renamer.Builder withJvmClasspath() {
        this.withJvmClasspath = true;
        return this;
    }
    
    @Override
    public Renamer.Builder add(final Transformer value) {
        this.transformerFactories.add(Transformer.Factory.always(Objects.requireNonNull(value, "value")));
        return this;
    }
    
    @Override
    public Renamer.Builder add(final Transformer.Factory factory) {
        this.transformerFactories.add(Objects.requireNonNull(factory, "factory"));
        return this;
    }
    
    @Override
    public Renamer.Builder threads(final int value) {
        this.threads = value;
        return this;
    }
    
    @Override
    public Renamer.Builder logger(final Consumer<String> out) {
        this.logger = Objects.requireNonNull(out, "out");
        return this;
    }
    
    @Override
    public Renamer.Builder debug(final Consumer<String> debug) {
        this.debug = Objects.requireNonNull(debug, "debug");
        return this;
    }
    
    @Override
    public Renamer.Builder setCollectAbstractParams(final boolean collectAbstractParams) {
        this.collectAbstractParams = collectAbstractParams;
        return this;
    }
    
    @Override
    public Renamer build() {
        final List<ClassProvider> classProviders = new ArrayList<ClassProvider>(this.classProviders);
        if (this.withJvmClasspath) {
            classProviders.add(ClassProvider.fromJvmClasspath());
        }
        final SortedClassProvider sortedClassProvider = new SortedClassProvider(classProviders, this.logger);
        final Transformer.Context ctx = new Transformer.Context() {
            @Override
            public Consumer<String> getLog() {
                return RenamerBuilder.this.logger;
            }
            
            @Override
            public Consumer<String> getDebug() {
                return RenamerBuilder.this.debug;
            }
            
            @Override
            public ClassProvider getClassProvider() {
                return sortedClassProvider;
            }
        };
        final List<Transformer> transformers = new ArrayList<Transformer>(this.transformerFactories.size());
        for (final Transformer.Factory factory : this.transformerFactories) {
            transformers.add(Objects.requireNonNull(factory.create(ctx), "output of " + factory));
        }
        return new RenamerImpl(this.libraries, transformers, sortedClassProvider, classProviders, this.threads, this.logger, this.debug);
    }
}
