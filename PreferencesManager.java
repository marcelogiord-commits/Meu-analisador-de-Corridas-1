package com.rideanalyzer.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Gerenciador de preferências do usuário
 */
public class PreferencesManager {
    
    // Nome do arquivo de preferências
    private static final String PREFS_NAME = "RideAnalyzerPrefs";
    
    // Chaves para as preferências
    private static final String KEY_MIN_VALUE_PER_KM = "min_value_per_km";
    private static final String KEY_MIN_VALUE_PER_HOUR = "min_value_per_hour";
    private static final String KEY_OPERATIONAL_COST_PER_KM = "operational_cost_per_km";
    
    // Valores padrão
    private static final double DEFAULT_MIN_VALUE_PER_KM = 1.50;
    private static final double DEFAULT_MIN_VALUE_PER_HOUR = 20.00;
    private static final double DEFAULT_OPERATIONAL_COST_PER_KM = 0.50;
    
    // Referência para as preferências compartilhadas
    private SharedPreferences preferences;
    
    /**
     * Construtor
     */
    public PreferencesManager(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Obtém o valor mínimo por km
     */
    public double getMinValuePerKm() {
        return Double.longBitsToDouble(preferences.getLong(
                KEY_MIN_VALUE_PER_KM, 
                Double.doubleToLongBits(DEFAULT_MIN_VALUE_PER_KM)));
    }
    
    /**
     * Define o valor mínimo por km
     */
    public void setMinValuePerKm(double value) {
        preferences.edit()
                .putLong(KEY_MIN_VALUE_PER_KM, Double.doubleToLongBits(value))
                .apply();
    }
    
    /**
     * Obtém o valor mínimo por hora
     */
    public double getMinValuePerHour() {
        return Double.longBitsToDouble(preferences.getLong(
                KEY_MIN_VALUE_PER_HOUR, 
                Double.doubleToLongBits(DEFAULT_MIN_VALUE_PER_HOUR)));
    }
    
    /**
     * Define o valor mínimo por hora
     */
    public void setMinValuePerHour(double value) {
        preferences.edit()
                .putLong(KEY_MIN_VALUE_PER_HOUR, Double.doubleToLongBits(value))
                .apply();
    }
    
    /**
     * Obtém o custo operacional por km
     */
    public double getOperationalCostPerKm() {
        return Double.longBitsToDouble(preferences.getLong(
                KEY_OPERATIONAL_COST_PER_KM, 
                Double.doubleToLongBits(DEFAULT_OPERATIONAL_COST_PER_KM)));
    }
    
    /**
     * Define o custo operacional por km
     */
    public void setOperationalCostPerKm(double value) {
        preferences.edit()
                .putLong(KEY_OPERATIONAL_COST_PER_KM, Double.doubleToLongBits(value))
                .apply();
    }
    
    /**
     * Restaura todas as configurações para os valores padrão
     */
    public void restoreDefaults() {
        setMinValuePerKm(DEFAULT_MIN_VALUE_PER_KM);
        setMinValuePerHour(DEFAULT_MIN_VALUE_PER_HOUR);
        setOperationalCostPerKm(DEFAULT_OPERATIONAL_COST_PER_KM);
    }
}
