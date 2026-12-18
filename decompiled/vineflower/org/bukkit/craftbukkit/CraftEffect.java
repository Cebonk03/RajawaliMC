package org.bukkit.craftbukkit;

import com.google.common.base.Preconditions;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.bukkit.Axis;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.inventory.CraftItemType;

public class CraftEffect {
   public static <T> int getDataValue(Effect effect, T data) {
      int datavalue;
      switch (effect) {
         case PARTICLES_SCULK_CHARGE:
         case TRIAL_SPAWNER_DETECT_PLAYER:
         case BEE_GROWTH:
         case TURTLE_EGG_PLACEMENT:
         case SMASH_ATTACK:
         case TRIAL_SPAWNER_DETECT_PLAYER_OMINOUS:
         case VILLAGER_PLANT_GROW:
            datavalue = (Integer)data;
            break;
         case POTION_BREAK:
         case INSTANT_POTION_BREAK:
            datavalue = ((Color)data).asRGB();
            break;
         case RECORD_PLAY:
            Preconditions.checkArgument(data == Material.AIR || ((Material)data).isRecord(), "Invalid record type for Material %s!", data);
            datavalue = Item.getId(CraftItemType.bukkitToMinecraft((Material)data));
            break;
         case SHOOT_WHITE_SMOKE:
            BlockFace face = (BlockFace)data;
            Preconditions.checkArgument(face.isCartesian(), face + " isn't cartesian");
            datavalue = CraftBlock.blockFaceToNotch(face).get3DDataValue();
            break;
         case SMOKE:
            switch ((BlockFace)data) {
               case DOWN:
               case NORTH_EAST:
               case NORTH_WEST:
               case SOUTH_EAST:
               case SOUTH_WEST:
               case SELF:
                  return 0;
               case UP:
                  return 1;
               case NORTH:
                  return 2;
               case SOUTH:
                  return 3;
               case WEST:
                  return 4;
               case EAST:
                  return 5;
               default:
                  throw new IllegalArgumentException("Bad smoke direction!");
            }
         case STEP_SOUND:
            if (data instanceof Material) {
               Preconditions.checkArgument(((Material)data).isBlock(), "Material %s is not a block!", data);
               datavalue = Block.getId(CraftBlockType.bukkitToMinecraft((Material)data).defaultBlockState());
               break;
            }
         case PARTICLES_AND_SOUND_BRUSH_BLOCK_COMPLETE:
            datavalue = Block.getId(((CraftBlockData)data).getState());
            break;
         case COMPOSTER_FILL_ATTEMPT:
         case TRIAL_SPAWNER_SPAWN:
         case TRIAL_SPAWNER_SPAWN_MOB_AT:
         case VAULT_ACTIVATE:
         case VAULT_DEACTIVATE:
         case TRIAL_SPAWNER_BECOME_OMINOUS:
         case TRIAL_SPAWNER_SPAWN_ITEM:
            datavalue = (Boolean)data ? 1 : 0;
            break;
         case BONE_MEAL_USE:
            datavalue = (Integer)data;
            break;
         case ELECTRIC_SPARK:
            if (data == null) {
               datavalue = -1;
               break;
            } else {
               switch ((Axis)data) {
                  case X:
                     return 0;
                  case Y:
                     return 1;
                  case Z:
                     return 2;
                  default:
                     throw new IllegalArgumentException("Bad electric spark axis!");
               }
            }
         default:
            datavalue = 0;
      }

      return datavalue;
   }
}
