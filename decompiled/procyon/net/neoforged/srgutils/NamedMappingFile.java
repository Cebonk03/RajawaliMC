// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.srgutils;

import java.util.LinkedHashMap;
import javax.annotation.Nullable;
import java.util.stream.Stream;
import java.util.regex.Matcher;
import java.io.IOException;
import java.util.Iterator;
import java.io.BufferedWriter;
import java.nio.file.OpenOption;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.util.Comparator;
import java.util.ArrayList;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

class NamedMappingFile implements INamedMappingFile, IMappingBuilder
{
    private final List<String> names;
    private Map<String, Package> packages;
    private Map<String, Cls> classes;
    private Map<String, String[]> classCache;
    private Map<String, IMappingFile> mapCache;
    
    NamedMappingFile(final String... names) {
        this.packages = new HashMap<String, Package>();
        this.classes = new HashMap<String, Cls>();
        this.classCache = new ConcurrentHashMap<String, String[]>();
        this.mapCache = new ConcurrentHashMap<String, IMappingFile>();
        if (names == null || names.length < 2) {
            throw new IllegalArgumentException("Can not create Mapping file with less then two names");
        }
        this.names = Collections.unmodifiableList((List<? extends String>)Arrays.asList((T[])names));
    }
    
    private void ensureCount(final String... names) {
        if (names == null) {
            throw new IllegalArgumentException("Names can not be null");
        }
        if (names.length != this.names.size()) {
            throw new IllegalArgumentException("Invalid number of names, expected " + this.names.size() + " got " + names.length);
        }
    }
    
    @Override
    public List<String> getNames() {
        return this.names;
    }
    
    @Override
    public IMappingFile getMap(final String from, final String to) {
        final String key = from + "_to_" + to;
        return this.mapCache.computeIfAbsent(key, k -> {
            final int fromI = this.names.indexOf(from);
            final int toI = this.names.indexOf(to);
            if (fromI == -1 || toI == -1) {
                new IllegalArgumentException("Could not find mapping names: " + from + " / " + to);
                throw;
            }
            else {
                return new MappingFile(this, fromI, toI);
            }
        });
    }
    
    @Override
    public void write(final Path path, final IMappingFile.Format format, final String... order) throws IOException {
        if (order == null || order.length == 1) {
            throw new IllegalArgumentException("Invalid order, you must specify atleast 2 names");
        }
        if (!format.hasNames() && order.length > 2) {
            throw new IllegalArgumentException("Can not write " + order + " in " + format.name() + " format, it does not support headers");
        }
        final int[] indexes = new int[order.length];
        for (int x = 0; x < order.length; ++x) {
            indexes[x] = this.getNames().indexOf(order[x]);
            if (indexes[x] == -1) {
                throw new IllegalArgumentException("Invalid order: Missing \"" + order[x] + "\" name");
            }
        }
        final List<String> lines = new ArrayList<String>();
        final Comparator<Named> sort = (a, b) -> a.getName(indexes[0]).compareTo(b.getName(indexes[0]));
        this.getPackages().sorted(sort).forEachOrdered(pkg -> {
            final String pkgLine = pkg.write(format, indexes);
            lines.add(pkgLine);
            if (pkgLine != null) {
                InternalUtils.writeMeta(format, lines, InternalUtils.Element.PACKAGE, pkg.meta);
            }
            return;
        });
        this.getClasses().sorted(sort).forEachOrdered(cls -> {
            final String clsLine = cls.write(format, indexes);
            lines.add(clsLine);
            if (clsLine != null) {
                InternalUtils.writeMeta(format, lines, InternalUtils.Element.CLASS, cls.meta);
            }
            cls.getFields().sorted(sort).forEachOrdered(fld -> {
                final String fldLine = fld.write(format, indexes);
                lines.add(fldLine);
                if (fldLine != null) {
                    InternalUtils.writeMeta(format, lines, InternalUtils.Element.FIELD, fld.meta);
                }
                return;
            });
            cls.getMethods().sorted(sort).forEachOrdered(mtd -> {
                final String mtdLine = mtd.write(format, indexes);
                lines.add(mtdLine);
                if (mtdLine != null) {
                    InternalUtils.writeMeta(format, lines, InternalUtils.Element.METHOD, mtd.meta);
                }
                mtd.getParameters().sorted((a, b) -> a.getIndex() - b.getIndex()).forEachOrdered(par -> {
                    final String parLine = par.write(format, indexes);
                    lines.add(parLine);
                    if (parLine != null) {
                        InternalUtils.writeMeta(format, lines, InternalUtils.Element.PARAMETER, par.meta);
                    }
                });
            });
            return;
        });
        lines.removeIf(e -> e == null);
        if (!format.isOrdered()) {
            final Comparator<String> linesort = (format == IMappingFile.Format.SRG || format == IMappingFile.Format.XSRG) ? InternalUtils::compareLines : ((o1, o2) -> o1.compareTo(o2));
            Collections.sort(lines, linesort);
        }
        if (format == IMappingFile.Format.TINY1 || format == IMappingFile.Format.TINY) {
            final StringBuilder buf = new StringBuilder();
            buf.append((format == IMappingFile.Format.TINY) ? "tiny\t2\t0" : "v1");
            for (final String name : order) {
                buf.append('\t').append(name);
            }
            lines.add(0, buf.toString());
        }
        else if (format == IMappingFile.Format.TSRG2) {
            final StringBuilder buf = new StringBuilder();
            buf.append("tsrg2");
            for (final String name : order) {
                buf.append(' ').append(name);
            }
            lines.add(0, buf.toString());
        }
        Files.createDirectories(path.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        try (final BufferedWriter writer = Files.newBufferedWriter(path, new OpenOption[0])) {
            for (final String line : lines) {
                writer.write(line);
                writer.write(10);
            }
        }
    }
    
    private static <K, V> V retPut(final Map<K, V> map, final K key, final V value) {
        map.put(key, value);
        return value;
    }
    
    private String remapClass(final int index, final String cls) {
        final String[] ret = this.remapClass(cls);
        return ret[(ret.length == 1) ? 0 : index];
    }
    
    private String[] remapClass(final String cls) {
        String[] ret = this.classCache.get(cls);
        if (ret == null) {
            final Cls _cls = this.classes.get(cls);
            if (_cls == null) {
                final int idx = cls.lastIndexOf(36);
                if (idx != -1) {
                    final String[] parent = this.remapClass(cls.substring(0, idx));
                    ret = new String[parent.length];
                    for (int x = 0; x < ret.length; ++x) {
                        ret[x] = parent[x] + '$' + cls.substring(idx + 1);
                    }
                }
                else {
                    ret = new String[] { cls };
                }
            }
            else {
                ret = _cls.getNames();
            }
            this.classCache.put(cls, ret);
        }
        return ret;
    }
    
    private String remapDescriptor(final int index, final String desc) {
        final Matcher matcher = MappingFile.DESC.matcher(desc);
        final StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            matcher.appendReplacement(buf, Matcher.quoteReplacement("L" + this.remapClass(index, matcher.group("cls")) + ";"));
        }
        matcher.appendTail(buf);
        return buf.toString();
    }
    
    Stream<Package> getPackages() {
        return this.packages.values().stream();
    }
    
    Stream<Cls> getClasses() {
        return this.classes.values().stream();
    }
    
    @Override
    public Package addPackage(final String... names) {
        this.ensureCount(names);
        return retPut(this.packages, names[0], new Package(names));
    }
    
    @Override
    public Cls addClass(final String... names) {
        this.ensureCount(names);
        return retPut(this.classes, names[0], new Cls(names));
    }
    
    @Override
    public INamedMappingFile build() {
        return this;
    }
    
    @Nullable
    Cls getClass(final String name) {
        return this.classes.get(name);
    }
    
    abstract class Named
    {
        private final String[] names;
        
        Named(final String... names) {
            this.names = names;
        }
        
        public String getName(final int index) {
            return this.names[index];
        }
        
        String[] getNames() {
            return this.names;
        }
        
        protected String getNames(final int... order) {
            final StringBuilder ret = new StringBuilder();
            for (final int index : order) {
                ret.append('\t').append(this.getName(index));
            }
            return ret.toString();
        }
        
        abstract String write(final IMappingFile.Format p0, final int... p1);
    }
    
    class Package extends Named implements IPackage
    {
        final Map<String, String> meta;
        
        Package(final String... names) {
            super(names);
            this.meta = new LinkedHashMap<String, String>();
        }
        
        @Override
        String write(final IMappingFile.Format format, final int... order) {
            switch (NamedMappingFile.NamedMappingFile$1.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                case 1:
                case 2: {
                    return "PK: " + this.getName(order[0]) + ' ' + this.getName(order[1]);
                }
                case 3:
                case 4: {
                    return this.getName(order[0]) + "/ " + this.getName(order[1]) + '/';
                }
                case 5: {
                    return this.getTsrg2(order);
                }
                case 6:
                case 7:
                case 8: {
                    return null;
                }
                default: {
                    throw new UnsupportedOperationException("Unknown format: " + format);
                }
            }
        }
        
        private String getTsrg2(final int... order) {
            final StringBuilder ret = new StringBuilder();
            for (int x = 0; x < order.length; ++x) {
                ret.append(this.getName(order[x])).append('/');
                if (x != order.length - 1) {
                    ret.append(' ');
                }
            }
            return ret.toString();
        }
        
        @Override
        public IPackage meta(final String key, final String value) {
            this.meta.put(key, value);
            return this;
        }
        
        @Override
        public IMappingBuilder build() {
            return NamedMappingFile.this;
        }
    }
    
    class Cls extends Named implements IClass
    {
        private final Map<String, Field> fields;
        private final Map<String, Method> methods;
        final Map<String, String> meta;
        final /* synthetic */ NamedMappingFile this$0;
        
        Cls(final String... name) {
            super(name);
            this.fields = new HashMap<String, Field>();
            this.methods = new HashMap<String, Method>();
            this.meta = new LinkedHashMap<String, String>();
        }
        
        Stream<Field> getFields() {
            return this.fields.values().stream();
        }
        
        Stream<Method> getMethods() {
            return this.methods.values().stream();
        }
        
        @Override
        public Field field(final String... names) {
            NamedMappingFile.this.ensureCount(names);
            return (Field)retPut(this.fields, names[0], new Field(names));
        }
        
        @Override
        public Method method(final String desc, final String... names) {
            NamedMappingFile.this.ensureCount(names);
            return (Method)retPut(this.methods, names[0] + desc, new Method(desc, names));
        }
        
        @Override
        public IClass meta(final String key, final String value) {
            this.meta.put(key, value);
            return this;
        }
        
        @Override
        public IMappingBuilder build() {
            return NamedMappingFile.this;
        }
        
        @Override
        String write(final IMappingFile.Format format, final int... order) {
            switch (NamedMappingFile.NamedMappingFile$1.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                case 1:
                case 2: {
                    return "CL: " + this.getName(order[0]) + ' ' + this.getName(order[1]);
                }
                case 3:
                case 4: {
                    return this.getName(order[0]) + ' ' + this.getName(order[1]);
                }
                case 5: {
                    return this.getTsrg2(order);
                }
                case 6: {
                    return this.getName(order[0]).replace('/', '.') + " -> " + this.getName(order[1]).replace('/', '.') + ':';
                }
                case 7: {
                    return "CLASS" + this.getNames(order);
                }
                case 8: {
                    return "c" + this.getNames(order);
                }
                default: {
                    throw new UnsupportedOperationException("Unknown format: " + format);
                }
            }
        }
        
        private String getTsrg2(final int... order) {
            final StringBuilder ret = new StringBuilder();
            for (int x = 0; x < order.length; ++x) {
                ret.append(this.getName(order[x]));
                if (x != order.length - 1) {
                    ret.append(' ');
                }
            }
            return ret.toString();
        }
        
        class Field extends Named implements IField
        {
            @Nullable
            private String desc;
            final Map<String, String> meta;
            
            Field(final String... names) {
                Cls.this.this$0.super(names);
                this.meta = new LinkedHashMap<String, String>();
            }
            
            public String getDescriptor(final int index) {
                return (this.desc == null) ? null : ((index == 0) ? this.desc : NamedMappingFile.this.remapDescriptor(index, this.desc));
            }
            
            @Override
            public IField descriptor(final String value) {
                this.desc = value;
                return this;
            }
            
            @Override
            public IField meta(final String key, final String value) {
                this.meta.put(key, value);
                return this;
            }
            
            @Override
            public IClass build() {
                return Cls.this;
            }
            
            @Override
            String write(final IMappingFile.Format format, final int... order) {
                switch (NamedMappingFile.NamedMappingFile$1.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                    case 1: {
                        return "FD: " + Cls.this.getName(order[0]) + '/' + this.getName(order[0]) + ' ' + Cls.this.getName(order[1]) + '/' + this.getName(order[1]) + ((this.desc == null) ? "" : (this.getDescriptor(order[0]) + ' ' + this.getDescriptor(order[1])));
                    }
                    case 2: {
                        return "FD: " + Cls.this.getName(order[0]) + '/' + this.getName(order[0]) + ((this.desc == null) ? "" : this.getDescriptor(order[0])) + ' ' + Cls.this.getName(order[1]) + '/' + this.getName(order[1]) + ((this.desc == null) ? "" : this.getDescriptor(order[1]));
                    }
                    case 3: {
                        return Cls.this.getName(order[0]) + ' ' + this.getName(order[0]) + ' ' + this.getName(order[1]);
                    }
                    case 4: {
                        return '\t' + this.getName(order[0]) + ' ' + this.getName(order[1]);
                    }
                    case 5: {
                        return this.getTsrg2(order);
                    }
                    case 6: {
                        return "    " + InternalUtils.toSource(this.getDescriptor(order[0])) + ' ' + this.getName(order[0]) + " -> " + this.getName(order[1]);
                    }
                    case 7: {
                        return "FIELD\t" + Cls.this.getName(order[0]) + '\t' + this.getDescriptor(order[0]) + this.getNames(order);
                    }
                    case 8: {
                        return "\tf\t" + this.getDescriptor(order[0]) + this.getNames(order);
                    }
                    default: {
                        throw new UnsupportedOperationException("Unknown format: " + format);
                    }
                }
            }
            
            private String getTsrg2(final int... order) {
                final StringBuilder ret = new StringBuilder().append('\t');
                for (int x = 0; x < order.length; ++x) {
                    ret.append(this.getName(order[x]));
                    if (x == 0 && this.getDescriptor(order[x]) != null) {
                        ret.append(' ').append(this.getDescriptor(order[x]));
                    }
                    if (x != order.length - 1) {
                        ret.append(' ');
                    }
                }
                return ret.toString();
            }
        }
        
        class Method extends Named implements IMethod
        {
            private final String desc;
            private final Map<Integer, Parameter> params;
            final Map<String, String> meta;
            final /* synthetic */ Cls this$1;
            
            Method(final String desc, final String... names) {
                Cls.this.this$0.super(names);
                this.params = new HashMap<Integer, Parameter>();
                this.meta = new LinkedHashMap<String, String>();
                this.desc = desc;
            }
            
            @Override
            public IParameter parameter(final int index, final String... names) {
                NamedMappingFile.this.ensureCount(names);
                return (IParameter)retPut(this.params, index, new Parameter(index, names));
            }
            
            @Override
            public IMethod meta(final String key, final String value) {
                this.meta.put(key, value);
                return this;
            }
            
            @Override
            public IClass build() {
                return Cls.this;
            }
            
            public String getDescriptor(final int index) {
                return (index == 0) ? this.desc : NamedMappingFile.this.remapDescriptor(index, this.desc);
            }
            
            Stream<Parameter> getParameters() {
                return this.params.values().stream();
            }
            
            @Override
            String write(final IMappingFile.Format format, final int... order) {
                final String oOwner = Cls.this.getName(order[0]);
                final String oName = this.getName(order[0]);
                final String mName = this.getName(order[1]);
                final String oDesc = this.getDescriptor(order[0]);
                switch (NamedMappingFile.NamedMappingFile$1.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                    case 1:
                    case 2: {
                        return "MD: " + oOwner + '/' + oName + ' ' + oDesc + ' ' + Cls.this.getName(order[1]) + '/' + mName + ' ' + this.getDescriptor(order[1]);
                    }
                    case 3: {
                        return oOwner + ' ' + oName + ' ' + oDesc + ' ' + mName;
                    }
                    case 4: {
                        return '\t' + oName + ' ' + oDesc + ' ' + mName;
                    }
                    case 5: {
                        return this.getTsrg2(order);
                    }
                    case 7: {
                        return "METHOD\t" + oOwner + '\t' + oDesc + this.getNames(order);
                    }
                    case 8: {
                        return "\tm\t" + oDesc + this.getNames(order);
                    }
                    case 6: {
                        final int start = Integer.parseInt(this.meta.getOrDefault("start_line", "0"));
                        final int end = Integer.parseInt(this.meta.getOrDefault("end_line", "0"));
                        return "    " + ((start == 0 && end == 0) ? "" : (start + ":" + end + ":")) + InternalUtils.toSource(oName, oDesc) + " -> " + mName;
                    }
                    default: {
                        throw new UnsupportedOperationException("Unknown format: " + format);
                    }
                }
            }
            
            private String getTsrg2(final int... order) {
                final StringBuilder ret = new StringBuilder().append('\t');
                for (int x = 0; x < order.length; ++x) {
                    ret.append(this.getName(order[x]));
                    if (x == 0 && this.getDescriptor(order[x]) != null) {
                        ret.append(' ').append(this.getDescriptor(order[x]));
                    }
                    if (x != order.length - 1) {
                        ret.append(' ');
                    }
                }
                return ret.toString();
            }
            
            class Parameter extends Named implements IParameter
            {
                private final int index;
                final Map<String, String> meta;
                
                Parameter(final int index, final String... names) {
                    Method.this.this$1.this$0.super(names);
                    this.meta = new LinkedHashMap<String, String>();
                    this.index = index;
                }
                
                public int getIndex() {
                    return this.index;
                }
                
                @Override
                String write(final IMappingFile.Format format, final int... order) {
                    switch (NamedMappingFile.NamedMappingFile$1.$SwitchMap$net$neoforged$srgutils$IMappingFile$Format[format.ordinal()]) {
                        case 1:
                        case 2:
                        case 3:
                        case 4:
                        case 6:
                        case 7: {
                            return null;
                        }
                        case 8: {
                            return "\t\tp\t" + this.getIndex() + this.getNames(order);
                        }
                        case 5: {
                            return this.getTsrg2(order);
                        }
                        default: {
                            throw new UnsupportedOperationException("Unknown format: " + format);
                        }
                    }
                }
                
                private String getTsrg2(final int... order) {
                    final StringBuilder ret = new StringBuilder().append("\t\t").append(this.getIndex());
                    for (int x = 0; x < order.length; ++x) {
                        ret.append(' ').append(this.getName(order[x]));
                    }
                    return ret.toString();
                }
                
                @Override
                public IParameter meta(final String key, final String value) {
                    this.meta.put(key, value);
                    return this;
                }
                
                @Override
                public IMethod build() {
                    return Method.this;
                }
            }
        }
    }
}
