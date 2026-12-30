package ru.wizorigins;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class UpdateLogScreen extends Screen {
    private static final int GOLD = 0xFFFFC83D, WHITE = 0xFFFFFFFF;
    // новые версии добавлять сверху; строки с "v" рисуются золотым
    private static final String[] LINES = {
            "v1.2.0",
            "- Update Log в меню паузы",
            "v1.1.0",
            "- G открывает меню классов",
            "- R: способность",
            "- Команда /classmenu",
            "v1.0.0",
            "- 4 класса и меню выбора"
    };
    private final Screen parent;

    public UpdateLogScreen(Screen parent) {
        super(Component.literal("Update Log"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Назад"), b -> onClose())
                .bounds(width / 2 - 50, height - 28, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = width / 2 - 110;
        g.fill(x - 2, 10, x + 222, 160, GOLD);
        g.fillGradient(x, 12, x + 220, 158, 0xFF1E5FC4, 0xFF0B1638);
        g.centeredText(font, "UPDATE LOG", width / 2, 20, GOLD);
        for (int i = 0; i < LINES.length; i++) {
            g.text(font, LINES[i], x + 12, 40 + i * 14, LINES[i].startsWith("v") ? GOLD : WHITE);
        }
        super.extractRenderState(g);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
