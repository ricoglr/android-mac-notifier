const express = require('express');
const http = require('http');
const { Server } = require('socket.io');
const path = require('path');
require('dotenv').config(); // .env dosyasını sisteme dahil eder

const app = express();
const server = http.createServer(app);
const io = new Server(server);

// Gelen JSON verilerini okuyabilmek için
app.use(express.json());

// Frontend (HTML/CSS) dosyalarını sunmak için
app.use(express.static(path.join(__dirname, 'public')));

// GÜVENLİK: Şifreyi artık kodun içinden değil, gizli .env dosyasından çekiyoruz
const SECRET_TOKEN = process.env.SECRET_TOKEN || 'varsayilan-sifre'; 

// Telefından gelen istekleri karşılayacağımız adres (Webhook API)
app.post('/api/notify', (req, res) => {
    const { token, type, sender, message } = req.body;
    
    // Şifre kontrolü
    if (token !== SECRET_TOKEN) {
        return res.status(401).json({ error: 'Yetkisiz erişim! Şifre yanlış.' });
    }

    // Gelen bildirimi düzenleme
    const notification = {
        type: type || 'Bildirim',
        sender: sender || 'Bilinmeyen Numara',
        message: message || '',
        date: new Date().toLocaleString('tr-TR')
    };

    // Web arayüzüne anında ilet
    io.emit('new_notification', notification);
    
    console.log('📱 Yeni bildirim alındı:', notification.sender);
    
    // Telefona her şeyin yolunda olduğunu söylüyoruz
    res.status(200).json({ success: true, message: 'Bildirim web arayüzüne iletildi.' });
});

// Arayüz üzerinden sunucuyu kapatmak için API (Power Butonu için)
app.post('/api/shutdown', (req, res) => {
    console.log('🛑 Sunucu web arayüzü üzerinden kapatılıyor...');
    res.status(200).json({ message: 'Sunucu kapatılıyor...' });
    
    // Uygulamadan temiz bir şekilde çık
    setTimeout(() => {
        process.exit(0);
    }, 1000);
});

// Sunucuyu başlat (Ağdaki diğer cihazlardan erişime açık olması için 0.0.0.0 dinliyoruz)
const PORT = process.env.PORT || 3000;
server.listen(PORT, '0.0.0.0', () => {
    console.log(`\n✅ Sunucu başarıyla başlatıldı!`);
    console.log(`🌍 Bilgisayarınızdan erişmek için: http://localhost:${PORT}`);
    console.log(`\nTelefonunuzdan erişmek için bilgisayarınızın yerel IP adresini kullanmalısınız. (Örn: http://192.168.x.x:${PORT}/api/notify)`);
});
