package com.example.fakecheck;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

public class FakeCheckClientInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FakeCheckCommand.register();
        HudRenderCallback.EVENT.register(new FakeCheckHudOverlay());
    }
}
