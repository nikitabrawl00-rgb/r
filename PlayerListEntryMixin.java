package com.example.fakecheck.mixin;

import com.example.fakecheck.FakeNickState;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerListEntry.class)
public class PlayerListEntryMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
    private void fakecheck$overrideDisplayName(CallbackInfoReturnable<Text> cir) {
        String override = FakeNickState.get();
        if (override == null) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        PlayerListEntry self = (PlayerListEntry) (Object) this;
        GameProfile profile = self.getProfile();
        if (profile == null) {
            return;
        }
        if (profile.getId().equals(client.player.getUuid())) {
            cir.setReturnValue(Text.literal(override));
        }
    }
}
