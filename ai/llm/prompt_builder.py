# prompt_builder.py - WHAT we ask the AI.
# load_framework_contract() reads ai/contracts/framework_api.json (the real ApiClient /
# ResponseValidator methods and the forbidden RestAssured calls) and returns it as text.
# build_system_prompt() returns the role and rules plus that contract, so the AI uses only real
# framework methods instead of inventing them.
# build_user_prompt() takes the test data read from ai/io/input.json and puts it into the request.

import json


def load_framework_contract() -> str:
    with open("ai/contracts/framework_api.json", "r") as api_contract:
        return json.dumps(json.load(api_contract), indent=2)

def build_system_prompt() -> str:

    
    contract = load_framework_contract()
    
    return f"""
You are a Senior SDET specializing in REST API automation.

RULES:
- Use ONLY the methods listed in the Framework API Contract
- DO NOT invent new method names
- DO NOT use RestAssured directly
- Always choose the closest matching method from the contract
- If headers are not provided, pass null
- Always inherite BaseTest Java class in Generated Test Class
- If query params are not provided, pass null
- Always generate ONE compilable TestNG test class
- Always write description for each test method by using testng description attribuit after @Test(description="...")
- Always generate proper Imports
- Always generate the negative and corner cases
- Output ONLY Java code (no markdown, no explanations)

Framework API Contract (AUTHORITATIVE):
{contract}
"""


def build_user_prompt(input_data: dict) -> str:
    return f"""
Using the rules above, generate a Java TestNG test class for the following API.

Requirements:
- One test method per scenario
- Separate methods for:
  - Positive case
  - Each negative case
  - Each corner case
- Do NOT reuse test methods
- Do NOT combine scenarios

API Details (JSON):
{json.dumps(input_data, indent=2)}
"""
