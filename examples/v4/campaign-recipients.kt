// campaign/recipients (V4) - گیرندگان کمپین و وضعیت آن‌ها، صفحه‌بندی‌شده.
//
// این متد را فقط پس از recipientsSeeded برابر true در campaign/get صدا بزنید.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/campaign-recipients.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun campaignRecipients(apiKey: String, campaignId: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("campaignId", campaignId)
        .put("page", 1)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/campaign/recipients")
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
        println("صفحه ${result.get("page")} از ${result.get("totalPages")}، کل: ${result.get("totalCount")}")

        val items = result.getJSONArray("items")
        for (index in 0 until items.length()) {
            val recipient = items.getJSONObject(index)
            println("${recipient.get("mobile")}: ${recipient.get("status")} — ${recipient.getString("statusTitle")}، ${recipient.get("reducedCredit")} ریال")
            println("زمان ارسال: ${if (recipient.isNull("sentAt")) "ثبت نشده" else recipient.getString("sentAt")}")
        }

        // برای صفحه بعد page را زیاد کنید؛ از totalPages جلوتر نروید.
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = campaignRecipients(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    requireNotNull(System.getenv("PAYAM_RESAN_CAMPAIGN_ID")) { "PAYAM_RESAN_CAMPAIGN_ID تعریف نشده است." }
)
