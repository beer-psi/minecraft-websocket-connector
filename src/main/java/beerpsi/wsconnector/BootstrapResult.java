package beerpsi.wsconnector;

import beerpsi.wsconnector.network.WebSocketClientHandshakeWaiter;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelFuture;

public record BootstrapResult(
    Bootstrap bootstrap,
    String host,
    Integer port,
    WebSocketClientHandshakeWaiter handshakeWaiter
) {
    public ChannelFuture connect() {
        return bootstrap.connect(host, port);
    }
}
