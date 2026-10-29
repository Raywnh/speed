package com.example.client.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.DoubleFunction;

public class ValueSlider extends AbstractSliderButton {
    private final DoubleFunction<Component> messageFormatter;
    private final Consumer<Double> onValueChange;

    public ValueSlider(int x, int y, int width, int height, double initialNormalized,
                       DoubleFunction<Component> messageFormatter, Consumer<Double> onValueChange) {
        super(x, y, width, height, Component.empty(), Math.max(0.0, Math.min(1.0, initialNormalized)));
        this.messageFormatter = messageFormatter;
        this.onValueChange = onValueChange;
        this.updateMessage();
    }

    public double getNormalizedValue() {
        return this.value;
    }

    public void setNormalizedValue(double val) {
        this.setValue(Math.max(0.0, Math.min(1.0, val)));
        this.updateMessage();
    }

    @Override
    protected void updateMessage() {
        if (this.messageFormatter != null) {
            this.setMessage(this.messageFormatter.apply(this.value));
        }
    }

    @Override
    protected void applyValue() {
        if (this.onValueChange != null) {
            this.onValueChange.accept(this.value);
        }
    }
}

