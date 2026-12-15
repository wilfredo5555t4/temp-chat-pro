#!/usr/bin/env python3
"""
Imperial Chat Pro - Agent Identity Module
Identidades de agentes autónomos con sus propias claves, roles y firma criptográfica.
"""

import hashlib
import uuid
import time
from typing import Dict, Any, List

class AgentIdentity:
    def __init__(self, agent_id: str, name: str, role: str, capabilities: List[str]):
        self.agent_id = agent_id
        self.name = name
        self.role = role
        self.capabilities = capabilities
        self.public_key_fingerprint = hashlib.sha256(f"KEY-{agent_id}-{time.time()}".encode("utf-8")).hexdigest()[:16]

    def sign_action(self, action_payload: Dict[str, Any]) -> str:
        data_str = f"{self.agent_id}:{self.public_key_fingerprint}:{action_payload}"
        return hashlib.sha256(data_str.encode("utf-8")).hexdigest()

class AgentIdentityRegistry:
    def __init__(self):
        self.agents: Dict[str, AgentIdentity] = {}
        # Sembrar agentes principales
        self.register_agent("Orca-Master", "Orquestador Principal", ["task_decomposition", "worker_dispatch"])
        self.register_agent("Claude-Advisor", "Asesor de Calidad", ["plan_review", "result_verdict"])
        self.register_agent("Gemini-Worker-01", "Trabajador de Datos", ["web_scraping", "rag_indexing"])

    def register_agent(self, name: str, role: str, capabilities: List[str]) -> AgentIdentity:
        agent_id = f"agent-{uuid.uuid4().hex[:6]}"
        identity = AgentIdentity(agent_id, name, role, capabilities)
        self.agents[agent_id] = identity
        return identity

    def get_agent(self, agent_id: str) -> Optional[AgentIdentity]:
        return self.agents.get(agent_id)

    def list_agents(self) -> List[Dict[str, Any]]:
        return [
            {
                "agent_id": a.agent_id,
                "name": a.name,
                "role": a.role,
                "capabilities": a.capabilities,
                "key_fingerprint": a.public_key_fingerprint
            }
            for a in self.agents.values()
        ]
