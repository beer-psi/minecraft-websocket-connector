package beerpsi.wsconnector.mixin.client;

import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.net.InetSocketAddress;

@Mixin(MultiplayerServerListPinger.class)
public interface MultiplayerServerListPingerAccessor {
    @Invoker("ping")
    void invokePing(InetSocketAddress socketAddress, final ServerAddress serverAddress, final ServerInfo serverInfo);
}
