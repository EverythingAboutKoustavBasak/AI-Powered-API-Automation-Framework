# ai_test_generator.py - CONNECTS the three ai/llm building blocks into one feature.
# generate_test() takes the test data from ai/io/input.json, builds the system and user prompts
# (prompt_builder), sends them to Gemini (llm_client), and cleans the reply (response_parser).
# It returns {"generatedTestCode": "..."}, which runner.py saves to ai/io/output.json for Java to read.

from llm.llm_client import LLMClient
from llm.prompt_builder import build_system_prompt, build_user_prompt
from llm.response_parser import parse_llm_response

def generate_test(input_data: dict) -> dict:
    llm = LLMClient()

    system_prompt = build_system_prompt()
    user_prompt = build_user_prompt(input_data)

    raw_response = llm.generate(system_prompt, user_prompt)

    return parse_llm_response(raw_response)
