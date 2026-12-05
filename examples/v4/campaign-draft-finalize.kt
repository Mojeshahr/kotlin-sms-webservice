// campaign/draft/finalize (V4) - نهایی‌سازی پیش‌نویس برای ارسال.
//
// خطای نهایی‌سازی، پیش‌نویس را نگه می‌دارد.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/campaign-draft-finalize.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun campaignDraftFinalize(apiKey: String, campaignId: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("campaignId", campaignId)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/campaign/draft/finalize")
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
        println("کمپین: ${result.getString("campaignId")}")
        println("وضعیت: ${result.get("status")} — ${result.getString("statusTitle")}")

        // زمان null در پاسخ، به‌تنهایی زمان ارسال را مشخص نمی‌کند؛ وضعیت را هم بررسی کنید.
        println("زمان ارسال: ${if (result.isNull("scheduledAt")) "در پاسخ مشخص نشده" else result.getString("scheduledAt")}")
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = campaignDraftFinalize(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    requireNotNull(System.getenv("PAYAM_RESAN_CAMPAIGN_ID")) { "PAYAM_RESAN_CAMPAIGN_ID تعریف نشده است." }
)
