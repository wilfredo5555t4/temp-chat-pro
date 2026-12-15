#!/usr/bin/env python3
"""
Imperial Chat Pro - Buzz Channel Manager Module
Workspace colaborativo para canales públicos, privados, DMs y miembros (humanos y agentes).
"""

import time
import uuid
from typing import List, Dict, Any, Optional

class BuzzChannel:
    def __init__(self, channel_id: str, name: str, is_private: bool = False, topic: str = ""):
        self.channel_id = channel_id
        self.name = name
        self.is_private = is_private
        self.topic = topic
        self.members: List[str] = [] # Agent or Human IDs
        self.messages: List[Dict[str, Any]] = []

class ChannelManager:
    def __init__(self):
        self.channels: Dict[str, BuzzChannel] = {}
        # Sembrar canal general
        self.create_channel("general", "Canal general de discusión humana y de agentes", is_private=False)
        self.create_channel("investigacion", "Canal para orquestación de agentes", is_private=False)

    def create_channel(self, name: str, topic: str = "", is_private: bool = False) -> BuzzChannel:
        channel_id = f"chan-{uuid.uuid4().hex[:6]}"
        channel = BuzzChannel(channel_id, name, is_private, topic)
        self.channels[channel_id] = channel
        return channel

    def post_message(self, channel_id: str, sender_id: str, sender_name: str, content: str, is_agent: bool = True) -> Dict[str, Any]:
        if channel_id not in self.channels:
            # Buscar por nombre si no se envió el ID exacto
            found = [c for c in self.channels.values() if c.name.lower() == channel_id.lower()]
            if found:
                channel = found[0]
            else:
                channel = self.create_channel(channel_id)
        else:
            channel = self.channels[channel_id]

        msg_id = f"msg-{uuid.uuid4().hex[:8]}"
        msg = {
            "msg_id": msg_id,
            "channel_id": channel.channel_id,
            "channel_name": channel.name,
            "sender_id": sender_id,
            "sender_name": sender_name,
            "is_agent": is_agent,
            "content": content,
            "timestamp": time.time()
        }
        channel.messages.append(msg)
        return msg

    def get_channel_messages(self, channel_id: str) -> List[Dict[str, Any]]:
        if channel_id in self.channels:
            return self.channels[channel_id].messages
        found = [c for c in self.channels.values() if c.name.lower() == channel_id.lower()]
        if found:
            return found[0].messages
        return []

    def list_channels(self) -> List[Dict[str, Any]]:
        return [
            {
                "channel_id": c.channel_id,
                "name": c.name,
                "is_private": c.is_private,
                "topic": c.topic,
                "messages_count": len(c.messages)
            }
            for c in self.channels.values()
        ]
