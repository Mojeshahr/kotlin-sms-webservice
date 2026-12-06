<div align="center">

<a href="https://payam-resan.com">
  <img src=".github/assets/logo.svg" width="64" height="64" alt="Payam Resan">
</a>

<h1>Kotlin examples for the Payam Resan SMS web service</h1>

Talk to the <a href="https://payam-resan.com"><b>Payam Resan SMS panel</b></a> from Kotlin<br>
One runnable file per API method, for Android and for the server

[![API](https://img.shields.io/badge/API-V4-0a7cbd)](https://payam-resan.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.8%2B-7f52ff)](https://kotlinlang.org)
[![Dependency](https://img.shields.io/badge/dependency-one%20per%20set-2ea44f)](#why-two-sets-of-examples)
[![License](https://img.shields.io/badge/license-MIT-6e7781)](LICENSE)

<a href="README.md">فارسی</a> · <b>English</b>

</div>

<sub>Looking for another language? The same examples exist for the others at
[github.com/Mojeshahr](https://github.com/Mojeshahr).</sub>

---

## Quick start

**V4 is recommended for new integrations.** V3 remains available for compatibility and reference.

Use Kotlin 1.8 or later and JDK 11 or later for desktop and server runs.
Android examples need only OkHttp; server examples need only Gson.

```bash
git clone https://github.com/Mojeshahr/kotlin-sms-webservice.git
cd kotlin-sms-webservice

./lib/get-jars.sh

export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
export PAYAM_RESAN_SENDER='30004040'

./run.sh examples/v4-jvm/get-account-info.kt
```

Start with [get-account-info.kt](examples/v4-jvm/get-account-info.kt): it sends nothing
and reports credit and the sender lines allowed for your key. [run.sh](run.sh) compiles
one file and runs it with the Kotlin runner. No example depends on that script.

For templates, set `PAYAM_RESAN_TEMPLATE_KEY` to an approved key from `GetToken`.
Set `PAYAM_RESAN_GROUP_ID` to an existing phonebook group id for contact changes,
and `PAYAM_RESAN_CAMPAIGN_ID` to a campaign id for reports or finalization.
Settings are listed in [.env.example](.env.example). Adapt sample recipients and values
before production use: phonebook operations change account data, and sending or
finalizing can send messages and spend credit.

---

## V4 examples — recommended version

All 26 operations have a standalone example for each platform. Production base URL:

```text
https://www.payam-resan.com/uapi/v4
```

| Method and path | HTTP | Android | Server | What it does |
|---|---|---|---|---|
| `/GetAccountInfo` | `POST` | [get-account-info.kt](examples/v4/get-account-info.kt) | [get-account-info.kt](examples/v4-jvm/get-account-info.kt) | Balance and allowed sender lines |
| `/Send` | `POST` | [send.kt](examples/v4/send.kt) | [send.kt](examples/v4-jvm/send.kt) | One text to recipients with tracking ids |
| `/SendBulk` | `POST` | [send-bulk.kt](examples/v4/send-bulk.kt) | [send-bulk.kt](examples/v4-jvm/send-bulk.kt) | One text to many recipients |
| `/SendMultiple` | `POST` | [send-multiple.kt](examples/v4/send-multiple.kt) | [send-multiple.kt](examples/v4-jvm/send-multiple.kt) | A different text per recipient |
| `/SendOtp` | `POST` | [send-otp.kt](examples/v4/send-otp.kt) | [send-otp.kt](examples/v4-jvm/send-otp.kt) | A 4–8 digit SMS code without a dedicated template |
| `/SendVoiceOtp` | `POST` | [send-voice-otp.kt](examples/v4/send-voice-otp.kt) | [send-voice-otp.kt](examples/v4-jvm/send-voice-otp.kt) | A 4–8 digit code by voice; also accepts landlines |
| `/SendTokenMulti` | `POST` | [send-token-multi.kt](examples/v4/send-token-multi.kt) | [send-token-multi.kt](examples/v4-jvm/send-token-multi.kt) | One approved template to several recipients |
| `/SendTokenSingle` | `POST` | [send-token-single.kt](examples/v4/send-token-single.kt) | [send-token-single.kt](examples/v4-jvm/send-token-single.kt) | A template with individual parameters |
| `/SendTokenSingle` | `GET` | [send-token-single-get.kt](examples/v4/send-token-single-get.kt) | [send-token-single-get.kt](examples/v4-jvm/send-token-single-get.kt) | The same, with query parameters |
| `/SendTokenSingleConcatParam` | `POST` | [send-token-single-concat-param.kt](examples/v4/send-token-single-concat-param.kt) | [send-token-single-concat-param.kt](examples/v4-jvm/send-token-single-concat-param.kt) | A template with semicolon-separated parameters |
| `/SendTokenSingleConcatParam` | `GET` | [send-token-single-concat-param-get.kt](examples/v4/send-token-single-concat-param-get.kt) | [send-token-single-concat-param-get.kt](examples/v4-jvm/send-token-single-concat-param-get.kt) | The same, with query parameters |
| `/GetToken` | `POST` | [get-token.kt](examples/v4/get-token.kt) | [get-token.kt](examples/v4-jvm/get-token.kt) | Templates and approval statuses; does not generate a login token |
| `/StatusById` | `POST` | [status-by-id.kt](examples/v4/status-by-id.kt) | [status-by-id.kt](examples/v4-jvm/status-by-id.kt) | Delivery status by message ids |
| `/StatusByUserTraceId` | `POST` | [status-by-user-trace-id.kt](examples/v4/status-by-user-trace-id.kt) | [status-by-user-trace-id.kt](examples/v4-jvm/status-by-user-trace-id.kt) | Delivery status by your tracking ids |
| `/GetInbox` | `POST` | [get-inbox.kt](examples/v4/get-inbox.kt) | [get-inbox.kt](examples/v4-jvm/get-inbox.kt) | Unread messages; returned messages are marked read |
| `/phonebook/groups` | `POST` | [phonebook-groups.kt](examples/v4/phonebook-groups.kt) | [phonebook-groups.kt](examples/v4-jvm/phonebook-groups.kt) | List phonebook groups |
| `/phonebook/group` | `POST` | [phonebook-group.kt](examples/v4/phonebook-group.kt) | [phonebook-group.kt](examples/v4-jvm/phonebook-group.kt) | Create a group |
| `/phonebook/group-with-contacts` | `POST` | [phonebook-group-with-contacts.kt](examples/v4/phonebook-group-with-contacts.kt) | [phonebook-group-with-contacts.kt](examples/v4-jvm/phonebook-group-with-contacts.kt) | Create a group with contacts |
| `/phonebook/contacts` | `POST` | [phonebook-contacts.kt](examples/v4/phonebook-contacts.kt) | [phonebook-contacts.kt](examples/v4-jvm/phonebook-contacts.kt) | Add or update group contacts |
| `/phonebook/contacts/remove` | `POST` | [phonebook-contacts-remove.kt](examples/v4/phonebook-contacts-remove.kt) | [phonebook-contacts-remove.kt](examples/v4-jvm/phonebook-contacts-remove.kt) | Remove group contacts |
| `/campaign/draft` | `POST` | [campaign-draft.kt](examples/v4/campaign-draft.kt) | [campaign-draft.kt](examples/v4-jvm/campaign-draft.kt) | Create a draft and cost estimate without sending |
| `/campaign/draft/finalize` | `POST` | [campaign-draft-finalize.kt](examples/v4/campaign-draft-finalize.kt) | [campaign-draft-finalize.kt](examples/v4-jvm/campaign-draft-finalize.kt) | Finalize a draft for sending |
| `/campaign/submit` | `POST` | [campaign-submit.kt](examples/v4/campaign-submit.kt) | [campaign-submit.kt](examples/v4-jvm/campaign-submit.kt) | Create and finalize a campaign in one request |
| `/campaign/get` | `POST` | [campaign-get.kt](examples/v4/campaign-get.kt) | [campaign-get.kt](examples/v4-jvm/campaign-get.kt) | Campaign progress and costs |
| `/campaign/search` | `POST` | [campaign-search.kt](examples/v4/campaign-search.kt) | [campaign-search.kt](examples/v4-jvm/campaign-search.kt) | Search campaigns, one page at a time |
| `/campaign/recipients` | `POST` | [campaign-recipients.kt](examples/v4/campaign-recipients.kt) | [campaign-recipients.kt](examples/v4-jvm/campaign-recipients.kt) | Campaign recipients and their statuses, one page at a time |

In V4, `Send` and `SendBulk` both use POST and the same request and response schemas.
Both accept multiple recipients with individual tracking ids. Do not apply V3's
GET-versus-POST distinction to these V4 paths.

### V4 requests and responses

POST JSON uses `apiKey`, `templateKey`, `destination`, and `p1`–`p10` or `p`.
The two GET variants use `ApiKey`, `TemplateKey`, `Destination`, and `P1`–`P10`
or `P`. Prefer POST to keep keys and template values out of URLs. Concatenated
parameters use `;` in placeholder order.

Every example sends the optional `source-app: fsc-kotlin` header. It identifies the
calling application in request logs and does not replace the API key. POST bodies
use `application/json; charset=utf-8`.

HTTP `200` alone does not mean success. Validate the JSON envelope, then read
`success`; errors are in `errorCode`, `error` and `moreInfo`, and the payload is
in `result`. HTTP `429` and other HTTP errors may lack that envelope. API error
`20` (`OtpApiLimitReached`) means the account's daily or nightly OTP quota is
exhausted; it differs from HTTP `429` request throttling.

**Keep message, tracking, group and campaign ids as strings**, including the
`ids` and `userTraceIds` arrays. Phone numbers use `Long`; mobile numbers have
no leading zero, such as `9121112222` or `989121112222`. `SendVoiceOtp` also
accepts landlines. V4 amounts are in rials.

`SendOtp` and `SendVoiceOtp` accept a 4–8 digit code without a dedicated
template. `GetToken` lists templates; it does not generate a login token.
Template status values are `1` pending, `2` approved, `3` rejected and `4`
permanently rejected. Only `2` is sendable.

Send a unique `userTraceId` where supported. After a timeout or uncertain outcome,
check `StatusByUserTraceId` before resending. The two single-template methods have
no tracking-id input; use `SendTokenMulti` with one recipient when tracking is
needed. Poll delivery status a few minutes apart and branch on `statusCode`;
`0`, `1`, `2`, `3` and `10` are still in flight.

### Phonebook, inbox and campaigns

Contacts are matched by `mobile`. `phonebook/contacts` adds a new number or
updates an existing number's details. To replace the number itself, add the new
contact and check success before removing the old one. Inspect row-level
`errors`: a successful envelope does not prove every row was accepted.
`phonebook/groups` returns group metadata and counts; the specification has no
endpoint that lists individual contact details.

`GetInbox` returns unread messages and marks returned messages as read.
Persist them in a scheduled server job. The V4 inbox sender field is `from`.

Timestamps use Tehran local time (`UTC+03:30`) without `Z` or an offset:
`YYYY-MM-DDTHH:mm:ss`, with optional fractional seconds. Inbox `time` uses
`yyyy-MM-dd HH:mm:ss`. For campaign requests, `sendTime: null` means send immediately.

`campaign/draft` creates a draft and cost estimate without sending.
A failed draft finalization retains the draft; a failed `campaign/submit`
deletes it. Campaign search and recipients use `page: 1` through `totalPages`,
with `items` and `totalCount`; the server sets page size. Wait for
`recipientsSeeded: true` in the campaign report before requesting recipients.

Campaign recipient statuses have a separate code table from delivery statuses.
`reducedCredit` is deducted credit minus refunded credit. `createdAt` is creation
time, not `sendTime`. Do not infer immediate sending from a response with
`scheduledAt: null`; check campaign status. Completed processing does not prove
every recipient received the message; inspect recipient statuses. Search lists
API-created campaigns, not necessarily every campaign in the account panel.

### V4 checks without production sends

Copy the selected example and change only its base URL to:

```text
https://www.payam-resan.com/uapi/v4/sandbox
```

Export its required environment variables, then run the copy with [run.sh](run.sh).
The sandbox sends no real messages and spends no credit. `SendMultiple` is not
supported there; HTTP `404` or `405` is not a passing test. Unsuccessful HTTP
responses or invalid envelopes also fail the check. Sandbox success does not
verify the production key, permissions or delivery.

---

## Why two sets of examples

| | [examples/v4/](examples/v4/) Android | [examples/v4-jvm/](examples/v4-jvm/) server |
|---|---|---|
| HTTP | OkHttp | `java.net.http` from the JDK |
| JSON | `org.json`, part of Android | Gson |
| Dependency | One, OkHttp | One, Gson |

`java.net.http` does not exist on Android and is absent from
[Google's desugaring list](https://developer.android.com/studio/write/java11-minimal-support-table).
The JDK does not include `org.json`. The V3 sets use the same platform split.

### Android and the account key

Never put the key in an APK, `BuildConfig`, resources or a native library:
it can be extracted. The app should ask your backend to send a message; your
backend authorizes the recipient and calls the service with its own key.
Android examples show the OkHttp request shape and take a key parameter; this
does not mean a production app should receive the key. Their `main` functions
are only desktop launchers.

The functions block and must run off the main thread. In a project with coroutines:

```kotlin
suspend fun getAccountInfoAsync(apiKey: String) = withContext(Dispatchers.IO) {
    getAccountInfo(apiKey)
}
```

## Using the examples in your own project

Each file is independent. Copy it and declare the dependency for your platform in Gradle:

```kotlin
// Android
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// Server
implementation("com.google.code.gson:gson:2.11.0")
```

Retrofit projects already have OkHttp on the classpath. If you use Ktor Client
or kotlinx.serialization, keep the payload and `success` check and replace the
transport with your existing library. Compile one example at a time: they declare
their own `main` functions and constants with matching names.

---

## V3 examples — compatibility and reference

V3 production base URL: `https://www.payam-resan.com/api/V3`.
Requests use `ApiKey`; responses use `Success`, `ErrorCode`, `Error` and `Result`.
All 13 operations document `200`, `429` and `default` responses; HTTP errors may
lack the usual envelope.

| Method | Android | Server | What it does |
|---|---|---|---|
| `AccountInfo` | [account-info.kt](examples/v3/account-info.kt) | [account-info.kt](examples/v3-jvm/account-info.kt) | Credit and active lines |
| `Send` | [send.kt](examples/v3/send.kt) | [send.kt](examples/v3-jvm/send.kt) | Simple send over `GET` |
| `SendBulk` | [send-bulk.kt](examples/v3/send-bulk.kt) | [send-bulk.kt](examples/v3-jvm/send-bulk.kt) | One text to many recipients, with tracking ids |
| `SendMultiple` | [send-multiple.kt](examples/v3/send-multiple.kt) | [send-multiple.kt](examples/v3-jvm/send-multiple.kt) | A separate text per recipient |
| `TokenList` | [token-list.kt](examples/v3/token-list.kt) | [token-list.kt](examples/v3-jvm/token-list.kt) | The account's templates |
| `SendTokenSingle` | [send-token-single.kt](examples/v3/send-token-single.kt) | [send-token-single.kt](examples/v3-jvm/send-token-single.kt) | Send a template to one number |
| `SendTokenSingle` | [send-token-single-get.kt](examples/v3/send-token-single-get.kt) | [send-token-single-get.kt](examples/v3-jvm/send-token-single-get.kt) | The same, over `GET` |
| `SendTokenSingleConcatParam` | [send-token-single-concat-param.kt](examples/v3/send-token-single-concat-param.kt) | [send-token-single-concat-param.kt](examples/v3-jvm/send-token-single-concat-param.kt) | Template values in one semicolon-separated `p` string |
| `SendTokenSingleConcatParam` | [send-token-single-concat-param-get.kt](examples/v3/send-token-single-concat-param-get.kt) | [send-token-single-concat-param-get.kt](examples/v3-jvm/send-token-single-concat-param-get.kt) | The same, over `GET` |
| `SendTokenMulti` | [send-token-multi.kt](examples/v3/send-token-multi.kt) | [send-token-multi.kt](examples/v3-jvm/send-token-multi.kt) | One template, many recipients |
| `StatusById` | [status-by-id.kt](examples/v3/status-by-id.kt) | [status-by-id.kt](examples/v3-jvm/status-by-id.kt) | Status by the service's id |
| `StatusByUserTraceId` | [status-by-user-trace-id.kt](examples/v3/status-by-user-trace-id.kt) | [status-by-user-trace-id.kt](examples/v3-jvm/status-by-user-trace-id.kt) | Status by your own id |
| `GetInbox` | [get-inbox.kt](examples/v3/get-inbox.kt) | [get-inbox.kt](examples/v3-jvm/get-inbox.kt) | Messages people sent to your lines |

`SendTokenSingleConcatParam` puts values in one `p` string, separated by `;`
in placeholder order. The example uses `BARCODE-AAA;شیراز` for `postcode`.
`FinalText` can be null and the returned `UserTraceId` is nullable and determined
by the service; this method has no tracking-id input.

V3 numbers and ids use `Long`. `SendBulk`, `SendMultiple` and `SendTokenMulti`
accept at most 99 recipients per request. Prefer POST for production and supply
`UserTraceId` where supported. GET query values are encoded once by OkHttp or
`URLEncoder`; do not pre-encode the text.
`GetInbox` retrieves the entire current inbox and permanently removes returned
messages. Persist them in a scheduled server job. V3 spells the sender field `Form`.

For sandbox checks, change the base URL to
`https://www.payam-resan.com/api/V3SandBox`. Sandbox `TokenList` returns invented
templates, not the account's real templates. Sandbox success does not verify a
production key.

---

## Key safety

The key is a secret. On a server, keep it in environment variables or an untracked
`.env` file. Never ship it in browser code or a mobile app. Prefer POST; GET places
keys and template values in URLs and logs. If a key leaks, revoke it in the panel
and issue a replacement.

## Layout

| Path | What it holds |
|---|---|
| [examples/v4/](examples/v4/) | 26 standalone Android examples; recommended version |
| [examples/v4-jvm/](examples/v4-jvm/) | The same 26 operations for server Kotlin |
| [examples/v3/](examples/v3/) | 13 Android examples for compatibility |
| [examples/v3-jvm/](examples/v3-jvm/) | The same 13 operations for server Kotlin |
| [lib/get-jars.sh](lib/get-jars.sh) | Fetches dependencies for desktop runs |
| [run.sh](run.sh) | Compiles and runs a single file |
| [.env.example](.env.example) | Environment variable template |

Versioned directories keep V4 and V3 separate; each file runs on its own.

## Documentation and support

The full guide to the web service is at
[docs.payam-resan.com](https://docs.payam-resan.com), and the machine-readable
OpenAPI description is in
[sms-webservice-spec](https://github.com/Mojeshahr/sms-webservice-spec).

Question or bug? [Open an issue](https://github.com/Mojeshahr/kotlin-sms-webservice/issues)
or contact [support](https://payam-resan.com).

## License

Released under the MIT license. Full text in [`LICENSE`](LICENSE).

<br>
<div align="center">
  <sub>
    <img src=".github/assets/logo.svg" width="16" height="16" alt="" align="top">
    &nbsp;<b>Payam Resan SMS Panel - Moje Shahr</b>&nbsp;
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset=".github/assets/mojeshahr-dark.svg">
      <img src=".github/assets/mojeshahr-light.svg" width="16" height="16" alt="" align="top">
    </picture>
  </sub>
  <br>
  <sub>
    <a href="https://payam-resan.com">payam-resan.com</a>
    &nbsp;·&nbsp;
    <a href="https://mojeshahr.ir">mojeshahr.ir</a>
  </sub>
</div>
