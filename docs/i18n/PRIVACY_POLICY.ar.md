# سياسة الخصوصية — LoreTurn (Arabic)

**تاريخ السريان:** 28 ديسمبر 2026  
**المطور:** Northfield Software LTD (`Maani Singh`)  
**العنوان المسجل:** 89 Queens Head Road, Birmingham, UK  
**بريد الاتصال:** `support@northfieldsoftware.co.uk`  
**هاتف الدعم:** `+447821354276`  
**الرابط الأساسي:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lore-turn`

## 1. هندسة تعمل بدون إنترنت أولاً وعدم وجود حسابات اجبارية
يعمل LoreTurn بدون إنترنت بنسبة 100% دون تسجيل دخول إلزامي وبدون أي أدوات ترويجية لأطراف ثالثة. يتم تخزين الحملات، حالة مبادرة القتال، قوائم المواجهات، ملاحظات الشخصيات، وملفات المذكرات الصوتية محلياً على جهازك داخل Room وتخزين التطبيق الخاص (`filesDir/voice_notes/`).

## 2. الأذونات المستخدمة
- **`android.permission.RECORD_AUDIO` (اختياري، عند الطلب):** يُطلب فقط عند النقر فوق زر تسجيل الملاحظة الصوتية لإرفاق مذكرة صوتية محلية.
- **`android.permission.INTERNET` و `ACCESS_NETWORK_STATE`:** تُستخدم فقط لميزات Pro الاختيارية: التحقق من الفوترة والمزامنة السحابية وخدمة Gemini 2.5 Flash.

## 3. مزامنة Pro السحابية الاختيارية و Firebase AI Logic
إذا اخترت تسجيل الدخول عبر Google Credential Manager، تتم مزامنة حسابك في Cloud Firestore (`lore-turn`). عند تشغيل Pro AI Scribe، يتم إرسال النص/الأمر المحدد فقط إلى Firebase AI Logic.

## 4. تصدير البيانات وحذفها
يمكنك تصدير بيانات الحملة في أي وقت عبر Markdown أو CSV أو PDF، وحذف المقاتلين الفرديين أو إزالة تثبيت التطبيق لمحو جميع البيانات المحلية. لطلب حذف سجلات المزامنة السحابية، أرسل بريداً إلكترونياً إلى `support@northfieldsoftware.co.uk`.
