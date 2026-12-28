# Gizlilik Politikası — LoreTurn (Turkish)

**Yürürlük Tarihi:** 28 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`Maani Singh`)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, UK  
**İletişim E-postası:** `support@northfieldsoftware.co.uk`  
**Destek Telefonu:** `+447821354276`  
**Kanonik URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. Çevrimdışı Öncelikli Mimari &amp; Zorunlu Olmayan Hesaplar
LoreTurn, zorunlu oturum açma olmaksızın ve üçüncü taraf reklam SDK'ları içermeden %100 çevrimdışı çalışır. Kampanyalar, savaş inisiyatif durumu, karşılaşma kadroları, NPC notları ve kaydedilmiş sesli not klipleri cihazınızda yerel olarak saklanır (`filesDir/voice_notes/`).

## 2. Kullanılan İzinler
- **`android.permission.RECORD_AUDIO` (İsteğe Bağlı, İstek Üzerine):** Yerel bir sesli not eklemek için bir NPC veya Konum Kodeks kartındaki Sesli Not kayıt düğmesine dokunduğunuzda istenir.
- **`android.permission.INTERNET` &amp; `ACCESS_NETWORK_STATE`:** Yalnızca isteğe bağlı Pro özellikleri için kullanılır.

## 3. İsteğe Bağlı Pro Bulut Eşitlemesi &amp; Firebase AI Logic
Google Credential Manager ile oturum açmayı seçerseniz, hesabınız Cloud Firestore (`lore-turn`) içinde senkronize edilir. Pro AI Yazıcıyı çalıştırdığınızda yalnızca seçilen metin/istem Firebase AI Logic'e gönderilir.

## 4. Veri Dışa Aktarımları &amp; Silme
Kampanya verilerini Markdown, CSV veya PDF aracılığıyla istediğiniz zaman dışa aktarabilir ve tüm yerel verileri temizlemek için uygulamayı kaldırabilirsiniz. Bulut eşitleme kayıtlarının silinmesini istemek için `support@northfieldsoftware.co.uk` adresine e-posta gönderin.
