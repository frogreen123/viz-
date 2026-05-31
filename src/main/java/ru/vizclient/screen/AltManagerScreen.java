package ru.vizclient.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;
import ru.vizclient.core.VizClient;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public class AltManagerScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget usernameField;
    private String status = "§7Waiting...";

    private int selectedIndex = -1;
    private int scrollRows = 0;

    private static final int LIST_TOP_Y = 140;
    private static final int ROW_HEIGHT = 14;

    private static volatile Field sessionField;

    public AltManagerScreen(Screen parent) {
        super(Text.literal("Alt Manager"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.usernameField = new TextFieldWidget(
                this.textRenderer,
                this.width / 2 - 100,
                60,
                200,
                20,
                Text.literal("Username")
        );
        this.usernameField.setMaxLength(16);
        this.addSelectableChild(this.usernameField);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Login (Direct)"), (button) -> login(usernameField.getText().trim()))
                .dimensions(this.width / 2 - 100, 90, 98, 20)
                .build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Add Alt"), (button) -> {
            String name = usernameField.getText().trim();
            if (name.isEmpty()) {
                status = "§cNickname cannot be empty!";
                return;
            }

            if (VizClient.addAlt(name)) {
                status = "§aAdded §f" + name + "§a to list!";
                usernameField.setText("");
            } else {
                status = "§cBad nick or already exists!";
            }
        }).dimensions(this.width / 2 + 2, 90, 98, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Login Selected"), (button) -> {
            if (selectedIndex < 0 || selectedIndex >= VizClient.altList.size()) {
                status = "§cSelect an alt from the list first!";
                return;
            }
            login(VizClient.altList.get(selectedIndex));
        }).dimensions(this.width / 2 - 100, this.height - 54, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cDelete Selected"), (button) -> {
            if (selectedIndex < 0 || selectedIndex >= VizClient.altList.size()) {
                status = "§cNothing selected!";
                return;
            }
            String name = VizClient.altList.get(selectedIndex);
            if (VizClient.removeAlt(name)) {
                status = "§eRemoved §f" + name;
                selectedIndex = -1;
                scrollRows = 0;
            }
        }).dimensions(this.width / 2 - 100, this.height - 32, 98, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"), (button) -> {
            if (this.client != null) {
                this.client.setScreen(this.parent);
            }
        }).dimensions(this.width / 2 + 2, this.height - 32, 98, 20).build());

        this.setInitialFocus(this.usernameField);
    }

    private void login(String rawName) {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            status = "§cInvalid nickname!";
            return;
        }

        try {
            MinecraftClient mc = MinecraftClient.getInstance();

            // Кешируем Field, чтобы не искать его каждый раз.
            if (sessionField == null) {
                for (Field field : MinecraftClient.class.getDeclaredFields()) {
                    if (field.getType() == Session.class) {
                        field.setAccessible(true);
                        sessionField = field;
                        break;
                    }
                }
            }

            if (sessionField == null) {
                status = "§cError: Session field missing!";
                return;
            }

            Session newSession = new Session(
                    name,
                    UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8)),
                    "",
                    Optional.empty(),
                    Optional.empty(),
                    Session.AccountType.MOJANG
            );

            sessionField.set(mc, newSession);
            status = "§aLogged in as: §f" + name;
        } catch (Exception e) {
            status = "§cError: " + (e.getMessage() == null ? "unknown" : e.getMessage());
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        usernameField.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(this.textRenderer, "§d§lViz Visuals §r§7- Alt Manager", this.width / 2, 15, 0xFFFFFF);
        if (this.client != null) {
            context.drawCenteredTextWithShadow(this.textRenderer, "Current Nick: §a" + this.client.getSession().getUsername(), this.width / 2, 32, 0xFFFFFF);
        }
        context.drawCenteredTextWithShadow(this.textRenderer, status, this.width / 2, 45, 0xFFFFFF);

        context.drawCenteredTextWithShadow(this.textRenderer, "§6§lSaved Accounts §r§7(" + VizClient.altList.size() + ")", this.width / 2, LIST_TOP_Y - 18, 0xFFFFFF);

        int maxVisibleRows = Math.max(1, (this.height - 75 - LIST_TOP_Y) / ROW_HEIGHT);
        int listSize = VizClient.altList.size();
        int maxScroll = Math.max(0, listSize - maxVisibleRows);
        if (scrollRows > maxScroll) scrollRows = maxScroll;

        for (int visible = 0; visible < maxVisibleRows; visible++) {
            int listIndex = scrollRows + visible;
            if (listIndex >= listSize) break;

            String altName = VizClient.altList.get(listIndex);
            boolean selected = listIndex == selectedIndex;
            String displayName = selected ? "§6> " + altName + " <" : "§f" + altName;

            int textY = LIST_TOP_Y + (visible * ROW_HEIGHT);
            context.drawCenteredTextWithShadow(this.textRenderer, displayName, this.width / 2, textY, 0xFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int maxVisibleRows = Math.max(1, (this.height - 75 - LIST_TOP_Y) / ROW_HEIGHT);
        int listSize = VizClient.altList.size();

        for (int visible = 0; visible < maxVisibleRows; visible++) {
            int listIndex = scrollRows + visible;
            if (listIndex >= listSize) break;

            int textY = LIST_TOP_Y + (visible * ROW_HEIGHT);
            if (mouseY >= textY && mouseY < textY + 10) {
                if (mouseX >= (this.width / 2.0) - 80 && mouseX <= (this.width / 2.0) + 80) {
                    selectedIndex = listIndex;
                    status = "§7Selected: §f" + VizClient.altList.get(selectedIndex);
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (VizClient.altList.isEmpty()) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);

        int maxVisibleRows = Math.max(1, (this.height - 75 - LIST_TOP_Y) / ROW_HEIGHT);
        int maxScroll = Math.max(0, VizClient.altList.size() - maxVisibleRows);

        int delta = verticalAmount > 0 ? -1 : 1; // вверх = листать вниз по данным
        scrollRows = Math.max(0, Math.min(maxScroll, scrollRows + delta));
        return true;
    }
}