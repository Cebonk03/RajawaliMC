// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.templatesystem;

import java.util.function.Supplier;
import com.mojang.logging.LogUtils;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.InvalidPathException;
import java.io.OutputStream;
import java.io.FileOutputStream;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.CachedOutput;
import java.nio.file.attribute.FileAttribute;
import ca.spottedleaf.dataconverter.minecraft.MCDataConverter;
import ca.spottedleaf.dataconverter.minecraft.util.Version;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtAccounter;
import java.io.InputStream;
import java.io.FileNotFoundException;
import net.minecraft.util.FastBufferedInputStream;
import java.io.BufferedReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.nio.file.NoSuchFileException;
import net.minecraft.nbt.NbtUtils;
import java.io.Reader;
import org.apache.commons.io.IOUtils;
import net.minecraft.util.FileUtil;
import java.io.File;
import net.minecraft.IdentifierException;
import java.nio.file.FileVisitOption;
import java.nio.file.DirectoryStream;
import java.io.IOException;
import java.io.FileInputStream;
import java.util.function.Consumer;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import net.minecraft.gametest.framework.StructureUtils;
import java.util.Objects;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.SharedConstants;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.LevelResource;
import com.google.common.collect.Maps;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.HolderGetter;
import java.util.List;
import java.nio.file.Path;
import net.minecraft.server.packs.resources.ResourceManager;
import com.mojang.datafixers.DataFixer;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.slf4j.Logger;

public class StructureTemplateManager
{
    private static final Logger LOGGER;
    public static final String STRUCTURE_RESOURCE_DIRECTORY_NAME = "structure";
    private static final String STRUCTURE_GENERATED_DIRECTORY_NAME = "structures";
    private static final String STRUCTURE_FILE_EXTENSION = ".nbt";
    private static final String STRUCTURE_TEXT_FILE_EXTENSION = ".snbt";
    public final Map<Identifier, Optional<StructureTemplate>> structureRepository;
    private final DataFixer fixerUpper;
    private ResourceManager resourceManager;
    private final Path generatedDir;
    private final List<Source> sources;
    private final HolderGetter<Block> blockLookup;
    private static final FileToIdConverter RESOURCE_LISTER;
    
    public StructureTemplateManager(final ResourceManager resourceManager, final LevelStorageSource.LevelStorageAccess levelStorageAccess, final DataFixer fixerUpper, final HolderGetter<Block> blockLookup) {
        this.structureRepository = (Map<Identifier, Optional<StructureTemplate>>)Maps.newConcurrentMap();
        this.resourceManager = resourceManager;
        this.fixerUpper = fixerUpper;
        this.generatedDir = levelStorageAccess.getLevelPath(LevelResource.GENERATED_DIR).normalize();
        this.blockLookup = blockLookup;
        final ImmutableList.Builder<Source> builder = ImmutableList.builder();
        builder.add(new Source(this::loadFromGenerated, this::listGenerated));
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            builder.add(new Source(this::loadFromTestStructures, this::listTestStructures));
        }
        builder.add(new Source(this::loadFromResource, this::listResources));
        this.sources = builder.build();
    }
    
    public StructureTemplate getOrCreate(final Identifier id) {
        final Optional<StructureTemplate> optional = this.get(id);
        if (optional.isPresent()) {
            return optional.get();
        }
        final StructureTemplate structureTemplate = new StructureTemplate();
        this.structureRepository.put(id, Optional.of(structureTemplate));
        return structureTemplate;
    }
    
    public Optional<StructureTemplate> get(final Identifier id) {
        return this.structureRepository.computeIfAbsent(id, this::tryLoad);
    }
    
    public Stream<Identifier> listTemplates() {
        return this.sources.stream().flatMap(source -> source.lister().get()).distinct();
    }
    
    private Optional<StructureTemplate> tryLoad(final Identifier id) {
        for (final Source source : this.sources) {
            try {
                final Optional<StructureTemplate> optional = source.loader().apply(id);
                if (optional.isPresent()) {
                    return optional;
                }
                continue;
            }
            catch (final Exception ex) {}
        }
        return Optional.empty();
    }
    
    public void onResourceManagerReload(final ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
        this.structureRepository.clear();
    }
    
    public Optional<StructureTemplate> loadFromResource(final Identifier id) {
        final Identifier identifier = StructureTemplateManager.RESOURCE_LISTER.idToFile(id);
        return this.load(() -> this.resourceManager.open(identifier), throwable -> StructureTemplateManager.LOGGER.error("Couldn't load structure {}", id, throwable));
    }
    
    private Stream<Identifier> listResources() {
        final Stream<Object> stream = StructureTemplateManager.RESOURCE_LISTER.listMatchingResources(this.resourceManager).keySet().stream();
        final FileToIdConverter resource_LISTER = StructureTemplateManager.RESOURCE_LISTER;
        Objects.requireNonNull(resource_LISTER);
        return (Stream<Identifier>)stream.map((Function<? super Object, ?>)resource_LISTER::fileToId);
    }
    
    private Optional<StructureTemplate> loadFromTestStructures(final Identifier id) {
        return this.loadFromSnbt(id, StructureUtils.testStructuresDir);
    }
    
    private Stream<Identifier> listTestStructures() {
        if (!Files.isDirectory(StructureUtils.testStructuresDir, new LinkOption[0])) {
            return Stream.empty();
        }
        final List<Identifier> list = new ArrayList<Identifier>();
        final Path testStructuresDir = StructureUtils.testStructuresDir;
        final String namespace = "minecraft";
        final String extension = ".snbt";
        final List<Identifier> obj = list;
        Objects.requireNonNull((ArrayList)obj);
        this.listFolderContents(testStructuresDir, namespace, extension, (Consumer<Identifier>)obj::add);
        return list.stream();
    }
    
    public Optional<StructureTemplate> loadFromGenerated(final Identifier id) {
        if (!Files.isDirectory(this.generatedDir, new LinkOption[0])) {
            return Optional.empty();
        }
        final Path path = this.createAndValidatePathToGeneratedStructure(id, ".nbt");
        return this.load(() -> new FileInputStream(path.toFile()), throwable -> StructureTemplateManager.LOGGER.error("Couldn't load structure from {}", path, throwable));
    }
    
    private Stream<Identifier> listGenerated() {
        if (!Files.isDirectory(this.generatedDir, new LinkOption[0])) {
            return Stream.empty();
        }
        try {
            final List<Identifier> list = new ArrayList<Identifier>();
            Path path2 = null;
            try (final DirectoryStream<Path> directoryStream = Files.newDirectoryStream(this.generatedDir, path2 -> Files.isDirectory(path2, new LinkOption[0]))) {
                for (final Path path : directoryStream) {
                    final String string = path.getFileName().toString();
                    final Path resolve;
                    path2 = (resolve = path.resolve("structures"));
                    final String namespace = string;
                    final String extension = ".nbt";
                    final List<Identifier> obj = list;
                    Objects.requireNonNull((ArrayList)obj);
                    this.listFolderContents(resolve, namespace, extension, (Consumer<Identifier>)obj::add);
                }
            }
            return list.stream();
        }
        catch (final IOException var9) {
            return Stream.empty();
        }
    }
    
    private void listFolderContents(final Path folder, final String namespace, final String extension, final Consumer<Identifier> output) {
        final int len = extension.length();
        final Function<String, String> function = (Function<String, String>)(string -> string.substring(0, string.length() - len));
        try (final Stream<Path> stream = Files.find(folder, Integer.MAX_VALUE, (path, basicFileAttributes) -> basicFileAttributes.isRegularFile() && path.toString().endsWith(extension), new FileVisitOption[0])) {
            stream.forEach(path -> {
                try {
                    output.accept(Identifier.fromNamespaceAndPath(namespace, function.apply(this.relativize(folder, path))));
                }
                catch (final IdentifierException var7x) {
                    StructureTemplateManager.LOGGER.error("Invalid location while listing folder {} contents", folder, var7x);
                }
                return;
            });
        }
        catch (final IOException var12) {
            StructureTemplateManager.LOGGER.error("Failed to list folder {} contents", folder, var12);
        }
    }
    
    private String relativize(final Path root, final Path path) {
        return root.relativize(path).toString().replace(File.separator, "/");
    }
    
    private Optional<StructureTemplate> loadFromSnbt(final Identifier id, final Path path) {
        if (!Files.isDirectory(path, new LinkOption[0])) {
            return Optional.empty();
        }
        final Path path2 = FileUtil.createPathToResource(path, id.getPath(), ".snbt");
        try {
            Optional var6;
            try (final BufferedReader bufferedReader = Files.newBufferedReader(path2)) {
                final String string = IOUtils.toString(bufferedReader);
                var6 = Optional.of(this.readStructure(NbtUtils.snbtToStructure(string)));
            }
            return var6;
        }
        catch (final NoSuchFileException var7) {
            return Optional.empty();
        }
        catch (final CommandSyntaxException | IOException var8) {
            StructureTemplateManager.LOGGER.error("Couldn't load structure from {}", path2, var8);
            return Optional.empty();
        }
    }
    
    private Optional<StructureTemplate> load(final InputStreamOpener inputStream, final Consumer<Throwable> onError) {
        try {
            Optional var5;
            try (final InputStream inputStream2 = inputStream.open();
                 final InputStream inputStream3 = new FastBufferedInputStream(inputStream2)) {
                var5 = Optional.of(this.readStructure(inputStream3));
            }
            return var5;
        }
        catch (final FileNotFoundException var6) {
            return Optional.empty();
        }
        catch (final Throwable var7) {
            onError.accept(var7);
            return Optional.empty();
        }
    }
    
    public StructureTemplate readStructure(final InputStream stream) throws IOException {
        final CompoundTag compressed = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        return this.readStructure(compressed);
    }
    
    public StructureTemplate readStructure(final CompoundTag tag) {
        final StructureTemplate structureTemplate = new StructureTemplate();
        final int dataVersion = NbtUtils.getDataVersion(tag, 500);
        structureTemplate.load(this.blockLookup, MCDataConverter.convertTag(MCTypeRegistry.STRUCTURE, tag, dataVersion, Version.getCurrentVersion()));
        return structureTemplate;
    }
    
    public boolean save(final Identifier id) {
        final Optional<StructureTemplate> optional = this.structureRepository.get(id);
        if (optional.isEmpty()) {
            return false;
        }
        final StructureTemplate structureTemplate = optional.get();
        final Path path = this.createAndValidatePathToGeneratedStructure(id, SharedConstants.DEBUG_SAVE_STRUCTURES_AS_SNBT ? ".snbt" : ".nbt");
        final Path parent = path.getParent();
        if (parent == null) {
            return false;
        }
        try {
            Files.createDirectories(Files.exists(parent, new LinkOption[0]) ? parent.toRealPath(new LinkOption[0]) : parent, (FileAttribute<?>[])new FileAttribute[0]);
        }
        catch (final IOException var14) {
            StructureTemplateManager.LOGGER.error("Failed to create parent directory: {}", parent);
            return false;
        }
        final CompoundTag compoundTag = structureTemplate.save(new CompoundTag());
        if (SharedConstants.DEBUG_SAVE_STRUCTURES_AS_SNBT) {
            try {
                NbtToSnbt.writeSnbt(CachedOutput.NO_CACHE, path, NbtUtils.structureToSnbt(compoundTag));
                return true;
            }
            catch (final Throwable var15) {
                return false;
            }
        }
        try (final OutputStream outputStream = new FileOutputStream(path.toFile())) {
            NbtIo.writeCompressed(compoundTag, outputStream);
        }
        catch (final Throwable var16) {
            return false;
        }
        return true;
    }
    
    public Path createAndValidatePathToGeneratedStructure(final Identifier location, final String extension) {
        if (location.getPath().contains("//")) {
            throw new IdentifierException("Invalid resource path: " + String.valueOf(location));
        }
        try {
            final Path path = this.generatedDir.resolve(location.getNamespace());
            final Path path2 = path.resolve("structures");
            final Path path3 = FileUtil.createPathToResource(path2, location.getPath(), extension);
            if (path3.startsWith(this.generatedDir) && FileUtil.isPathNormalized(path3) && FileUtil.isPathPortable(path3)) {
                return path3;
            }
            throw new IdentifierException("Invalid resource path: " + String.valueOf(path3));
        }
        catch (final InvalidPathException var6) {
            throw new IdentifierException("Invalid resource path: " + String.valueOf(location), (Throwable)var6);
        }
    }
    
    public void remove(final Identifier id) {
        this.structureRepository.remove(id);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        RESOURCE_LISTER = new FileToIdConverter("structure", ".nbt");
    }
    
    record Source(Function<Identifier, Optional<StructureTemplate>> loader, Supplier<Stream<Identifier>> lister) {}
    
    @FunctionalInterface
    interface InputStreamOpener
    {
        InputStream open() throws IOException;
    }
}
