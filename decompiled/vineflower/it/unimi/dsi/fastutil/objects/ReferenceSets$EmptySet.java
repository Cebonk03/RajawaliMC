package it.unimi.dsi.fastutil.objects;

import java.io.Serializable;
import java.util.Set;

public class ReferenceSets$EmptySet<K> extends ReferenceCollections$EmptyCollection<K> implements ReferenceSet<K>, Serializable, Cloneable {
   private static final long serialVersionUID = -7046029254386353129L;

   protected ReferenceSets$EmptySet() {
   }

   @Override
   public boolean remove(Object ok) {
      throw new UnsupportedOperationException();
   }

   @Override
   public Object clone() {
      return ReferenceSets.EMPTY_SET;
   }

   @Override
   public boolean equals(Object o) {
      return o instanceof Set && ((Set)o).isEmpty();
   }

   private Object readResolve() {
      return ReferenceSets.EMPTY_SET;
   }
}
