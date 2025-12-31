package com.asmaa.utils;

import com.asmaa.entities.Event;
import com.asmaa.entities.enums.EventCategory;

/**
 * Utility class for handling event images.
 * Provides methods to get appropriate default images based on event category.
 */
public final class ImageUtils {
    
    private ImageUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Gets the appropriate image URL for an event.
     * Returns the event's image URL if available, otherwise returns a default image
     * based on the event's category.
     * 
     * @param event The event to get the image for
     * @param width The desired image width (for Unsplash URLs)
     * @param height The desired image height (for Unsplash URLs)
     * @return The image URL
     */
    public static String getEventImageUrl(Event event, int width, int height) {
        if (event == null) {
            return getDefaultImageUrl(EventCategory.AUTRE, width, height);
        }
        
        String imageUrl = event.getImageUrl();
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            // If event has its own imageUrl, use it and update dimensions if it's an Unsplash URL
            if (imageUrl.contains("images.unsplash.com")) {
                return buildUnsplashUrl(imageUrl, width, height);
            }
            // For other URLs (like picsum), return as-is
            return imageUrl;
        }
        
        return getDefaultImageUrl(event.getCategorie(), width, height);
    }
    
    /**
     * Gets the default image URL for a given category.
     * 
     * @param category The event category
     * @param width The desired image width
     * @param height The desired image height
     * @return The default image URL for the category
     */
    public static String getDefaultImageUrl(EventCategory category, int width, int height) {
        String baseUrl;
        if (category == null) {
            baseUrl = StyleConstants.IMAGE_DEFAULT;
        } else {
            switch (category) {
                case CONCERT:
                    baseUrl = StyleConstants.IMAGE_CONCERT_DEFAULT;
                    break;
                case THEATRE:
                    baseUrl = StyleConstants.IMAGE_THEATRE_DEFAULT;
                    break;
                case SPORT:
                    baseUrl = StyleConstants.IMAGE_SPORT_DEFAULT;
                    break;
                case CONFERENCE:
                    baseUrl = StyleConstants.IMAGE_CONFERENCE_DEFAULT;
                    break;
                default:
                    baseUrl = StyleConstants.IMAGE_DEFAULT;
            }
        }
        
        return buildUnsplashUrl(baseUrl, width, height);
    }
    
    /**
     * Builds an Unsplash URL with specified dimensions and quality settings.
     * 
     * @param baseUrl The base Unsplash URL
     * @param width The desired width
     * @param height The desired height
     * @return The complete Unsplash URL with dimensions and quality
     */
    private static String buildUnsplashUrl(String baseUrl, int width, int height) {
        // Add quality parameter for better image clarity (q=90 for high quality)
        String qualityParam = "&q=90&auto=format";
        
        if (baseUrl.contains("w=") && baseUrl.contains("h=")) {
            // URL already has dimensions, replace them and add quality
            String url = baseUrl.replaceFirst("w=\\d+", "w=" + width)
                               .replaceFirst("h=\\d+", "h=" + height);
            // Remove existing quality params if any
            url = url.replaceAll("[&?]q=\\d+", "").replaceAll("[&?]auto=[^&]*", "");
            // Add quality param
            if (url.contains("?")) {
                return url + qualityParam;
            } else {
                return url + "?" + qualityParam.substring(1); // Remove leading &
            }
        } else if (baseUrl.contains("?")) {
            // URL has query params, append dimensions and quality
            return baseUrl + "&w=" + width + "&h=" + height + "&fit=crop" + qualityParam;
        } else {
            // URL has no query params, add them
            return baseUrl + "?w=" + width + "&h=" + height + "&fit=crop" + qualityParam;
        }
    }
    
    /**
     * Gets a standard-sized event image (400x400).
     * 
     * @param event The event
     * @return The image URL
     */
    public static String getEventImageUrl(Event event) {
        return getEventImageUrl(event, 400, 400);
    }
    
    /**
     * Gets a large event image for detail views (1200x600).
     * 
     * @param event The event
     * @return The image URL
     */
    public static String getEventImageUrlLarge(Event event) {
        return getEventImageUrl(event, 1200, 600);
    }
}

