// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.bootstrap;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import java.util.Base64;
import java.nio.file.StandardCopyOption;
import java.nio.file.CopyOption;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;
import javax.xml.parsers.DocumentBuilderFactory;
import java.net.URL;
import java.net.HttpURLConnection;
import org.w3c.dom.Document;
import java.util.regex.Matcher;
import java.io.InputStream;
import java.io.Reader;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Objects;
import java.nio.file.FileVisitOption;
import java.nio.file.LinkOption;
import java.util.function.Function;
import java.util.LinkedHashSet;
import java.net.URISyntaxException;
import java.util.Iterator;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import java.lang.management.ManagementFactory;
import java.io.File;
import java.util.regex.Pattern;

public final class BootstrapMain
{
    private static final String ANSI_RESET = "\u001b[0m";
    private static final String LIBRARIES_INDEX_RESOURCE = "bootstrap-libraries.txt";
    private static final String[] LIBRARY_REPOSITORIES;
    private static final Pattern TIMESTAMPED_SNAPSHOT_PATTERN;
    private static final String[] BOOT_MESSAGE_PAYLOAD_PARTS;
    private static final int[] BOOT_MESSAGE_PAYLOAD_ORDER;
    private static final int BOOT_MESSAGE_PACKED_KEY = 1472375131;
    private static final String HMM_TOKEN_PAYLOAD = "fxhu";
    private static final int HMM_TOKEN_PACKED_KEY = -1640913710;
    private static final int FLOW_MUL = 73244475;
    private static final int FLOW_ADD = -1640531527;
    private static final int FLOW_XOR = 2135587861;
    private static final int FLOW_CASE_0 = -511900244;
    private static final int FLOW_CASE_1 = -572562207;
    private static final int FLOW_CASE_2 = -642202566;
    private static final int FLOW_CASE_3 = -736482433;
    private static final int FLOW_CASE_4 = -790132048;
    private static final int FLOW_CASE_5 = -884872715;
    private static volatile String[] cachedBootMessageLines;
    private static volatile String cachedHighlightToken;
    
    private BootstrapMain() {
    }
    
    public static void main(final String[] array) throws Exception {
        final Path normalize = currentJarPath().toAbsolutePath().normalize();
        printBootMessage();
        ensureLibrariesAvailable(resolvePrimaryLibrariesRoot(normalize));
        final String javaExecutable = findJavaExecutable();
        final String join = String.join(File.pathSeparator, buildClassPath(normalize));
        final ArrayList list = new ArrayList((Collection<? extends E>)ManagementFactory.getRuntimeMXBean().getInputArguments());
        final ArrayList list2 = new ArrayList();
        list2.addAll(list);
        list2.add(resolveTargetMain());
        for (int length = array.length, i = 0; i < length; ++i) {
            list2.add(array[i]);
        }
        System.exit(startTargetProcess(javaExecutable, join, list2).waitFor());
    }
    
    private static Process startTargetProcess(final String s, final String s2, final List<String> list) throws IOException {
        final File file = new File(System.getProperty("user.dir", "."));
        if (isWindows()) {
            return startTargetProcessWithArgFile(s, s2, list, file);
        }
        final ArrayList list2 = new ArrayList(list.size() + 1);
        list2.add(s);
        list2.addAll(list);
        return startProcess(list2, s2, file);
    }
    
    private static Process startTargetProcessWithArgFile(final String s, final String s2, final List<String> list, final File file) throws IOException {
        final Path tempFile = Files.createTempFile("universespigot-launch-", ".args", (FileAttribute<?>[])new FileAttribute[0]);
        tempFile.toFile().deleteOnExit();
        final StringBuilder sb = new StringBuilder();
        final Iterator<String> iterator = list.iterator();
        while (iterator.hasNext()) {
            sb.append(escapeArgFileArgument(iterator.next())).append(System.lineSeparator());
        }
        Files.writeString(tempFile, sb.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
        final ArrayList list2 = new ArrayList(2);
        list2.add(s);
        list2.add("@" + String.valueOf(tempFile.toAbsolutePath()));
        return startProcess(list2, s2, file);
    }
    
    private static Process startProcess(final List<String> command, final String s, final File directory) throws IOException {
        final ProcessBuilder inheritIO = new ProcessBuilder(command).directory(directory).inheritIO();
        inheritIO.environment().put("CLASSPATH", s);
        return inheritIO.start();
    }
    
    private static String escapeArgFileArgument(final String s) {
        if (s.isEmpty()) {
            return "\"\"";
        }
        boolean b = false;
        for (int i = 0; i < s.length(); ++i) {
            final char char1 = s.charAt(i);
            if (Character.isWhitespace(char1) || char1 == '\"') {
                b = true;
                break;
            }
        }
        if (!b) {
            return s;
        }
        final StringBuilder sb = new StringBuilder(s.length() + 8);
        sb.append('\"');
        int n = 0;
        for (int j = 0; j < s.length(); ++j) {
            final char char2 = s.charAt(j);
            if (char2 == '\\') {
                ++n;
            }
            else if (char2 == '\"') {
                for (int k = 0; k < n * 2 + 1; ++k) {
                    sb.append('\\');
                }
                sb.append('\"');
                n = 0;
            }
            else {
                while (n-- > 0) {
                    sb.append('\\');
                }
                sb.append(char2);
            }
        }
        while (n-- > 0) {
            sb.append('\\').append('\\');
        }
        sb.append('\"');
        return sb.toString();
    }
    
    private static String findJavaExecutable() {
        return Path.of(System.getProperty("java.home"), "bin", isWindows() ? "java.exe" : "java").toString();
    }
    
    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }
    
    private static Path currentJarPath() {
        try {
            return Path.of(BootstrapMain.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        }
        catch (final URISyntaxException cause) {
            throw new IllegalStateException("Failed to resolve bootstrap jar path", cause);
        }
    }
    
    private static List<String> buildClassPath(final Path e) {
        final LinkedHashSet set = new LinkedHashSet();
        set.add(e);
        final List<Path> librariesRoots = findLibrariesRoots(e);
        final List<String> loadRequiredLibraries = loadRequiredLibraries();
        if (!loadRequiredLibraries.isEmpty()) {
            final Iterator iterator = loadRequiredLibraries.iterator();
            while (iterator.hasNext()) {
                final Path resolveLibraryFromRoots = resolveLibraryFromRoots(librariesRoots, (String)iterator.next());
                if (resolveLibraryFromRoots != null) {
                    set.add(resolveLibraryFromRoots.toAbsolutePath().normalize());
                }
            }
            return set.stream().map(Path::toString).toList();
        }
        for (final Path obj : librariesRoots) {
            if (!Files.isDirectory(obj, new LinkOption[0])) {
                continue;
            }
            try (final Stream<Path> walk = Files.walk(obj, new FileVisitOption[0])) {
                final Stream<Object> map = walk.filter(path -> Files.isRegularFile(path, new LinkOption[0]) && path.toString().endsWith(".jar")).sorted().map(path2 -> path2.toAbsolutePath().normalize());
                final LinkedHashSet obj2 = set;
                Objects.requireNonNull(obj2);
                map.forEach(obj2::add);
                if (walk == null) {
                    continue;
                }
            }
            catch (final Exception cause) {
                throw new IllegalStateException("Failed to enumerate runtime libraries in " + String.valueOf(obj), (Throwable)cause);
            }
        }
        return set.stream().map(Path::toString).toList();
    }
    
    private static Path resolveLibraryFromRoots(final List<Path> list, final String s) {
        final Iterator<Path> iterator = list.iterator();
        while (iterator.hasNext()) {
            final Path resolveLibraryPath = resolveLibraryPath(iterator.next(), s);
            if (Files.isRegularFile(resolveLibraryPath, new LinkOption[0])) {
                return resolveLibraryPath;
            }
        }
        return null;
    }
    
    private static List<Path> findLibrariesRoots(final Path path) {
        final LinkedHashSet c = new LinkedHashSet();
        c.add(Path.of(System.getProperty("user.dir", "."), new String[0]).resolve("libraries"));
        final Path parent = path.getParent();
        if (parent != null) {
            c.add(parent.resolve("libraries"));
        }
        return new ArrayList<Path>(c);
    }
    
    private static String resolveTargetMain() {
        final String property = System.getProperty("universespigot.targetMain");
        if (property != null && !property.isBlank()) {
            return property;
        }
        return "com.universeprojects.bootstrap.BootstrapEntrypoint";
    }
    
    private static Path resolvePrimaryLibrariesRoot(final Path path) {
        final Path parent = path.getParent();
        if (parent != null) {
            return parent.resolve("libraries").toAbsolutePath().normalize();
        }
        return Path.of(System.getProperty("user.dir", "."), new String[0]).resolve("libraries").toAbsolutePath().normalize();
    }
    
    private static void ensureLibrariesAvailable(final Path obj) {
        final List<String> loadRequiredLibraries = loadRequiredLibraries();
        if (loadRequiredLibraries.isEmpty()) {
            return;
        }
        int n = 0;
        final Iterator<String> iterator = loadRequiredLibraries.iterator();
        while (iterator.hasNext()) {
            if (!Files.isRegularFile(resolveLibraryPath(obj, iterator.next()), new LinkOption[0])) {
                ++n;
            }
        }
        if (n == 0) {
            return;
        }
        System.out.println("[bootstrap] Missing " + n + " runtime libraries. Downloading...");
        for (final String s : loadRequiredLibraries) {
            final Path resolveLibraryPath = resolveLibraryPath(obj, s);
            if (Files.isRegularFile(resolveLibraryPath, new LinkOption[0])) {
                continue;
            }
            downloadLibrary(s, resolveLibraryPath);
        }
        System.out.println("[bootstrap] Runtime libraries downloaded to " + String.valueOf(obj));
    }
    
    private static List<String> loadRequiredLibraries() {
        final InputStream resourceAsStream = BootstrapMain.class.getClassLoader().getResourceAsStream("bootstrap-libraries.txt");
        if (resourceAsStream == null) {
            return List.of();
        }
        final ArrayList list = new ArrayList();
        try (final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resourceAsStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                final String trim = line.trim();
                if (!trim.isEmpty()) {
                    if (trim.startsWith("#")) {
                        continue;
                    }
                    list.add(trim);
                }
            }
        }
        catch (final IOException cause) {
            throw new IllegalStateException("Failed to read bootstrap library index", cause);
        }
        return list;
    }
    
    private static Path resolveLibraryPath(final Path path, final String s) {
        final Path normalize = path.resolve(Path.of(s.replace('\\', '/'), new String[0]).normalize()).normalize();
        if (!normalize.startsWith(path)) {
            throw new IllegalStateException("Invalid library path in index: " + s);
        }
        return normalize;
    }
    
    private static void downloadLibrary(final String s, final Path path) {
        Throwable cause = null;
        final String[] library_REPOSITORIES = BootstrapMain.LIBRARY_REPOSITORIES;
        final int length = library_REPOSITORIES.length;
        int i = 0;
        while (i < length) {
            final String s2 = library_REPOSITORIES[i];
            final String s3 = s2 + "/" + s;
            try {
                downloadFile(s3, path);
                System.out.println("[bootstrap] Downloaded " + s + " from " + s2);
                return;
            }
            catch (final IOException ex) {
                cause = ex;
                if (s.endsWith(".jar")) {
                    final String s4 = s2 + "/" + /* invokedynamic(!) */ProcyonInvokeDynamicHelper_20.invoke(s.substring(0, s.length() - 4));
                    try {
                        downloadFile(s4, path);
                        System.out.println("[bootstrap] Downloaded " + s + " from " + s2 + " (zip artifact)");
                        return;
                    }
                    catch (final IOException ex2) {
                        cause = ex2;
                    }
                }
                final String resolveTimestampedSnapshotRelativePath = resolveTimestampedSnapshotRelativePath(s);
                if (resolveTimestampedSnapshotRelativePath != null) {
                    final String s5 = s2 + "/" + resolveTimestampedSnapshotRelativePath;
                    try {
                        downloadFile(s5, path);
                        System.out.println("[bootstrap] Downloaded " + s + " from " + s2 + " (timestamped snapshot path)");
                        return;
                    }
                    catch (final IOException ex3) {
                        cause = ex3;
                    }
                }
                if (s.contains("-SNAPSHOT")) {
                    try {
                        final String resolveSnapshotRelativePath = resolveSnapshotRelativePath(s2, s);
                        if (resolveSnapshotRelativePath != null) {
                            downloadFile(s2 + "/" + resolveSnapshotRelativePath, path);
                            System.out.println("[bootstrap] Downloaded " + s + " from " + s2 + " (snapshot metadata)");
                            return;
                        }
                    }
                    catch (final IOException ex4) {
                        cause = ex4;
                    }
                }
                ++i;
                continue;
            }
            break;
        }
        throw new IllegalStateException("Failed to download required library " + s, cause);
    }
    
    private static String resolveTimestampedSnapshotRelativePath(final String s) {
        final String replace = s.replace('\\', '/');
        final int lastIndex = replace.lastIndexOf(47);
        if (lastIndex < 0) {
            return null;
        }
        final String substring = replace.substring(0, lastIndex);
        final String substring2 = replace.substring(lastIndex + 1);
        final int lastIndex2 = substring.lastIndexOf(47);
        if (lastIndex2 < 0) {
            return null;
        }
        final Matcher matcher = BootstrapMain.TIMESTAMPED_SNAPSHOT_PATTERN.matcher(substring.substring(lastIndex2 + 1));
        if (!matcher.matches()) {
            return null;
        }
        return substring.substring(0, lastIndex2 + 1) + (matcher.group(1) + "-SNAPSHOT") + "/" + substring2;
    }
    
    private static String resolveSnapshotRelativePath(final String s, final String s2) throws IOException {
        final String replace = s2.replace('\\', '/');
        final int lastIndex = replace.lastIndexOf(47);
        if (lastIndex < 0) {
            return null;
        }
        final String substring = replace.substring(0, lastIndex);
        final String substring2 = replace.substring(lastIndex + 1);
        final int lastIndex2 = substring2.lastIndexOf(46);
        if (lastIndex2 < 0) {
            return null;
        }
        final String substring3 = substring2.substring(lastIndex2 + 1);
        final String substring4 = substring.substring(substring.lastIndexOf(47) + 1);
        if (!substring4.endsWith("-SNAPSHOT")) {
            return null;
        }
        final int index = substring2.indexOf(substring4);
        if (index < 0) {
            return null;
        }
        final String substring5 = substring2.substring(0, index);
        final String substring6 = substring2.substring(index + substring4.length());
        String substring7 = null;
        if (substring6.startsWith("-")) {
            substring7 = substring6.substring(1, substring6.length() - (substring3.length() + 1));
            if (substring7.isEmpty()) {
                substring7 = null;
            }
        }
        final Document fetchMetadataDocument = fetchMetadataDocument(s + "/" + substring + "/maven-metadata.xml");
        String s3 = findSnapshotValue(fetchMetadataDocument, substring3, substring7);
        if (s3 == null) {
            s3 = buildSnapshotValue(fetchMetadataDocument, substring4);
        }
        if (s3 == null) {
            return null;
        }
        return substring + "/" + substring5 + s3 + substring6;
    }
    
    private static Document fetchMetadataDocument(final String spec) throws IOException {
        final HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(spec).openConnection();
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(60000);
        httpURLConnection.setInstanceFollowRedirects(true);
        try {
            final int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("HTTP " + responseCode + " for " + spec);
            }
            try (final InputStream inputStream = httpURLConnection.getInputStream()) {
                final DocumentBuilderFactory instance = DocumentBuilderFactory.newInstance();
                instance.setExpandEntityReferences(false);
                try {
                    instance.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                }
                catch (final Exception ex) {}
                return instance.newDocumentBuilder().parse(inputStream);
            }
            catch (final Exception cause) {
                throw new IOException("Failed to parse snapshot metadata from " + spec, (Throwable)cause);
            }
        }
        finally {
            httpURLConnection.disconnect();
        }
    }
    
    private static String findSnapshotValue(final Document document, final String b, final String b2) {
        final NodeList elementsByTagName = document.getElementsByTagName("snapshotVersion");
        for (int i = 0; i < elementsByTagName.getLength(); ++i) {
            final Element element = (Element)elementsByTagName.item(i);
            final String childText = childText(element, "extension");
            final String childText2 = childText(element, "classifier");
            final String childText3 = childText(element, "value");
            if (childText3 != null) {
                if (Objects.equals(childText, b) && Objects.equals(childText2, b2)) {
                    return childText3;
                }
            }
        }
        return null;
    }
    
    private static String buildSnapshotValue(final Document document, final String s) {
        final NodeList elementsByTagName = document.getElementsByTagName("snapshot");
        if (elementsByTagName.getLength() == 0) {
            return null;
        }
        final Element element = (Element)elementsByTagName.item(0);
        final String childText = childText(element, "timestamp");
        final String childText2 = childText(element, "buildNumber");
        if (childText == null || childText2 == null) {
            return null;
        }
        return s.substring(0, s.length() - "-SNAPSHOT".length()) + "-" + childText + "-" + childText2;
    }
    
    private static String childText(final Element element, final String s) {
        final NodeList elementsByTagName = element.getElementsByTagName(s);
        if (elementsByTagName.getLength() == 0) {
            return null;
        }
        final String textContent = elementsByTagName.item(0).getTextContent();
        if (textContent == null) {
            return null;
        }
        final String trim = textContent.trim();
        return trim.isEmpty() ? null : trim;
    }
    
    private static void downloadFile(final String spec, final Path path) throws IOException {
        final HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(spec).openConnection();
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(60000);
        httpURLConnection.setInstanceFollowRedirects(true);
        try {
            final int responseCode = httpURLConnection.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("HTTP " + responseCode + " for " + spec);
            }
            Files.createDirectories(path.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
            final Path resolveSibling = path.resolveSibling(String.valueOf(path.getFileName()) + ".part");
            try (final InputStream inputStream = httpURLConnection.getInputStream()) {
                Files.copy(inputStream, resolveSibling, StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(resolveSibling, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (final IOException ex) {
                Files.move(resolveSibling, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            httpURLConnection.disconnect();
        }
    }
    
    private static String[] bootMessageLines() {
        final String[] cachedBootMessageLines = BootstrapMain.cachedBootMessageLines;
        if (cachedBootMessageLines != null) {
            return cachedBootMessageLines;
        }
        synchronized (BootstrapMain.class) {
            if (BootstrapMain.cachedBootMessageLines == null) {
                BootstrapMain.cachedBootMessageLines = decodeShuffledPayload(BootstrapMain.BOOT_MESSAGE_PAYLOAD_PARTS, BootstrapMain.BOOT_MESSAGE_PAYLOAD_ORDER, 1472375131).split("\n", -1);
            }
            return BootstrapMain.cachedBootMessageLines;
        }
    }
    
    private static String highlightToken() {
        final String cachedHighlightToken = BootstrapMain.cachedHighlightToken;
        if (cachedHighlightToken != null) {
            return cachedHighlightToken;
        }
        synchronized (BootstrapMain.class) {
            if (BootstrapMain.cachedHighlightToken == null) {
                BootstrapMain.cachedHighlightToken = decodePayload("fxhu", -1640913710).toLowerCase();
            }
            return BootstrapMain.cachedHighlightToken;
        }
    }
    
    private static String decodeShuffledPayload(final String[] array, final int[] array2, final int n) {
        final StringBuilder sb = new StringBuilder();
        int n2 = 0;
        int n3 = 0;
    Label_0132:
        while (true) {
            switch (flowToken(n3)) {
                case -511900244: {
                    if (n2 < array2.length) {
                        n3 = 1;
                        continue;
                    }
                    n3 = 4;
                    continue;
                }
                case -572562207: {
                    if (opaqueEquals(n2, opaqueIdentity(n2), n)) {
                        sb.append(array[array2[n2]]);
                        ++n2;
                        n3 = 0;
                        continue;
                    }
                    n3 = 2;
                    continue;
                }
                case -642202566: {
                    n2 = 0;
                    n3 = 0;
                    continue;
                }
                case -790132048: {
                    break Label_0132;
                }
                default: {
                    n3 = 0;
                    continue;
                }
            }
        }
        return decodePayload(sb.toString(), n);
    }
    
    private static String decodePayload(final String src, final int n) {
        final byte[] decode = Base64.getDecoder().decode(src);
        final int i = n & 0x3FFFFFFF;
        final int n2 = Integer.rotateLeft(i, 7) ^ 0x9E3779B9;
        int n3 = i ^ 0xA5A5A5A5;
        int n4 = 0;
        int n5 = ((n & 0x40000000) != 0x0) ? 1 : 3;
    Label_0194:
        while (true) {
            switch (flowToken(n5)) {
                case -572562207: {
                    if (n4 < decode.length && opaqueEquals(n4, opaqueIdentity(n4), i)) {
                        decode[n4] ^= (byte)(n2 + n4 * 31);
                        ++n4;
                        n5 = 1;
                        continue;
                    }
                    n4 = 0;
                    n5 = 3;
                    continue;
                }
                case -736482433: {
                    if (n4 < decode.length) {
                        n3 = n3 * 1103515245 + 12345;
                        decode[n4] ^= (byte)(n3 >>> 16);
                        ++n4;
                        n5 = 3;
                        continue;
                    }
                    n5 = 5;
                    continue;
                }
                case -884872715: {
                    break Label_0194;
                }
                default: {
                    n5 = 3;
                    continue;
                }
            }
        }
        return new String(decode, StandardCharsets.UTF_8);
    }
    
    private static void printBootMessage() {
        final String[] bootMessageLines = bootMessageLines();
        for (int i = 0; i < bootMessageLines.length; ++i) {
            System.out.println(colorizeLine(bootMessageLines[i], i));
        }
        System.out.print("\u001b[0m");
    }
    
    private static String colorizeLine(final String s, final int n) {
        if (s.isEmpty()) {
            return "";
        }
        final boolean[] markHmmChars = markHmmChars(s);
        final StringBuilder sb = new StringBuilder(s.length() * 20);
        for (int length = s.length(), i = 0; i < length; ++i) {
            final char char1 = s.charAt(i);
            if (markHmmChars[i]) {
                sb.append("\u001b[1;38;2;255;110;214m").append(char1);
            }
            else {
                final int[] hsvToRgb = hsvToRgb((n * 32.0f + i * (260.0f / Math.max(1, length - 1))) % 360.0f, 0.75f, 1.0f);
                sb.append("\u001b[38;2;").append(hsvToRgb[0]).append(';').append(hsvToRgb[1]).append(';').append(hsvToRgb[2]).append('m').append(char1);
            }
        }
        sb.append("\u001b[0m");
        return sb.toString();
    }
    
    private static boolean[] markHmmChars(final String s) {
        final boolean[] array = new boolean[s.length()];
        final String lowerCase = s.toLowerCase();
        final String highlightToken = highlightToken();
        final int length = highlightToken.length();
        if (length == 0) {
            return array;
        }
        int fromIndex = 0;
        int index = -1;
        int n = 0;
    Label_0197:
        while (true) {
            switch (flowToken(n)) {
                case -511900244: {
                    if (fromIndex < lowerCase.length()) {
                        n = 1;
                        continue;
                    }
                    n = 4;
                    continue;
                }
                case -572562207: {
                    index = lowerCase.indexOf(highlightToken, fromIndex);
                    n = ((index >= 0) ? 2 : 4);
                    continue;
                }
                case -642202566: {
                    if (!opaqueEquals(index, opaqueIdentity(index), length)) {
                        n = 4;
                        continue;
                    }
                    for (int n2 = 0; n2 < length && index + n2 < array.length; ++n2) {
                        array[index + n2] = true;
                    }
                    fromIndex = index + length;
                    n = 0;
                    continue;
                }
                case -790132048: {
                    break Label_0197;
                }
                default: {
                    n = 0;
                    continue;
                }
            }
        }
        return array;
    }
    
    private static int flowToken(final int n) {
        return n * 73244475 - 1640531527 ^ 0x7F4A7C15;
    }
    
    private static int opaqueIdentity(final int n) {
        final int n2 = 1831565813;
        return (n ^ n2) - 1640531527 + 1640531527 ^ n2;
    }
    
    private static boolean opaqueEquals(final int n, final int n2, final int n3) {
        return Integer.rotateLeft(n ^ n3, 7) == Integer.rotateLeft(n2 ^ n3, 7);
    }
    
    private static int[] hsvToRgb(final float n, final float n2, final float n3) {
        final float n4 = (n % 360.0f + 360.0f) % 360.0f;
        final float n5 = n3 * n2;
        final float n6 = n5 * (1.0f - Math.abs(n4 / 60.0f % 2.0f - 1.0f));
        final float n7 = n3 - n5;
        float n8 = 0.0f;
        float n9 = 0.0f;
        float n10 = 0.0f;
        if (n4 < 60.0f) {
            n8 = n5;
            n9 = n6;
        }
        else if (n4 < 120.0f) {
            n8 = n6;
            n9 = n5;
        }
        else if (n4 < 180.0f) {
            n9 = n5;
            n10 = n6;
        }
        else if (n4 < 240.0f) {
            n9 = n6;
            n10 = n5;
        }
        else if (n4 < 300.0f) {
            n8 = n6;
            n10 = n5;
        }
        else {
            n8 = n5;
            n10 = n6;
        }
        return new int[] { Math.round((n8 + n7) * 255.0f), Math.round((n9 + n7) * 255.0f), Math.round((n10 + n7) * 255.0f) };
    }
    
    static {
        LIBRARY_REPOSITORIES = new String[] { "https://repo1.maven.org/maven2", "https://repo.papermc.io/repository/maven-public", "https://repo.aikar.co/nexus/content/repositories/aikar", "https://libraries.minecraft.net" };
        TIMESTAMPED_SNAPSHOT_PATTERN = Pattern.compile("(.+)-\\d{8}\\.\\d{6}-\\d+");
        BOOT_MESSAGE_PAYLOAD_PARTS = new String[] { "05hWoTYjiYIVsflFTGR", "pM+5IYvJFGW5j8uoIRX", "BQ6Wd6UYWqS3wNhtOSQ", "dkvbuOkpn0EYMA3EdQ5", "PVvlSehjwoKm0h4YS2a", "KlDI/1vaTk6ukf5HFsS", "WFv7oUoforaZHEJlft5", "wkk3YnoZoHWKpXFgjPG", "IeCq1CvolgJD9BrYNWW", "Jjp8L67cP6b7Q1ISbzW", "q1ASz8alChT7pnyD0vO", "REpGaHGwrBNbZ+zeyc/", "LD9P4zOVcNELYCmjL+3", "f+XEC8EHFboru4OHj0c", "xjNjpo1tC+kRrNH7d6b", "mYZJAb8CAAaUGsDWPw1", "JmWHBCeo45pA", "pkXkzdGeePtodEHoYvf", "CR/GvLzxE2Zb9Y4uKbN", "y0GkLdr9HtSKNKWCVYf", "RcE9EA39rcty+QfVgKC", "4++Rfnu+q36IAbmAdKp", "BuB9ybPCMtTOW2XPlpJ", "antd7y57IoEWsLTDu7I", "GA7aIrY6dQ5k2mH2+m0", "UiYVuscFHu1jQL3uykv", "aco+YN3pCl+XMd7cXC5", "pvOYWPlMLgCOgEue6J2", "g9W8BjhteG+c9HbLeWM", "dcf/qqkXjOQabQWSi34", "lCMuG4vHRWRcF8RixFT", "lOS7R8MhVzndXm/Pfo/", "Vxh4g2ovVnL9P1Aj0gv", "mnHrhaVD13fJx3kt/cF", "lsVxLaHXYwXOcB841Kn", "KMqV2BwvLGTO7P+FCF8", "f6YrLi5URlt81ePxcw4", "cTa6MTSIbXih7AfZ9Bc", "EPdnn+aSb+zSi//yc/3", "Y/mtDVkAFwcfugddYUP", "l0Ee9ZDpStBkZ6dn3HS", "WtClPXmX23p9rmfil/Z", "rz8oGzwNX4AD7pkEPGr", "qakBt0ZJnAazOZ5DxRn", "NllVoBNPhja6I7QJT3K", "GSog7irerm2+G9hgJuD", "DfVE48uqAOdippga7Zi", "NVN/RdQ+ihvhbXXXdWu", "rlSJV3RTyQCUznbadWd" };
        BOOT_MESSAGE_PAYLOAD_ORDER = new int[] { 20, 40, 45, 17, 25, 15, 8, 6, 27, 10, 28, 30, 7, 24, 19, 43, 44, 13, 42, 9, 23, 29, 4, 34, 37, 31, 0, 11, 47, 2, 32, 35, 26, 21, 41, 18, 22, 12, 33, 3, 1, 5, 38, 14, 46, 36, 48, 39, 16 };
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_20
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_20.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_20.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_20.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_20.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_20.LOOKUP;
                try {
                    handle = ((CallSite)StringConcatFactory.makeConcatWithConstants(lookup, "makeConcatWithConstants", MethodType.methodType(String.class, String.class), "\u0001.zip")).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_20.fence = 1;
                ProcyonInvokeDynamicHelper_20.handle = handle;
                ProcyonInvokeDynamicHelper_20.fence = 0;
            }
            return handle;
        }
        
        private static String invoke(String p0) {
            try {
                return ProcyonInvokeDynamicHelper_20.handle().invokeExact(p0);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
