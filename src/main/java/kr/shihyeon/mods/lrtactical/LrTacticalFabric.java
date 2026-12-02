package kr.shihyeon.mods.lrtactical;

import me.xjqsh.lrtactical.EquipmentMod;
import net.fabricmc.api.ModInitializer;

/** Common entrypoint: registers items, entities, effects, networking and data loaders. */
public class LrTacticalFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Moved out of TaCZFabric#onInitialize; registration is lazy via static fields.
        EquipmentMod.init();
    }
}
