#!/usr/bin/env python3
"""
Imperial Chat Pro - Event Log Module
Registro firmado e inalterable de todos los eventos del workspace Buzz.
"""

import hashlib
import json
import time
from typing import List, Dict, Any

class EventLog:
    def __init__(self):
        self.events: List[Dict[str, Any]] = []

    def append_event(self, actor_id: str, actor_name: str, event_type: str, details: Dict[str, Any], signature: str = "") -> Dict[str, Any]:
        timestamp = time.time()
        prev_hash = self.events[-1]["current_hash"] if self.events else "GENESIS_EVENT_HASH"

        raw_data = f"{len(self.events)}:{actor_id}:{event_type}:{details}:{timestamp}:{prev_hash}"
        current_hash = hashlib.sha256(raw_data.encode("utf-8")).hexdigest()

        event_entry = {
            "index": len(self.events),
            "actor_id": actor_id,
            "actor_name": actor_name,
            "event_type": event_type,
            "details": details,
            "signature": signature or current_hash[:16],
            "timestamp": timestamp,
            "prev_hash": prev_hash,
            "current_hash": current_hash
        }
        self.events.append(event_entry)
        return event_entry

    def get_recent_events(self, limit: int = 50) -> List[Dict[str, Any]]:
        return self.events[-limit:]
