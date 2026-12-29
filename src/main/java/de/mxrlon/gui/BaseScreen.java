package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public abstract class BaseScreen extends Screen {
    static final int WHITE = 0xFFFFFFFF, GRAY = 0xFFAFAFBE;
    protected int W = 380, H = 228;
    protected String subtitle;
    protected Icon headerIcon;
    protected final Screen parent;
    protected int left, top;
    private final String heading;
    private long opened = Util.getMillis();

    protected BaseScreen(String title, Screen parent) {
        super(Ui.text(title));
        this.heading = title;
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        if (parent != null) {
            addRenderableWidget(new FlatButton(left + 8, top + 8, 20, 20, () -> "<",
                    () -> minecraft.setScreen(parent)));
        }
    }

    /** Grosses Layout mit Symbol und Untertitel. */
    protected void large(Icon icon, String sub) {
        W = 440;
        H = 250;
        headerIcon = icon;
        subtitle = sub;
    }

    protected void toggle(String name, java.util.function.BooleanSupplier get, Runnable flip) {
        addRenderableWidget(new FlatButton(left + W - 128, top + 8, 120, 22,
                () -> name + ": " + (get.getAsBoolean() ? "an" : "aus"), flip));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x50000000); // ohne Weichzeichner: spart viele FPS
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        Theme theme = Theme.current();
        float t = Math.min(1f, (Util.getMillis() - opened) / 180f);
        float ease = 1f - (1f - t) * (1f - t) * (1f - t);
        g.pose().pushMatrix();
        g.pose().translate(0f, (1f - ease) * 10f);
        Ui.round(g, left, top, W, H, 12, theme.panel());
        Ui.outline(g, left, top, W, H, (theme.accent() & 0xFFFFFF) | 0x80000000);
        long now = Util.getMillis();
        int effect = Config.data.effect;
        if (effect == 0) effect = theme.festive() ? 1 : 2;
        for (int i = 0; effect != 5 && i < 16; i++) {
            int px = left + 6 + (i * 97) % (W - 16) + (int) (Math.sin(now / 700.0 + i) * 3);
            int move = (int) ((now / (30 + i % 5 * 8) + i * 47L) % (H - 12));
            int py = effect == 4 ? top + H - 8 - move : top + 4 + move;
            int tint = theme.accent() & 0xFFFFFF;
            if (effect == 1) Ui.round(g, px, py, 2 + i % 2, 2 + i % 2, 2, 0xA0FFFFFF);
            else if (effect == 2) Ui.round(g, px, py, 4, 3, 2, tint | 0x70000000);
            else if (effect == 3) {
                int a = (int) (90 + 80 * Math.sin(now / 300.0 + i)) << 24;
                int sy = top + 6 + (i * 53) % (H - 14);
                g.fill(px - 2, sy, px + 3, sy + 1, a | 0xFFFFFF);
                g.fill(px, sy - 2, px + 1, sy + 3, a | 0xFFFFFF);
            } else Ui.round(g, px, py, 3 + i % 4, 3 + i % 4, 4, tint | 0x50000000);
        }
        if (subtitle == null) {
            g.drawString(font, title, left + 36, top + 14, WHITE);
        } else {
            Ui.panel(g, left + 34, top + 6, 26, 26);
            headerIcon.draw(g, left + 47, top + 19);
            g.drawString(font, title, left + 66, top + 9, WHITE);
            g.drawString(font, Ui.text(subtitle), left + 66, top + 22, GRAY);
        }
        super.render(g, mouseX, mouseY, delta);
        renderContent(g, mouseX, mouseY);
        g.pose().popMatrix();
    }

    protected void renderContent(GuiGraphics g, int mouseX, int mouseY) {}

    protected String heading() { return heading; }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public void added() {
        super.added();
        opened = Util.getMillis();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
