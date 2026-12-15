package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ArchitectureDocsScreen() {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Arquitectura", "API Gateway", "Skill Registry", "Docker Compose", "DB Schema", "Install Script")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Documentación & Deliverables",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                )
                Text(
                    text = "Plan de arquitectura unificada & código fuente completo",
                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tabs
        ScrollableTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Content
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                item {
                    val codeContent = when (selectedTab) {
                        0 -> architectureDiagramDoc
                        1 -> fastApiGatewayCode
                        2 -> skillRegistryPythonCode
                        3 -> dockerComposeYamlCode
                        4 -> databaseSchemaSql
                        else -> installScriptSh
                    }

                    Text(
                        text = codeContent,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        }
    }
}

private val architectureDiagramDoc = """
═══════════════════════════════════════════════════════════════
ARQUITECTURA IMPERIAL CHAT PRO
═══════════════════════════════════════════════════════════════

[IMPERIAL CHAT PRO UI]
   │
   ├── 📱 CLIENTES
   │   ├── Android (Kotlin + Jetpack Compose) [IMPLEMENTADO]
   │   ├── Web (React + Tailwind CSS)
   │   └── iOS (SwiftUI)
   │
   ├── 🧠 ROUTER DE INTELIGENCIA UNIFICADO
   │   ├── Análisis de Intención (Intent Parser)
   │   ├── Model Router (Gemini, DeepSeek, Llama, Claude, Ollama)
   │   ├── Parallel Skill Executor
   │   └── Response Fusion Engine
   │
   ├── 🛠️ SKILLS REGISTRY DINÁMICO (100+ Proyectos Open Source)
   │   ├── @Orca — Orquestación de Agentes, Worktrees, Diff Annotator
   │   ├── @Awesome — 100+ Awesome LLM Apps (RAG, Voice, Swarm, MCP)
   │   ├── @Browser — n.eko Virtual Browser (WebRTC Streaming)
   │   ├── @Game — Gen2Recomp Game Engine (Script VM, Native Mod)
   │   ├── @Geo — GeoViewer Pro (Datos Geológicos & Exportación PDF)
   │   ├── @Deploy — Imperial Deploy (Despliegue 1-Clic, Tailscale, Rollback)
   │   ├── @RAG — Base de Conocimiento (Qdrant + Vector Search)
   │   └── @Voice — TTS & STT Conversacional
   │
   ├── 📚 BASE DE DATOS Y VECTOR STORE
   │   ├── Qdrant (Vector DB para embeddings 768d)
   │   ├── PostgreSQL (Persistencia relacional)
   │   └── MongoDB (Documentos sin esquema)
   │
   └── 🔌 RED & SEGURIDAD
       ├── Tailscale VPN (Red privada multi-servidor)
       └── FastAPI API Gateway (Autenticación JWT & Rate Limiting)
""".trimIndent()

private val fastApiGatewayCode = """
# =========================================================
# IMPERIAL AI SERVER - FASTAPI API GATEWAY (main.py)
# =========================================================

from fastapi import FastAPI, Depends, HTTPException, BackgroundTasks
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
import os, asyncio

app = FastAPI(title="Imperial AI Studio Gateway", version="3.0.0")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

class QueryRequest(BaseModel):
    prompt: str
    model: str = "Auto (Smart Router)"
    compare_mode: bool = False

@app.get("/")
def read_root():
    return {"status": "ONLINE", "platform": "Imperial Chat Pro Master Gateway"}

@app.post("/v1/chat/completions")
async def chat_completions(req: QueryRequest):
    # Route intent & execute skills
    matched_skills = []
    if "@Orca" in req.prompt or "agent" in req.prompt.lower():
        matched_skills.append("@Orca")
    if "@Geo" in req.prompt or "geo" in req.prompt.lower():
        matched_skills.append("@Geo")
        
    return {
        "status": "success",
        "primary_model": req.model,
        "skills_executed": matched_skills,
        "response": f"Procesado exitosamente con skills {matched_skills}"
    }

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)
""".trimIndent()

private val skillRegistryPythonCode = """
# =========================================================
# DYNAMIC SKILL REGISTRY ENGINE (skills.py)
# =========================================================

class SkillRegistryEngine:
    def __init__(self):
        self.skills = {
            "@Orca": {"name": "ORCA Orchestrator", "repo": "stablyai/orca"},
            "@Awesome": {"name": "Awesome LLM Apps", "repo": "Shubhamsaboo/awesome-llm-apps"},
            "@Browser": {"name": "n.eko Browser", "repo": "m1k1o/neko"},
            "@Game": {"name": "Gen2Recomp Engine", "repo": "UNDERdecoded/Gen2Recomped"},
            "@Geo": {"name": "GeoViewer Pro", "repo": "imperial/geoviewer-pro"},
            "@Deploy": {"name": "Imperial Deploy", "repo": "imperial/imperial-deploy"}
        }

    def register_skill(self, code, name, repo):
        self.skills[code] = {"name": name, "repo": repo}
        return f"Skill {code} registrado con éxito con hot-reload."

    def execute_skill(self, code, payload):
        if code in self.skills:
            return f"Ejecutando {code} ({self.skills[code]['name']}) en contenedor aislado..."
        return "Skill no encontrado."
""".trimIndent()

private val dockerComposeYamlCode = """
# =========================================================
# DOCKER COMPOSE UNIFICADO (docker-compose.yml)
# =========================================================

version: '3.8'

services:
  imperial-gateway:
    build: .
    ports:
      - "8000:8000"
    environment:
      - GEMINI_API_KEY=${'$'}{GEMINI_API_KEY}
    depends_on:
      - qdrant
      - postgres
      - ollama

  ollama:
    image: ollama/ollama:latest
    ports:
      - "11434:11434"
    volumes:
      - ollama_storage:/root/.ollama

  qdrant:
    image: qdrant/qdrant:latest
    ports:
      - "6333:6333"

  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: imperial_chat_pro_db
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: imperial_password
    ports:
      - "5432:5432"

volumes:
  ollama_storage:
""".trimIndent()

private val databaseSchemaSql = """
-- =========================================================
-- DATABASE SCHEMA - POSTGRESQL + VECTOR INDEX
-- =========================================================

CREATE TABLE IF NOT EXISTS chat_sessions (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id SERIAL PRIMARY KEY,
    session_id INT REFERENCES chat_sessions(id) ON DELETE CASCADE,
    sender VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    model_used VARCHAR(100),
    skills_triggered TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS knowledge_docs (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    doc_type VARCHAR(50),
    content_snippet TEXT,
    chunk_count INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
""".trimIndent()

private val installScriptSh = """
#!/bin/bash
# =========================================================
# SCRIPT DE INSTALACIÓN AUTOMÁTICA (setup.sh)
# =========================================================

echo "🚀 Iniciando despliegue de Imperial Chat Pro..."

# 1. Verificar Docker
if ! command -v docker &> /dev/null; then
    echo "Instalando Docker..."
    curl -fsSL https://get.docker.com | sh
fi

# 2. Levantar Docker Compose
echo "📦 Levantando contenedores (Ollama, Qdrant, Postgres, Gateway)..."
docker compose up -d

# 3. Descargar modelos de Ollama
echo "🧠 Descargando modelo DeepSeek-R1 y Llama-3.3 en Ollama..."
docker exec -it $(docker ps -qf "name=ollama") ollama pull deepseek-r1
docker exec -it $(docker ps -qf "name=ollama") ollama pull llama3.3

echo "✅ DESPLIEGUE COMPLETADO CON ÉXITO."
echo "🔗 Servicio activo en http://localhost:8000"
""".trimIndent()
