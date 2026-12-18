// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import org.bukkit.Axis;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import net.minecraft.world.level.block.Block;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockFace;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.inventory.CraftItemType;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.Color;
import org.bukkit.Effect;

public class CraftEffect
{
    public static <T> int getDataValue(final Effect effect, final T data) {
        int datavalue = 0;
        Label_0475: {
            switch (effect) {
                case PARTICLES_SCULK_CHARGE:
                case TRIAL_SPAWNER_DETECT_PLAYER:
                case BEE_GROWTH:
                case TURTLE_EGG_PLACEMENT:
                case SMASH_ATTACK:
                case TRIAL_SPAWNER_DETECT_PLAYER_OMINOUS:
                case VILLAGER_PLANT_GROW: {
                    datavalue = (int)data;
                    break;
                }
                case POTION_BREAK:
                case INSTANT_POTION_BREAK: {
                    datavalue = ((Color)data).asRGB();
                    break;
                }
                case RECORD_PLAY: {
                    Preconditions.checkArgument(data == Material.AIR || ((Material)data).isRecord(), "Invalid record type for Material %s!", data);
                    datavalue = Item.getId(CraftItemType.bukkitToMinecraft((Material)data));
                    break;
                }
                case SHOOT_WHITE_SMOKE: {
                    final BlockFace face = (BlockFace)data;
                    Preconditions.checkArgument(face.isCartesian(), String.valueOf(face) + " isn't cartesian");
                    datavalue = CraftBlock.blockFaceToNotch(face).get3DDataValue();
                    break;
                }
                case SMOKE: {
                    switch ((BlockFace)data) {
                        case DOWN:
                        case NORTH_EAST:
                        case NORTH_WEST:
                        case SOUTH_EAST:
                        case SOUTH_WEST:
                        case SELF: {
                            datavalue = 0;
                            break Label_0475;
                        }
                        case UP: {
                            datavalue = 1;
                            break Label_0475;
                        }
                        case NORTH: {
                            datavalue = 2;
                            break Label_0475;
                        }
                        case SOUTH: {
                            datavalue = 3;
                            break Label_0475;
                        }
                        case WEST: {
                            datavalue = 4;
                            break Label_0475;
                        }
                        case EAST: {
                            datavalue = 5;
                            break Label_0475;
                        }
                        default: {
                            throw new IllegalArgumentException("Bad smoke direction!");
                        }
                    }
                    break;
                }
                case STEP_SOUND: {
                    if (data instanceof final Material material) {
                        Preconditions.checkArgument(material.isBlock(), "Material %s is not a block!", data);
                        datavalue = Block.getId(CraftBlockType.bukkitToMinecraft((Material)data).defaultBlockState());
                        break;
                    }
                }
                case PARTICLES_AND_SOUND_BRUSH_BLOCK_COMPLETE: {
                    datavalue = Block.getId(((CraftBlockData)data).getState());
                    break;
                }
                case COMPOSTER_FILL_ATTEMPT:
                case TRIAL_SPAWNER_SPAWN:
                case TRIAL_SPAWNER_SPAWN_MOB_AT:
                case VAULT_ACTIVATE:
                case VAULT_DEACTIVATE:
                case TRIAL_SPAWNER_BECOME_OMINOUS:
                case TRIAL_SPAWNER_SPAWN_ITEM: {
                    datavalue = (((boolean)data) ? 1 : 0);
                    break;
                }
                case BONE_MEAL_USE: {
                    datavalue = (int)data;
                    break;
                }
                case ELECTRIC_SPARK: {
                    if (data == null) {
                        datavalue = -1;
                        break;
                    }
                    switch ((Axis)data) {
                        case X: {
                            datavalue = 0;
                            break Label_0475;
                        }
                        case Y: {
                            datavalue = 1;
                            break Label_0475;
                        }
                        case Z: {
                            datavalue = 2;
                            break Label_0475;
                        }
                        default: {
                            throw new IllegalArgumentException("Bad electric spark axis!");
                        }
                    }
                    break;
                }
                default: {
                    datavalue = 0;
                    break;
                }
            }
        }
        return datavalue;
    }
}
