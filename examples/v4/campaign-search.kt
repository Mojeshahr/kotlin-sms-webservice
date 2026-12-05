// campaign/search (V4) - جست‌وجوی صفحه‌بندی‌شده کمپین‌های API.
//
// زمان‌های createdFrom و createdTo به وقت تهران، بدون Z یا offset هستند.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/campaign-search.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun campaignSearch(apiKey: String) {
    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("titleContains", JSONObject.NULL)
        .put("noteContains", JSONObject.NULL)
        .put("state", JSONObject.NULL)
        .put("createdFrom", JSONObject.NULL)
        .put("createdTo", JSONObject.NULL)
        .put("page", 1)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/campaign/search")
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
            val campaign = items.getJSONObject(index)
            println("${campaign.getString("campaignId")}: ${campaign.getString("title")} — ${campaign.getString("statusTitle")}")
        }

        // برای صفحه بعد page را زیاد کنید؛ از totalPages جلوتر نروید.
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = campaignSearch(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." }
)
