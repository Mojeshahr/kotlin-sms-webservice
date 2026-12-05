// campaign/get (V4) - پیشرفت و هزینه خالص کمپین.
//
// reducedCredit هزینه کسرشده منهای برگشتی است؛ پایان پردازش، تحویل به همه نیست.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/campaign-get.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun campaignByQuery(apiKey: String, campaignId: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("campaignId", campaignId)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/campaign/get")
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
        println("کمپین: ${result.getString("campaignId")}، ${result.getString("title")}")
        println("وضعیت: ${result.get("status")} — ${result.getString("statusTitle")}")
        println("پیشرفت: ${result.get("processed")} از ${result.get("total")} (${result.get("percent")}٪)")
        println("هزینه خالص: ${result.get("reducedCredit")} ریال")
        println("گیرندگان آماده‌اند: ${result.getBoolean("recipientsSeeded")}")

        val items = result.getJSONArray("statusCounts")
        for (index in 0 until items.length()) {
            val count = items.getJSONObject(index)
            // این status از جدول گیرندگان کمپین است، نه جدول StatusById.
            println("${count.get("status")}: ${count.getString("title")} — ${count.get("count")}")
        }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = campaignByQuery(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    requireNotNull(System.getenv("PAYAM_RESAN_CAMPAIGN_ID")) { "PAYAM_RESAN_CAMPAIGN_ID تعریف نشده است." }
)
