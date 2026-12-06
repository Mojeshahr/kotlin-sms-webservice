// campaign/submit (V4) - ساخت و نهایی‌سازی کمپین در یک درخواست.
//
// sendTime برابر null یعنی فوری؛ زمان‌بندی با وقت تهران و بدون Z یا offset است.
// این درخواست می‌تواند پیام بفرستد؛ در صورت شکست، پیش‌نویس حذف می‌شود.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/campaign-submit.kt

// docs:start
import com.google.gson.JsonArray
import com.google.gson.JsonNull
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
    val sender = System.getenv("PAYAM_RESAN_SENDER").toLong()

    val recipients = JsonArray().apply {
        add(9121112222L)
    }

    val phoneBookGroupIds = JsonArray()

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        addProperty("title", "کمپین نمونه")
        addProperty("note", "نمونه اتصال Kotlin")
        addProperty("sender", sender)
        addProperty("text", "سفارش شما ثبت شد.")
        add("sendTime", JsonNull.INSTANCE)
        add("recipients", recipients)
        add("phoneBookGroupIds", phoneBookGroupIds)
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/campaign/submit"))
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
    println("کمپین: ${result["campaignId"].asString}")
    println("وضعیت: ${result["status"]} — ${result["statusTitle"].asString}")

    // زمان null در پاسخ، به‌تنهایی زمان ارسال را مشخص نمی‌کند؛ وضعیت را هم بررسی کنید.
    println("زمان ارسال: ${if (result["scheduledAt"].isJsonNull) "در پاسخ مشخص نشده" else result["scheduledAt"].asString}")
}
// docs:end
