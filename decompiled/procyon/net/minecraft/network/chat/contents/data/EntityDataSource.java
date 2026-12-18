// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat.contents.data;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import java.util.List;
import java.util.function.Function;
import net.minecraft.advancements.criterion.NbtPredicate;
import net.minecraft.nbt.CompoundTag;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.arguments.selector.EntitySelector;

record EntityDataSource(String selectorPattern, EntitySelector compiledSelector) implements DataSource {
    public static final MapCodec<EntityDataSource> MAP_CODEC;
    
    public EntityDataSource(final String selectorPattern) {
        this(selectorPattern, compileSelector(selectorPattern));
    }
    
    private static EntitySelector compileSelector(final String selectorPattern) {
        try {
            final EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(selectorPattern), true);
            return entitySelectorParser.parse();
        }
        catch (final CommandSyntaxException var2) {
            return null;
        }
    }
    
    @Override
    public Stream<CompoundTag> getData(final CommandSourceStack source) throws CommandSyntaxException {
        if (this.compiledSelector != null) {
            final List<? extends Entity> list = this.compiledSelector.findEntities(source);
            return list.stream().map((Function<? super Object, ? extends CompoundTag>)NbtPredicate::getEntityTagToCompare);
        }
        return Stream.empty();
    }
    
    @Override
    public MapCodec<EntityDataSource> codec() {
        return EntityDataSource.MAP_CODEC;
    }
    
    @Override
    public String toString() {
        return "entity=" + this.selectorPattern;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this != other) {
            if (other instanceof final EntityDataSource entityDataSource) {
                if (this.selectorPattern.equals(entityDataSource.selectorPattern)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.selectorPattern.hashCode();
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.STRING.fieldOf("entity").forGetter(EntityDataSource::selectorPattern)).apply(instance, EntityDataSource::new));
    }
}
