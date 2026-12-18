/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util.sanitizer;

import io.papermc.paper.configuration.GlobalConfiguration;
import io.papermc.paper.util.sanitizer.ItemComponentSanitizer;
import io.papermc.paper.util.sanitizer.ItemObfuscationSession;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Required;

@NullMarked
public final class ItemObfuscationBinding {
    public final ItemObfuscationSession.ObfuscationLevel level;
    private final BoundObfuscationConfiguration base;
    private final Map<Identifier, BoundObfuscationConfiguration> overrides;
    static final Set<DataComponentType<?>> BASE_OVERRIDERS = Set.of(DataComponents.MAX_STACK_SIZE, DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.UNBREAKABLE, DataComponents.CUSTOM_NAME, DataComponents.ITEM_NAME, DataComponents.LORE, DataComponents.RARITY, DataComponents.ENCHANTMENTS, DataComponents.CAN_PLACE_ON, DataComponents.CAN_BREAK, DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.TOOLTIP_DISPLAY, DataComponents.REPAIR_COST, DataComponents.USE_REMAINDER, DataComponents.FOOD, DataComponents.DAMAGE_RESISTANT, DataComponents.TOOL, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE, DataComponents.GLIDER, DataComponents.TOOLTIP_STYLE, DataComponents.DEATH_PROTECTION, DataComponents.STORED_ENCHANTMENTS, DataComponents.MAP_ID, DataComponents.POTION_CONTENTS, DataComponents.SUSPICIOUS_STEW_EFFECTS, DataComponents.WRITABLE_BOOK_CONTENT, DataComponents.WRITTEN_BOOK_CONTENT, DataComponents.CUSTOM_DATA, DataComponents.ENTITY_DATA, DataComponents.BUCKET_ENTITY_DATA, DataComponents.BLOCK_ENTITY_DATA, DataComponents.INSTRUMENT, DataComponents.OMINOUS_BOTTLE_AMPLIFIER, DataComponents.JUKEBOX_PLAYABLE, DataComponents.LODESTONE_TRACKER, DataComponents.FIREWORKS, DataComponents.NOTE_BLOCK_SOUND, DataComponents.BEES, DataComponents.LOCK, DataComponents.CONTAINER_LOOT);
    private static transient /* synthetic */ String sToTwJondb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ItemObfuscationBinding(GlobalConfiguration.Anticheat.Obfuscation.Items items) {
        this.level = items.enableItemObfuscation ? ItemObfuscationSession.ObfuscationLevel.ALL : ItemObfuscationSession.ObfuscationLevel.OVERSIZED;
        this.base = ItemObfuscationBinding.bind(items.allModels);
        HashMap<Identifier, BoundObfuscationConfiguration> overrides = new HashMap<Identifier, BoundObfuscationConfiguration>();
        for (Map.Entry<Identifier, AssetObfuscationConfiguration> entry : items.modelOverrides.entrySet()) {
            overrides.put(entry.getKey(), ItemObfuscationBinding.bind(entry.getValue()));
        }
        this.overrides = Collections.unmodifiableMap(overrides);
    }

    private static BoundObfuscationConfiguration bind(AssetObfuscationConfiguration config) {
        HashSet base = new HashSet(BASE_OVERRIDERS);
        base.addAll(config.alsoObfuscate());
        base.removeAll(config.dontObfuscate());
        HashMap finalStrategy = new HashMap();
        for (DataComponentType dataComponentType : base) {
            UnaryOperator<?> sanitizationOverride = ItemComponentSanitizer.SANITIZATION_OVERRIDES.get(dataComponentType);
            if (sanitizationOverride != null) {
                finalStrategy.put(dataComponentType, new BoundObfuscationConfiguration.MutationType.Sanitize(sanitizationOverride));
                continue;
            }
            finalStrategy.put(dataComponentType, BoundObfuscationConfiguration.MutationType.Drop.INSTANCE);
        }
        return new BoundObfuscationConfiguration(config.sanitizeCount(), finalStrategy);
    }

    public BoundObfuscationConfiguration getAssetObfuscation(ItemStack itemStack) {
        if (this.overrides.isEmpty()) {
            return this.base;
        }
        return this.overrides.getOrDefault(itemStack.get(DataComponents.ITEM_MODEL), this.base);
    }

    @ConfigSerializable
    public record AssetObfuscationConfiguration(@Required boolean sanitizeCount, Set<DataComponentType<?>> dontObfuscate, Set<DataComponentType<?>> alsoObfuscate) {
        private static transient /* synthetic */ String ItdOHrpmkm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public record BoundObfuscationConfiguration(boolean sanitizeCount, Map<DataComponentType<?>, MutationType> patchStrategy) {
        private static transient /* synthetic */ String AMcKCWbpop = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        static sealed interface MutationType {

            public record Sanitize(UnaryOperator sanitizer) implements MutationType
            {
                private static transient /* synthetic */ String MBvBtGCpxd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            }

            public static enum Drop implements MutationType
            {
                INSTANCE;

            }
        }
    }
}

