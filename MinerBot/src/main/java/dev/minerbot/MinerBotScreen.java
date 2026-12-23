package dev.minerbot;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class MinerBotScreen extends Screen {
    private final MinerController controller;

    public MinerBotScreen(MinerController controller) {
        super(Text.literal("MinerBot"));
        this.controller = controller;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 85;

        addDrawableChild(ButtonWidget.builder(toggleText(), button -> {
            controller.toggle(client);
            button.setMessage(toggleText());
        }).dimensions(x, y, 200, 22).build());

        addDrawableChild(ButtonWidget.builder(check("Камень", controller.stone()), button -> {
            controller.setStone(!controller.stone());
            button.setMessage(check("Камень", controller.stone()));
        }).dimensions(x, y + 30, 200, 22).build());

        addDrawableChild(ButtonWidget.builder(check("Андезит", controller.andesite()), button -> {
            controller.setAndesite(!controller.andesite());
            button.setMessage(check("Андезит", controller.andesite()));
        }).dimensions(x, y + 56, 200, 22).build());

        addDrawableChild(ButtonWidget.builder(check("Гранит", controller.granite()), button -> {
            controller.setGranite(!controller.granite());
            button.setMessage(check("Гранит", controller.granite()));
        }).dimensions(x, y + 82, 200, 22).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Радиус от лавы: " + controller.lavaRadius()), button -> {
            controller.cycleLavaRadius();
            button.setMessage(Text.literal("Радиус от лавы: " + controller.lavaRadius()));
        }).dimensions(x, y + 108, 200, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), button -> close())
                .dimensions(x, y + 140, 200, 20).build());
    }

    private Text toggleText() {
        return Text.literal(controller.enabled() ? "Остановить" : "Запустить");
    }

    private Text check(String name, boolean enabled) {
        return Text.literal((enabled ? "[x] " : "[ ] ") + name);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(
                textRenderer, "MinerBot", width / 2, height / 2 - 115, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                "Статус: " + controller.status() + " | Добыто: " + controller.mined(),
                width / 2, height / 2 + 75, 0xB9C9D8);
        context.drawCenteredTextWithShadow(textRenderer,
                "Right Ctrl — переключить · O — меню",
                width / 2, height / 2 + 91, 0x8FA5B8);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
