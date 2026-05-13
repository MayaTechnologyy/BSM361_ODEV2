package parmakizi;

import com.machinezoo.sourceafis.*;
import java.nio.file.*;
import java.io.File;

public class FingerprintMatch {
    public static void main(String[] args) {
        try {
            // --- 1. AŞAMA: DOĞRULAMA (Verification - 1:1) ---
            System.out.println("=== AŞAMA 1: DOĞRULAMA (1:1) ===");
            byte[] img1 = Files.readAllBytes(Paths.get("parmak1.1.bmp"));
            byte[] img2 = Files.readAllBytes(Paths.get("parmak1.2.bmp"));

            FingerprintTemplate t1 = new FingerprintTemplate(new FingerprintImage(img1));
            FingerprintTemplate t2 = new FingerprintTemplate(new FingerprintImage(img2));
            
            double vScore = new FingerprintMatcher(t1).match(t2);
            System.out.println("İki resim arasındaki skor: " + vScore);
            System.out.println("Sonuç: " + (vScore >= 40 ? "AYNI KİŞİ" : "FARKLI KİŞİLER"));
            System.out.println("------------------------------------\n");

            // --- 2. AŞAMA: TANIMLAMA (Identification - 1:N) ---
            System.out.println("=== AŞAMA 2: TANIMLAMA (1:N) ===");
            System.out.println("Veritabanı taranıyor...");
            
            FingerprintMatcher matcher = new FingerprintMatcher(t1);
            File dbFolder = new File("veritabanı");
            File[] files = dbFolder.listFiles();

            double bestScore = 0;
            String owner = "Bilinmiyor";

            if (files != null) {
                for (File f : files) {
                    if (f.isFile() && f.getName().endsWith(".bmp")) {
                        byte[] candidateImg = Files.readAllBytes(f.toPath());
                        FingerprintTemplate candidateT = new FingerprintTemplate(new FingerprintImage(candidateImg));
                        
                        double score = matcher.match(candidateT);
                        System.out.println(f.getName() + " inceleniyor... Skor: " + score);

                        if (score > bestScore) {
                            bestScore = score;
                            owner = f.getName();
                        }
                    }
                }
            }

            System.out.println("\n=== FİNAL SONUCU ===");
            if (bestScore >= 40) {
                System.out.println("Bu parmak izi veritabanımızdaki şu kişiye aittir: " + owner.toUpperCase().replace(".BMP", ""));
            } else {
                System.out.println("Eşleşme bulunamadı. Bu kişi sistemde kayıtlı değil.");
            }

        } catch (Exception e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }
}