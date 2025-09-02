package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.ServerInfoFixer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xaero.map.MapProcessor;

@Environment(EnvType.CLIENT)
@Mixin(MapProcessor.class)
public class XaeroWorldMapFixMixin {
    @WrapOperation(
        method = "getMainId(ILnet/minecraft/client/network/ClientPlayNetworkHandler;)Ljava/lang/String;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;getServerInfo()Lnet/minecraft/client/network/ServerInfo;"
        )
    )
    private static ServerInfo getServerInfo(ClientPlayNetworkHandler instance, Operation<ServerInfo> original) {
        return ServerInfoFixer.fixServerInfo(original.call(instance));
    }
}
