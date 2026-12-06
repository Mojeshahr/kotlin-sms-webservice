// phonebook/contacts (V4) - افزودن یا ویرایش مخاطبان گروه.
//
// مخاطب با mobile شناسایی می‌شود؛ پیش از حذف شماره قدیمی، موفقیت افزودن شماره جدید را بررسی کنید.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/phonebook-contacts.kt

// docs:start
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import kotlin.system.exitProcess

fun main() {
    val apiKey = requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." }
    val groupId = requireNotNull(System.getenv("PAYAM_RESAN_GROUP_ID")) { "PAYAM_RESAN_GROUP_ID تعریف نشده است." }

    val contacts = JsonArray().apply {
        add(JsonObject().apply {
            addProperty("mobile", 9121112222L)
            addProperty("firstName", "علی")
            addProperty("lastName", "احمدی")
        })
    }

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        addProperty("groupId", groupId)
        add("contacts", contacts)
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/phonebook/contacts"))
        .header("Content-Type", "application/json; charset=utf-8")
        .timeout(Duration.ofSeconds(30))
        .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
        .build()

    val raw = HttpClient.newHttpClient()
        .send(request, HttpResponse.BodyHandlers.ofString())
        .body()

    val response = JsonParser.parseString(raw).asJsonObject

    if (response["success"]?.isJsonPrimitive != true || !response["success"].asJsonPrimitive.isBoolean ||
        !response.has("errorCode") || !response.has("error") || !response.has("moreInfo") || !response.has("result")) {
        System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.")
        exitProcess(1)
    }

    if (response["success"]?.asBoolean != true) {
        System.err.println("ناموفق. کد ${response["errorCode"]}: ${response["error"]}، جزئیات: ${response["moreInfo"]}")
        exitProcess(1)
    }

    val result = response.getAsJsonObject("result")
    println("شناسه گروه: ${result["groupId"].asString}")

    for (item in result.getAsJsonArray("errors")) {
        val row = item.asJsonObject
        println("ردیف ${row["index"].asString}: ${row["title"].asString} — ${row["problems"]}")
    }

    if (result.getAsJsonArray("errors").size() != 0) {
        System.err.println("بعضی مخاطبان پذیرفته نشدند.")
        exitProcess(1)
    }
}
// docs:end
