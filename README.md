<div align="center">

<a href="https://payam-resan.com">
  <img src=".github/assets/logo.svg" width="64" height="64" alt="پیام رسان">
</a>

<h1>نمونه‌کدهای Kotlin وب‌سرویس پیام رسان</h1>

اتصال به وب‌سرویس <a href="https://payam-resan.com"><b>پنل پیامکی پیام رسان</b></a> با Kotlin<br>
یک فایل قابل اجرا به‌ازای هر متد سرویس، برای اندروید و برای سرور

[![API](https://img.shields.io/badge/API-V4-0a7cbd)](https://payam-resan.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.8%2B-7f52ff)](https://kotlinlang.org)
[![Dependency](https://img.shields.io/badge/dependency-one%20per%20set-2ea44f)](#چرا-دو-مجموعه-نمونه)
[![License](https://img.shields.io/badge/license-MIT-6e7781)](LICENSE)

<b>فارسی</b> · <a href="README.en.md">English</a>

</div>

<sub>دنبال زبان دیگری هستید؟ همین نمونه‌ها برای زبان‌های دیگر هم در
[github.com/Mojeshahr](https://github.com/Mojeshahr) هست.</sub>

---

## شروع سریع

**V4 نسخه پیشنهادی برای اتصال‌های جدید است.** نمونه‌های V3 برای سازگاری و مراجعه باقی مانده‌اند.

به Kotlin 1.8 یا جدیدتر و برای اجرای دسکتاپ یا سرور به JDK 11 یا جدیدتر نیاز دارید.
تنها وابستگی نمونه‌های اندروید OkHttp و تنها وابستگی نمونه‌های سرور Gson است.

```bash
git clone https://github.com/Mojeshahr/kotlin-sms-webservice.git
cd kotlin-sms-webservice

./lib/get-jars.sh

export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
export PAYAM_RESAN_SENDER='30004040'

./run.sh examples/v4-jvm/get-account-info.kt
```

با [get-account-info.kt](examples/v4-jvm/get-account-info.kt) شروع کنید؛ چیزی ارسال نمی‌کند
و اعتبار و خطوط مجاز کلید را نشان می‌دهد. اسکریپت [run.sh](run.sh) هر فایل را جداگانه
کامپایل و با اجراکننده Kotlin اجرا می‌کند. نمونه‌ها به این اسکریپت وابسته نیستند.

برای قالب‌ها، `PAYAM_RESAN_TEMPLATE_KEY` را به کلید قالب تأییدشده در `GetToken` تنظیم کنید.
برای تغییر مخاطبان، `PAYAM_RESAN_GROUP_ID` و برای گزارش یا نهایی‌سازی کمپین،
`PAYAM_RESAN_CAMPAIGN_ID` را از نتیجه متد مربوط بگیرید. تنظیمات در [.env.example](.env.example)
آمده‌اند. شماره‌ها و مقدارهای نمونه را پیش از اجرای عملیاتی تغییر بدهید؛ متدهای دفترچه تلفن
اطلاعات حساب را تغییر می‌دهند و ارسال و نهایی‌سازی می‌توانند اعتبار مصرف کنند.

---

## نمونه‌های V4 — نسخه پیشنهادی

۲۶ عملیات، هر کدام در یک فایل مستقل برای هر پلتفرم. نشانی پایه عملیاتی:

```text
https://www.payam-resan.com/uapi/v4
```

| متد و مسیر | HTTP | اندروید | سرور | کار |
|---|---|---|---|---|
| `/GetAccountInfo` | `POST` | [get-account-info.kt](examples/v4/get-account-info.kt) | [get-account-info.kt](examples/v4-jvm/get-account-info.kt) | اعتبار و خطوط مجاز کلید |
| `/Send` | `POST` | [send.kt](examples/v4/send.kt) | [send.kt](examples/v4-jvm/send.kt) | ارسال یک متن به گیرندگان |
| `/SendBulk` | `POST` | [send-bulk.kt](examples/v4/send-bulk.kt) | [send-bulk.kt](examples/v4-jvm/send-bulk.kt) | ارسال یک متن به چند گیرنده |
| `/SendMultiple` | `POST` | [send-multiple.kt](examples/v4/send-multiple.kt) | [send-multiple.kt](examples/v4-jvm/send-multiple.kt) | متن و خط جدا برای هر گیرنده |
| `/SendOtp` | `POST` | [send-otp.kt](examples/v4/send-otp.kt) | [send-otp.kt](examples/v4-jvm/send-otp.kt) | ارسال کد ۴ تا ۸ رقمی با پیامک، بدون قالب اختصاصی |
| `/SendVoiceOtp` | `POST` | [send-voice-otp.kt](examples/v4/send-voice-otp.kt) | [send-voice-otp.kt](examples/v4-jvm/send-voice-otp.kt) | ارسال کد صوتی؛ شماره ثابت هم پذیرفته می‌شود |
| `/SendTokenMulti` | `POST` | [send-token-multi.kt](examples/v4/send-token-multi.kt) | [send-token-multi.kt](examples/v4-jvm/send-token-multi.kt) | یک قالب تأییدشده برای چند گیرنده |
| `/SendTokenSingle` | `POST` | [send-token-single.kt](examples/v4/send-token-single.kt) | [send-token-single.kt](examples/v4-jvm/send-token-single.kt) | ارسال قالب با پارامترهای جداگانه |
| `/SendTokenSingle` | `GET` | [send-token-single-get.kt](examples/v4/send-token-single-get.kt) | [send-token-single-get.kt](examples/v4-jvm/send-token-single-get.kt) | ارسال قالب با پارامترهای query |
| `/SendTokenSingleConcatParam` | `POST` | [send-token-single-concat-param.kt](examples/v4/send-token-single-concat-param.kt) | [send-token-single-concat-param.kt](examples/v4-jvm/send-token-single-concat-param.kt) | ارسال قالب با پارامترهای جداشده با نقطه‌ویرگول |
| `/SendTokenSingleConcatParam` | `GET` | [send-token-single-concat-param-get.kt](examples/v4/send-token-single-concat-param-get.kt) | [send-token-single-concat-param-get.kt](examples/v4-jvm/send-token-single-concat-param-get.kt) | ارسال قالب با رشته پارامتر در query |
| `/GetToken` | `POST` | [get-token.kt](examples/v4/get-token.kt) | [get-token.kt](examples/v4-jvm/get-token.kt) | فهرست قالب‌ها و وضعیت تأیید؛ توکن ورود تولید نمی‌کند |
| `/StatusById` | `POST` | [status-by-id.kt](examples/v4/status-by-id.kt) | [status-by-id.kt](examples/v4-jvm/status-by-id.kt) | وضعیت تحویل با شناسه پیام |
| `/StatusByUserTraceId` | `POST` | [status-by-user-trace-id.kt](examples/v4/status-by-user-trace-id.kt) | [status-by-user-trace-id.kt](examples/v4-jvm/status-by-user-trace-id.kt) | وضعیت تحویل با شناسه پیگیری |
| `/GetInbox` | `POST` | [get-inbox.kt](examples/v4/get-inbox.kt) | [get-inbox.kt](examples/v4-jvm/get-inbox.kt) | پیام‌های ورودی خوانده‌نشده؛ پیام‌های برگشتی خوانده می‌شوند |
| `/phonebook/groups` | `POST` | [phonebook-groups.kt](examples/v4/phonebook-groups.kt) | [phonebook-groups.kt](examples/v4-jvm/phonebook-groups.kt) | فهرست گروه‌های دفترچه تلفن |
| `/phonebook/group` | `POST` | [phonebook-group.kt](examples/v4/phonebook-group.kt) | [phonebook-group.kt](examples/v4-jvm/phonebook-group.kt) | ساخت گروه دفترچه تلفن |
| `/phonebook/group-with-contacts` | `POST` | [phonebook-group-with-contacts.kt](examples/v4/phonebook-group-with-contacts.kt) | [phonebook-group-with-contacts.kt](examples/v4-jvm/phonebook-group-with-contacts.kt) | ساخت گروه همراه مخاطبان |
| `/phonebook/contacts` | `POST` | [phonebook-contacts.kt](examples/v4/phonebook-contacts.kt) | [phonebook-contacts.kt](examples/v4-jvm/phonebook-contacts.kt) | افزودن یا ویرایش مخاطبان گروه |
| `/phonebook/contacts/remove` | `POST` | [phonebook-contacts-remove.kt](examples/v4/phonebook-contacts-remove.kt) | [phonebook-contacts-remove.kt](examples/v4-jvm/phonebook-contacts-remove.kt) | حذف مخاطبان گروه |
| `/campaign/draft` | `POST` | [campaign-draft.kt](examples/v4/campaign-draft.kt) | [campaign-draft.kt](examples/v4-jvm/campaign-draft.kt) | ساخت پیش‌نویس و برآورد هزینه، بدون ارسال |
| `/campaign/draft/finalize` | `POST` | [campaign-draft-finalize.kt](examples/v4/campaign-draft-finalize.kt) | [campaign-draft-finalize.kt](examples/v4-jvm/campaign-draft-finalize.kt) | نهایی‌سازی پیش‌نویس برای ارسال |
| `/campaign/submit` | `POST` | [campaign-submit.kt](examples/v4/campaign-submit.kt) | [campaign-submit.kt](examples/v4-jvm/campaign-submit.kt) | ساخت و نهایی‌سازی کمپین در یک درخواست |
| `/campaign/get` | `POST` | [campaign-get.kt](examples/v4/campaign-get.kt) | [campaign-get.kt](examples/v4-jvm/campaign-get.kt) | پیشرفت و هزینه خالص کمپین |
| `/campaign/search` | `POST` | [campaign-search.kt](examples/v4/campaign-search.kt) | [campaign-search.kt](examples/v4-jvm/campaign-search.kt) | جست‌وجوی صفحه‌بندی‌شده کمپین‌های API |
| `/campaign/recipients` | `POST` | [campaign-recipients.kt](examples/v4/campaign-recipients.kt) | [campaign-recipients.kt](examples/v4-jvm/campaign-recipients.kt) | گیرندگان کمپین و وضعیت آن‌ها، صفحه‌بندی‌شده |

در V4 هر دو متد `Send` و `SendBulk` با POST و ساختار درخواست و پاسخ یکسان کار می‌کنند؛
هر گیرنده شناسه پیگیری خودش را دارد. تفاوت GET و POST نسخه ۳ را به این دو مسیر تعمیم ندهید.

### درخواست و پاسخ V4

بدنه POST از `apiKey`، `templateKey`، `destination` و `p1` تا `p10` یا `p`
استفاده می‌کند. دو واریانت GET از `ApiKey`، `TemplateKey`، `Destination` و
`P1` تا `P10` یا `P` استفاده می‌کنند. POST را ترجیح بدهید تا کلید و مقادیر قالب
در URL ثبت نشوند. مقدارهای روش رشته‌ای با `;` و به ترتیب شماره جای‌گاه جدا می‌شوند.

همه نمونه‌ها هدر اختیاری `source-app: fsc-kotlin` را می‌فرستند. این هدر فقط نام برنامه
را برای گزارش درخواست‌ها مشخص می‌کند و جایگزین کلید نیست. بدنه‌های POST از نوع
`application/json; charset=utf-8` هستند.

HTTP `200` به‌تنهایی موفقیت را ثابت نمی‌کند. پس از بررسی ساختار JSON، فیلد `success`
را بخوانید؛ جزئیات خطا در `errorCode`، `error` و `moreInfo` و نتیجه در `result`
است. خطاهای HTTP مانند `429` ممکن است پاکت معمول را نداشته باشند.
خطای API برابر `20` (`OtpApiLimitReached`) سهمیه روزانه یا شبانه OTP حساب است
و با محدودیت نرخ HTTP `429` تفاوت دارد.

**شناسه پیام، پیگیری، گروه و کمپین رشته‌اند.** آرایه‌های `ids` و `userTraceIds`
هم رشته می‌گیرند؛ آن‌ها را به عدد تبدیل نکنید. شماره‌ها عدد `Long` هستند؛ شماره موبایل
بدون صفر ابتدایی، مانند `9121112222` یا `989121112222`، فرستاده می‌شود.
`SendVoiceOtp` شماره ثابت را نیز می‌پذیرد. مبلغ‌های V4 به ریال‌اند.

برای OTP بدون قالب اختصاصی، `SendOtp` یا `SendVoiceOtp` کد ۴ تا ۸ رقمی می‌گیرند.
`GetToken` فهرست قالب‌هاست و توکن ورود تولید نمی‌کند. وضعیت قالب `1` منتظر بررسی،
`2` تأییدشده، `3` ردشده و `4` رد دائمی است؛ فقط `2` قابل ارسال است.

در متدهایی که می‌پذیرند، `userTraceId` یکتا بفرستید و پس از timeout یا نتیجه نامشخص،
پیش از ارسال دوباره با `StatusByUserTraceId` استعلام کنید. دو متد ارسال تکی قالب
شناسه پیگیری ورودی ندارند؛ در صورت نیاز `SendTokenMulti` را با یک گیرنده به کار ببرید.
گزارش تحویل را با فاصله چند دقیقه استعلام کنید و روی `statusCode` تصمیم بگیرید؛
کدهای `0`، `1`، `2`، `3` و `10` هنوز نهایی نیستند.

### دفترچه تلفن، صندوق ورودی و کمپین

مخاطب با `mobile` شناسایی می‌شود. `phonebook/contacts` شماره تازه را اضافه می‌کند
یا اطلاعات شماره موجود را تغییر می‌دهد. برای تغییر خود شماره، ابتدا شماره جدید را اضافه
کنید و پس از بررسی موفقیت، قبلی را حذف کنید. خطاهای ردیف‌ها در `errors` برمی‌گردند؛
پاکت موفق به‌تنهایی پذیرش همه ردیف‌ها را ثابت نمی‌کند. `phonebook/groups` اطلاعات
گروه و تعداد مخاطب را می‌دهد؛ در مستندات متدی برای فهرست جزئیات مخاطبان وجود ندارد.

`GetInbox` پیام‌های خوانده‌نشده را می‌گیرد و آن‌ها را خوانده‌شده علامت می‌زند.
پیام‌ها را در کار زمان‌بندی‌شده سرور ذخیره کنید. فیلد فرستنده در V4، `from` است.

زمان‌ها به وقت محلی تهران (`UTC+03:30`) و بدون `Z` یا offset هستند:
`YYYY-MM-DDTHH:mm:ss` با بخش اعشاری اختیاری ثانیه؛ زمان صندوق ورودی قالب
`yyyy-MM-dd HH:mm:ss` دارد. در درخواست‌های کمپین، `sendTime: null` یعنی ارسال فوری.

`campaign/draft` پیش‌نویس و برآورد هزینه می‌سازد و چیزی نمی‌فرستد.
خطای نهایی‌سازی، پیش‌نویس را نگه می‌دارد؛ خطای `campaign/submit` آن را حذف می‌کند.
`campaign/search` و `campaign/recipients` از `page: 1` تا `totalPages`
با نتیجه `items` و `totalCount` صفحه‌بندی می‌شوند؛ اندازه صفحه را سرور تعیین می‌کند.
پیش از درخواست گیرندگان، `recipientsSeeded: true` را در گزارش کمپین بررسی کنید.

وضعیت گیرندگان کمپین جدول جدا از گزارش تحویل دارد. `reducedCredit` هزینه کسرشده
منهای برگشتی است. `createdAt` زمان ایجاد است، نه `sendTime`.
از `scheduledAt: null` در پاسخ، ارسال فوری را نتیجه نگیرید؛ وضعیت کمپین را هم ببینید.
پایان پردازش به معنی تحویل به همه نیست؛ وضعیت گیرندگان را بررسی کنید.
جست‌وجو کمپین‌های ساخته‌شده با API را نشان می‌دهد و لزوماً شامل همه کمپین‌های پنل نیست.

### آزمون V4 بدون ارسال واقعی

از فایل انتخابی کپی بگیرید و فقط پایه URL را به نشانی زیر تغییر بدهید:

```text
https://www.payam-resan.com/uapi/v4/sandbox
```

متغیرهای محیطی لازم را وارد کنید و کپی را با [run.sh](run.sh) اجرا کنید.
Sandbox پیام واقعی نمی‌فرستد و اعتبار مصرف نمی‌کند. `SendMultiple` در آن ارائه نمی‌شود؛
HTTP `404` یا `405` آزمون موفق نیست. پاسخ HTTP ناموفق یا پاکت نامعتبر هم شکست آزمون است.
موفقیت sandbox کلید عملیاتی، مجوزها یا تحویل واقعی را تأیید نمی‌کند.

---

## چرا دو مجموعه نمونه

| | [examples/v4/](examples/v4/) اندروید | [examples/v4-jvm/](examples/v4-jvm/) سرور |
|---|---|---|
| HTTP | OkHttp | `java.net.http` از JDK |
| JSON | `org.json` از اندروید | Gson |
| وابستگی | یکی، OkHttp | یکی، Gson |

`java.net.http` روی اندروید وجود ندارد و در
[فهرست desugaring گوگل](https://developer.android.com/studio/write/java11-minimal-support-table)
هم نیست. `org.json` در JDK وجود ندارد. مجموعه‌های V3 نیز همین جدایی پلتفرم را دارند.

### اندروید و کلید حساب

کلید را در APK، `BuildConfig`، منابع یا کتابخانه بومی قرار ندهید؛ قابل استخراج است.
اپ باید از بک‌اند شما درخواست ارسال کند؛ بک‌اند مجوز و گیرنده را تعیین می‌کند و با کلید خودش
سرویس را صدا می‌زند. نمونه اندروید شکل درخواست با OkHttp را نشان می‌دهد و کلید را پارامتر
می‌گیرد؛ این به معنی تحویل کلید به اپ عملیاتی نیست. بخش `main` فقط برای آزمودن فایل
روی دسکتاپ است.

توابع مسدودکننده‌اند و روی نخ اصلی نباید اجرا شوند. در پروژه‌ای که coroutines دارد:

```kotlin
suspend fun getAccountInfoAsync(apiKey: String) = withContext(Dispatchers.IO) {
    getAccountInfo(apiKey)
}
```

## استفاده در پروژه خودتان

هر فایل مستقل است. آن را کپی کنید و وابستگی پلتفرم خود را در Gradle قرار بدهید:

```kotlin
// Android
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// Server
implementation("com.google.code.gson:gson:2.11.0")
```

در پروژه دارای Retrofit، OkHttp از قبل روی classpath است. اگر از Ktor Client یا
kotlinx.serialization استفاده می‌کنید، بدنه درخواست و بررسی `success` را نگه دارید
و لایه انتقال را با کتابخانه موجود خودتان جایگزین کنید. هر بار یک فایل را کامپایل کنید؛
فایل‌ها `main` و ثابت‌های هم‌نام دارند.

---

## نمونه‌های V3 — سازگاری و مرجع

پایه عملیاتی V3، `https://www.payam-resan.com/api/V3` است.
درخواست‌ها از `ApiKey` و پاسخ‌ها از `Success`، `ErrorCode`، `Error` و `Result`
استفاده می‌کنند. هر ۱۳ عملیات پاسخ‌های `200`، `429` و `default` دارند؛
پاکت خطا ممکن است با پاسخ معمول تفاوت داشته باشد.

| متد | اندروید | سرور | کار |
|---|---|---|---|
| `AccountInfo` | [account-info.kt](examples/v3/account-info.kt) | [account-info.kt](examples/v3-jvm/account-info.kt) | اعتبار و خطوط فعال |
| `Send` | [send.kt](examples/v3/send.kt) | [send.kt](examples/v3-jvm/send.kt) | ارسال ساده با `GET` |
| `SendBulk` | [send-bulk.kt](examples/v3/send-bulk.kt) | [send-bulk.kt](examples/v3-jvm/send-bulk.kt) | یک متن به چند گیرنده، با شناسه پی‌گیری |
| `SendMultiple` | [send-multiple.kt](examples/v3/send-multiple.kt) | [send-multiple.kt](examples/v3-jvm/send-multiple.kt) | متن جدا برای هر گیرنده |
| `TokenList` | [token-list.kt](examples/v3/token-list.kt) | [token-list.kt](examples/v3-jvm/token-list.kt) | فهرست قالب‌ها |
| `SendTokenSingle` | [send-token-single.kt](examples/v3/send-token-single.kt) | [send-token-single.kt](examples/v3-jvm/send-token-single.kt) | ارسال قالب به یک شماره |
| `SendTokenSingle` | [send-token-single-get.kt](examples/v3/send-token-single-get.kt) | [send-token-single-get.kt](examples/v3-jvm/send-token-single-get.kt) | همان، با `GET` |
| `SendTokenSingleConcatParam` | [send-token-single-concat-param.kt](examples/v3/send-token-single-concat-param.kt) | [send-token-single-concat-param.kt](examples/v3-jvm/send-token-single-concat-param.kt) | مقادیر قالب در رشته `p` با جداکننده نقطه‌ویرگول |
| `SendTokenSingleConcatParam` | [send-token-single-concat-param-get.kt](examples/v3/send-token-single-concat-param-get.kt) | [send-token-single-concat-param-get.kt](examples/v3-jvm/send-token-single-concat-param-get.kt) | همان، با `GET` |
| `SendTokenMulti` | [send-token-multi.kt](examples/v3/send-token-multi.kt) | [send-token-multi.kt](examples/v3-jvm/send-token-multi.kt) | یک قالب، چند گیرنده |
| `StatusById` | [status-by-id.kt](examples/v3/status-by-id.kt) | [status-by-id.kt](examples/v3-jvm/status-by-id.kt) | وضعیت با شناسه سامانه |
| `StatusByUserTraceId` | [status-by-user-trace-id.kt](examples/v3/status-by-user-trace-id.kt) | [status-by-user-trace-id.kt](examples/v3-jvm/status-by-user-trace-id.kt) | وضعیت با شناسه خودتان |
| `GetInbox` | [get-inbox.kt](examples/v3/get-inbox.kt) | [get-inbox.kt](examples/v3-jvm/get-inbox.kt) | پیامک‌های رسیده |

در `SendTokenSingleConcatParam` مقدارها در رشته `p` با `;` و به ترتیب جای‌گاه
قرار می‌گیرند؛ نمونه از `BARCODE-AAA;شیراز` برای قالب `postcode` استفاده می‌کند.
`FinalText` می‌تواند null باشد و `UserTraceId` بازگشتی این متد nullable و در اختیار
سرویس است؛ این متد شناسه پیگیری ورودی ندارد.

شماره‌ها و شناسه‌های V3 عدد `Long` هستند؛ سقف گیرنده در `SendBulk`،
`SendMultiple` و `SendTokenMulti` برابر ۹۹ است. برای ارسال عملیاتی POST را ترجیح بدهید
و در متدهای پشتیبانی‌شده `UserTraceId` بفرستید. در GET، OkHttp و `URLEncoder` خودشان
query را یک بار encode می‌کنند؛ متن را از قبل encode نکنید.
`GetInbox` تمام پیام‌های فعلی را می‌گیرد و برای همیشه حذف می‌کند؛ ذخیره‌سازی باید در
کار زمان‌بندی‌شده سرور انجام شود. نام فیلد فرستنده V3، `Form` است.

برای sandbox پایه را به `https://www.payam-resan.com/api/V3SandBox` تغییر بدهید.
`TokenList` در sandbox فهرستی ساختگی برمی‌گرداند؛ اطلاعات حساب واقعی نیست و موفقیت
sandbox اعتبار کلید عملیاتی را ثابت نمی‌کند.

---

## امنیت کلید

کلید یک راز است؛ روی سرور آن را در متغیر محیطی یا فایل `.env` خارج از Git نگه دارید.
کلید نباید وارد کد مرورگر یا اپ موبایل شود. POST را ترجیح بدهید؛ در GET کلید و مقادیر
قالب در URL و لاگ‌ها ثبت می‌شوند. در صورت افشا، کلید را از پنل لغو و جایگزین کنید.

## ساختار

| مسیر | چه چیزی دارد |
|---|---|
| [examples/v4/](examples/v4/) | ۲۶ نمونه مستقل V4 برای اندروید؛ نسخه پیشنهادی |
| [examples/v4-jvm/](examples/v4-jvm/) | همان ۲۶ عملیات برای سرور |
| [examples/v3/](examples/v3/) | ۱۳ نمونه V3 برای اندروید، جهت سازگاری |
| [examples/v3-jvm/](examples/v3-jvm/) | همان ۱۳ عملیات برای سرور |
| [lib/get-jars.sh](lib/get-jars.sh) | دریافت وابستگی‌های اجرای دسکتاپ |
| [run.sh](run.sh) | کامپایل و اجرای یک فایل |
| [.env.example](.env.example) | نمونه متغیرهای محیطی |

پوشه‌های نسخه‌ها جدا هستند و هر فایل مستقل اجرا می‌شود.

## مستندات و پشتیبانی

راهنمای کامل وب‌سرویس در [docs.payam-resan.com](https://docs.payam-resan.com)
است. توصیف ماشین‌خوان OpenAPI هم در
[sms-webservice-spec](https://github.com/Mojeshahr/sms-webservice-spec).

سؤال یا خطایی هست؟ [issue باز کنید](https://github.com/Mojeshahr/kotlin-sms-webservice/issues)
یا با [پشتیبانی](https://payam-resan.com) تماس بگیرید.

## مجوز

منتشرشده با مجوز MIT. متن کامل در [`LICENSE`](LICENSE).

<br>
<div align="center">
  <sub>
    <img src=".github/assets/logo.svg" width="16" height="16" alt="" align="top">
    &nbsp;<b>پنل پیامکی پیام رسان - موج شهر</b>&nbsp;
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset=".github/assets/mojeshahr-dark.svg">
      <img src=".github/assets/mojeshahr-light.svg" width="16" height="16" alt="" align="top">
    </picture>
  </sub>
  <br>
  <sub>
    <a href="https://payam-resan.com">payam-resan.com</a>
    &nbsp;·&nbsp;
    <a href="https://mojeshahr.ir">mojeshahr.ir</a>
  </sub>
</div>
