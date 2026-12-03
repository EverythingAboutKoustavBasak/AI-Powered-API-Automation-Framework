# =============================================================================
# runner.py - ENTRY POINT of the Python AI layer (Java starts this file).
#
# FULL WORKFLOW (Java -> Python -> Gemini -> Java)
#
# +------------------------------ JAVA (TestNG) ------------------------------+
# | 1. BaseTest.setUp()        -> creates a correlationId (UUID) per test      |
# | 2. demoAiTest              -> ApiClient.get("/posts") + ResponseValidator  |
# | 3. AIInputWriter           -> Java Map -> Jackson -> ai/io/input.json      |
# | 4. AIProcessRunner         -> starts ai/.venv/Scripts/python.exe           |
# |                               ai/runner.py (prints output as [AI] ...)     |
# +-------------------------------------+-------------------------------------+
#                                       |
#                                       v
# +------------------------------ PYTHON (ai/) -------------------------------+
# | 5. runner.py (this file)   -> input_data = json.load(input.json)           |
# |                                       |                                    |
# | 6. services/ai_test_generator.py -> generate_test(input_data)  CONNECTOR   |
# |       |                                                                    |
# |       +-- 7. llm/prompt_builder.py                         WHAT to ask     |
# |       |       build_system_prompt()  -> role + rules (Senior SDET,         |
# |       |                                 ApiClient, ResponseValidator,      |
# |       |                                 only Java code)                    |
# |       |       build_user_prompt(data) -> "Generate a TestNG test..."       |
# |       |                                 + input_data as JSON               |
# |       |                                                                    |
# |       +-- 8. llm/llm_client.py                             HOW to ask      |
# |       |       load_dotenv() -> GEMINI_API_KEY from ai/.env                 |
# |       |       LLMClient().generate(system_prompt, user_prompt)             |
# |       |              |                                                     |
# |       |              v                                                     |
# |       |       GEMINI (gemini-3.5-flash-lite) -> Java code as text          |
# |       |                                                                    |
# |       +-- 9. llm/response_parser.py                        CLEAN answer    |
# |               parse_llm_response(text)                                     |
# |               -> {"generatedTestCode": text.strip()}                       |
# |                                       |                                    |
# | 10. runner.py (this file)  -> json.dump(ai_result) -> ai/io/output.json    |
# +-------------------------------------+-------------------------------------+
#                                       |
#                                       v
# +------------------------------ JAVA (TestNG) ------------------------------+
# | 11. AIResultReader         -> output.json -> Jackson -> Map                |
# | 12. demoAiTest             -> prints aiResult.get("generatedTestCode")     |
# +---------------------------------------------------------------------------+
#
# DATA SHAPE AT EACH STEP
#   Java Map -> input.json -> Python dict -> prompt text -> Gemini reply (text)
#   -> Python dict {"generatedTestCode": ...} -> output.json -> Java Map
#
# HOW TO RUN (always from the PROJECT folder, not from ai/)
#   Python only : ai\.venv\Scripts\python ai\runner.py   (uses current input.json)
#   Full flow   : Eclipse -> demoAiTest -> Run As -> TestNG Test
#                 (Java overwrites ai/io/input.json with the real API data)
# =============================================================================

import json
from services.ai_test_generator import generate_test


INPUT_PATH = "ai/io/input.json"
OUTPUT_PATH = "ai/io/output.json"

def main():
    with open(INPUT_PATH, "r") as f:
        input_data = json.load(f)

    ai_result = generate_test(input_data)

    with open(OUTPUT_PATH, "w") as f:
        json.dump(ai_result, f, indent=2)

if __name__ == "__main__":
    main()
