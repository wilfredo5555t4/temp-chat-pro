package com.example.engine

import com.example.data.local.HlHomelabProjectEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class HlHardwareItem(
    val id: String,
    val name: String,
    val category: String, // "COMPUTE_MINI_PC", "COMPUTE_RACK_SERVER", "NETWORK_SWITCH", "STORAGE_NAS", "POWER_UPS"
    val tierLevel: String, // "TIER_1_BUDGET", "TIER_2_PROSUMER", "TIER_3_ENTERPRISE"
    val specs: String,
    val priceUsd: Double,
    val powerWattsTdp: Int,
    val vendor: String,
    val recommendedRole: String
)

data class HlSubnetVlan(
    val vlanId: Int,
    val name: String,
    val cidr: String,
    val gateway: String,
    val purpose: String,
    val dhcpPool: String
)

class HlBuilderEngine {

    val hardwareCatalog = listOf(
        // Tier 1 Budget Starter
        HlHardwareItem(
            id = "hw-001",
            name = "Beelink Mini S12 Pro (Intel N100)",
            category = "COMPUTE_MINI_PC",
            tierLevel = "TIER_1_BUDGET",
            specs = "4 Cores @ 3.4GHz, 16GB DDR4, 500GB PCIe 3.0 NVMe, Dual HDMI, 1GbE LAN",
            priceUsd = 169.0,
            powerWattsTdp = 15,
            vendor = "Amazon / Beelink",
            recommendedRole = "Proxmox VE Standalone, AdGuard Home, Pi-hole, Traefik, Docker Home Assistant"
        ),
        HlHardwareItem(
            id = "hw-002",
            name = "TP-Link TL-SG108E Easy Smart Switch 8-Port",
            category = "NETWORK_SWITCH",
            tierLevel = "TIER_1_BUDGET",
            specs = "8x Gigabit RJ45 Ports, VLAN Tagging (802.1Q), QoS, IGMP Snooping",
            priceUsd = 29.99,
            powerWattsTdp = 4,
            vendor = "TP-Link",
            recommendedRole = "Switch de acceso para segmentar VLAN de gestión e IoT"
        ),
        HlHardwareItem(
            id = "hw-003",
            name = "Crucial P3 Plus 2TB PCIe Gen4 NVMe SSD",
            category = "STORAGE_NAS",
            tierLevel = "TIER_1_BUDGET",
            specs = "Hasta 5000 MB/s lectura, 3D NAND, formato M.2 2280",
            priceUsd = 119.99,
            powerWattsTdp = 5,
            vendor = "Crucial",
            recommendedRole = "Almacenamiento de VMs y Contenedores LXC de alta velocidad"
        ),

        // Tier 2 Prosumer Cluster
        HlHardwareItem(
            id = "hw-004",
            name = "Minisforum MS-01 Workstation Mini PC",
            category = "COMPUTE_MINI_PC",
            tierLevel = "TIER_2_PROSUMER",
            specs = "Intel Core i9-13900H (14 Cores / 20 Threads), 64GB DDR5, Dual 10GbE SFP+ & Dual 2.5GbE",
            priceUsd = 789.0,
            powerWattsTdp = 65,
            vendor = "Minisforum",
            recommendedRole = "Nodo de cómputo para Proxmox VE HA Cluster y Ceph Hyperconverged"
        ),
        HlHardwareItem(
            id = "hw-005",
            name = "MikroTik CRS305-1G-4S+IN Managed Switch",
            category = "NETWORK_SWITCH",
            tierLevel = "TIER_2_PROSUMER",
            specs = "4x 10Gbps SFP+ Cages, 1x Gigabit RJ45, RouterOS / SwitchOS dual boot",
            priceUsd = 149.0,
            powerWattsTdp = 12,
            vendor = "MikroTik",
            recommendedRole = "Backbone 10GbE para almacenamiento SAN / NFS / iSCSI de baja latencia"
        ),
        HlHardwareItem(
            id = "hw-006",
            name = "TrueNAS Custom Mini-ITX 4-Bay ZFS Server",
            category = "STORAGE_NAS",
            tierLevel = "TIER_2_PROSUMER",
            specs = "Intel Core i5-12400, 32GB ECC RAM, 4x 8TB Seagate IronWolf Pro en RAID-Z2 (16TB Útiles)",
            priceUsd = 890.0,
            powerWattsTdp = 55,
            vendor = "Custom Build / Seagate",
            recommendedRole = "Storage Pool principal con snapshots inmutables ZFS y copias de seguridad 3-2-1"
        ),
        HlHardwareItem(
            id = "hw-007",
            name = "CyberPower CP1500PFCLCD Sinewave UPS 1500VA/1000W",
            category = "POWER_UPS",
            tierLevel = "TIER_2_PROSUMER",
            specs = "Onda senoidal pura, 12 tomas, puerto USB para Network UPS Tools (NUT) con auto-shutdown",
            priceUsd = 219.95,
            powerWattsTdp = 0,
            vendor = "CyberPower",
            recommendedRole = "Protección eléctrica con apagado ordenado automático ante corte de luz"
        ),

        // Tier 3 Enterprise Datacenter
        HlHardwareItem(
            id = "hw-008",
            name = "Dell PowerEdge R740xd 2U Rack Server (Refurbished)",
            category = "COMPUTE_RACK_SERVER",
            tierLevel = "TIER_3_ENTERPRISE",
            specs = "2x Intel Xeon Gold 6138 (40 Cores / 80 Threads), 128GB ECC DDR4, 12x 3.5\" Bays, iDRAC9 Enterprise",
            priceUsd = 1650.0,
            powerWattsTdp = 280,
            vendor = "Dell / ServerMonkey",
            recommendedRole = "Nodo de virtualización pesado, Kubernetes bare-metal y LLM local ROCm/GPU"
        ),
        HlHardwareItem(
            id = "hw-009",
            name = "Ubiquiti UniFi Pro Aggregation 28-Port 10G/25G SFP28 Switch",
            category = "NETWORK_SWITCH",
            tierLevel = "TIER_3_ENTERPRISE",
            specs = "28x 10G SFP+ Ports, 4x 25G SFP28 Ports, Capacidad switching 760 Gbps, Redundant PSU",
            priceUsd = 899.0,
            powerWattsTdp = 40,
            vendor = "Ubiquiti",
            recommendedRole = "Switch de agregación central para centro de datos casero y enlaces a 25 Gbps"
        ),
        HlHardwareItem(
            id = "hw-010",
            name = "APC Smart-UPS On-Line 3000VA 208V/120V 2U Rackmount",
            category = "POWER_UPS",
            tierLevel = "TIER_3_ENTERPRISE",
            specs = "Doble conversión online, cero tiempo de transferencia, tarjeta de red SNMP de gestión",
            priceUsd = 1850.0,
            powerWattsTdp = 0,
            vendor = "Schneider Electric / APC",
            recommendedRole = "Alimentación ininterrumpida de grado bancario para rack de 24U/42U"
        )
    )

    val defaultVlans = listOf(
        HlSubnetVlan(
            vlanId = 10,
            name = "VLAN 10 - MGMT & Infra",
            cidr = "192.168.10.0/24",
            gateway = "192.168.10.1",
            purpose = "iDRAC, IPMI, switches de gestión, Proxmox VE Web UI, TrueNAS GUI",
            dhcpPool = "192.168.10.100 - 192.168.10.150"
        ),
        HlSubnetVlan(
            vlanId = 20,
            name = "VLAN 20 - Trusted LAN & Workstations",
            cidr = "192.168.20.0/24",
            gateway = "192.168.20.1",
            purpose = "Laptops personales, PCs de escritorio, dispositivos de trabajo seguros",
            dhcpPool = "192.168.20.50 - 192.168.20.200"
        ),
        HlSubnetVlan(
            vlanId = 30,
            name = "VLAN 30 - Server Services & Docker",
            cidr = "192.168.30.0/24",
            gateway = "192.168.30.1",
            purpose = "Contenedores Docker, pods K8s, bases de datos PostgreSQL, APIs locales, Qdrant",
            dhcpPool = "Estáticas asignadas vía CIDR /24"
        ),
        HlSubnetVlan(
            vlanId = 40,
            name = "VLAN 40 - IoT & Untrusted Devices",
            cidr = "192.168.40.0/24",
            gateway = "192.168.40.1",
            purpose = "Bombillas inteligentes, cámaras RTSP (aisladas de internet), Smart TVs",
            dhcpPool = "192.168.40.10 - 192.168.40.250"
        ),
        HlSubnetVlan(
            vlanId = 99,
            name = "VLAN 99 - SAN / 10G Storage & Ceph",
            cidr = "10.10.99.0/24",
            gateway = "Sin Gateway (No Enrutable)",
            purpose = "Tráfico dedicado MTU 9000 (Jumbo Frames) para iSCSI, NFS y replicación Ceph",
            dhcpPool = "Estáticas punto a punto"
        )
    )

    private val _projects = MutableStateFlow<List<HlHomelabProjectEntity>>(
        listOf(
            HlHomelabProjectEntity(
                projectId = "hl-proj-01",
                name = "Titan Proxmox Cluster & ZFS SAN",
                tierLevel = "TIER_2_PROSUMER",
                subnetCidr = "192.168.10.0/24",
                vlanCount = 5,
                totalPowerWatts = 210,
                totalCostUsd = 2147.0,
                nodeCount = 3,
                primaryHypervisor = "Proxmox VE 8.2 (3-Node HA Cluster)",
                storageTopology = "TrueNAS SCALE RAID-Z2 (16TB) + Ceph NVMe Pool",
                networkTopologyJson = "{\"router\": \"OPNsense Mini PC\", \"core_switch\": \"MikroTik 10GbE SFP+\", \"vlans\": [10, 20, 30, 40, 99]}",
                billOfMaterialsJson = """
                    [
                      {"item": "3x Minisforum MS-01 (i9-13900H / 64GB)", "cost": 2367.0, "watts": 195},
                      {"item": "1x MikroTik CRS305 10GbE Switch", "cost": 149.0, "watts": 12},
                      {"item": "1x CyberPower 1500VA Sinewave UPS", "cost": 219.95, "watts": 0},
                      {"item": "Cables DAC 10G SFP+ & Cat6a", "cost": 65.0, "watts": 0}
                    ]
                """.trimIndent()
            ),
            HlHomelabProjectEntity(
                projectId = "hl-proj-02",
                name = "Budget EcoLab Intel N100",
                tierLevel = "TIER_1_BUDGET",
                subnetCidr = "192.168.1.0/24",
                vlanCount = 3,
                totalPowerWatts = 28,
                totalCostUsd = 318.99,
                nodeCount = 1,
                primaryHypervisor = "Proxmox VE 8.2 Single Node",
                storageTopology = "Crucial 2TB NVMe + External Backup HDD",
                networkTopologyJson = "{\"router\": \"ISP Modem en Modo Bridge + OpenWrt\", \"switch\": \"TP-Link Smart 8P\"}",
                billOfMaterialsJson = """
                    [
                      {"item": "Beelink Mini S12 Pro (N100, 16GB)", "cost": 169.0, "watts": 15},
                      {"item": "Crucial P3 Plus 2TB NVMe", "cost": 119.99, "watts": 5},
                      {"item": "TP-Link 8-Port Smart Switch", "cost": 29.99, "watts": 4}
                    ]
                """.trimIndent()
            )
        )
    )
    val projects: StateFlow<List<HlHomelabProjectEntity>> = _projects.asStateFlow()

    fun generateHomelabPlan(tier: String, purpose: String): HlHomelabProjectEntity {
        val normalizedTier = when (tier.uppercase()) {
            "TIER 1", "1", "BUDGET" -> "TIER_1_BUDGET"
            "TIER 3", "3", "ENTERPRISE" -> "TIER_3_ENTERPRISE"
            else -> "TIER_2_PROSUMER"
        }

        val items = hardwareCatalog.filter { it.tierLevel == normalizedTier }
        val cost = items.sumOf { it.priceUsd }
        val watts = items.sumOf { it.powerWattsTdp }

        val newProject = HlHomelabProjectEntity(
            projectId = "hl-plan-${UUID.randomUUID().toString().take(6)}",
            name = "Homelab Plan - ${if (normalizedTier == "TIER_1_BUDGET") "Budget Starter" else if (normalizedTier == "TIER_3_ENTERPRISE") "Enterprise Datacenter" else "Prosumer Cluster"}",
            tierLevel = normalizedTier,
            subnetCidr = if (normalizedTier == "TIER_3_ENTERPRISE") "10.0.0.0/16" else "192.168.10.0/24",
            vlanCount = if (normalizedTier == "TIER_3_ENTERPRISE") 6 else 4,
            totalPowerWatts = watts,
            totalCostUsd = cost,
            nodeCount = if (normalizedTier == "TIER_1_BUDGET") 1 else if (normalizedTier == "TIER_2_PROSUMER") 3 else 5,
            primaryHypervisor = if (normalizedTier == "TIER_1_BUDGET") "Proxmox VE Single Node" else if (normalizedTier == "TIER_2_PROSUMER") "Proxmox VE HA 3-Node Cluster" else "K8s Bare Metal + Proxmox Enterprise",
            storageTopology = if (normalizedTier == "TIER_1_BUDGET") "Local NVMe ZFS Mirror" else if (normalizedTier == "TIER_2_PROSUMER") "TrueNAS SCALE + Ceph 10G" else "Pure ZFS SAN 25G Dual Fabric",
            networkTopologyJson = "{\"tier\": \"$normalizedTier\", \"purpose\": \"$purpose\"}",
            billOfMaterialsJson = items.joinToString(prefix = "[", postfix = "]") {
                "{\"name\": \"${it.name}\", \"category\": \"${it.category}\", \"price\": ${it.priceUsd}, \"watts\": ${it.powerWattsTdp}}"
            }
        )

        _projects.value = listOf(newProject) + _projects.value
        return newProject
    }
}
