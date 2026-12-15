#!/usr/bin/env python3
"""
Imperial Chat Pro - Qwen 3.8-27B Multimodal & Reasoning Connector
Soporte para texto, imágenes, video, Thinking Mode configurable (xhigh/medium/low) y Fast Mode.
"""

import asyncio
import httpx
import json
import base64
import time
from typing import Dict, Any, List, Optional, Tuple

class QwenConnector:
    def __init__(
        self,
        base_url: str = "https://api.together.xyz/v1",
        api_key: str = "",
        model: str = "Qwen/Qwen3.8-27B",
        enable_thinking: bool = False,
        reasoning_effort: str = "medium" # "xhigh", "medium", "low"
    ):
        self.base_url = base_url.rstrip("/")
        self.api_key = api_key
        self.model = model
        self.enable_thinking = enable_thinking
        self.reasoning_effort = reasoning_effort

    def _get_generation_params(self) -> Dict[str, Any]:
        """
        Thinking parameters: temp=1.0, top_p=0.95, top_k=20
        Fast parameters: temp=0.7, top_p=0.8, presence_penalty=1.5
        """
        if self.enable_thinking:
            effort_tokens = {
                "xhigh": 16384,
                "medium": 8192,
                "low": 2048
            }
            return {
                "temperature": 1.0,
                "top_p": 0.95,
                "top_k": 20,
                "max_tokens": effort_tokens.get(self.reasoning_effort, 8192),
                "extra_body": {
                    "reasoning_effort": self.reasoning_effort,
                    "thinking_mode": True
                }
            }
        else:
            return {
                "temperature": 0.7,
                "top_p": 0.8,
                "presence_penalty": 1.5,
                "max_tokens": 4096
            }

    async def generate_multimodal(
        self,
        prompt: str,
        image_paths: Optional[List[str]] = None,
        video_paths: Optional[List[str]] = None
    ) -> Dict[str, Any]:
        """
        Procesa consultas multimodales (Texto + Imágenes + Video) con Qwen 3.8-27B
        """
        if not self.api_key:
            return {
                "success": False,
                "error": "API Key para Qwen 3.8-27B no configurada."
            }

        endpoint = f"{self.base_url}/chat/completions"
        headers = {
            "Content-Type": "application/json",
            "Authorization": f"Bearer {self.api_key}"
        }

        content_parts: List[Dict[str, Any]] = [{"type": "text", "text": prompt}]

        # Procesamiento de imágenes en Base64 o URL
        if image_paths:
            for img in image_paths:
                if img.startswith("http://") or img.startswith("https://"):
                    content_parts.append({
                        "type": "image_url",
                        "image_url": {"url": img}
                    })
                else:
                    try:
                        with open(img, "rb") as f:
                            b64 = base64.b64encode(f.read()).decode("utf-8")
                            content_parts.append({
                                "type": "image_url",
                                "image_url": {"url": f"data:image/jpeg;base64,{b64}"}
                            })
                    except Exception as e:
                        print(f"Error cargando imagen {img}: {e}")

        # Procesamiento de videos
        if video_paths:
            for vid in video_paths:
                content_parts.append({
                    "type": "video_url",
                    "video_url": {"url": vid}
                })

        payload = {
            "model": self.model,
            "messages": [
                {
                    "role": "user",
                    "content": content_parts if (image_paths or video_paths) else prompt
                }
            ]
        }
        payload.update(self._get_generation_params())

        start_time = time.time()
        async with httpx.AsyncClient(timeout=45.0) as client:
            try:
                res = await client.post(endpoint, json=payload, headers=headers)
                latency_ms = int((time.time() - start_time) * 1000)

                if res.status_code == 200:
                    data = res.json()
                    choice = data.get("choices", [{}])[0]
                    content = choice.get("message", {}).get("content", "")
                    reasoning_content = choice.get("message", {}).get("reasoning_content", "")
                    
                    return {
                        "success": True,
                        "content": content,
                        "thinking_trace": reasoning_content,
                        "model": self.model,
                        "latency_ms": latency_ms,
                        "thinking_enabled": self.enable_thinking,
                        "effort": self.reasoning_effort if self.enable_thinking else "fast"
                    }
                else:
                    return {
                        "success": False,
                        "error": f"HTTP {res.status_code}: {res.text[:150]}",
                        "latency_ms": latency_ms
                    }
            except Exception as e:
                return {
                    "success": False,
                    "error": f"Qwen Connection Error: {str(e)}",
                    "latency_ms": int((time.time() - start_time) * 1000)
                }

if __name__ == "__main__":
    qwen = QwenConnector(api_key="", enable_thinking=True, reasoning_effort="xhigh")
    print(f"Qwen Configured: Model={qwen.model}, Params={qwen._get_generation_params()}")
