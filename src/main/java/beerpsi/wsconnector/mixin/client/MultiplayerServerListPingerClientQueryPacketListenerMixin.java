package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.WSConnectionManager;
import net.minecraft.client.network.LegacyServerPinger;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.server.ServerMetadata;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.net.InetSocketAddress;
import java.util.List;

@Mixin(targets = "net.minecraft.client.network.MultiplayerServerListPinger$1")
public class MultiplayerServerListPingerClientQueryPacketListenerMixin {

    @Redirect(
            method = "onDisconnected(Lnet/minecraft/network/DisconnectionInfo;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/MultiplayerServerListPinger;ping(Ljava/net/InetSocketAddress;Lnet/minecraft/client/network/ServerAddress;Lnet/minecraft/client/network/ServerInfo;)V"))
    private static void ping(MultiplayerServerListPinger instance, InetSocketAddress socketAddress, final ServerAddress address, final ServerInfo serverInfo) {
        var bootstrapResult = WSConnectionManager.maybeBootstrapWebSocket(socketAddress, false, (channel) -> {
            channel.pipeline().addLast(new LegacyServerPinger(address, ((protocolVersion, version, label, currentPlayers, maxPlayers) -> {
                serverInfo.setStatus(ServerInfo.Status.INCOMPATIBLE);
                serverInfo.version = Text.literal(version);
                serverInfo.label = Text.literal(label);
                serverInfo.playerCountLabel = MultiplayerServerListPinger.createPlayerCountText(currentPlayers, maxPlayers);
                serverInfo.players = new ServerMetadata.Players(maxPlayers, currentPlayers, List.of());
            })));

            return channel;
        });

        if (bootstrapResult == null) {
            ((MultiplayerServerListPingerAccessor)instance).invokePing(socketAddress, address, serverInfo);
            return;
        }

        bootstrapResult.connect();
    }
}
