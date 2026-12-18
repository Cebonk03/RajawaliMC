/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.packs.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import org.jspecify.annotations.Nullable;

public abstract class PackDetector<T> {
    private final DirectoryValidator validator;

    protected PackDetector(DirectoryValidator validator) {
        this.validator = validator;
    }

    public @Nullable T detectPackResources(Path path, List<ForbiddenSymlinkInfo> forbiddenSymlinkInfos) throws IOException {
        BasicFileAttributes attributes;
        Path path1 = path;
        try {
            attributes = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        catch (NoSuchFileException var6) {
            return null;
        }
        if (attributes.isSymbolicLink()) {
            this.validator.validateSymlink(path, forbiddenSymlinkInfos);
            if (!forbiddenSymlinkInfos.isEmpty()) {
                return null;
            }
            path1 = Files.readSymbolicLink(path);
            attributes = Files.readAttributes(path1, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }
        if (attributes.isDirectory()) {
            this.validator.validateKnownDirectory(path1, forbiddenSymlinkInfos);
            if (!forbiddenSymlinkInfos.isEmpty()) {
                return null;
            }
            return !Files.isRegularFile(path1.resolve("pack.mcmeta"), new LinkOption[0]) ? null : (T)this.createDirectoryPack(path1);
        }
        return attributes.isRegularFile() && path1.getFileName().toString().endsWith(".zip") ? (T)this.createZipPack(path1) : null;
    }

    protected abstract @Nullable T createZipPack(Path var1) throws IOException;

    protected abstract @Nullable T createDirectoryPack(Path var1) throws IOException;
}

