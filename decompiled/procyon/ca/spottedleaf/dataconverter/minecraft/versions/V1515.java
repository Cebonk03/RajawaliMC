// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Objects;
import java.util.Map;

public final class V1515
{
    private static final int VERSION = 1515;
    public static final Map<String, String> RENAMED_BLOCK_IDS;
    
    public static void register() {
        final int version = 1515;
        final Map<String, String> renamed_BLOCK_IDS = V1515.RENAMED_BLOCK_IDS;
        Objects.requireNonNull(renamed_BLOCK_IDS);
        ConverterAbstractBlockRename.register(version, (Function<String, String>)renamed_BLOCK_IDS::get);
    }
    
    private V1515() {
    }
    
    static {
        RENAMED_BLOCK_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:tube_coral_fan", "minecraft:tube_coral_wall_fan").put("minecraft:brain_coral_fan", "minecraft:brain_coral_wall_fan").put("minecraft:bubble_coral_fan", "minecraft:bubble_coral_wall_fan").put("minecraft:fire_coral_fan", "minecraft:fire_coral_wall_fan").put("minecraft:horn_coral_fan", "minecraft:horn_coral_wall_fan").build());
    }
}
