package org.bukkit.entity;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Armadillo extends Animals {
   Armadillo.State getState();

   void rollUp();

   void rollOut();

   enum State {
      IDLE,
      ROLLING,
      SCARED,
      UNROLLING;
   }
}
