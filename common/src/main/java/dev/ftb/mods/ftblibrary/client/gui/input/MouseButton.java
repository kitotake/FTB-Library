package dev.ftb.mods.ftblibrary.client.gui.input;


import net.minecraft.util.Util;

public class MouseButton {
    private static final MouseButton[] BUTTONS = Util.make(new MouseButton[16], array -> {
        for (var i = 0; i < array.length; i++) {
            array[i] = new MouseButton(i);
        }
    });
    // Numeros SDL (26.3+) : 1 gauche, 2 milieu, 3 droit, 4 precedent, 5 suivant
    public static final MouseButton LEFT = get(1);
    public static final MouseButton RIGHT = get(3);
    public static final MouseButton MIDDLE = get(2);
    public static final MouseButton BACK = get(4);
    public static final MouseButton NEXT = get(5);

    public final int id;

    private MouseButton(int b) {
        id = b;
    }

    public static MouseButton get(int i) {
        return i >= 0 && i < BUTTONS.length ? BUTTONS[i] : BUTTONS[BUTTONS.length - 1];
    }

    public int hashCode() {
        return id;
    }

    public boolean isLeft() {
        return id == LEFT.id;
    }

    public boolean isRight() {
        return id == RIGHT.id;
    }

    public boolean isMiddle() {
        return id == MIDDLE.id;
    }

    public int getId() {
        return id;
    }
}
