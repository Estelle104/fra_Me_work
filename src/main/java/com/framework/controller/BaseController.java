package com.framework.controller;

import java.util.Collections;
import java.util.Map;

public abstract class BaseController {

    // Configuration accessible par le contrôleur
    private volatile Map<String, String> configuration =
            Collections.emptyMap();

    /**
     * Injection de la configuration par le framework.
     */
    public final void setConfiguration(Map<String, String> configuration) {

        if (configuration == null) {
            this.configuration = Collections.emptyMap();
        } else {
            this.configuration = configuration;
        }
    }

    /**
     * Récupérer une configuration.
     */
    protected String getConfig(String nom) {

        return configuration.get(nom);
    }

    /**
     * Récupérer une configuration avec une valeur par défaut.
     */
    protected String getConfig(String nom, String valeurParDefaut) {

        return configuration.getOrDefault(nom, valeurParDefaut);
    }
}