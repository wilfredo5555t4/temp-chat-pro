#!/usr/bin/env python3
"""
Imperial Chat Pro - Unified Search Engine Module
Búsqueda unificada a través de conversación, código, ejecuciones de CI y aprobaciones.
"""

from typing import List, Dict, Any

class SearchEngine:
    def __init__(self, channel_manager=None, event_log=None):
        self.channel_manager = channel_manager
        self.event_log = event_log

    def search_all(self, query: str) -> Dict[str, Any]:
        query_lower = query.lower()
        
        conversation_matches = []
        if self.channel_manager:
            for ch in self.channel_manager.channels.values():
                for msg in ch.messages:
                    if query_lower in msg.get("content", "").lower():
                        conversation_matches.append(msg)

        event_matches = []
        if self.event_log:
            for evt in self.event_log.events:
                if query_lower in str(evt.get("details", "")).lower() or query_lower in evt.get("event_type", "").lower():
                    event_matches.append(evt)

        return {
            "query": query,
            "conversations_found": len(conversation_matches),
            "events_found": len(event_matches),
            "conversation_samples": conversation_matches[:5],
            "event_samples": event_matches[:5]
        }
