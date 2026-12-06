// campaign/draft/finalize (V4) - نهایی‌سازی پیش‌نویس برای ارسال.
//
// خطای نهایی‌سازی، پیش‌نویس را نگه می‌دارد.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/campaign-draft-finalize.kt

// docs:start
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
    val campaignId = requireNotNull(System.getenv("PAYAM_RESAN_CAMPAIGN_ID")) { "PAYAM_RESAN_CAMPAIGN_ID تعریف نشده است." }

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        addProperty("campaignId", campaignId)
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/campaign/draft/finalize"))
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
