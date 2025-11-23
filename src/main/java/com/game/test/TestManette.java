package com.game.test;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import org.lwjgl.glfw.GLFW;

public class TestManette {

    public static void main(String[] args) {
        // Initialiser GLFW
        if (!GLFW.glfwInit()) {
            System.err.println("Impossible d'initialiser GLFW !");
            System.exit(1);
        }

        System.out.println("GLFW initialisé avec succès.");

        for (int jid = GLFW.GLFW_JOYSTICK_1; jid <= GLFW.GLFW_JOYSTICK_16; jid++) {
            if (GLFW.glfwJoystickPresent(jid)) {
                String name = GLFW.glfwGetJoystickName(jid);
                System.out.println("Joystick trouvé : ID=" + jid + ", Nom=" + name);

                FloatBuffer axes = GLFW.glfwGetJoystickAxes(jid);
                if (axes != null) {
                    System.out.println("Axes :");
                    for (int i = 0; i < axes.limit(); i++) {
                        System.out.println("  Axe " + i + " = " + axes.get(i));
                    }
                }

                ByteBuffer buttons = GLFW.glfwGetJoystickButtons(jid);
                if (buttons != null) {
                    System.out.println("Boutons :");
                    for (int i = 0; i < buttons.limit(); i++) {
                        System.out.println("  Bouton " + i + " = " + buttons.get(i));
                    }
                }
            }
        }

        GLFW.glfwTerminate();
        System.out.println("GLFW terminé.");
    }
}
