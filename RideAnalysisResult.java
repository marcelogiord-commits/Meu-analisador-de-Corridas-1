package com.rideanalyzer.calculation;

/**
 * Classe que armazena os resultados da análise de uma corrida
 */
public class RideAnalysisResult {
    
    // Valores numéricos
    private double rideValue;            // Valor total da corrida
    private double distanceKm;           // Distância em km
    private double estimatedTimeMinutes; // Tempo estimado em minutos
    private double valuePerKm;           // Valor por km
    private double valuePerHour;         // Valor por hora
    private double estimatedProfit;      // Lucro estimado
    private int classification;          // Classificação (0=vermelho, 1=amarelo, 2=verde)
    
    // Valores formatados para exibição
    private String formattedRideValue;
    private String formattedValuePerKm;
    private String formattedValuePerHour;
    private String formattedEstimatedProfit;
    
    /**
     * Construtor
     */
    public RideAnalysisResult(
            double rideValue,
            double distanceKm,
            double estimatedTimeMinutes,
            double valuePerKm,
            double valuePerHour,
            double estimatedProfit,
            int classification,
            String formattedRideValue,
            String formattedValuePerKm,
            String formattedValuePerHour,
            String formattedEstimatedProfit) {
        
        this.rideValue = rideValue;
        this.distanceKm = distanceKm;
        this.estimatedTimeMinutes = estimatedTimeMinutes;
        this.valuePerKm = valuePerKm;
        this.valuePerHour = valuePerHour;
        this.estimatedProfit = estimatedProfit;
        this.classification = classification;
        this.formattedRideValue = formattedRideValue;
        this.formattedValuePerKm = formattedValuePerKm;
        this.formattedValuePerHour = formattedValuePerHour;
        this.formattedEstimatedProfit = formattedEstimatedProfit;
    }
    
    // Getters
    
    public double getRideValue() {
        return rideValue;
    }
    
    public double getDistanceKm() {
        return distanceKm;
    }
    
    public double getEstimatedTimeMinutes() {
        return estimatedTimeMinutes;
    }
    
    public double getValuePerKm() {
        return valuePerKm;
    }
    
    public double getValuePerHour() {
        return valuePerHour;
    }
    
    public double getEstimatedProfit() {
        return estimatedProfit;
    }
    
    public int getClassification() {
        return classification;
    }
    
    public String getFormattedRideValue() {
        return formattedRideValue;
    }
    
    public String getFormattedValuePerKm() {
        return formattedValuePerKm;
    }
    
    public String getFormattedValuePerHour() {
        return formattedValuePerHour;
    }
    
    public String getFormattedEstimatedProfit() {
        return formattedEstimatedProfit;
    }
    
    /**
     * Verifica se a corrida é lucrativa
     * @return true se a classificação for verde ou amarela
     */
    public boolean isProfitable() {
        return classification > RideCalculator.CLASSIFICATION_RED;
    }
    
    /**
     * Verifica se a corrida é altamente lucrativa
     * @return true se a classificação for verde
     */
    public boolean isHighlyProfitable() {
        return classification == RideCalculator.CLASSIFICATION_GREEN;
    }
}
