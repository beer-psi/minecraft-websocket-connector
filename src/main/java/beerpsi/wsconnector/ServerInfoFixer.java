package beerpsi.wsconnector;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ServerInfo;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Environment(EnvType.CLIENT)
public class ServerInfoFixer {
    /**
     * Fixes the server info so that the address is a valid-ish hostname.
     * This is done because people often rely on the address as a valid filename to save configuration.
     * To preserve information without doing insane path conversions, the address is converted to:
     *     "{Base64 of full address}.{hostname}:{port}"
     * @param serverInfo A {@link net.minecraft.client.network.ServerInfo} instance to fix.
     * @return A new {@link net.minecraft.client.network.ServerInfo} with the address fixed.
     */
    public static ServerInfo fixServerInfo(ServerInfo serverInfo) {
        if (serverInfo == null) {
            return null;
        }

        URI uri;

        try {
            uri = new URI(serverInfo.address);
        } catch (URISyntaxException e) {
            return serverInfo;
        }

        if (uri.getHost() == null || uri.getScheme() == null) {
            return serverInfo;
        }

        var fakeAddressBuilder = new StringBuilder(
            Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(serverInfo.address.getBytes(StandardCharsets.UTF_8))
        )
            .append('.')
            .append(uri.getHost());

        var port = uri.getPort();

        if (port != -1) {
            fakeAddressBuilder.append(':').append(port);
        }

        return new ServerInfo(serverInfo.name, fakeAddressBuilder.toString(), serverInfo.getServerType());
    }
}
