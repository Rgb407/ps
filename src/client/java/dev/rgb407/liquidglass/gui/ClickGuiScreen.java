package dev.rgb407.liquidglass.gui;

import dev.rgb407.liquidglass.module.ClientModule;
import dev.rgb407.liquidglass.module.ModuleCategory;
import dev.rgb407.liquidglass.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import restudio.reglass.client.LiquidGlassUniforms;
import restudio.reglass.client.api.ReGlassApi;
import restudio.reglass.client.api.WidgetStyle;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_WIDTH = 540;
    private static final int PANEL_HEIGHT = 310;
    private static final int SIDEBAR_WIDTH = 112;
    private static final int ROW_HEIGHT = 44;
    private static final int ROW_GAP = 8;

    private ModuleCategory selectedCategory = ModuleCategory.VISUAL;
    private ClientModule selectedModule;

    public ClickGuiScreen() {
        super(Text.literal("LiquidGlass Client"));
        selectFirstModule();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int panelWidth = Math.min(PANEL_WIDTH, Math.max(360, width - 24));
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - PANEL_HEIGHT) / 2;

        // ReGlass schedules its blur pass before the glass widgets are submitted.
        LiquidGlassUniforms.get().tryApplyBlur(context);

        drawGlass(context, panelX, panelY, panelWidth, PANEL_HEIGHT, 0x152235, 0.36f, 18, 0.0f);
        drawGlass(context, panelX + 12, panelY + 12, SIDEBAR_WIDTH, PANEL_HEIGHT - 24,
                0x0C1728, 0.34f, 14, 0.0f);

        context.drawTextWithShadow(textRenderer, Text.literal("LIQUID GLASS"), panelX + 22, panelY + 22, 0xFFF4FAFF);
        context.drawTextWithShadow(textRenderer, Text.literal("CLIENT  /  1.21.8"), panelX + 22, panelY + 37, 0xFF91A9C4);

        renderCategories(context, panelX, panelY, mouseX, mouseY);
        renderModules(context, panelX, panelY, panelWidth, mouseX, mouseY);
        renderDetails(context, panelX, panelY, panelWidth);
        context.drawTextWithShadow(textRenderer,
                Text.literal("Right Shift  •  Close: Esc"),
                panelX + 18, panelY + PANEL_HEIGHT - 22, 0xFF8DA2B9);
    }

    private void renderCategories(DrawContext context, int panelX, int panelY, int mouseX, int mouseY) {
        int x = panelX + 18;
        int y = panelY + 66;
        int index = 0;

        for (ModuleCategory category : ModuleCategory.values()) {
            int rowY = y + index * 32;
            boolean selected = category == selectedCategory;
            boolean hovered = inside(mouseX, mouseY, x - 5, rowY - 5, SIDEBAR_WIDTH - 14, 27);

            if (selected || hovered) {
                drawGlass(context, x - 5, rowY - 5, SIDEBAR_WIDTH - 14, 27,
                        selected ? 0x79B9E9 : 0x49627E,
                        selected ? 0.30f : 0.18f, 9, hovered ? 0.75f : 0.0f);
            }

            context.drawTextWithShadow(textRenderer, Text.literal(category.getDisplayName()),
                    x + 3, rowY + 3, selected ? 0xFFFFFFFF : 0xFFC0D0E0);
            index++;
        }
    }

    private void renderModules(DrawContext context, int panelX, int panelY, int panelWidth,
                               int mouseX, int mouseY) {
        int listX = panelX + SIDEBAR_WIDTH + 28;
        int listY = panelY + 64;
        int listWidth = Math.max(190, panelWidth - SIDEBAR_WIDTH - 198);

        context.drawTextWithShadow(textRenderer,
                Text.literal(selectedCategory.getDisplayName().toUpperCase()),
                listX, panelY + 22, 0xFFDCEBFA);

        List<ClientModule> modules = ModuleManager.getModules(selectedCategory);
        if (modules.isEmpty()) {
            context.drawTextWithShadow(textRenderer, Text.literal("No modules here yet."),
                    listX, listY + 4, 0xFF9FB2C8);
            context.drawTextWithShadow(textRenderer, Text.literal("More features will be added in stages."),
                    listX, listY + 18, 0xFF7189A4);
            return;
        }

        int index = 0;
        for (ClientModule module : modules) {
            int rowY = listY + index * (ROW_HEIGHT + ROW_GAP);
            boolean hovered = inside(mouseX, mouseY, listX, rowY, listWidth, ROW_HEIGHT);
            boolean selected = module == selectedModule;

            drawGlass(context, listX, rowY, listWidth, ROW_HEIGHT,
                    module.isEnabled() ? 0x3E9F9A : (selected ? 0x35516F : 0x1C3048),
                    module.isEnabled() ? 0.27f : 0.24f, 11, hovered ? 0.85f : 0.0f);

            context.drawTextWithShadow(textRenderer, Text.literal(module.getName()),
                    listX + 12, rowY + 9, 0xFFF0F6FC);
            context.drawTextWithShadow(textRenderer, Text.literal(module.isEnabled() ? "ON" : "OFF"),
                    listX + listWidth - 36, rowY + 9,
                    module.isEnabled() ? 0xFF8BFFE1 : 0xFF9BADBF);
            context.drawTextWithShadow(textRenderer, Text.literal("Click to toggle"),
                    listX + 12, rowY + 24, 0xFF9CB1C8);
            index++;
        }
    }

    private void renderDetails(DrawContext context, int panelX, int panelY, int panelWidth) {
        int x = panelX + panelWidth - 160;
        int y = panelY + 62;
        drawGlass(context, x, y, 144, PANEL_HEIGHT - 84, 0x0B192B, 0.32f, 13, 0.0f);

        context.drawTextWithShadow(textRenderer, Text.literal("MODULE INFO"),
                x + 12, y + 13, 0xFFB7CDE3);

        if (selectedModule == null) {
            context.drawTextWithShadow(textRenderer, Text.literal("Select a module"),
                    x + 12, y + 38, 0xFF8FA7C0);
            return;
        }

        context.drawTextWithShadow(textRenderer, Text.literal(selectedModule.getName()),
                x + 12, y + 40, 0xFFFFFFFF);

        String description = selectedModule.getDescription();
        int lineY = y + 62;
        for (String line : wrap(description, 19)) {
            context.drawTextWithShadow(textRenderer, Text.literal(line),
                    x + 12, lineY, 0xFF9DB2C9);
            lineY += 12;
        }

        int statusY = y + PANEL_HEIGHT - 126;
        context.drawTextWithShadow(textRenderer, Text.literal("STATUS"),
                x + 12, statusY, 0xFF7F98B2);
        context.drawTextWithShadow(textRenderer,
                Text.literal(selectedModule.isEnabled() ? "Enabled" : "Disabled"),
                x + 12, statusY + 16,
                selectedModule.isEnabled() ? 0xFF8BFFE1 : 0xFFB3C2D1);
    }

    private static List<String> wrap(String value, int maxChars) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (String word : value.split("\\s+")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > maxChars) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(word);
        }

        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    private void drawGlass(DrawContext context, int x, int y, int w, int h,
                           int color, float alpha, float radius, float hover) {
        WidgetStyle style = WidgetStyle.create()
                .tint(color, alpha)
                .blurRadius(12)
                .shadow(18.0f, 0.20f, 0.0f, 4.0f)
                .shadowColor(0x07111F, 0.42f)
                .smoothing(0.055f);

        ReGlassApi.create(context)
                .dimensions(x, y, w, h)
                .cornerRadius(radius)
                .style(style)
                .hover(hover)
                .render();
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int panelWidth = Math.min(PANEL_WIDTH, Math.max(360, width - 24));
        int panelX = (width - panelWidth) / 2;
        int panelY = (height - PANEL_HEIGHT) / 2;

        int categoryX = panelX + 13;
        int categoryY = panelY + 61;
        int categoryIndex = 0;
        for (ModuleCategory category : ModuleCategory.values()) {
            int rowY = categoryY + categoryIndex * 32;
            if (inside(mouseX, mouseY, categoryX, rowY, SIDEBAR_WIDTH - 10, 27)) {
                selectedCategory = category;
                selectFirstModule();
                return true;
            }
            categoryIndex++;
        }

        int listX = panelX + SIDEBAR_WIDTH + 28;
        int listY = panelY + 64;
        int listWidth = Math.max(190, panelWidth - SIDEBAR_WIDTH - 198);
        List<ClientModule> modules = ModuleManager.getModules(selectedCategory);

        for (int i = 0; i < modules.size(); i++) {
            int rowY = listY + i * (ROW_HEIGHT + ROW_GAP);
            if (inside(mouseX, mouseY, listX, rowY, listWidth, ROW_HEIGHT)) {
                selectedModule = modules.get(i);
                selectedModule.toggle();
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void selectFirstModule() {
        List<ClientModule> modules = ModuleManager.getModules(selectedCategory);
        selectedModule = modules.isEmpty() ? null : modules.get(0);
    }
}
