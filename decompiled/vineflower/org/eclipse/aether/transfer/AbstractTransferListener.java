package org.eclipse.aether.transfer;

public abstract class AbstractTransferListener implements TransferListener {
   protected AbstractTransferListener() {
   }

   @Override
   public void transferInitiated(TransferEvent event) throws TransferCancelledException {
   }

   @Override
   public void transferStarted(TransferEvent event) throws TransferCancelledException {
   }

   @Override
   public void transferProgressed(TransferEvent event) throws TransferCancelledException {
   }

   @Override
   public void transferCorrupted(TransferEvent event) throws TransferCancelledException {
   }

   @Override
   public void transferSucceeded(TransferEvent event) {
   }

   @Override
   public void transferFailed(TransferEvent event) {
   }
}
