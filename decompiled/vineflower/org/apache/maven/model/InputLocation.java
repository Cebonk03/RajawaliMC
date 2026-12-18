package org.apache.maven.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class InputLocation implements Serializable, Cloneable, InputLocationTracker {
   private int lineNumber = -1;
   private int columnNumber = -1;
   private InputSource source;
   private Map<Object, InputLocation> locations;
   private InputLocation location;

   public InputLocation(int lineNumber, int columnNumber) {
      this.lineNumber = lineNumber;
      this.columnNumber = columnNumber;
   }

   public InputLocation(int lineNumber, int columnNumber, InputSource source) {
      this.lineNumber = lineNumber;
      this.columnNumber = columnNumber;
      this.source = source;
   }

   public InputLocation clone() {
      try {
         InputLocation copy = (InputLocation)super.clone();
         if (copy.locations != null) {
            copy.locations = new LinkedHashMap<>(copy.locations);
         }

         return copy;
      } catch (Exception ex) {
         throw (RuntimeException)new UnsupportedOperationException(this.getClass().getName() + " does not support clone()").initCause(ex);
      }
   }

   public int getColumnNumber() {
      return this.columnNumber;
   }

   public int getLineNumber() {
      return this.lineNumber;
   }

   @Override
   public InputLocation getLocation(Object key) {
      if (key instanceof String) {
         switch ((String)key) {
            case "":
               return this.location;
            default:
               return this.getOtherLocation(key);
         }
      } else {
         return this.getOtherLocation(key);
      }
   }

   public Map<Object, InputLocation> getLocations() {
      return this.locations;
   }

   @Override
   public void setLocation(Object key, InputLocation location) {
      if (key instanceof String) {
         switch ((String)key) {
            case "":
               this.location = location;
               return;
            default:
               this.setOtherLocation(key, location);
         }
      } else {
         this.setOtherLocation(key, location);
      }
   }

   public void setOtherLocation(Object key, InputLocation location) {
      if (location != null) {
         if (this.locations == null) {
            this.locations = new LinkedHashMap<>();
         }

         this.locations.put(key, location);
      }
   }

   private InputLocation getOtherLocation(Object key) {
      return this.locations != null ? this.locations.get(key) : null;
   }

   public InputSource getSource() {
      return this.source;
   }

   public static InputLocation merge(InputLocation target, InputLocation source, boolean sourceDominant) {
      if (source == null) {
         return target;
      }

      if (target == null) {
         return source;
      }

      InputLocation result = new InputLocation(target.getLineNumber(), target.getColumnNumber(), target.getSource());
      Map<Object, InputLocation> sourceLocations = source.getLocations();
      Map<Object, InputLocation> targetLocations = target.getLocations();
      Map<Object, InputLocation> locations;
      if (sourceLocations == null) {
         locations = targetLocations;
      } else if (targetLocations == null) {
         locations = sourceLocations;
      } else {
         locations = new LinkedHashMap<>();
         locations.putAll(sourceDominant ? targetLocations : sourceLocations);
         locations.putAll(sourceDominant ? sourceLocations : targetLocations);
      }

      result.setLocations(locations);
      return result;
   }

   public static InputLocation merge(InputLocation target, InputLocation source, Collection<Integer> indices) {
      if (source == null) {
         return target;
      }

      if (target == null) {
         return source;
      }

      InputLocation result = new InputLocation(target.getLineNumber(), target.getColumnNumber(), target.getSource());
      Map<Object, InputLocation> sourceLocations = source.getLocations();
      Map<Object, InputLocation> targetLocations = target.getLocations();
      Map<Object, InputLocation> locations;
      if (sourceLocations == null) {
         locations = targetLocations;
      } else if (targetLocations == null) {
         locations = sourceLocations;
      } else {
         locations = new LinkedHashMap<>();

         for (Integer index : indices) {
            InputLocation location;
            if (index < 0) {
               location = sourceLocations.get(~index);
            } else {
               location = targetLocations.get(index);
            }

            locations.put(locations.size(), location);
         }
      }

      result.setLocations(locations);
      return result;
   }

   public void setLocations(Map<Object, InputLocation> locations) {
      this.locations = locations;
   }

   @Override
   public String toString() {
      return this.getLineNumber() + " : " + this.getColumnNumber() + ", " + this.getSource();
   }

   public abstract static class StringFormatter {
      public abstract String toString(InputLocation var1);
   }
}
