// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.validation;

import java.nio.file.FileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.NoSuchFileException;
import java.nio.file.LinkOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.nio.file.Path;
import java.nio.file.PathMatcher;

public class DirectoryValidator
{
    private final PathMatcher symlinkTargetAllowList;
    
    public DirectoryValidator(final PathMatcher symlinkTargetAllowList) {
        this.symlinkTargetAllowList = symlinkTargetAllowList;
    }
    
    public void validateSymlink(final Path directory, final List<ForbiddenSymlinkInfo> entries) throws IOException {
        final Path symbolicLink = Files.readSymbolicLink(directory);
        if (!this.symlinkTargetAllowList.matches(symbolicLink)) {
            entries.add(new ForbiddenSymlinkInfo(directory, symbolicLink));
        }
    }
    
    public List<ForbiddenSymlinkInfo> validateSymlink(final Path directory) throws IOException {
        final List<ForbiddenSymlinkInfo> list = new ArrayList<ForbiddenSymlinkInfo>();
        this.validateSymlink(directory, list);
        return list;
    }
    
    public List<ForbiddenSymlinkInfo> validateDirectory(Path directory, final boolean validateSymlinks) throws IOException {
        final List<ForbiddenSymlinkInfo> list = new ArrayList<ForbiddenSymlinkInfo>();
        BasicFileAttributes attributes;
        try {
            attributes = Files.readAttributes(directory, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        catch (final NoSuchFileException var6) {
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
    
    public void validateKnownDirectory(final Path directory, final List<ForbiddenSymlinkInfo> forbiddenSymlinkInfos) throws IOException {
        Files.walkFileTree(directory, new SimpleFileVisitor<Path>() {
            private void validateSymlink(final Path path, final BasicFileAttributes attributes) throws IOException {
                if (attributes.isSymbolicLink()) {
                    DirectoryValidator.this.validateSymlink(path, forbiddenSymlinkInfos);
                }
            }
            
            @Override
            public FileVisitResult preVisitDirectory(final Path dir, final BasicFileAttributes attributes) throws IOException {
                this.validateSymlink(dir, attributes);
                return super.preVisitDirectory(dir, attributes);
            }
            
            @Override
            public FileVisitResult visitFile(final Path file, final BasicFileAttributes attributes) throws IOException {
                this.validateSymlink(file, attributes);
                return super.visitFile(file, attributes);
            }
        });
    }
}
