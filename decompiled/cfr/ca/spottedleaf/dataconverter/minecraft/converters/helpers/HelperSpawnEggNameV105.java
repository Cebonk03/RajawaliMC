/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

public final class HelperSpawnEggNameV105 {
    private static final String[] ID_TO_STRING = new String[256];
    private static transient /* synthetic */ String SkZsMenbZt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static String getSpawnNameFromId(short id) {
        return ID_TO_STRING[id & 0xFF];
    }

    static {
        HelperSpawnEggNameV105.ID_TO_STRING[1] = "Item";
        HelperSpawnEggNameV105.ID_TO_STRING[2] = "XPOrb";
        HelperSpawnEggNameV105.ID_TO_STRING[7] = "ThrownEgg";
        HelperSpawnEggNameV105.ID_TO_STRING[8] = "LeashKnot";
        HelperSpawnEggNameV105.ID_TO_STRING[9] = "Painting";
        HelperSpawnEggNameV105.ID_TO_STRING[10] = "Arrow";
        HelperSpawnEggNameV105.ID_TO_STRING[11] = "Snowball";
        HelperSpawnEggNameV105.ID_TO_STRING[12] = "Fireball";
        HelperSpawnEggNameV105.ID_TO_STRING[13] = "SmallFireball";
        HelperSpawnEggNameV105.ID_TO_STRING[14] = "ThrownEnderpearl";
        HelperSpawnEggNameV105.ID_TO_STRING[15] = "EyeOfEnderSignal";
        HelperSpawnEggNameV105.ID_TO_STRING[16] = "ThrownPotion";
        HelperSpawnEggNameV105.ID_TO_STRING[17] = "ThrownExpBottle";
        HelperSpawnEggNameV105.ID_TO_STRING[18] = "ItemFrame";
        HelperSpawnEggNameV105.ID_TO_STRING[19] = "WitherSkull";
        HelperSpawnEggNameV105.ID_TO_STRING[20] = "PrimedTnt";
        HelperSpawnEggNameV105.ID_TO_STRING[21] = "FallingSand";
        HelperSpawnEggNameV105.ID_TO_STRING[22] = "FireworksRocketEntity";
        HelperSpawnEggNameV105.ID_TO_STRING[23] = "TippedArrow";
        HelperSpawnEggNameV105.ID_TO_STRING[24] = "SpectralArrow";
        HelperSpawnEggNameV105.ID_TO_STRING[25] = "ShulkerBullet";
        HelperSpawnEggNameV105.ID_TO_STRING[26] = "DragonFireball";
        HelperSpawnEggNameV105.ID_TO_STRING[30] = "ArmorStand";
        HelperSpawnEggNameV105.ID_TO_STRING[41] = "Boat";
        HelperSpawnEggNameV105.ID_TO_STRING[42] = "MinecartRideable";
        HelperSpawnEggNameV105.ID_TO_STRING[43] = "MinecartChest";
        HelperSpawnEggNameV105.ID_TO_STRING[44] = "MinecartFurnace";
        HelperSpawnEggNameV105.ID_TO_STRING[45] = "MinecartTNT";
        HelperSpawnEggNameV105.ID_TO_STRING[46] = "MinecartHopper";
        HelperSpawnEggNameV105.ID_TO_STRING[47] = "MinecartSpawner";
        HelperSpawnEggNameV105.ID_TO_STRING[40] = "MinecartCommandBlock";
        HelperSpawnEggNameV105.ID_TO_STRING[50] = "Creeper";
        HelperSpawnEggNameV105.ID_TO_STRING[51] = "Skeleton";
        HelperSpawnEggNameV105.ID_TO_STRING[52] = "Spider";
        HelperSpawnEggNameV105.ID_TO_STRING[53] = "Giant";
        HelperSpawnEggNameV105.ID_TO_STRING[54] = "Zombie";
        HelperSpawnEggNameV105.ID_TO_STRING[55] = "Slime";
        HelperSpawnEggNameV105.ID_TO_STRING[56] = "Ghast";
        HelperSpawnEggNameV105.ID_TO_STRING[57] = "PigZombie";
        HelperSpawnEggNameV105.ID_TO_STRING[58] = "Enderman";
        HelperSpawnEggNameV105.ID_TO_STRING[59] = "CaveSpider";
        HelperSpawnEggNameV105.ID_TO_STRING[60] = "Silverfish";
        HelperSpawnEggNameV105.ID_TO_STRING[61] = "Blaze";
        HelperSpawnEggNameV105.ID_TO_STRING[62] = "LavaSlime";
        HelperSpawnEggNameV105.ID_TO_STRING[63] = "EnderDragon";
        HelperSpawnEggNameV105.ID_TO_STRING[64] = "WitherBoss";
        HelperSpawnEggNameV105.ID_TO_STRING[65] = "Bat";
        HelperSpawnEggNameV105.ID_TO_STRING[66] = "Witch";
        HelperSpawnEggNameV105.ID_TO_STRING[67] = "Endermite";
        HelperSpawnEggNameV105.ID_TO_STRING[68] = "Guardian";
        HelperSpawnEggNameV105.ID_TO_STRING[69] = "Shulker";
        HelperSpawnEggNameV105.ID_TO_STRING[90] = "Pig";
        HelperSpawnEggNameV105.ID_TO_STRING[91] = "Sheep";
        HelperSpawnEggNameV105.ID_TO_STRING[92] = "Cow";
        HelperSpawnEggNameV105.ID_TO_STRING[93] = "Chicken";
        HelperSpawnEggNameV105.ID_TO_STRING[94] = "Squid";
        HelperSpawnEggNameV105.ID_TO_STRING[95] = "Wolf";
        HelperSpawnEggNameV105.ID_TO_STRING[96] = "MushroomCow";
        HelperSpawnEggNameV105.ID_TO_STRING[97] = "SnowMan";
        HelperSpawnEggNameV105.ID_TO_STRING[98] = "Ozelot";
        HelperSpawnEggNameV105.ID_TO_STRING[99] = "VillagerGolem";
        HelperSpawnEggNameV105.ID_TO_STRING[100] = "EntityHorse";
        HelperSpawnEggNameV105.ID_TO_STRING[101] = "Rabbit";
        HelperSpawnEggNameV105.ID_TO_STRING[120] = "Villager";
        HelperSpawnEggNameV105.ID_TO_STRING[200] = "EnderCrystal";
    }
}

