package com.homa4kvls.quickclip.client;
import com.homa4kvls.quickclip.client.mixin.AbstractContainerScreenAccessor;
import com.homa4kvls.quickclip.client.mixin.ChatComponentAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MiddleClickUtilsClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("middleclickutils");

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                ScreenMouseEvents.beforeMouseClick(screen).register((currentScreen, click) -> {
                    if (click.button() == 2 && (click.hasShiftDown() || click.hasControlDown())) {
                        Slot slot = ((AbstractContainerScreenAccessor) containerScreen).getHoveredSlot();
                        if (slot != null && slot.hasItem()) {
                            String result;
                            String label;

                            if (click.hasControlDown()) {
                                result = BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString();
                                label = "ID";
                            } else {
                                result = slot.getItem().getHoverName().getString();
                                label = "Название";
                            }

                            client.keyboardHandler.setClipboard(result);

                            if (client.player != null) {
                                client.player.displayClientMessage(
                                    Component.literal("§aСкопировано (" + label + "): §f" + result),
                                    true
                                );
                            }
                            LOGGER.info("[MiddleClickUtils] Скопировано ({}): {}", label, result);
                        }
                    }
                });
            } else if (screen instanceof ChatScreen) {
                ScreenMouseEvents.beforeMouseClick(screen).register((currentScreen, click) -> {
                    if (click.button() == 2 && client.player != null) {
                        if (click.hasControlDown()) {
                            String myCoords = (int) client.player.getX() + " "
                                    + (int) client.player.getY() + " "
                                    + (int) client.player.getZ();
                            client.keyboardHandler.setClipboard(myCoords);
                            client.player.displayClientMessage(
                                Component.literal("§aСкопированы твои координаты: §f" + myCoords),
                                true
                            );
                        } else if (click.hasShiftDown()) {
                            ChatComponent chatComponent = client.gui.getChat();
                            ChatComponentAccessor chat = (ChatComponentAccessor) chatComponent;
                            List<GuiMessage.Line> lines = chat.getTrimmedMessages();

                            double scale = client.options.chatScale().get();
                            double bottomY = client.getWindow().getGuiScaledHeight() - 40.0;
                            int index = (int) Math.floor((bottomY - click.y()) / (9.0 * scale));

                            if (click.x() <= client.getWindow().getGuiScaledWidth() * 0.6 && index >= 0 && index < lines.size()) {
                                StringBuilder sb = new StringBuilder();
                                lines.get(index).content().accept((i, style, codePoint) -> {
                                    sb.appendCodePoint(codePoint);
                                    return true;
                                });
                                String lineText = sb.toString();
                                String coords = extractCoordinates(lineText);

                                if (coords != null) {
                                    client.keyboardHandler.setClipboard(coords);
                                    client.player.displayClientMessage(
                                        Component.literal("§aСкопированы координаты: §f" + coords),
                                        true
                                    );
                                } else {
                                    client.keyboardHandler.setClipboard(lineText);
                                    client.player.displayClientMessage(
                                        Component.literal("§aСкопировано сообщение: §f" + lineText),
                                        true
                                    );
                                }
                            }
                        }
                    }
                });
            }
        });
    }

    private static String extractCoordinates(String text) {
        String clean = text.replaceAll("§.", "");
        Matcher matcher = Pattern.compile("(-?\\d+)[,\\s]+(-?\\d+)[,\\s]+(-?\\d+)").matcher(clean);
        if (matcher.find()) {
            return matcher.group(1) + " " + matcher.group(2) + " " + matcher.group(3);
        }
        return null;
    }
}
