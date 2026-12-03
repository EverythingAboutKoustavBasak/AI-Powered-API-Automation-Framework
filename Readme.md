# AI-Powered API Automation Framework

A **Java REST API test automation framework** (RestAssured + TestNG + Allure) with an
**AI layer written in Python** that uses **Google Gemini** to generate new TestNG test
classes from real API execution data.

The framework tests the public demo API **[JSONPlaceholder](https://jsonplaceholder.typicode.com)**,
so you can run it without any account or test server.

---

## Table of contents

1. [What this project does](#1-what-this-project-does)
2. [Tech stack](#2-tech-stack)
3. [Architecture](#3-architecture)
4. [Project structure](#4-project-structure)
5. [Prerequisites](#5-prerequisites)
6. [Setup – step by step](#6-setup--step-by-step)
7. [Running the Java API tests](#7-running-the-java-api-tests)
8. [Running the AI test generator](#8-running-the-ai-test-generator)
9. [How the Java framework works](#9-how-the-java-framework-works)
10. [How the AI layer works](#10-how-the-ai-layer-works)
11. [Customising the AI](#11-customising-the-ai)
12. [Known limitations](#12-known-limitations)
13. [Future scope](#13-future-scope)

---

## 1. What this project does

| Part | What it does |
|---|---|
| **Java API framework** | Sends HTTP requests (GET / POST / PUT / DELETE) through a layered client, validates status codes, headers, body fields and JSON schema, logs every request with a **correlation ID**, and produces **Allure** reports. Tests run in parallel. |
| **AI test generator (Python)** | Reads API execution data (endpoint, payload, expected status, response body, headers) from a JSON file, sends it to **Gemini** together with a **framework contract** (the real methods of this framework), and gets back a complete **TestNG test class** with positive, negative and corner-case tests that use this framework's own classes. |
| **Java ↔ Python bridge** | Java classes that write the input file, start the Python process, and read the AI result back into a Java test. |

---

## 2. Tech stack

**Java side**

| Tool | Version | Purpose |
|---|---|---|
| Java (JDK) | 15 or newer (tested on 21) | Language. `pom.xml` compiles with `release 15`. |
| Maven | 3.9+ (tested on 4.0.0-rc-3) | Build and test runner |
| RestAssured | 6.3.0 | HTTP client for API calls |
| RestAssured json-schema-validator | 6.0.0 | JSON schema validation |
| TestNG | 7.12.0 | Test framework, suites, parallel runs |
| Jackson Databind | 2.20.1 | JSON read/write (Java ↔ Python files) |
| Log4j2 | 2.26.1 | Logging with correlation IDs |
| Allure TestNG / Allure Maven | 2.32.0 / 2.17.0 | HTML test reports |

**Python side (`ai/`)**

| Tool | Purpose |
|---|---|
| Python 3.10+ (tested on 3.14) | Language for the AI layer |
| `google-genai` | Official Google Gemini SDK |
| `python-dotenv` | Loads the Gemini API key from `ai/.env` |
| Google Gemini (`gemini-3.5-flash-lite`) | The LLM that generates the tests |

---

## 3. Architecture

```
+------------------------------ JAVA (TestNG) ------------------------------+
| BaseTest            -> creates a correlationId (UUID) for every test       |
| Test class          -> ApiClient.get/post/put/delete + ResponseValidator   |
| AIInputWriter       -> Java Map -> Jackson -> ai/io/input.json             |
| AIProcessRunner     -> starts ai/.venv/Scripts/python.exe ai/runner.py     |
+-------------------------------------+-------------------------------------+
                                      |
                                      v
+------------------------------ PYTHON (ai/) -------------------------------+
| runner.py                     -> input_data = json.load(input.json)        |
|   services/ai_test_generator  -> generate_test(input_data)   CONNECTOR     |
|     +-- llm/prompt_builder    -> system prompt (rules + framework          |
|     |                            contract) + user prompt (API data) WHAT   |
|     +-- llm/llm_client        -> Gemini API call                     HOW   |
|     +-- llm/response_parser   -> blocks forbidden code, wraps result CLEAN |
| runner.py                     -> json.dump -> ai/io/output.json            |
+-------------------------------------+-------------------------------------+
                                      |
                                      v
+------------------------------ JAVA (TestNG) ------------------------------+
| AIResultReader      -> output.json -> Map -> aiResult.get("generatedTestCode")
+---------------------------------------------------------------------------+
```

**Data shape at each step:**
`Java Map → input.json → Python dict → prompt text → Gemini reply → {"generatedTestCode": ...} → output.json → Java Map`

---

## 4. Project structure

```
AI-Powered-API-Automation-Framework/
├── pom.xml                                  Maven build, dependencies, default suite
├── Readme.md                                This file
├── .gitignore                               Keeps ai/.env and ai/.venv out of Git
│
├── src/main/java/
│   ├── client/ApiClient.java                GET / POST / PUT / DELETE (static methods)
│   ├── config/ConfigManager.java            Loads dev / qa / prod properties (singleton)
│   └── utils/
│       ├── RequestBuider.java               Builds RequestSpecification (headers, query params, payload)
│       └── ResponseValidator.java           Status, headers, body fields, JSON schema checks
│
├── src/test/java/
│   ├── tests/
│   │   ├── BaseTest.java                    Correlation ID per test (@BeforeMethod / @AfterMethod)
│   │   ├── GetPostsTest.java                GET /posts?userId=1        (groups: smoke, regression)
│   │   ├── GetPostsDataProviderTest.java    Data-driven GET            (group: regression)
│   │   ├── CreatePostTest.java              POST /posts
│   │   ├── UpdateDeletePostsTest.java       PUT and DELETE
│   │   ├── PostFlowTest.java                End-to-end flow            (group: flow)
│   │   ├── ResponseValidatorTest.java       Validator + JSON schema
│   │   ├── CheckApiClientTest.java          ApiClient checks
│   │   ├── CheckConfigLoadTest.java         Config loading check
│   │   ├── demoAiTest.java                  AI-generated example test (+ commented bridge demo)
│   │   └── AiGeneratedPostApiTests.java     Test class generated by Gemini (positive/negative/corner)
│   ├── ai/
│   │   ├── AIInputWriter.java               Java -> ai/io/input.json
│   │   ├── AIProcessRunner.java             Starts the Python AI process
│   │   └── AIResultReader.java              ai/io/output.json -> Java
│   └── listeners/AllureTestListener.java    Adds test info / failure reasons to Allure
│
├── src/test/resources/
│   ├── config/dev.properties                base.url, timeout per environment
│   ├── config/qa.properties
│   ├── config/prod.properties
│   ├── schema/post-schema.json              JSON schema for a post
│   ├── log4j2.xml                           Log pattern with correlationId
│   ├── allure.properties                    Allure results -> target/allure-results
│   ├── parallelTestSuit.xml                 DEFAULT suite: all tests, parallel (5 threads)
│   ├── smokeTestSuite_testng.xml            Group "smoke"
│   ├── regressionTestSuite_testng2.xml      Group "regression"
│   └── testng.xml                           Basic suite
│
├── ai/                                      Python AI layer
│   ├── runner.py                            ENTRY POINT (started by Java or by hand)
│   ├── requirements.txt                     google-genai, python-dotenv
│   ├── .env                                 GEMINI_API_KEY=...   (you create it, never commit)
│   ├── .venv/                               Python virtual environment (you create it)
│   ├── contracts/framework_api.json         The framework contract given to the AI
│   ├── io/input.json                        Input data for the AI
│   ├── io/output.json                       AI result (generatedTestCode)
│   ├── llm/llm_client.py                    Gemini client
│   ├── llm/prompt_builder.py                System + user prompts
│   ├── llm/response_parser.py               Forbidden-code check + result wrapping
│   ├── services/ai_test_generator.py        Connects the llm/ building blocks
│   ├── services/log_analyzer.py             Early placeholder (not used)
│   └── tools/genarate_framework_contract.py Notes for a future contract generator (not active)
│
└── logs/api-automation.log                  Log file (created when tests run)
```

---

## 5. Prerequisites

Install these once on your machine:

| Need | Check it with | Get it from |
|---|---|---|
| JDK 15+ (21 recommended) | `java -version` | https://adoptium.net |
| Maven | `mvn -v` | https://maven.apache.org/download.cgi |
| Python 3.10+ | `py -3 --version` (Windows) / `python3 --version` (macOS/Linux) | https://www.python.org/downloads |
| A Google Gemini API key (free tier works) | – | https://aistudio.google.com/apikey |
| Internet access | – | Tests call jsonplaceholder.typicode.com; the AI calls Google |

An IDE is optional. The project was built in **Eclipse** (with the **TestNG** and **PyDev** plugins),
but IntelliJ IDEA or VS Code also work.

---

## 6. Setup – step by step

All commands are run from the **project folder** (the folder that contains `pom.xml`).

### Step 1 – Get the project

Clone or copy the project, then open a terminal in its folder:

```
cd AI-Powered-API-Automation-Framework
```

### Step 2 – Download Java dependencies and compile

```
mvn clean test-compile
```

`BUILD SUCCESS` means the Java side is ready.

### Step 3 – Create the Python virtual environment

The AI layer uses its **own** Python environment inside `ai/.venv`, so nothing is installed globally.

**Windows**
```
py -3 -m venv ai\.venv
ai\.venv\Scripts\python -m pip install -r ai\requirements.txt
```

**macOS / Linux**
```
python3 -m venv ai/.venv
ai/.venv/bin/python -m pip install -r ai/requirements.txt
```

### Step 4 – Add your Gemini API key

Create the file **`ai/.env`** with one line (no quotes, no spaces):

```
GEMINI_API_KEY=your-key-here
```

`ai/.env` is listed in `.gitignore`, so the key is never committed.
Do **not** also set `GEMINI_API_KEY` as a system environment variable: `load_dotenv()` does not
override an existing variable, so a stale system value would silently win.

### Step 5 – Check the AI connection

**Windows**
```
ai\.venv\Scripts\python ai\runner.py
```
**macOS / Linux**
```
ai/.venv/bin/python ai/runner.py
```

If it finishes without an error, open `ai/io/output.json` – it now contains a generated test class.

### Step 6 (macOS / Linux only) – point Java at the right Python

`src/test/java/ai/AIProcessRunner.java` uses the Windows venv path. On macOS/Linux change:

```java
new ProcessBuilder("ai/.venv/Scripts/python.exe", "ai/runner.py");
```
to
```java
new ProcessBuilder("ai/.venv/bin/python", "ai/runner.py");
```

### Step 7 (optional) – Eclipse setup

- Import as **Existing Maven Project**.
- To run Python files from Eclipse: **Window → Preferences → PyDev → Interpreters → Python Interpreter → New…**
  and select `ai/.venv/Scripts/python.exe`, then select that interpreter in the project's
  **Properties → PyDev - Interpreter/Grammar**.
- Eclipse hides files that start with a dot (`.env`, `.venv`). To see them: Project Explorer **⋮ menu →
  Filters and Customization → untick `.* resources`**.

---

## 7. Running the Java API tests

### Run everything (default suite)

```
mvn clean test
```

This runs **`src/test/resources/parallelTestSuit.xml`** (configured in `pom.xml`): every class in the
`tests` package, **in parallel** (`parallel="methods"`, 5 threads), with the Allure listener.

### Run one test class

```
mvn test -Dtest=GetPostsTest
```

### Run the smoke or regression suite

`pom.xml` fixes the default suite, so the easiest way is from the IDE:
right-click **`smokeTestSuite_testng.xml`** or **`regressionTestSuite_testng2.xml`** → **Run As → TestNG Suite**.
(Or temporarily change the `<suiteXmlFile>` in `pom.xml`.)

### Choose an environment

```
mvn test -Denv=qa
```

`ConfigManager` reads `src/test/resources/config/<env>.properties` (`dev` by default, also `qa`, `prod`).
All three currently point to `https://jsonplaceholder.typicode.com` with different timeouts.

### Allure report

Results are written to `target/allure-results`. To open the HTML report:

```
mvn allure:serve
```

(or `mvn allure:report` to generate it into `target/site/allure-maven-plugin`).

### Logs

Every request/response is logged to the console and to **`logs/api-automation.log`**:

```
2026-11-30 20:45:49.393 | INFO  | 1e136f39-bd3b-... | [main] | utils.ResponseValidator | validateStatusCode:21 | Validating Status code. Expected- 200 and Actual- 200
```

The third column is the **correlation ID**, so you can filter all lines of one test.

---

## 8. Running the AI test generator

### Option A – Python only (recommended while experimenting)

1. Describe the API call in **`ai/io/input.json`**, for example:

   ```json
   {
     "endpoint": "/posts",
     "httpMethod": "POST",
     "httpStatus": 201,
     "requestPayload": { "title": "AI Ready Framework", "body": "Dynamic Payload Test", "userId": 1 },
     "responseBody":   { "id": 101, "title": "AI Ready Framework", "body": "Dynamic Payload Test", "userId": 1 },
     "responseHeaders": { "Content-Type": "application/json; charset=utf-8" }
   }
   ```

2. Run the generator from the project folder:

   ```
   ai\.venv\Scripts\python ai\runner.py          (Windows)
   ai/.venv/bin/python ai/runner.py              (macOS / Linux)
   ```

3. Read the result in **`ai/io/output.json`**:

   ```json
   { "generatedTestCode": "import org.testng.annotations.Test;\n..." }
   ```

   Line breaks are stored as `\n` (normal JSON). To print it as readable Java:

   ```
   ai\.venv\Scripts\python -c "import json; print(json.load(open('ai/io/output.json'))['generatedTestCode'])"
   ```

4. Review the code, then save it as a new class under `src/test/java/tests/`
   (this is how `AiGeneratedPostApiTests.java` was created).

> Always run from the **project folder**, not from `ai/`. All paths in the Python code
> (`ai/io/input.json`, `ai/contracts/framework_api.json`) are relative to the project folder.

### Option B – From a Java test (Java ↔ Python bridge)

Inside a TestNG test:

```java
Response response = ApiClient.get("/posts", Map.of("userId", 1));
ResponseValidator.validateStatusCode(response, 200);

AIInputWriter.writeInput("myTestName", "/posts", response.getStatusCode(), response.asPrettyString());
AIProcessRunner.runPythonAI();                                   // runs ai/runner.py in the venv

Map<String, Object> aiResult = AIResultReader.readResult();
System.out.println(aiResult.get("generatedTestCode"));
```

A working example is kept (commented out) at the top of `src/test/java/tests/demoAiTest.java`.
Note: `AIInputWriter` **overwrites** `ai/io/input.json` every time it runs.

---

## 9. How the Java framework works

| Layer | Class | Responsibility |
|---|---|---|
| Config | `config.ConfigManager` | Singleton; loads `config/<env>.properties`; `getBaseURL()`, `getTimeout()` |
| Request building | `utils.RequestBuider` | `createRequest()`, `withHeaders()`, `withQueryParams()`, `withPayload()` – all null-safe |
| API client | `client.ApiClient` | Static `get`, `post`, `put`, `delete`; logs request/response; adds Allure `@Step`s and parameters |
| Validation | `utils.ResponseValidator` | `validateStatusCode`, `validateHeaders`, `validateBodyFields` (JSONPath), `validateJsonSchema` (classpath) |
| Test base | `tests.BaseTest` | Puts a new UUID `correlationId` into the Log4j `ThreadContext` before each test, clears it after |
| Reporting | `listeners.AllureTestListener` | Adds class/method/description, correlation ID and failure/skip reasons to Allure |

**Writing a normal test:**

```java
public class GetPostsTest extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "Verify user can fetch posts by userId")
    public void shouldFetchPostsByUserId() {
        Response response = ApiClient.get("/posts", Map.of("userId", 1));

        ResponseValidator.validateStatusCode(response, 200);
        ResponseValidator.validateBodyFields(response, Map.of("[0].userId", 1));
    }
}
```

Rules followed by every test (human or AI written):
- extend `BaseTest`
- call the API **only** through `ApiClient`
- assert **only** through `ResponseValidator`
- never use raw RestAssured (`given()`, `when()`, `then()`, `RequestSpecification`, …)

---

## 10. How the AI layer works

| File | Role | Details |
|---|---|---|
| `ai/runner.py` | **Entry point** | Reads `ai/io/input.json`, calls `generate_test()`, writes `ai/io/output.json`. Contains the full workflow diagram as a comment. |
| `ai/services/ai_test_generator.py` | **Connector** | `generate_test(input_data)`: builds prompts → calls Gemini → parses the reply. |
| `ai/llm/prompt_builder.py` | **What to ask** | `load_framework_contract()` reads `ai/contracts/framework_api.json`. `build_system_prompt()` = role + rules + contract. `build_user_prompt(input_data)` = "generate a TestNG class with separate methods for positive, each negative and each corner case" + the input JSON. |
| `ai/llm/llm_client.py` | **How to ask** | `LLMClient` creates the Gemini client once (constructor) and `generate(system_prompt, user_prompt)` returns the reply text. Model: `gemini-3.5-flash-lite`. Key from `ai/.env`. |
| `ai/llm/response_parser.py` | **Check and clean** | `validate_generated_code()` raises `ValueError` if the reply contains a forbidden keyword (so bad code never reaches `output.json`); `parse_llm_response()` returns `{"generatedTestCode": ...}`. |
| `ai/contracts/framework_api.json` | **Framework contract** | The real signatures of `ApiClient` and `ResponseValidator`, the `BaseTest` description, and the list of forbidden RestAssured APIs. The AI is told to use **only** these methods. |

**What happens if the AI uses forbidden code:** `response_parser.py` raises
`ValueError: Forbidden API detected in AI output: given(` → `runner.py` exits with code 1 →
`AIProcessRunner` throws → the Java test fails, and `output.json` keeps its previous content.

---

## 11. Customising the AI

| You want to… | Change |
|---|---|
| Change the rules or the requested output | `build_system_prompt()` / `build_user_prompt()` in `ai/llm/prompt_builder.py` |
| Add a new framework method (e.g. `ApiClient.patch`) | Add the Java method, then add its signature to `ai/contracts/framework_api.json` |
| Forbid another API | Add it to **both** `Restrictions.forbidden` in `framework_api.json` (tells the AI) **and** the `forbidden` list in `ai/llm/response_parser.py` (enforces it). Keep the two lists identical. |
| Use another Gemini model | `model=` in `ai/llm/llm_client.py`. List models available to your key: `ai\.venv\Scripts\python -c "from dotenv import load_dotenv; load_dotenv('ai/.env'); from google import genai; c = genai.Client(); [print(m.name) for m in c.models.list()]"` |
| Use OpenAI instead of Gemini | Only `ai/llm/llm_client.py` changes (`openai` SDK, `chat.completions.create`, `response.choices[0].message.content`); prompts, parser and Java stay the same. |

---

## 12. Known limitations

- **JSONPlaceholder is a fake API.** It accepts almost any payload and returns `201`, so AI-generated
  **negative tests that expect `400` will fail** against it. Use a real API to get meaningful negative tests.
- **The AI is not deterministic.** Two runs with the same input can give different code. Always review
  generated code before adding it to `src/test/java`.
- **Generated code may still need small fixes:** the AI sometimes creates instances
  (`new ApiClient()`) instead of calling the static methods, or wraps the code in ```` ```java ```` fences.
- **The forbidden-code check is a simple text search.** It blocks the listed keywords only; it does not
  compile or run the generated code.
- **The contract is hand-written.** If a Java method changes, `ai/contracts/framework_api.json` must be
  updated by hand (an automatic generator is planned – see `ai/tools/`).
- **One shared `input.json` / `output.json`.** Running the AI bridge from several tests in parallel would
  let them overwrite each other's files.
- **Windows path in `AIProcessRunner`.** macOS/Linux users must change it (setup Step 6).
- **Data privacy.** Everything in `input.json` (payloads, response bodies) is sent to Google. Do not use
  real customer or production data without approval.

---

## 13. Future scope

- [ ] Generate the framework contract automatically from the Java source (`ai/tools/`)
- [ ] Load the forbidden list from the contract only (single source of truth)
- [ ] Strip Markdown code fences in `response_parser.py`
- [ ] Save the generated class directly as a `.java` file under `src/test/java/tests`
- [ ] Run AI failure analysis from `AllureTestListener.onTestFailure` and attach it to the Allure report
- [ ] Unique input/output files per test (by correlation ID) for parallel runs
- [ ] CI pipeline (GitHub Actions) for the Java tests
