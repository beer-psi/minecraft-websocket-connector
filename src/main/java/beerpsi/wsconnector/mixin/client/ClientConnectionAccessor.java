package beerpsi.wsconnector.mixin.client;

import net.minecraft.network.ClientConnection;
import net.minecraft.network.handler.PacketSizeLogger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientConnection.class)
public interface ClientConnectionAccessor {
    @Accessor
    PacketSizeLogger getPacketSizeLogger();
}
