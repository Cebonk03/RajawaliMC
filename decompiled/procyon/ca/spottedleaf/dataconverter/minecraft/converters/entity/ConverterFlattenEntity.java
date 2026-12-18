// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.entity;

import java.util.HashMap;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.HelperBlockFlatteningV1450;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class ConverterFlattenEntity extends DataConverter<MapType, MapType>
{
    private static final Map<String, Integer> BLOCK_NAME_TO_ID;
    protected static final int VERSION = 1451;
    protected final String[] paths;
    
    public ConverterFlattenEntity(final String... paths) {
        super(1451, 3);
        this.paths = paths;
    }
    
    private static void register(final String id, final String... paths) {
        MCTypeRegistry.ENTITY.addConverterForId(id, new ConverterFlattenEntity(paths));
    }
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:falling_block", new DataConverter<MapType, MapType>(1451, 3) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                int blockId;
                if (data.hasKey("Block")) {
                    final Number id = data.getNumber("Block");
                    if (id != null) {
                        blockId = id.intValue();
                    }
                    else {
                        blockId = ConverterFlattenEntity.getBlockId(data.getString("Block"));
                    }
                }
                else {
                    final Number tileId = data.getNumber("TileID");
                    if (tileId != null) {
                        blockId = tileId.intValue();
                    }
                    else {
                        blockId = (data.getByte("Tile") & 0xFF);
                    }
                }
                final int blockData = data.getInt("Data") & 0xF;
                data.remove("Block");
                data.remove("Data");
                data.remove("TileID");
                data.remove("Tile");
                data.setMap("BlockState", HelperBlockFlatteningV1450.getNBTForId(blockId << 4 | blockData).copy());
                return null;
            }
        });
        register("minecraft:enderman", "carried", "carriedData", "carriedBlockState");
        register("minecraft:arrow", "inTile", "inData", "inBlockState");
        register("minecraft:spectral_arrow", "inTile", "inData", "inBlockState");
        register("minecraft:egg", "inTile");
        register("minecraft:ender_pearl", "inTile");
        register("minecraft:fireball", "inTile");
        register("minecraft:potion", "inTile");
        register("minecraft:small_fireball", "inTile");
        register("minecraft:snowball", "inTile");
        register("minecraft:wither_skull", "inTile");
        register("minecraft:xp_bottle", "inTile");
        register("minecraft:commandblock_minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:chest_minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:furnace_minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:tnt_minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:hopper_minecart", "DisplayTile", "DisplayData", "DisplayState");
        register("minecraft:spawner_minecart", "DisplayTile", "DisplayData", "DisplayState");
    }
    
    public static int getBlockId(final String block) {
        final Integer ret = ConverterFlattenEntity.BLOCK_NAME_TO_ID.get(block);
        return (ret == null) ? 0 : ret;
    }
    
    @Override
    public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
        if (this.paths.length == 1) {
            data.remove(this.paths[0]);
            return null;
        }
        final String idPath = this.paths[0];
        final String dataPath = this.paths[1];
        final String outputStatePath = this.paths[2];
        int blockId;
        if (data.hasKey(idPath, ObjectType.NUMBER)) {
            blockId = data.getInt(idPath);
        }
        else {
            blockId = getBlockId(data.getString(idPath));
        }
        final int blockData = data.getInt(dataPath) & 0xF;
        data.remove(idPath);
        data.remove(dataPath);
        data.setMap(outputStatePath, HelperBlockFlatteningV1450.getNBTForId(blockId << 4 | blockData).copy());
        return null;
    }
    
    static {
        (BLOCK_NAME_TO_ID = new HashMap<String, Integer>()).put("minecraft:air", 0);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone", 1);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:grass", 2);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dirt", 3);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cobblestone", 4);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:planks", 5);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sapling", 6);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:bedrock", 7);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:flowing_water", 8);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:water", 9);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:flowing_lava", 10);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lava", 11);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sand", 12);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:gravel", 13);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:gold_ore", 14);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:iron_ore", 15);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:coal_ore", 16);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:log", 17);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:leaves", 18);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sponge", 19);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:glass", 20);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lapis_ore", 21);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lapis_block", 22);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dispenser", 23);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sandstone", 24);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:noteblock", 25);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:bed", 26);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:golden_rail", 27);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:detector_rail", 28);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sticky_piston", 29);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:web", 30);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:tallgrass", 31);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:deadbush", 32);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:piston", 33);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:piston_head", 34);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wool", 35);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:piston_extension", 36);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:yellow_flower", 37);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_flower", 38);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brown_mushroom", 39);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_mushroom", 40);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:gold_block", 41);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:iron_block", 42);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:double_stone_slab", 43);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_slab", 44);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brick_block", 45);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:tnt", 46);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:bookshelf", 47);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:mossy_cobblestone", 48);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:obsidian", 49);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:torch", 50);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:fire", 51);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:mob_spawner", 52);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:oak_stairs", 53);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:chest", 54);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:redstone_wire", 55);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:diamond_ore", 56);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:diamond_block", 57);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:crafting_table", 58);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wheat", 59);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:farmland", 60);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:furnace", 61);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lit_furnace", 62);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:standing_sign", 63);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wooden_door", 64);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:ladder", 65);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:rail", 66);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_stairs", 67);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wall_sign", 68);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lever", 69);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_pressure_plate", 70);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:iron_door", 71);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wooden_pressure_plate", 72);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:redstone_ore", 73);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lit_redstone_ore", 74);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:unlit_redstone_torch", 75);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:redstone_torch", 76);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_button", 77);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:snow_layer", 78);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:ice", 79);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:snow", 80);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cactus", 81);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:clay", 82);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:reeds", 83);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:jukebox", 84);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:fence", 85);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:pumpkin", 86);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:netherrack", 87);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:soul_sand", 88);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:glowstone", 89);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:portal", 90);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lit_pumpkin", 91);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cake", 92);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:unpowered_repeater", 93);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:powered_repeater", 94);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stained_glass", 95);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:trapdoor", 96);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:monster_egg", 97);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stonebrick", 98);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brown_mushroom_block", 99);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_mushroom_block", 100);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:iron_bars", 101);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:glass_pane", 102);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:melon_block", 103);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:pumpkin_stem", 104);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:melon_stem", 105);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:vine", 106);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:fence_gate", 107);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brick_stairs", 108);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_brick_stairs", 109);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:mycelium", 110);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:waterlily", 111);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:nether_brick", 112);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:nether_brick_fence", 113);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:nether_brick_stairs", 114);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:nether_wart", 115);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:enchanting_table", 116);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brewing_stand", 117);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cauldron", 118);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_portal", 119);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_portal_frame", 120);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_stone", 121);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dragon_egg", 122);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:redstone_lamp", 123);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lit_redstone_lamp", 124);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:double_wooden_slab", 125);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wooden_slab", 126);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cocoa", 127);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sandstone_stairs", 128);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:emerald_ore", 129);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:ender_chest", 130);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:tripwire_hook", 131);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:tripwire", 132);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:emerald_block", 133);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:spruce_stairs", 134);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:birch_stairs", 135);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:jungle_stairs", 136);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:command_block", 137);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:beacon", 138);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cobblestone_wall", 139);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:flower_pot", 140);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:carrots", 141);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:potatoes", 142);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wooden_button", 143);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:skull", 144);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:anvil", 145);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:trapped_chest", 146);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:light_weighted_pressure_plate", 147);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:heavy_weighted_pressure_plate", 148);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:unpowered_comparator", 149);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:powered_comparator", 150);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:daylight_detector", 151);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:redstone_block", 152);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:quartz_ore", 153);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:hopper", 154);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:quartz_block", 155);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:quartz_stairs", 156);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:activator_rail", 157);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dropper", 158);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stained_hardened_clay", 159);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stained_glass_pane", 160);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:leaves2", 161);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:log2", 162);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:acacia_stairs", 163);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dark_oak_stairs", 164);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:slime", 165);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:barrier", 166);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:iron_trapdoor", 167);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:prismarine", 168);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:sea_lantern", 169);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:hay_block", 170);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:carpet", 171);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:hardened_clay", 172);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:coal_block", 173);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:packed_ice", 174);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:double_plant", 175);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:standing_banner", 176);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:wall_banner", 177);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:daylight_detector_inverted", 178);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_sandstone", 179);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_sandstone_stairs", 180);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:double_stone_slab2", 181);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:stone_slab2", 182);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:spruce_fence_gate", 183);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:birch_fence_gate", 184);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:jungle_fence_gate", 185);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dark_oak_fence_gate", 186);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:acacia_fence_gate", 187);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:spruce_fence", 188);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:birch_fence", 189);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:jungle_fence", 190);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dark_oak_fence", 191);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:acacia_fence", 192);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:spruce_door", 193);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:birch_door", 194);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:jungle_door", 195);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:acacia_door", 196);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:dark_oak_door", 197);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_rod", 198);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:chorus_plant", 199);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:chorus_flower", 200);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purpur_block", 201);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purpur_pillar", 202);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purpur_stairs", 203);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purpur_double_slab", 204);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purpur_slab", 205);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_bricks", 206);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:beetroots", 207);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:grass_path", 208);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:end_gateway", 209);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:repeating_command_block", 210);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:chain_command_block", 211);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:frosted_ice", 212);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:magma", 213);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:nether_wart_block", 214);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_nether_brick", 215);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:bone_block", 216);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:structure_void", 217);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:observer", 218);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:white_shulker_box", 219);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:orange_shulker_box", 220);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:magenta_shulker_box", 221);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:light_blue_shulker_box", 222);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:yellow_shulker_box", 223);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lime_shulker_box", 224);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:pink_shulker_box", 225);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:gray_shulker_box", 226);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:silver_shulker_box", 227);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cyan_shulker_box", 228);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purple_shulker_box", 229);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:blue_shulker_box", 230);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brown_shulker_box", 231);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:green_shulker_box", 232);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_shulker_box", 233);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:black_shulker_box", 234);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:white_glazed_terracotta", 235);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:orange_glazed_terracotta", 236);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:magenta_glazed_terracotta", 237);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:light_blue_glazed_terracotta", 238);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:yellow_glazed_terracotta", 239);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:lime_glazed_terracotta", 240);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:pink_glazed_terracotta", 241);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:gray_glazed_terracotta", 242);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:silver_glazed_terracotta", 243);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:cyan_glazed_terracotta", 244);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:purple_glazed_terracotta", 245);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:blue_glazed_terracotta", 246);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:brown_glazed_terracotta", 247);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:green_glazed_terracotta", 248);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:red_glazed_terracotta", 249);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:black_glazed_terracotta", 250);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:concrete", 251);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:concrete_powder", 252);
        ConverterFlattenEntity.BLOCK_NAME_TO_ID.put("minecraft:structure_block", 255);
    }
}
