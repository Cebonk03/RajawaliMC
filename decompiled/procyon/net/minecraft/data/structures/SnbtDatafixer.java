// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.structures;

import net.minecraft.nbt.CompoundTag;
import java.nio.file.Path;
import java.util.stream.Stream;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.data.CachedOutput;
import net.minecraft.nbt.NbtUtils;
import java.nio.file.Files;
import java.nio.file.FileVisitOption;
import java.nio.file.Paths;
import java.io.IOException;
import net.minecraft.server.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.DetectedVersion;

public class SnbtDatafixer
{
    public static void main(final String[] args) throws IOException {
        SharedConstants.setVersion(DetectedVersion.BUILT_IN);
        Bootstrap.bootStrap();
        for (final String string : args) {
            updateInDirectory(string);
        }
    }
    
    private static void updateInDirectory(final String path) throws IOException {
        try (final Stream<Path> stream = Files.walk(Paths.get(path, new String[0]), new FileVisitOption[0])) {
            stream.filter(path1 -> path1.toString().endsWith(".snbt")).forEach(path1 -> {
                try {
                    final String string = Files.readString(path1);
                    final CompoundTag compoundTag = NbtUtils.snbtToStructure(string);
                    final CompoundTag compoundTag2 = StructureUpdater.update(path1.toString(), compoundTag);
                    NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path1, NbtUtils.structureToSnbt(compoundTag2));
                }
                catch (final IOException | CommandSyntaxException var4) {
                    throw new RuntimeException(var4);
                }
                return;
            });
        }
    }
}
