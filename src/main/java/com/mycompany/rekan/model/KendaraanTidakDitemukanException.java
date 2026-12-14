package com.mycompany.rekan.model;

/**
 * Custom checked exception yang dilempar ketika pencarian kendaraan tidak menemukan hasil.
 */
public class KendaraanTidakDitemukanException extends Exception {
    public KendaraanTidakDitemukanException(String message) {
        super(message);
    }
}