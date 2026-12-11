package com.edupulse.domain.pelaporan;

/**
 * Interface Reportable sebagai kontrak pencetakan dan ekspor laporan akademik (.txt / .csv).
 * PIC Modul: Muhammad Dzaki (103052430017)
 */
public interface Reportable {

    void cetakLaporan();

    boolean exportData(String format);
}
