// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Collection;
import java.util.List;
import org.objectweb.asm.Handle;
import java.util.stream.Stream;
import org.objectweb.asm.Type;
import java.util.function.Function;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.Optional;
import java.util.Map;
import net.neoforged.srgutils.IMappingFile;
import net.neoforged.art.api.ClassProvider;
import org.objectweb.asm.commons.Remapper;

class EnhancedRemapper extends Remapper
{
    private final ClassProvider classProvider;
    private final IMappingFile map;
    private final Map<String, Optional<MClass>> resolved;
    private final Consumer<String> log;
    
    public EnhancedRemapper(final ClassProvider classProvider, final IMappingFile map, final Consumer<String> log) {
        this.resolved = new ConcurrentHashMap<String, Optional<MClass>>();
        this.classProvider = classProvider;
        this.map = map;
        this.log = log;
    }
    
    @Override
    public String mapModuleName(final String name) {
        return name;
    }
    
    @Override
    public String mapAnnotationAttributeName(final String descriptor, final String name) {
        return name;
    }
    
    @Override
    public String mapInvokeDynamicMethodName(final String name, final String descriptor) {
        return name;
    }
    
    @Override
    public String mapMethodName(final String owner, final String name, final String descriptor) {
        return this.getClass(owner).flatMap(c -> c.getMethod(name, descriptor)).map((Function<? super Object, ? extends String>)MClass.MMethod::getMapped).orElse(name);
    }
    
    @Override
    public String mapRecordComponentName(final String owner, final String name, final String descriptor) {
        return this.mapFieldName(owner, name, descriptor);
    }
    
    @Override
    public String mapFieldName(final String owner, final String name, final String descriptor) {
        return this.getClass(owner).flatMap(c -> c.getField(name, descriptor)).map((Function<? super Object, ? extends String>)MClass.MField::getMapped).orElse(name);
    }
    
    public Optional<String> mapJavadocMember(final String owner, final String name, final int paramCount) {
        return this.findMethod(owner, name, paramCount).map(method -> method.getMapped() + JavadoctorRemapper.getJavadocDesc(Type.getMethodType(this.mapMethodDesc(method.getDescriptor()))));
    }
    
    private Optional<MClass.MMethod> findMethod(final String owner, final String name, final int paramCount) {
        return stream(this.getClass(owner)).flatMap(c -> c.getMethods().stream().flatMap((Function<? super Optional<MClass.MMethod>, ? extends Stream<?>>)EnhancedRemapper::stream)).filter(m -> m.getName().equals(name) && Type.getMethodType(m.getDescriptor()).getArgumentTypes().length == paramCount).findFirst();
    }
    
    @Override
    public String mapPackageName(final String name) {
        return this.map.remapPackage(name);
    }
    
    @Override
    public String map(final String name) {
        return this.getClass(name).map((Function<? super MClass, ? extends String>)MClass::getMapped).orElse(this.map.remapClass(name));
    }
    
    public String mapParameterName(final String owner, final String methodName, final String methodDescriptor, final int index, final String paramName) {
        return this.getClass(owner).flatMap(c -> c.getMethod(methodName, methodDescriptor)).map(m -> m.mapParameter(index, paramName)).orElse(paramName);
    }
    
    @Override
    public Object mapValue(final Object value) {
        if (value instanceof Handle) {
            final Handle handle = (Handle)value;
            final boolean isFieldHandle = handle.getTag() <= 4;
            return new Handle(handle.getTag(), this.mapType(handle.getOwner()), isFieldHandle ? this.mapFieldName(handle.getOwner(), handle.getName(), handle.getDesc()) : this.mapMethodName(handle.getOwner(), handle.getName(), handle.getDesc()), isFieldHandle ? this.mapDesc(handle.getDesc()) : this.mapMethodDesc(handle.getDesc()), handle.isInterface());
        }
        return super.mapValue(value);
    }
    
    private Optional<MClass> getClass(final String cls) {
        if (cls == null || cls.charAt(0) == '[') {
            return Optional.empty();
        }
        Optional<MClass> ret = this.resolved.get(cls);
        if (ret == null) {
            synchronized (cls.intern()) {
                ret = this.resolved.get(cls);
                if (ret == null) {
                    ret = this.computeClass(cls);
                    this.resolved.put(cls, ret);
                }
            }
        }
        return ret;
    }
    
    private ClassProvider getClassProvider() {
        return this.classProvider;
    }
    
    private IMappingFile getMap() {
        return this.map;
    }
    
    private Optional<MClass> computeClass(final String cls) {
        final Optional<? extends ClassProvider.IClassInfo> icls = this.getClassProvider().getClass(cls);
        final IMappingFile.IClass mcls = this.map.getClass(cls);
        if (!icls.isPresent() && mcls == null) {
            return Optional.empty();
        }
        return Optional.of(new MClass((ClassProvider.IClassInfo)icls.orElse(null), mcls));
    }
    
    private static <T> Stream<T> stream(final Optional<T> optional) {
        return optional.isPresent() ? Stream.of(optional.get()) : Stream.empty();
    }
    
    private class MClass
    {
        private final ClassProvider.IClassInfo icls;
        private final IMappingFile.IClass mcls;
        private final String mappedName;
        private final List<MClass> parents;
        private final Map<String, Optional<MField>> fields;
        private final Collection<Optional<MField>> fieldsView;
        private final Map<String, Optional<MMethod>> methods;
        private final Collection<Optional<MMethod>> methodsView;
        
        MClass(final ClassProvider.IClassInfo icls, final IMappingFile.IClass mcls) {
            this.fields = new ConcurrentHashMap<String, Optional<MField>>();
            this.fieldsView = Collections.unmodifiableCollection((Collection<? extends Optional<MField>>)this.fields.values());
            this.methods = new ConcurrentHashMap<String, Optional<MMethod>>();
            this.methodsView = Collections.unmodifiableCollection((Collection<? extends Optional<MMethod>>)this.methods.values());
            if (icls == null && mcls == null) {
                throw new IllegalArgumentException("Can't pass in both nulls..");
            }
            this.icls = icls;
            this.mappedName = (((this.mcls = mcls) == null) ? EnhancedRemapper.this.getMap().remapClass(icls.getName()) : mcls.getMapped());
            if (icls != null) {
                final List<MClass> parents = new ArrayList<MClass>();
                EnhancedRemapper.this.getClass(icls.getSuper()).ifPresent(parents::add);
                icls.getInterfaces().stream().map(x$0 -> rec$.getClass(x$0)).forEach(o -> o.ifPresent(parents::add));
                this.parents = Collections.unmodifiableList((List<? extends MClass>)parents);
                icls.getFields().stream().map(f -> {
                    new MField(f, (mcls == null) ? null : mcls.getField(f.getName()));
                    return;
                }).forEach(f -> {
                    final Optional<MField> optional = this.fields.put(f.getKey(), Optional.of(f));
                    return;
                });
                icls.getMethods().stream().map(m -> {
                    new MMethod(m, (mcls == null) ? null : mcls.getMethod(m.getName(), m.getDescriptor()));
                    return;
                }).forEach(m -> {
                    final Optional<MMethod> optional2 = this.methods.put(m.getKey(), Optional.of(m));
                    return;
                });
            }
            else {
                this.parents = Collections.emptyList();
                mcls.getFields().stream().map(f -> new MField(null, f)).forEach(f -> {
                    final Optional<MField> optional3 = this.fields.put(f.getKey(), Optional.of(f));
                    return;
                });
                mcls.getMethods().stream().map(m -> new MMethod(null, m)).forEach(m -> {
                    final Optional<MMethod> optional4 = this.methods.put(m.getKey(), Optional.of(m));
                    return;
                });
            }
            for (final MClass parentCls : this.parents) {
                for (final Optional<MField> fldOpt : parentCls.getFields()) {
                    if (!fldOpt.isPresent()) {
                        continue;
                    }
                    final MField fld = fldOpt.get();
                    final Optional<MField> existing = this.fields.get(fld.getKey());
                    if (existing != null && existing.isPresent()) {
                        continue;
                    }
                    this.fields.put(fld.getKey(), fldOpt);
                }
                for (final Optional<MMethod> mtdOpt : parentCls.getMethods()) {
                    if (!mtdOpt.isPresent()) {
                        continue;
                    }
                    final MMethod mtd = mtdOpt.get();
                    if (parentCls.isInterface() && !mtd.isInterfaceInheritable()) {
                        continue;
                    }
                    final Optional<MMethod> existingOpt = this.methods.get(mtd.getKey());
                    if (existingOpt == null || !existingOpt.isPresent()) {
                        this.methods.put(mtd.getKey(), mtdOpt);
                    }
                    else {
                        final MMethod existing2 = existingOpt.get();
                        if (!existing2.hasMapping() && !existing2.getName().equals(mtd.getMapped())) {
                            if (!existing2.getMapped().equals(mtd.getMapped())) {
                                EnhancedRemapper.this.log.accept("Conflicting propagated mapping for " + existing2 + " from " + mtd + ": " + existing2.getMapped() + " -> " + mtd.getMapped());
                            }
                            existing2.setMapped(mtd.getMapped());
                        }
                        else {
                            if (mtd.hasMapping() || mtd.getName().equals(existing2.getMapped())) {
                                continue;
                            }
                            if (!mtd.getMapped().equals(existing2.getMapped())) {
                                EnhancedRemapper.this.log.accept("Conflicting propagated mapping for " + mtd + " from " + existing2 + ": " + mtd.getMapped() + " -> " + existing2.getMapped());
                            }
                            mtd.setMapped(existing2.getMapped());
                        }
                    }
                }
            }
        }
        
        public String getName() {
            return (this.icls != null) ? this.icls.getName() : this.mcls.getOriginal();
        }
        
        public String getMapped() {
            return this.mappedName;
        }
        
        public int getAccess() {
            if (this.icls == null) {
                return 2;
            }
            return this.icls.getAccess();
        }
        
        public boolean isInterface() {
            return (this.getAccess() & 0x200) != 0x0;
        }
        
        public Collection<Optional<MField>> getFields() {
            return this.fieldsView;
        }
        
        public Optional<MField> getField(final String name, @Nullable final String desc) {
            if (desc == null) {
                return this.fields.computeIfAbsent(name, k -> Optional.empty());
            }
            Optional<MField> ret = this.fields.get(name + desc);
            if (ret == null) {
                ret = this.getField(name, null);
                this.fields.put(name + desc, ret);
            }
            return ret;
        }
        
        public Collection<Optional<MMethod>> getMethods() {
            return this.methodsView;
        }
        
        public Optional<MMethod> getMethod(final String name, final String desc) {
            return this.methods.computeIfAbsent(name + desc, k -> Optional.empty());
        }
        
        @Override
        public String toString() {
            return this.getName();
        }
        
        public class MField
        {
            private final ClassProvider.IFieldInfo ifld;
            private final IMappingFile.IField mfld;
            private final String mappedName;
            private final String key;
            
            MField(final ClassProvider.IFieldInfo ifld, final IMappingFile.IField mfld) {
                this.ifld = ifld;
                this.mfld = mfld;
                this.mappedName = ((mfld == null) ? ifld.getName() : mfld.getMapped());
                this.key = ((this.getDescriptor() == null) ? this.getName() : (this.getName() + this.getDescriptor()));
            }
            
            public String getName() {
                return (this.ifld != null) ? this.ifld.getName() : this.mfld.getOriginal();
            }
            
            public String getDescriptor() {
                return (this.ifld != null) ? this.ifld.getDescriptor() : this.mfld.getDescriptor();
            }
            
            public String getMapped() {
                return this.mappedName;
            }
            
            public String getKey() {
                return this.key;
            }
            
            @Override
            public String toString() {
                return MClass.this.getName() + '/' + this.getName() + ' ' + this.getDescriptor();
            }
        }
        
        public class MMethod
        {
            private final ClassProvider.IMethodInfo imtd;
            private final IMappingFile.IMethod mmtd;
            private String mappedName;
            private final String[] params;
            private final String key;
            
            MMethod(final ClassProvider.IMethodInfo imtd, final IMappingFile.IMethod mmtd) {
                this.imtd = imtd;
                this.mmtd = mmtd;
                if (mmtd != null && !mmtd.getDescriptor().contains("()")) {
                    final List<String> tmp = new ArrayList<String>();
                    if ((imtd.getAccess() & 0x8) == 0x0) {
                        tmp.add("this");
                    }
                    final Type[] args = Type.getArgumentTypes(mmtd.getDescriptor());
                    for (int x = 0; x < args.length; ++x) {
                        final String name = mmtd.remapParameter(x, null);
                        tmp.add(name);
                        if (args[x].getSize() == 2) {
                            tmp.add(name);
                        }
                    }
                    this.params = tmp.toArray(new String[tmp.size()]);
                }
                else {
                    this.params = null;
                }
                this.key = this.getName() + this.getDescriptor();
            }
            
            public String getName() {
                return (this.imtd != null) ? this.imtd.getName() : this.mmtd.getOriginal();
            }
            
            public String getDescriptor() {
                return (this.imtd != null) ? this.imtd.getDescriptor() : this.mmtd.getDescriptor();
            }
            
            public String getMapped() {
                return (this.mappedName == null) ? ((this.mmtd == null) ? this.getName() : this.mmtd.getMapped()) : this.mappedName;
            }
            
            public String getKey() {
                return this.key;
            }
            
            public void setMapped(final String name) {
                this.mappedName = name;
            }
            
            public boolean hasMapping() {
                return this.mmtd != null;
            }
            
            public int getAccess() {
                if (this.imtd == null) {
                    return 2;
                }
                return this.imtd.getAccess();
            }
            
            public boolean isInterfaceInheritable() {
                return (this.getAccess() & 0xA) == 0x0;
            }
            
            public String mapParameter(final int index, final String name) {
                return (this.params != null && index >= 0 && index < this.params.length) ? this.params[index] : name;
            }
            
            @Override
            public String toString() {
                return MClass.this.getName() + '/' + this.getName() + this.getDescriptor();
            }
        }
    }
}
