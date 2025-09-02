package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.ServerInfoFixer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fi.dy.masa.malilib.util.StringUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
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
        return ServerInfoFixer.fixServerInfo(original.call(instance));
    }
}
