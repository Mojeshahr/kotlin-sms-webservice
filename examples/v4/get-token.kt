// GetToken (V4) - فهرست قالب‌ها و وضعیت تأیید؛ توکن ورود تولید نمی‌کند.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/get-token.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun getToken(apiKey: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/GetToken")
        .post(payload.toString().toRequestBody(JSON))
        .build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("success") is Boolean && response.has("errorCode") && response.has("error") &&
            response.has("moreInfo") && response.has("result")) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("success")) {
            "ناموفق. کد ${response.opt("errorCode")}: ${response.optString("error")}، جزئیات: ${response.opt("moreInfo")}"
        }

        // فقط وضعیت ۲ قابل ارسال است: ۱ منتظر بررسی، ۳ ردشده، ۴ رد دائمی.

        val items = response.getJSONArray("result")
        for (index in 0 until items.length()) {
            val template = items.getJSONObject(index)
            val sendable = if (template.getInt("status") == 2) "قابل ارسال" else "قابل ارسال نیست"
            println("${template.getString("key")} ($sendable): ${template.getString("textTemplate")}")
        }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = getToken(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." }
)
