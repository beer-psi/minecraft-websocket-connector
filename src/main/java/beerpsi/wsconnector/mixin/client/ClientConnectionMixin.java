package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.methods.ClientConnectionMethods;
import io.netty.channel.ChannelFuture;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.net.InetSocketAddress;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Redirect(
        method = "connect(Ljava/net/InetSocketAddress;ZLnet/minecraft/util/profiler/MultiValueDebugSampleLogImpl;)Lnet/minecraft/network/ClientConnection;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/ClientConnection;connect(Ljava/net/InetSocketAddress;ZLnet/minecraft/network/ClientConnection;)Lio/netty/channel/ChannelFuture;"
        )
    )
    private static ChannelFuture connect(InetSocketAddress address, boolean useEpoll, ClientConnection connection) {
        return ClientConnectionMethods.connect(address, useEpoll, connection);
    }
}
