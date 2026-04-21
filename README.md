# 🎫 CodeRedeem

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21+-green)](https://minecraft.net)
[![Paper](https://img.shields.io/badge/Paper-1.21+-blue)](https://papermc.io)
[![Java](https://img.shields.io/badge/Java-17+-orange)](https://java.com)
[![License](https://img.shields.io/badge/License-MIT-yellow)](LICENSE)

**CodeRedeem** is a Minecraft plugin that provides a complete redeem code system with GUI management.

---

## ⚠️ IMPORTANT - GUI STATUS

The GUI is currently under development with some unfixed bugs:
- ✅ Main GUI works - Can be opened
- ❌ Sub GUIs (Commands, Expires, Max Players) have issues - Clicks not responding
- ✅ Workaround - Edit rewards directly in codes.yml file using a text editor or hosting panel

Temporary recommendation: Use /redeem create command and edit manually in codes.yml

---

## ✨ Features

- 🎯 Create Redeem Codes - Via commands
- ⏰ Set Duration - Hours or Unlimited (0 = unlimited)
- 👥 Set Player Limit - Number or Unlimited (0 = unlimited)
- 🎁 Custom Rewards - Supports any command
- 🧹 Auto Cleanup - Automatically removes expired codes
- 🔐 Permission System - Secure access control
- ⚙️ Fully Configurable - All text can be customized

---

## 📋 How to Use

### 1. INSTALLATION

Download CodeRedeem.jar
Place in plugins/ folder
Restart server
Plugin will create CodeRedeem/ folder with config.yml
Ready to use!

### 2. COMMANDS

/redeem <code> - Redeem a code (Permission: coderedeem.use)
/redeem create <code> <hours> <maxPlayers> - Create new code (Permission: coderedeem.admin)
/redeem delete <code> - Delete a code (Permission: coderedeem.admin)
/redeem list - List all active codes (Permission: coderedeem.admin)
/redeem reload - Reload configuration (Permission: coderedeem.admin)
/redeem edit <code> - Open edit GUI - BUGGY (Permission: coderedeem.edit)

### 3. CREATE CODE EXAMPLES

/redeem create SUMMER2024 24 50
This creates code "SUMMER2024" valid for 24 hours for 50 players

/redeem create WELCOME 168 100
This creates code "WELCOME" valid for 168 hours (7 days) for 100 players

/redeem create UNLIMITED 0 0
This creates code "UNLIMITED" that never expires for unlimited players

### 4. EDIT REWARDS (MANUAL METHOD - RECOMMENDED)

Since the GUI has issues, edit rewards directly in the file:

File location: plugins/CodeRedeem/codes.yml

Example codes.yml content:

SUMMER2024:
  created: 1704067200000
  duration: 24
  max-players: 50
  rewards:
    - "eco give %player% 1000"
    - "give %player% diamond 10"
    - "give %player% iron_ingot 32"
  used-by: []
  used-count: 0

WELCOME:
  created: 1704067300000
  duration: 168
  max-players: 100
  rewards:
    - "eco give %player% 500"
    - "give %player% emerald 5"
  used-by: []
  used-count: 0

UNLIMITED:
  created: 1704067400000
  duration: 0
  max-players: 0
  rewards:
    - "eco give %player% 10000"
    - "give %player% netherite_ingot 1"
  used-by: []
  used-count: 0

How to edit:
Step 1: Stop server (or use /redeem reload after editing)
Step 2: Open codes.yml file
Step 3: Edit the rewards: section
Step 4: Save the file
Step 5: Start server (or /redeem reload)

### 5. PLAYER REDEEM CODE

Player types: /redeem SUMMER2024
System executes all rewards listed for that code
Player receives message: Successfully redeemed code! Rewards given.

### 6. LIST ACTIVE CODES

Admin types: /redeem list

Output example:
[CodeRedeem] Active codes: SUMMER2024, WELCOME, UNLIMITED
- SUMMER2024 | 24h | 0/50 | 23h 30m remaining
- WELCOME | 168h | 0/100 | 6d 23h remaining
- UNLIMITED | ∞ | 0/∞ | Never expires

### 7. DELETE CODE

Admin types: /redeem delete SUMMER2024
Output: [CodeRedeem] Code SUMMER2024 deleted successfully!

### 8. RELOAD CONFIGURATION

Admin types: /redeem reload
Output: [CodeRedeem] Config reloaded successfully!

---

## 🔐 Permissions

coderedeem.use - Default: true (all players) - Allows using /redeem <code>
coderedeem.admin - Default: op - Full access to all admin commands
coderedeem.edit - Default: op - Allows opening edit GUI (still buggy)
coderedeem.* - Default: op - All permissions

How to give permissions using LuckPerms example:
/lp user <player> permission set coderedeem.admin true
/lp user <player> permission set coderedeem.use true

---

## ⚙️ Configuration

config.yml Structure:

prefix: "§8[§6CodeRedeem§8]"

messages:
  code-created: "§aCode %code% created successfully!"
  code-deleted: "§aCode %code% deleted successfully!"
  redeem-success: "§aSuccessfully redeemed code! Rewards given."
  config-reloaded: "§aConfig reloaded successfully!"
  code-not-found: "§cRedeem code not found!"
  code-expired: "§cCode has expired!"
  code-max-player: "§cCode has reached maximum player limit!"
  already-redeemed: "§cYou have already used this code!"
  no-permission: "§cYou don't have permission!"
  invalid-arguments: "§cInvalid command usage!"
  code-info: "§eDuration: §6%duration% hours | §eMax Players: §6%max_players%"
  code-list: "§eActive codes: §6%codes%"
  edit-reward-info: "§bEdit rewards in codes.yml for custom rewards!"
  enter-custom-value: "§bPlease enter custom value in chat! (Type 'cancel' to cancel)"

default-rewards:
  - "eco give %player% 100"

settings:
  auto-cleanup: true
  cleanup-interval: 10

codes.yml Structure (Auto-generated):

<CODE_NAME>:
  created: <timestamp>
  duration: <hours>
  max-players: <number>
  rewards:
    - "command %player%"
  used-by: []
  used-count: 0

---

## 💰 Reward Examples

Economy (requires Vault):
rewards:
  - "eco give %player% 1000"
  - "cash give %player% 5000"

Items:
rewards:
  - "give %player% diamond 10"
  - "give %player% iron_ingot 64"
  - "give %player% enchanted_golden_apple 1"

Permissions (requires LuckPerms):
rewards:
  - "lp user %player% permission set vip"
  - "manuadd %player% premium"

Effects:
rewards:
  - "effect give %player% strength 300 1"
  - "effect give %player% speed 600 2"

Broadcast:
rewards:
  - "broadcast &a%player% just redeemed a special code!"

Multiple Rewards Combined:
rewards:
  - "eco give %player% 10000"
  - "give %player% diamond 5"
  - "give %player% emerald 10"
  - "lp user %player% permission set vip"
  - "broadcast &e%player% got VIP rewards!"

---

## 📝 Placeholders

%player% - Used in rewards - Example: "give %player% diamond 1"
%code% - Used in messages - Example: "Code %code% created"
%duration% - Used in messages - Example: "Duration: %duration% hours"
%max_players% - Used in messages - Example: "Max: %max_players% players"
%codes% - Used in messages - Example: "Active: %codes%"

---

## 🐛 Troubleshooting

Q: Code cannot be redeemed?
A: Check:
1. Is the code still active? Use /redeem list
2. Does the player have coderedeem.use permission?
3. Check console for errors

Q: How to edit rewards?
A: Since the GUI has issues, edit manually in plugins/CodeRedeem/codes.yml

Q: Can I set unlimited duration?
A: Yes, set duration: 0 in codes.yml

Q: Can I set unlimited players?
A: Yes, set max-players: 0 in codes.yml

Q: Does it support Vault?
A: Yes, just use "eco give %player% 100" in rewards

Q: Plugin not working?
A: Check:
1. Minecraft version (1.21+ required)
2. Java version (17+ required)
3. Check console for error messages

Q: GUI not responding?
A: This is a known issue. Use manual editing in codes.yml as workaround.

---

## 🛠️ Building from Source

git clone https://github.com/rajaevianaditya/RA-CodeRedeem.git
cd CodeRedeem
mvn clean package

The plugin will be generated at target/CodeRedeem-1.0.jar

---

## 📄 License

MIT License - See LICENSE file for details

## 👤 Author

RajaAditya
Website : https://rajaaidtya.my.id/

---

## ⚠️ Known Issues

Sub GUIs (Commands, Expires, Max Players) not functioning - Clicks not responding
Workaround: Edit rewards manually in codes.yml
Fix coming in next update

---

## 📞 Support

Read this documentation first
Check console for error messages
Report bugs on GitHub Issues

---

Star this repository if you find it useful!
Report issues on GitHub if you find new bugs
