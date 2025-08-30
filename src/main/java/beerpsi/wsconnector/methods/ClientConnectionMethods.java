package beerpsi.wsconnector.methods;

import beerpsi.wsconnector.WSConnectionManager;
import beerpsi.wsconnector.mixin.client.ClientConnectionAccessor;
import io.netty.channel.*;
import io.netty.handler.timeout.ReadTimeoutHandler;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.handler.HandlerNames;

import java.net.InetSocketAddress;

public class ClientConnectionMethods {
    public static ChannelFuture connect(InetSocketAddress address, boolean useEpoll, ClientConnection connection) {
        var bootstrapResult = WSConnectionManager.maybeBootstrapWebSocket(address, useEpoll, (channel) -> {
            var pipeline = channel.pipeline();

            // pipelines from Minecraft, see ClientConnection.connect(InetSocketAddress, boolean, ClientConnection) -> ChannelFuture
            pipeline.addLast(HandlerNames.TIMEOUT, new ReadTimeoutHandler(30));
            ClientConnection.addHandlers(
                    pipeline,
                    NetworkSide.CLIENTBOUND,
                    false,
                    ((ClientConnectionAccessor) connection).getPacketSizeLogger());
            connection.addFlowControlHandler(pipeline);

            return channel;
        });

        if (bootstrapResult == null) {
            return ClientConnection.connect(address, useEpoll, connection);
        }

        var channelFuture = bootstrapResult.connect().syncUninterruptibly();

        bootstrapResult.handshakeWaiter().getHandshakePromise().syncUninterruptibly();

        return channelFuture;
    }
}
