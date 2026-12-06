// SendTokenMulti (V4) - یک قالب تأییدشده برای چند گیرنده.
//
// آرایه parameters به ترتیب جای‌گاه‌های {1}، {2} و ... است.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/send-token-multi.kt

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
    val templateKey = System.getenv("PAYAM_RESAN_TEMPLATE_KEY") ?: "verifycode"

    val recipients = JsonArray().apply {
        add(JsonObject().apply {
            addProperty("destination", 9121112222L)
            addProperty("userTraceId", "1001")
            add("parameters", JsonArray().apply {
                add("123456")
            })
        })
        add(JsonObject().apply {
            addProperty("destination", 9121113333L)
            addProperty("userTraceId", "1002")
            add("parameters", JsonArray().apply {
                add("654321")
            })
        })
    }

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        addProperty("templateKey", templateKey)
        add("recipients", recipients)
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendTokenMulti"))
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
        println("${message["userTraceId"]} => شناسه ${message["id"].asString}")
        println("پارت: ${message["parts"]}، هزینه: ${message["credit"]} ریال")
        println("خط: ${message["sender"]}، متن نهایی: ${if (message["finalText"].isJsonNull) "" else message["finalText"].asString}")
    }
}
// docs:end
