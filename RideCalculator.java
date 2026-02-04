package com.rideanalyzer.calculation;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Classe responsável por realizar os cálculos de análise de corridas
 */
public class RideCalculator {

    // Parâmetros de configuração (podem ser personalizados pelo usuário)
    private double minValuePerKm;       // Valor mínimo por km para corrida ser considerada boa
    private double minValuePerHour;     // Valor mínimo por hora para corrida ser considerada boa
    private double operationalCostPerKm; // Custo operacional por km (combustível, manutenção, etc.)
    
    // Constantes para classificação
    public static final int CLASSIFICATION_RED = 0;    // Corrida ruim
    public static final int CLASSIFICATION_YELLOW = 1; // Corrida média
    public static final int CLASSIFICATION_GREEN = 2;  // Corrida boa
    
    // Formato para valores monetários
    private NumberFormat currencyFormat;
    
    /**
     * Construtor com parâmetros padrão
     */
    public RideCalculator() {
        // Valores padrão
        this.minValuePerKm = 1.50;       // R$ 1,50 por km
        this.minValuePerHour = 20.00;    // R$ 20,00 por hora
        this.operationalCostPerKm = 0.50; // R$ 0,50 por km
        
        // Inicializa formatador de moeda
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    }
    
    /**
     * Construtor com parâmetros personalizados
     */
    public RideCalculator(double minValuePerKm, double minValuePerHour, double operationalCostPerKm) {
        this.minValuePerKm = minValuePerKm;
        this.minValuePerHour = minValuePerHour;
        this.operationalCostPerKm = operationalCostPerKm;
        
        // Inicializa formatador de moeda
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    }
    
    /**
     * Calcula o valor por km
     * @param rideValue Valor total da corrida
     * @param distanceKm Distância em km
     * @return Valor por km
     */
    public double calculateValuePerKm(double rideValue, double distanceKm) {
        if (distanceKm <= 0) {
            return 0;
        }
        return rideValue / distanceKm;
    }
    
    /**
     * Calcula o valor por hora
     * @param rideValue Valor total da corrida
     * @param estimatedTimeMinutes Tempo estimado em minutos
     * @return Valor por hora
     */
    public double calculateValuePerHour(double rideValue, double estimatedTimeMinutes) {
        if (estimatedTimeMinutes <= 0) {
            return 0;
        }
        return (rideValue / estimatedTimeMinutes) * 60;
    }
    
    /**
     * Calcula o lucro estimado
     * @param rideValue Valor total da corrida
     * @param distanceKm Distância em km
     * @return Lucro estimado
     */
    public double calculateEstimatedProfit(double rideValue, double distanceKm) {
        double operationalCost = distanceKm * operationalCostPerKm;
        return rideValue - operationalCost;
    }
    
    /**
     * Classifica a corrida com base nos parâmetros definidos
     * @param valuePerKm Valor por km
     * @param valuePerHour Valor por hora
     * @return Classificação (0=vermelho, 1=amarelo, 2=verde)
     */
    public int classifyRide(double valuePerKm, double valuePerHour) {
        // Se ambos os valores estiverem abaixo do mínimo, é uma corrida ruim
        if (valuePerKm < minValuePerKm && valuePerHour < minValuePerHour) {
            return CLASSIFICATION_RED;
        }
        
        // Se ambos os valores estiverem acima do mínimo, é uma corrida boa
        if (valuePerKm >= minValuePerKm && valuePerHour >= minValuePerHour) {
            return CLASSIFICATION_GREEN;
        }
        
        // Se apenas um dos valores estiver acima do mínimo, é uma corrida média
        return CLASSIFICATION_YELLOW;
    }
    
    /**
     * Analisa uma corrida completa e retorna os resultados
     * @param rideValue Valor total da corrida
     * @param distanceKm Distância em km
     * @param estimatedTimeMinutes Tempo estimado em minutos
     * @return Objeto RideAnalysisResult com todos os resultados calculados
     */
    public RideAnalysisResult analyzeRide(double rideValue, double distanceKm, double estimatedTimeMinutes) {
        // Calcula métricas
        double valuePerKm = calculateValuePerKm(rideValue, distanceKm);
        double valuePerHour = calculateValuePerHour(rideValue, estimatedTimeMinutes);
        double estimatedProfit = calculateEstimatedProfit(rideValue, distanceKm);
        int classification = classifyRide(valuePerKm, valuePerHour);
        
        // Formata valores para exibição
        String formattedRideValue = currencyFormat.format(rideValue);
        String formattedValuePerKm = currencyFormat.format(valuePerKm) + "/km";
        String formattedValuePerHour = currencyFormat.format(valuePerHour) + "/h";
        String formattedEstimatedProfit = currencyFormat.format(estimatedProfit);
        
        // Cria e retorna o resultado
        return new RideAnalysisResult(
            rideValue,
            distanceKm,
            estimatedTimeMinutes,
            valuePerKm,
            valuePerHour,
            estimatedProfit,
            classification,
            formattedRideValue,
            formattedValuePerKm,
            formattedValuePerHour,
            formattedEstimatedProfit
        );
    }
    
    // Getters e Setters
    
    public double getMinValuePerKm() {
        return minValuePerKm;
    }
    
    public void setMinValuePerKm(double minValuePerKm) {
        this.minValuePerKm = minValuePerKm;
    }
    
    public double getMinValuePerHour() {
        return minValuePerHour;
    }
    
    public void setMinValuePerHour(double minValuePerHour) {
        this.minValuePerHour = minValuePerHour;
    }
    
    public double getOperationalCostPerKm() {
        return operationalCostPerKm;
    }
    
    public void setOperationalCostPerKm(double operationalCostPerKm) {
        this.operationalCostPerKm = operationalCostPerKm;
    }
}
