// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.villager;

import net.minecraft.core.Registry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.HolderGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;

record VillagerData(Holder<VillagerType> type, Holder<VillagerProfession> profession, int level) {
    public static final int MIN_VILLAGER_LEVEL = 1;
    public static final int MAX_VILLAGER_LEVEL = 5;
    private static final int[] NEXT_LEVEL_XP_THRESHOLDS;
    public static final Codec<VillagerData> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, VillagerData> STREAM_CODEC;
    
    public VillagerData {
        level = Math.max(1, level);
    }
    
    public VillagerData withType(final Holder<VillagerType> type) {
        return new VillagerData(type, this.profession, this.level);
    }
    
    public VillagerData withType(final HolderGetter.Provider registries, final ResourceKey<VillagerType> type) {
        return this.withType(registries.getOrThrow(type));
    }
    
    public VillagerData withProfession(final Holder<VillagerProfession> profession) {
        return new VillagerData(this.type, profession, this.level);
    }
    
    public VillagerData withProfession(final HolderGetter.Provider registries, final ResourceKey<VillagerProfession> profession) {
        return this.withProfession(registries.getOrThrow(profession));
    }
    
    public VillagerData withLevel(final int level) {
        return new VillagerData(this.type, this.profession, level);
    }
    
    public static int getMinXpPerLevel(final int level) {
        return canLevelUp(level) ? VillagerData.NEXT_LEVEL_XP_THRESHOLDS[level - 1] : 0;
    }
    
    public static int getMaxXpPerLevel(final int level) {
        return canLevelUp(level) ? VillagerData.NEXT_LEVEL_XP_THRESHOLDS[level] : 0;
    }
    
    public static boolean canLevelUp(final int level) {
        return level >= 1 && level < 5;
    }
    
    static {
        NEXT_LEVEL_XP_THRESHOLDS = new int[] { 0, 10, 70, 150, 250 };
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BuiltInRegistries.VILLAGER_TYPE.holderByNameCodec().fieldOf("type").orElseGet(() -> BuiltInRegistries.VILLAGER_TYPE.getOrThrow(VillagerType.PLAINS)).forGetter(villagerData -> villagerData.type), BuiltInRegistries.VILLAGER_PROFESSION.holderByNameCodec().fieldOf("profession").orElseGet(() -> BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(VillagerProfession.NONE)).forGetter(villagerData -> villagerData.profession), Codec.INT.fieldOf("level").orElse(1).forGetter(villagerData -> villagerData.level)).apply(instance, VillagerData::new));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Object>>)ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)Registries.VILLAGER_TYPE), VillagerData::type, (StreamCodec<? super RegistryFriendlyByteBuf, Holder<Object>>)ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)Registries.VILLAGER_PROFESSION), VillagerData::profession, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, VillagerData::level, VillagerData::new);
    }
}
