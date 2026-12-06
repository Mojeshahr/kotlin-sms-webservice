# Working with this repository

You are looking at runnable Kotlin examples for the **Payam Resan** SMS web
service (`www.payam-resan.com`, V4 recommended; V3 for compatibility), an Iranian SMS provider. Someone is
probably asking you to add SMS to an Android app or a Kotlin server.

The first decision is which of the two example sets applies. Get that wrong and
the code will not even compile.

## Rule 1: two sets, and they are not interchangeable

| | `examples/v4/` | `examples/v4-jvm/` |
|---|---|---|
| For | Android | server — Ktor, Spring Boot, plain JVM |
| HTTP | OkHttp | `java.net.http` |
| JSON | `org.json` | Gson |
| Key | a function parameter | `System.getenv(...)` |

The split is forced by a fact, not a preference. **`java.net.http` does not
exist on Android** — it is a JDK 11 API the Android SDK does not ship, and it is
not on Google's desugaring list either, so a server file will not compile for an
app. The reverse is also true: `org.json` is part of Android and absent from the
JDK.

Do not try to merge them, and do not "modernise" an Android example by swapping
in `java.net.http`.

The V3 compatibility sets (`examples/v3/` and `examples/v3-jvm/`) use the same platform split.

Each set takes exactly one dependency — OkHttp on Android, Gson on the server.
If the project already has Retrofit, OkHttp is already on the classpath. If it
uses Ktor Client or `kotlinx.serialization`, keep the payload and the `success` (V4) or `Success` (V3)
check and replace only the transport.

## Rule 2: on Android, the key must not ship in the app

Any string in an APK can be extracted, and whoever extracts it sends SMS on the
user's credit. Not in code, not in `BuildConfig`, not in `strings.xml`, not in
an `.so`. Obfuscation does not help; the string still exists at runtime.

**The call belongs on the user's own backend.** The app asks their server "send
a code to this user", the server decides and calls this service with its own
key. That is why the Android functions take the key as a parameter:

```kotlin
fun sendBulk(apiKey: String, sender: Long)
```

An Android app must not receive the service key. The `fun main` below `docs:end`
exists only for desktop checks. In production the app calls its own backend,
and that backend keeps the key and calls the service.

For a one-time password this matters more, not less: the app must not get to
choose which code goes to which number.

## Rule 3: the functions block

Call one on the main thread and you get `NetworkOnMainThreadException`. Making
it a suspending function is two lines:

```kotlin
suspend fun getAccountInfoAsync(apiKey: String) = withContext(Dispatchers.IO) {
    getAccountInfo(apiKey)
}
```

That needs `kotlinx-coroutines`, which every current Android project already
has. It is left out of the examples so each file works with one dependency.

## Rule 4: check the response envelope

All V4 and V3 operations document `200`, `429` and `default` responses. HTTP 200
alone does not prove success; HTTP errors may lack the normal JSON envelope.
V4 uses `success`, `errorCode`, `error`, `moreInfo` and `result`. V3 uses
`Success`, `ErrorCode`, `Error` and `Result`. Validate the envelope before reading it.

Android, with opt-accessors so the error path cannot itself throw:

```kotlin
check(response.optBoolean("success")) {
    "ناموفق. کد ${response.opt("errorCode")}: ${response.optString("error")}"
}
```

Server, safe-called and printing the raw elements:

```kotlin
if (response["success"]?.asBoolean != true) {
    System.err.println("ناموفق. کد ${response["errorCode"]}: ${response["error"]}")
    exitProcess(1)
}
```

Read the error out of the JSON element rather than calling `asString` on it. A
body that is not the usual envelope then prints something readable instead of
throwing on the error path, which is the worst possible place to throw.

Field reads on the success path are strict on purpose — `getString`, `asInt` —
so a malformed success body fails loudly rather than silently.

## Rule 5: V4 ids are strings; phone numbers are `Long`

V4 message, tracking, group and campaign ids are strings, including status-request
arrays. Do not convert them to numbers. V3 ids remain `Long`.

`9121112222` overflows `Int`:

```kotlin
addProperty("destination", 9121112222L)
```

Read V4 ids as strings or raw elements; read V3 ids as raw elements, never `.asInt`.
Use `asInt` only for documented integer status codes.

## Rule 6: pick the right method

| The user wants | Use | File |
|---|---|---|
| one text to many people | `SendBulk` | `send-bulk.kt` |
| a different text per person | `SendMultiple` | `send-multiple.kt` |
| a template with semicolon parameters | `SendTokenSingleConcatParam` | `send-token-single-concat-param` example |
| a one-time password or code | `SendOtp` or `SendVoiceOtp` | `send-otp.kt`, `send-voice-otp.kt` |
| a template to many people | `SendTokenMulti` | `send-token-multi.kt` |
| delivery status | `StatusByUserTraceId` | `status-by-user-trace-id.kt` |
| balance and sender lines | `GetAccountInfo` | `get-account-info.kt` |

V4 `SendOtp` and `SendVoiceOtp` send a 4–8 digit code without a dedicated template.
For an approved template, use `SendTokenSingle` or `SendTokenMulti`. `get-token.kt`
lists templates: status `2` is approved, `1` pending, `3` rejected, `4` permanently
rejected. Only `2` is sendable. V3 uses `TokenList` and has statuses `1`, `2`, `3`.

V4 `Send` and `SendBulk` both use POST and identical request and response schemas.
The full V4 and V3 operation tables are in the READMEs.

**Use the POST variant for OTP**, never `send-token-single-get.kt`. In the GET
form both the key and the code land in the URL and the web server log.

## Rule 7: encode the query exactly once

The server set has `URLEncoder.encode(value, StandardCharsets.UTF_8)`; the
Android set uses OkHttp's `addQueryParameter`. Both encode exactly once.
Pre-encode as well and the message arrives full of `%D8` sequences.

V4 POST fields use camelCase (`apiKey`, `templateKey`, `destination`, `p1`–`p10`, `p`).
The two GET variants use `ApiKey`, `TemplateKey`, `Destination`, `P1`–`P10`, `P`.
All requests include the optional `source-app: fsc-kotlin` header.

POST bodies carry `application/json; charset=utf-8` in both sets.

## Rule 8: phone numbers have no leading zero

The service wants `9121112222` or `989121112222`. Users type `09121112222` or
`+989121112222`. Normalise before sending, or you get error `13`.

For V3, ninety-nine recipients per request is the ceiling for `SendBulk`,
`SendMultiple` and `SendTokenMulti`.

## Rule 9: send a tracking id where supported

Use a unique `userTraceId` string in V4 (`UserTraceId` as `Long` in V3).
After a timeout or uncertain outcome, check `StatusByUserTraceId` before resending.
`statusCode == 8` (`StatusCode` in V3) means the id was not found.
Both single-template methods have no tracking-id input; use `SendTokenMulti`
with one recipient when tracking is required. V3 `SendTokenSingle` returns null
for `UserTraceId`; the concat method's returned nullable value is set by the service.

## Rule 10: know which errors are worth retrying

V4 API error `20` is the account's daily/nightly OTP quota, separate from HTTP
`429` request throttling. Do not reuse the V3 error table for V4. After an
uncertain send outcome, check tracking status before resending.

For V3, these never succeed on retry — fix the cause; retrying only burns the rate limit
until the account hits error `20`:

`1`, `2`, `3`, `6`, `8`, `9`, `10`, `11`, `12`, `13`, `14`, `19`

`19` is an empty balance; `10` means the caller's IP is not on the account's
allowlist. Treat any unknown code the way you treat `100`: unclear outcome,
check with `StatusByUserTraceId` before resending.

## Rule 11: delivery status is a poll, not a callback

Status codes `0`, `1`, `2`, `3` and `10` mean still in flight — query again
later, and not more often than every few minutes or you will hit error `20`.
Everything else is final. Branch on V4 `statusCode` (V3 `StatusCode`), never on the status text,
which is Persian prose meant for humans and can change.

## Rule 12: `GetInbox` consumes what it returns

V4 `GetInbox` retrieves unread messages and marks returned messages as read.
V3 retrieves the entire current inbox and permanently removes returned messages.
Persist messages in a scheduled server job, never in an Activity or request handler.
V4 spells the sender field `from`; V3 spells it `Form`.

## Running an example from this repo

```bash
./lib/get-jars.sh
export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
export PAYAM_RESAN_SENDER='30004040'
./run.sh examples/v4-jvm/get-account-info.kt
```

`get-jars.sh` fetches OkHttp, Okio, Gson and org.json into `lib/`; `run.sh`
compiles one file and runs it. Compile **one file at a time** — each declares
its own top-level `main`, and several declare their own `JSON` or `PENDING`,
which collide in a single compilation unit.

The org.json jar is only there so the Android examples can be tried on a desktop
JVM. A real Android app does not need it.

## Testing without spending credit

For V4, copy the example and replace the base URL with
`https://www.payam-resan.com/uapi/v4/sandbox`. `SendMultiple` is unavailable there.
No message is sent and no credit is spent. HTTP 404/405 or an invalid envelope
is a failed check.

For V3, replace `V3` with `V3SandBox`. Sandbox `TokenList` returns invented templates.
Sandbox data is simulated; success proves nothing about the production key.

## V4 phonebook and campaigns

Contacts are matched by `mobile`; inspect row-level `errors`. Group listings do
not include individual contact details. All amounts are in rials. Timestamps are
Tehran local time (UTC+03:30), without Z or an offset. In campaign requests,
`sendTime: null` means immediate sending.
Drafting does not send. Failed finalization keeps the draft; failed submit deletes
it. Read campaign recipients only after `recipientsSeeded: true`. Pages start at
1 and stop at `totalPages`. Campaign recipient statuses have a separate code table.

## Where the authoritative answers are

- Method reference and error tables: <https://docs.payam-resan.com>
- Machine-readable OpenAPI: <https://github.com/Mojeshahr/sms-webservice-spec>

If the spec and these examples ever disagree, the spec wins — report it as a bug
rather than guessing.
