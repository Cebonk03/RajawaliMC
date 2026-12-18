// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.stats;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.BiFunction;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.UnaryOperator;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.inventory.RecipeBookType;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class RecipeBookSettings
{
    public static final StreamCodec<FriendlyByteBuf, RecipeBookSettings> STREAM_CODEC;
    public static final MapCodec<RecipeBookSettings> MAP_CODEC;
    private TypeSettings crafting;
    private TypeSettings furnace;
    private TypeSettings blastFurnace;
    private TypeSettings smoker;
    
    public RecipeBookSettings() {
        this(TypeSettings.DEFAULT, TypeSettings.DEFAULT, TypeSettings.DEFAULT, TypeSettings.DEFAULT);
    }
    
    private RecipeBookSettings(final TypeSettings crafting, final TypeSettings furnace, final TypeSettings blastFurnace, final TypeSettings smoker) {
        this.crafting = crafting;
        this.furnace = furnace;
        this.blastFurnace = blastFurnace;
        this.smoker = smoker;
    }
    
    @VisibleForTesting
    public TypeSettings getSettings(final RecipeBookType type) {
        return switch (type) {
            default -> throw new MatchException(null, null);
            case CRAFTING -> this.crafting;
            case FURNACE -> this.furnace;
            case BLAST_FURNACE -> this.blastFurnace;
            case SMOKER -> this.smoker;
        };
    }
    
    private void updateSettings(final RecipeBookType type, final UnaryOperator<TypeSettings> updater) {
        switch (type) {
            case CRAFTING: {
                this.crafting = updater.apply(this.crafting);
                break;
            }
            case FURNACE: {
                this.furnace = updater.apply(this.furnace);
                break;
            }
            case BLAST_FURNACE: {
                this.blastFurnace = updater.apply(this.blastFurnace);
                break;
            }
            case SMOKER: {
                this.smoker = updater.apply(this.smoker);
                break;
            }
        }
    }
    
    public boolean isOpen(final RecipeBookType bookType) {
        return this.getSettings(bookType).open;
    }
    
    public void setOpen(final RecipeBookType bookType, final boolean _open) {
        this.updateSettings(bookType, settings -> settings.setOpen(_open));
    }
    
    public boolean isFiltering(final RecipeBookType bookType) {
        return this.getSettings(bookType).filtering;
    }
    
    public void setFiltering(final RecipeBookType bookType, final boolean filtering) {
        this.updateSettings(bookType, settings -> settings.setFiltering(filtering));
    }
    
    public RecipeBookSettings copy() {
        return new RecipeBookSettings(this.crafting, this.furnace, this.blastFurnace, this.smoker);
    }
    
    public void replaceFrom(final RecipeBookSettings other) {
        this.crafting = other.crafting;
        this.furnace = other.furnace;
        this.blastFurnace = other.blastFurnace;
        this.smoker = other.smoker;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, TypeSettings>)TypeSettings.STREAM_CODEC, settings -> settings.crafting, (StreamCodec<? super FriendlyByteBuf, TypeSettings>)TypeSettings.STREAM_CODEC, settings -> settings.furnace, (StreamCodec<? super FriendlyByteBuf, TypeSettings>)TypeSettings.STREAM_CODEC, settings -> settings.blastFurnace, (StreamCodec<? super FriendlyByteBuf, TypeSettings>)TypeSettings.STREAM_CODEC, settings -> settings.smoker, RecipeBookSettings::new);
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TypeSettings.CRAFTING_MAP_CODEC.forGetter(settings -> settings.crafting), TypeSettings.FURNACE_MAP_CODEC.forGetter(settings -> settings.furnace), TypeSettings.BLAST_FURNACE_MAP_CODEC.forGetter(settings -> settings.blastFurnace), TypeSettings.SMOKER_MAP_CODEC.forGetter(settings -> settings.smoker)).apply(instance, RecipeBookSettings::new));
    }
    
    record TypeSettings(boolean open, boolean filtering) {
        public static final TypeSettings DEFAULT;
        public static final MapCodec<TypeSettings> CRAFTING_MAP_CODEC;
        public static final MapCodec<TypeSettings> FURNACE_MAP_CODEC;
        public static final MapCodec<TypeSettings> BLAST_FURNACE_MAP_CODEC;
        public static final MapCodec<TypeSettings> SMOKER_MAP_CODEC;
        public static final StreamCodec<ByteBuf, TypeSettings> STREAM_CODEC;
        
        @Override
        public String toString() {
            return "[open=" + this.open + ", filtering=" + this.filtering;
        }
        
        public TypeSettings setOpen(final boolean _open) {
            return new TypeSettings(_open, this.filtering);
        }
        
        public TypeSettings setFiltering(final boolean filtering) {
            return new TypeSettings(this.open, filtering);
        }
        
        private static MapCodec<TypeSettings> codec(final String openKey, final String filteringKey) {
            return RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.BOOL.optionalFieldOf(openKey, false).forGetter(TypeSettings::open), Codec.BOOL.optionalFieldOf(filteringKey, false).forGetter(TypeSettings::filtering)).apply(instance, TypeSettings::new));
        }
        
        static {
            DEFAULT = new TypeSettings(false, false);
            CRAFTING_MAP_CODEC = codec("isGuiOpen", "isFilteringCraftable");
            FURNACE_MAP_CODEC = codec("isFurnaceGuiOpen", "isFurnaceFilteringCraftable");
            BLAST_FURNACE_MAP_CODEC = codec("isBlastingFurnaceGuiOpen", "isBlastingFurnaceFilteringCraftable");
            SMOKER_MAP_CODEC = codec("isSmokerGuiOpen", "isSmokerFilteringCraftable");
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, TypeSettings::open, (StreamCodec<? super ByteBuf, Boolean>)ByteBufCodecs.BOOL, TypeSettings::filtering, TypeSettings::new);
        }
    }
}
