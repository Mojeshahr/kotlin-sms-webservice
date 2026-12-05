// SendTokenSingleConcatParam - مقدارهای قالب با جداکننده ; در رشته p.
// مقدار اول برای {1} و مقدار دوم برای {2} است.
//
// مسیر معمول رمز یک‌بارمصرف. خط فرستنده ورودی ندارد؛ سامانه آن را از روی خود
// قالب برمی‌دارد. همین واریانت POST را به کار ببرید، نه GET: در GET هم کلید
// حساب و هم خود رمز داخل نشانی و لاگ وب‌سرور می‌نشینند.
//
// این مجموعه برای کاتلین سمت سرور است. کلاینت HTTP از خود JDK می‌آید و تنها
// وابستگی‌اش Gson است. برای اندروید examples/v3 را بردارید؛ بسته java.net.http
// روی اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   PAYAM_RESAN_API_KEY=... ./run.sh examples/v3-jvm/send-token-single-concat-param.kt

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
    val payload = JsonObject().apply {
        addProperty("ApiKey", System.getenv("PAYAM_RESAN_API_KEY"))
        addProperty("TemplateKey", "postcode")
        addProperty("Destination", 9121112222L)
        addProperty("p", "BARCODE-AAA;شیراز")
    }

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/api/V3/SendTokenSingleConcatParam"))
        .header("Content-Type", "application/json; charset=utf-8")
        .timeout(Duration.ofSeconds(30))
        .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
        .build()

    val raw = HttpClient.newHttpClient()
        .send(request, HttpResponse.BodyHandlers.ofString())
        .body()

    val response = JsonParser.parseString(raw).asJsonObject

    if (response["Success"]?.isJsonPrimitive != true || !response["Success"].asJsonPrimitive.isBoolean) {
        System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.")
        exitProcess(1)
    }

    if (response["Success"]?.asBoolean != true) {
        System.err.println("ناموفق. کد ${response["ErrorCode"]}: ${response["Error"]}")
        exitProcess(1)
    }

    // این متد در ورودی UserTraceId ندارد؛ فیلد پاسخ UserTraceId nullable است و مقدارش را سرویس تعیین می‌کند. اگر شناسه
    // پی‌گیری لازم دارید، SendTokenMulti را حتی برای یک گیرنده هم می‌شود به کار برد.
    for (item in response.getAsJsonArray("Result")) {
        val message = item.asJsonObject
        val finalText = if (message["FinalText"].isJsonNull) "" else message["FinalText"].asString
        println("شناسه ${message["Id"]} از خط ${message["Sender"]}")
        println("متن نهایی: $finalText")
    }
}
// docs:end
