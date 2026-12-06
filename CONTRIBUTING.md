# Contributing

Maintainer notes for this repository: the rules that keep the examples
consistent with the other language repositories and with the documentation site.

If you came here to integrate the service into your own project, read
`AGENTS.md` instead. This file is about changing the examples, not using them.

V4 is recommended for new integrations; V3 remains available for compatibility.

## Rule one: two sets, and they are not interchangeable

Kotlin is one language on two platforms with different libraries. The split is
forced, not stylistic:

| | `examples/v4` Android | `examples/v4-jvm` server |
|---|---|---|
| HTTP | OkHttp | `java.net.http` |
| JSON | `org.json` | Gson |
| dependency | one, OkHttp | one, Gson |

`java.net.http` is a JDK 11 API that Android does not ship and that Google's
desugaring list does not cover, so a server file will not compile for Android.
`org.json` is part of Android and absent from the JDK, so the reverse fails
too. Do not try to merge the two sets, and do not add a second dependency to
either: one library per set is the line. V3 keeps the same platform split.

`kotlinx-coroutines` is deliberately not a dependency. The functions block and
the README shows the two-line `withContext(Dispatchers.IO)` wrapper.

## Rule two: on Android the key is a parameter

An Android app has no environment variables, and a key shipped inside an APK
can be extracted. So the Android functions take `apiKey: String` and the header
of every file explains that production requests belong on the reader's own backend.
The app must not receive the service key.

The server set reads `PAYAM_RESAN_API_KEY` from the environment, like every
other repository in this organisation.

Whichever set you touch, the key never appears in the code.

## Rule three: the examples are the documentation

Each file carries `// docs:start` and `// docs:end`. The region between them is
lifted verbatim into the method's page on docs.payam-resan.com, so it is read by
people who have never seen this repository.

Two consequences:

- **Full-line comments are stripped** when the region is lifted. Anything the
  reader must see has to be code. The `success` (V4) or `Success` (V3) check is a `check` or an `if`,
  not a note.
- The file name matches the reference page slug exactly: `send-bulk.kt`,
  `status-by-user-trace-id.kt`. A path with two variants gets two files, the
  plain name for `POST` and a `-get` suffix for `GET`.

In the Android set, `fun main` sits **below** `docs:end` on purpose. It makes
the file runnable on a desktop for checking, while the documentation tab shows
only the function a reader would actually call.

The API reference is available at [docs.payam-resan.com](https://docs.payam-resan.com).

## Rule four: validate the response envelope

All operations document HTTP `200`, `429` and `default`. Check the envelope's
boolean `success` in V4 or `Success` in V3. HTTP errors may lack that envelope.
V4 also includes `errorCode`, `error`, `moreInfo` and `result`; validate their
presence before reading the result. Error paths must end non-zero.

Keep V4 ids as strings; V3 ids and all phone numbers use `Long`. Follow the
documented casing: V4 POST uses camelCase; template GET uses `ApiKey`,
`TemplateKey`, `Destination`, `P1`–`P10` or `P`. V3 preserves its own casing.
All requests include the optional `source-app: fsc-kotlin` header.

## Rule five: a version is a folder

A new service version means a new `examples/v<n>/` and `examples/v<n>-jvm/`. No
file inside an existing version folder is moved or renamed; older versions still
have users.

## Secrets

No key, no real phone number and no customer name goes into a file here, not
even a dead one. Example numbers are `9121112222` upward and the example key is
`123456-XXXXXXXXXXXXXXX`.

## Layout

| Path | What it holds |
|---|---|
| `examples/v4/` | one self-contained file per service operation, Android |
| `examples/v4-jvm/` | the same for server-side Kotlin |
| `examples/v3/` | V3 Android examples for compatibility |
| `examples/v3-jvm/` | V3 server examples for compatibility |
| `lib/get-jars.sh` | fetches the one dependency each set needs |
| `run.sh` | compiles and runs a single file |
| `.env.example` | the environment variables the server examples read |

## Before every commit

Compile every file **on its own**. They cannot be compiled together: each
declares its own top-level `main`, and several declare their own `JSON` or
`PENDING`, which collide in one compilation unit.

Fetch the existing dependencies with `./lib/get-jars.sh`, then compile one file
at a time with the jars from `lib/` on the compiler classpath.

For runtime checks, use temporary copies pointed at V4
`https://www.payam-resan.com/uapi/v4/sandbox` or V3
`https://www.payam-resan.com/api/V3SandBox`. Do not run send examples against
production as a verification step. V4 `SendMultiple` is unavailable in the
sandbox; HTTP 404/405 is not a passing check. Sandbox success does not validate
production credentials or delivery.

## Git

Semantic messages, `type(scope): subject`, with no explanatory body and no
attribution trailer. Commits here are authored as Payam Resan.
