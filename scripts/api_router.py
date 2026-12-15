#!/usr/bin/env python3
"""
Imperial Chat Pro - Multi-API Router & Automatic Fallback Engine
1. Imperial API (SIEMPRE primero si está configurada y habilitada)
2. Qwen 3.8-27B (Multimodal & Reasoning)
3. Gemini 3.5 Flash (Rápido y Barato)
4. OpenAI GPT-4o (Fallback)
5. Anthropic Claude Sonnet (Asesor)
6. Ollama Local (Sin conexión)
7. OpenRouter (DeepSeek R1 / Cientos de modelos con 1 sola API key)
Si todo falla -> Mensaje estructurado "Sin conexión a APIs" con status de todos los proveedores.
"""

import asyncio
import httpx
import os
import json
import time
from typing import Dict, Any, List, Optional
from api_config import APIConfig
from imperial_api_connector import ImperialAPIConnector
from qwen_connector import QwenConnector
from openrouter_connector import OpenRouterConnector

class MultiAPIRouter:
    def __init__(self):
        self.config = APIConfig()

    async def route(
        self,
        message: str,
        image_paths: Optional[List[str]] = None,
        video_paths: Optional[List[str]] = None,
        reasoning_effort: str = "medium"
    ) -> Dict[str, Any]:
        """
        Ejecuta el pipeline de fallback completo ordenado por prioridad.
        """
        providers = self.config.get_ordered_providers()
        all_status = []
        fallback_history = []

        for p in providers:
            p_id = p.get("provider_id")
            p_name = p.get("name")
            p_enabled = p.get("enabled", False)
            p_url = p.get("url", "")
            p_key = p.get("api_key", "")
            p_model = p.get("model", "")
            
            # Registro de estado inicial
            current_status = {
                "provider_id": p_id,
                "name": p_name,
                "priority": p.get("priority"),
                "enabled": p_enabled,
                "status": "disabled" if not p_enabled else ("unconfigured" if (p_id != "ollama" and not p_key and not p_url) else "attempted")
            }

            if not p_enabled:
                fallback_history.append(f"[{p_name}] Omitido (Deshabilitado)")
                all_status.append(current_status)
                continue

            # 1. IMPERIAL API (SIEMPRE PRIMERO)
            if p_id == "imperial":
                if not p_url:
                    fallback_history.append(f"[{p_name}] No configurado (falta URL)")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                connector = ImperialAPIConnector(base_url=p_url, api_key=p_key, model=p_model)
                res = await connector.send(message)
                if res.get("success"):
                    current_status["status"] = "connected"
                    all_status.append(current_status)
                    return {
                        "success": True,
                        "provider_used": p_name,
                        "model": p_model,
                        "response": res.get("content"),
                        "latency_ms": res.get("latency_ms", 0),
                        "fallback_history": fallback_history,
                        "provider_status": all_status
                    }
                else:
                    current_status["status"] = "error"
                    current_status["error"] = res.get("error")
                    fallback_history.append(f"[{p_name}] Error: {res.get('error')}")

            # 2. QWEN 3.8-27B (MULTIMODAL & REASONING)
            elif p_id == "qwen":
                if not p_key:
                    fallback_history.append(f"[{p_name}] No configurado (falta API Key)")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                qwen = QwenConnector(
                    base_url=p_url or "https://api.together.xyz/v1",
                    api_key=p_key,
                    model=p_model or "Qwen/Qwen3.8-27B",
                    enable_thinking=p.get("enable_thinking", False),
                    reasoning_effort=reasoning_effort
                )
                res = await qwen.generate_multimodal(message, image_paths, video_paths)
                if res.get("success"):
                    current_status["status"] = "connected"
                    all_status.append(current_status)
                    return {
                        "success": True,
                        "provider_used": p_name,
                        "model": p_model,
                        "response": res.get("content"),
                        "thinking_trace": res.get("thinking_trace"),
                        "latency_ms": res.get("latency_ms", 0),
                        "fallback_history": fallback_history,
                        "provider_status": all_status
                    }
                else:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Error: {res.get('error')}")

            # 3. GEMINI API (RÁPIDO Y BARATO)
            elif p_id == "gemini":
                api_key = p_key or os.getenv("GEMINI_API_KEY", "")
                if not api_key:
                    fallback_history.append(f"[{p_name}] Sin API Key")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                start_t = time.time()
                url = f"https://generativelanguage.googleapis.com/v1beta/models/{p_model or 'gemini-3.5-flash'}:generateContent?key={api_key}"
                try:
                    async with httpx.AsyncClient(timeout=15.0) as client:
                        res = await client.post(url, json={"contents": [{"parts": [{"text": message}]}]})
                        latency_ms = int((time.time() - start_t) * 1000)
                        if res.status_code == 200:
                            data = res.json()
                            text = data.get("candidates", [{}])[0].get("content", {}).get("parts", [{}])[0].get("text", "")
                            current_status["status"] = "connected"
                            all_status.append(current_status)
                            return {
                                "success": True,
                                "provider_used": p_name,
                                "model": p_model or "gemini-3.5-flash",
                                "response": text,
                                "latency_ms": latency_ms,
                                "fallback_history": fallback_history,
                                "provider_status": all_status
                            }
                        else:
                            current_status["status"] = "error"
                            fallback_history.append(f"[{p_name}] HTTP {res.status_code}")
                except Exception as e:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Error: {str(e)}")

            # 4. OPENAI (FALLBACK)
            elif p_id == "openai":
                api_key = p_key or os.getenv("OPENAI_API_KEY", "")
                if not api_key:
                    fallback_history.append(f"[{p_name}] Sin API Key")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                start_t = time.time()
                try:
                    async with httpx.AsyncClient(timeout=15.0) as client:
                        res = await client.post(
                            "https://api.openai.com/v1/chat/completions",
                            headers={"Authorization": f"Bearer {api_key}", "Content-Type": "application/json"},
                            json={"model": p_model or "gpt-4o", "messages": [{"role": "user", "content": message}]}
                        )
                        latency_ms = int((time.time() - start_t) * 1000)
                        if res.status_code == 200:
                            text = res.json().get("choices", [{}])[0].get("message", {}).get("content", "")
                            current_status["status"] = "connected"
                            all_status.append(current_status)
                            return {
                                "success": True,
                                "provider_used": p_name,
                                "model": p_model or "gpt-4o",
                                "response": text,
                                "latency_ms": latency_ms,
                                "fallback_history": fallback_history,
                                "provider_status": all_status
                            }
                        else:
                            current_status["status"] = "error"
                            fallback_history.append(f"[{p_name}] HTTP {res.status_code}")
                except Exception as e:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Error: {str(e)}")

            # 5. ANTHROPIC (ASESOR ORCHESTRATOR)
            elif p_id == "anthropic":
                api_key = p_key or os.getenv("ANTHROPIC_API_KEY", "")
                if not api_key:
                    fallback_history.append(f"[{p_name}] Sin API Key")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                start_t = time.time()
                try:
                    async with httpx.AsyncClient(timeout=15.0) as client:
                        res = await client.post(
                            "https://api.anthropic.com/v1/messages",
                            headers={
                                "x-api-key": api_key,
                                "anthropic-version": "2023-06-01",
                                "Content-Type": "application/json"
                            },
                            json={
                                "model": p_model or "claude-sonnet",
                                "max_tokens": 4096,
                                "messages": [{"role": "user", "content": message}]
                            }
                        )
                        latency_ms = int((time.time() - start_t) * 1000)
                        if res.status_code == 200:
                            content_blocks = res.json().get("content", [])
                            text = content_blocks[0].get("text", "") if content_blocks else ""
                            current_status["status"] = "connected"
                            all_status.append(current_status)
                            return {
                                "success": True,
                                "provider_used": p_name,
                                "model": p_model or "claude-sonnet",
                                "response": text,
                                "latency_ms": latency_ms,
                                "fallback_history": fallback_history,
                                "provider_status": all_status
                            }
                        else:
                            current_status["status"] = "error"
                            fallback_history.append(f"[{p_name}] HTTP {res.status_code}")
                except Exception as e:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Error: {str(e)}")

            # 6. OLLAMA LOCAL (SIN CONEXIÓN)
            elif p_id == "ollama":
                start_t = time.time()
                try:
                    async with httpx.AsyncClient(timeout=10.0) as client:
                        res = await client.post(
                            f"{p_url or 'http://localhost:11434'}/api/generate",
                            json={"model": p_model or "llama4", "prompt": message, "stream": False}
                        )
                        latency_ms = int((time.time() - start_t) * 1000)
                        if res.status_code == 200:
                            text = res.json().get("response", "")
                            current_status["status"] = "connected"
                            all_status.append(current_status)
                            return {
                                "success": True,
                                "provider_used": p_name,
                                "model": p_model or "llama4",
                                "response": text,
                                "latency_ms": latency_ms,
                                "fallback_history": fallback_history,
                                "provider_status": all_status
                            }
                        else:
                            current_status["status"] = "error"
                            fallback_history.append(f"[{p_name}] HTTP {res.status_code}")
                except Exception as e:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Offline/Inalcanzable: {str(e)}")

            # 7. OPENROUTER (100+ MODELOS / DEEPSEEK R1)
            elif p_id == "openrouter":
                if not p_key:
                    fallback_history.append(f"[{p_name}] No configurado (falta API Key)")
                    current_status["status"] = "unconfigured"
                    all_status.append(current_status)
                    continue

                openrouter = OpenRouterConnector(api_key=p_key, model=p_model or "deepseek/deepseek-r1")
                res = await openrouter.send(message)
                if res.get("success"):
                    current_status["status"] = "connected"
                    all_status.append(current_status)
                    return {
                        "success": True,
                        "provider_used": p_name,
                        "model": p_model or "deepseek/deepseek-r1",
                        "response": res.get("content"),
                        "reasoning": res.get("reasoning"),
                        "latency_ms": res.get("latency_ms", 0),
                        "fallback_history": fallback_history,
                        "provider_status": all_status
                    }
                else:
                    current_status["status"] = "error"
                    fallback_history.append(f"[{p_name}] Error: {res.get('error')}")

            all_status.append(current_status)

        # SI TODO FALLA
        return {
            "success": False,
            "message": "Sin conexión a APIs",
            "provider_status": all_status,
            "fallback_history": fallback_history
        }

if __name__ == "__main__":
    router = MultiAPIRouter()
    result = asyncio.run(router.route("Hola Imperial Chat"))
    print(json.dumps(result, indent=2, ensure_ascii=False))
