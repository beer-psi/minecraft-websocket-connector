package beerpsi.wsconnector;

import com.google.common.collect.ImmutableMap;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public class WSConnectorMixinPlugin implements IMixinConfigPlugin {
    private static final Supplier<Boolean> TRUE = () -> true;
    private static final Pattern MIXIN_PACKAGE_PATTERN = Pattern.compile("^beerpsi\\.wsconnector\\.mixin\\.");

    private static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
        "client.MaLiLibStringUtilsFixMixin", () -> FabricLoader.getInstance().isModLoaded("malilib"),
        "client.XaeroMinimapFixMixin", () -> FabricLoader.getInstance().isModLoaded("xaerominimap"),
        "client.XaeroWorldMapFixMixin", () -> FabricLoader.getInstance().isModLoaded("xaeroworldmap")
    );

    @Override
    public void onLoad(String mixinPackage) {

    }

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CONDITIONS.getOrDefault(
            MIXIN_PACKAGE_PATTERN.matcher(mixinClassName).replaceFirst(""),
            TRUE
        )
            .get();
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        var shortClassName = MIXIN_PACKAGE_PATTERN.matcher(mixinClassName).replaceFirst("");

        if (shortClassName.equals("client.MaLiLibStringUtilsFixMixin")) {
            WSConnector.LOGGER.info("Applied server address fix for MaLiLib");
        }

        if (shortClassName.equals("client.XaeroMinimapFixMixin")) {
            WSConnector.LOGGER.info("Applied server address fix for Xaero's Minimap");
        }

        if (shortClassName.equals("client.XaeroWorldMapFixMixin")) {
            WSConnector.LOGGER.info("Applied server address fix for Xaero's World Map");
        }
    }
}
