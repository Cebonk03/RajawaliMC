/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.api;

import java.io.Closeable;
import java.io.File;
import java.util.function.Consumer;
import net.neoforged.art.api.ClassProvider;
import net.neoforged.art.api.Transformer;
import net.neoforged.art.internal.RenamerBuilder;

public interface Renamer
extends Closeable {
    public void run(File var1, File var2);

    public static Builder builder() {
        return new RenamerBuilder();
    }

    public static interface Builder {
        public Builder lib(File var1);

        public Builder map(File var1);

        public Builder addClassProvider(ClassProvider var1);

        public Builder withJvmClasspath();

        public Builder add(Transformer var1);

        public Builder add(Transformer.Factory var1);

        public Builder threads(int var1);

        public Builder logger(Consumer<String> var1);

        public Builder debug(Consumer<String> var1);

        public Builder setCollectAbstractParams(boolean var1);

        public Renamer build();
    }
}

