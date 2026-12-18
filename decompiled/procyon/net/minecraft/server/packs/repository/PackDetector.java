// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.repository;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.attribute.BasicFileAttributes;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import java.util.List;
import java.nio.file.Path;
import net.minecraft.world.level.validation.DirectoryValidator;

public abstract class PackDetector<T>
{
    private final DirectoryValidator validator;
    
    protected PackDetector(final DirectoryValidator validator) {
        this.validator = validator;
    }
    
    public T detectPackResources(final Path path, final List<ForbiddenSymlinkInfo> forbiddenSymlinkInfos) throws IOException {
        Path path2 = path;
        BasicFileAttributes attributes;
        try {
            attributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        catch (final NoSuchFileException var6) {
            return null;
        }
        if (attributes.isSymbolicLink()) {
            this.validator.validateSymlink(path, forbiddenSymlinkInfos);
            if (!forbiddenSymlinkInfos.isEmpty()) {
                return null;
            }
            path2 = Files.readSymbolicLink(path);
            attributes = Files.readAttributes(path2, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        if (!attributes.isDirectory()) {
            return (attributes.isRegularFile() && path2.getFileName().toString().endsWith(".zip")) ? this.createZipPack(path2) : null;
        }
        this.validator.validateKnownDirectory(path2, forbiddenSymlinkInfos);
        if (!forbiddenSymlinkInfos.isEmpty()) {
            return null;
        }
        return Files.isRegularFile(path2.resolve("pack.mcmeta"), new LinkOption[0]) ? this.createDirectoryPack(path2) : null;
    }
    
    protected abstract T createZipPack(final Path p0) throws IOException;
    
    protected abstract T createDirectoryPack(final Path p0) throws IOException;
}
