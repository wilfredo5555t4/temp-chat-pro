#!/usr/bin/env python3
"""
Imperial Chat Pro - Budget Tracker Module
Mantiene control estricto de presupuesto gastado por tokens y llamados a API.
"""

from typing import Dict, Any

class BudgetTracker:
    def __init__(self):
        # Tarifas estimadas por millón de tokens ($ USD)
        self.rates = {
            "gemini-3.5-flash": {"input": 0.075 / 1000000, "output": 0.30 / 1000000},
            "claude-3-5-sonnet": {"input": 3.00 / 1000000, "output": 15.00 / 1000000},
            "gpt-4o": {"input": 2.50 / 1000000, "output": 10.00 / 1000000}
        }
        self.task_costs: Dict[str, float] = {}

    def log_usage(self, task_id: str, model: str, input_tokens: int, output_tokens: int):
        model_rate = self.rates.get(model, {"input": 0.000001, "output": 0.000002})
        cost = (input_tokens * model_rate["input"]) + (output_tokens * model_rate["output"])
        self.task_costs[task_id] = self.task_costs.get(task_id, 0.0) + cost
        return cost

    def get_summary(self, task_id: str) -> Dict[str, Any]:
        spent = self.task_costs.get(task_id, 0.0)
        return {
            "task_id": task_id,
            "spent_usd": round(spent, 6),
            "currency": "USD",
            "status": "WITHIN_BUDGET" if spent < 1.00 else "EXCEEDED"
        }
