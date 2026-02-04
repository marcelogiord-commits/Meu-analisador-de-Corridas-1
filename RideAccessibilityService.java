package com.rideanalyzer.service;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.rideanalyzer.R;
import com.rideanalyzer.calculation.RideAnalysisResult;
import com.rideanalyzer.calculation.RideCalculator;
import com.rideanalyzer.storage.RideHistoryManager;
import com.rideanalyzer.utils.PreferencesManager;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Serviço de acessibilidade que monitora os aplicativos Uber e 99
 * para capturar informações de corridas oferecidas
 */
public class RideAccessibilityService extends AccessibilityService {

    // Constantes para identificação dos aplicativos
    private static final String UBER_PACKAGE = "com.ubercab";
    private static final String NINENINE_PACKAGE = "com.taxis99";
    
    // Padrões de expressão regular para extrair informações
    private static final Pattern UBER_PRICE_PATTERN = Pattern.compile("R\\$\\s*(\\d+[,.]\\d+)");
    private static final Pattern UBER_DISTANCE_PATTERN = Pattern.compile("(\\d+[,.]?\\d*)\\s*km");
    private static final Pattern UBER_TIME_PATTERN = Pattern.compile("(\\d+)\\s*min");
    
    private static final Pattern NINENINE_PRICE_PATTERN = Pattern.compile("R\\$\\s*(\\d+[,.]\\d+)");
    private static final Pattern NINENINE_DISTANCE_PATTERN = Pattern.compile("(\\d+[,.]?\\d*)\\s*km");
    private static final Pattern NINENINE_TIME_PATTERN = Pattern.compile("(\\d+)\\s*min");
    
    // Gerenciadores
    private RideCalculator calculator;
    private RideHistoryManager historyManager;
    private PreferencesManager preferencesManager;
    
    // Variáveis para a interface de sobreposição
    private WindowManager windowManager;
    private View overlayView;
    private boolean isOverlayShowing = false;
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Inicializa os gerenciadores
        preferencesManager = new PreferencesManager(this);
        calculator = new RideCalculator(
                preferencesManager.getMinValuePerKm(),
                preferencesManager.getMinValuePerHour(),
                preferencesManager.getOperationalCostPerKm()
        );
        historyManager = new RideHistoryManager(this);
        
        // Inicializa o gerenciador de janelas
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
    }
    
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Verifica se o evento é de um dos aplicativos monitorados
        String packageName = event.getPackageName() != null ? event.getPackageName().toString() : "";
        
        if (!packageName.equals(UBER_PACKAGE) && !packageName.equals(NINENINE_PACKAGE)) {
            return;
        }
        
        // Verifica se é um evento de tipo relevante (mudança de conteúdo da janela)
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }
        
        // Obtém a raiz da hierarquia de nós de acessibilidade
        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) {
            return;
        }
        
        try {
            // Verifica se é uma tela de oferta de corrida
            if (isRideOfferScreen(rootNode, packageName)) {
                // Extrai informações da corrida
                RideInfo rideInfo = extractRideInfo(rootNode, packageName);
                
                if (rideInfo != null && rideInfo.isValid()) {
                    // Analisa a corrida
                    RideAnalysisResult result = calculator.analyzeRide(
                            rideInfo.getRideValue(),
                            rideInfo.getDistanceKm(),
                            rideInfo.getEstimatedTimeMinutes()
                    );
                    
                    // Exibe a sobreposição com os resultados
                    showOverlay(result, packageName);
                }
            }
        } finally {
            rootNode.recycle();
        }
    }
    
    @Override
    public void onInterrupt() {
        // Chamado quando o serviço é interrompido
        hideOverlay();
    }
    
    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        
        // Configura o serviço de acessibilidade
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED | 
                          AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 100;
        info.packageNames = new String[] { UBER_PACKAGE, NINENINE_PACKAGE };
        
        setServiceInfo(info);
        
        // Notifica o usuário que o serviço está ativo
        Toast.makeText(this, R.string.service_running, Toast.LENGTH_SHORT).show();
    }
    
    /**
     * Verifica se a tela atual é uma oferta de corrida
     */
    private boolean isRideOfferScreen(AccessibilityNodeInfo rootNode, String packageName) {
        if (packageName.equals(UBER_PACKAGE)) {
            // Lógica para identificar tela de oferta do Uber
            return rootNode.findAccessibilityNodeInfosByText("Aceitar viagem").size() > 0 ||
                   rootNode.findAccessibilityNodeInfosByText("Accept trip").size() > 0;
        } else if (packageName.equals(NINENINE_PACKAGE)) {
            // Lógica para identificar tela de oferta do 99
            return rootNode.findAccessibilityNodeInfosByText("Aceitar").size() > 0 ||
                   rootNode.findAccessibilityNodeInfosByText("Accept").size() > 0;
        }
        
        return false;
    }
    
    /**
     * Extrai informações da corrida da tela
     */
    private RideInfo extractRideInfo(AccessibilityNodeInfo rootNode, String packageName) {
        String screenText = getScreenText(rootNode);
        
        if (screenText.isEmpty()) {
            return null;
        }
        
        double rideValue = 0;
        double distanceKm = 0;
        double estimatedTimeMinutes = 0;
        
        if (packageName.equals(UBER_PACKAGE)) {
            // Extrai informações do Uber
            Matcher priceMatcher = UBER_PRICE_PATTERN.matcher(screenText);
            if (priceMatcher.find()) {
                rideValue = parseDouble(priceMatcher.group(1));
            }
            
            Matcher distanceMatcher = UBER_DISTANCE_PATTERN.matcher(screenText);
            if (distanceMatcher.find()) {
                distanceKm = parseDouble(distanceMatcher.group(1));
            }
            
            Matcher timeMatcher = UBER_TIME_PATTERN.matcher(screenText);
            if (timeMatcher.find()) {
                estimatedTimeMinutes = parseDouble(timeMatcher.group(1));
            }
        } else if (packageName.equals(NINENINE_PACKAGE)) {
            // Extrai informações do 99
            Matcher priceMatcher = NINENINE_PRICE_PATTERN.matcher(screenText);
            if (priceMatcher.find()) {
                rideValue = parseDouble(priceMatcher.group(1));
            }
            
            Matcher distanceMatcher = NINENINE_DISTANCE_PATTERN.matcher(screenText);
            if (distanceMatcher.find()) {
                distanceKm = parseDouble(distanceMatcher.group(1));
            }
            
            Matcher timeMatcher = NINENINE_TIME_PATTERN.matcher(screenText);
            if (timeMatcher.find()) {
                estimatedTimeMinutes = parseDouble(timeMatcher.group(1));
            }
        }
        
        return new RideInfo(rideValue, distanceKm, estimatedTimeMinutes, packageName);
    }
    
    /**
     * Obtém o texto completo da tela
     */
    private String getScreenText(AccessibilityNodeInfo node) {
        StringBuilder sb = new StringBuilder();
        getTextRecursive(node, sb);
        return sb.toString();
    }
    
    /**
     * Função recursiva para extrair texto de todos os nós
     */
    private void getTextRecursive(AccessibilityNodeInfo node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        
        if (node.getText() != null) {
            sb.append(node.getText()).append(" ");
        }
        
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                getTextRecursive(child, sb);
                child.recycle();
            }
        }
    }
    
    /**
     * Converte string para double, tratando formatação brasileira
     */
    private double parseDouble(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        
        // Substitui vírgula por ponto para parsing correto
        value = value.replace(",", ".");
        
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * Exibe a sobreposição com os resultados da análise
     */
    private void showOverlay(final RideAnalysisResult result, final String packageName) {
        // Se já estiver mostrando uma sobreposição, remove-a primeiro
        if (isOverlayShowing) {
            hideOverlay();
        }
        
        // Infla o layout da sobreposição
        LayoutInflater inflater = LayoutInflater.from(this);
        overlayView = inflater.inflate(R.layout.overlay_ride_evaluation, null);
        
        // Configura os parâmetros da janela
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        
        params.gravity = Gravity.TOP;
        
        // Preenche os dados na interface
        TextView txtRideValue = overlayView.findViewById(R.id.txt_ride_value);
        TextView txtDistance = overlayView.findViewById(R.id.txt_distance);
        TextView txtEstimatedTime = overlayView.findViewById(R.id.txt_estimated_time);
        TextView txtValuePerKm = overlayView.findViewById(R.id.txt_value_per_km);
        TextView txtValuePerHour = overlayView.findViewById(R.id.txt_value_per_hour);
        TextView txtEstimatedProfit = overlayView.findViewById(R.id.txt_estimated_profit);
        
        View indicatorRed = overlayView.findViewById(R.id.indicator_red);
        View indicatorYellow = overlayView.findViewById(R.id.indicator_yellow);
        View indicatorGreen = overlayView.findViewById(R.id.indicator_green);
        
        // Define os valores
        txtRideValue.setText(result.getFormattedRideValue());
        txtDistance.setText(String.format("%.1f km", result.getDistanceKm()));
        txtEstimatedTime.setText(String.format("%.0f min", result.getEstimatedTimeMinutes()));
        txtValuePerKm.setText(result.getFormattedValuePerKm());
        txtValuePerHour.setText(result.getFormattedValuePerHour());
        txtEstimatedProfit.setText(result.getFormattedEstimatedProfit());
        
        // Ativa o indicador apropriado
        switch (result.getClassification()) {
            case RideCalculator.CLASSIFICATION_RED:
                indicatorRed.setBackgroundResource(R.drawable.circle_indicator_red);
                break;
            case RideCalculator.CLASSIFICATION_YELLOW:
                indicatorYellow.setBackgroundResource(R.drawable.circle_indicator_yellow);
                break;
            case RideCalculator.CLASSIFICATION_GREEN:
                indicatorGreen.setBackgroundResource(R.drawable.circle_indicator_green);
                break;
        }
        
        // Configura os botões
        ImageButton btnClose = overlayView.findViewById(R.id.btn_close);
        Button btnViewMap = overlayView.findViewById(R.id.btn_view_map);
        Button btnSave = overlayView.findViewById(R.id.btn_save);
        Button btnIgnore = overlayView.findViewById(R.id.btn_ignore);
        
        // Ação do botão fechar
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideOverlay();
            }
        });
        
        // Ação do botão ver no mapa
        btnViewMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Implementação para abrir o mapa
                // Será implementada em uma versão futura
                Toast.makeText(RideAccessibilityService.this, 
                        "Funcionalidade de mapa será implementada em breve", 
                        Toast.LENGTH_SHORT).show();
            }
        });
        
        // Ação do botão salvar
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Salva a corrida no histórico
                historyManager.saveRide(result, packageName);
                Toast.makeText(RideAccessibilityService.this, 
                        "Corrida salva no histórico", 
                        Toast.LENGTH_SHORT).show();
                hideOverlay();
            }
        });
        
        // Ação do botão ignorar
        btnIgnore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideOverlay();
            }
        });
        
        // Adiciona a view à janela
        windowManager.addView(overlayView, params);
        isOverlayShowing = true;
    }
    
    /**
     * Esconde a sobreposição
     */
    private void hideOverlay() {
        if (overlayView != null && isOverlayShowing) {
            windowManager.removeView(overlayView);
            overlayView = null;
            isOverlayShowing = false;
        }
    }
    
    /**
     * Classe interna para armazenar informações da corrida
     */
    private static class RideInfo {
        private double rideValue;
        private double distanceKm;
        private double estimatedTimeMinutes;
        private String packageName;
        
        public RideInfo(double rideValue, double distanceKm, double estimatedTimeMinutes, String packageName) {
            this.rideValue = rideValue;
            this.distanceKm = distanceKm;
            this.estimatedTimeMinutes = estimatedTimeMinutes;
            this.packageName = packageName;
        }
        
        public double getRideValue() {
            return rideValue;
        }
        
        public double getDistanceKm() {
            return distanceKm;
        }
        
        public double getEstimatedTimeMinutes() {
            return estimatedTimeMinutes;
        }
        
        public String getPackageName() {
            return packageName;
        }
        
        public boolean isValid() {
            return rideValue > 0 && distanceKm > 0 && estimatedTimeMinutes > 0;
        }
    }
}
