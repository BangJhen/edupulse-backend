package com.edupulse.domain.evaluasi;

import java.util.List;

/**
 * Interface Evaluatable sebagai kontrak evaluasi kelulusan dan deteksi dini risiko akademik.
 * PIC Modul: Ruth Irene Caristha Sihombing (103052400045)
 */
public interface Evaluatable {

    boolean evaluasiKelulusan();

    String hitungTingkatRisiko();

    List<String> getPeringatanDini();
}
