# Imperial Chat Pro — Advisor Orchestrator & Buzz Workspace

## Arquitectura de 3 Niveles (Advisor Orchestrator Worker)

1. **Orquestador (Modelo Fuerte)**: Recibe la consulta compleja del usuario, planifica en sub-briefs y despacha a los trabajadores.
2. **Trabajadores Paralelos (Gemini 3.5 Flash)**: Ejecutan de forma concurrente cada una de las subtareas del plan.
3. **Asesor (Claude 3.5 Sonnet / Gemini)**: Evalúa el plan pre-despacho y audita los resultados entregados emitiendo un veredicto firmado.

### Módulos Incluidos en `/scripts`
- `orchestrator.py`: Orquestación y descomposición de tareas.
- `worker_manager.py`: Despacho paralelo a trabajadores Gemini Flash.
- `advisor_consult.py`: Evaluación pre y post-ejecución.
- `verification_ledger.py`: Registro de checksums y tasa de éxito.
- `budget_tracker.py`: Control y desglose de gasto en USD ($) por token.
- `brief.py`: Plantillas de tareas autocontenidas.

---

## Workspace Colaborativo (Buzz)

- **Canales**: Gestión de canales públicos y privados (`#general`, `#investigacion`).
- **Agentes como Miembros**: Agentes con claves únicas y firma criptográfica de acciones.
- **Git Integrado**: Estado en tiempo real del repositorio, PRs y CI.
- **Workflows Automatizados**: Ejecución de disparadores YAML.
- **Búsqueda Unificada**: Consulta global de conversaciones, eventos de auditoría y código.
- **Audit Trail Inmutable**: Cadena Hash de eventos firmados con verificación anti-tamper.

### Módulos Incluidos en `/scripts`
- `channel_manager.py`: Canales y mensajes.
- `agent_identity.py`: Registro e identidad de agentes.
- `event_log.py`: Log criptográfico de eventos.
- `workflow_engine.py`: Motor de workflows YAML.
- `git_integration.py`: Integración Git status y PRs.
- `search_engine.py`: Búsqueda unificada multi-entidad.
- `audit_trail.py`: Reportes e integridad de firma.

---

## Integración en la UI Android (Jetpack Compose)

Imperial Chat Pro incluye dos pantallas dedicate M3:
1. **Advisor Orchestrator Screen**: Permite lanzar tareas grandes, ver el plan del orquestador, el dictamen del Asesor, el despacho paralelo de trabajadores y el presupuesto en USD.
2. **Buzz Workspace Screen**: Permite interactuar en el canal colaborativo con agentes autónomos, ver la cadena de auditoría firmada, ejecutar workflows YAML y consultar el estado Git real.
