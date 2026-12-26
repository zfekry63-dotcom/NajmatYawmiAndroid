# نجمة يومي – مشروع Android قابل للتطوير

هذا مشروع Android Studio مبدئي يضم نسخة HTML الحالية داخل تطبيق Android باستخدام WebView.

## فتح المشروع
1. ثبّت Android Studio على الكمبيوتر.
2. فك ضغط ملف `NajmatYawmiAndroid.zip`.
3. من Android Studio اختر **Open** ثم مجلد `NajmatYawmiAndroid`.
4. انتظر Gradle Sync، ثم شغّل التطبيق على هاتف Android أو محاكي.
5. لإنشاء APK اختر **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## مكان تعديل التطبيق
- واجهة التطبيق ووظائفه الحالية: `app/src/main/assets/index.html`
- غلاف Android: `app/src/main/java/com/najmatyawmi/app/MainActivity.kt`
- إعدادات البناء وإصدار التطبيق: `app/build.gradle.kts`

## طريقة تحديث نسخة التطبيق لاحقًا
نعدّل `index.html` أو ملفات Android حسب الميزة المطلوبة، ثم نرفع `versionCode` و`versionName` عند إصدار تحديث جديد، ونبني APK جديدًا بنفس `applicationId` ومفتاح التوقيع للحفاظ على إمكانية التحديث فوق النسخة المثبتة.

## ملاحظات مهمة
- هذه حزمة مشروع قابلة للفتح والتعديل في Android Studio، وليست APK جاهزًا.
- لم يتم بناء APK أو اختباره على جهاز Android في بيئة الإنشاء الحالية.
- الإشعارات المجدولة أثناء إغلاق التطبيق، والمزامنة بين أكثر من هاتف، وتسجيل/استنساخ الصوت تحتاج تطوير Android وخدمات إضافية؛ وجود WebView وحده لا يحققها تلقائيًا.
- قبل النشر، ينبغي اختبار حفظ البيانات والتذكيرات على أجهزة Android فعلية، وإضافة أي أذونات لازمة بموافقة المستخدم.

## Build with Gradle 8.7

Run `./gradlew assembleDebug` on Linux/macOS or `gradlew.bat assembleDebug` on Windows.
The checked-in wrapper bootstrap JAR downloads the Gradle 8.7 distribution on first run.
GitHub Actions is configured in `.github/workflows/android.yml` and uploads the debug APK as an artifact.
