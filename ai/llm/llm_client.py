# llm_client.py - HOW we talk to the AI.
# This is the only file that connects to Google Gemini; it reads GEMINI_API_KEY from ai/.env.
# LLMClient creates the Gemini client once (constructor) and generate() sends a system prompt
# (rules/role) plus a user prompt (the actual request) and returns the AI's reply as text.
# To switch AI providers (e.g. OpenAI), only this file needs to change.

from google import genai
from google.genai import types
from dotenv import load_dotenv
import os

load_dotenv()

API_KEY = os.getenv("GEMINI_API_KEY")


class LLMClient:

    def __init__(self):
        self.client = genai.Client(api_key=API_KEY)

    def generate(self, system_prompt: str, user_prompt: str) -> str:
        response = self.client.models.generate_content(
            #model="gemini-3.5-flash",
            model="gemini-3.5-flash-lite",
            contents=user_prompt,
            config=types.GenerateContentConfig(
                system_instruction=system_prompt
            )
        )

        print(response.text)
        return response.text
