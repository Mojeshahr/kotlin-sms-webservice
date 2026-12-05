// SendTokenSingleConcatParam با GET - مقدارهای قالب در رشته p داخل نشانی.
// مقدار اول برای {1} و مقدار دوم برای {2} است.
//
// برای آزمایش دستی مناسب است، برای محیط عملیاتی نه: در GET هم کلید حساب و هم
// مقدار رمز یک‌بارمصرف داخل نشانی می‌نشینند و در لاگ وب‌سرور و هدر Referer
// ثبت می‌شوند. واریانت POST را بردارید.
//
// این مجموعه برای کاتلین سمت سرور است. کلاینت HTTP از خود JDK می‌آید و تنها
// وابستگی‌اش Gson است. برای اندروید examples/v3 را بردارید؛ بسته java.net.http
// روی اندروید وجود ندارد.
//
//   ./lib/get-jars.sh
//   PAYAM_RESAN_API_KEY=... ./run.sh examples/v3-jvm/send-token-single-concat-param-get.kt

// docs:start
import com.google.gson.JsonParser
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.time.Duration
import kotlin.system.exitProcess

fun encode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8)

fun main() {
    val query = "ApiKey=" + encode(System.getenv("PAYAM_RESAN_API_KEY")) +
        "&TemplateKey=" + encode("postcode") +
        "&Destination=" + encode("9121112222") +
        "&p=" + encode("BARCODE-AAA;شیراز")

    val request = HttpRequest.newBuilder()
        .header("source-app", "fsc-kotlin")
        .uri(URI.create("https://www.payam-resan.com/api/V3/SendTokenSingleConcatParam?$query"))
        .timeout(Duration.ofSeconds(30))
        .GET()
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

    for (item in response.getAsJsonArray("Result")) {
        val message = item.asJsonObject
        val finalText = if (message["FinalText"].isJsonNull) "" else message["FinalText"].asString
        println("شناسه ${message["Id"]}، متن نهایی: $finalText")
    }
}
// docs:end
