package beerpsi.wsconnector;

import beerpsi.wsconnector.network.URIInetSocketAddress;
import beerpsi.wsconnector.network.WebSocketClientHandshakeWaiter;
import beerpsi.wsconnector.network.WebSocketTCPRelayHandler;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.*;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import net.minecraft.network.ClientConnection;
import org.jetbrains.annotations.Nullable;

import javax.net.ssl.SSLException;
import java.net.InetSocketAddress;
import java.util.function.UnaryOperator;

public class WSConnectionManager {
    /**
     * Create a WebSocket bootstrap if the host uses WebSocket.
     * @param address The address to bootstrap.
     * @param useEpoll Use epoll if it's available on the system.
     * @param initChannelAdditional Additional configuration for the WebSocket channel, after all required WS pipelines have been added.
     * @return the bootstrap, the hostname/port to connect to, and a future for the WebSocket handshake result; or null
     * if the host does not use WebSocket.
     */
    @Nullable
    public static BootstrapResult maybeBootstrapWebSocket(InetSocketAddress address, boolean useEpoll, UnaryOperator<Channel> initChannelAdditional) {
        if (!(address instanceof URIInetSocketAddress uAddr)) {
            WSConnector.LOGGER.debug("Using regular TCP connection for {}:{}", address.getHostString(), address.getPort());
            return null;
        }

        var uri = uAddr.wsconnection$getURI();
        var scheme = uri.getScheme().toLowerCase();

        if (!scheme.contentEquals(WebSocketScheme.WS.name())
            && !scheme.contentEquals(WebSocketScheme.WSS.name())
            && !scheme.contentEquals(HttpScheme.HTTP.name())
            && !scheme.contentEquals(HttpScheme.HTTPS.name())) {
            if (!scheme.contentEquals("tcp")) {
                WSConnector.LOGGER.debug("unknown scheme {}, using regular TCP connection for {}", scheme, uAddr.wsconnection$getURI());
            }

            return null;
        }

        SslContext sslCtx = null;

        if (scheme.contentEquals(WebSocketScheme.WSS.name())
            || scheme.contentEquals(HttpScheme.HTTPS.name())) {
            try {
                sslCtx = SslContextBuilder.forClient().build();
            } catch (SSLException e) {
                WSConnector.LOGGER.error("WSS was requested, but there was an error creating an SSL context", e);
                throw new RuntimeException(e);
            }
        }

        WSConnector.LOGGER.debug("Establishing WS connection to {}", uAddr.wsconnection$getURI());

        Class<? extends SocketChannel> cls = NioSocketChannel.class;
        EventLoopGroup group;

        if (useEpoll && Epoll.isAvailable()) {
            cls = EpollSocketChannel.class;
            group = ClientConnection.EPOLL_CLIENT_IO_GROUP.get();
        } else {
            group = ClientConnection.CLIENT_IO_GROUP.get();
        }

        final var wsHandshaker = WebSocketClientHandshakerFactory.newHandshaker(
            uri,
            WebSocketVersion.V13,
            null,
            false,
            new DefaultHttpHeaders());
        final var wsHandshakeWaiter = new WebSocketClientHandshakeWaiter(wsHandshaker);
        final var wsHandler = new WebSocketClientProtocolHandler(
            wsHandshaker,
            WebSocketClientProtocolConfig.newBuilder()
                .handshakeTimeoutMillis(30000L)
                .build());

        final var finalSslCtx = sslCtx;
        var bootstrap = new Bootstrap()
            .group(group)
            .channel(cls)
            .handler(new ChannelInitializer<>() {
                @Override
                protected void initChannel(Channel channel) {
                    try {
                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                    } catch (ChannelException ignored) {
                    }

                    var pipeline = channel.pipeline();

                    if (finalSslCtx != null) {
                        pipeline.addLast(finalSslCtx.newHandler(channel.alloc(), uri.getHost(), uri.getPort()));
                    }

                    pipeline.addLast("http-client-codec", new HttpClientCodec());
                    pipeline.addLast("http-object-aggregator", new HttpObjectAggregator(1048576));
                    pipeline.addLast("ws-handler", wsHandler);
                    pipeline.addLast("ws-handshake-waiter", wsHandshakeWaiter);
                    pipeline.addLast("ws-tcp-adapter", new WebSocketTCPRelayHandler());

                    initChannelAdditional.apply(channel);
                }
            });

        return new BootstrapResult(bootstrap, uri.getHost(), uri.getPort(), wsHandshakeWaiter);
    }
}
