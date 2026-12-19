# Darkstone Calc

<p align="center">
  <img src="assets/logo.png" width="120" alt="Darkstone Calc logosu" />
</p>

Hesap yapmak, birim çevirmek ve günlük hesapları (KDV, indirim, taksit, yaş…)
tek bir uygulamada halletmek için hızlı ve güvenli bir hesap makinesi.
Tamamen çevrimdışı çalışır, hiçbir izin istemez ve verilerinizi cihazınızdan
dışarı göndermez.

| | |
|---|---|
| Uygulama adı | Darkstone Calc |
| Paket adı | `com.darkstone.calculator` |
| Sürüm | 1.0.0 |
| Gereksinim | Android 7.0 (API 24) ve üzeri |
| İzinler | Yok |
| İnternet | Gerekmez |

## Kurulum

1. Sürümler (Releases) sayfasından `app-release.apk` dosyasını indirin.
2. Dosyayı açın. Android "bilinmeyen kaynak" uyarısı verirse
   **Ayarlar → Uygulamalar → Özel erişim → Bilinmeyen uygulamaları yükle**
   yolundan tarayıcınıza/dosya yöneticinize izin verin.
3. **Kur** düğmesine dokunun; simge ana ekranda belirir.

## Neler yapabilir?

- **Dört işlem, parantez ve işlem önceliği** - `(2+3)×4` gibi ifadeleri doğru sırayla hesaplar.
- **Canlı sonuç** - siz yazarken sonuç anında görünür.
- **Bilimsel işlemler** - `sin`, `cos`, `tan`, karekök, `ln`, `log`, `π`, `e`; Derece/Radyan geçişi.
- **Geçmiş** - son 50 hesap saklanır; bir kayda dokunarak geri yükleyebilir, sonucunu kopyalayabilir veya silebilirsiniz.
- **Araçlar** - Yüzde, KDV, İndirim & Bahşiş, Birim Dönüştürücü, Ortalama, Birim Fiyat, Tarih / Yaş, Sayı Tabanları, Kredi / Taksit, Oran / Kural-ı Üç.
- **Kişiselleştirme** - Aurora, OLED ve Dinamik tema; tuş şekli ve yerleşim sıkılığı.
- **Kopyala / yapıştır** - sonuca dokunarak kopyalayabilir, uzun basarak metin seçebilirsiniz.

## Ekran görüntüleri

| Ana ekran | Bilimsel | Geçmiş |
|---|---|---|
| ![Ana ekran](screenshots/01-home.png) | ![Bilimsel](screenshots/02-scientific.png) | ![Geçmiş](screenshots/03-history.png) |

| Yatay | Ayarlar | Hakkında |
|---|---|---|
| ![Yatay](screenshots/04-landscape.png) | ![Ayarlar](screenshots/05-settings.png) | ![Hakkında](screenshots/06-about.png) |

| Araçlar | Birim Dönüştürücü | OLED tema |
|---|---|---|
| ![Araçlar](screenshots/07-tools.png) | ![Birim Dönüştürücü](screenshots/08-converter.png) | ![OLED](screenshots/09-oled.png) |

| OLED yeşil vurgu | Takvim |
|---|---|
| ![OLED yeşil](screenshots/10-oled-green.png) | ![Takvim](screenshots/11-calendar.png) |

## SSS

### İnternet bağlantısı gerekiyor mu?
Hayır. Uygulama tamamen çevrimdışıdır ve internet izni istemez.

### Hangi izinleri istiyor?
Hiçbirini. Kamera, konum, depolama, ağ - hiçbiri istenmez. Mağazadaki izin
önizlemesi de boş görünür.

### Verilerim nereye kaydediliyor?
Yalnızca cihazınızda: tercihler ve son 50 hesap, uygulamanın kendi yerel
deposunda tutulur. Hiçbir veri dışarı gönderilmez.

### Yüzde tuşu nasıl çalışır?
`%` bir sayıyı 100'e böler: `50%` = `0,5`. Örneğin `200×50%` = `100`.

### KDV nasıl hesaplanır?
**Araçlar → KDV** ekranına tutarı ve oranı girin. Hem "KDV hariç" hem de
"KDV dahil" yorumu için net tutar, KDV ve toplam gösterilir.

### Birim dönüştürücüde hangi birimler var?
Uzunluk, alan, hacim, ağırlık, sıcaklık, hız, zaman, enerji ve veri.

### Virgüllü sayı girebilir miyim?
Evet: `12,5` Türkçe ondalık virgülüyle de girilebilir.

### İndirdiğim APK dosyası gerçekten size mi ait?
Sürümle birlikte yayınlanan `SHA256SUMS.txt` dosyasıyla doğrulayabilirsiniz:
- Linux/macOS: `sha256sum -c SHA256SUMS.txt`
- Windows PowerShell: `Get-FileHash app-release.apk -Algorithm SHA256`
Ayrıca uygulamada **Ayarlar → Hakkında** ekranındaki imza sertifikası
parmak iziyle karşılaştırabilirsiniz.

### Sonucu kopyalayamıyorum?
Büyük sonuca dokunun (kopyalar) veya uzun basıp metni seçin. Çok uzun sayılar
için sonucun solundaki büyütme simgesine dokunup tamamını kopyalayabilirsiniz.

## Sorun bildirme

Hata veya öneri için GitHub deposunda bir "issue" açabilirsiniz:
ekran görüntüsü, cihaz modeli ve Android sürümünü eklemeniz çözümü hızlandırır.

© 2026 Darkstone
