// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.OutputStream;
import net.minecraft.commands.Commands;
import net.minecraft.SharedConstants;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.TreeSet;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.locale.Language;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.util.datafix.fixes.ItemSpawnEggFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.BlockStateData;
import net.minecraft.nbt.NbtOps;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Dynamic;
import java.util.Map;
import com.mojang.serialization.JavaOps;
import java.time.temporal.Temporal;
import java.time.Duration;
import net.minecraft.world.item.CreativeModeTabs;
import gg.hoplite.HopliteWorldGenerationFunctions;
import io.papermc.paper.world.worldgen.OptionallyFlatBedrockConditionSource;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import java.io.PrintStream;
import net.minecraft.SuppressForbidden;

@SuppressForbidden(reason = "System.out setup")
public class Bootstrap
{
    public static final PrintStream STDOUT;
    private static volatile boolean isBootstrapped;
    private static final Logger LOGGER;
    public static final AtomicLong bootstrapDuration;
    
    public static void bootStrap() {
        if (!Bootstrap.isBootstrapped) {
            Bootstrap.isBootstrapped = true;
            final Instant instant = Instant.now();
            LaunchEntryPointHandler.enterBootstrappers();
            if (BuiltInRegistries.REGISTRY.keySet().isEmpty()) {
                throw new IllegalStateException("Unable to load registries");
            }
            FireBlock.bootStrap();
            ComposterBlock.bootStrap();
            if (EntityType.getKey(EntityType.PLAYER) == null) {
                throw new IllegalStateException("Failed loading EntityTypes");
            }
            EntitySelectorOptions.bootStrap();
            DispenseItemBehavior.bootStrap();
            CauldronInteraction.bootStrap();
            BuiltInRegistries.bootStrap(() -> {
                OptionallyFlatBedrockConditionSource.bootstrap();
                HopliteWorldGenerationFunctions.init();
                return;
            });
            CreativeModeTabs.validate();
            wrapStreams();
            Bootstrap.bootstrapDuration.set(Duration.between(instant, Instant.now()).toMillis());
            for (int i = 0; i <= 15; ++i) {
                BlockStateData.register(1008 + i, new Dynamic(JavaOps.INSTANCE, Map.of("Name", "minecraft:oak_sign", "Properties", Map.of("rotation", String.valueOf(i)))).convert((DynamicOps)NbtOps.INSTANCE), new Dynamic(JavaOps.INSTANCE, Map.of("Name", "minecraft:standing_sign", "Properties", Map.of("rotation", String.valueOf(i)))).convert((DynamicOps)NbtOps.INSTANCE));
            }
            BlockStateData.register(1440, new Dynamic(JavaOps.INSTANCE, Map.of("Name", "minecraft:portal", "Properties", Map.of("axis", "x"))).convert((DynamicOps)NbtOps.INSTANCE), new Dynamic(JavaOps.INSTANCE, Map.of("Name", "minecraft:portal", "Properties", Map.of("axis", "x"))).convert((DynamicOps)NbtOps.INSTANCE));
            ItemIdFix.ITEM_NAMES.put(409, "minecraft:prismarine_shard");
            ItemIdFix.ITEM_NAMES.put(410, "minecraft:prismarine_crystals");
            ItemIdFix.ITEM_NAMES.put(411, "minecraft:rabbit");
            ItemIdFix.ITEM_NAMES.put(412, "minecraft:cooked_rabbit");
            ItemIdFix.ITEM_NAMES.put(413, "minecraft:rabbit_stew");
            ItemIdFix.ITEM_NAMES.put(414, "minecraft:rabbit_foot");
            ItemIdFix.ITEM_NAMES.put(415, "minecraft:rabbit_hide");
            ItemIdFix.ITEM_NAMES.put(416, "minecraft:armor_stand");
            ItemIdFix.ITEM_NAMES.put(423, "minecraft:mutton");
            ItemIdFix.ITEM_NAMES.put(424, "minecraft:cooked_mutton");
            ItemIdFix.ITEM_NAMES.put(425, "minecraft:banner");
            ItemIdFix.ITEM_NAMES.put(426, "minecraft:end_crystal");
            ItemIdFix.ITEM_NAMES.put(427, "minecraft:spruce_door");
            ItemIdFix.ITEM_NAMES.put(428, "minecraft:birch_door");
            ItemIdFix.ITEM_NAMES.put(429, "minecraft:jungle_door");
            ItemIdFix.ITEM_NAMES.put(430, "minecraft:acacia_door");
            ItemIdFix.ITEM_NAMES.put(431, "minecraft:dark_oak_door");
            ItemIdFix.ITEM_NAMES.put(432, "minecraft:chorus_fruit");
            ItemIdFix.ITEM_NAMES.put(433, "minecraft:chorus_fruit_popped");
            ItemIdFix.ITEM_NAMES.put(434, "minecraft:beetroot");
            ItemIdFix.ITEM_NAMES.put(435, "minecraft:beetroot_seeds");
            ItemIdFix.ITEM_NAMES.put(436, "minecraft:beetroot_soup");
            ItemIdFix.ITEM_NAMES.put(437, "minecraft:dragon_breath");
            ItemIdFix.ITEM_NAMES.put(438, "minecraft:splash_potion");
            ItemIdFix.ITEM_NAMES.put(439, "minecraft:spectral_arrow");
            ItemIdFix.ITEM_NAMES.put(440, "minecraft:tipped_arrow");
            ItemIdFix.ITEM_NAMES.put(441, "minecraft:lingering_potion");
            ItemIdFix.ITEM_NAMES.put(442, "minecraft:shield");
            ItemIdFix.ITEM_NAMES.put(443, "minecraft:elytra");
            ItemIdFix.ITEM_NAMES.put(444, "minecraft:spruce_boat");
            ItemIdFix.ITEM_NAMES.put(445, "minecraft:birch_boat");
            ItemIdFix.ITEM_NAMES.put(446, "minecraft:jungle_boat");
            ItemIdFix.ITEM_NAMES.put(447, "minecraft:acacia_boat");
            ItemIdFix.ITEM_NAMES.put(448, "minecraft:dark_oak_boat");
            ItemIdFix.ITEM_NAMES.put(449, "minecraft:totem_of_undying");
            ItemIdFix.ITEM_NAMES.put(450, "minecraft:shulker_shell");
            ItemIdFix.ITEM_NAMES.put(452, "minecraft:iron_nugget");
            ItemIdFix.ITEM_NAMES.put(453, "minecraft:knowledge_book");
            ItemSpawnEggFix.ID_TO_ENTITY[23] = "Arrow";
        }
    }
    
    private static <T> void checkTranslations(final Iterable<T> objects, final Function<T, String> objectToKeyFunction, final Set<String> translationSet) {
        final Language instance = Language.getInstance();
        objects.forEach(object -> {
            final String string = objectToKeyFunction.apply(object);
            if (!instance.has(string)) {
                translationSet.add(string);
            }
        });
    }
    
    private static void checkGameruleTranslations(final Set<String> translations) {
        final Language instance = Language.getInstance();
        final GameRules gameRules = new GameRules(FeatureFlags.REGISTRY.allFlags());
        gameRules.visitGameRuleTypes(new GameRuleTypeVisitor() {
            @Override
            public <T> void visit(final GameRule<T> rule) {
                if (!instance.has(rule.getDescriptionId())) {
                    translations.add(rule.id());
                }
            }
        });
    }
    
    public static Set<String> getMissingTranslations() {
        final Set<String> set = new TreeSet<String>();
        checkTranslations(BuiltInRegistries.ATTRIBUTE, Attribute::getDescriptionId, set);
        checkTranslations(BuiltInRegistries.ENTITY_TYPE, EntityType::getDescriptionId, set);
        checkTranslations(BuiltInRegistries.MOB_EFFECT, MobEffect::getDescriptionId, set);
        checkTranslations(BuiltInRegistries.ITEM, Item::getDescriptionId, set);
        checkTranslations(BuiltInRegistries.BLOCK, BlockBehaviour::getDescriptionId, set);
        checkTranslations((Iterable<Identifier>)BuiltInRegistries.CUSTOM_STAT, identifier -> "stat." + identifier.toString().replace(':', '.'), set);
        checkGameruleTranslations(set);
        return set;
    }
    
    public static void checkBootstrapCalled(final Supplier<String> callSite) {
        if (!Bootstrap.isBootstrapped) {
            throw createBootstrapException(callSite);
        }
    }
    
    private static RuntimeException createBootstrapException(final Supplier<String> callSite) {
        try {
            final String string = callSite.get();
            return new IllegalArgumentException("Not bootstrapped (called from " + string);
        }
        catch (final Exception var3) {
            final RuntimeException runtimeException = new IllegalArgumentException("Not bootstrapped (failed to resolve location)");
            runtimeException.addSuppressed(var3);
            return runtimeException;
        }
    }
    
    public static void validate() {
        checkBootstrapCalled(() -> "validate");
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            getMissingTranslations().forEach(string -> Bootstrap.LOGGER.error("Missing translations: {}", string));
            Commands.validate();
        }
    }
    
    private static void wrapStreams() {
        if (Bootstrap.LOGGER.isDebugEnabled()) {
            System.setErr(new DebugLoggedPrintStream("STDERR", System.err));
            System.setOut(new DebugLoggedPrintStream("STDOUT", Bootstrap.STDOUT));
        }
        else {
            System.setErr(new LoggedPrintStream("STDERR", System.err));
            System.setOut(new LoggedPrintStream("STDOUT", Bootstrap.STDOUT));
        }
    }
    
    public static void realStdoutPrintln(final String message) {
        Bootstrap.STDOUT.println(message);
    }
    
    static {
        STDOUT = System.out;
        LOGGER = LogUtils.getLogger();
        bootstrapDuration = new AtomicLong(-1L);
    }
}
