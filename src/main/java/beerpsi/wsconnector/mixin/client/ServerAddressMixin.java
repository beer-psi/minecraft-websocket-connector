package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.network.IGetURI;
import com.google.common.net.HostAndPort;
import io.netty.handler.codec.http.HttpScheme;
import io.netty.handler.codec.http.websocketx.WebSocketScheme;
import net.minecraft.client.network.ServerAddress;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.URI;
import java.net.URISyntaxException;

@Mixin(ServerAddress.class)
public class ServerAddressMixin implements IGetURI {
    @Final
    @Mutable
    @Shadow
    private HostAndPort hostAndPort;

    @Unique
    private URI uri;

    // A sentinel port number to skip URI parsing when not necessary.
    @Unique
    private static final Integer MAGIC_PORT_NUMBER = 663060732;

    @Override
    public URI wsconnection$getURI() {
        // the URI will be null if it was parsed by the vanilla parser
        if (uri == null) {
            try {
                uri = new URI("tcp", null, hostAndPort.getHost(), hostAndPort.getPort(), "", null, null);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }

        return uri;
    }

    // Annoyingly, it's not possible to modify the arguments of a ctor, hence this terrible workaround.
    // We intercept the HostAndPort.fromParts call in order to pass it a valid host and port from the URI,
    // and then at the end of the ctor we set the URI of the server address.
    @Redirect(
        method = "<init>(Ljava/lang/String;I)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/google/common/net/HostAndPort;fromParts(Ljava/lang/String;I)Lcom/google/common/net/HostAndPort;"
        )
    )
    private static HostAndPort ctor$HostAndPort$fromParts(String host, int port) {
        if (port != MAGIC_PORT_NUMBER) {
            return HostAndPort.fromParts(host, port);
        }

        var uri = isValidURL(host);

        if (uri == null) {
            return HostAndPort.fromParts(host, port);
        }

        var actualPort = uri.getPort();

        if (actualPort == -1) {
            actualPort = switch (uri.getScheme().toLowerCase()) {
                case "ws", "http" -> WebSocketScheme.WS.port();
                case "wss", "https" -> WebSocketScheme.WSS.port();
                default -> 25565;
            };
        }

        return HostAndPort.fromParts(uri.getHost(), actualPort);
    }

    @Inject(
        method = "<init>(Ljava/lang/String;I)V",
        at = @At("RETURN")
    )
    private void ctor(String host, int port, CallbackInfo ci) {
        if (port != MAGIC_PORT_NUMBER) {
            return;
        }

        var uri = isValidURL(host);

        if (uri == null) {
            return;
        }

        // hostAndPort will already have a valid port number due to the redirect above
        if (uri.getPort() == -1) {
            try {
                this.uri = new URI(
                    uri.getScheme(), uri.getUserInfo(), uri.getHost(), this.hostAndPort.getPort(),
                    uri.getPath(), uri.getQuery(), uri.getFragment()
                );
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        } else {
            this.uri = uri;
        }
    }

    @Inject(
        method = "parse(Ljava/lang/String;)Lnet/minecraft/client/network/ServerAddress;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void parse(String address, CallbackInfoReturnable<ServerAddress> cir) {
        if (isValidURL(address) == null) {
            return;
        }

        cir.setReturnValue(new ServerAddress(address, MAGIC_PORT_NUMBER));
    }

    @Inject(method = "isValid", at = @At("RETURN"), cancellable = true)
    private static void isValid(String address, CallbackInfoReturnable<Boolean> cir) {
        var uri = isValidURL(address);

        if (uri == null) {
            return;
        }

        var scheme = uri.getScheme();
        var isValid = scheme.contentEquals(HttpScheme.HTTP.name())
                || scheme.contentEquals(HttpScheme.HTTPS.name())
                || scheme.contentEquals(WebSocketScheme.WS.name())
                || scheme.contentEquals(WebSocketScheme.WSS.name());

        cir.setReturnValue(isValid);
    }

    /**
     * Checks whether the address string given is a URL that contains a scheme and a host (e.g. ws://example.com)
     * @param address The address to check
     * @return The URI representing the address, or null if not valid.
     */
    @Unique
    private static URI isValidURL(String address) {
        if (address == null) {
            return null;
        }

        URI uri;

        try {
            uri = new URI(address);
        } catch (URISyntaxException ignored) {
            return null;
        }

        // localhost: URI with path localhost
        // localhost:25565: URI with scheme localhost, and scheme specific part 25565
        if (uri.getHost() == null) {
            return null;
        }

        return uri;
    }
}
