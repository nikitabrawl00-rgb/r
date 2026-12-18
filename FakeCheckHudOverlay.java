package com.example.fakecheck;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public final class FakeCheckHudOverlay implements HudRenderCallback {
    private static final int RED = 0xFFFF3D3D;
    private static final float TEXT_SCALE = 1.5F;

    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }
        FakeCheckState.Phase phase = FakeCheckState.getPhase();
        if (phase == FakeCheckState.Phase.OFF) {
            return;
        }

        int w = context.getScaledWindowWidth();
        int h = context.getScaledWindowHeight();

        // dark blindness-like overlay over the whole screen
        context.fill(0, 0, w, h, 0xB4080808);

        int remaining = FakeCheckState.remainingSeconds();
        String label = "ОЖИДАНИЕ ПРОВЕРКИ: " + formatTime(remaining);

        int labelHeight = (int) (client.textRenderer.fontHeight * TEXT_SCALE);
        int labelY = 8;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        matrices.translate(w / 2.0F, labelY, 0.0F);
        matrices.scale(TEXT_SCALE, TEXT_SCALE, 1.0F);
        context.drawCenteredTextWithShadow(client.textRenderer, label, 0, 0, RED);
        matrices.pop();

        // red progress bar under the timer
        int barWidth = Math.min(240, w - 40);
        int barX = (w - barWidth) / 2;
        int barY = labelY + labelHeight + 4;
        int barHeight = 5;

        context.fill(barX - 1, barY - 1, barX + barWidth + 1, barY + barHeight + 1, 0xFF000000);

        float progress = FakeCheckState.progress();
        int fillWidth = MathHelper.floor(barWidth * MathHelper.clamp(progress, 0.0F, 1.0F));
        if (fillWidth > 0) {
            context.fill(barX, barY, barX + fillWidth, barY + barHeight, RED);
        }
    }

    private static String formatTime(int totalSeconds) {
        int seconds = Math.max(0, totalSeconds);
        int hours = seconds / 3600;
        int minutes = (seconds % 3600) / 60;
        int secs = seconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, secs);
        }
        return String.format("%02d:%02d", minutes, secs);
    }
}
