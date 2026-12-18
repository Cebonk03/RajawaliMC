// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io.file;

import java.nio.file.StandardOpenOption;
import org.apache.commons.io.ThreadUtils;
import java.time.temporal.TemporalAmount;
import java.time.Duration;
import java.nio.file.FileVisitor;
import org.apache.commons.io.file.attribute.FileTimes;
import java.util.stream.StreamSupport;
import java.util.EnumSet;
import java.math.BigInteger;
import java.util.Set;
import java.util.HashSet;
import java.nio.file.attribute.PosixFilePermission;
import org.apache.commons.io.Charsets;
import java.nio.charset.Charset;
import java.nio.file.attribute.DosFileAttributes;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Arrays;
import java.io.OutputStream;
import java.time.Instant;
import java.time.chrono.ChronoZonedDateTime;
import java.nio.file.DirectoryStream;
import org.apache.commons.io.FileUtils;
import java.nio.file.attribute.PosixFileAttributeView;
import java.net.URISyntaxException;
import java.net.URI;
import java.io.File;
import java.util.function.Function;
import java.nio.file.attribute.DosFileAttributeView;
import java.nio.file.attribute.AclFileAttributeView;
import java.nio.file.attribute.AclEntry;
import java.nio.file.FileVisitResult;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.io.RandomAccessFile;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.RandomAccessFiles;
import org.apache.commons.io.RandomAccessFileMode;
import java.util.Iterator;
import java.util.Comparator;
import java.util.Collections;
import java.nio.file.AccessDeniedException;
import java.nio.file.NoSuchFileException;
import java.nio.file.attribute.PosixFileAttributes;
import org.apache.commons.io.function.IOFunction;
import java.nio.file.Paths;
import org.apache.commons.io.FilenameUtils;
import java.net.URL;
import java.nio.file.Files;
import java.io.InputStream;
import org.apache.commons.io.function.IOSupplier;
import java.util.List;
import java.util.Objects;
import java.nio.file.FileSystem;
import java.nio.file.attribute.FileTime;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.LinkOption;
import java.nio.file.FileVisitOption;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.CopyOption;
import java.nio.file.OpenOption;

public final class PathUtils
{
    private static final OpenOption[] OPEN_OPTIONS_TRUNCATE;
    private static final OpenOption[] OPEN_OPTIONS_APPEND;
    public static final CopyOption[] EMPTY_COPY_OPTIONS;
    public static final DeleteOption[] EMPTY_DELETE_OPTION_ARRAY;
    public static final FileAttribute<?>[] EMPTY_FILE_ATTRIBUTE_ARRAY;
    public static final FileVisitOption[] EMPTY_FILE_VISIT_OPTION_ARRAY;
    public static final LinkOption[] EMPTY_LINK_OPTION_ARRAY;
    @Deprecated
    public static final LinkOption[] NOFOLLOW_LINK_OPTION_ARRAY;
    static final LinkOption NULL_LINK_OPTION;
    public static final OpenOption[] EMPTY_OPEN_OPTION_ARRAY;
    public static final Path[] EMPTY_PATH_ARRAY;
    
    private static AccumulatorPathVisitor accumulate(final Path directory, final int maxDepth, final FileVisitOption[] fileVisitOptions) throws IOException {
        return visitFileTree(((AccumulatorPathVisitor.Builder)AccumulatorPathVisitor.builder().setDirectoryPostTransformer(PathUtils::stripTrailingSeparator)).get(), directory, toFileVisitOptionSet(fileVisitOptions), maxDepth);
    }
    
    public static Counters.PathCounters cleanDirectory(final Path directory) throws IOException {
        return cleanDirectory(directory, PathUtils.EMPTY_DELETE_OPTION_ARRAY);
    }
    
    public static Counters.PathCounters cleanDirectory(final Path directory, final DeleteOption... deleteOptions) throws IOException {
        return visitFileTree(new CleaningPathVisitor(Counters.longPathCounters(), deleteOptions, new String[0]), directory).getPathCounters();
    }
    
    private static int compareLastModifiedTimeTo(final Path file, final FileTime fileTime, final LinkOption... options) throws IOException {
        return getLastModifiedTime(file, options).compareTo(fileTime);
    }
    
    public static boolean contentEquals(final FileSystem fileSystem1, final FileSystem fileSystem2) throws IOException {
        if (Objects.equals(fileSystem1, fileSystem2)) {
            return true;
        }
        final List<Path> sortedList1 = toSortedList(fileSystem1.getRootDirectories());
        final List<Path> sortedList2 = toSortedList(fileSystem2.getRootDirectories());
        if (sortedList1.size() != sortedList2.size()) {
            return false;
        }
        for (int i = 0; i < sortedList1.size(); ++i) {
            if (!directoryAndFileContentEquals(sortedList1.get(i), sortedList2.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static long copy(final IOSupplier<InputStream> in, final Path target, final CopyOption... copyOptions) throws IOException {
        try (final InputStream inputStream = (InputStream)in.get()) {
            return Files.copy(inputStream, target, copyOptions);
        }
    }
    
    public static Counters.PathCounters copyDirectory(final Path sourceDirectory, final Path targetDirectory, final CopyOption... copyOptions) throws IOException {
        final Path absoluteSource = sourceDirectory.toAbsolutePath();
        return visitFileTree(new CopyDirectoryVisitor(Counters.longPathCounters(), absoluteSource, targetDirectory, copyOptions), absoluteSource).getPathCounters();
    }
    
    public static Path copyFile(final URL sourceFile, final Path targetFile, final CopyOption... copyOptions) throws IOException {
        Objects.requireNonNull(sourceFile);
        copy((IOSupplier<InputStream>)sourceFile::openStream, targetFile, copyOptions);
        return targetFile;
    }
    
    public static Path copyFileToDirectory(final Path sourceFile, final Path targetDirectory, final CopyOption... copyOptions) throws IOException {
        final Path sourceFileName = Objects.requireNonNull(sourceFile.getFileName(), "source file name");
        final Path targetFile = resolve(targetDirectory, sourceFileName);
        return Files.copy(sourceFile, targetFile, copyOptions);
    }
    
    public static Path copyFileToDirectory(final URL sourceFile, final Path targetDirectory, final CopyOption... copyOptions) throws IOException {
        final Path resolve = targetDirectory.resolve(FilenameUtils.getName(sourceFile.getFile()));
        Objects.requireNonNull(sourceFile);
        copy((IOSupplier<InputStream>)sourceFile::openStream, resolve, copyOptions);
        return resolve;
    }
    
    public static Counters.PathCounters countDirectory(final Path directory) throws IOException {
        return visitFileTree(CountingPathVisitor.withLongCounters(), directory).getPathCounters();
    }
    
    public static Counters.PathCounters countDirectoryAsBigInteger(final Path directory) throws IOException {
        return visitFileTree(CountingPathVisitor.withBigIntegerCounters(), directory).getPathCounters();
    }
    
    public static Path createParentDirectories(final Path path, final FileAttribute<?>... attrs) throws IOException {
        return createParentDirectories(path, LinkOption.NOFOLLOW_LINKS, attrs);
    }
    
    public static Path createParentDirectories(final Path path, final LinkOption linkOption, final FileAttribute<?>... attrs) throws IOException {
        Path parent = getParent(path);
        parent = ((linkOption == LinkOption.NOFOLLOW_LINKS) ? parent : readIfSymbolicLink(parent));
        if (parent == null) {
            return null;
        }
        final boolean exists = (linkOption == null) ? Files.exists(parent, new LinkOption[0]) : Files.exists(parent, linkOption);
        return exists ? parent : Files.createDirectories(parent, attrs);
    }
    
    public static Path current() {
        return Paths.get(".", new String[0]);
    }
    
    public static Counters.PathCounters delete(final Path path) throws IOException {
        return delete(path, PathUtils.EMPTY_DELETE_OPTION_ARRAY);
    }
    
    public static Counters.PathCounters delete(final Path path, final DeleteOption... deleteOptions) throws IOException {
        return Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) ? deleteDirectory(path, deleteOptions) : deleteFile(path, deleteOptions);
    }
    
    public static Counters.PathCounters delete(final Path path, final LinkOption[] linkOptions, final DeleteOption... deleteOptions) throws IOException {
        return Files.isDirectory(path, linkOptions) ? deleteDirectory(path, linkOptions, deleteOptions) : deleteFile(path, linkOptions, deleteOptions);
    }
    
    public static Counters.PathCounters deleteDirectory(final Path directory) throws IOException {
        return deleteDirectory(directory, PathUtils.EMPTY_DELETE_OPTION_ARRAY);
    }
    
    public static Counters.PathCounters deleteDirectory(final Path directory, final DeleteOption... deleteOptions) throws IOException {
        final LinkOption[] linkOptions = noFollowLinkOptionArray();
        return withPosixFileAttributes(getParent(directory), linkOptions, overrideReadOnly(deleteOptions), (org.apache.commons.io.function.IOFunction<PosixFileAttributes, Counters.PathCounters>)(pfa -> visitFileTree(new DeletingPathVisitor(Counters.longPathCounters(), linkOptions, deleteOptions, new String[0]), directory).getPathCounters()));
    }
    
    public static Counters.PathCounters deleteDirectory(final Path directory, final LinkOption[] linkOptions, final DeleteOption... deleteOptions) throws IOException {
        return visitFileTree(new DeletingPathVisitor(Counters.longPathCounters(), linkOptions, deleteOptions, new String[0]), directory).getPathCounters();
    }
    
    public static Counters.PathCounters deleteFile(final Path file) throws IOException {
        return deleteFile(file, PathUtils.EMPTY_DELETE_OPTION_ARRAY);
    }
    
    public static Counters.PathCounters deleteFile(final Path file, final DeleteOption... deleteOptions) throws IOException {
        return deleteFile(file, noFollowLinkOptionArray(), deleteOptions);
    }
    
    public static Counters.PathCounters deleteFile(final Path file, final LinkOption[] linkOptions, final DeleteOption... deleteOptions) throws NoSuchFileException, IOException {
        if (Files.isDirectory(file, linkOptions)) {
            throw new NoSuchFileException(file.toString());
        }
        final Counters.PathCounters pathCounts = Counters.longPathCounters();
        boolean exists = exists(file, linkOptions);
        long size = (exists && !Files.isSymbolicLink(file)) ? Files.size(file) : 0L;
        try {
            if (Files.deleteIfExists(file)) {
                pathCounts.getFileCounter().increment();
                pathCounts.getByteCounter().add(size);
                return pathCounts;
            }
        }
        catch (final AccessDeniedException ex) {}
        final Path parent = getParent(file);
        PosixFileAttributes posixFileAttributes = null;
        try {
            if (overrideReadOnly(deleteOptions)) {
                posixFileAttributes = readPosixFileAttributes(parent, linkOptions);
                setReadOnly(file, false, linkOptions);
            }
            exists = exists(file, linkOptions);
            size = ((exists && !Files.isSymbolicLink(file)) ? Files.size(file) : 0L);
            if (Files.deleteIfExists(file)) {
                pathCounts.getFileCounter().increment();
                pathCounts.getByteCounter().add(size);
            }
        }
        finally {
            if (posixFileAttributes != null) {
                Files.setPosixFilePermissions(parent, posixFileAttributes.permissions());
            }
        }
        return pathCounts;
    }
    
    public static void deleteOnExit(final Path path) {
        Objects.requireNonNull(path).toFile().deleteOnExit();
    }
    
    public static boolean directoryAndFileContentEquals(final Path path1, final Path path2) throws IOException {
        return directoryAndFileContentEquals(path1, path2, PathUtils.EMPTY_LINK_OPTION_ARRAY, PathUtils.EMPTY_OPEN_OPTION_ARRAY, PathUtils.EMPTY_FILE_VISIT_OPTION_ARRAY);
    }
    
    public static boolean directoryAndFileContentEquals(final Path path1, final Path path2, final LinkOption[] linkOptions, final OpenOption[] openOptions, final FileVisitOption[] fileVisitOption) throws IOException {
        if (path1 == null && path2 == null) {
            return true;
        }
        if (path1 == null || path2 == null) {
            return false;
        }
        if (notExists(path1, new LinkOption[0]) && notExists(path2, new LinkOption[0])) {
            return true;
        }
        final PathUtils.RelativeSortedPaths relativeSortedPaths = new PathUtils.RelativeSortedPaths(path1, path2, Integer.MAX_VALUE, linkOptions, fileVisitOption, (PathUtils.PathUtils$1)null);
        if (!relativeSortedPaths.equals) {
            return false;
        }
        final List<Path> fileList1 = relativeSortedPaths.relativeFileList1;
        final List<Path> fileList2 = relativeSortedPaths.relativeFileList2;
        final boolean sameFileSystem = isSameFileSystem(path1, path2);
        for (final Path path3 : fileList1) {
            final int binarySearch = sameFileSystem ? Collections.binarySearch(fileList2, path3) : Collections.binarySearch(fileList2, path3, Comparator.comparing(p -> PathUtils.RelativeSortedPaths.extractKey(p.getFileSystem().getSeparator(), p.toString())));
            if (binarySearch < 0) {
                throw new IllegalStateException("Unexpected mismatch.");
            }
            if (sameFileSystem && !fileContentEquals(path1.resolve(path3), path2.resolve(path3), linkOptions, openOptions)) {
                return false;
            }
            if (!fileContentEquals(path1.resolve(path3.toString()), path2.resolve(path3.toString()), linkOptions, openOptions)) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean directoryContentEquals(final Path path1, final Path path2) throws IOException {
        return directoryContentEquals(path1, path2, Integer.MAX_VALUE, PathUtils.EMPTY_LINK_OPTION_ARRAY, PathUtils.EMPTY_FILE_VISIT_OPTION_ARRAY);
    }
    
    public static boolean directoryContentEquals(final Path path1, final Path path2, final int maxDepth, final LinkOption[] linkOptions, final FileVisitOption[] fileVisitOptions) throws IOException {
        return new PathUtils.RelativeSortedPaths(path1, path2, maxDepth, linkOptions, fileVisitOptions, (PathUtils.PathUtils$1)null).equals;
    }
    
    private static boolean exists(final Path path, final LinkOption... options) {
        return path != null && ((options == null) ? Files.exists(path, new LinkOption[0]) : Files.exists(path, options));
    }
    
    public static boolean fileContentEquals(final Path path1, final Path path2) throws IOException {
        return fileContentEquals(path1, path2, PathUtils.EMPTY_LINK_OPTION_ARRAY, PathUtils.EMPTY_OPEN_OPTION_ARRAY);
    }
    
    public static boolean fileContentEquals(final Path path1, final Path path2, final LinkOption[] linkOptions, final OpenOption[] openOptions) throws IOException {
        if (path1 == null && path2 == null) {
            return true;
        }
        if (path1 == null || path2 == null) {
            return false;
        }
        final Path nPath1 = path1.normalize();
        final Path nPath2 = path2.normalize();
        final boolean path1Exists = exists(nPath1, linkOptions);
        if (path1Exists != exists(nPath2, linkOptions)) {
            return false;
        }
        if (!path1Exists) {
            return true;
        }
        if (Files.isDirectory(nPath1, linkOptions)) {
            throw new IOException("Can't compare directories, only files: " + nPath1);
        }
        if (Files.isDirectory(nPath2, linkOptions)) {
            throw new IOException("Can't compare directories, only files: " + nPath2);
        }
        if (Files.size(nPath1) != Files.size(nPath2)) {
            return false;
        }
        if (isSameFileSystem(path1, path2) && path1.equals(path2)) {
            return true;
        }
        try (final RandomAccessFile raf1 = RandomAccessFileMode.READ_ONLY.create(path1.toRealPath(linkOptions));
             final RandomAccessFile raf2 = RandomAccessFileMode.READ_ONLY.create(path2.toRealPath(linkOptions))) {
            return RandomAccessFiles.contentEquals(raf1, raf2);
        }
        catch (final UnsupportedOperationException e) {
            try (final InputStream inputStream1 = Files.newInputStream(nPath1, openOptions);
                 final InputStream inputStream2 = Files.newInputStream(nPath2, openOptions)) {
                return IOUtils.contentEquals(inputStream1, inputStream2);
            }
        }
    }
    
    public static Path[] filter(final PathFilter filter, final Path... paths) {
        Objects.requireNonNull(filter, "filter");
        if (paths == null) {
            return PathUtils.EMPTY_PATH_ARRAY;
        }
        return filterPaths(filter, Stream.of(paths), Collectors.toList()).toArray(PathUtils.EMPTY_PATH_ARRAY);
    }
    
    private static <R, A> R filterPaths(final PathFilter filter, final Stream<Path> stream, final Collector<? super Path, A, R> collector) {
        Objects.requireNonNull(filter, "filter");
        Objects.requireNonNull(collector, "collector");
        if (stream == null) {
            return Stream.empty().collect((Collector<? super Object, A, R>)collector);
        }
        return stream.filter(p -> {
            try {
                return p != null && filter.accept(p, readBasicFileAttributes(p)) == FileVisitResult.CONTINUE;
            }
            catch (final IOException e) {
                return false;
            }
        }).collect(collector);
    }
    
    public static List<AclEntry> getAclEntryList(final Path sourcePath) throws IOException {
        final AclFileAttributeView fileAttributeView = getAclFileAttributeView(sourcePath, new LinkOption[0]);
        return (fileAttributeView == null) ? null : fileAttributeView.getAcl();
    }
    
    public static AclFileAttributeView getAclFileAttributeView(final Path path, final LinkOption... options) {
        return Files.getFileAttributeView(path, AclFileAttributeView.class, options);
    }
    
    public static String getBaseName(final Path path) {
        if (path == null) {
            return null;
        }
        final Path fileName = path.getFileName();
        return (fileName != null) ? FilenameUtils.removeExtension(fileName.toString()) : null;
    }
    
    public static DosFileAttributeView getDosFileAttributeView(final Path path, final LinkOption... options) {
        return Files.getFileAttributeView(path, DosFileAttributeView.class, options);
    }
    
    public static String getExtension(final Path path) {
        final String fileName = getFileNameString(path);
        return (fileName != null) ? FilenameUtils.getExtension(fileName) : null;
    }
    
    public static <R> R getFileName(final Path path, final Function<Path, R> function) {
        final Path fileName = (path != null) ? path.getFileName() : null;
        return (fileName != null) ? function.apply(fileName) : null;
    }
    
    public static String getFileNameString(final Path path) {
        return getFileName(path, Path::toString);
    }
    
    public static FileTime getLastModifiedFileTime(final File file) throws IOException {
        return getLastModifiedFileTime(file.toPath(), (FileTime)null, PathUtils.EMPTY_LINK_OPTION_ARRAY);
    }
    
    public static FileTime getLastModifiedFileTime(final Path path, final FileTime defaultIfAbsent, final LinkOption... options) throws IOException {
        return Files.exists(path, new LinkOption[0]) ? getLastModifiedTime(path, options) : defaultIfAbsent;
    }
    
    public static FileTime getLastModifiedFileTime(final Path path, final LinkOption... options) throws IOException {
        return getLastModifiedFileTime(path, (FileTime)null, options);
    }
    
    public static FileTime getLastModifiedFileTime(final URI uri) throws IOException {
        return getLastModifiedFileTime(Paths.get(uri), (FileTime)null, PathUtils.EMPTY_LINK_OPTION_ARRAY);
    }
    
    public static FileTime getLastModifiedFileTime(final URL url) throws IOException, URISyntaxException {
        return getLastModifiedFileTime(url.toURI());
    }
    
    private static FileTime getLastModifiedTime(final Path path, final LinkOption... options) throws IOException {
        return Files.getLastModifiedTime(Objects.requireNonNull(path, "path"), options);
    }
    
    private static Path getParent(final Path path) {
        return (path == null) ? null : path.getParent();
    }
    
    public static PosixFileAttributeView getPosixFileAttributeView(final Path path, final LinkOption... options) {
        return Files.getFileAttributeView(path, PosixFileAttributeView.class, options);
    }
    
    public static Path getTempDirectory() {
        return Paths.get(FileUtils.getTempDirectoryPath(), new String[0]);
    }
    
    public static boolean isDirectory(final Path path, final LinkOption... options) {
        return path != null && Files.isDirectory(path, options);
    }
    
    public static boolean isEmpty(final Path path) throws IOException {
        return Files.isDirectory(path, new LinkOption[0]) ? isEmptyDirectory(path) : isEmptyFile(path);
    }
    
    public static boolean isEmptyDirectory(final Path directory) throws IOException {
        try (final DirectoryStream<Path> directoryStream = Files.newDirectoryStream(directory)) {
            return !directoryStream.iterator().hasNext();
        }
    }
    
    public static boolean isEmptyFile(final Path file) throws IOException {
        return Files.size(file) <= 0L;
    }
    
    public static boolean isNewer(final Path file, final ChronoZonedDateTime<?> czdt, final LinkOption... options) throws IOException {
        Objects.requireNonNull(czdt, "czdt");
        return isNewer(file, czdt.toInstant(), options);
    }
    
    public static boolean isNewer(final Path file, final FileTime fileTime, final LinkOption... options) throws IOException {
        return !notExists(file, new LinkOption[0]) && compareLastModifiedTimeTo(file, fileTime, options) > 0;
    }
    
    public static boolean isNewer(final Path file, final Instant instant, final LinkOption... options) throws IOException {
        return isNewer(file, FileTime.from(instant), options);
    }
    
    public static boolean isNewer(final Path file, final long timeMillis, final LinkOption... options) throws IOException {
        return isNewer(file, FileTime.fromMillis(timeMillis), options);
    }
    
    public static boolean isNewer(final Path file, final Path reference) throws IOException {
        return isNewer(file, getLastModifiedTime(reference, new LinkOption[0]), new LinkOption[0]);
    }
    
    public static boolean isOlder(final Path file, final FileTime fileTime, final LinkOption... options) throws IOException {
        return !notExists(file, new LinkOption[0]) && compareLastModifiedTimeTo(file, fileTime, options) < 0;
    }
    
    public static boolean isOlder(final Path file, final Instant instant, final LinkOption... options) throws IOException {
        return isOlder(file, FileTime.from(instant), options);
    }
    
    public static boolean isOlder(final Path file, final long timeMillis, final LinkOption... options) throws IOException {
        return isOlder(file, FileTime.fromMillis(timeMillis), options);
    }
    
    public static boolean isOlder(final Path file, final Path reference) throws IOException {
        return isOlder(file, getLastModifiedTime(reference, new LinkOption[0]), new LinkOption[0]);
    }
    
    public static boolean isPosix(final Path test, final LinkOption... options) {
        return exists(test, options) && readPosixFileAttributes(test, options) != null;
    }
    
    public static boolean isRegularFile(final Path path, final LinkOption... options) {
        return path != null && Files.isRegularFile(path, options);
    }
    
    static boolean isSameFileSystem(final Path path1, final Path path2) {
        return path1.getFileSystem() == path2.getFileSystem();
    }
    
    public static DirectoryStream<Path> newDirectoryStream(final Path dir, final PathFilter pathFilter) throws IOException {
        return Files.newDirectoryStream(dir, (DirectoryStream.Filter<? super Path>)new DirectoryStreamFilter(pathFilter));
    }
    
    public static OutputStream newOutputStream(final Path path, final boolean append) throws IOException {
        return newOutputStream(path, PathUtils.EMPTY_LINK_OPTION_ARRAY, append ? PathUtils.OPEN_OPTIONS_APPEND : PathUtils.OPEN_OPTIONS_TRUNCATE);
    }
    
    static OutputStream newOutputStream(final Path path, final LinkOption[] linkOptions, final OpenOption... openOptions) throws IOException {
        if (!exists(path, linkOptions)) {
            createParentDirectories(path, (linkOptions != null && linkOptions.length > 0) ? linkOptions[0] : PathUtils.NULL_LINK_OPTION, (FileAttribute<?>[])new FileAttribute[0]);
        }
        final List<OpenOption> list = new ArrayList<OpenOption>(Arrays.asList((openOptions != null) ? openOptions : PathUtils.EMPTY_OPEN_OPTION_ARRAY));
        list.addAll(Arrays.asList((linkOptions != null) ? linkOptions : PathUtils.EMPTY_LINK_OPTION_ARRAY));
        return Files.newOutputStream(path, (OpenOption[])list.toArray(PathUtils.EMPTY_OPEN_OPTION_ARRAY));
    }
    
    public static LinkOption[] noFollowLinkOptionArray() {
        return PathUtils.NOFOLLOW_LINK_OPTION_ARRAY.clone();
    }
    
    private static boolean notExists(final Path path, final LinkOption... options) {
        return Files.notExists(Objects.requireNonNull(path, "path"), options);
    }
    
    private static boolean overrideReadOnly(final DeleteOption... deleteOptions) {
        return deleteOptions != null && Stream.of(deleteOptions).anyMatch(e -> e == StandardDeleteOption.OVERRIDE_READ_ONLY);
    }
    
    public static <A extends BasicFileAttributes> A readAttributes(final Path path, final Class<A> type, final LinkOption... options) {
        try {
            return (A)((path == null) ? null : Files.readAttributes(path, type, options));
        }
        catch (final UnsupportedOperationException | IOException e) {
            return null;
        }
    }
    
    public static BasicFileAttributes readBasicFileAttributes(final Path path) throws IOException {
        return Files.readAttributes(path, BasicFileAttributes.class, new LinkOption[0]);
    }
    
    public static BasicFileAttributes readBasicFileAttributes(final Path path, final LinkOption... options) {
        return readAttributes(path, BasicFileAttributes.class, options);
    }
    
    @Deprecated
    public static BasicFileAttributes readBasicFileAttributesUnchecked(final Path path) {
        return readBasicFileAttributes(path, PathUtils.EMPTY_LINK_OPTION_ARRAY);
    }
    
    public static DosFileAttributes readDosFileAttributes(final Path path, final LinkOption... options) {
        return readAttributes(path, DosFileAttributes.class, options);
    }
    
    private static Path readIfSymbolicLink(final Path path) throws IOException {
        return (path != null) ? (Files.isSymbolicLink(path) ? Files.readSymbolicLink(path) : path) : null;
    }
    
    public static BasicFileAttributes readOsFileAttributes(final Path path, final LinkOption... options) {
        final PosixFileAttributes fileAttributes = readPosixFileAttributes(path, options);
        return (BasicFileAttributes)((fileAttributes != null) ? fileAttributes : readDosFileAttributes(path, options));
    }
    
    public static PosixFileAttributes readPosixFileAttributes(final Path path, final LinkOption... options) {
        return readAttributes(path, PosixFileAttributes.class, options);
    }
    
    public static String readString(final Path path, final Charset charset) throws IOException {
        return new String(Files.readAllBytes(path), Charsets.toCharset(charset));
    }
    
    static List<Path> relativize(final Collection<Path> collection, final Path parent, final boolean sort, final Comparator<? super Path> comparator) {
        final Stream<Path> stream2 = collection.stream();
        Objects.requireNonNull(parent);
        Stream<Path> stream = (Stream<Path>)stream2.map((Function<? super Path, ?>)parent::relativize);
        if (sort) {
            stream = ((comparator == null) ? stream.sorted() : stream.sorted(comparator));
        }
        return stream.collect((Collector<? super Path, ?, List<Path>>)Collectors.toList());
    }
    
    private static Path requireExists(final Path file, final String fileParamName, final LinkOption... options) {
        Objects.requireNonNull(file, fileParamName);
        if (!exists(file, options)) {
            throw new IllegalArgumentException("File system element for parameter '" + fileParamName + "' does not exist: '" + file + "'");
        }
        return file;
    }
    
    static Path resolve(final Path targetDirectory, final Path otherPath) {
        final FileSystem fileSystemTarget = targetDirectory.getFileSystem();
        final FileSystem fileSystemSource = otherPath.getFileSystem();
        if (fileSystemTarget == fileSystemSource) {
            return targetDirectory.resolve(otherPath);
        }
        final String separatorSource = fileSystemSource.getSeparator();
        final String separatorTarget = fileSystemTarget.getSeparator();
        final String otherString = otherPath.toString();
        return targetDirectory.resolve(Objects.equals(separatorSource, separatorTarget) ? otherString : otherString.replace(separatorSource, separatorTarget));
    }
    
    private static boolean setDosReadOnly(final Path path, final boolean readOnly, final LinkOption... linkOptions) throws IOException {
        final DosFileAttributeView dosFileAttributeView = getDosFileAttributeView(path, linkOptions);
        if (dosFileAttributeView != null) {
            dosFileAttributeView.setReadOnly(readOnly);
            return true;
        }
        return false;
    }
    
    public static void setLastModifiedTime(final Path sourceFile, final Path targetFile) throws IOException {
        Objects.requireNonNull(sourceFile, "sourceFile");
        Files.setLastModifiedTime(targetFile, getLastModifiedTime(sourceFile, new LinkOption[0]));
    }
    
    private static boolean setPosixDeletePermissions(final Path parent, final boolean enableDeleteChildren, final LinkOption... linkOptions) throws IOException {
        return setPosixPermissions(parent, enableDeleteChildren, Arrays.asList(PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE), linkOptions);
    }
    
    private static boolean setPosixPermissions(final Path path, final boolean addPermissions, final List<PosixFilePermission> updatePermissions, final LinkOption... linkOptions) throws IOException {
        if (path != null) {
            final Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(path, linkOptions);
            final Set<PosixFilePermission> newPermissions = new HashSet<PosixFilePermission>(permissions);
            if (addPermissions) {
                newPermissions.addAll(updatePermissions);
            }
            else {
                newPermissions.removeAll(updatePermissions);
            }
            if (!newPermissions.equals(permissions)) {
                Files.setPosixFilePermissions(path, newPermissions);
            }
            return true;
        }
        return false;
    }
    
    private static void setPosixReadOnlyFile(final Path path, final boolean readOnly, final LinkOption... linkOptions) throws IOException {
        final Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(path, linkOptions);
        final List<PosixFilePermission> readPermissions = Arrays.asList(PosixFilePermission.OWNER_READ);
        final List<PosixFilePermission> writePermissions = Arrays.asList(PosixFilePermission.OWNER_WRITE);
        if (readOnly) {
            permissions.addAll(readPermissions);
            permissions.removeAll(writePermissions);
        }
        else {
            permissions.addAll(readPermissions);
            permissions.addAll(writePermissions);
        }
        Files.setPosixFilePermissions(path, permissions);
    }
    
    public static Path setReadOnly(final Path path, final boolean readOnly, final LinkOption... linkOptions) throws IOException {
        try {
            if (setDosReadOnly(path, readOnly, linkOptions)) {
                return path;
            }
        }
        catch (final IOException ex) {}
        final Path parent = getParent(path);
        if (!isPosix(parent, linkOptions)) {
            throw new IOException(String.format("DOS or POSIX file operations not available for '%s', linkOptions %s", path, Arrays.toString(linkOptions)));
        }
        if (readOnly) {
            setPosixReadOnlyFile(path, readOnly, linkOptions);
            setPosixDeletePermissions(parent, false, linkOptions);
        }
        else {
            setPosixDeletePermissions(parent, true, linkOptions);
        }
        return path;
    }
    
    public static long sizeOf(final Path path) throws IOException {
        requireExists(path, "path", new LinkOption[0]);
        return Files.isDirectory(path, new LinkOption[0]) ? sizeOfDirectory(path) : Files.size(path);
    }
    
    public static BigInteger sizeOfAsBigInteger(final Path path) throws IOException {
        requireExists(path, "path", new LinkOption[0]);
        return Files.isDirectory(path, new LinkOption[0]) ? sizeOfDirectoryAsBigInteger(path) : BigInteger.valueOf(Files.size(path));
    }
    
    public static long sizeOfDirectory(final Path directory) throws IOException {
        return countDirectory(directory).getByteCounter().getLong();
    }
    
    public static BigInteger sizeOfDirectoryAsBigInteger(final Path directory) throws IOException {
        return countDirectoryAsBigInteger(directory).getByteCounter().getBigInteger();
    }
    
    private static Path stripTrailingSeparator(final Path dir) {
        final String separator = dir.getFileSystem().getSeparator();
        final String fileName = getFileNameString(dir);
        return (fileName != null && fileName.endsWith(separator)) ? dir.resolveSibling(fileName.substring(0, fileName.length() - 1)) : dir;
    }
    
    static Set<FileVisitOption> toFileVisitOptionSet(final FileVisitOption... fileVisitOptions) {
        return (Set<FileVisitOption>)((fileVisitOptions == null) ? EnumSet.noneOf(FileVisitOption.class) : Stream.of(fileVisitOptions).collect((Collector<? super FileVisitOption, ?, Set<? super FileVisitOption>>)Collectors.toSet()));
    }
    
    private static <T> List<T> toList(final Iterable<T> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false).collect((Collector<? super T, ?, List<T>>)Collectors.toList());
    }
    
    private static List<Path> toSortedList(final Iterable<Path> rootDirectories) {
        final List<Path> list = toList(rootDirectories);
        Collections.sort(list);
        return list;
    }
    
    public static Path touch(final Path file) throws IOException {
        Objects.requireNonNull(file, "file");
        if (!Files.exists(file, new LinkOption[0])) {
            createParentDirectories(file, (FileAttribute<?>[])new FileAttribute[0]);
            Files.createFile(file, (FileAttribute<?>[])new FileAttribute[0]);
        }
        else {
            FileTimes.setLastModifiedTime(file);
        }
        return file;
    }
    
    public static <T extends FileVisitor<? super Path>> T visitFileTree(final T visitor, final Path directory) throws IOException {
        Files.walkFileTree(directory, visitor);
        return visitor;
    }
    
    public static <T extends FileVisitor<? super Path>> T visitFileTree(final T visitor, final Path start, final Set<FileVisitOption> options, final int maxDepth) throws IOException {
        Files.walkFileTree(start, options, maxDepth, visitor);
        return visitor;
    }
    
    public static <T extends FileVisitor<? super Path>> T visitFileTree(final T visitor, final String first, final String... more) throws IOException {
        return visitFileTree(visitor, Paths.get(first, more));
    }
    
    public static <T extends FileVisitor<? super Path>> T visitFileTree(final T visitor, final URI uri) throws IOException {
        return visitFileTree(visitor, Paths.get(uri));
    }
    
    public static boolean waitFor(final Path file, final Duration timeout, final LinkOption... options) {
        Objects.requireNonNull(file, "file");
        final Instant finishInstant = Instant.now().plus((TemporalAmount)timeout);
        boolean interrupted = false;
        final long minSleepMillis = 100L;
        try {
            while (!exists(file, options)) {
                final Instant now = Instant.now();
                if (now.isAfter(finishInstant)) {
                    return false;
                }
                try {
                    ThreadUtils.sleep(Duration.ofMillis(Math.min(100L, finishInstant.minusMillis(now.toEpochMilli()).toEpochMilli())));
                }
                catch (final InterruptedException ignore) {
                    interrupted = true;
                }
                catch (final Exception ex) {
                    break;
                }
            }
        }
        finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
        return exists(file, options);
    }
    
    public static Stream<Path> walk(final Path start, final PathFilter pathFilter, final int maxDepth, final boolean readAttributes, final FileVisitOption... options) throws IOException {
        return Files.walk(start, maxDepth, options).filter(path -> pathFilter.accept(path, readAttributes ? readBasicFileAttributesUnchecked(path) : null) == FileVisitResult.CONTINUE);
    }
    
    private static <R> R withPosixFileAttributes(final Path path, final LinkOption[] linkOptions, final boolean overrideReadOnly, final IOFunction<PosixFileAttributes, R> function) throws IOException {
        final PosixFileAttributes posixFileAttributes = overrideReadOnly ? readPosixFileAttributes(path, linkOptions) : null;
        try {
            return (R)function.apply((Object)posixFileAttributes);
        }
        finally {
            if (posixFileAttributes != null && path != null && Files.exists(path, linkOptions)) {
                Files.setPosixFilePermissions(path, posixFileAttributes.permissions());
            }
        }
    }
    
    public static Path writeString(final Path path, final CharSequence charSequence, final Charset charset, final OpenOption... openOptions) throws IOException {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(charSequence, "charSequence");
        Files.write(path, String.valueOf(charSequence).getBytes(Charsets.toCharset(charset)), openOptions);
        return path;
    }
    
    private PathUtils() {
    }
    
    static {
        OPEN_OPTIONS_TRUNCATE = new OpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING };
        OPEN_OPTIONS_APPEND = new OpenOption[] { StandardOpenOption.CREATE, StandardOpenOption.APPEND };
        EMPTY_COPY_OPTIONS = new CopyOption[0];
        EMPTY_DELETE_OPTION_ARRAY = new DeleteOption[0];
        EMPTY_FILE_ATTRIBUTE_ARRAY = new FileAttribute[0];
        EMPTY_FILE_VISIT_OPTION_ARRAY = new FileVisitOption[0];
        EMPTY_LINK_OPTION_ARRAY = new LinkOption[0];
        NOFOLLOW_LINK_OPTION_ARRAY = new LinkOption[] { LinkOption.NOFOLLOW_LINKS };
        NULL_LINK_OPTION = null;
        EMPTY_OPEN_OPTION_ARRAY = new OpenOption[0];
        EMPTY_PATH_ARRAY = new Path[0];
    }
}
