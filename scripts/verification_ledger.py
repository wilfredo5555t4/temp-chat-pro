#!/usr/bin/env python3
"""
Imperial Chat Pro - Verification Ledger Module
Registro inmutable de eventos, firmas de hash y estado de verificación.
"""

import hashlib
import json
import time
from typing import List, Dict, Any

class VerificationLedger:
    def __init__(self):
        self.ledger: List[Dict[str, Any]] = []

    def record_event(self, task_id: str, event_type: str, payload: Dict[str, Any]) -> str:
        timestamp = time.time()
        prev_hash = self.ledger[-1]["hash"] if self.ledger else "GENESIS_HASH"
        
        event_body = {
            "index": len(self.ledger),
            "task_id": task_id,
            "event_type": event_type,
            "payload": payload,
            "timestamp": timestamp,
            "prev_hash": prev_hash
        }
        
        event_str = json.dumps(event_body, sort_keys=True)
        event_hash = hashlib.sha256(event_str.encode("utf-8")).hexdigest()
        event_body["hash"] = event_hash
        
        self.ledger.append(event_body)
        return event_hash

    def verify_results(self, task_id: str, worker_results: List[Dict[str, Any]]) -> Dict[str, Any]:
        task_events = [e for e in self.ledger if e["task_id"] == task_id]
        passed = sum(1 for r in worker_results if r.get("status") == "PASS")
        total = len(worker_results)
        
        summary = {
            "ledger_events_count": len(task_events),
            "total_subtasks": total,
            "passed_subtasks": passed,
            "verification_ratio": round(passed / max(total, 1), 2),
            "ledger_checksum": self.ledger[-1]["hash"] if self.ledger else "0x0000"
        }
        return summary
