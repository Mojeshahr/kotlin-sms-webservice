// SendTokenSingleConcatParam (V4) - ارسال قالب با پارامترهای جداشده با نقطه‌ویرگول.
//
// مقدارها در p با ; و به ترتیب شماره جای‌گاه هستند؛ مثلاً 123456;علی.
// این متد شناسه پیگیری ورودی ندارد؛ برای پیگیری، SendTokenMulti را با یک گیرنده به کار ببرید.
//
// این مجموعه برای سرور است؛ HTTP از JDK 11+ و تنها وابستگی Gson است.
// برای اندروید examples/v4 را بردارید؛ java.net.http در اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   ./run.sh examples/v4-jvm/send-token-single-concat-param.kt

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
    val templateKey = System.getenv("PAYAM_RESAN_TEMPLATE_KEY") ?: "verifycode"

    val payload = JsonObject().apply {
        addProperty("apiKey", apiKey)
        addProperty("templateKey", templateKey)
        addProperty("destination", 9121112222L)
        addProperty("p", "123456")
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendTokenSingleConcatParam"))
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
