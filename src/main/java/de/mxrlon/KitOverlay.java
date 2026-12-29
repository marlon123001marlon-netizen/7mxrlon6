package de.mxrlon;

import de.mxrlon.gui.Ui;
import de.mxrlon.mixin.ContainerScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

/** Zeigt das aktive Inventar links neben dem eigenen Inventar. */
public class KitOverlay {
    static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen inventory)) return;
            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                Config.Kit kit = Kits.active();
                if (!Config.data.enabled || kit == null) return;
                var pos = (ContainerScreenAccessor) inventory;
                float scale = Math.min(1f, (pos.mxrlon$left() - 6) / 176f);
                if (scale <= 0.3f) return;
                g.pose().pushMatrix();
                g.pose().translate(pos.mxrlon$left() - 4 - 176 * scale, pos.mxrlon$top());
                g.pose().scale(scale, scale);
                Kits.draw(g, 0, 0, kit, Config.data.compare);
                g.drawString(client.font, Ui.text(kit.name), 2, -11, 0xFFFFFFFF);
                g.pose().popMatrix();
            });
        });
    }
}
