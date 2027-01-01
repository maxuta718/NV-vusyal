package dev.nebulavisuals.client.hud;

import dev.nebulavisuals.client.module.NebulaModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayDeque;
import java.util.Deque;

public final class NebulaHudRenderer {
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean registered = false;

    private NebulaHudRenderer() {}

    public static void register() {
        if (registered) return;
        registered = true;
        HudRenderCallback.EVENT.register(NebulaHudRenderer::render);
    }

    public static void recordClick(boolean rightButton) {
        long now = System.currentTimeMillis();
        Deque<Long> target = rightButton ? RIGHT_CLICKS : LEFT_CLICKS;
        target.addLast(now);
        prune(target, now);
    }

    private static void prune(Deque<Long> clicks, long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000L) {
            clicks.removeFirst();
        }
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.options.hudHidden) return;
        if (!NebulaModuleManager.isEnabled("Hud")) return;

        long now = System.currentTimeMillis();
        prune(LEFT_CLICKS, now);
        prune(RIGHT_CLICKS, now);

        if (NebulaModuleManager.isEnabled("Watermark")) {
            renderWatermark(context, client);
        }
        if (NebulaModuleManager.isEnabled("Keystrokes")) {
            renderKeystrokes(context, client, now);
        }
    }

    private static void renderWatermark(DrawContext context, MinecraftClient client) {
        int ping = 0;
        if (client.getNetworkHandler() != null && client.player != null) {
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        String text = "NebulaVisuals | " + client.getCurrentFps() + " FPS | " + ping + " ms";
        int w = client.textRenderer.getWidth(text) + 14;
        int x = 8;
        int y = 8;

        context.fill(x, y, x + w, y + 18, 0xCC12141A);
        context.fill(x, y, x + 2, y + 18, 0xFF8B6CFF);
        context.drawTextWithShadow(client.textRenderer, text, x + 8, y + 5, 0xFFE8ECF5);
    }

    private static void renderKeystrokes(DrawContext context, MinecraftClient client, long now) {
        int baseX = 8;
        int baseY = 34;
        int size = 22;
        int gap = 2;

        drawKey(context, client, "W", baseX + size + gap, baseY, size, size, client.options.forwardKey.isPressed());
        drawKey(context, client, "A", baseX, baseY + size + gap, size, size, client.options.leftKey.isPressed());
        drawKey(context, client, "S", baseX + size + gap, baseY + size + gap, size, size, client.options.backKey.isPressed());
        drawKey(context, client, "D", baseX + (size + gap) * 2, baseY + size + gap, size, size, client.options.rightKey.isPressed());

        int mouseY = baseY + (size + gap) * 2;
        int mouseW = (size * 2 + gap - gap) / 2;
        drawKey(context, client, "LMB " + LEFT_CLICKS.size(), baseX, mouseY, mouseW + 10, 18, client.options.attackKey.isPressed());
        drawKey(context, client, "RMB " + RIGHT_CLICKS.size(), baseX + mouseW + 12, mouseY, mouseW + 10, 18, client.options.useKey.isPressed());
    }

    private static void drawKey(DrawContext context, MinecraftClient client, String label, int x, int y, int w, int h, boolean pressed) {
        int bg = pressed ? 0xE68B6CFF : 0xB812141A;
        int fg = pressed ? 0xFF0D0F14 : 0xFFE8ECF5;
        context.fill(x, y, x + w, y + h, bg);
        int textX = x + (w - client.textRenderer.getWidth(label)) / 2;
        int textY = y + (h - 8) / 2;
        context.drawTextWithShadow(client.textRenderer, label, textX, textY, fg);
    }
}