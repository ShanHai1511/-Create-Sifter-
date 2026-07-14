package com.oierbravo.createsifter;

import com.oierbravo.createsifter.ponders.ModPonderPlugin;
import com.oierbravo.createsifter.register.ModPartials;
import net.createmod.ponder.foundation.PonderIndex;
import net.fabricmc.api.ClientModInitializer;

public class CreateSifterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModPartials.init();
        PonderIndex.addPlugin(new ModPonderPlugin());
    }
}