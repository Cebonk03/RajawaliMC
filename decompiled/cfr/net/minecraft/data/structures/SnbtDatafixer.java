/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.data.structures;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import net.minecraft.DetectedVersion;
import net.minecraft.SharedConstants;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.structures.StructureUpdater;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.Bootstrap;

public class SnbtDatafixer {
    private static transient /* synthetic */ String tzEMTYKCIB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void main(String[] args) throws IOException {
        SharedConstants.setVersion(DetectedVersion.BUILT_IN);
        Bootstrap.bootStrap();
        for (String string : args) {
            SnbtDatafixer.updateInDirectory(string);
        }
    }

    private static void updateInDirectory(String path) throws IOException {
        try (Stream<Path> stream = Files.walk(Paths.get(path, new String[0]), new FileVisitOption[0]);){
            stream.filter(path1 -> path1.toString().endsWith(".snbt")).forEach(path1 -> {
                try {
                    String string = Files.readString(path1);
                    CompoundTag compoundTag = NbtUtils.snbtToStructure(string);
                    CompoundTag compoundTag1 = StructureUpdater.update(path1.toString(), compoundTag);
                    NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path1, NbtUtils.structureToSnbt(compoundTag1));
                }
                catch (CommandSyntaxException | IOException var4) {
                    throw new RuntimeException(var4);
                }
            });
        }
    }
}

