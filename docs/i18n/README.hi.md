# LoreTurn — ऑफ़लाइन RPG इनिशिएटिव रेल, CR बैलेंसर और NPC वॉइस कोडेक्स (Hindi)

**LoreTurn** (`com.northfield.loreturn`) एक तेज़, विज्ञापन-मुक्त और ऑफ़लाइन-प्रथम Dungeon Master स्क्रीन और कैंपेन कोडेक्स है जिसे Northfield Software LTD द्वारा Kotlin, Jetpack Compose और Material 3 का उपयोग करके बनाया गया है।

## मुख्य विशेषताएँ
- **इनिशिएटिव टर्न रेल (`CombatDeck`)**: 5e टाई-ब्रेकर नियमों के साथ, स्वाइप-टू-डैमेज/हील पिल्स, मृत्यु बचत और एकाग्रता DC प्रॉम्प्ट्स।
- **5e/SRD CR और XP एन्काउंटर बैलेंसर (`BalancerDeck`)**: लाइव कठिनाई गेज (`Trivial` → `Deadly`), पार्टी आकार स्केलिंग, और 1-टैप वेव डिप्लॉयमेंट।
- **NPC और लोकेशन वॉइस-नोट कोडेक्स (`CodexDeck`)**: फैक्शन सील, गुप्त DM नोट्स और स्थानीय `.m4a` वॉइस-नोट अटैचमेंट के साथ खोज योग्य कोडेक्स।
- **टेबलटॉप सुपरपावर्स**:
  - Jetpack Glance होम स्क्रीन विजेट (`LoreTurnTableWidget`)
  - क्विक सेटिंग्स टाइल और ऐप शॉर्टकट (`CombatRollerTileService`)
  - QR कोड के साथ शेयर करने योग्य प्लेयर टर्न बैनर PNG (`PlayerTurnBannerExporter`)
- **LoreTurn Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash वॉइस-नोट-टू-लोर स्क्राइब और डायनेमिक एन्काउंटर रीबैलेंसर
  - वैकल्पिक Google साइन-इन और क्लाउड सिंक

## निर्माण और सत्यापन
यह रिपॉजिटरी `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17, R8 फुल मोड और 16 KB पेज-साइज़ एलाइनमेंट का उपयोग करती है।
