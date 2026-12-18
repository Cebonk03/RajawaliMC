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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
   private static final String[] LIBRARY_REPOSITORIES = new String[]{
      "https://repo1.maven.org/maven2",
      "https://repo.papermc.io/repository/maven-public",
      "https://repo.aikar.co/nexus/content/repositories/aikar",
      "https://libraries.minecraft.net"
   };
   private static final Pattern TIMESTAMPED_SNAPSHOT_PATTERN = Pattern.compile("(.+)-\\d{8}\\.\\d{6}-\\d+");
   private static final String[] BOOT_MESSAGE_PAYLOAD_PARTS = new String[]{
      "05hWoTYjiYIVsflFTGR",
      "pM+5IYvJFGW5j8uoIRX",
      "BQ6Wd6UYWqS3wNhtOSQ",
      "dkvbuOkpn0EYMA3EdQ5",
      "PVvlSehjwoKm0h4YS2a",
      "KlDI/1vaTk6ukf5HFsS",
      "WFv7oUoforaZHEJlft5",
      "wkk3YnoZoHWKpXFgjPG",
      "IeCq1CvolgJD9BrYNWW",
      "Jjp8L67cP6b7Q1ISbzW",
      "q1ASz8alChT7pnyD0vO",
      "REpGaHGwrBNbZ+zeyc/",
      "LD9P4zOVcNELYCmjL+3",
      "f+XEC8EHFboru4OHj0c",
      "xjNjpo1tC+kRrNH7d6b",
      "mYZJAb8CAAaUGsDWPw1",
      "JmWHBCeo45pA",
      "pkXkzdGeePtodEHoYvf",
      "CR/GvLzxE2Zb9Y4uKbN",
      "y0GkLdr9HtSKNKWCVYf",
      "RcE9EA39rcty+QfVgKC",
      "4++Rfnu+q36IAbmAdKp",
      "BuB9ybPCMtTOW2XPlpJ",
      "antd7y57IoEWsLTDu7I",
      "GA7aIrY6dQ5k2mH2+m0",
      "UiYVuscFHu1jQL3uykv",
      "aco+YN3pCl+XMd7cXC5",
      "pvOYWPlMLgCOgEue6J2",
      "g9W8BjhteG+c9HbLeWM",
      "dcf/qqkXjOQabQWSi34",
      "lCMuG4vHRWRcF8RixFT",
      "lOS7R8MhVzndXm/Pfo/",
      "Vxh4g2ovVnL9P1Aj0gv",
      "mnHrhaVD13fJx3kt/cF",
      "lsVxLaHXYwXOcB841Kn",
      "KMqV2BwvLGTO7P+FCF8",
      "f6YrLi5URlt81ePxcw4",
      "cTa6MTSIbXih7AfZ9Bc",
      "EPdnn+aSb+zSi//yc/3",
      "Y/mtDVkAFwcfugddYUP",
      "l0Ee9ZDpStBkZ6dn3HS",
      "WtClPXmX23p9rmfil/Z",
      "rz8oGzwNX4AD7pkEPGr",
      "qakBt0ZJnAazOZ5DxRn",
      "NllVoBNPhja6I7QJT3K",
      "GSog7irerm2+G9hgJuD",
      "DfVE48uqAOdippga7Zi",
      "NVN/RdQ+ihvhbXXXdWu",
      "rlSJV3RTyQCUznbadWd"
   };
   private static final int[] BOOT_MESSAGE_PAYLOAD_ORDER = new int[]{
      20,
      40,
      45,
      17,
      25,
      15,
      8,
      6,
      27,
      10,
      28,
      30,
      7,
      24,
      19,
      43,
      44,
      13,
      42,
      9,
      23,
      29,
      4,
      34,
      37,
      31,
      0,
      11,
      47,
      2,
      32,
      35,
      26,
      21,
      41,
      18,
      22,
      12,
      33,
      3,
      1,
      5,
      38,
      14,
      46,
      36,
      48,
      39,
      16
   };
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

   public static void main(String[] var0) throws Exception {
      Path var1 = currentJarPath().toAbsolutePath().normalize();
      printBootMessage();
      ensureLibrariesAvailable(resolvePrimaryLibrariesRoot(var1));
      String var2 = findJavaExecutable();
      String var3 = String.join(File.pathSeparator, buildClassPath(var1));
      ArrayList var4 = new ArrayList<>(ManagementFactory.getRuntimeMXBean().getInputArguments());
      ArrayList var5 = new ArrayList();
      var5.addAll(var4);
      var5.add(resolveTargetMain());

      for (String var9 : var0) {
         var5.add(var9);
      }

      Process var10 = startTargetProcess(var2, var3, var5);
      System.exit(var10.waitFor());
   }

   private static Process startTargetProcess(String var0, String var1, List<String> var2) throws IOException {
      File var3 = new File(System.getProperty("user.dir", "."));
      if (isWindows()) {
         return startTargetProcessWithArgFile(var0, var1, var2, var3);
      }

      ArrayList var4 = new ArrayList(var2.size() + 1);
      var4.add(var0);
      var4.addAll(var2);
      return startProcess(var4, var1, var3);
   }

   private static Process startTargetProcessWithArgFile(String var0, String var1, List<String> var2, File var3) throws IOException {
      Path var4 = Files.createTempFile("universespigot-launch-", ".args");
      var4.toFile().deleteOnExit();
      StringBuilder var5 = new StringBuilder();

      for (String var7 : var2) {
         var5.append(escapeArgFileArgument(var7)).append(System.lineSeparator());
      }

      Files.writeString(var4, var5.toString(), StandardCharsets.UTF_8);
      ArrayList var8 = new ArrayList(2);
      var8.add(var0);
      var8.add("@" + var4.toAbsolutePath());
      return startProcess(var8, var1, var3);
   }

   private static Process startProcess(List<String> var0, String var1, File var2) throws IOException {
      ProcessBuilder var3 = new ProcessBuilder(var0).directory(var2).inheritIO();
      var3.environment().put("CLASSPATH", var1);
      return var3.start();
   }

   private static String escapeArgFileArgument(String var0) {
      if (var0.isEmpty()) {
         return "\"\"";
      }

      boolean var1 = false;

      for (int var2 = 0; var2 < var0.length(); var2++) {
         char var3 = var0.charAt(var2);
         if (Character.isWhitespace(var3) || var3 == '"') {
            var1 = true;
            break;
         }
      }

      if (!var1) {
         return var0;
      }

      StringBuilder var7 = new StringBuilder(var0.length() + 8);
      var7.append('"');
      int var8 = 0;

      for (int var4 = 0; var4 < var0.length(); var4++) {
         char var5 = var0.charAt(var4);
         if (var5 == '\\') {
            var8++;
         } else if (var5 == '"') {
            for (int var6 = 0; var6 < var8 * 2 + 1; var6++) {
               var7.append('\\');
            }

            var7.append('"');
            var8 = 0;
         } else {
            while (var8-- > 0) {
               var7.append('\\');
            }

            var7.append(var5);
         }
      }

      while (var8-- > 0) {
         var7.append('\\').append('\\');
      }

      var7.append('"');
      return var7.toString();
   }

   private static String findJavaExecutable() {
      String var0 = isWindows() ? "java.exe" : "java";
      return Path.of(System.getProperty("java.home"), "bin", var0).toString();
   }

   private static boolean isWindows() {
      return System.getProperty("os.name", "").toLowerCase().contains("win");
   }

   private static Path currentJarPath() {
      try {
         return Path.of(BootstrapMain.class.getProtectionDomain().getCodeSource().getLocation().toURI());
      } catch (URISyntaxException var1) {
         throw new IllegalStateException("Failed to resolve bootstrap jar path", var1);
      }
   }

   private static List<String> buildClassPath(Path var0) {
      LinkedHashSet var1 = new LinkedHashSet();
      var1.add(var0);
      List var2 = findLibrariesRoots(var0);
      List var3 = loadRequiredLibraries();
      if (!var3.isEmpty()) {
         for (String var13 : var3) {
            Path var14 = resolveLibraryFromRoots(var2, var13);
            if (var14 != null) {
               var1.add(var14.toAbsolutePath().normalize());
            }
         }

         return var1.stream().map(Path::toString).toList();
      } else {
         for (Path var5 : var2) {
            if (Files.isDirectory(var5)) {
               try (Stream var6 = Files.walk(var5)) {
                  var6.filter(var0x -> Files.isRegularFile(var0x) && var0x.toString().endsWith(".jar"))
                     .sorted()
                     .map(var0x -> var0x.toAbsolutePath().normalize())
                     .forEach(var1::add);
               } catch (Exception var11) {
                  throw new IllegalStateException("Failed to enumerate runtime libraries in " + var5, var11);
               }
            }
         }

         return var1.stream().map(Path::toString).toList();
      }
   }

   private static Path resolveLibraryFromRoots(List<Path> var0, String var1) {
      for (Path var3 : var0) {
         Path var4 = resolveLibraryPath(var3, var1);
         if (Files.isRegularFile(var4)) {
            return var4;
         }
      }

      return null;
   }

   private static List<Path> findLibrariesRoots(Path var0) {
      LinkedHashSet var1 = new LinkedHashSet();
      var1.add(Path.of(System.getProperty("user.dir", ".")).resolve("libraries"));
      Path var2 = var0.getParent();
      if (var2 != null) {
         var1.add(var2.resolve("libraries"));
      }

      return new ArrayList<>(var1);
   }

   private static String resolveTargetMain() {
      String var0 = System.getProperty("universespigot.targetMain");
      return var0 != null && !var0.isBlank() ? var0 : "com.universeprojects.bootstrap.BootstrapEntrypoint";
   }

   private static Path resolvePrimaryLibrariesRoot(Path var0) {
      Path var1 = var0.getParent();
      return var1 != null
         ? var1.resolve("libraries").toAbsolutePath().normalize()
         : Path.of(System.getProperty("user.dir", ".")).resolve("libraries").toAbsolutePath().normalize();
   }

   private static void ensureLibrariesAvailable(Path var0) {
      List var1 = loadRequiredLibraries();
      if (!var1.isEmpty()) {
         int var2 = 0;

         for (String var4 : var1) {
            if (!Files.isRegularFile(resolveLibraryPath(var0, var4))) {
               var2++;
            }
         }

         if (var2 != 0) {
            System.out.println("[bootstrap] Missing " + var2 + " runtime libraries. Downloading...");

            for (String var7 : var1) {
               Path var5 = resolveLibraryPath(var0, var7);
               if (!Files.isRegularFile(var5)) {
                  downloadLibrary(var7, var5);
               }
            }

            System.out.println("[bootstrap] Runtime libraries downloaded to " + var0);
         }
      }
   }

   private static List<String> loadRequiredLibraries() {
      InputStream var0 = BootstrapMain.class.getClassLoader().getResourceAsStream("bootstrap-libraries.txt");
      if (var0 == null) {
         return List.of();
      }

      ArrayList var1 = new ArrayList();

      try (BufferedReader var2 = new BufferedReader(new InputStreamReader(var0, StandardCharsets.UTF_8))) {
         String var3;
         while ((var3 = var2.readLine()) != null) {
            String var4 = var3.trim();
            if (!var4.isEmpty() && !var4.startsWith("#")) {
               var1.add(var4);
            }
         }

         return var1;
      } catch (IOException var7) {
         throw new IllegalStateException("Failed to read bootstrap library index", var7);
      }
   }

   private static Path resolveLibraryPath(Path var0, String var1) {
      Path var2 = Path.of(var1.replace('\\', '/')).normalize();
      Path var3 = var0.resolve(var2).normalize();
      if (!var3.startsWith(var0)) {
         throw new IllegalStateException("Invalid library path in index: " + var1);
      } else {
         return var3;
      }
   }

   private static void downloadLibrary(String var0, Path var1) {
      IOException var2 = null;

      for (String var6 : LIBRARY_REPOSITORIES) {
         String var7 = var6 + "/" + var0;

         try {
            downloadFile(var7, var1);
            System.out.println("[bootstrap] Downloaded " + var0 + " from " + var6);
            return;
         } catch (IOException var14) {
            var2 = var14;
            if (var0.endsWith(".jar")) {
               String var8 = var0.substring(0, var0.length() - 4) + ".zip";
               String var9 = var6 + "/" + var8;

               try {
                  downloadFile(var9, var1);
                  System.out.println("[bootstrap] Downloaded " + var0 + " from " + var6 + " (zip artifact)");
                  return;
               } catch (IOException var13) {
                  var2 = var13;
               }
            }

            String var15 = resolveTimestampedSnapshotRelativePath(var0);
            if (var15 != null) {
               String var16 = var6 + "/" + var15;

               try {
                  downloadFile(var16, var1);
                  System.out.println("[bootstrap] Downloaded " + var0 + " from " + var6 + " (timestamped snapshot path)");
                  return;
               } catch (IOException var12) {
                  var2 = var12;
               }
            }

            if (var0.contains("-SNAPSHOT")) {
               try {
                  String var17 = resolveSnapshotRelativePath(var6, var0);
                  if (var17 != null) {
                     String var10 = var6 + "/" + var17;
                     downloadFile(var10, var1);
                     System.out.println("[bootstrap] Downloaded " + var0 + " from " + var6 + " (snapshot metadata)");
                     return;
                  }
               } catch (IOException var11) {
                  var2 = var11;
               }
            }
         }
      }

      throw new IllegalStateException("Failed to download required library " + var0, var2);
   }

   private static String resolveTimestampedSnapshotRelativePath(String var0) {
      String var1 = var0.replace('\\', '/');
      int var2 = var1.lastIndexOf(47);
      if (var2 < 0) {
         return null;
      }

      String var3 = var1.substring(0, var2);
      String var4 = var1.substring(var2 + 1);
      int var5 = var3.lastIndexOf(47);
      if (var5 < 0) {
         return null;
      }

      String var6 = var3.substring(var5 + 1);
      Matcher var7 = TIMESTAMPED_SNAPSHOT_PATTERN.matcher(var6);
      if (!var7.matches()) {
         return null;
      }

      String var8 = var7.group(1) + "-SNAPSHOT";
      String var9 = var3.substring(0, var5 + 1);
      return var9 + var8 + "/" + var4;
   }

   private static String resolveSnapshotRelativePath(String var0, String var1) throws IOException {
      String var2 = var1.replace('\\', '/');
      int var3 = var2.lastIndexOf(47);
      if (var3 < 0) {
         return null;
      }

      String var4 = var2.substring(0, var3);
      String var5 = var2.substring(var3 + 1);
      int var6 = var5.lastIndexOf(46);
      if (var6 < 0) {
         return null;
      }

      String var7 = var5.substring(var6 + 1);
      String var8 = var4.substring(var4.lastIndexOf(47) + 1);
      if (!var8.endsWith("-SNAPSHOT")) {
         return null;
      }

      int var9 = var5.indexOf(var8);
      if (var9 < 0) {
         return null;
      }

      String var10 = var5.substring(0, var9);
      String var11 = var5.substring(var9 + var8.length());
      String var12 = null;
      if (var11.startsWith("-")) {
         var12 = var11.substring(1, var11.length() - (var7.length() + 1));
         if (var12.isEmpty()) {
            var12 = null;
         }
      }

      Document var13 = fetchMetadataDocument(var0 + "/" + var4 + "/maven-metadata.xml");
      String var14 = findSnapshotValue(var13, var7, var12);
      if (var14 == null) {
         var14 = buildSnapshotValue(var13, var8);
      }

      return var14 == null ? null : var4 + "/" + var10 + var14 + var11;
   }

   private static Document fetchMetadataDocument(String var0) throws IOException {
      HttpURLConnection var1 = (HttpURLConnection)new URL(var0).openConnection();
      var1.setConnectTimeout(15000);
      var1.setReadTimeout(60000);
      var1.setInstanceFollowRedirects(true);

      try {
         int var2 = var1.getResponseCode();
         if (var2 != 200) {
            throw new IOException("HTTP " + var2 + " for " + var0);
         }

         try (InputStream var3 = var1.getInputStream()) {
            DocumentBuilderFactory var4 = DocumentBuilderFactory.newInstance();
            var4.setExpandEntityReferences(false);

            try {
               var4.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            } catch (Exception var13) {
            }

            return var4.newDocumentBuilder().parse(var3);
         } catch (Exception var15) {
            throw new IOException("Failed to parse snapshot metadata from " + var0, var15);
         }
      } finally {
         var1.disconnect();
      }
   }

   private static String findSnapshotValue(Document var0, String var1, String var2) {
      NodeList var3 = var0.getElementsByTagName("snapshotVersion");

      for (int var4 = 0; var4 < var3.getLength(); var4++) {
         Element var5 = (Element)var3.item(var4);
         String var6 = childText(var5, "extension");
         String var7 = childText(var5, "classifier");
         String var8 = childText(var5, "value");
         if (var8 != null && Objects.equals(var6, var1) && Objects.equals(var7, var2)) {
            return var8;
         }
      }

      return null;
   }

   private static String buildSnapshotValue(Document var0, String var1) {
      NodeList var2 = var0.getElementsByTagName("snapshot");
      if (var2.getLength() == 0) {
         return null;
      } else {
         Element var3 = (Element)var2.item(0);
         String var4 = childText(var3, "timestamp");
         String var5 = childText(var3, "buildNumber");
         if (var4 != null && var5 != null) {
            String var6 = var1.substring(0, var1.length() - "-SNAPSHOT".length());
            return var6 + "-" + var4 + "-" + var5;
         } else {
            return null;
         }
      }
   }

   private static String childText(Element var0, String var1) {
      NodeList var2 = var0.getElementsByTagName(var1);
      if (var2.getLength() == 0) {
         return null;
      }

      String var3 = var2.item(0).getTextContent();
      if (var3 == null) {
         return null;
      }

      String var4 = var3.trim();
      return var4.isEmpty() ? null : var4;
   }

   private static void downloadFile(String var0, Path var1) throws IOException {
      HttpURLConnection var2 = (HttpURLConnection)new URL(var0).openConnection();
      var2.setConnectTimeout(15000);
      var2.setReadTimeout(60000);
      var2.setInstanceFollowRedirects(true);

      try {
         int var3 = var2.getResponseCode();
         if (var3 != 200) {
            throw new IOException("HTTP " + var3 + " for " + var0);
         }

         Files.createDirectories(var1.getParent());
         Path var4 = var1.resolveSibling(var1.getFileName() + ".part");

         try (InputStream var5 = var2.getInputStream()) {
            Files.copy(var5, var4, StandardCopyOption.REPLACE_EXISTING);
         }

         try {
            Files.move(var4, var1, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (IOException var14) {
            Files.move(var4, var1, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         var2.disconnect();
      }
   }

   private static String[] bootMessageLines() {
      String[] var0 = cachedBootMessageLines;
      if (var0 != null) {
         return var0;
      }

      synchronized (BootstrapMain.class) {
         if (cachedBootMessageLines == null) {
            String var2 = decodeShuffledPayload(BOOT_MESSAGE_PAYLOAD_PARTS, BOOT_MESSAGE_PAYLOAD_ORDER, 1472375131);
            cachedBootMessageLines = var2.split("\n", -1);
         }

         return cachedBootMessageLines;
      }
   }

   private static String highlightToken() {
      String var0 = cachedHighlightToken;
      if (var0 != null) {
         return var0;
      }

      synchronized (BootstrapMain.class) {
         if (cachedHighlightToken == null) {
            cachedHighlightToken = decodePayload("fxhu", -1640913710).toLowerCase();
         }

         return cachedHighlightToken;
      }
   }

   private static String decodeShuffledPayload(String[] var0, int[] var1, int var2) {
      StringBuilder var3 = new StringBuilder();
      int var4 = 0;
      byte var5 = 0;

      while (true) {
         switch (flowToken(var5)) {
            case -790132048:
               return decodePayload(var3.toString(), var2);
            case -642202566:
               var4 = 0;
               var5 = 0;
               break;
            case -572562207:
               if (opaqueEquals(var4, opaqueIdentity(var4), var2)) {
                  int var6 = var1[var4];
                  var3.append(var0[var6]);
                  var4++;
                  var5 = 0;
               } else {
                  var5 = 2;
               }
               break;
            case -511900244:
               if (var4 < var1.length) {
                  var5 = 1;
               } else {
                  var5 = 4;
               }
               break;
            default:
               var5 = 0;
         }
      }
   }

   private static String decodePayload(String var0, int var1) {
      byte[] var2 = Base64.getDecoder().decode(var0);
      int var3 = var1 & 1073741823;
      int var4 = Integer.rotateLeft(var3, 7) ^ -1640531527;
      int var5 = var3 ^ -1515870811;
      int var6 = 0;
      int var7 = (var1 & 1073741824) != 0 ? 1 : 3;

      while (true) {
         switch (flowToken(var7)) {
            case -884872715:
               return new String(var2, StandardCharsets.UTF_8);
            case -736482433:
               if (var6 < var2.length) {
                  var5 = var5 * 1103515245 + 12345;
                  var2[var6] = (byte)(var2[var6] ^ var5 >>> 16);
                  var6++;
                  var7 = 3;
               } else {
                  var7 = 5;
               }
               break;
            case -572562207:
               if (var6 < var2.length && opaqueEquals(var6, opaqueIdentity(var6), var3)) {
                  var2[var6] = (byte)(var2[var6] ^ var4 + var6 * 31);
                  var6++;
                  var7 = 1;
                  break;
               }

               var6 = 0;
               var7 = 3;
               break;
            default:
               var7 = 3;
         }
      }
   }

   private static void printBootMessage() {
      String[] var0 = bootMessageLines();

      for (int var1 = 0; var1 < var0.length; var1++) {
         System.out.println(colorizeLine(var0[var1], var1));
      }

      System.out.print("\u001b[0m");
   }

   private static String colorizeLine(String var0, int var1) {
      if (var0.isEmpty()) {
         return "";
      }

      boolean[] var2 = markHmmChars(var0);
      StringBuilder var3 = new StringBuilder(var0.length() * 20);
      int var4 = var0.length();

      for (int var5 = 0; var5 < var4; var5++) {
         char var6 = var0.charAt(var5);
         if (var2[var5]) {
            var3.append("\u001b[1;38;2;255;110;214m").append(var6);
         } else {
            float var7 = (var1 * 32.0F + var5 * (260.0F / Math.max(1, var4 - 1))) % 360.0F;
            int[] var8 = hsvToRgb(var7, 0.75F, 1.0F);
            var3.append("\u001b[38;2;").append(var8[0]).append(';').append(var8[1]).append(';').append(var8[2]).append('m').append(var6);
         }
      }

      var3.append("\u001b[0m");
      return var3.toString();
   }

   private static boolean[] markHmmChars(String var0) {
      boolean[] var1 = new boolean[var0.length()];
      String var2 = var0.toLowerCase();
      String var3 = highlightToken();
      int var4 = var3.length();
      if (var4 == 0) {
         return var1;
      }

      int var5 = 0;
      int var6 = -1;
      byte var7 = 0;

      while (true) {
         switch (flowToken(var7)) {
            case -790132048:
               return var1;
            case -642202566:
               if (!opaqueEquals(var6, opaqueIdentity(var6), var4)) {
                  var7 = 4;
                  break;
               }

               for (int var8 = 0; var8 < var4 && var6 + var8 < var1.length; var8++) {
                  var1[var6 + var8] = true;
               }

               var5 = var6 + var4;
               var7 = 0;
               break;
            case -572562207:
               var6 = var2.indexOf(var3, var5);
               var7 = (byte)(var6 >= 0 ? 2 : 4);
               break;
            case -511900244:
               if (var5 < var2.length()) {
                  var7 = 1;
               } else {
                  var7 = 4;
               }
               break;
            default:
               var7 = 0;
         }
      }
   }

   private static int flowToken(int var0) {
      return var0 * 73244475 + -1640531527 ^ 2135587861;
   }

   private static int opaqueIdentity(int var0) {
      int var1 = 1831565813;
      return (var0 ^ var1) + -1640531527 - -1640531527 ^ var1;
   }

   private static boolean opaqueEquals(int var0, int var1, int var2) {
      int var3 = Integer.rotateLeft(var0 ^ var2, 7);
      int var4 = Integer.rotateLeft(var1 ^ var2, 7);
      return var3 == var4;
   }

   private static int[] hsvToRgb(float var0, float var1, float var2) {
      float var3 = (var0 % 360.0F + 360.0F) % 360.0F;
      float var4 = var2 * var1;
      float var5 = var4 * (1.0F - Math.abs(var3 / 60.0F % 2.0F - 1.0F));
      float var6 = var2 - var4;
      float var7 = 0.0F;
      float var8 = 0.0F;
      float var9 = 0.0F;
      if (var3 < 60.0F) {
         var7 = var4;
         var8 = var5;
      } else if (var3 < 120.0F) {
         var7 = var5;
         var8 = var4;
      } else if (var3 < 180.0F) {
         var8 = var4;
         var9 = var5;
      } else if (var3 < 240.0F) {
         var8 = var5;
         var9 = var4;
      } else if (var3 < 300.0F) {
         var7 = var5;
         var9 = var4;
      } else {
         var7 = var4;
         var9 = var5;
      }

      int var10 = Math.round((var7 + var6) * 255.0F);
      int var11 = Math.round((var8 + var6) * 255.0F);
      int var12 = Math.round((var9 + var6) * 255.0F);
      return new int[]{var10, var11, var12};
   }
}
