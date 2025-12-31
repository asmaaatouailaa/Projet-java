package com.asmaa.utils;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class I18n {
    
    private static MessageSource messageSource;
    
    public I18n(MessageSource messageSource) {
        I18n.messageSource = messageSource;
    }
    
    public static String get(String key) {
        return get(key, (Object[]) null);
    }
    
    public static String get(String key, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        if (messageSource == null) {
            return key; // Fallback si messageSource n'est pas initialisé
        }
        try {
            return messageSource.getMessage(key, args, locale);
        } catch (Exception e) {
            return key; // Retourne la clé si la traduction n'existe pas
        }
    }
}

