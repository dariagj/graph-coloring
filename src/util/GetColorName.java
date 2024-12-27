package util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import javafx.scene.paint.Color;

public class GetColorName {
        private static String getColorName(Color color) {
        // Use reflection to find the field name corresponding to the color
        Field[] fields = Color.class.getDeclaredFields();
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType().equals(Color.class)) {
                try {
                    if (color.equals(field.get(null))) { // Compare the color with the field value
                        return field.getName(); // Return the name of the matching color
                    }
                } catch (IllegalAccessException e) {
                    e.printStackTrace();
                }
            }
        }
        return "Unknown Color"; // Return a default name if no match is found
    }
}
