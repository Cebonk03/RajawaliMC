// 
// Decompiled by Procyon v0.6.0
// 

package net.neoforged.art.internal;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Stream;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.zip.ZipOutputStream;
import java.io.BufferedOutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.Comparator;
import java.util.HashSet;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import java.util.Collection;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.ArrayList;
import java.util.Objects;
import java.io.IOException;
import net.neoforged.cliutils.JarUtils;
import java.util.Collections;
import java.util.function.Consumer;
import net.neoforged.art.api.ClassProvider;
import net.neoforged.art.api.Transformer;
import java.io.File;
import java.util.List;
import net.neoforged.cliutils.progress.ProgressReporter;
import net.neoforged.art.api.Renamer;

public class RenamerImpl implements Renamer
{
    private static final ProgressReporter PROGRESS;
    static final int MAX_ASM_VERSION = 589824;
    private static final String MANIFEST_NAME = "META-INF/MANIFEST.MF";
    private final List<File> libraries;
    private final List<Transformer> transformers;
    private final SortedClassProvider sortedClassProvider;
    private final List<ClassProvider> classProviders;
    private final int threads;
    private final Consumer<String> logger;
    private final Consumer<String> debug;
    private boolean setup;
    private ClassProvider libraryClasses;
    
    RenamerImpl(final List<File> libraries, final List<Transformer> transformers, final SortedClassProvider sortedClassProvider, final List<ClassProvider> classProviders, final int threads, final Consumer<String> logger, final Consumer<String> debug) {
        this.setup = false;
        this.libraries = libraries;
        this.transformers = transformers;
        this.sortedClassProvider = sortedClassProvider;
        this.classProviders = Collections.unmodifiableList((List<? extends ClassProvider>)classProviders);
        this.threads = threads;
        this.logger = logger;
        this.debug = debug;
    }
    
    private void setup() {
        if (this.setup) {
            return;
        }
        this.setup = true;
        final ClassProvider.Builder libraryClassesBuilder = ClassProvider.builder().shouldCacheAll(true);
        this.logger.accept("Adding Libraries to Inheritance");
        this.libraries.forEach(f -> libraryClassesBuilder.addLibrary(f.toPath()));
        this.libraryClasses = libraryClassesBuilder.build();
    }
    
    @Override
    public void run(final File input, final File output) {
        this.run(input, output, false);
    }
    
    public void run(File input, File output, final boolean remappingSelf) {
        if (!this.setup) {
            this.setup();
        }
        if (Boolean.getBoolean("net.neoforged.progressmanager.enabled")) {
            try {
                RenamerImpl.PROGRESS.setMaxProgress(JarUtils.getFileCountInZip(input));
            }
            catch (final IOException e) {
                this.logger.accept("Failed to read zip file count: " + String.valueOf(e));
            }
        }
        input = Objects.requireNonNull(input).getAbsoluteFile();
        output = Objects.requireNonNull(output).getAbsoluteFile();
        if (!input.exists()) {
            throw new IllegalArgumentException("Input file not found: " + input.getAbsolutePath());
        }
        this.logger.accept("Reading Input: " + input.getAbsolutePath());
        RenamerImpl.PROGRESS.setStep("Reading input jar");
        final List<Transformer.Entry> oldEntries = new ArrayList<Transformer.Entry>();
        try (final ZipFile in = new ZipFile(input)) {
            int amount = 0;
            final Enumeration<? extends ZipEntry> entries = in.entries();
            while (entries.hasMoreElements()) {
                final ZipEntry e2 = (ZipEntry)entries.nextElement();
                if (e2.isDirectory()) {
                    continue;
                }
                final String name = e2.getName();
                byte[] data;
                try (final InputStream entryInput = in.getInputStream(e2)) {
                    data = entryInput.readAllBytes();
                }
                if (name.endsWith(".class") && !name.contains("META-INF/")) {
                    oldEntries.add(Transformer.ClassEntry.create(name, e2.getTime(), data));
                }
                else if (name.equals("META-INF/MANIFEST.MF")) {
                    oldEntries.add(Transformer.ManifestEntry.create(e2.getTime(), data));
                }
                else if (name.equals("javadoctor.json")) {
                    oldEntries.add((Transformer.Entry)Transformer.JavadoctorEntry.create(e2.getTime(), data));
                }
                else {
                    oldEntries.add(Transformer.ResourceEntry.create(name, e2.getTime(), data));
                }
                if (++amount % 10 != 0) {
                    continue;
                }
                RenamerImpl.PROGRESS.setProgress(amount);
            }
        }
        catch (final IOException e3) {
            throw new RuntimeException("Could not parse input: " + input.getAbsolutePath(), (Throwable)e3);
        }
        this.sortedClassProvider.clearCache();
        final ArrayList<ClassProvider> classProviders = new ArrayList<ClassProvider>(this.classProviders);
        classProviders.add(0, this.libraryClasses);
        this.sortedClassProvider.classProviders = classProviders;
        final AsyncHelper async = new AsyncHelper(this.threads);
        try {
            RenamerImpl.PROGRESS.setProgress(0);
            RenamerImpl.PROGRESS.setIndeterminate(true);
            RenamerImpl.PROGRESS.setStep("Processing entries");
            final IOException e;
            final Stream<Object> filter = oldEntries.stream().filter(e -> e instanceof Transformer.ClassEntry && !e.getName().startsWith("META-INF/"));
            final Class<Transformer.ClassEntry> obj = Transformer.ClassEntry.class;
            Objects.requireNonNull(obj);
            final List<Transformer.ClassEntry> ourClasses = filter.map((Function<? super Object, ?>)obj::cast).collect((Collector<? super Object, ?, List<Transformer.ClassEntry>>)Collectors.toList());
            this.logger.accept("Adding input to inheritance map");
            final ClassProvider.Builder inputClassesBuilder = ClassProvider.builder();
            async.consumeAll(ourClasses, Transformer.ClassEntry::getClassName, c -> inputClassesBuilder.addClass(c.getName().substring(0, c.getName().length() - 6), c.getData()));
            classProviders.add(0, inputClassesBuilder.build());
            this.logger.accept("Processing entries");
            List<Transformer.Entry> newEntries = async.invokeAll(oldEntries, Transformer.Entry::getName, this::processEntry);
            this.logger.accept("Adding extras");
            final List<Transformer.Entry> finalNewEntries = newEntries;
            final Throwable t;
            this.transformers.forEach(t -> finalNewEntries.addAll(t.getExtras()));
            final Set<String> seen = new HashSet<String>();
            if (remappingSelf) {
                final List<Transformer.Entry> n = new ArrayList<Transformer.Entry>();
                for (final Transformer.Entry e4 : newEntries) {
                    if (seen.add(e4.getName())) {
                        n.add(e4);
                    }
                }
                newEntries = n;
            }
            else {
                final List<Transformer.Entry> n;
                final String dupes = newEntries.stream().map((Function<? super Object, ?>)Transformer.Entry::getName).filter(n -> !seen.add(n)).sorted().collect((Collector<? super Object, ?, String>)Collectors.joining(", "));
                if (!dupes.isEmpty()) {
                    throw new IllegalStateException("Duplicate entries detected: " + dupes);
                }
            }
            this.logger.accept("Sorting");
            Collections.sort(newEntries, this::compare);
            if (!output.getParentFile().exists()) {
                output.getParentFile().mkdirs();
            }
            seen.clear();
            RenamerImpl.PROGRESS.setMaxProgress(newEntries.size());
            RenamerImpl.PROGRESS.setStep("Writing output");
            this.logger.accept("Writing Output: " + output.getAbsolutePath());
            try {
                final OutputStream fos = new BufferedOutputStream(Files.newOutputStream(output.toPath(), new OpenOption[0]));
                try {
                    final ZipOutputStream zos = new ZipOutputStream(fos);
                    try {
                        int amount2 = 0;
                        for (Transformer.Entry e5 : newEntries) {
                            final String name2 = e5.getName();
                            final int idx = name2.lastIndexOf(47);
                            if (idx != -1) {
                                this.addDirectory(zos, seen, name2.substring(0, idx));
                            }
                            this.logger.accept("  " + name2);
                            final ZipEntry entry = new ZipEntry(name2);
                            entry.setTime(e5.getTime());
                            zos.putNextEntry(entry);
                            zos.write(e5.getData());
                            zos.closeEntry();
                            if (++amount2 % 10 == 0) {
                                RenamerImpl.PROGRESS.setProgress(amount2);
                            }
                        }
                        RenamerImpl.PROGRESS.setProgress(amount2);
                        zos.close();
                    }
                    catch (final Throwable t3) {
                        try {
                            zos.close();
                        }
                        catch (final Throwable exception3) {
                            t3.addSuppressed(exception3);
                        }
                        throw t3;
                    }
                    fos.close();
                }
                catch (final Throwable t4) {
                    try {
                        fos.close();
                    }
                    catch (final Throwable exception4) {
                        t4.addSuppressed(exception4);
                    }
                    throw t4;
                }
            }
            catch (final IOException e6) {
                throw new RuntimeException("Could not write output to file: " + output.getAbsolutePath(), (Throwable)e6);
            }
        }
        finally {
            async.shutdown();
        }
    }
    
    private byte[] readAllBytes(final InputStream in, final long size) throws IOException {
        final ByteArrayOutputStream tmp = new ByteArrayOutputStream((size >= 0L) ? ((int)size) : 0);
        final byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            tmp.write(buffer, 0, read);
        }
        return tmp.toByteArray();
    }
    
    private void addDirectory(final ZipOutputStream zos, final Set<String> seen, final String path) throws IOException {
        if (!seen.add(path)) {
            return;
        }
        final int idx = path.lastIndexOf(47);
        if (idx != -1) {
            this.addDirectory(zos, seen, path.substring(0, idx));
        }
        this.logger.accept("  " + path);
        final ZipEntry dir = new ZipEntry(path);
        dir.setTime(946684800L);
        zos.putNextEntry(dir);
        zos.closeEntry();
    }
    
    private Transformer.Entry processEntry(final Transformer.Entry start) {
        Transformer.Entry entry = start;
        for (final Transformer transformer : this.transformers) {
            entry = entry.process(transformer);
            if (entry == null) {
                return null;
            }
        }
        return entry;
    }
    
    private int compare(final Transformer.Entry o1, final Transformer.Entry o2) {
        if ("META-INF/MANIFEST.MF".equals(o1.getName())) {
            return "META-INF/MANIFEST.MF".equals(o2.getName()) ? 0 : -1;
        }
        if ("META-INF/MANIFEST.MF".equals(o2.getName())) {
            return "META-INF/MANIFEST.MF".equals(o1.getName()) ? 0 : 1;
        }
        return o1.getName().compareTo(o2.getName());
    }
    
    @Override
    public void close() throws IOException {
        this.sortedClassProvider.close();
    }
    
    static {
        PROGRESS = ProgressReporter.getDefault();
    }
}
