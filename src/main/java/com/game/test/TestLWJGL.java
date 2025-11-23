package com.game.test;

import org.lwjgl.glfw.GLFW;

public class TestLWJGL {
    public static void main(String[] args) {
        System.out.println("Test LWJGL...");
        
        if (!GLFW.glfwInit()) {
            System.out.println("❌ GLFW init failed");
            return;
        }
        
        System.out.println("✅ GLFW initialisé");
        
        // Détecte les manettes
        for (int jid = GLFW.GLFW_JOYSTICK_1; jid <= GLFW.GLFW_JOYSTICK_LAST; jid++) {
            if (GLFW.glfwJoystickPresent(jid)) {
                String name = GLFW.glfwGetJoystickName(jid);
                System.out.println("✅ Manette " + jid + " : " + name);
            }
        }
        
        System.out.println("Test terminé");
    }
}