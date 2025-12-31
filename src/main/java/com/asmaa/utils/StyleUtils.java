package com.asmaa.utils;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.dom.Style;

/**
 * Utility class for applying common styling patterns to Vaadin components.
 * This class provides reusable methods to maintain consistency across the application.
 */
public final class StyleUtils {
    
    private StyleUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Applies glassmorphism effect to a component.
     * 
     * @param component The component to style
     * @param borderRadius The border radius value
     */
    public static void applyGlassmorphism(Component component, String borderRadius) {
        Style style = component.getStyle();
        style.set("background", StyleConstants.GRADIENT_GLASS);
        style.set("border-radius", borderRadius);
        style.set("backdrop-filter", StyleConstants.BACKDROP_BLUR);
        style.set("-webkit-backdrop-filter", StyleConstants.BACKDROP_BLUR);
        style.set("border", "2px solid " + StyleConstants.BORDER_COLOR);
        style.set("box-shadow", StyleConstants.SHADOW_STANDARD);
    }
    
    /**
     * Applies glassmorphism effect with standard card border radius.
     * 
     * @param component The component to style
     */
    public static void applyGlassmorphismCard(Component component) {
        applyGlassmorphism(component, StyleConstants.BORDER_RADIUS_CARD);
    }
    
    /**
     * Applies primary button styling.
     * 
     * @param component The component to style
     */
    public static void applyPrimaryButtonStyle(Component component) {
        Style style = component.getStyle();
        style.set("background", StyleConstants.GRADIENT_BUTTON);
        style.set("border", "2px solid " + StyleConstants.BORDER_COLOR);
        style.set("border-radius", StyleConstants.BORDER_RADIUS_BUTTON);
        style.set("color", StyleConstants.COLOR_DARK_BG);
        style.set("font-weight", "800");
        style.set("box-shadow", StyleConstants.SHADOW_BUTTON);
        style.set("transition", StyleConstants.TRANSITION_STANDARD);
    }
    
    /**
     * Applies secondary button styling.
     * 
     * @param component The component to style
     */
    public static void applySecondaryButtonStyle(Component component) {
        Style style = component.getStyle();
        style.set("background", "rgba(100, 200, 255, 0.15)");
        style.set("border", "2px solid " + StyleConstants.BORDER_COLOR);
        style.set("border-radius", StyleConstants.BORDER_RADIUS_BUTTON);
        style.set("color", StyleConstants.COLOR_LIGHT_BLUE);
        style.set("font-weight", "700");
        style.set("transition", StyleConstants.TRANSITION_FAST);
    }
    
    /**
     * Applies gradient text effect.
     * 
     * @param component The component to style
     */
    public static void applyGradientText(Component component) {
        Style style = component.getStyle();
        style.set("background", StyleConstants.GRADIENT_TEXT);
        style.set("-webkit-background-clip", "text");
        style.set("-webkit-text-fill-color", "transparent");
        style.set("background-clip", "text");
    }
    
    /**
     * Applies hover glow effect.
     * 
     * @param component The component to style
     * @param glowColor The glow color (default: primary blue)
     */
    public static void applyHoverGlow(Component component, String glowColor) {
        String color = glowColor != null ? glowColor : StyleConstants.COLOR_PRIMARY_BLUE;
        component.getElement().addEventListener("mouseenter", e -> {
            component.getStyle().set("box-shadow", 
                "0 0 30px " + color + ", 0 0 60px " + color);
        });
        component.getElement().addEventListener("mouseleave", e -> {
            component.getStyle().remove("box-shadow");
        });
    }
    
    /**
     * Applies standard hover effect with scale and shadow.
     * 
     * @param component The component to style
     */
    public static void applyHoverEffect(Component component) {
        component.getElement().addEventListener("mouseenter", e -> {
            Style style = component.getStyle();
            style.set("transform", "translateY(-10px) scale(1.05)");
            style.set("box-shadow", StyleConstants.SHADOW_HOVER);
        });
        component.getElement().addEventListener("mouseleave", e -> {
            Style style = component.getStyle();
            style.set("transform", "translateY(0) scale(1)");
            style.set("box-shadow", StyleConstants.SHADOW_STANDARD);
        });
    }
    
    /**
     * Applies full viewport height constraints (no scrolling).
     * 
     * @param component The component to style
     */
    public static void applyNoScrollLayout(Component component) {
        Style style = component.getStyle();
        style.set("height", "100vh");
        style.set("max-height", "100vh");
        style.set("overflow-x", "hidden");
        style.set("overflow-y", "hidden");
        style.set("display", "flex");
        style.set("flex-direction", "column");
        style.set("box-sizing", "border-box");
    }
    
    /**
     * Applies standard input field styling.
     * 
     * @param component The component to style
     */
    public static void applyInputStyle(Component component) {
        Style style = component.getStyle();
        style.set("border-radius", StyleConstants.BORDER_RADIUS_INPUT);
        style.set("border", "2px solid " + StyleConstants.BORDER_COLOR);
        style.set("background", "rgba(10, 14, 39, 0.8)");
        style.set("color", StyleConstants.COLOR_WHITE);
        style.set("backdrop-filter", StyleConstants.BACKDROP_BLUR);
    }
}

