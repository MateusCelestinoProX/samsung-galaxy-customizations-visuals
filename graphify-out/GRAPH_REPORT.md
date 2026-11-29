# Graph Report - samsung-galaxy-customizations-visuals  (2026-11-29)

## Corpus Check
- 10 files · ~143,580 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 56 nodes · 67 edges · 8 communities
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `7ea76baf`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- apply_vanta_pro.py
- Arquitetura Técnica: VantaPro One UI Customization
- Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)
- cleanup_themes.py
- Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)
- verify_telemetry.py
- MainActivity.java
- apply_vanta_icons.py

## God Nodes (most connected - your core abstractions)
1. `Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)` - 7 edges
2. `Arquitetura Técnica: VantaPro One UI Customization` - 6 edges
3. `adb_shell()` - 5 edges
4. `main()` - 5 edges
5. `adb()` - 4 edges
6. `main()` - 4 edges
7. `Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)` - 4 edges
8. `MainActivity` - 3 edges
9. `adb()` - 3 edges
10. `tap()` - 3 edges

## Surprising Connections (you probably didn't know these)
- None detected - all connections are within the same source files.

## Import Cycles
- None detected.

## Communities (8 total, 0 thin omitted)

### Community 0 - "apply_vanta_pro.py"
Cohesion: 0.44
Nodes (7): adb_shell(), configure_all_targets(), main(), VantaPro Quick Panel Auto-Installer One UI 6.x / Android 14 Theme Park…, set_blur_zero(), set_color_for_target(), tap()

### Community 1 - "Arquitetura Técnica: VantaPro One UI Customization"
Cohesion: 0.25
Nodes (7): 1. Visão Geral do Sistema, 2. Pilha de Tecnologia e Injeção, 3. Desafio da Ilegibilidade e Solução Estrutural, 4. Dinâmica dos Toggles (Quick Settings), 5. Auditoria de Pixels em Tempo Real, Arquitetura Técnica: VantaPro One UI Customization, Mapeamento Preciso de Camadas:

### Community 2 - "Samsung Galaxy Customizations Visuals (One UI 6 / Android 14)"
Cohesion: 0.15
Nodes (12): 1. `VantaPro` (Pure Super AMOLED + Neon Red Glow), 2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`), 📊 Auditoria Espectral de Pixels (Telemetria ao Vivo), 📸 Demonstração Visual (Amostragem em Hardware Real), Especificações de Design:, 📂 Estrutura do Repositório, Execução em 1 Clique:, 🛠️ Instalação e Automação (+4 more)

### Community 3 - "cleanup_themes.py"
Cohesion: 0.67
Nodes (5): adb(), delete_next_card(), dump_themes(), main(), Theme Park Safe Cleanup Script Preserves VantaPro and deletes temporary test…

### Community 4 - "Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)"
Cohesion: 0.40
Nodes (4): 1. Navegação Principal, 2. Seletor de Cores (Color Picker Dialog), 3. Elementos do Quick Panel (Paleta VantaPro), Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)

### Community 5 - "verify_telemetry.py"
Cohesion: 0.67
Nodes (3): adb(), main(), Telemetry & Spectral Pixel Verifier for VantaPro Connects via ADB, expands…

### Community 6 - "MainActivity.java"
Cohesion: 0.47
Nodes (4): android.app.Activity, android.os.Bundle, Override, MainActivity

### Community 8 - "apply_vanta_icons.py"
Cohesion: 0.70
Nodes (4): adb(), main(), VantaIcons Theme Park Automator Imports and applies Vanta Glass Icons to One UI…, tap()

## Knowledge Gaps
- **16 isolated node(s):** `📸 Demonstração Visual (Amostragem em Hardware Real)`, `Especificações de Design:`, `2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`)`, `📊 Auditoria Espectral de Pixels (Telemetria ao Vivo)`, `Pré-requisitos:` (+11 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 25 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **What connects `📸 Demonstração Visual (Amostragem em Hardware Real)`, `Especificações de Design:`, `2. Pacote de Ícones (`Vanta Glass Icons` & `ReVanced Icon Pack Studio`)` to the rest of the system?**
  _16 weakly-connected nodes found - possible documentation gaps or missing edges._