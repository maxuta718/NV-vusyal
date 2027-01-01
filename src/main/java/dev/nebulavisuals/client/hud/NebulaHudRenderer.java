private static void renderWatermark(DrawContext context, MinecraftClient client) {
    int ping = 0;
    if (client.getNetworkHandler() != null && client.player != null) {
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        if (entry != null) ping = entry.getLatency();
    }

    String title = "NebulaVisuals";
    String info = "  |  " + client.getCurrentFps() + " FPS  |  " + ping + " ms";

    int titleW = client.textRenderer.getWidth(title);
    int infoW = client.textRenderer.getWidth(info);
    int w = titleW + infoW + 18;
    int h = 20;
    int x = 8;
    int y = 8;

    // Скруглённая подложка (без шейдеров — не грузит UHD 630)
    fillRounded(context, x, y, w, h, 0xCC12141A);
    // Акцентная полоса слева
    context.fill(x + 2, y + 4, x + 4, y + h - 4, 0xFF8B6CFF);

    // Текст: яркое название + приглушённые метрики
    context.drawTextWithShadow(client.textRenderer, title, x + 9, y + 6, 0xFFFFFFFF);
    context.drawTextWithShadow(client.textRenderer, info, x + 9 + titleW, y + 6, 0xFF9AA3B2);
}

private static void fillRounded(DrawContext context, int x, int y, int w, int h, int color) {
    if (w < 8 || h < 8) {
        context.fill(x, y, x + w, y + h, color);
        return;
    }
    context.fill(x + 3, y, x + w - 3, y + h, color);
    context.fill(x, y + 3, x + 3, y + h - 3, color);
    context.fill(x + w - 3, y + 3, x + w, y + h - 3, color);
    context.fill(x + 1, y + 1, x + 3, y + 3, color);
    context.fill(x + w - 3, y + 1, x + w - 1, y + 3, color);
    context.fill(x + 1, y + h - 3, x + 3, y + h - 1, color);
    context.fill(x + w - 3, y + h - 3, x + w - 1, y + h - 1, color);
}