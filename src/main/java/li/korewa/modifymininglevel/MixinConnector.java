package li.korewa.modifymininglevel;

import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.connect.IMixinConnector;
import zone.rong.mixinbooter.service.ModDiscoverer;

public final class MixinConnector implements IMixinConnector {

    @Override
    public void connect() {
        Mixins.addConfiguration("mixins.modifymininglevel.json");
        loadIfPresent("tconstruct");
    }

    private void loadIfPresent(String modId) {
        if (ModDiscoverer.isModPresent(modId)) {
            Mixins.addConfiguration("mixins.modifymininglevel." + modId + ".json");
        }
    }

}
