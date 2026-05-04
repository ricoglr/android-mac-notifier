#!/bin/bash

# Node.js sunucusunu başlat
cd "/Users/ricog/Desktop/my_own_app"

# Terminale bilgi bas
echo "📱 Bildirim Merkezi Sunucusu Başlatılıyor..."

# Eger npm paketi onceden yuklu degilse (hata ihtimaline karsi) npm kurmaya calismaz kendi icinden okur.
# Sunucuyu arkaplanda başlatır ama pencere kapanmasın diye nohup falan atmiyorum, eger app gibi olsun deniyorsa bir terminal penceresi cikmasi dogal.
node server.js
