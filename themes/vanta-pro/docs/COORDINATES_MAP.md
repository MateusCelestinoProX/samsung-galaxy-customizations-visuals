# Mapeamento de Coordenadas - Samsung Theme Park (One UI 6)

Dispositivo de Referência: **Samsung Galaxy S22 Ultra (`SM-S908E`)**  
Resolução Física: **1440 x 3088 px** | Densidade: **600 dpi** (Physical 450)

---

## 1. Navegação Principal
| Elemento | Ação | Coordenadas (X, Y) | Bounds |
| :--- | :--- | :--- | :--- |
| **Aba Quick Panel** | Toque na aba inferior | `(795, 2920)` | `[615, 2821][976, 3088]` |
| **Botão Create New** | Iniciar criação de tema | `(793, 2703)` | `[613, 2658][974, 2749]` |
| **Alternador Modo Noite/Dia** | Toque no ícone da Lua/Sol | `(1170, 220)` | `[1080, 130][1260, 310]` |
| **Botão Salvar / Compilar** | Toque no ícone de Download | `(1350, 220)` | `[1260, 130][1440, 310]` |
| **Input Nome do Tema** | Campo de texto de salvamento | `(720, 2513)` | `[126, 2401][1314, 2626]` |
| **Botão OK de Salvar** | Confirmação de compilação | `(1017, 2908)` | `[720, 2818][1314, 2998]` |
| **Card #1 do Tema** | Seleção na grade | `(253, 740)` | `[38, 363][468, 1188]` |
| **Botão Apply** | Aplicação no Bottom Sheet | `(1017, 2908)` | `[720, 2833][1314, 2983]` |
| **Botão Delete** | Exclusão no Bottom Sheet | `(324, 2908)` | `[126, 2833][522, 2983]` |

---

## 2. Seletor de Cores (Color Picker Dialog)
| Elemento | Ação | Coordenadas (X, Y) |
| :--- | :--- | :--- |
| **Campo Hexadecimal** | Foco para digitação de código de cor | `(1027, 1063)` |
| **Botão OK do Seletor** | Confirmar cor escolhida | `(1017, 2953)` |
| **Botão Cancelar** | Cancelar seleção | `(420, 2953)` |

---

## 3. Elementos do Quick Panel (Paleta VantaPro)
| Elemento Visual | Alvo | Coordenadas (X, Y) | Cor Injetada |
| :--- | :--- | :--- | :--- |
| **Fundo Principal (Main BG)** | Superfície total do Quick Panel | `(770, 822)` | `#000000` |
| **Barra Superior / Horário** | Top Header & Time Area | `(827, 766)` | `#000000` |
| **Cartão de Notificação** | Fundo do container de notificação | `(522, 1682)` | `#000000` |
| **Título da Notificação** | Nome do app e remetente | `(919, 1586)` | `#FFFFFF` |
| **Corpo da Notificação** | Mensagem / descrição | `(373, 1969)` | `#CBD5E1` |
| **Pílula Ativa (Fundo)** | Fundo do botão quando ativado | `(398, 1108)` | `#FFFFFF` |
| **Glifo Ativo (Ícone)** | Símbolo quando ativado (Wi-Fi, BT) | `(373, 917)` | `#FF0033` |
| **Pílula Inativa (Fundo)** | Fundo do botão desligado | `(1093, 1108)` | `#000000` |
| **Glifo Inativo (Ícone)** | Símbolo quando desligado | `(1058, 917)` | `#FFFFFF` |
| **Slider de Brilho** | Controle de intensidade de luz | `(572, 1252)` | `#FF0033` |
| **Controle de Blur (0%)** | Arrasto do SeekBar de 1250 a 70 | `swipe 1250 2956 70 2956 500` | `0%` |
