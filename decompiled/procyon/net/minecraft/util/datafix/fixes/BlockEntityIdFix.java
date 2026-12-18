// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.datafix.fixes;

import com.mojang.datafixers.DataFixUtils;
import com.google.common.collect.Maps;
import java.util.HashMap;
import com.mojang.datafixers.util.Pair;
import java.util.function.Function;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.types.templates.TaggedChoice;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import java.util.Map;
import com.mojang.datafixers.DataFix;

public class BlockEntityIdFix extends DataFix
{
    public static final Map<String, String> ID_MAP;
    
    public BlockEntityIdFix(final Schema outputSchema, final boolean changesType) {
        super(outputSchema, changesType);
    }
    
    public TypeRewriteRule makeRule() {
        final Type<?> type = this.getInputSchema().getType(References.ITEM_STACK);
        final Type<?> type2 = this.getOutputSchema().getType(References.ITEM_STACK);
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType = (TaggedChoice.TaggedChoiceType<String>)this.getInputSchema().findChoiceType(References.BLOCK_ENTITY);
        final TaggedChoice.TaggedChoiceType<String> taggedChoiceType2 = (TaggedChoice.TaggedChoiceType<String>)this.getOutputSchema().findChoiceType(References.BLOCK_ENTITY);
        return TypeRewriteRule.seq(this.convertUnchecked("item stack block entity name hook converter", type, type2), this.fixTypeEverywhere("BlockEntityIdFix", (Type<String>)taggedChoiceType, (Type<String>)taggedChoiceType2, dynamicOps -> pair -> pair.mapFirst(string -> BlockEntityIdFix.ID_MAP.getOrDefault(string, string))));
    }
    
    static {
        ID_MAP = DataFixUtils.make((Map<String, String>)Maps.newHashMap(), map -> {
            map.put("Airportal", "minecraft:end_portal");
            map.put("Banner", "minecraft:banner");
            map.put("Beacon", "minecraft:beacon");
            map.put("Cauldron", "minecraft:brewing_stand");
            map.put("Chest", "minecraft:chest");
            map.put("Comparator", "minecraft:comparator");
            map.put("Control", "minecraft:command_block");
            map.put("DLDetector", "minecraft:daylight_detector");
            map.put("Dropper", "minecraft:dropper");
            map.put("EnchantTable", "minecraft:enchanting_table");
            map.put("EndGateway", "minecraft:end_gateway");
            map.put("EnderChest", "minecraft:ender_chest");
            map.put("FlowerPot", "minecraft:flower_pot");
            map.put("Furnace", "minecraft:furnace");
            map.put("Hopper", "minecraft:hopper");
            map.put("MobSpawner", "minecraft:mob_spawner");
            map.put("Music", "minecraft:noteblock");
            map.put("Piston", "minecraft:piston");
            map.put("RecordPlayer", "minecraft:jukebox");
            map.put("Sign", "minecraft:sign");
            map.put("Skull", "minecraft:skull");
            map.put("Structure", "minecraft:structure_block");
            map.put("Trap", "minecraft:dispenser");
        });
    }
}
