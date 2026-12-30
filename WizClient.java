package ru.wizorigins;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;

public class WizClient implements ClientModInitializer {
    private boolean openRequested;

    @Override
    public void onInitializeClient() {
        KeyMapping menu = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wizorigins.open_menu", InputConstants.G, KeyMapping.Category.MISC));
        KeyMapping cast = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.wizorigins.ability", InputConstants.R, KeyMapping.Category.MISC));

        // кнопка в левом нижнем углу меню паузы (Esc)
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen) {
                Screens.getWidgets(screen).add(Button.builder(Component.literal("Update Log"),
                        b -> client.gui.setScreen(new UpdateLogScreen(screen)))
                        .bounds(6, height - 26, 80, 20).build());
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(Payloads.OpenMenu.TYPE, (payload, context) -> openRequested = true);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (menu.consumeClick()) openRequested = true;
            while (cast.consumeClick()) ClientPlayNetworking.send(new Payloads.Cast());
            // ждём, пока закроется экран загрузки
            if (openRequested && client.gui.screen() == null) {
                openRequested = false;
                client.gui.setScreen(new ClassScreen());
            }
        });
    }
}
