// SendMultiple (V4) - متن و خط جدا برای هر گیرنده.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/send-multiple.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun sendMultiple(apiKey: String, sender: Long) {
    val recipients = JSONArray()
        .put(JSONObject()
            .put("sender", sender)
            .put("destination", 9121112222L)
            .put("text", "آقای محمدی، سفارش شما ارسال شد.")
            .put("userTraceId", "1001"))
        .put(JSONObject()
            .put("sender", sender)
            .put("destination", 9121113333L)
            .put("text", "خانم رضایی، سفارش شما ارسال شد.")
            .put("userTraceId", "1002"))

    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("recipients", recipients)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/SendMultiple")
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
            println("${message.get("userTraceId")} => شناسه ${message.getString("id")}")
            println("پارت: ${message.get("parts")}، هزینه: ${message.get("credit")} ریال")
        }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = sendMultiple(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    System.getenv("PAYAM_RESAN_SENDER").toLong()
)
