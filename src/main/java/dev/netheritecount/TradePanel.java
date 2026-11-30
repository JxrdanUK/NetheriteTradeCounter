package dev.netheritecount;

import dev.netheritecount.mixin.ContainerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public final class TradePanel {
    private TradePanel() { }

    private static final int BUTTON_W = 104;
    private static final int GAP = 6;
    private static final ItemStack INGOT_ICON = new ItemStack(Items.NETHERITE_INGOT);
    private static final ItemStack DEBRIS_ICON = new ItemStack(Items.ANCIENT_DEBRIS);

    private record Line(String text, int color, int indent) { }

    private record Sides(Tally left, Tally right, Tally all, boolean split) { }

    static boolean rightSide(AbstractContainerScreen<?> screen) {
        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        return screen.width - (a.netheritecount$left() + a.netheritecount$width()) >= BUTTON_W + GAP * 2;
    }

    static int buttonX(AbstractContainerScreen<?> screen) {
        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        return rightSide(screen)
                ? a.netheritecount$left() + a.netheritecount$width() + GAP
                : Math.max(2, a.netheritecount$left() - GAP - BUTTON_W);
    }

    static Button makeButton(AbstractContainerScreen<?> screen) {
        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        return Button.builder(label(), b -> {
                    Config c = NetheriteCountClient.config();
                    c.unit = c.unit == Config.Unit.INGOTS ? Config.Unit.DEBRIS : Config.Unit.INGOTS;
                    c.save();
                    b.setMessage(label());
                })
                .bounds(buttonX(screen), a.netheritecount$top(), BUTTON_W, 16)
                .build();
    }

    private static Component label() {
        return Component.literal("Show as: " + (NetheriteCountClient.config().unit == Config.Unit.INGOTS ? "Ingots" : "Debris"));
    }

    static boolean hasNetherite(AbstractContainerScreen<?> screen) {
        return !count(screen.getMenu()).all().isEmpty();
    }

    private static Sides count(AbstractContainerMenu menu) {
        Config cfg = NetheriteCountClient.config();
        Tally left = new Tally(), right = new Tally(), all = new Tally();
        if (menu instanceof ChestMenu chest && chest.getContainer().getContainerSize() % 9 == 0) {
            int size = chest.getRowCount() * 9;
            for (int i = 0; i < size && i < menu.slots.size(); i++) {
                ItemStack s = menu.slots.get(i).getItem();
                int col = i % 9;
                Tally one = new Tally();
                one.add(s);
                all.addAll(one);
                if (col <= 3) left.addAll(one);
                else if (col >= 5) right.addAll(one);
            }
            return new Sides(left, right, all, cfg.splitSides);
        }
        for (Slot slot : menu.slots) {
            if (slot.container instanceof Inventory) continue;
            all.add(slot.getItem());
        }
        return new Sides(left, right, all, false);
    }

    public static void render(AbstractContainerScreen<?> screen, GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        Config cfg = NetheriteCountClient.config();
        Config.Unit unit = cfg.unit;
        Sides sides = count(screen.getMenu());

        List<Line> lines = new ArrayList<>();
        if (sides.split()) {
            Tally mine = cfg.youAreLeft ? sides.left() : sides.right();
            Tally theirs = cfg.youAreLeft ? sides.right() : sides.left();
            side(lines, cfg.youAreLeft ? "You (left)" : "You (right)", mine, unit);
            side(lines, cfg.youAreLeft ? "Them (right)" : "Them (left)", theirs, unit);
            lines.add(new Line("Total: " + (sides.all().isEmpty() ? "none" : sides.all().total(unit)), 0xFF6FE38A, 0));
        } else {
            side(lines, "In this menu", sides.all(), unit);
        }

        int textW = font.width("Netherite") + 20;
        for (Line l : lines) textW = Math.max(textW, font.width(l.text()) + l.indent());
        int w = Math.max(BUTTON_W, textW + 14);
        int h = 24 + lines.size() * 11 + 4;

        ContainerScreenAccessor a = (ContainerScreenAccessor) screen;
        int top = a.netheritecount$top() + 20;
        int x = rightSide(screen)
                ? a.netheritecount$left() + a.netheritecount$width() + GAP
                : Math.max(2, a.netheritecount$left() - GAP - w);

        g.fill(x, top, x + w, top + h, 0xD0101216);
        g.fill(x, top, x + 2, top + h, 0xFF6B5A6E);
        g.renderItem(unit == Config.Unit.INGOTS ? INGOT_ICON : DEBRIS_ICON, x + 5, top + 4);
        g.drawString(font, "Netherite", x + 24, top + 8, 0xFFFFFFFF, false);

        int y = top + 24;
        for (Line l : lines) {
            g.drawString(font, l.text(), x + 7 + l.indent(), y, l.color(), false);
            y += 11;
        }
    }

    private static void side(List<Line> lines, String name, Tally t, Config.Unit unit) {
        lines.add(new Line(name, 0xFFA0A4AE, 0));
        if (t.isEmpty()) {
            lines.add(new Line("nothing", 0xFF6A6E78, 6));
        } else {
            lines.add(new Line(t.total(unit), 0xFFFFFFFF, 6));
            lines.add(new Line(t.breakdown(), 0xFF8A8E98, 6));
        }
    }
}
