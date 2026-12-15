#!/usr/bin/env python3
"""
Imperial Chat Pro - Advisor Orchestrator Module
Planifica, divide, despacha, verifica y orquesta tareas grandes en la nube.
"""

import asyncio
import os
import json
import uuid
import time
from typing import List, Dict, Any, Optional

from budget_tracker import BudgetTracker
from worker_manager import WorkerManager
from advisor_consult import AdvisorConsultant
from verification_ledger import VerificationLedger

class OrchestratorTask:
    def __init__(self, task_id: str, prompt: str, budget_limit: float = 0.50):
        self.task_id = task_id
        self.prompt = prompt
        self.budget_limit = budget_limit
        self.status = "INITIATED"
        self.plan: List[Dict[str, Any]] = []
        self.advisor_review: Dict[str, Any] = {}
        self.worker_results: List[Dict[str, Any]] = []
        self.final_verification: Dict[str, Any] = {}
        self.final_synthesis: str = ""

class AdvisorOrchestrator:
    def __init__(self, budget_tracker: Optional[BudgetTracker] = None):
        self.budget_tracker = budget_tracker or BudgetTracker()
        self.worker_manager = WorkerManager(self.budget_tracker)
        self.advisor = AdvisorConsultant(self.budget_tracker)
        self.ledger = VerificationLedger()

    async def execute_large_task(self, prompt: str, budget_limit: float = 0.50) -> Dict[str, Any]:
        task_id = f"task-{uuid.uuid4().hex[:8]}"
        task = OrchestratorTask(task_id, prompt, budget_limit)
        
        self.ledger.record_event(task_id, "TASK_START", {"prompt": prompt, "budget_limit": budget_limit})

        # 1. Planificación
        task.plan = self._decompose_task(prompt)
        self.ledger.record_event(task_id, "PLAN_GENERATED", {"subtasks_count": len(task.plan), "plan": task.plan})

        # 2. Revisión del Asesor
        task.advisor_review = await self.advisor.review_plan(task_id, prompt, task.plan)
        self.ledger.record_event(task_id, "ADVISOR_REVIEW", task.advisor_review)

        if not task.advisor_review.get("approved", True):
            task.status = "REJECTED_BY_ADVISOR"
            return {
                "task_id": task_id,
                "status": task.status,
                "advisor_feedback": task.advisor_review.get("feedback", "Plan rechazado por riesgos alta prioridad."),
                "cost_summary": self.budget_tracker.get_summary(task_id)
            }

        # 3. Despacho a Trabajadores Paralelos
        task.status = "DISPATCHING_WORKERS"
        task.worker_results = await self.worker_manager.dispatch_subtasks(task_id, task.plan)
        self.ledger.record_event(task_id, "WORKERS_COMPLETED", {"results_count": len(task.worker_results)})

        # 4. Verificación
        verification_status = self.ledger.verify_results(task_id, task.worker_results)
        
        # 5. Veredicto Final del Asesor
        final_review = await self.advisor.review_results(task_id, task.worker_results, verification_status)
        self.ledger.record_event(task_id, "FINAL_ADVISOR_REVIEW", final_review)

        # 6. Síntesis Final
        task.final_synthesis = self._synthesize_output(prompt, task.worker_results, final_review)
        task.status = "COMPLETED"
        
        self.ledger.record_event(task_id, "TASK_COMPLETED", {"synthesis_length": len(task.final_synthesis)})

        return {
            "task_id": task_id,
            "status": task.status,
            "synthesis": task.final_synthesis,
            "subtasks_executed": len(task.worker_results),
            "advisor_verdict": final_review.get("verdict", "PASS"),
            "verification_ledger": verification_status,
            "cost_summary": self.budget_tracker.get_summary(task_id)
        }

    def _decompose_task(self, prompt: str) -> List[Dict[str, Any]]:
        """Divide la tarea general en sub-briefs independientes para trabajadores paralelos"""
        words = prompt.split()
        subtasks = [
            {"brief_id": "brief-1", "title": "Investigación Contextual y Antecedentes", "prompt": f"Analiza el contexto de: {prompt[:80]}"},
            {"brief_id": "brief-2", "title": "Análisis Técnico y Métricas Clave", "prompt": f"Extrae métricas técnicas e indicadores para: {prompt[:80]}"},
            {"brief_id": "brief-3", "title": "Evaluación de Riesgos y Recomendaciones", "prompt": f"Identifica riesgos operacionales y mitigaciones para: {prompt[:80]}"}
        ]
        return subtasks

    def _synthesize_output(self, prompt: str, worker_results: List[Dict[str, Any]], advisor_review: Dict[str, Any]) -> str:
        output_parts = [
            f"# Informe Sintetizado — Imperial Orchestrator",
            f"**Consulta Original**: {prompt}\n",
            "### Resultados de Trabajadores Paralelos (Gemini Flash):"
        ]
        for res in worker_results:
            output_parts.append(f"- **{res.get('title', 'Subtarea')}** [{res.get('status', 'OK')}]: {res.get('output', 'Sin salida')}")

        output_parts.append(f"\n### Veredicto del Asesor:")
        output_parts.append(f"Estado: **{advisor_review.get('verdict', 'APROBADO')}**")
        output_parts.append(f"Notas del Asesor: {advisor_review.get('notes', 'Sin objeciones.')}")
        return "\n".join(output_parts)

if __name__ == "__main__":
    orchestrator = AdvisorOrchestrator()
    res = asyncio.run(orchestrator.execute_large_task("Investigar 12 competidores y estructurar reporte técnico", budget_limit=0.50))
    print(json.dumps(res, indent=2, ensure_ascii=False))
