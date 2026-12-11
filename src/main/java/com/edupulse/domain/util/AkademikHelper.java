package com.edupulse.domain.util;

import java.util.List;
import java.util.Locale;

/**
 * Static utility class untuk konstanta dan kalkulasi akademik standar Telkom University.
 * PIC Modul: Muhammad Dzaki (103052430017)
 */
public final class AkademikHelper {

    public static final double BATAS_MIN_PRESENSI = 75.0;
    public static final double BATAS_IPK_KRITIS = 2.00;
    public static final double SKALA_A = 4.00;
    public static final double SKALA_AB = 3.50;
    public static final double SKALA_B = 3.00;
    public static final double SKALA_BC = 2.50;
    public static final double SKALA_C = 2.00;
    public static final double SKALA_D = 1.00;
    public static final double SKALA_E = 0.00;

    private AkademikHelper() {
        // Utility class tidak diinstansiasi
    }

    public static double hitungRataRata(List<Double> nilaiList) {
        if (nilaiList == null || nilaiList.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Double nilai : nilaiList) {
            if (nilai != null) {
                total += nilai;
            }
        }
        return total / nilaiList.size();
    }

    public static String konversiNilaiKeHuruf(double nilaiAngka) {
        if (nilaiAngka >= 80.0) return "A";
        if (nilaiAngka >= 70.0) return "AB";
        if (nilaiAngka >= 65.0) return "B";
        if (nilaiAngka >= 60.0) return "BC";
        if (nilaiAngka >= 50.0) return "C";
        if (nilaiAngka >= 40.0) return "D";
        return "E";
    }

    public static double konversiHurufKeBobot(String huruf) {
        if (huruf == null) {
            return SKALA_E;
        }
        return switch (huruf.trim().toUpperCase(Locale.ROOT)) {
            case "A" -> SKALA_A;
            case "AB" -> SKALA_AB;
            case "B" -> SKALA_B;
            case "BC" -> SKALA_BC;
            case "C" -> SKALA_C;
            case "D" -> SKALA_D;
            default -> SKALA_E;
        };
    }

    public static String formatDuaDesimal(double nilai) {
        return String.format(Locale.US, "%.2f", nilai);
    }

    public static double bulatkanDuaDesimal(double nilai) {
        return Math.round(nilai * 100.0) / 100.0;
    }
}
