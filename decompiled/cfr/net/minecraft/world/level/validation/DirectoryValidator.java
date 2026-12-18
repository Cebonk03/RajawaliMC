/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.validation;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.FileVisitor;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;

public class DirectoryValidator {
    private final PathMatcher symlinkTargetAllowList;
    private static transient /* synthetic */ String bovgCVddEe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public DirectoryValidator(PathMatcher symlinkTargetAllowList) {
        this.symlinkTargetAllowList = symlinkTargetAllowList;
    }

    public void validateSymlink(Path directory, List<ForbiddenSymlinkInfo> entries) throws IOException {
        Path symbolicLink = Files.readSymbolicLink(directory);
        if (!this.symlinkTargetAllowList.matches(symbolicLink)) {
            entries.add(new ForbiddenSymlinkInfo(directory, symbolicLink));
        }
    }

    public List<ForbiddenSymlinkInfo> validateSymlink(Path directory) throws IOException {
        ArrayList<ForbiddenSymlinkInfo> list = new ArrayList<ForbiddenSymlinkInfo>();
        this.validateSymlink(directory, list);
        return list;
    }

    public List<ForbiddenSymlinkInfo> validateDirectory(Path directory, boolean validateSymlinks) throws IOException {
        BasicFileAttributes attributes;
        ArrayList<ForbiddenSymlinkInfo> list = new ArrayList<ForbiddenSymlinkInfo>();
        try {
            attributes = Files.readAttributes(directory, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        catch (NoSuchFileException var6) {
            return list;
        }
        if (attributes.isRegularFile()) {
            throw new IOException("Path " + String.valueOf(directory) + " is not a directory");
        }
        if (attributes.isSymbolicLink()) {
            if (!validateSymlinks) {
                this.validateSymlink(directory, list);
                return list;
            }
            directory = Files.readSymbolicLink(directory);
        }
        this.validateKnownDirectory(directory, list);
        return list;
    }

    public void validateKnownDirectory(Path directory, final List<ForbiddenSymlinkInfo> forbiddenSymlinkInfos) throws IOException {
        Files.walkFileTree(directory, (FileVisitor<? super Path>)new SimpleFileVisitor<Path>(){
            private static transient /* synthetic */ String vZehECXiIq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private void validateSymlink(Path path, BasicFileAttributes attributes) throws IOException {
                if (attributes.isSymbolicLink()) {
                    DirectoryValidator.this.validateSymlink(path, forbiddenSymlinkInfos);
                }
            }

            @Override
            public FileVisitResult preVisitDirectory(Path dir, BasicFileAttributes attributes) throws IOException {
                this.validateSymlink(dir, attributes);
                return super.preVisitDirectory(dir, attributes);
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                this.validateSymlink(file, attributes);
                return super.visitFile(file, attributes);
            }
        });
    }
}

