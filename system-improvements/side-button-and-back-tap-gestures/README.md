# System Improvements — Botão Lateral, Toque na Traseira (Back-Tap) & Remoção do Gesto Diagonal

Documentação completa das customizações de hardware, gestos e assistente configuradas e validadas no **Samsung Galaxy S22 Ultra (`SM-S908E`)** rodando **Android 14 / One UI 6.1 (`60100`)**, sem root, utilizando apenas caminhos nativos e módulos oficiais **Samsung Good Lock**.

---

## 📋 Estado Final Configurado

| Ação / Gatilho | Comportamento Configurado | Camada / Ferramenta | Estado |
| :--- | :--- | :--- | :--- |
| **Botão Lateral (2x)** | Abre a Câmera nativa (`com.sec.android.app.camera/.Camera`) | Nativo One UI (`Tecla Lateral`) | ✅ Ativo |
| **3 toques fortes na traseira** | Invoca o Google Gemini / Assistente de Voz (`GsaVoiceInteractionService`) | Good Lock **RegiStar** (`Back-Tap action`) | ✅ Ativo |
| **Sensibilidade do Back-Tap** | Mínima (`Low sensitivity requires giving taps with high force`) | Good Lock **RegiStar** | ✅ Ativo |
| **Gesto diagonal na tela (canto inferior)** | Desativado (`assist_touch_gesture_enabled=0`) | Android `Settings.Secure` | ✅ Desativado |

---

## 🔧 Detalhes Técnicos da Implementação

### 1. Botão Lateral (`KEY_PRESS_DOUBLE` / `KEYCODE_POWER`)
- **Activity de Configuração:** `com.android.settings/.Settings$FunctionKeySettingsActivity`
- **Opção selecionada:** `Início rápido da câmera` (`function_key_config_doublepress=1`, `function_key_config_doublepress_type=0`)
- **Observação técnica (`KeyCustomizationManager`):** Alterar apenas `settings put global function_key_config_doublepress_value` não atualiza a tabela em memória/XML do `KeyCustomizationManager` (`SemWindowManager`). A alteração precisa passar pela UI da `FunctionKeySettingsActivity` para refletir imediatamente no `dumpsys window`.
- **Verificação via ADB:**
  ```bash
  adb shell dumpsys window | grep -A 5 "KEY_PRESS_DOUBLE"
  ```
  Saída esperada:
  ```text
  KEY_PRESS_DOUBLE ---
      KEY_CODE(26) :
        ID_SETTING_UI_SIDE_KEY, keyCode: 26, ACTION_START_ACTIVITY, dispatching: -1,
        Intent { act=android.intent.action.MAIN cat=[android.intent.category.LAUNCHER] flg=0x10200000 cmp=com.sec.android.app.camera/.Camera }
  ```

---

### 2. Toque na Traseira — 3 Toques Fortes (`RegiStar > Back-Tap action`)
- **Pacote:** `com.samsung.android.app.galaxyregistry` (RegiStar `v1.0.84`)
- **Activity:** `com.samsung.android.app.galaxyregistry/.main.GoodSettingsMainActivity`
- **Configuração aplicada:**
  - **Back-Tap action:** `On`
  - **Double Tap:** `None`
  - **Triple Tap:** `Digital assistant` (`Google` — aponta para `com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService`)
  - **Gates:** `Device locked` (não dispara acidentalmente com o aparelho bloqueado)
  - **Sensitivity:** Mínima (`Low sensitivity requires giving taps with high force`), exigindo 3 batidas firmes na parte superior traseira.

---

### 3. Desativação do Gesto Diagonal de Assistente
Para eliminar a invocação acidental deslizando o dedo na diagonal a partir dos cantos inferiores da tela:

```bash
adb shell settings put secure assist_touch_gesture_enabled 0
```

Para reverter caso necessário:
```bash
adb shell settings put secure assist_touch_gesture_enabled 1
```

---

## 🧠 Limitações de Arquitetura Descobertas (Android 14 / One UI 6.1 sem Root)

1. **Por que não mapear 3x no Botão de Desligar (`KEYCODE_POWER`)?**
   - No `PhoneWindowManager` da One UI 6.1, o comportamento de triplo clique está travado em `mTriplePressOnPowerBehavior=MULTI_PRESS_POWER_NOTHING` (enquanto `maxMultiPressPowerCount=5` é reservado para o SOS de emergência em 5 cliques).
   - Apps de acessibilidade tradicionais (Key Mapper, Button Mapper) **não recebem `KEYCODE_POWER`** em `AccessibilityService.onKeyEvent()`, pois o sistema consome o evento antes da camada de acessibilidade.
   - **Solução tradicional adotada:** `Triple Tap` na traseira via módulo oficial **RegiStar** do Good Lock.

2. **Por que o RegiStar não abre o Gemini Live diretamente em 1 passo?**
   - O pacote do Gemini (`com.google.android.apps.bard`) e o Google App (`com.google.android.googlequicksearchbox`) **não expõem** um Intent/Activity público exclusivo para iniciar o **Gemini Live** diretamente via `Open app` no RegiStar (que lista apenas atividades `ACTION_MAIN` + `CATEGORY_LAUNCHER`).
   - **Fluxo funcional:**
     - **3 toques na traseira:** abre o overlay do Gemini (`Digital assistant`), bastando 1 toque no ícone do **Gemini Live** (ondas com estrela) no canto direito.
     - **Alternativa na Tela Inicial:** o **Widget oficial do Gemini** possui um botão dedicado **"Abrir direto no Gemini Live"** em 1 toque.

---

## 🛠️ Comandos Úteis de Auditoria (ADB)

```bash
# Verificar estado do botão lateral e comportamentos do Power
adb shell dumpsys window | grep -iE "triple|double|power|keycustomization"

# Verificar assistente padrão e gesto diagonal
adb shell settings get secure assistant
adb shell settings get secure assist_touch_gesture_enabled

# Abrir diretamente as telas de configuração no aparelho
adb shell am start -n "com.android.settings/.Settings\$FunctionKeySettingsActivity"
adb shell am start -n "com.samsung.android.app.galaxyregistry/.main.GoodSettingsMainActivity"
```
