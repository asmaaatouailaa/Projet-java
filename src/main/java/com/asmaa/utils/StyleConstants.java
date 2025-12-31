package com.asmaa.utils;

/**
 * Centralized styling constants for the application.
 * This class contains all color values, gradients, and common styling properties
 * to ensure consistency across the application and easy maintenance.
 */
public final class StyleConstants {
    
    // Private constructor to prevent instantiation
    private StyleConstants() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    // ========== COLORS ==========
    
    /** Primary blue color */
    public static final String COLOR_PRIMARY_BLUE = "#64c8ff";
    
    /** Secondary blue color */
    public static final String COLOR_SECONDARY_BLUE = "#8ec5fc";
    
    /** Light blue color */
    public static final String COLOR_LIGHT_BLUE = "#a8d5ff";
    
    /** Very light blue color */
    public static final String COLOR_VERY_LIGHT_BLUE = "#c4e3ff";
    
    /** Ultra light blue color */
    public static final String COLOR_ULTRA_LIGHT_BLUE = "#e8f4f8";
    
    /** Dark background color */
    public static final String COLOR_DARK_BG = "#0a0e27";
    
    /** Medium dark background color */
    public static final String COLOR_MEDIUM_DARK_BG = "#1a1f3a";
    
    /** Dark blue background color */
    public static final String COLOR_DARK_BLUE_BG = "#1e3a5f";
    
    /** Lighter dark blue background color */
    public static final String COLOR_LIGHTER_DARK_BLUE_BG = "#2d4a6f";
    
    /** White color */
    public static final String COLOR_WHITE = "#ffffff";
    
    /** Error red color */
    public static final String COLOR_ERROR_RED = "#ff4444";
    
    /** Warning orange color */
    public static final String COLOR_WARNING_ORANGE = "#ffaa00";
    
    /** Success green color */
    public static final String COLOR_SUCCESS_GREEN = "#44ff44";
    
    // ========== GRADIENTS ==========
    
    /** Primary gradient for backgrounds */
    public static final String GRADIENT_PRIMARY = 
        "linear-gradient(180deg, " + COLOR_DARK_BG + " 0%, " + COLOR_MEDIUM_DARK_BG + 
        " 30%, " + COLOR_DARK_BLUE_BG + " 60%, " + COLOR_LIGHTER_DARK_BLUE_BG + " 100%)";
    
    /** Glassmorphism gradient for cards */
    public static final String GRADIENT_GLASS = 
        "linear-gradient(135deg, rgba(100, 200, 255, 0.2) 0%, rgba(70, 130, 180, 0.15) 50%, rgba(100, 200, 255, 0.18) 100%)";
    
    /** Button gradient */
    public static final String GRADIENT_BUTTON = 
        "linear-gradient(135deg, " + COLOR_PRIMARY_BLUE + " 0%, " + COLOR_SECONDARY_BLUE + 
        " 50%, " + COLOR_LIGHT_BLUE + " 100%)";
    
    /** Text gradient for titles */
    public static final String GRADIENT_TEXT = 
        "linear-gradient(135deg, " + COLOR_WHITE + " 0%, " + COLOR_LIGHT_BLUE + 
        " 50%, " + COLOR_PRIMARY_BLUE + " 100%)";
    
    /** Navigation bar gradient */
    public static final String GRADIENT_NAV_BAR = 
        "linear-gradient(180deg, rgba(10, 14, 39, 0.98) 0%, rgba(26, 31, 58, 0.95) 100%)";
    
    // ========== SHADOWS ==========
    
    /** Standard box shadow */
    public static final String SHADOW_STANDARD = 
        "0 12px 48px rgba(0, 0, 0, 0.4), 0 0 60px rgba(100, 200, 255, 0.25)";
    
    /** Hover box shadow */
    public static final String SHADOW_HOVER = 
        "0 24px 72px rgba(100, 200, 255, 0.6), 0 0 100px rgba(100, 200, 255, 0.5)";
    
    /** Button shadow */
    public static final String SHADOW_BUTTON = 
        "0 6px 20px rgba(100, 200, 255, 0.5), 0 0 40px rgba(100, 200, 255, 0.3)";
    
    /** Navigation bar shadow */
    public static final String SHADOW_NAV_BAR = 
        "0 4px 24px rgba(0, 0, 0, 0.6), 0 0 40px rgba(100, 200, 255, 0.25)";
    
    // ========== BORDERS ==========
    
    /** Standard border radius for cards */
    public static final String BORDER_RADIUS_CARD = "28px";
    
    /** Standard border radius for buttons */
    public static final String BORDER_RADIUS_BUTTON = "16px";
    
    /** Standard border radius for inputs */
    public static final String BORDER_RADIUS_INPUT = "12px";
    
    /** Standard border color */
    public static final String BORDER_COLOR = "rgba(100, 200, 255, 0.4)";
    
    /** Hover border color */
    public static final String BORDER_COLOR_HOVER = "rgba(100, 200, 255, 0.8)";
    
    // ========== SPACING ==========
    
    /** Standard padding for cards */
    public static final String PADDING_CARD = "2rem 1.5rem";
    
    /** Standard padding for sections */
    public static final String PADDING_SECTION = "1.5rem 2rem";
    
    /** Standard margin for sections */
    public static final String MARGIN_SECTION = "0.75rem auto";
    
    // ========== FONTS ==========
    
    /** Primary font family */
    public static final String FONT_FAMILY_PRIMARY = 
        "'Inter', 'Poppins', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif";
    
    /** Standard font size for titles */
    public static final String FONT_SIZE_TITLE = "clamp(1.75rem, 3.5vw, 2.5rem)";
    
    /** Standard font size for subtitles */
    public static final String FONT_SIZE_SUBTITLE = "1rem";
    
    // ========== TRANSITIONS ==========
    
    /** Standard transition */
    public static final String TRANSITION_STANDARD = "all 0.4s cubic-bezier(0.4, 0, 0.2, 1)";
    
    /** Fast transition */
    public static final String TRANSITION_FAST = "all 0.3s ease";
    
    // ========== BACKDROP FILTER ==========
    
    /** Standard backdrop blur */
    public static final String BACKDROP_BLUR = "blur(20px)";
    
    /** Strong backdrop blur */
    public static final String BACKDROP_BLUR_STRONG = "blur(30px)";
    
    // ========== IMAGE URLS ==========
    
    /** Default Moroccan event images by category */
    public static final String IMAGE_CONCERT_DEFAULT = 
        "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=400&h=400&fit=crop";
    
    public static final String IMAGE_THEATRE_DEFAULT = 
        "https://images.unsplash.com/photo-1503095396549-807759245b35?w=400&h=400&fit=crop";
    
    public static final String IMAGE_SPORT_DEFAULT = 
        "https://images.unsplash.com/photo-1574629810360-7efbbe195018?w=400&h=400&fit=crop";
    
    public static final String IMAGE_CONFERENCE_DEFAULT = 
        "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=400&h=400&fit=crop";
    
    public static final String IMAGE_DEFAULT = 
        "https://images.unsplash.com/photo-1511578314322-379afb476865?w=400&h=400&fit=crop";
}

