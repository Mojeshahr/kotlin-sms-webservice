// StatusById (V4) - وضعیت تحویل با شناسه پیام.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/status-by-id.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

val PENDING = setOf(0, 1, 2, 3, 10)

fun statusById(apiKey: String) {
    val ids = JSONArray()
        .put("516000000000000001")
        .put("516000000000000002")

    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("ids", ids)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/StatusById")
        .post(payload.toString().toRequestBody(JSON))
        .build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("success") is Boolean && response.has("errorCode") && response.has("error") &&
            response.has("moreInfo") && response.has("result")) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("success")) {
            "ناموفق. کد ${response.opt("errorCode")}: ${response.optString("error")}، جزئیات: ${response.opt("moreInfo")}"
        }

        val items = response.getJSONArray("result")
        for (index in 0 until items.length()) {
            val message = items.getJSONObject(index)
            val again = if (message.getInt("statusCode") in PENDING) " (بعداً دوباره بپرسید)" else ""
            println("${message.get("id")}: ${message.getString("status")}$again")
            if (!message.isNull("rejectionReason")) {
                println("دلیل رد: ${message.getString("rejectionReason")}")
            }
        }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = statusById(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." }
)
