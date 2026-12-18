// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.resources;

import java.util.function.Function;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import net.minecraft.util.IdentifierPattern;
import java.util.List;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import com.mojang.serialization.Codec;

public class ResourceFilterSection
{
    private static final Codec<ResourceFilterSection> CODEC;
    public static final MetadataSectionType<ResourceFilterSection> TYPE;
    private final List<IdentifierPattern> blockList;
    
    public ResourceFilterSection(final List<IdentifierPattern> blockList) {
        this.blockList = List.copyOf((Collection<? extends IdentifierPattern>)blockList);
    }
    
    public boolean isNamespaceFiltered(final String namespace) {
        return this.blockList.stream().anyMatch(pattern -> pattern.namespacePredicate().test(namespace));
    }
    
    public boolean isPathFiltered(final String path) {
        return this.blockList.stream().anyMatch(pattern -> pattern.pathPredicate().test(path));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.list(IdentifierPattern.CODEC).fieldOf("block").forGetter(resourceFilterSection -> resourceFilterSection.blockList)).apply(instance, ResourceFilterSection::new));
        TYPE = new MetadataSectionType<ResourceFilterSection>("filter", ResourceFilterSection.CODEC);
    }
}
