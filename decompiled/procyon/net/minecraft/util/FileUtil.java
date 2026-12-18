// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.nio.file.LinkOption;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import com.mojang.serialization.DataResult;
import java.io.File;
import org.apache.commons.io.FilenameUtils;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.util.Iterator;
import java.io.IOException;
import java.util.regex.Matcher;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import java.util.regex.Pattern;

public class FileUtil
{
    private static final Pattern COPY_COUNTER_PATTERN;
    private static final int MAX_FILE_NAME = 255;
    private static final Pattern RESERVED_WINDOWS_FILENAMES;
    private static final Pattern STRICT_PATH_SEGMENT_CHECK;
    
    public static String sanitizeName(String name) {
        for (final char c : SharedConstants.ILLEGAL_FILE_CHARACTERS) {
            name = name.replace(c, '_');
        }
        return name.replaceAll("[./\"]", "_");
    }
    
    public static String findAvailableName(final Path dirPath, String fileName, final String fileFormat) throws IOException {
        fileName = sanitizeName(fileName);
        if (!isPathPartPortable(fileName)) {
            fileName = "_" + fileName;
        }
        final Matcher matcher = FileUtil.COPY_COUNTER_PATTERN.matcher(fileName);
        int i = 0;
        if (matcher.matches()) {
            fileName = matcher.group("name");
            i = Integer.parseInt(matcher.group("count"));
        }
        if (fileName.length() > 255 - fileFormat.length()) {
            fileName = fileName.substring(0, 255 - fileFormat.length());
        }
        while (true) {
            String string = fileName;
            if (i != 0) {
                final String string2 = " (" + i;
                final int i2 = 255 - string2.length();
                if (fileName.length() > i2) {
                    string = fileName.substring(0, i2);
                }
                string += string2;
            }
            string += fileFormat;
            final Path path = dirPath.resolve(string);
            try {
                final Path path2 = Files.createDirectory(path, (FileAttribute<?>[])new FileAttribute[0]);
                Files.deleteIfExists(path2);
                return dirPath.relativize(path2).toString();
            }
            catch (final FileAlreadyExistsException var8) {
                ++i;
            }
        }
    }
    
    public static boolean isPathNormalized(final Path path) {
        final Path path2 = path.normalize();
        return path2.equals(path);
    }
    
    public static boolean isPathPortable(final Path path) {
        for (final Path path2 : path) {
            if (!isPathPartPortable(path2.toString())) {
                return false;
            }
        }
        return true;
    }
    
    public static boolean isPathPartPortable(final String path) {
        return !FileUtil.RESERVED_WINDOWS_FILENAMES.matcher(path).matches();
    }
    
    public static Path createPathToResource(final Path dirPath, final String locationPath, final String fileFormat) {
        final String string = locationPath + fileFormat;
        final Path path = Paths.get(string, new String[0]);
        if (path.endsWith(fileFormat)) {
            throw new InvalidPathException(string, "empty resource name");
        }
        return dirPath.resolve(path);
    }
    
    public static String getFullResourcePath(final String path) {
        return FilenameUtils.getFullPath(path).replace(File.separator, "/");
    }
    
    public static String normalizeResourcePath(final String path) {
        return FilenameUtils.normalize(path).replace(File.separator, "/");
    }
    
    public static DataResult<List<String>> decomposePath(final String path) {
        int index = path.indexOf(47);
        if (index == -1) {
            return switch (path) {
                case "",  ".",  ".." -> DataResult.error(() -> "Invalid path '" + path);
                default -> containsAllowedCharactersOnly(path) ? DataResult.success(List.of(path)) : DataResult.error(() -> "Invalid path '" + path);
            };
        }
        final List<String> list = new ArrayList<String>();
        int i = 0;
        boolean flag = false;
        while (true) {
            final String substring;
            final String sub = substring = path.substring(i, index);
            switch (substring) {
                case "":
                case ".":
                case "..": {
                    return DataResult.error(() -> "Invalid segment '" + sub + "' in path '" + path);
                }
                default: {
                    if (!containsAllowedCharactersOnly(sub)) {
                        return DataResult.error(() -> "Invalid segment '" + sub + "' in path '" + path);
                    }
                    list.add(sub);
                    if (flag) {
                        return DataResult.success(list);
                    }
                    i = index + 1;
                    index = path.indexOf(47, i);
                    if (index != -1) {
                        continue;
                    }
                    index = path.length();
                    flag = true;
                    continue;
                }
            }
        }
    }
    
    public static Path resolvePath(final Path path, final List<String> subdirectories) {
        final int size = subdirectories.size();
        Path path2 = null;
        switch (size) {
            case 0: {
                path2 = path;
                break;
            }
            case 1: {
                path2 = path.resolve(subdirectories.get(0));
                break;
            }
            default: {
                final String[] strings = new String[size - 1];
                for (int i = 1; i < size; ++i) {
                    strings[i - 1] = subdirectories.get(i);
                }
                path2 = path.resolve(path.getFileSystem().getPath(subdirectories.get(0), strings));
                break;
            }
        }
        return path2;
    }
    
    private static boolean containsAllowedCharactersOnly(final String segment) {
        return FileUtil.STRICT_PATH_SEGMENT_CHECK.matcher(segment).matches();
    }
    
    public static boolean isValidPathSegment(final String segment) {
        return !segment.equals("..") && !segment.equals(".") && containsAllowedCharactersOnly(segment);
    }
    
    public static void validatePath(final String... elements) {
        if (elements.length == 0) {
            throw new IllegalArgumentException("Path must have at least one element");
        }
        for (final String string : elements) {
            if (!isValidPathSegment(string)) {
                throw new IllegalArgumentException("Illegal segment " + string + " in path " + Arrays.toString(elements));
            }
        }
    }
    
    public static void createDirectoriesSafe(final Path path) throws IOException {
        Files.createDirectories(Files.exists(path, new LinkOption[0]) ? path.toRealPath(new LinkOption[0]) : path, (FileAttribute<?>[])new FileAttribute[0]);
    }
    
    static {
        COPY_COUNTER_PATTERN = Pattern.compile("(<name>.*) \\((<count>\\d*)\\)", 66);
        RESERVED_WINDOWS_FILENAMES = Pattern.compile(".*\\.|(?:COM|CLOCK\\$|CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9])(?:\\..*)?", 2);
        STRICT_PATH_SEGMENT_CHECK = Pattern.compile("[-._a-z0-9]+");
    }
}
