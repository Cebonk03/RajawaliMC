/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.bootstrap;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public final class BootstrapMain {
    private static final String ANSI_RESET = "\u001b[0m";
    private static final String LIBRARIES_INDEX_RESOURCE = "bootstrap-libraries.txt";
    private static final String[] LIBRARY_REPOSITORIES = new String[]{"https://repo1.maven.org/maven2", "https://repo.papermc.io/repository/maven-public", "https://repo.aikar.co/nexus/content/repositories/aikar", "https://libraries.minecraft.net"};
    private static final Pattern TIMESTAMPED_SNAPSHOT_PATTERN = Pattern.compile("(.+)-\\d{8}\\.\\d{6}-\\d+");
    private static final String[] BOOT_MESSAGE_PAYLOAD_PARTS = new String[]{"05hWoTYjiYIVsflFTGR", "pM+5IYvJFGW5j8uoIRX", "BQ6Wd6UYWqS3wNhtOSQ", "dkvbuOkpn0EYMA3EdQ5", "PVvlSehjwoKm0h4YS2a", "KlDI/1vaTk6ukf5HFsS", "WFv7oUoforaZHEJlft5", "wkk3YnoZoHWKpXFgjPG", "IeCq1CvolgJD9BrYNWW", "Jjp8L67cP6b7Q1ISbzW", "q1ASz8alChT7pnyD0vO", "REpGaHGwrBNbZ+zeyc/", "LD9P4zOVcNELYCmjL+3", "f+XEC8EHFboru4OHj0c", "xjNjpo1tC+kRrNH7d6b", "mYZJAb8CAAaUGsDWPw1", "JmWHBCeo45pA", "pkXkzdGeePtodEHoYvf", "CR/GvLzxE2Zb9Y4uKbN", "y0GkLdr9HtSKNKWCVYf", "RcE9EA39rcty+QfVgKC", "4++Rfnu+q36IAbmAdKp", "BuB9ybPCMtTOW2XPlpJ", "antd7y57IoEWsLTDu7I", "GA7aIrY6dQ5k2mH2+m0", "UiYVuscFHu1jQL3uykv", "aco+YN3pCl+XMd7cXC5", "pvOYWPlMLgCOgEue6J2", "g9W8BjhteG+c9HbLeWM", "dcf/qqkXjOQabQWSi34", "lCMuG4vHRWRcF8RixFT", "lOS7R8MhVzndXm/Pfo/", "Vxh4g2ovVnL9P1Aj0gv", "mnHrhaVD13fJx3kt/cF", "lsVxLaHXYwXOcB841Kn", "KMqV2BwvLGTO7P+FCF8", "f6YrLi5URlt81ePxcw4", "cTa6MTSIbXih7AfZ9Bc", "EPdnn+aSb+zSi//yc/3", "Y/mtDVkAFwcfugddYUP", "l0Ee9ZDpStBkZ6dn3HS", "WtClPXmX23p9rmfil/Z", "rz8oGzwNX4AD7pkEPGr", "qakBt0ZJnAazOZ5DxRn", "NllVoBNPhja6I7QJT3K", "GSog7irerm2+G9hgJuD", "DfVE48uqAOdippga7Zi", "NVN/RdQ+ihvhbXXXdWu", "rlSJV3RTyQCUznbadWd"};
    private static final int[] BOOT_MESSAGE_PAYLOAD_ORDER = new int[]{20, 40, 45, 17, 25, 15, 8, 6, 27, 10, 28, 30, 7, 24, 19, 43, 44, 13, 42, 9, 23, 29, 4, 34, 37, 31, 0, 11, 47, 2, 32, 35, 26, 21, 41, 18, 22, 12, 33, 3, 1, 5, 38, 14, 46, 36, 48, 39, 16};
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
    private static transient /* synthetic */ String fQTbvCEqQc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BootstrapMain() {
    }

    public static void main(String[] stringArray) throws Exception {
        Path path = BootstrapMain.currentJarPath().toAbsolutePath().normalize();
        BootstrapMain.printBootMessage();
        BootstrapMain.ensureLibrariesAvailable(BootstrapMain.resolvePrimaryLibrariesRoot(path));
        String string = BootstrapMain.findJavaExecutable();
        String string2 = String.join((CharSequence)File.pathSeparator, BootstrapMain.buildClassPath(path));
        ArrayList<String> arrayList = new ArrayList<String>(ManagementFactory.getRuntimeMXBean().getInputArguments());
        ArrayList<String> arrayList2 = new ArrayList<String>();
        arrayList2.addAll(arrayList);
        arrayList2.add(BootstrapMain.resolveTargetMain());
        for (String string3 : stringArray) {
            arrayList2.add(string3);
        }
        Process process = BootstrapMain.startTargetProcess(string, string2, arrayList2);
        System.exit(process.waitFor());
    }

    private static Process startTargetProcess(String string, String string2, List<String> list) throws IOException {
        File file = new File(System.getProperty("user.dir", "."));
        if (BootstrapMain.isWindows()) {
            return BootstrapMain.startTargetProcessWithArgFile(string, string2, list, file);
        }
        ArrayList<String> arrayList = new ArrayList<String>(list.size() + 1);
        arrayList.add(string);
        arrayList.addAll(list);
        return BootstrapMain.startProcess(arrayList, string2, file);
    }

    private static Process startTargetProcessWithArgFile(String string, String string2, List<String> list, File file) throws IOException {
        Path path = Files.createTempFile("universespigot-launch-", ".args", new FileAttribute[0]);
        path.toFile().deleteOnExit();
        StringBuilder stringBuilder = new StringBuilder();
        for (String string3 : list) {
            stringBuilder.append(BootstrapMain.escapeArgFileArgument(string3)).append(System.lineSeparator());
        }
        Files.writeString(path, (CharSequence)stringBuilder.toString(), StandardCharsets.UTF_8, new OpenOption[0]);
        ArrayList arrayList = new ArrayList(2);
        arrayList.add(string);
        arrayList.add("@" + String.valueOf(path.toAbsolutePath()));
        return BootstrapMain.startProcess(arrayList, string2, file);
    }

    private static Process startProcess(List<String> list, String string, File file) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder(list).directory(file).inheritIO();
        processBuilder.environment().put("CLASSPATH", string);
        return processBuilder.start();
    }

    private static String escapeArgFileArgument(String string) {
        int n;
        if (string.isEmpty()) {
            return "\"\"";
        }
        boolean bl = false;
        for (int i = 0; i < string.length(); ++i) {
            n = string.charAt(i);
            if (!Character.isWhitespace((char)n) && n != 34) continue;
            bl = true;
            break;
        }
        if (!bl) {
            return string;
        }
        StringBuilder stringBuilder = new StringBuilder(string.length() + 8);
        stringBuilder.append('\"');
        n = 0;
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '\\') {
                ++n;
                continue;
            }
            if (c == '\"') {
                for (int j = 0; j < n * 2 + 1; ++j) {
                    stringBuilder.append('\\');
                }
                stringBuilder.append('\"');
                n = 0;
                continue;
            }
            while (n-- > 0) {
                stringBuilder.append('\\');
            }
            stringBuilder.append(c);
        }
        while (n-- > 0) {
            stringBuilder.append('\\').append('\\');
        }
        stringBuilder.append('\"');
        return stringBuilder.toString();
    }

    private static String findJavaExecutable() {
        String string = BootstrapMain.isWindows() ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", string).toString();
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static Path currentJarPath() {
        try {
            return Path.of(BootstrapMain.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        }
        catch (URISyntaxException uRISyntaxException) {
            throw new IllegalStateException("Failed to resolve bootstrap jar path", uRISyntaxException);
        }
    }

    private static List<String> buildClassPath(Path path2) {
        LinkedHashSet<Path> linkedHashSet = new LinkedHashSet<Path>();
        linkedHashSet.add(path2);
        List<Path> list = BootstrapMain.findLibrariesRoots(path2);
        List<String> list2 = BootstrapMain.loadRequiredLibraries();
        if (!list2.isEmpty()) {
            for (String string : list2) {
                Path path3 = BootstrapMain.resolveLibraryFromRoots(list, string);
                if (path3 == null) continue;
                linkedHashSet.add(path3.toAbsolutePath().normalize());
            }
            return linkedHashSet.stream().map(Path::toString).toList();
        }
        for (Path path4 : list) {
            if (!Files.isDirectory(path4, new LinkOption[0])) continue;
            try {
                Stream<Path> stream = Files.walk(path4, new FileVisitOption[0]);
                try {
                    stream.filter(path -> Files.isRegularFile(path, new LinkOption[0]) && path.toString().endsWith(".jar")).sorted().map(path -> path.toAbsolutePath().normalize()).forEach(linkedHashSet::add);
                }
                finally {
                    if (stream == null) continue;
                    stream.close();
                }
            }
            catch (Exception exception) {
                throw new IllegalStateException("Failed to enumerate runtime libraries in " + String.valueOf(path4), exception);
            }
        }
        return linkedHashSet.stream().map(Path::toString).toList();
    }

    private static Path resolveLibraryFromRoots(List<Path> list, String string) {
        for (Path path : list) {
            Path path2 = BootstrapMain.resolveLibraryPath(path, string);
            if (!Files.isRegularFile(path2, new LinkOption[0])) continue;
            return path2;
        }
        return null;
    }

    private static List<Path> findLibrariesRoots(Path path) {
        LinkedHashSet<Path> linkedHashSet = new LinkedHashSet<Path>();
        linkedHashSet.add(Path.of(System.getProperty("user.dir", "."), new String[0]).resolve("libraries"));
        Path path2 = path.getParent();
        if (path2 != null) {
            linkedHashSet.add(path2.resolve("libraries"));
        }
        return new ArrayList<Path>(linkedHashSet);
    }

    private static String resolveTargetMain() {
        String string = System.getProperty("universespigot.targetMain");
        if (string != null && !string.isBlank()) {
            return string;
        }
        return "com.universeprojects.bootstrap.BootstrapEntrypoint";
    }

    private static Path resolvePrimaryLibrariesRoot(Path path) {
        Path path2 = path.getParent();
        if (path2 != null) {
            return path2.resolve("libraries").toAbsolutePath().normalize();
        }
        return Path.of(System.getProperty("user.dir", "."), new String[0]).resolve("libraries").toAbsolutePath().normalize();
    }

    private static void ensureLibrariesAvailable(Path path) {
        List<String> list = BootstrapMain.loadRequiredLibraries();
        if (list.isEmpty()) {
            return;
        }
        int n = 0;
        for (String string : list) {
            if (Files.isRegularFile(BootstrapMain.resolveLibraryPath(path, string), new LinkOption[0])) continue;
            ++n;
        }
        if (n == 0) {
            return;
        }
        System.out.println("[bootstrap] Missing " + n + " runtime libraries. Downloading...");
        for (String string : list) {
            Path path2 = BootstrapMain.resolveLibraryPath(path, string);
            if (Files.isRegularFile(path2, new LinkOption[0])) continue;
            BootstrapMain.downloadLibrary(string, path2);
        }
        System.out.println("[bootstrap] Runtime libraries downloaded to " + String.valueOf(path));
    }

    private static List<String> loadRequiredLibraries() {
        InputStream inputStream = BootstrapMain.class.getClassLoader().getResourceAsStream(LIBRARIES_INDEX_RESOURCE);
        if (inputStream == null) {
            return List.of();
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));){
            String string;
            while ((string = bufferedReader.readLine()) != null) {
                String string2 = string.trim();
                if (string2.isEmpty() || string2.startsWith("#")) continue;
                arrayList.add(string2);
            }
        }
        catch (IOException iOException) {
            throw new IllegalStateException("Failed to read bootstrap library index", iOException);
        }
        return arrayList;
    }

    private static Path resolveLibraryPath(Path path, String string) {
        Path path2 = Path.of(string.replace('\\', '/'), new String[0]).normalize();
        Path path3 = path.resolve(path2).normalize();
        if (!path3.startsWith(path)) {
            throw new IllegalStateException("Invalid library path in index: " + string);
        }
        return path3;
    }

    private static void downloadLibrary(String string, Path path) {
        IOException iOException = null;
        for (String string2 : LIBRARY_REPOSITORIES) {
            String string3 = string2 + "/" + string;
            try {
                BootstrapMain.downloadFile(string3, path);
                System.out.println("[bootstrap] Downloaded " + string + " from " + string2);
                return;
            }
            catch (IOException iOException2) {
                Object object;
                Object object2;
                iOException = iOException2;
                if (string.endsWith(".jar")) {
                    object2 = string.substring(0, string.length() - 4) + ".zip";
                    object = string2 + "/" + (String)object2;
                    try {
                        BootstrapMain.downloadFile((String)object, path);
                        System.out.println("[bootstrap] Downloaded " + string + " from " + string2 + " (zip artifact)");
                        return;
                    }
                    catch (IOException iOException3) {
                        iOException = iOException3;
                    }
                }
                if ((object2 = BootstrapMain.resolveTimestampedSnapshotRelativePath(string)) != null) {
                    object = string2 + "/" + (String)object2;
                    try {
                        BootstrapMain.downloadFile((String)object, path);
                        System.out.println("[bootstrap] Downloaded " + string + " from " + string2 + " (timestamped snapshot path)");
                        return;
                    }
                    catch (IOException iOException4) {
                        iOException = iOException4;
                    }
                }
                if (!string.contains("-SNAPSHOT")) continue;
                try {
                    object = BootstrapMain.resolveSnapshotRelativePath(string2, string);
                    if (object == null) continue;
                    String string4 = string2 + "/" + (String)object;
                    BootstrapMain.downloadFile(string4, path);
                    System.out.println("[bootstrap] Downloaded " + string + " from " + string2 + " (snapshot metadata)");
                    return;
                }
                catch (IOException iOException5) {
                    iOException = iOException5;
                }
            }
        }
        throw new IllegalStateException("Failed to download required library " + string, iOException);
    }

    private static String resolveTimestampedSnapshotRelativePath(String string) {
        String string2 = string.replace('\\', '/');
        int n = string2.lastIndexOf(47);
        if (n < 0) {
            return null;
        }
        String string3 = string2.substring(0, n);
        String string4 = string2.substring(n + 1);
        int n2 = string3.lastIndexOf(47);
        if (n2 < 0) {
            return null;
        }
        String string5 = string3.substring(n2 + 1);
        Matcher matcher = TIMESTAMPED_SNAPSHOT_PATTERN.matcher(string5);
        if (!matcher.matches()) {
            return null;
        }
        String string6 = matcher.group(1) + "-SNAPSHOT";
        String string7 = string3.substring(0, n2 + 1);
        return string7 + string6 + "/" + string4;
    }

    private static String resolveSnapshotRelativePath(String string, String string2) throws IOException {
        Document document;
        String string3;
        String string4 = string2.replace('\\', '/');
        int n = string4.lastIndexOf(47);
        if (n < 0) {
            return null;
        }
        String string5 = string4.substring(0, n);
        String string6 = string4.substring(n + 1);
        int n2 = string6.lastIndexOf(46);
        if (n2 < 0) {
            return null;
        }
        String string7 = string6.substring(n2 + 1);
        String string8 = string5.substring(string5.lastIndexOf(47) + 1);
        if (!string8.endsWith("-SNAPSHOT")) {
            return null;
        }
        int n3 = string6.indexOf(string8);
        if (n3 < 0) {
            return null;
        }
        String string9 = string6.substring(0, n3);
        String string10 = string6.substring(n3 + string8.length());
        String string11 = null;
        if (string10.startsWith("-") && (string11 = string10.substring(1, string10.length() - (string7.length() + 1))).isEmpty()) {
            string11 = null;
        }
        if ((string3 = BootstrapMain.findSnapshotValue(document = BootstrapMain.fetchMetadataDocument(string + "/" + string5 + "/maven-metadata.xml"), string7, string11)) == null) {
            string3 = BootstrapMain.buildSnapshotValue(document, string8);
        }
        if (string3 == null) {
            return null;
        }
        return string5 + "/" + string9 + string3 + string10;
    }

    private static Document fetchMetadataDocument(String string) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(string).openConnection();
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(60000);
        httpURLConnection.setInstanceFollowRedirects(true);
        try {
            Document document;
            block15: {
                int n = httpURLConnection.getResponseCode();
                if (n != 200) {
                    throw new IOException("HTTP " + n + " for " + string);
                }
                InputStream inputStream = httpURLConnection.getInputStream();
                try {
                    DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
                    documentBuilderFactory.setExpandEntityReferences(false);
                    try {
                        documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                    document = documentBuilderFactory.newDocumentBuilder().parse(inputStream);
                    if (inputStream == null) break block15;
                }
                catch (Throwable throwable) {
                    try {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            }
                            catch (Throwable throwable2) {
                                throwable.addSuppressed(throwable2);
                            }
                        }
                        throw throwable;
                    }
                    catch (Exception exception) {
                        throw new IOException("Failed to parse snapshot metadata from " + string, exception);
                    }
                }
                inputStream.close();
            }
            return document;
        }
        finally {
            httpURLConnection.disconnect();
        }
    }

    private static String findSnapshotValue(Document document, String string, String string2) {
        NodeList nodeList = document.getElementsByTagName("snapshotVersion");
        for (int i = 0; i < nodeList.getLength(); ++i) {
            Element element = (Element)nodeList.item(i);
            String string3 = BootstrapMain.childText(element, "extension");
            String string4 = BootstrapMain.childText(element, "classifier");
            String string5 = BootstrapMain.childText(element, "value");
            if (string5 == null || !Objects.equals(string3, string) || !Objects.equals(string4, string2)) continue;
            return string5;
        }
        return null;
    }

    private static String buildSnapshotValue(Document document, String string) {
        NodeList nodeList = document.getElementsByTagName("snapshot");
        if (nodeList.getLength() == 0) {
            return null;
        }
        Element element = (Element)nodeList.item(0);
        String string2 = BootstrapMain.childText(element, "timestamp");
        String string3 = BootstrapMain.childText(element, "buildNumber");
        if (string2 == null || string3 == null) {
            return null;
        }
        String string4 = string.substring(0, string.length() - "-SNAPSHOT".length());
        return string4 + "-" + string2 + "-" + string3;
    }

    private static String childText(Element element, String string) {
        NodeList nodeList = element.getElementsByTagName(string);
        if (nodeList.getLength() == 0) {
            return null;
        }
        String string2 = nodeList.item(0).getTextContent();
        if (string2 == null) {
            return null;
        }
        String string3 = string2.trim();
        return string3.isEmpty() ? null : string3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void downloadFile(String string, Path path) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection)new URL(string).openConnection();
        httpURLConnection.setConnectTimeout(15000);
        httpURLConnection.setReadTimeout(60000);
        httpURLConnection.setInstanceFollowRedirects(true);
        try {
            int n = httpURLConnection.getResponseCode();
            if (n != 200) {
                throw new IOException("HTTP " + n + " for " + string);
            }
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".part");
            try (InputStream inputStream = httpURLConnection.getInputStream();){
                Files.copy(inputStream, path2, StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (IOException iOException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            httpURLConnection.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String[] bootMessageLines() {
        String[] stringArray = cachedBootMessageLines;
        if (stringArray != null) {
            return stringArray;
        }
        Class<BootstrapMain> clazz = BootstrapMain.class;
        synchronized (BootstrapMain.class) {
            if (cachedBootMessageLines == null) {
                String string = BootstrapMain.decodeShuffledPayload(BOOT_MESSAGE_PAYLOAD_PARTS, BOOT_MESSAGE_PAYLOAD_ORDER, 1472375131);
                cachedBootMessageLines = string.split("\n", -1);
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return cachedBootMessageLines;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String highlightToken() {
        String string = cachedHighlightToken;
        if (string != null) {
            return string;
        }
        Class<BootstrapMain> clazz = BootstrapMain.class;
        synchronized (BootstrapMain.class) {
            if (cachedHighlightToken == null) {
                cachedHighlightToken = BootstrapMain.decodePayload(HMM_TOKEN_PAYLOAD, -1640913710).toLowerCase();
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return cachedHighlightToken;
        }
    }

    private static String decodeShuffledPayload(String[] stringArray, int[] nArray, int n) {
        StringBuilder stringBuilder = new StringBuilder();
        int n2 = 0;
        int n3 = 0;
        block6: while (true) {
            switch (BootstrapMain.flowToken(n3)) {
                case -511900244: {
                    if (n2 < nArray.length) {
                        n3 = 1;
                        continue block6;
                    }
                    n3 = 4;
                    continue block6;
                }
                case -572562207: {
                    if (BootstrapMain.opaqueEquals(n2, BootstrapMain.opaqueIdentity(n2), n)) {
                        int n4 = nArray[n2];
                        stringBuilder.append(stringArray[n4]);
                        ++n2;
                        n3 = 0;
                        continue block6;
                    }
                    n3 = 2;
                    continue block6;
                }
                case -642202566: {
                    n2 = 0;
                    n3 = 0;
                    continue block6;
                }
                case -790132048: {
                    return BootstrapMain.decodePayload(stringBuilder.toString(), n);
                }
            }
            n3 = 0;
        }
    }

    private static String decodePayload(String string, int n) {
        byte[] byArray = Base64.getDecoder().decode(string);
        int n2 = n & 0x3FFFFFFF;
        int n3 = Integer.rotateLeft(n2, 7) ^ 0x9E3779B9;
        int n4 = n2 ^ 0xA5A5A5A5;
        int n5 = 0;
        int n6 = (n & 0x40000000) != 0 ? 1 : 3;
        block5: while (true) {
            switch (BootstrapMain.flowToken(n6)) {
                case -572562207: {
                    if (n5 < byArray.length && BootstrapMain.opaqueEquals(n5, BootstrapMain.opaqueIdentity(n5), n2)) {
                        byArray[n5] = (byte)(byArray[n5] ^ n3 + n5 * 31);
                        ++n5;
                        n6 = 1;
                        continue block5;
                    }
                    n5 = 0;
                    n6 = 3;
                    continue block5;
                }
                case -736482433: {
                    if (n5 < byArray.length) {
                        n4 = n4 * 1103515245 + 12345;
                        byArray[n5] = (byte)(byArray[n5] ^ n4 >>> 16);
                        ++n5;
                        n6 = 3;
                        continue block5;
                    }
                    n6 = 5;
                    continue block5;
                }
                case -884872715: {
                    return new String(byArray, StandardCharsets.UTF_8);
                }
            }
            n6 = 3;
        }
    }

    private static void printBootMessage() {
        String[] stringArray = BootstrapMain.bootMessageLines();
        for (int i = 0; i < stringArray.length; ++i) {
            System.out.println(BootstrapMain.colorizeLine(stringArray[i], i));
        }
        System.out.print(ANSI_RESET);
    }

    private static String colorizeLine(String string, int n) {
        if (string.isEmpty()) {
            return "";
        }
        boolean[] blArray = BootstrapMain.markHmmChars(string);
        StringBuilder stringBuilder = new StringBuilder(string.length() * 20);
        int n2 = string.length();
        for (int i = 0; i < n2; ++i) {
            char c = string.charAt(i);
            if (blArray[i]) {
                stringBuilder.append("\u001b[1;38;2;255;110;214m").append(c);
                continue;
            }
            float f = ((float)n * 32.0f + (float)i * (260.0f / (float)Math.max(1, n2 - 1))) % 360.0f;
            int[] nArray = BootstrapMain.hsvToRgb(f, 0.75f, 1.0f);
            stringBuilder.append("\u001b[38;2;").append(nArray[0]).append(';').append(nArray[1]).append(';').append(nArray[2]).append('m').append(c);
        }
        stringBuilder.append(ANSI_RESET);
        return stringBuilder.toString();
    }

    private static boolean[] markHmmChars(String string) {
        boolean[] blArray = new boolean[string.length()];
        String string2 = string.toLowerCase();
        String string3 = BootstrapMain.highlightToken();
        int n = string3.length();
        if (n == 0) {
            return blArray;
        }
        int n2 = 0;
        int n3 = -1;
        int n4 = 0;
        block6: while (true) {
            switch (BootstrapMain.flowToken(n4)) {
                case -511900244: {
                    if (n2 < string2.length()) {
                        n4 = 1;
                        continue block6;
                    }
                    n4 = 4;
                    continue block6;
                }
                case -572562207: {
                    n3 = string2.indexOf(string3, n2);
                    n4 = n3 >= 0 ? 2 : 4;
                    continue block6;
                }
                case -642202566: {
                    if (!BootstrapMain.opaqueEquals(n3, BootstrapMain.opaqueIdentity(n3), n)) {
                        n4 = 4;
                        continue block6;
                    }
                    for (int i = 0; i < n && n3 + i < blArray.length; ++i) {
                        blArray[n3 + i] = true;
                    }
                    n2 = n3 + n;
                    n4 = 0;
                    continue block6;
                }
                case -790132048: {
                    return blArray;
                }
            }
            n4 = 0;
        }
    }

    private static int flowToken(int n) {
        return n * 73244475 + -1640531527 ^ 0x7F4A7C15;
    }

    private static int opaqueIdentity(int n) {
        int n2 = 1831565813;
        return (n ^ n2) + -1640531527 - -1640531527 ^ n2;
    }

    private static boolean opaqueEquals(int n, int n2, int n3) {
        int n4;
        int n5 = Integer.rotateLeft(n ^ n3, 7);
        return n5 == (n4 = Integer.rotateLeft(n2 ^ n3, 7));
    }

    private static int[] hsvToRgb(float f, float f2, float f3) {
        float f4 = (f % 360.0f + 360.0f) % 360.0f;
        float f5 = f3 * f2;
        float f6 = f5 * (1.0f - Math.abs(f4 / 60.0f % 2.0f - 1.0f));
        float f7 = f3 - f5;
        float f8 = 0.0f;
        float f9 = 0.0f;
        float f10 = 0.0f;
        if (f4 < 60.0f) {
            f8 = f5;
            f9 = f6;
        } else if (f4 < 120.0f) {
            f8 = f6;
            f9 = f5;
        } else if (f4 < 180.0f) {
            f9 = f5;
            f10 = f6;
        } else if (f4 < 240.0f) {
            f9 = f6;
            f10 = f5;
        } else if (f4 < 300.0f) {
            f8 = f6;
            f10 = f5;
        } else {
            f8 = f5;
            f10 = f6;
        }
        int n = Math.round((f8 + f7) * 255.0f);
        int n2 = Math.round((f9 + f7) * 255.0f);
        int n3 = Math.round((f10 + f7) * 255.0f);
        return new int[]{n, n2, n3};
    }
}

