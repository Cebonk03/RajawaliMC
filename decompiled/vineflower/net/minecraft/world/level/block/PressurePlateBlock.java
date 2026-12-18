package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.universeprojects.api.fenix.InteractSource;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityInteractEvent;

public class PressurePlateBlock extends BasePressurePlateBlock {
   public static final MapCodec<PressurePlateBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(pressurePlate -> pressurePlate.type), propertiesCodec())
         .apply(instance, PressurePlateBlock::new)
   );
   public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

   @Override
   public MapCodec<PressurePlateBlock> codec() {
      return CODEC;
   }

   protected PressurePlateBlock(BlockSetType type, BlockBehaviour.Properties properties) {
      super(properties, type);
      this.registerDefaultState(super.stateDefinition.any().setValue(POWERED, false));
   }

   @Override
   protected int getSignalForState(BlockState state) {
      return state.getValue(POWERED) ? 15 : 0;
   }

   @Override
   protected BlockState setSignalForState(BlockState state, int strength) {
      return state.setValue(POWERED, strength > 0);
   }

   @Override
   protected int getSignalStrength(Level level, BlockPos pos) {
      Class<? extends Entity> clazz = switch (super.type.pressurePlateSensitivity()) {
         case EVERYTHING -> Entity.class;
         case MOBS -> LivingEntity.class;
      };
      Iterator var4 = getEntities(level, BasePressurePlateBlock.TOUCH_AABB.move(pos), clazz).iterator();

      Cancellable cancellable;
      do {
         if (!var4.hasNext()) {
            return 0;
         }

         Entity entity = (Entity)var4.next();
         if (this.getSignalForState(level.getBlockState(pos)) != 0) {
            break;
         }

         if (entity instanceof Player player) {
            cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.PRESSURE_PLATE);
         } else {
            cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
            level.getCraftServer().getPluginManager().callEvent((EntityInteractEvent)cancellable);
         }
      } while (cancellable.isCancelled());

      return 15;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(POWERED);
   }
}
