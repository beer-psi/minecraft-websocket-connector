package beerpsi.wsconnector.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.net.URI;
import java.net.URISyntaxException;

@Mixin(StringUtils.class)
public class MaLiLibStringUtilsFixMixin {
    @WrapOperation(
        method = "getWorldOrServerName()Ljava/lang/String;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;getCurrentServerEntry()Lnet/minecraft/client/network/ServerInfo;"
        )
    )
    private static ServerInfo getCurrentServerEntry(MinecraftClient instance, Operation<ServerInfo> original) {
        var serverInfo = original.call(instance);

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

        var port = uri.getPort();
        var fakeAddressBuilder = new StringBuilder(uri.getScheme())
            .append('_')
            .append(uri.getHost());

        if (port != -1) {
            fakeAddressBuilder.append(':').append(port);
        }

        return new ServerInfo(serverInfo.name, fakeAddressBuilder.toString(), serverInfo.getServerType());
    }
}
