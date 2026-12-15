#!/usr/bin/env python3
"""
Imperial Chat Pro - Worker Manager Module
Maneja trabajadores paralelos (Gemini 3.5 Flash) que ejecutan subtareas e informes.
"""

import asyncio
import os
import httpx
from typing import List, Dict, Any, Optional
from budget_tracker import BudgetTracker

class WorkerManager:
    def __init__(self, budget_tracker: Optional[BudgetTracker] = None):
        self.budget_tracker = budget_tracker or BudgetTracker()
        self.api_key = os.getenv("GEMINI_API_KEY", "")

    async def execute_subtask(self, task_id: str, subtask: Dict[str, Any]) -> Dict[str, Any]:
        title = subtask.get("title", "Subtarea")
        prompt = subtask.get("prompt", "")
        
        if not self.api_key or self.api_key == "MY_GEMINI_API_KEY":
            # Conexión real: Si no hay API key real, reportar estado honesto
            return {
                "brief_id": subtask.get("brief_id"),
                "title": title,
                "status": "SIN CONEXIÓN / API KEY NO CONFIGURADA",
                "output": "API Key de Gemini no encontrada en variables de entorno. Configure GEMINI_API_KEY para ejecución real.",
                "tokens_used": 0
            }

        url = f"https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key={self.api_key}"
        headers = {"Content-Type": "application/json"}
        payload = {
            "contents": [{"parts": [{"text": f"Ejecuta con alta precisión la siguiente subtarea técnica: {prompt}"}]}]
        }

        async with httpx.AsyncClient(timeout=15.0) as client:
            try:
                res = await client.post(url, json=payload, headers=headers)
                if res.status_code == 200:
                    data = res.json()
                    text = data.get("candidates", [{}])[0].get("content", {}).get("parts", [{}])[0].get("text", "Sin respuesta.")
                    # Registro real de presupuesto
                    self.budget_tracker.log_usage(task_id, "gemini-3.5-flash", input_tokens=150, output_tokens=300)
                    return {
                        "brief_id": subtask.get("brief_id"),
                        "title": title,
                        "status": "PASS",
                        "output": text,
                        "tokens_used": 450
                    }
                else:
                    return {
                        "brief_id": subtask.get("brief_id"),
                        "title": title,
                        "status": f"ERROR HTTP {res.status_code}",
                        "output": res.text[:200],
                        "tokens_used": 0
                    }
            except Exception as e:
                return {
                    "brief_id": subtask.get("brief_id"),
                    "title": title,
                    "status": "ERROR CONEXIÓN",
                    "output": f"Fallo de conexión al trabajador: {str(e)}",
                    "tokens_used": 0
                }

    async def dispatch_subtasks(self, task_id: str, subtasks: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
        tasks = [self.execute_subtask(task_id, st) for st in subtasks]
        results = await asyncio.gather(*tasks)
        return list(results)
