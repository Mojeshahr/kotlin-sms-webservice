// phonebook/contacts (V4) - افزودن یا ویرایش مخاطبان گروه.
//
// مخاطب با mobile شناسایی می‌شود؛ پیش از حذف شماره قدیمی، موفقیت افزودن شماره جدید را بررسی کنید.
//
// این مجموعه برای اندروید است؛ تنها وابستگی OkHttp و JSON از org.json است.
// کلید حساب را در اپ قرار ندهید؛ درخواست عملیاتی باید روی بک‌اند شما انجام شود.
// تابع مسدودکننده است؛ آن را روی نخ اصلی اجرا نکنید. برای سرور examples/v4-jvm را بردارید.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4/phonebook-contacts.kt

// docs:start
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

val JSON = "application/json; charset=utf-8".toMediaType()

fun phonebookContacts(apiKey: String, groupId: String) {
    val contacts = JSONArray()
        .put(JSONObject()
            .put("mobile", 9121112222L)
            .put("firstName", "علی")
            .put("lastName", "احمدی"))

    val payload = JSONObject()
        .put("apiKey", apiKey)
        .put("groupId", groupId)
        .put("contacts", contacts)

    val request = Request.Builder().header("source-app", "fsc-kotlin")
        .url("https://www.payam-resan.com/uapi/v4/phonebook/contacts")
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
        println("شناسه گروه: ${result.getString("groupId")}")

        val items = result.getJSONArray("errors")
        for (index in 0 until items.length()) {
            val row = items.getJSONObject(index)
            println("ردیف ${row.getString("index")}: ${row.getString("title")} — ${row.get("problems")}")
        }

        check(!(result.getJSONArray("errors").length() != 0)) { "بعضی مخاطبان پذیرفته نشدند." }
    }
}
// docs:end

// اجرای این بخش فقط برای آزمودن فایل روی دسکتاپ است؛ کلید نباید وارد اپ شود.
fun main() = phonebookContacts(
    requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." },
    requireNotNull(System.getenv("PAYAM_RESAN_GROUP_ID")) { "PAYAM_RESAN_GROUP_ID تعریف نشده است." }
)
