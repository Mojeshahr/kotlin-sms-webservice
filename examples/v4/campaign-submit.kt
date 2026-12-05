// campaign/submit (V4) - ساخت و نهایی‌سازی کمپین در یک درخواست.
//
// sendTime برابر null یعنی فوری؛ زمان‌بندی با وقت تهران و بدون Z یا offset است.
// این درخواست می‌تواند پیام بفرستد؛ در صورت شکست، پیش‌نویس حذف می‌شود.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/campaign-submit.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun campaignSubmit(apiKey: String, sender: Long) {
    val recipients = JSONArray()
        .put(9121112222L)

    val phoneBookGroupIds = JSONArray()

    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("title", "کمپین نمونه")
        .put("note", "نمونه اتصال Kotlin")
        .put("sender", sender)
        .put("text", "سفارش شما ثبت شد.")
        .put("sendTime", JSONObject.NULL)
        .put("recipients", recipients)
        .put("phoneBookGroupIds", phoneBookGroupIds)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/campaign/submit")
        .post(payload.toString().toRequestBody(JSON))
        .build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("success") is Boolean && response.has("errorCode") && response.has("error") &&
            response.has("moreInfo") && response.has("result")) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("success")) {
            "ناموفق. کد ${response.opt("errorCode")}: ${response.optString("error")}، جزئیات: ${response.opt("moreInfo")}"
        }

        val result = response.getJSONObject("result")
        println("کمپین: ${result.getString("campaignId")}")
        println("وضعیت: ${result.get("status")} — ${result.getString("statusTitle")}")

        // زمان null در پاسخ، به‌تنهایی زمان ارسال را مشخص نمی‌کند؛ وضعیت را هم بررسی کنید.
        println("زمان ارسال: ${if (result.isNull("scheduledAt")) "در پاسخ مشخص نشده" else result.getString("scheduledAt")}")
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = campaignSubmit(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    System.getenv("PAYAM_RESAN_SENDER").toLong()
)
