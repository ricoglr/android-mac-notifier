# 📱 Notifier Hub

Notifier Hub, Android telefonunuza gelen önemli bildirimleri (Çağrı, SMS) doğrudan yerel ağınız (LAN) üzerinden bilgisayarınıza ileten ve şık bir web arayüzünde gösteren kişisel bir bildirim merkezi sistemidir.

Proje harici sunuculara veya bulut hizmetlerine veri **göndermez**. Tüm iletişim, uçtan uca cihazlarınız arasında `localhost` ortamında kalır.

## ✨ Özellikler
- **Native Android Listener:** SMS ve Telefon çağrılarını Android sistem düzeyinde arkaplanda güvenle yakalar. Kalıcı servis bildirimleri ve gruplanmış tekrarlanan bildirimler otomatik olarak "spam filtresine" takılır.
- **Cyber / Glassmorphism UI:** Macbook cihazlar için widget konseptinde tasarlanmış web arayüzü. Koyu tema ve animasyonlar. 
- **Masaüstü Bildirimleri:** Mac'inizdeki Browser Notifications API ile arka planda bile sağ alt köşeden native bildirim düşer.
- **Hızlı Başlatma ve Kapatma:** Masaüstündeki `.command` dosyası ile terminal kodlarına bulaşmadan tek çift-tıkla sistemi ve web sitesini tam otomatik başlatabilir, web arayüzündeki "Kapat" butonuyla da tek tıkla sistemi uyutabilirsiniz.

---

## 🏗️ Sistem Mimarisi

Aşağıdaki şema, bildirimin telefona ulaştıktan sonra Macbook'a nasıl aktarıldığını göstermektedir:

```mermaid
sequenceDiagram
    participant Phone as 📱 Android (Notifier App)
    participant Node as 💻 Node.js Sunucu (Macbook)
    participant Web as 🌍 Web Arayüzü & Masaüstü
    
    Note over Phone: Bildirim (SMS/Çağrı) Gelir
    Phone->>Phone: Gereksiz sistem bildirimleri filtrelenir
    Phone->>Node: POST http://[LOCA-IP]:[PORT]/api/notify
    Note over Phone,Node: Payload: { token, type, sender, message }
    
    Node->>Node: Token / Şifre Doğrulaması
    Node-->>Phone: 200 OK (İtildi)
    
    Node->>Web: Socket.io -> emit('new_notification')
    Web->>Web: Arayüz (Dom) Güncellemesi
    Web->>Web: MacOS Masaüstü Bildirimi Tetiklenir
```

---

## 🚀 Kurulum & Çalıştırma

### 1. Node.js (Backend) Ayarları
Projenin kök dizininde bir `.env` dosyası oluşturun ve gizli bilgilerinizi tanımlayın (Örnek `env.example` şeklinde verilmiştir, GitHub'a kendi şifrenizi pushlamayn):
```env
PORT=3000
SECRET_TOKEN=kendi-gizli-sifreni-buraya-yaz
```
Ardından paketleri indirip sunucuyu başlatın;
```bash
npm install
node server.js
```

### 2. Android (Frontend) Ayarları
Android uygulaması (`android_app_source/`) standart bir Gradle projesidir. 
- Bildirim göndereceği IP'yi `NotificationListener.kt` dosyasındaki HTTP Request URL'ine kendi bilgisayarınızın yerel IP adresiyle değiştirmeniz gerekir (Örn: `192.168.1.101`).
- `NotificationListener.kt` içerisindeki JSON payload'ına `.env`'de ürettiğiniz şifreyi (token) yazmalısınız.

### 3. Kullanım ve Sistemi Yönetme
Tüm kurulumlar bittikten sonra tek yapmanız gereken:
1. Mac masaüstünüzdeki (veya proje klasörünüzdeki) **`Bildirim_Merkezi.command`** dosyasına çift tıklayın.
2. Terminal ekranı şık bir şekilde açılıp işlemleri başlatır ve **web sitesi otomatik olarak** önünüze gelir. 
3. İlk girişte "Masaüstü Bildirim İzni"ni onaylayın ve arkanıza yaslanın.
4. **Kapatmak için:** Web sitesindeki kırmızı **Kapat (Güç)** butonuna tıklamanız yeterlidir. Mac sunucusu arkada kendiliğinden güvenle kapanıp kaynakları boşaltır.

---

## 🛡️ Güvenlik ve Gizlilik
Bu repo'da bulunan `.gitignore` dosyası, sizin şifrelerinizi barındıran `.env` dosyasını, gereksiz Node modüllerini ve Android derleme (`build/`) artıklarını gizleyerek GitHub reposunun temiz ve güvenli tutulmasını sağlar. Android proje kodunu (IP veya şifreniz kod içine gömülüyse) public yaparken IP adresinizi `192.168.x.x` olarak sansürlemeyi unutmayın!