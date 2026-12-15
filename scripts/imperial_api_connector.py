#!/usr/bin/env python3
"""
Imperial Chat Pro - Imperial API Connector
Conector de alta velocidad para Imperial API (API Principal).
"""

import asyncio
import httpx
import json
import time
from typing import Dict, Any, Tuple, Optional, AsyncGenerator

class ImperialAPIConnector:
    def __init__(
        self,
        base_url: str = "",
        api_key: str = "",
        model: str = "imperial-pro-v1",
        timeout: float = 30.0,
        max_retries: int = 3
    ):
        self.base_url = base_url.rstrip("/") if base_url else ""
        self.api_key = api_key
        self.model = model
        self.timeout = timeout
        self.max_retries = max_retries

    def _get_headers(self) -> Dict[str, str]:
        headers = {"Content-Type": "application/json"}
        if self.api_key:
            headers["Authorization"] = f"Bearer {self.api_key}"
        return headers

    async def test_connection(self) -> Tuple[bool, str, int]:
        """
        Ping real al endpoint /health o /v1/models de Imperial API.
        Retorna (exito, mensaje_estado, latencia_ms)
        """
        if not self.base_url:
            return False, "No configurado (falta URL del endpoint)", 0

        health_endpoints = [
            f"{self.base_url}/health",
            f"{self.base_url}/v1/models",
            f"{self.base_url}/ping",
            self.base_url
        ]

        start_time = time.time()
        async with httpx.AsyncClient(timeout=10.0, verify=False) as client:
            for ep in health_endpoints:
                try:
                    res = await client.get(ep, headers=self._get_headers())
                    latency_ms = int((time.time() - start_time) * 1000)
                    if res.status_code in (200, 204, 401):
                        status_msg = "Conectado" if res.status_code != 401 else "Conectado (Requiere autenticación válida)"
                        return True, status_msg, latency_ms
                except Exception:
                    continue

        latency_ms = int((time.time() - start_time) * 1000)
        return False, "Sin conexión (Host inalcanzable o timeout)", latency_ms

    async def send(self, message: str, system_prompt: Optional[str] = None) -> Dict[str, Any]:
        """
        Envía un mensaje POST a /v1/chat/completions o /v1/chat con retry automático.
        """
        if not self.base_url:
            return {"success": False, "error": "Imperial API no configurada."}

        endpoint = f"{self.base_url}/v1/chat/completions"
        messages = []
        if system_prompt:
            messages.append({"role": "system", "content": system_prompt})
        messages.append({"role": "user", "content": message})

        payload = {
            "model": self.model,
            "messages": messages,
            "temperature": 0.7,
            "max_tokens": 4096
        }

        start_time = time.time()
        for attempt in range(1, self.max_retries + 1):
            try:
                async with httpx.AsyncClient(timeout=self.timeout, verify=False) as client:
                    response = await client.post(endpoint, json=payload, headers=self._get_headers())
                    latency_ms = int((time.time() - start_time) * 1000)

                    if response.status_code == 200:
                        data = response.json()
                        text = data.get("choices", [{}])[0].get("message", {}).get("content", "")
                        return {
                            "success": True,
                            "content": text,
                            "model": self.model,
                            "latency_ms": latency_ms,
                            "attempt": attempt
                        }
                    elif response.status_code == 404:
                        # Probar endpoint alternativo /v1/chat
                        alt_endpoint = f"{self.base_url}/v1/chat"
                        alt_res = await client.post(alt_endpoint, json=payload, headers=self._get_headers())
                        if alt_res.status_code == 200:
                            data = alt_res.json()
                            text = data.get("response") or data.get("message") or str(data)
                            return {
                                "success": True,
                                "content": text,
                                "model": self.model,
                                "latency_ms": int((time.time() - start_time) * 1000),
                                "attempt": attempt
                            }
            except Exception as e:
                if attempt == self.max_retries:
                    return {
                        "success": False,
                        "error": f"Error tras {self.max_retries} intentos: {str(e)}",
                        "latency_ms": int((time.time() - start_time) * 1000)
                    }
                await asyncio.sleep(0.5 * attempt)

        return {"success": False, "error": "Fallo desconocido en Imperial API"}

    async def stream(self, message: str) -> AsyncGenerator[str, None]:
        """
        Streaming en tiempo real SSE desde Imperial API.
        """
        if not self.base_url:
            yield "[Error: Imperial API no configurada]"
            return

        endpoint = f"{self.base_url}/v1/chat/completions"
        payload = {
            "model": self.model,
            "messages": [{"role": "user", "content": message}],
            "stream": True
        }

        try:
            async with httpx.AsyncClient(timeout=self.timeout, verify=False) as client:
                async with client.stream("POST", endpoint, json=payload, headers=self._get_headers()) as response:
                    async for line in response.aiter_lines():
                        if line.startswith("data: "):
                            data_str = line[6:].strip()
                            if data_str == "[DONE]":
                                break
                            try:
                                chunk = json.loads(data_str)
                                delta = chunk.get("choices", [{}])[0].get("delta", {}).get("content", "")
                                if delta:
                                    yield delta
                            except Exception:
                                continue
        except Exception as e:
            yield f"\n[Stream Error: {str(e)}]"

if __name__ == "__main__":
    connector = ImperialAPIConnector(base_url="http://localhost:8000", api_key="")
    success, msg, lat = asyncio.run(connector.test_connection())
    print(f"Test Connection: Success={success}, Msg='{msg}', Latency={lat}ms")
