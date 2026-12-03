# response_parser.py - CHECKS and CLEANS the AI's answer.
# validate_generated_code() scans the AI's code for forbidden RestAssured calls (given(, when(,
# then(, ...) and invented methods; if one is found it raises ValueError, so runner.py stops,
# Java's AIProcessRunner fails the test, and bad code never reaches ai/io/output.json.
# parse_llm_response() runs that check, then trims the text and wraps it as
# {"generatedTestCode": ...} so runner.py can save it with json.dump() for Java to read.

import json

def validate_generated_code(code: str):
    forbidden = [
        "RestAssured",
        "given(",
        "when(",
        "then(",
        "assertThat",
        "sendRequest",
        "executeRequest",
        "ResponseSpecification",
        "RequestSpecification"
    ]

    for keyword in forbidden:
        if keyword in code:
            raise ValueError(
                f"Forbidden API detected in AI output: {keyword}"
            )

def parse_llm_response(response_text: str) -> dict:
    validate_generated_code(response_text)

    return {
        "generatedTestCode" : response_text.strip()
    }
