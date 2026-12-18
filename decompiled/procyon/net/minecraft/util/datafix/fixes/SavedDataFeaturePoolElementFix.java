// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Sets;
import com.google.common.annotations.VisibleForTesting;
import java.util.Optional;
import java.util.List;
import java.util.regex.Matcher;
import com.mojang.serialization.OptionalDynamic;
import com.mojang.serialization.DataResult;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.function.Function;
import com.mojang.serialization.Dynamic;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Set;
import java.util.regex.Pattern;
import com.mojang.datafixers.DataFix;

public class SavedDataFeaturePoolElementFix extends DataFix
{
    private static final Pattern INDEX_PATTERN;
    private static final Set<String> PIECE_TYPE;
    private static final Set<String> FEATURES;
    
    public SavedDataFeaturePoolElementFix(final Schema outputSchema) {
        super(outputSchema, false);
    }
    
    public TypeRewriteRule makeRule() {
        return this.writeFixAndRead("SavedDataFeaturePoolElementFix", this.getInputSchema().getType(References.STRUCTURE_FEATURE), this.getOutputSchema().getType(References.STRUCTURE_FEATURE), SavedDataFeaturePoolElementFix::fixTag);
    }
    
    private static <T> Dynamic<T> fixTag(final Dynamic<T> tag) {
        return tag.update("Children", SavedDataFeaturePoolElementFix::updateChildren);
    }
    
    private static <T> Dynamic<T> updateChildren(final Dynamic<T> data) {
        final DataResult<Object> map = data.asStreamOpt().map((Function<? super Stream<Dynamic<T>>, ?>)SavedDataFeaturePoolElementFix::updateChildren);
        Objects.requireNonNull(data);
        return map.map((Function<? super Object, ?>)data::createList).result().orElse(data);
    }
    
    private static Stream<? extends Dynamic<?>> updateChildren(final Stream<? extends Dynamic<?>> children) {
        return children.map(dynamic -> {
            final String string = dynamic.get("id").asString("");
            if (!SavedDataFeaturePoolElementFix.PIECE_TYPE.contains(string)) {
                return dynamic;
            }
            else {
                final OptionalDynamic<?> optionalDynamic = dynamic.get("pool_element");
                return optionalDynamic.get("element_type").asString("").equals("minecraft:feature_pool_element") ? dynamic.update("pool_element", dynamic1 -> dynamic1.update("feature", SavedDataFeaturePoolElementFix::fixFeature)) : dynamic;
            }
        });
    }
    
    private static <T> OptionalDynamic<T> get(final Dynamic<T> dynamic, final String... path) {
        if (path.length == 0) {
            throw new IllegalArgumentException("Missing path");
        }
        OptionalDynamic<T> optionalDynamic = dynamic.get(path[0]);
        for (int i = 1; i < path.length; ++i) {
            final String string = path[i];
            final Matcher matcher = SavedDataFeaturePoolElementFix.INDEX_PATTERN.matcher(string);
            if (matcher.matches()) {
                final int i2 = Integer.parseInt(matcher.group(1));
                final List<? extends Dynamic<T>> list = optionalDynamic.asList((Function<Dynamic<T>, ? extends Dynamic<T>>)Function.identity());
                if (i2 >= 0 && i2 < list.size()) {
                    optionalDynamic = new OptionalDynamic<T>(dynamic.getOps(), (DataResult<Dynamic<T>>)DataResult.success((Dynamic)list.get(i2)));
                }
                else {
                    optionalDynamic = new OptionalDynamic<T>(dynamic.getOps(), DataResult.error(() -> "Missing id:" + i1));
                }
            }
            else {
                optionalDynamic = optionalDynamic.get(string);
            }
        }
        return optionalDynamic;
    }
    
    @VisibleForTesting
    protected static Dynamic<?> fixFeature(final Dynamic<?> dynamic) {
        final Optional<String> replacement = getReplacement(get(dynamic, "type").asString(""), get(dynamic, "name").asString(""), get(dynamic, "config", "state_provider", "type").asString(""), get(dynamic, "config", "state_provider", "state", "Name").asString(""), get(dynamic, "config", "state_provider", "entries", "[0]", "data", "Name").asString(""), get(dynamic, "config", "foliage_placer", "type").asString(""), get(dynamic, "config", "leaves_provider", "state", "Name").asString(""));
        return replacement.isPresent() ? dynamic.createString(replacement.get()) : dynamic;
    }
    
    private static Optional<String> getReplacement(final String type, final String name, final String stateProviderType, final String state, final String stateProviderName, final String foliagePlacerType, final String leavesState) {
        String string;
        if (!type.isEmpty()) {
            string = type;
        }
        else {
            if (name.isEmpty()) {
                return Optional.empty();
            }
            if ("minecraft:normal_tree".equals(name)) {
                string = "minecraft:tree";
            }
            else {
                string = name;
            }
        }
        if (SavedDataFeaturePoolElementFix.FEATURES.contains(string)) {
            if ("minecraft:random_patch".equals(string)) {
                if ("minecraft:simple_state_provider".equals(stateProviderType)) {
                    if ("minecraft:sweet_berry_bush".equals(state)) {
                        return Optional.of("minecraft:patch_berry_bush");
                    }
                    if ("minecraft:cactus".equals(state)) {
                        return Optional.of("minecraft:patch_cactus");
                    }
                }
                else if ("minecraft:weighted_state_provider".equals(stateProviderType) && ("minecraft:grass".equals(stateProviderName) || "minecraft:fern".equals(stateProviderName))) {
                    return Optional.of("minecraft:patch_taiga_grass");
                }
            }
            else if ("minecraft:block_pile".equals(string)) {
                if (!"minecraft:simple_state_provider".equals(stateProviderType) && !"minecraft:rotated_block_provider".equals(stateProviderType)) {
                    if ("minecraft:weighted_state_provider".equals(stateProviderType)) {
                        if ("minecraft:packed_ice".equals(stateProviderName) || "minecraft:blue_ice".equals(stateProviderName)) {
                            return Optional.of("minecraft:pile_ice");
                        }
                        if ("minecraft:jack_o_lantern".equals(stateProviderName) || "minecraft:pumpkin".equals(stateProviderName)) {
                            return Optional.of("minecraft:pile_pumpkin");
                        }
                    }
                }
                else {
                    if ("minecraft:hay_block".equals(state)) {
                        return Optional.of("minecraft:pile_hay");
                    }
                    if ("minecraft:melon".equals(state)) {
                        return Optional.of("minecraft:pile_melon");
                    }
                    if ("minecraft:snow".equals(state)) {
                        return Optional.of("minecraft:pile_snow");
                    }
                }
            }
            else {
                if ("minecraft:flower".equals(string)) {
                    return Optional.of("minecraft:flower_plain");
                }
                if ("minecraft:tree".equals(string)) {
                    if ("minecraft:acacia_foliage_placer".equals(foliagePlacerType)) {
                        return Optional.of("minecraft:acacia");
                    }
                    if ("minecraft:blob_foliage_placer".equals(foliagePlacerType) && "minecraft:oak_leaves".equals(leavesState)) {
                        return Optional.of("minecraft:oak");
                    }
                    if ("minecraft:pine_foliage_placer".equals(foliagePlacerType)) {
                        return Optional.of("minecraft:pine");
                    }
                    if ("minecraft:spruce_foliage_placer".equals(foliagePlacerType)) {
                        return Optional.of("minecraft:spruce");
                    }
                }
            }
        }
        return Optional.empty();
    }
    
    static {
        INDEX_PATTERN = Pattern.compile("\\[(\\d+)\\]");
        PIECE_TYPE = Sets.newHashSet("minecraft:jigsaw", "minecraft:nvi", "minecraft:pcp", "minecraft:bastionremnant", "minecraft:runtime");
        FEATURES = Sets.newHashSet("minecraft:tree", "minecraft:flower", "minecraft:block_pile", "minecraft:random_patch");
    }
}
