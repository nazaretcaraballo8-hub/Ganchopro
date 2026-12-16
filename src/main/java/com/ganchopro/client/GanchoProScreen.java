package com.ganchopro.client;

import com.ganchopro.HookManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.Consumer;

/** Menu para subir/bajar el alcance y la velocidad del Gancho Pro. */
public class GanchoProScreen extends Screen {
    private final Screen parent;

    public GanchoProScreen(Screen parent) {
        super(Text.translatable("gui.ganchopro.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        addDrawableChild(new ValueSlider(cx - 100, cy - 30, 200, 20, "gui.ganchopro.range",
                HookManager.MIN_RANGE, HookManager.MAX_RANGE, 1.0, "%.0f",
                ClientSettings.range, v -> ClientSettings.range = v));

        addDrawableChild(new ValueSlider(cx - 100, cy - 4, 200, 20, "gui.ganchopro.speed",
                HookManager.MIN_SPEED, HookManager.MAX_SPEED, 0.1, "%.1f",
                ClientSettings.speed, v -> ClientSettings.speed = v));

        addDrawableChild(ButtonWidget.builder(Text.translatable("gui.ganchopro.reset"), b -> {
            ClientSettings.reset();
            clearAndInit();
        }).dimensions(cx - 100, cy + 30, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> close())
                .dimensions(cx + 2, cy + 30, 98, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 60, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    /** Se llama siempre que la pantalla se cierra (Esc, Hecho...). */
    @Override
    public void removed() {
        ClientSettings.save();
        ClientSettings.send();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class ValueSlider extends SliderWidget {
        private final String key;
        private final double min, max, step;
        private final String fmt;
        private final Consumer<Double> onChange;

        ValueSlider(int x, int y, int w, int h, String key, double min, double max, double step,
                    String fmt, double current, Consumer<Double> onChange) {
            super(x, y, w, h, Text.empty(), (current - min) / (max - min));
            this.key = key;
            this.min = min;
            this.max = max;
            this.step = step;
            this.fmt = fmt;
            this.onChange = onChange;
            updateMessage();
        }

        private double actual() {
            double raw = min + this.value * (max - min);
            return Math.round(raw / step) * step;
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.translatable(key, String.format(Locale.ROOT, fmt, actual())));
        }

        @Override
        protected void applyValue() {
            onChange.accept(actual());
        }
    }
}
