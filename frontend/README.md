# VaultX — Premium Enterprise Password Manager (Desktop Frontend)

> **Enterprise-Grade, Zero-Knowledge Java Swing Desktop Application**  
> Inspired by the UI/UX quality of **1Password**, **Linear**, and **Raycast**.

---

## 🛡️ Project Overview

**VaultX** is a desktop cybersecurity frontend built in pure **Java Swing** powered by the modern **FlatLaf** Dark theme engine. It is engineered with a strict decoupled layered architecture (MVC / Clean Service Pattern), separating the visual desktop presentation layer entirely from the underlying backend storage and MySQL database logic.

### Key Highlights
- **100% Native Java Desktop**: Runs smoothly on Java 17 / 21+ with Zero HTML/Web or JavaFX bloat.
- **Modern Cybersecurity Aesthetic**: Deep midnight charcoal backgrounds (`#090C14`), electric indigo (`#6366F1`) and cyan (`#06B6D4`) accents, emerald success indicators, subtle rounded cards, and high-DPI antialiased typography.
- **Dynamic 2D Vector Icons**: Pixel-perfect vector icons drawn directly with `Graphics2D` that scale crisply on 100%, 125%, 150%, and 200% Windows High-DPI displays.
- **Complete Feature Set**: Master Password Authentication, Overview Dashboard, Searchable Vault with categories & favorites, In-dialog Password Generator, Security Audit Center with vulnerability detection, and comprehensive Application Preferences.
- **Backend Ready**: Ready for immediate MySQL / REST integration via clean Java interfaces (`VaultService`, `AuthService`).

---

## 🎨 UI/UX Design System

| Element | Specification | Hex / Value |
| :--- | :--- | :--- |
| **Canvas Background** | Deep Midnight Charcoal | `#090C14` |
| **Sidebar Background** | Dark Obsidian Slate | `#0E121C` |
| **Card & Panel Fill** | Elevated Midnight Blue | `#131825` |
| **Card Hover Fill** | Translucent Indigo Hover | `#1A2133` |
| **Input Background** | Recessed Form Input | `#171E2D` |
| **Card Border** | Subtle Slate Border | `#232D42` |
| **Primary Accent** | Electric Indigo | `#6366F1` (Hover: `#4F46E5`) |
| **Secondary Accent** | Cyber Cyan | `#06B6D4` |
| **Security Status (Good)** | Emerald Green | `#10B981` |
| **Security Warning** | Amber | `#F59E0B` |
| **Critical Alert / Weak** | Crimson Red | `#EF4444` |
| **Primary Typography** | Segoe UI / Inter / SF | Bold 24pt Display, 18pt Titles, 13pt Regular |
| **Monospace (Keys)** | Consolas | 14pt Bold, 18pt Display |

---

## 🖥️ Application Screens

### 1. Login Screen (`LoginView`)
- Large glowing VaultX vector shield emblem with gradient.
- Master password authentication with inline show/hide eye toggle button.
- Caps Lock detection indicator (`⚠️ Caps Lock is active`).
- Simulated cryptographic delay and memory zeroing (`Arrays.fill(pwd, '\0')`).
- Quick demo pill: Click **`vaultx123`** to auto-fill the demo password.
- Cryptographic badges: *AES-256-GCM*, *Argon2id Key Derivation*, *Zero-Knowledge*.

### 2. Main Dashboard (`DashboardView`)
- Welcome header with user avatar and vault protection status badge.
- **4 Real-time Stat Cards**:
  1. **Total Credentials**: Total items with AES encryption status.
  2. **Strong Passwords**: Count and percentage of vault meeting high entropy.
  3. **Weak Passwords**: Flagged low-complexity passwords.
  4. **Reused Passwords**: Cross-account reuse risk indicator.
- **Security Health Score Card**: Circular radial gauge (0–100%) dynamically colored by threat posture, with breakdown summary.
- **Quick Actions**: `+ New Item`, `⚡ Generator`, `Run Security Audit`.
- **Actionable Recommendations**: Prioritized security steps (Critical, High, Best Practice).
- **Recent Credentials**: 1-click copy for credentials recently accessed.

### 3. My Vault (`VaultView`)
- Real-time search bar with instant substring filtering across title, username, URL, and notes.
- Category tabs with counter pills: **All Items**, **Favorites ★**, **Logins 🔑**, **Credit Cards 💳**, **Secure Notes 📝**, **Servers & API 🖥️**.
- Sorting selector: *Name A-Z*, *Name Z-A*, *Strength (High)*, *Strength (Low)*, *Recently Modified*.
- Credential Cards featuring:
  - Colored monogram avatar based on domain or title.
  - Title and clean domain link.
  - Username / Email with 1-click copy button.
  - Masked password with inline reveal toggle and 1-click copy button.
  - Real-time password strength badge.
  - Interactive favorite star toggle.
  - Edit and Delete actions with custom confirmation modal.
- Empty search state with call-to-action button.

### 4. Add & Edit Credential Modal (`AddEditCredentialDialog`)
- Modal dialog with dark backdrop styling.
- Fields: Title, Category dropdown, Favorite toggle, Website URL, Username/Email, Password, Notes.
- Integrated **Password Generator shortcut** (`⚡ Generate Strong`).
- Live 4-segment visual **Password Strength Meter** with entropy analysis in bits.
- Input validation highlighting required fields.

### 5. Password Generator (`GeneratorView`)
- Large high-contrast monospace password display card.
- One-click copy with toast notification feedback (`"Password copied to clipboard!"`).
- Regenerate button.
- Length slider (8 to 64 characters, default: 20) with live numeric pill.
- Criteria toggles:
  - Uppercase (A-Z)
  - Lowercase (a-z)
  - Numbers (0-9)
  - Special Symbols (`!@#$%^&*`)
  - Avoid Ambiguous Characters (`l, 1, I, O, 0`)
- Entropy calculation in bits and strength classification.
- **`+ Save Directly into Vault...`** shortcut button.

### 6. Security Center (`SecurityCenterView`)
- Comprehensive audit of all stored credentials.
- Detection of **Weak Passwords** (under 10 characters or low variety).
- Detection of **Reused Passwords** across services (e.g. Netflix & Spotify sharing a password).
- Detection of **Stale Passwords** (unchanged > 90 days).
- **1-Click Upgrade Action**: Clicking **"Upgrade Password"** opens the edit dialog pre-filled with a newly generated 20-character cryptographically strong password to fix vulnerabilities immediately.

### 7. Settings & Preferences (`SettingsView`)
- Auto-Lock inactivity timeout options (1m, 5m, 15m, 30m, Never).
- Clipboard auto-clear timer options (15s, 30s, 60s, Never).
- Biometric & Windows Hello unlock preference toggle.
- Theme profile selector.
- Cryptographic specifications review (*AES-256-GCM*, *Argon2id*).
- **Export Encrypted Backup** (`.json`).
- Immediate **Purge Clipboard Now** action.
- Emergency **Lock Vault Immediately** action.

---

## 📂 Project Architecture & File Structure

```
vault/
├── pom.xml                                    # Maven project definition
├── run.bat                                    # 1-click Windows runner script
├── run.ps1                                    # PowerShell runner script
├── build.ps1                                  # Manual compile script
├── README.md                                  # Comprehensive documentation
├── lib/
│   └── flatlaf-3.5.4.jar                      # FlatLaf modern Look & Feel
└── src/
    └── main/
        └── java/
            └── com/
                └── vaultx/
                    ├── VaultXApp.java         # Main Application Entry Point
                    ├── model/
                    │   ├── Credential.java
                    │   ├── CredentialCategory.java
                    │   ├── GeneratorOptions.java
                    │   ├── PasswordStrength.java
                    │   ├── SecurityReport.java
                    │   ├── UserSettings.java
                    │   └── VaultUser.java
                    ├── service/
                    │   ├── AuthService.java            # Auth contract
                    │   ├── PasswordGeneratorService.java
                    │   ├── VaultChangeListener.java    # Event listener
                    │   ├── VaultService.java           # Vault CRUD contract
                    │   └── impl/
                    │       ├── DefaultPasswordGeneratorService.java
                    │       ├── MockAuthService.java    # Mock user & auth
                    │       └── MockVaultService.java   # Realistic enterprise data
                    └── ui/
                        ├── MainFrame.java             # Main shell & CardLayout
                        ├── theme/
                        │   ├── Theme.java             # Design system & palette
                        │   └── IconFactory.java       # Scalable Java 2D vector icons
                        ├── components/
                        │   ├── BadgePill.java
                        │   ├── CircularScoreIndicator.java
                        │   ├── DangerButton.java
                        │   ├── GhostButton.java
                        │   ├── ModernPasswordField.java
                        │   ├── ModernTextArea.java
                        │   ├── ModernTextField.java
                        │   ├── PrimaryButton.java
                        │   ├── RoundedPanel.java
                        │   ├── SearchField.java
                        │   ├── StatCard.java
                        │   └── ToastNotification.java
                        ├── dialogs/
                        │   ├── AddEditCredentialDialog.java
                        │   └── ConfirmDialog.java
                        └── views/
                            ├── DashboardView.java
                            ├── GeneratorView.java
                            ├── LoginView.java
                            ├── SecurityCenterView.java
                            ├── SettingsView.java
                            └── VaultView.java
```

---

## 🚀 How to Run

### Method 1: Instant 1-Click Launch (Recommended)
Simply double-click or run from PowerShell:
```powershell
.\run.ps1
```
Or from Command Prompt:
```cmd
run.bat
```

> **Demo Master Password**: `vaultx123` (or click the glowing `vaultx123` pill on the login screen).

### Method 2: Standard Maven Build
If Maven is installed:
```bash
mvn clean compile exec:java
```

Or build a standalone executable Fat JAR:
```bash
mvn clean package
java -jar target/vaultx-desktop-2.4.0-jar-with-dependencies.jar
```

---

## 🔌 Backend Integration Guide (For Team Member)

This frontend was built specifically with **clean separation of concerns**. The UI never executes database queries or holds raw database connections.

To connect this frontend to a real **MySQL database** and **backend service**, your backend developer only needs to:

1. **Implement `VaultService`**:
   ```java
   public class MySqlVaultService implements VaultService {
       private final DataSource dataSource;

       @Override
       public List<Credential> getAllCredentials() {
           // SELECT * FROM credentials WHERE user_id = ? ...
       }

       @Override
       public Credential saveCredential(Credential credential) {
           // INSERT INTO credentials ... ON DUPLICATE KEY UPDATE ...
       }

       @Override
       public boolean deleteCredential(String id) {
           // DELETE FROM credentials WHERE id = ? ...
       }
       // ...
   }
   ```

2. **Implement `AuthService`**:
   ```java
   public class DatabaseAuthService implements AuthService {
       @Override
       public boolean authenticate(char[] masterPassword) {
           // Hash with Argon2id and compare with password_hash in MySQL
       }
   }
   ```

3. **Swap in `VaultXApp.java`**:
   Replace:
   ```java
   VaultService vaultService = new MockVaultService(generatorService);
   AuthService authService = new MockAuthService();
   ```
   with:
   ```java
   VaultService vaultService = new MySqlVaultService(generatorService, dataSource);
   AuthService authService = new DatabaseAuthService(dataSource);
   ```

Everything else in the UI will work automatically, including real-time search, category filtering, password strength analysis, and security audits!
