// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.structure;

import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.CompoundTag;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import com.google.common.base.Preconditions;
import java.util.Iterator;
import java.util.Collections;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import org.bukkit.structure.Structure;
import org.bukkit.NamespacedKey;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.bukkit.structure.StructureManager;

public class CraftStructureManager implements StructureManager
{
    private final StructureTemplateManager structureManager;
    private final RegistryAccess registry;
    
    public CraftStructureManager(final StructureTemplateManager structureManager, final RegistryAccess registry) {
        this.structureManager = structureManager;
        this.registry = registry;
    }
    
    @Override
    public Map<NamespacedKey, Structure> getStructures() {
        final Map<NamespacedKey, Structure> cachedStructures = new HashMap<NamespacedKey, Structure>();
        for (final Map.Entry<Identifier, Optional<StructureTemplate>> entry : this.structureManager.structureRepository.entrySet()) {
            entry.getValue().ifPresent(definedStructure -> cachedStructures.put(CraftNamespacedKey.fromMinecraft(entry.getKey()), new CraftStructure(definedStructure, this.registry)));
        }
        return Collections.unmodifiableMap((Map<? extends NamespacedKey, ? extends Structure>)cachedStructures);
    }
    
    @Override
    public Structure getStructure(final NamespacedKey structureKey) {
        Preconditions.checkArgument(structureKey != null, (Object)"NamespacedKey structureKey cannot be null");
        final Optional<StructureTemplate> definedStructure = this.structureManager.structureRepository.get(CraftNamespacedKey.toMinecraft(structureKey));
        if (definedStructure == null) {
            return null;
        }
        return definedStructure.map(s -> new CraftStructure(s, this.registry)).orElse(null);
    }
    
    @Override
    public Structure loadStructure(final NamespacedKey structureKey, final boolean register) {
        final Identifier minecraftKey = this.createAndValidateMinecraftStructureKey(structureKey);
        Optional<StructureTemplate> structure = this.structureManager.structureRepository.get(minecraftKey);
        structure = ((structure == null) ? Optional.empty() : structure);
        structure = (structure.isPresent() ? structure : this.structureManager.loadFromGenerated(minecraftKey));
        structure = (structure.isPresent() ? structure : this.structureManager.loadFromResource(minecraftKey));
        if (register) {
            this.structureManager.structureRepository.put(minecraftKey, structure);
        }
        return structure.map(s -> new CraftStructure(s, this.registry)).orElse(null);
    }
    
    @Override
    public Structure loadStructure(final NamespacedKey structureKey) {
        return this.loadStructure(structureKey, true);
    }
    
    @Override
    public void saveStructure(final NamespacedKey structureKey) {
        final Identifier minecraftKey = this.createAndValidateMinecraftStructureKey(structureKey);
        this.structureManager.save(minecraftKey);
    }
    
    @Override
    public void saveStructure(final NamespacedKey structureKey, final Structure structure) throws IOException {
        Preconditions.checkArgument(structureKey != null, (Object)"NamespacedKey structure cannot be null");
        Preconditions.checkArgument(structure != null, (Object)"Structure cannot be null");
        final File structureFile = this.getStructureFile(structureKey);
        Files.createDirectories(structureFile.toPath().getParent(), (FileAttribute<?>[])new FileAttribute[0]);
        this.saveStructure(structureFile, structure);
    }
    
    @Override
    public Structure registerStructure(final NamespacedKey structureKey, final Structure structure) {
        Preconditions.checkArgument(structureKey != null, (Object)"NamespacedKey structureKey cannot be null");
        Preconditions.checkArgument(structure != null, (Object)"Structure cannot be null");
        final Identifier minecraftKey = this.createAndValidateMinecraftStructureKey(structureKey);
        final Optional<StructureTemplate> optionalDefinedStructure = Optional.of(((CraftStructure)structure).getHandle());
        final Optional<StructureTemplate> previousStructure = this.structureManager.structureRepository.put(minecraftKey, optionalDefinedStructure);
        return (previousStructure == null) ? null : previousStructure.map(s -> new CraftStructure(s, this.registry)).orElse(null);
    }
    
    @Override
    public Structure unregisterStructure(final NamespacedKey structureKey) {
        Preconditions.checkArgument(structureKey != null, (Object)"NamespacedKey structureKey cannot be null");
        final Identifier minecraftKey = this.createAndValidateMinecraftStructureKey(structureKey);
        final Optional<StructureTemplate> previousStructure = this.structureManager.structureRepository.remove(minecraftKey);
        return (previousStructure == null) ? null : previousStructure.map(s -> new CraftStructure(s, this.registry)).orElse(null);
    }
    
    @Override
    public void deleteStructure(final NamespacedKey structureKey) throws IOException {
        this.deleteStructure(structureKey, true);
    }
    
    @Override
    public void deleteStructure(final NamespacedKey structureKey, final boolean unregister) throws IOException {
        final Identifier key = CraftNamespacedKey.toMinecraft(structureKey);
        if (unregister) {
            this.structureManager.structureRepository.remove(key);
        }
        final Path path = this.structureManager.createAndValidatePathToGeneratedStructure(key, ".nbt");
        Files.deleteIfExists(path);
    }
    
    @Override
    public File getStructureFile(final NamespacedKey structureKey) {
        final Identifier minecraftKey = this.createAndValidateMinecraftStructureKey(structureKey);
        return this.structureManager.createAndValidatePathToGeneratedStructure(minecraftKey, ".nbt").toFile();
    }
    
    @Override
    public Structure loadStructure(final File file) throws IOException {
        Preconditions.checkArgument(file != null, (Object)"File cannot be null");
        final FileInputStream fileinputstream = new FileInputStream(file);
        return this.loadStructure(fileinputstream);
    }
    
    @Override
    public Structure loadStructure(final InputStream inputStream) throws IOException {
        Preconditions.checkArgument(inputStream != null, (Object)"inputStream cannot be null");
        return new CraftStructure(this.structureManager.readStructure(inputStream), this.registry);
    }
    
    @Override
    public void saveStructure(final File file, final Structure structure) throws IOException {
        Preconditions.checkArgument(file != null, (Object)"file cannot be null");
        Preconditions.checkArgument(structure != null, (Object)"structure cannot be null");
        final FileOutputStream fileoutputstream = new FileOutputStream(file);
        this.saveStructure(fileoutputstream, structure);
    }
    
    @Override
    public void saveStructure(final OutputStream outputStream, final Structure structure) throws IOException {
        Preconditions.checkArgument(outputStream != null, (Object)"outputStream cannot be null");
        Preconditions.checkArgument(structure != null, (Object)"structure cannot be null");
        final CompoundTag tag = ((CraftStructure)structure).getHandle().save(new CompoundTag());
        NbtIo.writeCompressed(tag, outputStream);
    }
    
    @Override
    public Structure createStructure() {
        return new CraftStructure(new StructureTemplate(), this.registry);
    }
    
    private Identifier createAndValidateMinecraftStructureKey(final NamespacedKey structureKey) {
        Preconditions.checkArgument(structureKey != null, (Object)"NamespacedKey structureKey cannot be null");
        final Identifier key = CraftNamespacedKey.toMinecraft(structureKey);
        Preconditions.checkArgument(!key.getPath().contains("//"), (Object)"Resource key for Structures can not contain \"//\"");
        return key;
    }
    
    @Override
    public Structure copy(final Structure structure) {
        Preconditions.checkArgument(structure != null, (Object)"Structure cannot be null");
        return new CraftStructure(this.structureManager.readStructure(((CraftStructure)structure).getHandle().save(new CompoundTag())), this.registry);
    }
}
