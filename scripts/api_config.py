#!/usr/bin/env python3
"""
Imperial Chat Pro - API Configuration System
Soporte multi-API con Imperial API como la principal (Prioridad 1) y fallbacks automáticos:
1. Imperial API (Principal)
2. Qwen 3.8-27B (Multimodal & Reasoning)
3. Gemini 3.5 Flash (Rápido y Barato)
4. OpenAI GPT-4o (Fallback)
5. Anthropic Claude Sonnet (Asesor)
6. Ollama Local (Sin conexión)
7. OpenRouter (Cientos de modelos con 1 sola API key: DeepSeek R1, Llama 3.3, etc.)
"""

import os
import json
from typing import Dict, Any, List, Optional

class APIConfig:
    """Configuración centralizada de todos los 7 proveedores compatibles"""
    
    CONFIG_FILE = "api_settings.json"

    providers = {
        "imperial": {
            "name": "Imperial API (Principal)",
            "url": os.getenv("IMPERIAL_API_URL", ""),
            "api_key": os.getenv("IMPERIAL_API_KEY", ""),
            "model": os.getenv("IMPERIAL_API_MODEL", "imperial-pro-v1"),
            "priority": 1,       # SIEMPRE PRIMERO
            "enabled": True,     # Default: ON
            "status": "unconfigured", # unconfigured / connected / testing / error
            "last_test": "",
            "latency_ms": 0
        },
        "qwen": {
            "name": "Qwen 3.8-27B (Multimodal)",
            "url": os.getenv("QWEN_API_URL", "https://api.together.xyz/v1"),
            "api_key": os.getenv("QWEN_API_KEY", ""),
            "model": "Qwen/Qwen3.8-27B",
            "priority": 2,
            "enabled": False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0,
            "enable_thinking": False,
            "reasoning_effort": "medium" # xhigh / medium / low
        },
        "gemini": {
            "name": "Gemini API (Rápido y Barato)",
            "url": "https://generativelanguage.googleapis.com/v1beta",
            "api_key": os.getenv("GEMINI_API_KEY", ""),
            "model": "gemini-3.5-flash",
            "priority": 3,
            "enabled": True if os.getenv("GEMINI_API_KEY") else False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0
        },
        "openai": {
            "name": "OpenAI API (Fallback)",
            "url": "https://api.openai.com/v1",
            "api_key": os.getenv("OPENAI_API_KEY", ""),
            "model": "gpt-4o",
            "priority": 4,
            "enabled": True if os.getenv("OPENAI_API_KEY") else False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0
        },
        "anthropic": {
            "name": "Anthropic (Asesor Orchestrator)",
            "url": "https://api.anthropic.com/v1",
            "api_key": os.getenv("ANTHROPIC_API_KEY", ""),
            "model": "claude-sonnet",
            "priority": 5,
            "enabled": True if os.getenv("ANTHROPIC_API_KEY") else False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0,
            "role": "advisor"
        },
        "ollama": {
            "name": "Ollama Local (Sin Conexión)",
            "url": os.getenv("OLLAMA_URL", "http://localhost:11434"),
            "api_key": "",
            "model": "llama4",
            "priority": 6,
            "enabled": False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0
        },
        "openrouter": {
            "name": "OpenRouter (100+ Modelos)",
            "url": "https://openrouter.ai/api/v1",
            "api_key": os.getenv("OPENROUTER_API_KEY", ""),
            "model": "deepseek/deepseek-r1",
            "priority": 7,
            "enabled": False,
            "status": "unconfigured",
            "last_test": "",
            "latency_ms": 0
        }
    }

    @classmethod
    def load_config(cls) -> Dict[str, Any]:
        if os.path.exists(cls.CONFIG_FILE):
            try:
                with open(cls.CONFIG_FILE, "r", encoding="utf-8") as f:
                    data = json.load(f)
                    for key, val in data.items():
                        if key in cls.providers:
                            cls.providers[key].update(val)
            except Exception as e:
                print(f"Error cargando {cls.CONFIG_FILE}: {e}")
        return cls.providers

    @classmethod
    def save_config(cls, new_providers: Dict[str, Any]):
        cls.providers.update(new_providers)
        try:
            with open(cls.CONFIG_FILE, "w", encoding="utf-8") as f:
                json.dump(cls.providers, f, indent=2, ensure_ascii=False)
        except Exception as e:
            print(f"Error guardando {cls.CONFIG_FILE}: {e}")

    @classmethod
    def get_ordered_providers(cls) -> List[Dict[str, Any]]:
        cls.load_config()
        providers_list = [dict(provider_id=k, **v) for k, v in cls.providers.items()]
        providers_list.sort(key=lambda x: x.get("priority", 99))
        return providers_list

if __name__ == "__main__":
    print(json.dumps(APIConfig.get_ordered_providers(), indent=2, ensure_ascii=False))
