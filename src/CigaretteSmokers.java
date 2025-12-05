import java.util.concurrent.Semaphore;
import java.util.Random;

public class CigaretteSmokers {

    // --- SEMAFORLAR (Trafik Işıkları) ---
    
    // Her bir tiryakiyi uyandırmak için özel semaforlar
    // Başlangıç değerleri 0 (Kırmızı Işık)
    static Semaphore semTutyuncu = new Semaphore(0); // Kağıt + Kibrit masada olunca yanar
    static Semaphore semKagitci = new Semaphore(0);  // Tütün + Kibrit masada olunca yanar
    static Semaphore semKibritci = new Semaphore(0); // Tütün + Kağıt masada olunca yanar

    // Ajanın masanın boşalmasını beklemesi için semafor
    // Başlangıç değeri 1 (Yeşil), çünkü masa başta boş, ajan hemen koyabilir.
    static Semaphore semAjan = new Semaphore(1);

    public static void main(String[] args) {
        System.out.println("--- SİGARA İÇENLER PROBLEMİ (JAVA) BAŞLADI ---");

        // Ajan Thread'ini başlat
        Agent ajan = new Agent();
        ajan.start();

        // Tiryaki Thread'lerini başlat
        // Parametreler: (Tiryaki Adı, Sahip Olduğu Malzeme, Beklediği Semafor)
        new Smoker("Tütüncü", "Tütün", semTutyuncu).start();
        new Smoker("Kağıtçı", "Kağıt", semKagitci).start();
        new Smoker("Kibritçi", "Kibrit", semKibritci).start();
    }

    // --- AJAN SINIFI (Sistemi Besleyen) ---
    static class Agent extends Thread {
        @Override
        public void run() {
            Random rand = new Random();
            while (true) {
                try {
                    // 1. Ajan masanın boşalmasını bekler
                    semAjan.acquire(); 
                    
                    System.out.println("\n🕵️ AJAN: Masa boş, malzeme seçiyor...");
                    Thread.sleep(1000); // Biraz bekleme (Simülasyon)

                    int secim = rand.nextInt(3);

                    // 2. Rastgele iki malzeme koyar (İlgili kişiyi uyandırır)
                    switch (secim) {
                        case 0:
                            System.out.println("🕵️ AJAN: Masaya [Kağıt + Kibrit] koydu. -> Tütüncü bekleniyor.");
                            semTutyuncu.release(); // Tütüncünün ışığını yeşil yap
                            break;
                        case 1:
                            System.out.println("🕵️ AJAN: Masaya [Tütün + Kibrit] koydu. -> Kağıtçı bekleniyor.");
                            semKagitci.release(); // Kağıtçının ışığını yeşil yap
                            break;
                        case 2:
                            System.out.println("🕵️ AJAN: Masaya [Tütün + Kağıt] koydu. -> Kibritçi bekleniyor.");
                            semKibritci.release(); // Kibritçinin ışığını yeşil yap
                            break;
                    }

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // --- TİRYAKİ SINIFI (Tüketici) ---
    static class Smoker extends Thread {
        private String isim;
        private String sahipOldugu;
        private Semaphore bekledigiSemafor;

        public Smoker(String isim, String sahipOldugu, Semaphore bekledigiSemafor) {
            this.isim = isim;
            this.sahipOldugu = sahipOldugu;
            this.bekledigiSemafor = bekledigiSemafor;
        }

        @Override
        public void run() {
            while (true) {
                try {
                    // 1. Kendi malzemelerinin masaya gelmesini bekle (Kırmızı ışıkta dur)
                    bekledigiSemafor.acquire();
                    
                    // 2. Kritik Bölge: Malzemeleri al ve iç
                    System.out.println("✅ " + isim.toUpperCase() + " (" + sahipOldugu + " var): Masadakileri aldı.");
                    System.out.println("🚬 " + isim.toUpperCase() + ": Sigarasını içiyor...");
                    
                    Thread.sleep(2000); // İçme süresi

                    System.out.println("💨 " + isim.toUpperCase() + ": Bitirdi. Masa boş.");

                    // 3. Ajan'a haber ver (Masa boşaldı)
                    semAjan.release();

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}