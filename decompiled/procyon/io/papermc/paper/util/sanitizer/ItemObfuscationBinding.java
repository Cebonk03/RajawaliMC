// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util.sanitizer;

import org.spongepowered.configurate.objectmapping.meta.Required;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import java.util.function.UnaryOperator;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Collections;
import java.util.HashMap;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.core.component.DataComponentType;
import java.util.Set;
import net.minecraft.resources.Identifier;
import java.util.Map;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ItemObfuscationBinding
{
    public final ItemObfuscationSession.ObfuscationLevel level;
    private final BoundObfuscationConfiguration base;
    private final Map<Identifier, BoundObfuscationConfiguration> overrides;
    static final Set<DataComponentType<?>> BASE_OVERRIDERS;
    
    public ItemObfuscationBinding(final GlobalConfiguration.Anticheat.Obfuscation.Items items) {
        this.level = (items.enableItemObfuscation ? ItemObfuscationSession.ObfuscationLevel.ALL : ItemObfuscationSession.ObfuscationLevel.OVERSIZED);
        this.base = bind(items.allModels);
        final Map<Identifier, BoundObfuscationConfiguration> overrides = new HashMap<Identifier, BoundObfuscationConfiguration>();
        for (final Map.Entry<Identifier, AssetObfuscationConfiguration> entry : items.modelOverrides.entrySet()) {
            overrides.put(entry.getKey(), bind(entry.getValue()));
        }
        this.overrides = Collections.unmodifiableMap((Map<? extends Identifier, ? extends BoundObfuscationConfiguration>)overrides);
    }
    
    private static BoundObfuscationConfiguration bind(final AssetObfuscationConfiguration config) {
        final Set<DataComponentType<?>> base = new HashSet<DataComponentType<?>>(ItemObfuscationBinding.BASE_OVERRIDERS);
        base.addAll(config.alsoObfuscate());
        base.removeAll(config.dontObfuscate());
        final Map<DataComponentType<?>, BoundObfuscationConfiguration.MutationType> finalStrategy = new HashMap<DataComponentType<?>, BoundObfuscationConfiguration.MutationType>();
        for (final DataComponentType<?> type : base) {
            final UnaryOperator<?> sanitizationOverride = ItemComponentSanitizer.SANITIZATION_OVERRIDES.get(type);
            if (sanitizationOverride != null) {
                finalStrategy.put(type, new BoundObfuscationConfiguration.MutationType.Sanitize(sanitizationOverride));
            }
            else {
                finalStrategy.put(type, BoundObfuscationConfiguration.MutationType.Drop.INSTANCE);
            }
        }
        return new BoundObfuscationConfiguration(config.sanitizeCount(), finalStrategy);
    }
    
    public BoundObfuscationConfiguration getAssetObfuscation(final ItemStack itemStack) {
        if (this.overrides.isEmpty()) {
            return this.base;
        }
        return this.overrides.getOrDefault(itemStack.get((DataComponentType<?>)DataComponents.ITEM_MODEL), this.base);
    }
    
    static {
        BASE_OVERRIDERS = Set.of((DataComponentType[])new DataComponentType[] { DataComponents.MAX_STACK_SIZE, DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.UNBREAKABLE, DataComponents.CUSTOM_NAME, DataComponents.ITEM_NAME, DataComponents.LORE, DataComponents.RARITY, DataComponents.ENCHANTMENTS, DataComponents.CAN_PLACE_ON, DataComponents.CAN_BREAK, DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.TOOLTIP_DISPLAY, DataComponents.REPAIR_COST, DataComponents.USE_REMAINDER, DataComponents.FOOD, DataComponents.DAMAGE_RESISTANT, DataComponents.TOOL, DataComponents.ENCHANTABLE, DataComponents.REPAIRABLE, DataComponents.GLIDER, DataComponents.TOOLTIP_STYLE, DataComponents.DEATH_PROTECTION, DataComponents.STORED_ENCHANTMENTS, DataComponents.MAP_ID, DataComponents.POTION_CONTENTS, DataComponents.SUSPICIOUS_STEW_EFFECTS, DataComponents.WRITABLE_BOOK_CONTENT, DataComponents.WRITTEN_BOOK_CONTENT, DataComponents.CUSTOM_DATA, DataComponents.ENTITY_DATA, DataComponents.BUCKET_ENTITY_DATA, DataComponents.BLOCK_ENTITY_DATA, DataComponents.INSTRUMENT, DataComponents.OMINOUS_BOTTLE_AMPLIFIER, DataComponents.JUKEBOX_PLAYABLE, DataComponents.LODESTONE_TRACKER, DataComponents.FIREWORKS, DataComponents.NOTE_BLOCK_SOUND, DataComponents.BEES, DataComponents.LOCK, DataComponents.CONTAINER_LOOT });
    }
    
    record BoundObfuscationConfiguration(boolean sanitizeCount, Map<DataComponentType<?>, MutationType> patchStrategy) {
        sealed interface MutationType permits Drop, Sanitize
        {
            public enum Drop implements MutationType
            {
                INSTANCE;
            }
            
            record Sanitize(UnaryOperator sanitizer) implements MutationType {}
        }
    }
    
    @ConfigSerializable
    record AssetObfuscationConfiguration(@Required boolean sanitizeCount, Set<DataComponentType<?>> dontObfuscate, Set<DataComponentType<?>> alsoObfuscate) {}
}
