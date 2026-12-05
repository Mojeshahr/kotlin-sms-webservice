// SendTokenSingleConcatParam با GET - مقدارهای قالب در رشته p داخل نشانی.
// مقدار اول برای {1} و مقدار دوم برای {2} است.
//
// برای آزمایش دستی مناسب است، برای محیط عملیاتی نه: در GET هم کلید حساب و هم
// مقدار رمز یک‌بارمصرف داخل نشانی می‌نشینند و در لاگ وب‌سرور و هدر Referer
// ثبت می‌شوند. واریانت POST را بردارید.
//
// این مجموعه برای اندروید است. تنها وابستگی‌اش OkHttp است؛ org.json از خود
// پلتفرم می‌آید. برای کاتلین سمت سرور examples/v3-jvm را بردارید.
//
// رمز یک‌بارمصرف را از خود اپ نفرستید. جای این کار بک‌اند شماست.
//
//   ./lib/get-jars.sh
//   PAYAM_RESAN_API_KEY=... ./run.sh examples/v3/send-token-single-concat-param-get.kt

// docs:start
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

fun sendTokenSingleConcatParamByQuery(apiKey: String) {
    val url = "https://www.payam-resan.com/api/V3/SendTokenSingleConcatParam".toHttpUrl().newBuilder()
        .addQueryParameter("ApiKey", apiKey)
        .addQueryParameter("TemplateKey", "postcode")
        .addQueryParameter("Destination", "9121112222")
        .addQueryParameter("p", "BARCODE-AAA;شیراز")
        .build()

    val request = Request.Builder().header("source-app", "fsc-kotlin").url(url).build()

    OkHttpClient().newCall(request).execute().use { answer ->
        val response = JSONObject(answer.body!!.string())

        check(response.opt("Success") is Boolean) { "ساختار پاسخ وب‌سرویس معتبر نیست." }

        check(response.optBoolean("Success")) {
            "ناموفق. کد ${response.opt("ErrorCode")}: ${response.optString("Error")}"
        }

        val result = response.getJSONArray("Result")
        for (index in 0 until result.length()) {
            val message = result.getJSONObject(index)
            val finalText = if (message.isNull("FinalText")) "" else message.getString("FinalText")
            println("شناسه ${message.get("Id")}، متن نهایی: $finalText")
        }
    }
}
// docs:end

// همین فایل روی دسکتاپ هم اجرا می‌شود تا ببینید سرویس چه برمی‌گرداند. در اپ
// واقعی این بخش وجود ندارد و کلید از بک‌اند خودتان می‌آید.
fun main() = sendTokenSingleConcatParamByQuery(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) {
        "متغیر PAYAM_RESAN_API_KEY تعریف نشده است."
    }
)
