// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.util.ArrayList;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.FieldNode;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.lang.reflect.Constructor;
import java.util.stream.Collector;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.ClassReader;
import java.util.Collection;
import java.util.Iterator;
import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;
import java.nio.file.Path;
import java.util.Map;
import java.nio.file.FileSystem;
import java.util.List;
import net.neoforged.art.api.ClassProvider;

class ClassProviderImpl implements ClassProvider
{
    private final List<FileSystem> fileSystems;
    private final Map<String, Path> sources;
    private final Map<String, Optional<? extends IClassInfo>> classInfos;
    @Nullable
    private final Map<String, Optional<? extends IClassInfo>> classCache;
    
    ClassProviderImpl(final List<FileSystem> fileSystems, final Map<String, Path> sources, final Map<String, Optional<? extends IClassInfo>> classInfos, final boolean cacheAll) {
        this.fileSystems = Collections.unmodifiableList((List<? extends FileSystem>)fileSystems);
        this.sources = Collections.unmodifiableMap((Map<? extends String, ? extends Path>)sources);
        this.classInfos = Collections.unmodifiableMap((Map<? extends String, ? extends Optional<? extends IClassInfo>>)classInfos);
        this.classCache = (cacheAll ? new ConcurrentHashMap<String, Optional<? extends IClassInfo>>() : null);
    }
    
    @Override
    public Optional<? extends IClassInfo> getClass(final String name) {
        return (this.classCache != null) ? this.classCache.computeIfAbsent(name, this::computeClassInfo) : this.computeClassInfo(name);
    }
    
    private Optional<? extends IClassInfo> computeClassInfo(final String name) {
        final Optional<? extends IClassInfo> knownClassInfo = this.classInfos.get(name);
        if (knownClassInfo != null) {
            return knownClassInfo;
        }
        final Path source = this.sources.get(name);
        if (source == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(new ClassInfo(Files.readAllBytes(source)));
        }
        catch (final IOException e) {
            throw new RuntimeException("Could not get data to compute class info in file: " + source.toAbsolutePath(), e);
        }
    }
    
    @Override
    public void close() throws IOException {
        for (final FileSystem fs : this.fileSystems) {
            fs.close();
        }
    }
    
    static class ClassInfo implements IClassInfo
    {
        private final String name;
        private final Access access;
        private final String superName;
        private final List<String> interfaces;
        private final Map<String, FieldInfo> fields;
        private Collection<FieldInfo> fieldsView;
        private final Map<String, MethodInfo> methods;
        private Collection<MethodInfo> methodsView;
        
        ClassInfo(final byte[] data) {
            final ClassReader reader = new ClassReader(data);
            final ClassNode node = new ClassNode();
            reader.accept(node, 1);
            this.name = node.name;
            this.access = new Access(node.access);
            this.superName = node.superName;
            this.interfaces = (node.interfaces.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList((List<? extends String>)node.interfaces));
            if (!node.methods.isEmpty()) {
                this.methods = Collections.unmodifiableMap((Map<? extends String, ? extends MethodInfo>)node.methods.stream().map(x$0 -> new MethodInfo(x$0)).collect(Collectors.toMap(m -> m.getName() + m.getDescriptor(), (Function<? super Object, ? extends V>)Function.identity())));
            }
            else {
                this.methods = null;
            }
            if (!node.fields.isEmpty()) {
                this.fields = Collections.unmodifiableMap((Map<? extends String, ? extends FieldInfo>)node.fields.stream().map(x$0 -> new FieldInfo(x$0)).collect(Collectors.toMap((Function<? super Object, ? extends K>)FieldInfo::getName, (Function<? super Object, ? extends V>)Function.identity())));
            }
            else {
                this.fields = null;
            }
        }
        
        ClassInfo(final Class<?> node) {
            this.name = nameToBytecode(node);
            this.access = new Access(node.getModifiers());
            this.superName = nameToBytecode(node.getSuperclass());
            this.interfaces = Arrays.stream(node.getInterfaces()).map((Function<? super Class<?>, ?>)ClassInfo::nameToBytecode).collect((Collector<? super Object, ?, List<String>>)Collectors.toList());
            final Map<String, MethodInfo> mtds = Stream.concat(Arrays.stream(node.getConstructors()).map(x$0 -> new MethodInfo(x$0)), Arrays.stream(node.getDeclaredMethods()).map(x$0 -> new MethodInfo(x$0))).collect(Collectors.toMap(m -> m.getName() + m.getDescriptor(), (Function<? super Object, ? extends MethodInfo>)Function.identity()));
            this.methods = (mtds.isEmpty() ? null : Collections.unmodifiableMap((Map<? extends String, ? extends MethodInfo>)mtds));
            final Field[] flds = node.getDeclaredFields();
            if (flds.length > 0) {
                this.fields = Collections.unmodifiableMap((Map<? extends String, ? extends FieldInfo>)Arrays.asList(flds).stream().map(x$0 -> new FieldInfo(x$0)).collect(Collectors.toMap((Function<? super Object, ? extends K>)FieldInfo::getName, (Function<? super Object, ? extends V>)Function.identity())));
            }
            else {
                this.fields = null;
            }
        }
        
        private static String nameToBytecode(final Class<?> cls) {
            return (cls == null) ? null : cls.getName().replace('.', '/');
        }
        
        @Override
        public String getName() {
            return this.name;
        }
        
        @Nullable
        @Override
        public String getSuper() {
            return this.superName;
        }
        
        @Override
        public int getAccess() {
            return this.access.getValue();
        }
        
        public Access getAccessLevel() {
            return this.access;
        }
        
        @Override
        public Collection<String> getInterfaces() {
            return this.interfaces;
        }
        
        @Override
        public Collection<? extends IFieldInfo> getFields() {
            if (this.fieldsView == null) {
                this.fieldsView = (Collection<FieldInfo>)((this.fields == null) ? Collections.emptyList() : Collections.unmodifiableCollection((Collection<?>)this.fields.values()));
            }
            return this.fieldsView;
        }
        
        @Override
        public Optional<? extends IFieldInfo> getField(final String name) {
            return (this.fields == null) ? Optional.empty() : Optional.ofNullable(this.fields.get(name));
        }
        
        @Override
        public Collection<? extends IMethodInfo> getMethods() {
            if (this.methodsView == null) {
                this.methodsView = (Collection<MethodInfo>)((this.methods == null) ? Collections.emptyList() : Collections.unmodifiableCollection((Collection<?>)this.methods.values()));
            }
            return this.methodsView;
        }
        
        @Override
        public Optional<? extends IMethodInfo> getMethod(final String name, final String desc) {
            return (this.methods == null) ? Optional.empty() : Optional.ofNullable(this.methods.get(name + " " + desc));
        }
        
        @Override
        public String toString() {
            return this.getAccessLevel().toString() + ' ' + this.getName();
        }
        
        private class FieldInfo implements IFieldInfo
        {
            private final String name;
            private final String desc;
            private final Access access;
            
            public FieldInfo(final FieldNode node) {
                this.name = node.name;
                this.desc = node.desc;
                this.access = new Access(node.access);
            }
            
            public FieldInfo(final Field node) {
                this.name = node.getName();
                this.desc = Type.getType(node.getType()).getDescriptor();
                this.access = new Access(node.getModifiers());
            }
            
            @Override
            public int getAccess() {
                return this.access.getValue();
            }
            
            public Access getAccessLevel() {
                return this.access;
            }
            
            @Override
            public String getName() {
                return this.name;
            }
            
            @Override
            public String getDescriptor() {
                return this.desc;
            }
            
            @Override
            public String toString() {
                return this.getAccessLevel().toString() + ' ' + ClassInfo.this.getName() + '/' + this.getName() + ' ' + this.getDescriptor();
            }
        }
        
        private class MethodInfo implements IMethodInfo
        {
            private final String name;
            private final String desc;
            private final Access access;
            
            MethodInfo(final MethodNode node) {
                this.name = node.name;
                this.desc = node.desc;
                this.access = new Access(node.access);
            }
            
            MethodInfo(final Method node) {
                this.name = node.getName();
                this.desc = Type.getMethodDescriptor(node);
                this.access = new Access(node.getModifiers());
            }
            
            MethodInfo(final Constructor<?> node) {
                this.name = "<init>";
                this.desc = Type.getConstructorDescriptor(node);
                this.access = new Access(node.getModifiers());
            }
            
            @Override
            public int getAccess() {
                return this.access.getValue();
            }
            
            public Access getAccessLevel() {
                return this.access;
            }
            
            @Override
            public String getName() {
                return this.name;
            }
            
            @Override
            public String getDescriptor() {
                return this.desc;
            }
            
            @Override
            public String toString() {
                return this.getAccessLevel().toString() + ' ' + ClassInfo.this.getName() + '/' + this.getName() + this.getDescriptor();
            }
        }
    }
    
    private static class Access
    {
        private static final int[] ACC;
        private static final String[] NAME;
        private final int value;
        private String toString;
        
        private static void put(final int idx, final int acc, final String name) {
            Access.ACC[idx] = acc;
            Access.NAME[idx] = name;
        }
        
        public Access(final int value) {
            this.value = value;
        }
        
        public int getValue() {
            return this.value;
        }
        
        @Override
        public String toString() {
            if (this.toString == null) {
                final List<String> ret = new ArrayList<String>();
                for (int x = 0; x < Access.ACC.length; ++x) {
                    if ((this.value & Access.ACC[x]) != 0x0) {
                        ret.add(Access.NAME[x]);
                    }
                }
                if (ret.isEmpty()) {
                    this.toString = "default";
                }
                else {
                    this.toString = ret.stream().collect((Collector<? super Object, ?, String>)Collectors.joining(" "));
                }
            }
            return this.toString;
        }
        
        static {
            ACC = new int[23];
            NAME = new String[23];
            int idx = 0;
            put(idx++, 1, "public");
            put(idx++, 2, "private");
            put(idx++, 4, "protected");
            put(idx++, 8, "static");
            put(idx++, 16, "final");
            put(idx++, 32, "super");
            put(idx++, 32, "synchronized");
            put(idx++, 32, "open");
            put(idx++, 32, "transitive");
            put(idx++, 64, "volatile");
            put(idx++, 64, "bridge");
            put(idx++, 64, "static_phase");
            put(idx++, 128, "varargs");
            put(idx++, 128, "transient");
            put(idx++, 256, "native");
            put(idx++, 512, "interface");
            put(idx++, 1024, "abstract");
            put(idx++, 2048, "strict");
            put(idx++, 4096, "synthetic");
            put(idx++, 8192, "annotation");
            put(idx++, 16384, "enum");
            put(idx++, 32768, "mandated");
            put(idx++, 32768, "module");
        }
    }
}
