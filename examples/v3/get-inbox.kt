// GetInbox - پیامک‌هایی که کاربران به خطوط حساب شما فرستاده‌اند.
//
// هر فراخوانی تمام پیام‌های فعلی صندوق را می‌گیرد و برای همیشه حذف می‌کند.
// پیام‌ها را در کار زمان‌بندی‌شده سرور ذخیره کنید؛ از Activity یا هندلر درخواست
// این متد را صدا نزنید. فراخوانی بعدی پیام‌های قبلی را برنمی‌گرداند.
//
// این مجموعه برای اندروید است. تنها وابستگی‌اش OkHttp است؛ org.json از خود
// پلتفرم می‌آید. برای کاتلین سمت سرور examples/v3-jvm را بردارید.
//
// کلید حساب را داخل اپ نگذارید. هنگام اجرا از بک‌اند خودتان بگیریدش. تابع هم
// مسدودکننده است و نباید از نخ اصلی صدا زده شود؛ شکل suspend در README آمده.
//
//   ./lib/get-jars.sh
//   PAYAM_RESAN_API_KEY=... ./run.sh examples/v3/get-inbox.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun getInbox(apiKey: String) {
    val payload = JSONObject().put("ApiKey", apiKey)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/api/V3/GetInbox")
        .post(payload.toString().toRequestBody(JSON))
        .build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("Success") is Boolean) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("Success")) {
            "ناموفق. کد ${response.opt("ErrorCode")}: ${response.optString("Error")}"
        }

        val result = response.getJSONArray("Result")
        for (index in 0 until result.length()) {
            val sms = result.getJSONObject(index)
            // نام فیلد فرستنده در خود سرویس Form است، نه From. دنبال From نگردید.
            println("${sms.getString("Time")}  ${sms.get("Form")} -> ${sms.get("To")}: ${sms.getString("Text")}")
        }
    }
}
// docs:end

// همین فایل روی دسکتاپ هم اجرا می‌شود تا ببینید سرویس چه برمی‌گرداند. در اپ
// واقعی این بخش وجود ندارد و کلید از بک‌اند خودتان می‌آید.
fun main() = getInbox(System.getenv("PAYAM_RESAN_API_KEY"))
