package beerpsi.wsconnector.mixin.server;

import beerpsi.wsconnector.network.WebSocketTCPRelayHandler;
import io.netty.channel.*;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.server.ServerNetworkIo$1")
public class ServerNetworkIoChannelInitializerMixin {
    @Inject(
        method = "initChannel",
        at = @At(
            value = "INVOKE",
            target = "Lio/netty/channel/ChannelPipeline;addLast(Ljava/lang/String;Lio/netty/channel/ChannelHandler;)Lio/netty/channel/ChannelPipeline;",
            ordinal = 0
        )
    )
    private static void addWebSocketHandlers(Channel channel, CallbackInfo ci) {
        var pipeline = channel.pipeline();

        pipeline.addLast("http-codec", new HttpServerCodec());
        pipeline.addLast("http-object-aggregator", new HttpObjectAggregator(1048576));
        pipeline.addLast("ws-handler", new WebSocketServerProtocolHandler("/", null, true));
        pipeline.addLast("ws-filter", new ChannelInboundHandlerAdapter() {
            @Override
            public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
                if (msg instanceof FullHttpRequest || msg instanceof FullHttpResponse) {
                    return;
                }

                super.channelRead(ctx, msg);
            }
        });
        pipeline.addLast("ws-tcp-handler", new WebSocketTCPRelayHandler());
    }
}
