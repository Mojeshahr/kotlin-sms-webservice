// SendTokenSingleConcatParam - مقدارهای قالب با جداکننده ; در رشته p.
// مقدار اول برای {1} و مقدار دوم برای {2} است.
//
// مسیر معمول رمز یک‌بارمصرف. خط فرستنده ورودی ندارد؛ سامانه آن را از روی خود
// قالب برمی‌دارد. همین واریانت POST را به کار ببرید، نه GET: در GET هم کلید
// حساب و هم خود رمز داخل نشانی و لاگ وب‌سرور می‌نشینند.
//
// این مجموعه برای اندروید است. تنها وابستگی‌اش OkHttp است؛ org.json از خود
// پلتفرم می‌آید. برای کاتلین سمت سرور examples/v3-jvm را بردارید.
//
// رمز یک‌بارمصرف را از خود اپ نفرستید. اپ نباید کلید حساب را داشته باشد و
// نباید تعیین کند چه کدی برای چه شماره‌ای می‌رود؛ جای این کار بک‌اند شماست.
//
//   ./lib/get-jars.sh
//   PAYAM_RESAN_API_KEY=... ./run.sh examples/v3/send-token-single-concat-param.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun sendTokenSingleConcatParam(apiKey: String) {
    val payload = JSONObject()
        .put("ApiKey", apiKey)
        .put("TemplateKey", "postcode")
        .put("Destination", 9121112222L)
        .put("p", "BARCODE-AAA;شیراز")

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/api/V3/SendTokenSingleConcatParam")
        .post(payload.toString().toRequestBody(JSON))
        .build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("Success") is Boolean) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("Success")) {
            "ناموفق. کد ${response.opt("ErrorCode")}: ${response.optString("Error")}"
        }

        // این متد UserTraceId در ورودی ندارد؛ فیلد پاسخ nullable است و مقدارش را سرویس تعیین می‌کند. اگر
        // شناسه پی‌گیری لازم دارید، SendTokenMulti را حتی برای یک گیرنده هم
        // می‌شود به کار برد.
        val result = response.getJSONArray("Result")
        for (index in 0 until result.length()) {
            val message = result.getJSONObject(index)
            val finalText = if (message.isNull("FinalText")) "" else message.getString("FinalText")
            println("شناسه ${message.get("Id")} از خط ${message.get("Sender")}")
            println("متن نهایی: $finalText")
        }
    }
}
// docs:end

// همین فایل روی دسکتاپ هم اجرا می‌شود تا ببینید سرویس چه برمی‌گرداند. در اپ
// واقعی این بخش وجود ندارد و کلید از بک‌اند خودتان می‌آید.
fun main() = sendTokenSingleConcatParam(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) {
        "متغیر PAYAM_RESAN_API_KEY تعریف نشده است."
    }
)
