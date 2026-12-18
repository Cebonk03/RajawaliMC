package com.velocitypowered.natives.compression;

// $VF: synthetic class
final class LibdeflateVelocityCompressor$$Lambda implements VelocityCompressorFactory {
   private LibdeflateVelocityCompressor$$Lambda() {
   }

   @Override
   public VelocityCompressor create(int var1) {
      return new LibdeflateVelocityCompressor(var1);
   }
}
