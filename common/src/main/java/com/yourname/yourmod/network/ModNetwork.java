package com.yourname.yourmod.network;

import com.yourname.yourmod.ExampleMod;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class ModNetwork {

    public static void register() {
        // Register the payload type and its codec on the SERVER side
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ExamplePayload.TYPE, ExamplePayload.CODEC, (payload, context) -> {

            // Execute logic on the main server thread
            context.queue(() -> {
                ServerPlayer player = (ServerPlayer) context.getPlayer();

                // NEVER trust data from the client: a modified client can send any packet, at any time.
                // Before changing game state here, check permissions, distance, cooldowns, etc. on the server.
                ExampleMod.LOGGER.debug("Received example packet from {}", player.getName().getString());

                // Example action: Echo the message back to the player who sent it
                player.sendSystemMessage(Component.literal("The server received: " + payload.message()));
            });
        });
    }

    /**
     * Helper method to be called from Client-side code (e.g., Keybind press).
     * DO NOT call this from Server code.
     */
    public static void sendExamplePacketToServer(String message) {
        // Simply pass a new instance of your payload to the network manager!
        NetworkManager.sendToServer(new ExamplePayload(message));
    }
}