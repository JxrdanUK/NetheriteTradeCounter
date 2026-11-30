package dev.netheritecount;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NetheriteCountClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("NetheriteTradeCounter");

    private static Config config;
    private static String lastTitle = "(no menu opened yet)";

    public static Config config() { return config; }

    @Override
    public void onInitializeClient() {
        config = Config.load(FabricLoader.getInstance().getConfigDir().resolve("netheritecount.json"));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)) return;
            String title = screen.getTitle().getString();
            lastTitle = title;

            boolean tradeMenu = config.titleMatches(title);
            if (!tradeMenu && !config.showEverywhere) return;

            Screens.getButtons(screen).add(TradePanel.makeButton(container));
            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                if (!tradeMenu && !TradePanel.hasNetherite(container)) return;
                TradePanel.render(container, g);
            });
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("ntc")
                        .executes(ctx -> {
                            ctx.getSource().sendFeedback(msg("/ntc title, /ntc everywhere, /ntc side"));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("title").executes(ctx -> {
                            ctx.getSource().sendFeedback(msg("Last menu title: \"" + lastTitle + "\""));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("everywhere").executes(ctx -> {
                            config.showEverywhere = !config.showEverywhere;
                            config.save();
                            ctx.getSource().sendFeedback(msg("Show in every menu with netherite: "
                                    + (config.showEverywhere ? "on" : "off")));
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("side").executes(ctx -> {
                            config.youAreLeft = !config.youAreLeft;
                            config.save();
                            ctx.getSource().sendFeedback(msg("Your side is now the "
                                    + (config.youAreLeft ? "left" : "right")));
                            return 1;
                        }))));
    }

    private static Component msg(String text) {
        return Component.literal("[Netherite] ").withStyle(ChatFormatting.DARK_PURPLE)
                .append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }
}
