/*
 * Decompiled with CFR 0.152.
 */
package net.neoforged.art.internal;

import net.neoforged.art.api.Transformer;

public abstract class EntryImpl
implements Transformer.Entry {
    private final String name;
    private final long time;
    private final byte[] data;

    protected EntryImpl(String name, long time, byte[] data) {
        this.name = name;
        this.time = time;
        this.data = data;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public long getTime() {
        return this.time;
    }

    @Override
    public byte[] getData() {
        return this.data;
    }

    public static class JavadoctorEntry
    extends EntryImpl
    implements Transformer.JavadoctorEntry {
        public JavadoctorEntry(long time, byte[] data) {
            super("javadoctor.json", time, data);
        }

        @Override
        public Transformer.JavadoctorEntry process(Transformer transformer) {
            return transformer.process(this);
        }
    }

    public static class ManifestEntry
    extends EntryImpl
    implements Transformer.ManifestEntry {
        private static transient /* synthetic */ String uhpeAbWNHR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ManifestEntry(long time, byte[] data) {
            super("META-INF/MANIFEST.MF", time, data);
        }

        @Override
        public Transformer.ManifestEntry process(Transformer transformer) {
            return transformer.process(this);
        }
    }

    public static class ResourceEntry
    extends EntryImpl
    implements Transformer.ResourceEntry {
        private static transient /* synthetic */ String aBanmvizAi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ResourceEntry(String name, long time, byte[] data) {
            super(name, time, data);
        }

        @Override
        public Transformer.ResourceEntry process(Transformer transformer) {
            return transformer.process(this);
        }
    }

    public static class ClassEntry
    extends EntryImpl
    implements Transformer.ClassEntry {
        private static final String VERSION_PREFIX = "META-INF/versions/";
        private final int release;
        private final String className;
        private static transient /* synthetic */ String ZvsLlSXkKB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ClassEntry(String name, long time, byte[] data) {
            super(name, time, data);
            if (name.startsWith(VERSION_PREFIX)) {
                int start = VERSION_PREFIX.length();
                int idx = name.indexOf(47, start);
                if (idx == -1) {
                    throw new IllegalArgumentException("Invalid versioned class entry: " + name);
                }
                this.release = Integer.parseInt(name.substring(start, idx));
                name = name.substring(idx + 1);
            } else {
                this.release = -1;
            }
            this.className = name.substring(0, name.length() - 6);
        }

        @Override
        public Transformer.ClassEntry process(Transformer transformer) {
            return transformer.process(this);
        }

        @Override
        public String getClassName() {
            return this.className;
        }

        @Override
        public boolean isMultiRelease() {
            return this.release != -1;
        }

        @Override
        public int getVersion() {
            return this.release;
        }
    }
}

