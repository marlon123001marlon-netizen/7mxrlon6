package de.mxrlon.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

public class FlatButton extends AbstractWidget {
    private final Supplier<String> label;
    private final Runnable action;

    public FlatButton(int x, int y, int w, int h, Supplier<String> label, Runnable action) {
        super(x, y, w, h, Component.literal(label.get()));
        this.label = label;
        this.action = action;
    }

    private Icon icon;

    public FlatButton icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public String text() {
        return label.get();
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
        var font = Minecraft.getInstance().font;
        Theme theme = Theme.current();
        int x = getX(), y = getY();
        Ui.round(g, x, y, width, height, 8, isHovered() ? theme.hover() : 0x18FFFFFF);
        Ui.outline(g, x, y, width, height, (theme.accent() & 0xFFFFFF) | (isHovered() ? 0xFF000000 : 0x50000000));
        String text = label.get();
        boolean on = text.endsWith(": an");
        boolean isSwitch = on || text.endsWith(": aus");
        if (isSwitch) text = text.substring(0, text.lastIndexOf(':'));
        int textY = y + (height - 8) / 2;
        boolean card = height >= 40;
        if (card) {
            if (icon != null) icon.draw(g, x + width / 2, y + height / 2 - 10);
            g.drawCenteredString(font, Ui.text(text), x + width / 2, y + height - 15, BaseScreen.WHITE);
        } else if (text.isEmpty()) {
            if (icon != null) icon.draw(g, x + width / 2, y + height / 2);
        } else if (icon != null) {
            icon.draw(g, x + 13, y + height / 2);
            g.drawString(font, Ui.text(text), x + 28, textY, BaseScreen.WHITE);
        } else if (isSwitch) {
            g.drawString(font, Ui.text(text), x + 8, textY, BaseScreen.WHITE);
        } else {
            g.drawCenteredString(font, Ui.text(text), x + width / 2, textY, BaseScreen.WHITE);
        }
        if (isSwitch) {
            int sx = x + width - 24, sy = card ? y + 5 : y + (height - 10) / 2;
            Ui.round(g, sx, sy, 19, 10, 5, on ? theme.accent() : 0xFF55555F);
            Ui.round(g, sx + (on ? 10 : 1), sy + 1, 8, 8, 4, BaseScreen.WHITE);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick) {
        action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
