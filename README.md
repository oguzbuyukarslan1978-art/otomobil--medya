# Otomobil Medya — Android Auto (Kotlin + Media3) Projesi

Bu proje, Android Auto ekranında **Google Haritalar ile bölünmüş ekranda (yan yana)** çalışabilen, **Müzik** ve **İnternet Radyosu** kategorilerine sahip temel bir Android Auto medya uygulaması iskeletidir.

> **Önemli Platform Notu:** Google'ın Android Auto geliştirici politikaları gereği üçüncü parti medya uygulamaları yalnızca **ses** (müzik, radyo, podcast) oynatabilir; sürüş sırasında video oynatma desteklenmez.

## Android Studio'da Kurulum
1. **Android Studio**'yu açın ve **Open** seçeneğiyle bu klasörü (`android-auto-medya-projesi`) seçin.
2. Gradle senkronizasyonunun tamamlanmasını bekleyin.
3. `AutoMediaService.kt` dosyasındaki örnek yayın/ses URL'lerini kendi MP3 veya radyo akış (HLS/MP3/AAC) bağlantılarınızla güncelleyin.
4. Telefonunuzu USB veya kablosuz olarak bağlayıp uygulamayı çalıştırın.

## Android Auto'da Test Etme
- **Masaüstü Test (DHU):** Android Studio SDK Manager üzerinden *Android Auto Desktop Head Unit emulator* aracını indirip `desktop-head-unit` komutuyla bilgisayarınızda test edebilirsiniz.
- **Gerçek Araçta Test:** Telefonunuzda *Ayarlar > Bağlı cihazlar > Android Auto* bölümünün en altına inip Sürüm numarasına 10 kez dokunarak **Geliştirici Modu**'nu açın. Sağ üst menüden *Geliştirici ayarları > Bilinmeyen kaynaklar* seçeneğini işaretleyin.

## Program Kurmadan GitHub Üzerinden APK Alma
1. GitHub'da yeni (ücretsiz) bir depo oluşturun ve bu klasördeki tüm dosyaları (`.github` klasörü dahil) depoya yükleyin.
2. Deponuzda **Actions** sekmesine girin; **Android APK Derle** iş akışı otomatik başlayacaktır (başlamazsa **Run workflow** düğmesine basın).
3. İşlem tamamlandığında sayfanın altındaki **Artifacts** bölümünden `otomobil-medya-debug-apk` dosyasını indirip içindeki `app-debug.apk` dosyasını telefonunuza kurabilirsiniz.
