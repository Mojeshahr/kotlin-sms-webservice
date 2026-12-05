// SendTokenSingleConcatParam (V4) - ارسال قالب با رشته پارامتر در query.
//
// برای محیط عملیاتی POST را ترجیح بدهید؛ کلید و مقادیر قالب در URL ثبت می‌شوند.
// مقدارها در P با ; و به ترتیب شماره جای‌گاه هستند؛ مثلاً 123456;علی.
// این متد شناسه پیگیری ورودی ندارد؛ برای پیگیری، SendTokenMulti را با یک گیرنده به کار ببرید.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/send-token-single-concat-param-get.kt

// docs:start
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

fun sendTokenSingleConcatParamByQuery(apiKey: String, templateKey: String) {
    val url = "https://www.payam-resan.com/uapi/v4/SendTokenSingleConcatParam".toHttpUrl().newBuilder()
        .addQueryParameter("ApiKey", apiKey)
        .addQueryParameter("TemplateKey", templateKey)
        .addQueryParameter("Destination", "9121112222")
        .addQueryParameter("P", "123456")
        .build()

    val request = Request.Builder().header("source-app", "fsc-kotlin").url(url).build()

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
fun main() = sendTokenSingleConcatParamByQuery(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    System.getenv("PAYAM_RESAN_TEMPLATE_KEY") ?: "verifycode"
)
