# Arquitetura Técnica: VantaPro One UI Customization

## 1. Visão Geral do Sistema
O **VantaPro** é uma personalização visual avançada para Samsung Galaxy (One UI 6.x / Android 14) focada em displays Super AMOLED/Dynamic AMOLED 2X. Seu objetivo é alcançar o **Preto Absoluto (#000000)** com desativação total de pixels, contraste máximo em tipografia (WCAG AAA) e acentos vibrantes em Vermelho Neon (`#FF0033`).

---

## 2. Pilha de Tecnologia e Injeção
A injeção do tema é realizada sem necessidade de root, utilizando a camada oficial de personalização da Samsung:
- **Good Lock Theme Park (`com.samsung.android.themedesigner`)**
- **Android Overlay Manager Service (OMS)**
- **Fabricated Overlays do SystemUI:** Registrados em tempo de execução sob `android:ThemePark_NotificationPanel` acoplado ao pacote `com.android.systemui`.
- **Automação ADB Wireless / Tailscale:** Protocolo de injeção de coordenadas para configuração, compilação de recursos e acionamento do broadcast do SystemUI.

---

## 3. Desafio da Ilegibilidade e Solução Estrutural
Em versões preliminares, a tentativa de forçar `#000000` indiscriminadamente nas camadas do painel de notificações causou invisibilidade dos textos, pois os títulos e descrições foram pintados de preto sobre cartões pretos.

### Mapeamento Preciso de Camadas:
1. **Camada de Contêiner (`522, 1682`):** Pintada em `#000000` (elimina o cartão cinza/branco nativo do One UI).
2. **Camada de Título/Remetente (`919, 1586`):** Pintada em `#FFFFFF` (Branco Puro de Alto Contraste).
3. **Camada de Corpo/Subtexto (`373, 1969`):** Pintada em `#CBD5E1` (Prata Platina Suave para hierarquia visual).
4. **Camada de Desfoque (Blur Level):** Travada fisicamente no SeekBar em **0%**. A remoção do blur elimina a renderização de superfície translúcida, impedindo que cores do papel de parede vazem para o fundo do painel de notificações.

---

## 4. Dinâmica dos Toggles (Quick Settings)
Os botões rápidos possuem estados binários estritamente calibrados:
- **Estado Inativo (Padrão):**
  - Fundo do botão (Pílula `1093, 1108`): `#000000` (Preto AMOLED, elimina círculos cinzas).
  - Glifo do símbolo (`1058, 917`): `#FFFFFF` (Branco Puro nítido).
- **Estado Ativo (Ligado):**
  - Fundo do botão (Pílula `398, 1108`): `#FFFFFF` (Branco Puro reflexivo).
  - Glifo do símbolo (`373, 917`): `#FF0033` (Vermelho Neon Vibrante).
- **Controle de Brilho (`572, 1252`):** Acento visual em `#FF0033`.

---

## 5. Auditoria de Pixels em Tempo Real
Amostragem espectral extraída via screencap de alta resolução (1440x3088) no Galaxy S22 Ultra:
- **Painel de Notificações:** 74.13% Preto AMOLED (`#000000`), 20.15% Tipografia Branca/Prata (`#FFFFFF`/`#CBD5E1`).
- **Quick Settings Expandido:** 91.91% Preto Super AMOLED (`#000000`).
