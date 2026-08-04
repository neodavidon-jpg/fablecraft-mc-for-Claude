# 🛡️ FableCraft Project Rules (Strict)

> **Naming Rule:** The server name is **FableCraft**. Never use "Phoenix" or any other name.

## 🎨 Visual Style (Gradient)
All UI elements (TAB, chat broadcasts, titles, menus) MUST use the following red-orange gradient:
- **Gradient:** `<gradient:#f97316:#dc2626:#facc15>` (Orange to Red to Light Yellow/Gold)
- **Application:** Apply this to all headers, titles, and major server messages.

## ⚙️ Coding Standards
1. **No External Dependencies (unless mandatory):** Avoid hard dependencies on Skript addons (SkBee, etc.) if native `tellraw` or console commands can achieve the same result.
2. **UI Consistency:**
    - Any new clickable menu or message MUST use the standard red-orange gradient.
    - All functional buttons (Accept/Decline) must be consistent in color and format.
3. **Task Integrity:**
    - Always verify functionality with `/sk reload all`.
    - If a command/structure fails, immediately switch to a more compatible, native implementation (e.g., `tellraw` instead of SkBee's `json`).
4. **Maintenance:**
    - Maintain `duel_system.sk` and other event scripts in a clean, commented state.
    - Keep all UI elements aligned with the **FableCraft** visual standard.
