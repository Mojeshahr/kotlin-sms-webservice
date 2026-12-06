// StatusByUserTraceId (V4) - وضعیت تحویل با شناسه پیگیری.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/status-by-user-trace-id.kt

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

val PENDING = setOf(0, 1, 2, 3, 10)

fun main() {
    val apiKey = requireNotNull(System.getenv("PAYAM_RESAN_API_KEY")) { "PAYAM_RESAN_API_KEY تعریف نشده است." }

    val userTraceIds = JsonArray().apply {
        add("1001")
        add("1002")
    }

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        add("userTraceIds", userTraceIds)
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/StatusByUserTraceId"))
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

    for (item in response.getAsJsonArray("result")) {
        val message = item.asJsonObject
        if (message["statusCode"].asInt == 8) {
            println("${message["userTraceId"]}: ثبت نشده")
            continue
        }
        val again = if (message["statusCode"].asInt in PENDING) " (بعداً دوباره بپرسید)" else ""
        println("${message["userTraceId"]}: ${message["status"].asString}$again")
        if (!message["rejectionReason"].isJsonNull) {
            println("دلیل رد: ${message["rejectionReason"].asString}")
        }
    }
}
// docs:end
