// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

import java.io.IOException;
import java.util.Iterator;
import java.io.BufferedWriter;
import java.nio.file.OpenOption;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;
import java.nio.file.Path;
import java.util.regex.Matcher;
import javax.annotation.Nullable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.regex.Pattern;
import java.util.Collection;
import java.util.Map;

class MappingFile implements IMappingFile
{
    private Map<String, MappingFile.Package> packages;
    private Collection<MappingFile.Package> packagesView;
    private Map<String, Cls> classes;
    private Collection<Cls> classesView;
    private Map<String, String> cache;
    static final Pattern DESC;
    
    MappingFile() {
        this.packages = new HashMap<String, MappingFile.Package>();
        this.packagesView = Collections.unmodifiableCollection((Collection<? extends MappingFile.Package>)this.packages.values());
        this.classes = new HashMap<String, Cls>();
        this.classesView = Collections.unmodifiableCollection((Collection<? extends Cls>)this.classes.values());
        this.cache = new ConcurrentHashMap<String, String>();
    }
    
    MappingFile(final NamedMappingFile source, final int from, final int to) {
        this.packages = new HashMap<String, MappingFile.Package>();
        this.packagesView = Collections.unmodifiableCollection((Collection<? extends MappingFile.Package>)this.packages.values());
        this.classes = new HashMap<String, Cls>();
        this.classesView = Collections.unmodifiableCollection((Collection<? extends Cls>)this.classes.values());
        this.cache = new ConcurrentHashMap<String, String>();
        source.getPackages().forEach(pkg -> this.addPackage(pkg.getName(from), pkg.getName(to), pkg.meta));
        source.getClasses().forEach(cls -> {
            final Cls c = this.addClass(cls.getName(from), cls.getName(to), cls.meta);
            cls.getFields().forEach(fld -> c.addField(fld.getName(from), fld.getName(to), fld.getDescriptor(from), fld.meta));
            cls.getMethods().forEach(mtd -> {
                final Cls.Method m = c.addMethod(mtd.getName(from), mtd.getDescriptor(from), mtd.getName(to), mtd.meta);
                mtd.getParameters().forEach(par -> m.addParameter(par.getIndex(), par.getName(from), par.getName(to), par.meta));
            });
        });
    }
    
    @Override
    public Collection<MappingFile.Package> getPackages() {
        return this.packagesView;
    }
    
    @Nullable
    public MappingFile.Package getPackage(final String original) {
        return this.packages.get(original);
    }
    
    private MappingFile.Package addPackage(final String original, final String mapped, final Map<String, String> metadata) {
        return this.packages.put(original, new MappingFile.Package(this, original, mapped, (Map)metadata));
    }
    
    @Override
    public Collection<Cls> getClasses() {
        return this.classesView;
    }
    
    @Nullable
    @Override
    public Cls getClass(final String original) {
        return this.classes.get(original);
    }
    
    private Cls addClass(final String original, final String mapped, final Map<String, String> metadata) {
        return retPut(this.classes, original, new Cls(original, mapped, metadata));
    }
    
    @Override
    public String remapPackage(final String pkg) {
        final MappingFile.Package ipkg = this.packages.get(pkg);
        return (ipkg == null) ? pkg : ipkg.getMapped();
    }
    
    @Override
    public String remapClass(final String cls) {
        String ret = this.cache.get(cls);
        if (ret == null) {
            final Cls _cls = this.classes.get(cls);
            if (_cls == null) {
                final int idx = cls.lastIndexOf(36);
                if (idx != -1) {
                    ret = this.remapClass(cls.substring(0, idx)) + '$' + cls.substring(idx + 1);
                }
                else {
                    ret = cls;
                }
            }
            else {
                ret = _cls.getMapped();
            }
            this.cache.put(cls, ret);
        }
        return ret;
    }
    
    @Override
    public String remapDescriptor(final String desc) {
        final Matcher matcher = MappingFile.DESC.matcher(desc);
        final StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buf, Matcher.quoteReplacement("L" + this.remapClass(matcher.group("cls")) + ";"));
        }
        matcher.appendTail(buf);
        return buf.toString();
    }
    
    @Override
    public void write(final Path path, final Format format, final boolean reversed) throws IOException {
        final List<String> lines = new ArrayList<String>();
        final Comparator<INode> sort = reversed ? ((a, b) -> a.getMapped().compareTo(b.getMapped())) : ((a, b) -> a.getOriginal().compareTo(b.getOriginal()));
        this.getPackages().stream().sorted((Comparator<? super MappingFile.Package>)sort).forEachOrdered(pkg -> {
            lines.add(pkg.write(format, reversed));
            InternalUtils.writeMeta(format, lines, InternalUtils.Element.PACKAGE, pkg.getMetadata());
            return;
        });
        this.getClasses().stream().sorted(sort).forEachOrdered(cls -> {
            lines.add(cls.write(format, reversed));
            InternalUtils.writeMeta(format, lines, InternalUtils.Element.CLASS, cls.getMetadata());
            cls.getFields().stream().sorted(sort).forEachOrdered(fld -> {
                lines.add(fld.write(format, reversed));
                InternalUtils.writeMeta(format, lines, InternalUtils.Element.FIELD, fld.getMetadata());
                return;
            });
            cls.getMethods().stream().sorted(sort).forEachOrdered(mtd -> {
                lines.add(mtd.write(format, reversed));
                InternalUtils.writeMeta(format, lines, InternalUtils.Element.METHOD, mtd.getMetadata());
                mtd.getParameters().stream().sorted((a, b) -> a.getIndex() - b.getIndex()).forEachOrdered(par -> {
                    lines.add(par.write(format, reversed));
                    InternalUtils.writeMeta(format, lines, InternalUtils.Element.PARAMETER, par.getMetadata());
                });
            });
            return;
        });
        lines.removeIf(e -> e == null);
        if (!format.isOrdered()) {
            final Comparator<String> linesort = (format == Format.SRG || format == Format.XSRG) ? InternalUtils::compareLines : ((o1, o2) -> o1.compareTo(o2));
            Collections.sort(lines, linesort);
        }
        if (format == Format.TINY1) {
            lines.add(0, "v1\tleft\tright");
        }
        else if (format == Format.TINY) {
            lines.add(0, "tiny\t2\t0\tleft\tright");
        }
        else if (format == Format.TSRG2) {
            lines.add(0, "tsrg2 left right");
        }
        Files.createDirectories(path.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        try (final BufferedWriter writer = Files.newBufferedWriter(path, new OpenOption[0])) {
            for (final String line : lines) {
                writer.write(line);
                writer.write(10);
            }
        }
    }
    
    @Override
    public MappingFile reverse() {
        final MappingFile ret = new MappingFile();
        this.getPackages().stream().forEach(pkg -> ret.addPackage(pkg.getMapped(), pkg.getOriginal(), pkg.getMetadata()));
        this.getClasses().stream().forEach(cls -> {
            final Cls c = ret.addClass(cls.getMapped(), cls.getOriginal(), cls.getMetadata());
            cls.getFields().stream().forEach(fld -> c.addField(fld.getMapped(), fld.getOriginal(), fld.getMappedDescriptor(), fld.getMetadata()));
            cls.getMethods().stream().forEach(mtd -> {
                final Cls.Method m = c.addMethod(mtd.getMapped(), mtd.getMappedDescriptor(), mtd.getOriginal(), mtd.getMetadata());
                mtd.getParameters().stream().forEach(par -> m.addParameter(par.getIndex(), par.getMapped(), par.getOriginal(), par.getMetadata()));
            });
            return;
        });
        return ret;
    }
    
    @Override
    public MappingFile rename(final IRenamer renamer) {
        final MappingFile ret = new MappingFile();
        this.getPackages().stream().forEach(pkg -> ret.addPackage(pkg.getOriginal(), renamer.rename((IPackage)pkg), pkg.getMetadata()));
        this.getClasses().stream().forEach(cls -> {
            final Cls c = ret.addClass(cls.getOriginal(), renamer.rename(cls), cls.getMetadata());
            cls.getFields().stream().forEach(fld -> c.addField(fld.getOriginal(), renamer.rename(fld), fld.getDescriptor(), fld.getMetadata()));
            cls.getMethods().stream().forEach(mtd -> {
                final Cls.Method m = c.addMethod(mtd.getOriginal(), mtd.getDescriptor(), renamer.rename(mtd), mtd.getMetadata());
                mtd.getParameters().stream().forEach(par -> m.addParameter(par.getIndex(), par.getOriginal(), renamer.rename((IParameter)par), par.getMetadata()));
            });
            return;
        });
        return ret;
    }
    
    @Override
    public MappingFile chain(final IMappingFile link) {
        return this.rename((IRenamer)new IRenamer() {
            @Override
            public String rename(final IPackage value) {
                return link.remapPackage(value.getMapped());
            }
            
            @Override
            public String rename(final IClass value) {
                return link.remapClass(value.getMapped());
            }
            
            @Override
            public String rename(final IField value) {
                final IClass cls = link.getClass(value.getParent().getMapped());
                return (cls == null) ? value.getMapped() : cls.remapField(value.getMapped());
            }
            
            @Override
            public String rename(final IMethod value) {
                final IClass cls = link.getClass(value.getParent().getMapped());
                return (cls == null) ? value.getMapped() : cls.remapMethod(value.getMapped(), value.getMappedDescriptor());
            }
            
            @Override
            public String rename(final IParameter value) {
                IMethod mtd = value.getParent();
                final IClass cls = link.getClass(mtd.getParent().getMapped());
                mtd = ((cls == null) ? null : cls.getMethod(mtd.getMapped(), mtd.getMappedDescriptor()));
                return (mtd == null) ? value.getMapped() : mtd.remapParameter(value.getIndex(), value.getMapped());
            }
        });
    }
    
    @Override
    public MappingFile merge(final IMappingFile other) {
        final MappingFile ret = new MappingFile();
        this.getPackages().stream().forEach(pkg -> ret.addPackage(pkg.getOriginal(), pkg.getMapped(), pkg.getMetadata()));
        this.getClasses().stream().forEach(cls -> copyClass(ret, cls));
        other.getPackages().stream().forEach(pkg -> {
            final MappingFile.Package existingPkg = ret.getPackage(pkg.getOriginal());
            if (existingPkg == null) {
                ret.addPackage(pkg.getOriginal(), pkg.getMapped(), pkg.getMetadata());
            }
            else {
                ret.addPackage(pkg.getOriginal(), existingPkg.getMapped(), mergeMetadata(existingPkg.getMetadata(), pkg.getMetadata()));
            }
            return;
        });
        other.getClasses().stream().forEach(cls -> {
            final Cls existingCls = ret.getClass(cls.getOriginal());
            if (existingCls == null) {
                copyClass(ret, cls);
                return;
            }
            else {
                final Cls newCls = ret.addClass(cls.getOriginal(), existingCls.getMapped(), mergeMetadata(existingCls.getMetadata(), cls.getMetadata()));
                newCls.methods.putAll(existingCls.methods);
                newCls.fields.putAll(existingCls.fields);
                cls.getFields().stream().forEach(fld -> {
                    final IField existingFld = existingCls.getField(fld.getOriginal());
                    if (existingFld == null) {
                        newCls.addField(fld.getOriginal(), fld.getMapped(), fld.getDescriptor(), fld.getMetadata());
                    }
                    else {
                        newCls.addField(fld.getOriginal(), existingFld.getMapped(), existingFld.getDescriptor(), mergeMetadata(existingFld.getMetadata(), fld.getMetadata()));
                    }
                    return;
                });
                cls.getMethods().stream().forEach(mtd -> {
                    final Cls.Method existingMtd = existingCls.getMethod(mtd.getOriginal(), mtd.getDescriptor());
                    if (existingMtd == null) {
                        copyMethod(newCls, mtd);
                    }
                    else {
                        final Cls.Method newMtd = newCls.addMethod(mtd.getOriginal(), existingMtd.getDescriptor(), existingMtd.getMapped(), mergeMetadata(existingMtd.getMetadata(), mtd.getMetadata()));
                        newMtd.params.putAll(existingMtd.params);
                        mtd.getParameters().stream().forEach(par -> {
                            final IParameter existingPar = existingMtd.getParameter(par.getIndex());
                            if (existingPar == null) {
                                newMtd.addParameter(par.getIndex(), par.getOriginal(), par.getMapped(), par.getMetadata());
                            }
                            else {
                                newMtd.addParameter(par.getIndex(), par.getOriginal(), existingPar.getMapped(), mergeMetadata(existingPar.getMetadata(), par.getMetadata()));
                            }
                        });
                    }
                });
                return;
            }
        });
        return ret;
    }
    
    private static void copyClass(final MappingFile ret, final IClass cls) {
        final Cls c = ret.addClass(cls.getOriginal(), cls.getMapped(), cls.getMetadata());
        cls.getFields().stream().forEach(fld -> c.addField(fld.getOriginal(), fld.getMapped(), fld.getDescriptor(), fld.getMetadata()));
        cls.getMethods().stream().forEach(mtd -> copyMethod(c, mtd));
    }
    
    private static void copyMethod(final Cls c, final IMethod mtd) {
        final Cls.Method m = c.addMethod(mtd.getOriginal(), mtd.getDescriptor(), mtd.getMapped(), mtd.getMetadata());
        mtd.getParameters().stream().forEach(par -> m.addParameter(par.getIndex(), par.getOriginal(), par.getMapped(), par.getMetadata()));
    }
    
    private static Map<String, String> mergeMetadata(final Map<String, String> base, final Map<String, String> extra) {
        final Map<String, String> merged = new HashMap<String, String>(base);
        for (final Map.Entry<String, String> entry : extra.entrySet()) {
            if (!merged.containsKey(entry.getKey())) {
                merged.put(entry.getKey(), entry.getValue());
            }
        }
        return merged;
    }
    
    private static <K, V> V retPut(final Map<K, V> map, final K key, final V value) {
        map.put(key, value);
        return value;
    }
    
    static {
        DESC = Pattern.compile("L(?<cls>[^;]+);");
    }
    
    abstract class Node implements INode
    {
        private final String original;
        private final String mapped;
        private final Map<String, String> metadata;
        
        protected Node(final String original, final String mapped, final Map<String, String> metadata) {
            this.original = original;
            this.mapped = mapped;
            this.metadata = (metadata.isEmpty() ? Collections.emptyMap() : Collections.unmodifiableMap((Map<? extends String, ? extends String>)metadata));
        }
        
        @Override
        public String getOriginal() {
            return this.original;
        }
        
        @Override
        public String getMapped() {
            return this.mapped;
        }
        
        @Override
        public Map<String, String> getMetadata() {
            return this.metadata;
        }
    }
    
    class Cls extends Node implements IClass
    {
        private Map<String, Field> fields;
        private Collection<Field> fieldsView;
        private Map<String, Method> methods;
        private Collection<Method> methodsView;
        
        protected Cls(final String original, final String mapped, final Map<String, String> metadata) {
            super(original, mapped, metadata);
            this.fields = new HashMap<String, Field>();
            this.fieldsView = Collections.unmodifiableCollection((Collection<? extends Field>)this.fields.values());
            this.methods = new HashMap<String, Method>();
            this.methodsView = Collections.unmodifiableCollection((Collection<? extends Method>)this.methods.values());
        }
        
        @Nullable
        @Override
        public String write(final Format format, final boolean reversed) {
            final String oName = reversed ? this.getMapped() : this.getOriginal();
            final String mName = reversed ? this.getOriginal() : this.getMapped();
            switch (MappingFile.MappingFile$2.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                case 1:
                case 2: {
                    return "CL: " + oName + ' ' + mName;
                }
                case 3:
                case 4:
                case 5: {
                    return oName + ' ' + mName;
                }
                case 6: {
                    return oName.replace('/', '.') + " -> " + mName.replace('/', '.') + ':';
                }
                case 7: {
                    return "CLASS\t" + oName + '\t' + mName;
                }
                case 8: {
                    return "c\t" + oName + '\t' + mName;
                }
                default: {
                    throw new UnsupportedOperationException("Unknown format: " + format);
                }
            }
        }
        
        @Override
        public Collection<Field> getFields() {
            return this.fieldsView;
        }
        
        @Nullable
        @Override
        public IField getField(final String name) {
            return this.fields.get(name);
        }
        
        @Override
        public String remapField(final String field) {
            final Field fld = this.fields.get(field);
            return (fld == null) ? field : fld.getMapped();
        }
        
        private Field addField(final String original, final String mapped, final String desc, final Map<String, String> metadata) {
            return (Field)retPut(this.fields, original, new Field(original, mapped, desc, (Map)metadata));
        }
        
        @Override
        public Collection<Method> getMethods() {
            return this.methodsView;
        }
        
        @Nullable
        @Override
        public Method getMethod(final String name, final String desc) {
            return this.methods.get(name + desc);
        }
        
        private Method addMethod(final String original, final String desc, final String mapped, final Map<String, String> metadata) {
            return (Method)retPut(this.methods, original + desc, new Method(original, desc, mapped, (Map)metadata));
        }
        
        @Override
        public String remapMethod(final String name, final String desc) {
            final Method mtd = this.methods.get(name + desc);
            return (mtd == null) ? name : mtd.getMapped();
        }
        
        @Override
        public String toString() {
            return this.write(Format.SRG, false);
        }
        
        class Field extends Node implements IField
        {
            private String desc;
            
            private Field(final String original, final String mapped, final String desc, final Map<String, String> metadata) {
                super(original, mapped, metadata);
                this.desc = desc;
            }
            
            @Override
            public String getDescriptor() {
                return this.desc;
            }
            
            @Override
            public String getMappedDescriptor() {
                return (this.desc == null) ? null : MappingFile.this.remapDescriptor(this.desc);
            }
            
            @Nullable
            @Override
            public String write(final Format format, final boolean reversed) {
                if (format != Format.TSRG2 && format.hasFieldTypes() && this.desc == null) {
                    throw new IllegalStateException("Can not write " + format.name() + " format, field is missing descriptor");
                }
                final String oOwner = reversed ? Cls.this.getMapped() : Cls.this.getOriginal();
                final String mOwner = reversed ? Cls.this.getOriginal() : Cls.this.getMapped();
                final String oName = reversed ? this.getMapped() : this.getOriginal();
                final String mName = reversed ? this.getOriginal() : this.getMapped();
                final String oDesc = reversed ? this.getMappedDescriptor() : this.getDescriptor();
                final String mDesc = reversed ? this.getDescriptor() : this.getMappedDescriptor();
                switch (MappingFile.MappingFile$2.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                    case 1: {
                        return "FD: " + oOwner + '/' + oName + ' ' + mOwner + '/' + mName + ((oDesc == null) ? "" : (" # " + oDesc + " " + mDesc));
                    }
                    case 2: {
                        return "FD: " + oOwner + '/' + oName + ((oDesc == null) ? "" : (' ' + oDesc)) + ' ' + mOwner + '/' + mName + ((mDesc == null) ? "" : (' ' + mDesc));
                    }
                    case 3: {
                        return oOwner + ' ' + oName + ' ' + mName;
                    }
                    case 4: {
                        return '\t' + oName + ' ' + mName;
                    }
                    case 5: {
                        return '\t' + oName + ((oDesc == null) ? "" : (' ' + oDesc)) + ' ' + mName;
                    }
                    case 6: {
                        return "    " + InternalUtils.toSource(oDesc) + ' ' + oName + " -> " + mName;
                    }
                    case 7: {
                        return "FIELD\t" + oOwner + '\t' + oDesc + '\t' + oName + '\t' + mName;
                    }
                    case 8: {
                        return "\tf\t" + oDesc + '\t' + oName + '\t' + mName;
                    }
                    default: {
                        throw new UnsupportedOperationException("Unknown format: " + format);
                    }
                }
            }
            
            @Override
            public String toString() {
                return this.write(Format.SRG, false);
            }
            
            @Override
            public Cls getParent() {
                return Cls.this;
            }
        }
        
        class Method extends Node implements IMethod
        {
            private final String desc;
            private final Map<Integer, Method.Parameter> params;
            private final Collection<Method.Parameter> paramsView;
            
            private Method(final String original, final String desc, final String mapped, final Map<String, String> metadata) {
                super(original, mapped, metadata);
                this.params = new HashMap<Integer, Method.Parameter>();
                this.paramsView = Collections.unmodifiableCollection((Collection<? extends Method.Parameter>)this.params.values());
                this.desc = desc;
            }
            
            @Override
            public String getDescriptor() {
                return this.desc;
            }
            
            @Override
            public String getMappedDescriptor() {
                return MappingFile.this.remapDescriptor(this.desc);
            }
            
            @Override
            public Collection<Method.Parameter> getParameters() {
                return this.paramsView;
            }
            
            private Method.Parameter addParameter(final int index, final String original, final String mapped, final Map<String, String> metadata) {
                return (Method.Parameter)retPut(this.params, index, new Method.Parameter(this, index, original, mapped, (Map)metadata));
            }
            
            @Nullable
            @Override
            public IParameter getParameter(final int index) {
                return (IParameter)this.params.get(index);
            }
            
            @Override
            public String remapParameter(final int index, final String name) {
                final Method.Parameter param = this.params.get(index);
                return (param == null) ? name : param.getMapped();
            }
            
            @Override
            public String write(final Format format, final boolean reversed) {
                final String oName = reversed ? this.getMapped() : this.getOriginal();
                final String mName = reversed ? this.getOriginal() : this.getMapped();
                final String oOwner = reversed ? Cls.this.getMapped() : Cls.this.getOriginal();
                final String mOwner = reversed ? Cls.this.getOriginal() : Cls.this.getMapped();
                final String oDesc = reversed ? this.getMappedDescriptor() : this.getDescriptor();
                final String mDesc = reversed ? this.getDescriptor() : this.getMappedDescriptor();
                switch (MappingFile.MappingFile$2.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                    case 1:
                    case 2: {
                        return "MD: " + oOwner + '/' + oName + ' ' + oDesc + ' ' + mOwner + '/' + mName + ' ' + mDesc;
                    }
                    case 3: {
                        return oOwner + ' ' + oName + ' ' + oDesc + ' ' + mName;
                    }
                    case 4:
                    case 5: {
                        return '\t' + oName + ' ' + oDesc + ' ' + mName;
                    }
                    case 7: {
                        return "METHOD\t" + oOwner + '\t' + oDesc + '\t' + oName + '\t' + mName;
                    }
                    case 8: {
                        return "\tm\t" + oDesc + '\t' + oName + '\t' + mName;
                    }
                    case 6: {
                        final int start = Integer.parseInt(this.getMetadata().getOrDefault("start_line", "0"));
                        final int end = Integer.parseInt(this.getMetadata().getOrDefault("end_line", "0"));
                        return "    " + ((start == 0 && end == 0) ? "" : (start + ":" + end + ":")) + InternalUtils.toSource(oName, oDesc) + " -> " + mName;
                    }
                    default: {
                        throw new UnsupportedOperationException("Unknown format: " + format);
                    }
                }
            }
            
            @Override
            public String toString() {
                return this.write(Format.SRG, false);
            }
            
            @Override
            public Cls getParent() {
                return Cls.this;
            }
        }
    }
}
