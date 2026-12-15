#!/usr/bin/env python3
"""
Imperial Chat Pro - OpenRouter API Connector
Acceso unificado a cientos de modelos de IA (DeepSeek R1, Llama 3.3, Claude, GPT-4o, Qwen, etc.) con una sola API key.
"""

import asyncio
import httpx
import os
import json
import time
from typing import Dict, Any, List, Optional, Tuple

class OpenRouterConnector:
    BASE_URL = "https://openrouter.ai/api/v1"

    def __init__(
        self,
        api_key: str = "",
        model: str = "deepseek/deepseek-r1",
        site_url: str = "https://imperial-chat.pro",
        site_name: str = "Imperial Chat Pro",
        timeout: float = 35.0
    ):
        self.api_key = api_key or os.getenv("OPENROUTER_API_KEY", "")
        self.model = model or "deepseek/deepseek-r1"
        self.site_url = site_url
        self.site_name = site_name
        self.timeout = timeout

    def _get_headers(self) -> Dict[str, str]:
        headers = {
            "Content-Type": "application/json",
            "HTTP-Referer": self.site_url,
            "X-Title": self.site_name
        }
        if self.api_key:
            headers["Authorization"] = f"Bearer {self.api_key}"
        return headers

    async def test_connection(self) -> Tuple[bool, str, int]:
        """
        Prueba real de ping y autenticación contra OpenRouter API.
        """
        if not self.api_key:
            return False, "No configurado (falta API Key de OpenRouter)", 0

        start_time = time.time()
        try:
            async with httpx.AsyncClient(timeout=10.0) as client:
                res = await client.get(f"{self.BASE_URL}/auth/key", headers=self._get_headers())
                latency_ms = int((time.time() - start_time) * 1000)

                if res.status_code == 200:
                    data = res.json().get("data", {})
                    limit_remaining = data.get("limit_remaining", "Ilimitado/Créditos activos")
                    return True, f"Conectado a OpenRouter (Créditos/Límite: {limit_remaining})", latency_ms
                elif res.status_code == 401:
                    return False, "API Key inválida o no autorizada (401)", latency_ms
                else:
                    # Fallback test via /models
                    res_models = await client.get(f"{self.BASE_URL}/models", headers=self._get_headers())
                    if res_models.status_code == 200:
                        return True, "Conectado a OpenRouter (/models verificado)", int((time.time() - start_time) * 1000)
                    return False, f"HTTP {res.status_code}: {res.text[:100]}", latency_ms
        except Exception as e:
            return False, f"Sin conexión a OpenRouter: {str(e)}", int((time.time() - start_time) * 1000)

    async def send(
        self,
        message: str,
        model: Optional[str] = None,
        system_prompt: Optional[str] = None,
        temperature: float = 0.7
    ) -> Dict[str, Any]:
        """
        Envía un mensaje a OpenRouter compatible con OpenAI API.
        """
        if not self.api_key:
            return {
                "success": False,
                "error": "API Key de OpenRouter no configurada."
            }

        target_model = model or self.model
        messages = []
        if system_prompt:
            messages.append({"role": "system", "content": system_prompt})
        messages.append({"role": "user", "content": message})

        payload = {
            "model": target_model,
            "messages": messages,
            "temperature": temperature
        }

        start_time = time.time()
        try:
            async with httpx.AsyncClient(timeout=self.timeout) as client:
                response = await client.post(
                    f"{self.BASE_URL}/chat/completions",
                    json=payload,
                    headers=self._get_headers()
                )
                latency_ms = int((time.time() - start_time) * 1000)

                if response.status_code == 200:
                    data = response.json()
                    choice = data.get("choices", [{}])[0]
                    content = choice.get("message", {}).get("content", "")
                    reasoning = choice.get("message", {}).get("reasoning", "")
                    usage = data.get("usage", {})
                    
                    return {
                        "success": True,
                        "content": content,
                        "reasoning": reasoning,
                        "model": target_model,
                        "latency_ms": latency_ms,
                        "usage": usage
                    }
                else:
                    return {
                        "success": False,
                        "error": f"OpenRouter HTTP {response.status_code}: {response.text[:200]}",
                        "latency_ms": latency_ms
                    }
        except Exception as e:
            return {
                "success": False,
                "error": f"Error conectando a OpenRouter: {str(e)}",
                "latency_ms": int((time.time() - start_time) * 1000)
            }

    async def list_models(self) -> List[Dict[str, Any]]:
        """
        Obtiene el catálogo completo de modelos disponibles en OpenRouter.
        """
        try:
            async with httpx.AsyncClient(timeout=15.0) as client:
                res = await client.get(f"{self.BASE_URL}/models", headers=self._get_headers())
                if res.status_code == 200:
                    return res.json().get("data", [])
        except Exception as e:
            print(f"Error listando modelos de OpenRouter: {e}")
        return []

    async def get_free_models(self) -> List[Dict[str, Any]]:
        """
        Filtra y devuelve los modelos gratuitos (:free) en OpenRouter.
        """
        all_models = await self.list_models()
        free_models = []
        for m in all_models:
            m_id = m.get("id", "")
            pricing = m.get("pricing", {})
            prompt_cost = float(pricing.get("prompt", "1.0"))
            completion_cost = float(pricing.get("completion", "1.0"))
            
            if ":free" in m_id or (prompt_cost == 0.0 and completion_cost == 0.0):
                free_models.append(m)
        return free_models

if __name__ == "__main__":
    connector = OpenRouterConnector()
    print(f"OpenRouter Connector initialized for model: {connector.model}")
    print("Testing connection...")
    success, msg, latency = asyncio.run(connector.test_connection())
    print(f"Result: Success={success}, Msg='{msg}', Latency={latency}ms")
