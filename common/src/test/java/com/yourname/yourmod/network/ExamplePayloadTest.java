package com.yourname.yourmod.network;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExamplePayloadTest {
    @Test
    void messageSurvivesEncodingAndDecoding() {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);

        ExamplePayload.CODEC.encode(buffer, new ExamplePayload("Pikachu"));

        assertEquals("Pikachu", ExamplePayload.CODEC.decode(buffer).message());
    }
}
