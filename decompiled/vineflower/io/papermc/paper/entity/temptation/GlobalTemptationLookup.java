package io.papermc.paper.entity.temptation;

import it.unimi.dsi.fastutil.objects.ObjectArrays;
import java.util.BitSet;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.animal.frog.FrogAi;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GlobalTemptationLookup {
   private static int registeredPredicateCounter = 0;
   public static final GlobalTemptationLookup.TemptationPredicate BEE_FOOD = register(stack -> stack.is(ItemTags.BEE_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate CHICKEN_FOOD = register(stack -> stack.is(ItemTags.CHICKEN_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate COW_FOOD = register(stack -> stack.is(ItemTags.COW_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate PANDA_FOOD = register(stack -> stack.is(ItemTags.PANDA_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate PIG_CARROT_ON_A_STICK = register(stack -> stack.is(Items.CARROT_ON_A_STICK));
   public static final GlobalTemptationLookup.TemptationPredicate PIG = register(stack -> stack.is(ItemTags.PIG_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate RABBIT_FOOD = register(stack -> stack.is(ItemTags.RABBIT_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate SHEEP_FOOD = register(stack -> stack.is(ItemTags.SHEEP_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate TURTLE_FOOD = register(stack -> stack.is(ItemTags.TURTLE_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate HORSE_FOOD = register(stack -> stack.is(ItemTags.HORSE_TEMPT_ITEMS));
   public static final GlobalTemptationLookup.TemptationPredicate ZOMBIE_HORSE_FOOD = register(stack -> stack.is(ItemTags.ZOMBIE_HORSE_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate LLAMA_TEMPT_ITEMS = register(stack -> stack.is(ItemTags.LLAMA_TEMPT_ITEMS));
   public static final GlobalTemptationLookup.TemptationPredicate STRIDER_TEMPT_ITEMS = register(stack -> stack.is(ItemTags.STRIDER_TEMPT_ITEMS));
   public static final GlobalTemptationLookup.TemptationPredicate CAT_FOOD = register(stack -> stack.is(ItemTags.CAT_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate OCELOT_FOOD = register(stack -> stack.is(ItemTags.OCELOT_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate FROG_TEMPTATIONS = register(FrogAi.getTemptations());
   public static final GlobalTemptationLookup.TemptationPredicate CAMEL_TEMPTATIONS = register(stack -> stack.is(ItemTags.CAMEL_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate AXOLOTL_TEMPTATIONS = register(stack -> stack.is(ItemTags.AXOLOTL_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate GOAT_TEMPTATIONS = register(stack -> stack.is(ItemTags.GOAT_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate ARMADILLO_TEMPTATIONS = register(stack -> stack.is(ItemTags.ARMADILLO_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate SNIFFER_TEMPTATIONS = register(stack -> stack.is(ItemTags.SNIFFER_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate NAUTILUS_TEMPTATIONS = register(stack -> stack.is(ItemTags.NAUTILUS_FOOD));
   public static final GlobalTemptationLookup.TemptationPredicate HAPPY_GHAST_TEMPTATIONS = register(stack -> stack.is(ItemTags.HAPPY_GHAST_FOOD));
   private final BitSet[] precalculatedTemptItems;
   private final BitSet calculatedThisTick = new BitSet();
   private static final ServerPlayer[] EMPTY_PLAYERS = new ServerPlayer[0];
   private ServerPlayer[] players = EMPTY_PLAYERS;

   public GlobalTemptationLookup() {
      this.precalculatedTemptItems = new BitSet[registeredPredicateCounter];

      for (int i = 0; i < this.precalculatedTemptItems.length; i++) {
         this.precalculatedTemptItems[i] = new BitSet();
      }
   }

   public static int indexFor(Predicate<ItemStack> predicate) {
      return predicate instanceof GlobalTemptationLookup.TemptationPredicate temptationPredicate ? temptationPredicate.index() : -1;
   }

   private static GlobalTemptationLookup.TemptationPredicate register(Predicate<ItemStack> predicate) {
      GlobalTemptationLookup.TemptationPredicate val = new GlobalTemptationLookup.TemptationPredicate(registeredPredicateCounter, predicate);
      registeredPredicateCounter++;
      return val;
   }

   public void tick(ServerLevel world) {
      for (int i = 0; i < registeredPredicateCounter; i++) {
         this.precalculatedTemptItems[i].clear();
         this.calculatedThisTick.clear();
      }

      int j = 0;
      ServerPlayer[] array = world.players().toArray(EMPTY_PLAYERS);

      for (int i = 0; i < array.length; i++) {
         ServerPlayer p = array[i];
         if (!p.isSpectator() && p.isAlive()) {
            array[j] = p;
            j++;
         }
      }

      this.players = ObjectArrays.setLength(array, j);
   }

   public boolean isCalculated(int index) {
      return this.calculatedThisTick.get(index);
   }

   public void setCalculated(int index) {
      this.calculatedThisTick.set(index);
   }

   public BitSet getBitSet(int index) {
      return this.precalculatedTemptItems[index];
   }

   public ServerPlayer[] players() {
      return this.players;
   }

   public record TemptationPredicate(int index, Predicate<ItemStack> predicate) implements Predicate<ItemStack> {
      public boolean test(ItemStack itemStack) {
         return this.predicate.test(itemStack);
      }
   }
}
