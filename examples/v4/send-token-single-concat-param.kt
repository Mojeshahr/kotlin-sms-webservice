// SendTokenSingleConcatParam (V4) - ارسال قالب با پارامترهای جداشده با نقطه‌ویرگول.
//
// مقدارها در p با ; و به ترتیب شماره جای‌گاه هستند؛ مثلاً 123456;علی.
// این متد شناسه پیگیری ورودی ندارد؛ برای پیگیری، SendTokenMulti را با یک گیرنده به کار ببرید.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/send-token-single-concat-param.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun sendTokenSingleConcatParam(apiKey: String, templateKey: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("templateKey", templateKey)
        .put("destination", 9121112222L)
        .put("p", "123456")

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/SendTokenSingleConcatParam")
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
fun main() = sendTokenSingleConcatParam(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    System.getenv("PAYAM_RESAN_TEMPLATE_KEY") ?: "verifycode"
)
