// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import net.neoforged.art.api.Transformer;

public abstract class EntryImpl implements Transformer.Entry
{
    private final String name;
    private final long time;
    private final byte[] data;
    
    protected EntryImpl(final String name, final long time, final byte[] data) {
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
    
    public static class ClassEntry extends EntryImpl implements Transformer.ClassEntry
    {
        private static final String VERSION_PREFIX = "META-INF/versions/";
        private final int release;
        private final String className;
        
        public ClassEntry(String name, final long time, final byte[] data) {
            super(name, time, data);
            if (name.startsWith("META-INF/versions/")) {
                final int start = "META-INF/versions/".length();
                final int idx = name.indexOf(47, start);
                if (idx == -1) {
                    throw new IllegalArgumentException("Invalid versioned class entry: " + name);
                }
                this.release = Integer.parseInt(name.substring(start, idx));
                name = name.substring(idx + 1);
            }
            else {
                this.release = -1;
            }
            this.className = name.substring(0, name.length() - 6);
        }
        
        @Override
        public Transformer.ClassEntry process(final Transformer transformer) {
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
    
    public static class ResourceEntry extends EntryImpl implements Transformer.ResourceEntry
    {
        public ResourceEntry(final String name, final long time, final byte[] data) {
            super(name, time, data);
        }
        
        @Override
        public Transformer.ResourceEntry process(final Transformer transformer) {
            return transformer.process(this);
        }
    }
    
    public static class ManifestEntry extends EntryImpl implements Transformer.ManifestEntry
    {
        public ManifestEntry(final long time, final byte[] data) {
            super("META-INF/MANIFEST.MF", time, data);
        }
        
        @Override
        public Transformer.ManifestEntry process(final Transformer transformer) {
            return transformer.process(this);
        }
    }
}
