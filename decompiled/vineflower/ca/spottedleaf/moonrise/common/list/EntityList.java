package ca.spottedleaf.moonrise.common.list;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.world.entity.Entity;

public final class EntityList implements Iterable<Entity> {
   private final Int2IntOpenHashMap entityToIndex = new Int2IntOpenHashMap(2, 0.8F);
   private static final Entity[] EMPTY_LIST = new Entity[0];
   private Entity[] entities;
   private int count;

   public EntityList() {
      this.entityToIndex.defaultReturnValue(Integer.MIN_VALUE);
      this.entities = EMPTY_LIST;
   }

   public int size() {
      return this.count;
   }

   public boolean contains(Entity entity) {
      return this.entityToIndex.containsKey(entity.getId());
   }

   public boolean remove(Entity entity) {
      int index = this.entityToIndex.remove(entity.getId());
      if (index == Integer.MIN_VALUE) {
         return false;
      }

      int endIndex = --this.count;
      if (index != endIndex) {
         Entity end = this.entities[endIndex];
         this.entities[index] = end;
         this.entityToIndex.put(end.getId(), index);
      }

      this.entities[endIndex] = null;
      return true;
   }

   public boolean add(Entity entity) {
      int count = this.count;
      int currIndex = this.entityToIndex.putIfAbsent(entity.getId(), count);
      if (currIndex != Integer.MIN_VALUE) {
         return false;
      }

      Entity[] list = this.entities;
      if (list.length == count) {
         list = this.entities = Arrays.copyOf(list, (int)Math.max(4L, count * 2L));
      }

      list[count] = entity;
      this.count = count + 1;
      return true;
   }

   public Entity getChecked(int index) {
      if (index >= 0 && index < this.count) {
         return this.entities[index];
      } else {
         throw new IndexOutOfBoundsException("Index: " + index + " is out of bounds, size: " + this.count);
      }
   }

   public Entity getUnchecked(int index) {
      return this.entities[index];
   }

   public Entity[] getRawData() {
      return this.entities;
   }

   public void clear() {
      this.entityToIndex.clear();
      Arrays.fill(this.entities, 0, this.count, null);
      this.count = 0;
   }

   @Override
   public Iterator<Entity> iterator() {
      return new Iterator<Entity>() {
         private Entity lastRet;
         private int current;

         @Override
         public boolean hasNext() {
            return this.current < EntityList.this.count;
         }

         public Entity next() {
            if (this.current >= EntityList.this.count) {
               throw new NoSuchElementException();
            } else {
               return this.lastRet = EntityList.this.entities[this.current++];
            }
         }

         @Override
         public void remove() {
            Entity lastRet = this.lastRet;
            if (lastRet == null) {
               throw new IllegalStateException();
            }

            this.lastRet = null;
            EntityList.this.remove(lastRet);
            this.current--;
         }
      };
   }
}
