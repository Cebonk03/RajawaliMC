/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.neoforged.art.api.ClassProvider;
import net.neoforged.art.api.Renamer;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.internal.RenamerImpl;
import net.neoforged.art.internal.SortedClassProvider;
import net.neoforged.srgutils.IMappingFile;

public class RenamerBuilder
implements Renamer.Builder {
    private final List<File> libraries = new ArrayList<File>();
    private final List<ClassProvider> classProviders = new ArrayList<ClassProvider>();
    private final List<Transformer.Factory> transformerFactories = new ArrayList<Transformer.Factory>();
    private int threads = Runtime.getRuntime().availableProcessors();
    private boolean withJvmClasspath = false;
    private Consumer<String> logger = System.out::println;
    private Consumer<String> debug = s -> {};
    private boolean collectAbstractParams = true;
    private static transient /* synthetic */ String KMnKozagPN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public Renamer.Builder lib(File value) {
        this.libraries.add(value);
        return this;
    }

    @Override
    public Renamer.Builder map(File value) {
        try {
            this.add(Transformer.renamerFactory(IMappingFile.load(value), this.collectAbstractParams));
        }
        catch (IOException e) {
            throw new RuntimeException("Could not map file: " + value.getAbsolutePath(), e);
        }
        return this;
    }

    @Override
    public Renamer.Builder addClassProvider(ClassProvider classProvider) {
        this.classProviders.add(classProvider);
        return this;
    }

    @Override
    public Renamer.Builder withJvmClasspath() {
        this.withJvmClasspath = true;
        return this;
    }

    @Override
    public Renamer.Builder add(Transformer value) {
        this.transformerFactories.add(Transformer.Factory.always(Objects.requireNonNull(value, "value")));
        return this;
    }

    @Override
    public Renamer.Builder add(Transformer.Factory factory) {
        this.transformerFactories.add(Objects.requireNonNull(factory, "factory"));
        return this;
    }

    @Override
    public Renamer.Builder threads(int value) {
        this.threads = value;
        return this;
    }

    @Override
    public Renamer.Builder logger(Consumer<String> out) {
        this.logger = Objects.requireNonNull(out, "out");
        return this;
    }

    @Override
    public Renamer.Builder debug(Consumer<String> debug) {
        this.debug = Objects.requireNonNull(debug, "debug");
        return this;
    }

    @Override
    public Renamer.Builder setCollectAbstractParams(boolean collectAbstractParams) {
        this.collectAbstractParams = collectAbstractParams;
        return this;
    }

    @Override
    public Renamer build() {
        ArrayList<ClassProvider> classProviders = new ArrayList<ClassProvider>(this.classProviders);
        if (this.withJvmClasspath) {
            classProviders.add(ClassProvider.fromJvmClasspath());
        }
        final SortedClassProvider sortedClassProvider = new SortedClassProvider(classProviders, this.logger);
        Transformer.Context ctx = new Transformer.Context(){
            private static transient /* synthetic */ String ctRtMuRvqs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
        ArrayList<Transformer> transformers = new ArrayList<Transformer>(this.transformerFactories.size());
        for (Transformer.Factory factory : this.transformerFactories) {
            transformers.add(Objects.requireNonNull(factory.create(ctx), "output of " + factory));
        }
        return new RenamerImpl(this.libraries, transformers, sortedClassProvider, classProviders, this.threads, this.logger, this.debug);
    }
}

