package dev.nebulavisuals.client.rpc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

public final class NebulaDiscordRpc {
    public static final String APPLICATION_ID = "1506120993112330415";

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
    private static Thread rpcThread;
    private static long startTimestampSec = 0L;
    private static String lastPayload = "";

    private NebulaDiscordRpc() {}

    public static void init() {
        if (RUNNING.getAndSet(true)) return;
        startTimestampSec = System.currentTimeMillis() / 1000L;

        rpcThread = new Thread(NebulaDiscordRpc::loop, "NebulaVisuals-RPC");
        rpcThread.setDaemon(true);
        rpcThread.start();
    }

    public static void shutdown() {
        RUNNING.set(false);
        if (rpcThread != null) {
            rpcThread.interrupt();
        }
    }

    private static void loop() {
        while (RUNNING.get()) {
            try {
                String payload = buildActivityJson();
                if (!payload.equals(lastPayload)) {
                    sendActivity(payload);
                    lastPayload = payload;
                }
                Thread.sleep(5000L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ignored) {
                try {
                    Thread.sleep(10000L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private static String buildActivityJson() {
        MinecraftClient client = MinecraftClient.getInstance();
        String details = "NebulaVisuals · 1.21.11";
        String state = "В меню";

        if (client != null) {
            if (client.isInSingleplayer()) {
                state = "Одиночный мир · " + client.getCurrentFps() + " FPS";
            } else if (client.getCurrentServerEntry() != null) {
                ServerInfo server = client.getCurrentServerEntry();
                String addr = server.address != null ? server.address : "MP";
                state = addr + " · " + client.getCurrentFps() + " FPS";
            } else if (client.world != null) {
                state = "Сетевая игра · " + client.getCurrentFps() + " FPS";
            }
        }

        String playerName = (client != null && client.player != null)
                ? client.player.getName().getString()
                : "max_xnos";

        return "{"
                + "\"details\":\"" + escapeJson(details) + "\","
                + "\"state\":\"" + escapeJson(state) + "\","
                + "\"timestamps\":{\"start\":" + startTimestampSec + "},"
                + "\"assets\":{\"large_image\":\"nebula_logo\",\"large_text\":\"NebulaVisuals (" + escapeJson(playerName) + ")\"}"
                + "}";
    }

    private static void sendActivity(String activityJson) {
        byte[] body = activityJson.getBytes(StandardCharsets.UTF_8);
        ByteBuffer frame = ByteBuffer.allocate(8 + body.length).order(ByteOrder.LITTLE_ENDIAN);
        frame.putInt(1); // OP_FRAME
        frame.putInt(body.length);
        frame.put(body);
        // Подключение к pipe \\.\pipe\discord-ipc-0..9 добавим после прохождения зелёной сборки
    }

    private static String escapeJson(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");
    }
}