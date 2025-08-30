package beerpsi.wsconnector.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.channel.SimpleUserEventChannelHandler;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshaker;
import io.netty.handler.codec.http.websocketx.WebSocketClientProtocolHandler;
import io.netty.handler.timeout.ReadTimeoutException;

public class WebSocketClientHandshakeWaiter extends SimpleUserEventChannelHandler<WebSocketClientProtocolHandler.ClientHandshakeStateEvent> {
    private final WebSocketClientHandshaker handshaker;
    private ChannelPromise handshakePromise;

    public WebSocketClientHandshakeWaiter(WebSocketClientHandshaker handshaker) {
        this.handshaker = handshaker;
    }

    public ChannelPromise getHandshakePromise() {
        return handshakePromise;
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        handshakePromise = ctx.newPromise();

        if (handshaker.isHandshakeComplete()) {
            handshakePromise.trySuccess();
            ctx.pipeline().remove(this);
        }
    }

    @Override
    protected void eventReceived(ChannelHandlerContext ctx, WebSocketClientProtocolHandler.ClientHandshakeStateEvent evt) {
        if (evt == WebSocketClientProtocolHandler.ClientHandshakeStateEvent.HANDSHAKE_COMPLETE) {
            handshakePromise.trySuccess();
            ctx.pipeline().remove(this);
            return;
        }

        if (evt == WebSocketClientProtocolHandler.ClientHandshakeStateEvent.HANDSHAKE_TIMEOUT) {
            handshakePromise.tryFailure(new ReadTimeoutException("WebSocket handshake timed out"));
            ctx.pipeline().remove(this);
            return;
        }
    }
}
