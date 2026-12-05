// SendTokenMulti (V4) - یک قالب تأییدشده برای چند گیرنده.
//
// آرایه parameters به ترتیب جای‌گاه‌های {1}، {2} و ... است.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/send-token-multi.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun sendTokenMulti(apiKey: String, templateKey: String) {
    val recipients = JSONArray()
        .put(JSONObject()
            .put("destination", 9121112222L)
            .put("userTraceId", "1001")
            .put("parameters", JSONArray()
                .put("123456")))
        .put(JSONObject()
            .put("destination", 9121113333L)
            .put("userTraceId", "1002")
            .put("parameters", JSONArray()
                .put("654321")))

    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("templateKey", templateKey)
        .put("recipients", recipients)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/SendTokenMulti")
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
            println("خط: ${message.get("sender")}، متن نهایی: ${if (message.isNull("finalText")) "" else message.getString("finalText")}")
        }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = sendTokenMulti(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    System.getenv("PAYAM_RESAN_TEMPLATE_KEY") ?: "verifycode"
)
