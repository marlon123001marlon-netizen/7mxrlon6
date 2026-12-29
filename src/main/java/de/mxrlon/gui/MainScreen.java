package de.mxrlon.gui;

import de.mxrlon.Config;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainScreen extends BaseScreen {
    private final List<FlatButton> cards = new ArrayList<>();
    private String query = "";

    public MainScreen() {
        super("7mxrlon", null);
    }

    private void card(Icon icon, String name, Runnable action) {
        cards.add(addRenderableWidget(new FlatButton(0, 0, 86, 52, () -> name, action).icon(icon)));
    }

    private void layout() {
        int n = 0;
        for (FlatButton card : cards) {
            card.visible = card.text().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
            if (!card.visible) continue;
            card.setPosition(left + 9 + (n % 4) * 92, top + 58 + (n / 4) * 56);
            n++;
        }
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();
        EditBox search = new EditBox(font, left + 14, top + 35, W - 28, 16, Ui.text("Suche"));
        search.setHint(Ui.text("Suche"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            layout();
        });
        addRenderableWidget(search);
        card(Icon.LOCK, "Drop-Schutz", () -> minecraft.setScreen(new ProtectionScreen(this)));
        card(Icon.LOOT, "Dropped Loot", () -> minecraft.setScreen(new LootScreen(this)));
        card(Icon.HAND, "Hand-Items",
                () -> minecraft.setScreen(new ItemScaleScreen(this, true)));
        card(Icon.GROUND, "Boden-Items",
                () -> minecraft.setScreen(new ItemScaleScreen(this, false)));
        card(Icon.item(Items.CHEST), "Inventory Save", () -> minecraft.setScreen(new KitScreen(this)));
        card(Icon.item(Items.SPYGLASS), "InvSee",
                () -> minecraft.setScreen(new ItemListScreen(this, ItemListScreen.Mode.SUMMARY)));
        card(Icon.item(Items.PAINTING), "Themes", () -> minecraft.setScreen(new ThemeScreen(this)));
        card(Icon.item(Items.TOTEM_OF_UNDYING), "Totem Pop", () -> minecraft.setScreen(new TotemScreen(this)));
        cards.add(addRenderableWidget(new FlatButton(0, 0, 86, 52,
                () -> "Mod: " + (Config.data.enabled ? "an" : "aus"),
                () -> Config.data.enabled = !Config.data.enabled).icon(Icon.item(Items.NETHER_STAR))));
        layout();
    }
}
