package com.homa4kvls.quickclip.client;

import com.homa4kvls.quickclip.client.mixin.AbstractContainerScreenAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MiddleClickUtilsClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("middleclickutils");

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                ScreenMouseEvents.afterMouseClick(screen).register((currentScreen, click, consumed) -> {
                    // 2 — средняя кнопка мыши (СКМ)
                    if (click.button() == 2) {
                        Slot slot = ((AbstractContainerScreenAccessor) containerScreen).getHoveredSlot();
                        if (slot != null && slot.hasItem()) {
                            String itemName = slot.getItem().getHoverName().getString();
                            LOGGER.info("[MiddleClickUtils] Нажат предмет: {}", itemName);
                        }
                    }
                    return consumed;
                });
            }
        });
    }
}
