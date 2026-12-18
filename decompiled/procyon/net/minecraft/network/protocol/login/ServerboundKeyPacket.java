// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.protocol.login;

import net.minecraft.network.PacketListener;
import java.util.Arrays;
import java.security.PrivateKey;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.util.CryptException;
import java.security.Key;
import net.minecraft.util.Crypt;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;

public class ServerboundKeyPacket implements Packet<ServerLoginPacketListener>
{
    public static final StreamCodec<FriendlyByteBuf, ServerboundKeyPacket> STREAM_CODEC;
    private final byte[] keybytes;
    private final byte[] encryptedChallenge;
    
    public ServerboundKeyPacket(final SecretKey secretKey, final PublicKey publicKey, final byte[] challenge) throws CryptException {
        this.keybytes = Crypt.encryptUsingKey(publicKey, secretKey.getEncoded());
        this.encryptedChallenge = Crypt.encryptUsingKey(publicKey, challenge);
    }
    
    private ServerboundKeyPacket(final FriendlyByteBuf buffer) {
        this.keybytes = buffer.readByteArray();
        this.encryptedChallenge = buffer.readByteArray();
    }
    
    private void write(final FriendlyByteBuf buffer) {
        buffer.writeByteArray(this.keybytes);
        buffer.writeByteArray(this.encryptedChallenge);
    }
    
    @Override
    public PacketType<ServerboundKeyPacket> type() {
        return LoginPacketTypes.SERVERBOUND_KEY;
    }
    
    @Override
    public void handle(final ServerLoginPacketListener handler) {
        handler.handleKey(this);
    }
    
    public SecretKey getSecretKey(final PrivateKey key) throws CryptException {
        return Crypt.decryptByteToSecretKey(key, this.keybytes);
    }
    
    public boolean isChallengeValid(final byte[] expected, final PrivateKey key) {
        try {
            return Arrays.equals(expected, Crypt.decryptUsingKey(key, this.encryptedChallenge));
        }
        catch (final CryptException var4) {
            return false;
        }
    }
    
    static {
        STREAM_CODEC = Packet.codec(ServerboundKeyPacket::write, ServerboundKeyPacket::new);
    }
}
