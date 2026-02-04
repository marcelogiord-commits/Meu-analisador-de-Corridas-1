package com.rideanalyzer.storage;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.rideanalyzer.calculation.RideAnalysisResult;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Gerenciador de histórico de corridas
 */
public class RideHistoryManager {

    // Constantes para o banco de dados
    private static final String DATABASE_NAME = "ride_history.db";
    private static final int DATABASE_VERSION = 1;
    
    // Constantes para a tabela de corridas
    private static final String TABLE_RIDES = "rides";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_PLATFORM = "platform";
    private static final String COLUMN_RIDE_VALUE = "ride_value";
    private static final String COLUMN_DISTANCE_KM = "distance_km";
    private static final String COLUMN_TIME_MINUTES = "time_minutes";
    private static final String COLUMN_VALUE_PER_KM = "value_per_km";
    private static final String COLUMN_VALUE_PER_HOUR = "value_per_hour";
    private static final String COLUMN_PROFIT = "profit";
    private static final String COLUMN_CLASSIFICATION = "classification";
    
    // Referência para o helper do banco de dados
    private DatabaseHelper dbHelper;
    
    /**
     * Construtor
     */
    public RideHistoryManager(Context context) {
        dbHelper = new DatabaseHelper(context);
    }
    
    /**
     * Salva uma corrida no histórico
     */
    public long saveRide(RideAnalysisResult result, String packageName) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, getCurrentDateTimeString());
        values.put(COLUMN_PLATFORM, getPlatformName(packageName));
        values.put(COLUMN_RIDE_VALUE, result.getRideValue());
        values.put(COLUMN_DISTANCE_KM, result.getDistanceKm());
        values.put(COLUMN_TIME_MINUTES, result.getEstimatedTimeMinutes());
        values.put(COLUMN_VALUE_PER_KM, result.getValuePerKm());
        values.put(COLUMN_VALUE_PER_HOUR, result.getValuePerHour());
        values.put(COLUMN_PROFIT, result.getEstimatedProfit());
        values.put(COLUMN_CLASSIFICATION, result.getClassification());
        
        long id = db.insert(TABLE_RIDES, null, values);
        db.close();
        
        return id;
    }
    
    /**
     * Obtém todas as corridas do histórico
     */
    public List<RideHistoryItem> getAllRides() {
        List<RideHistoryItem> rides = new ArrayList<>();
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_RIDES,
                null,
                null,
                null,
                null,
                null,
                COLUMN_DATE + " DESC"
        );
        
        if (cursor.moveToFirst()) {
            do {
                RideHistoryItem item = new RideHistoryItem(
                        cursor.getLong(cursor.getColumnIndex(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_PLATFORM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_RIDE_VALUE)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_DISTANCE_KM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_TIME_MINUTES)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_VALUE_PER_KM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_VALUE_PER_HOUR)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_PROFIT)),
                        cursor.getInt(cursor.getColumnIndex(COLUMN_CLASSIFICATION))
                );
                rides.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        
        return rides;
    }
    
    /**
     * Obtém corridas filtradas por plataforma
     */
    public List<RideHistoryItem> getRidesByPlatform(String platform) {
        List<RideHistoryItem> rides = new ArrayList<>();
        
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_RIDES,
                null,
                COLUMN_PLATFORM + " = ?",
                new String[] { platform },
                null,
                null,
                COLUMN_DATE + " DESC"
        );
        
        if (cursor.moveToFirst()) {
            do {
                RideHistoryItem item = new RideHistoryItem(
                        cursor.getLong(cursor.getColumnIndex(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_DATE)),
                        cursor.getString(cursor.getColumnIndex(COLUMN_PLATFORM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_RIDE_VALUE)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_DISTANCE_KM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_TIME_MINUTES)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_VALUE_PER_KM)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_VALUE_PER_HOUR)),
                        cursor.getDouble(cursor.getColumnIndex(COLUMN_PROFIT)),
                        cursor.getInt(cursor.getColumnIndex(COLUMN_CLASSIFICATION))
                );
                rides.add(item);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        
        return rides;
    }
    
    /**
     * Exclui uma corrida do histórico
     */
    public boolean deleteRide(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsAffected = db.delete(
                TABLE_RIDES,
                COLUMN_ID + " = ?",
                new String[] { String.valueOf(id) }
        );
        db.close();
        
        return rowsAffected > 0;
    }
    
    /**
     * Limpa todo o histórico de corridas
     */
    public void clearHistory() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(TABLE_RIDES, null, null);
        db.close();
    }
    
    /**
     * Obtém o nome da plataforma a partir do nome do pacote
     */
    private String getPlatformName(String packageName) {
        if (packageName.equals("com.ubercab")) {
            return "Uber";
        } else if (packageName.equals("com.taxis99")) {
            return "99";
        } else {
            return "Desconhecido";
        }
    }
    
    /**
     * Obtém a data e hora atual formatada
     */
    private String getCurrentDateTimeString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }
    
    /**
     * Helper para o banco de dados SQLite
     */
    private static class DatabaseHelper extends SQLiteOpenHelper {
        
        public DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }
        
        @Override
        public void onCreate(SQLiteDatabase db) {
            String createTableQuery = "CREATE TABLE " + TABLE_RIDES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_PLATFORM + " TEXT, " +
                    COLUMN_RIDE_VALUE + " REAL, " +
                    COLUMN_DISTANCE_KM + " REAL, " +
                    COLUMN_TIME_MINUTES + " REAL, " +
                    COLUMN_VALUE_PER_KM + " REAL, " +
                    COLUMN_VALUE_PER_HOUR + " REAL, " +
                    COLUMN_PROFIT + " REAL, " +
                    COLUMN_CLASSIFICATION + " INTEGER" +
                    ")";
            
            db.execSQL(createTableQuery);
        }
        
        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // Em caso de atualização do banco de dados, podemos adicionar lógica aqui
            // Por enquanto, apenas recria a tabela
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_RIDES);
            onCreate(db);
        }
    }
    
    /**
     * Classe para representar um item do histórico de corridas
     */
    public static class RideHistoryItem {
        private long id;
        private String date;
        private String platform;
        private double rideValue;
        private double distanceKm;
        private double timeMinutes;
        private double valuePerKm;
        private double valuePerHour;
        private double profit;
        private int classification;
        
        public RideHistoryItem(long id, String date, String platform, double rideValue,
                              double distanceKm, double timeMinutes, double valuePerKm,
                              double valuePerHour, double profit, int classification) {
            this.id = id;
            this.date = date;
            this.platform = platform;
            this.rideValue = rideValue;
            this.distanceKm = distanceKm;
            this.timeMinutes = timeMinutes;
            this.valuePerKm = valuePerKm;
            this.valuePerHour = valuePerHour;
            this.profit = profit;
            this.classification = classification;
        }
        
        // Getters
        
        public long getId() {
            return id;
        }
        
        public String getDate() {
            return date;
        }
        
        public String getPlatform() {
            return platform;
        }
        
        public double getRideValue() {
            return rideValue;
        }
        
        public double getDistanceKm() {
            return distanceKm;
        }
        
        public double getTimeMinutes() {
            return timeMinutes;
        }
        
        public double getValuePerKm() {
            return valuePerKm;
        }
        
        public double getValuePerHour() {
            return valuePerHour;
        }
        
        public double getProfit() {
            return profit;
        }
        
        public int getClassification() {
            return classification;
        }
    }
}
