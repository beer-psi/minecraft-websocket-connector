package beerpsi.wsconnector.mixin.client;

import beerpsi.wsconnector.network.URIInetSocketAddress;
import beerpsi.wsconnector.network.IGetURI;
import net.minecraft.client.network.Address;
import net.minecraft.client.network.AddressResolver;
import net.minecraft.client.network.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.InetSocketAddress;
import java.util.Optional;

@Mixin(AddressResolver.class)
public interface AddressResolverMixin {
    @Inject(method = "method_36903", at = @At("RETURN"), cancellable = true)
    private static void resolveURIServerAddress(ServerAddress address, CallbackInfoReturnable<Optional<Address>> cir) {
        var resolved = cir.getReturnValue().orElse(null);

        if (resolved == null) {
            return;
        }

        var uAddr = new URIInetSocketAddress(
            resolved.getInetSocketAddress(), ((IGetURI)((Object)address)).wsconnection$getURI()
        );

        cir.setReturnValue(Optional.of(new Address() {
            @Override
            public String getHostName() {
                return uAddr.getAddress().getHostName();
            }

            @Override
            public String getHostAddress() {
                return uAddr.getAddress().getHostAddress();
            }

            @Override
            public int getPort() {
                return uAddr.getPort();
            }

            @Override
            public InetSocketAddress getInetSocketAddress() {
                return uAddr;
            }
        }));
    }
}
