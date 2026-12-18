package net.minecraft.network;

import com.velocitypowered.natives.encryption.VelocityCipher;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import java.util.List;

public class CipherEncoder extends MessageToMessageEncoder<ByteBuf> {
   private final VelocityCipher cipher;

   public CipherEncoder(VelocityCipher cipher) {
      this.cipher = cipher;
   }

   protected void encode(ChannelHandlerContext ctx, ByteBuf message, List<Object> list) throws Exception {
      ByteBuf compatible = MoreByteBufUtils.ensureCompatible(ctx.alloc(), this.cipher, message);

      try {
         this.cipher.process(compatible);
         list.add(compatible);
      } catch (Exception e) {
         compatible.release();
         throw e;
      }
   }

   @Override
   public void handlerRemoved(ChannelHandlerContext ctx) {
      this.cipher.close();
   }
}
