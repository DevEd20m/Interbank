# DexGuard Integration Documentation

## Overview

DexGuard is a commercial Android application hardening tool by Guardsquare that provides
advanced obfuscation, string encryption, tamper detection, and runtime application
self-protection (RASP) beyond what ProGuard/R8 offers.

**Status**: DexGuard integration is **mandatory if the environment/tooling supports execution**.
In the current development environment, a DexGuard commercial license is not available,
so this document specifies the exact intended integration for a developer with access to the tooling.

## Gradle Plugin Integration

### Plugin artifact
```groovy
// In root build.gradle.kts
plugins {
    id("com.guardsquare.dexguard") version "9.7.+" apply false
}

// In app/build.gradle.kts
plugins {
    id("com.guardsquare.dexguard")
}
```

### Repository configuration
```groovy
// In settings.gradle.kts
pluginManagement {
    repositories {
        maven {
            url = uri("https://dexguard.com/dl/releases/")
            credentials {
                username = providers.gradleProperty("dexguard.user").orNull
                password = providers.gradleProperty("dexguard.password").orNull
            }
        }
    }
}
```

### License file
Place `dexguard-license.txt` in the project root directory.
Reference in `gradle.properties`:
```properties
dexguard.license=dexguard-license.txt
```

## Configuration File: `dexguard-project.txt`

Location: `app/dexguard-project.txt`

```
# ============================================================
# DexGuard Configuration for Interbank Banking App
# ============================================================

# Include base ProGuard rules
-include proguard-rules.pro

# ---- String Encryption ----
# Encrypt string constants in security-sensitive classes
-encryptstrings class com.example.interbank.feature.auth.data.**
-encryptstrings class com.example.interbank.core.common.session.**

# ---- Class Encryption ----
# Encrypt entire classes that handle credentials
-encryptclasses class com.example.interbank.feature.auth.data.FakeAuthDataSource
-encryptclasses class com.example.interbank.core.common.session.SessionManager

# ---- Tamper Detection ----
# Enable tamper detection and certificate verification
-tamperdetection

# ---- Debug Detection ----
# Detect and respond to debugging attempts
-debugdetection

# ---- Root Detection ----
# Detect rooted devices (optional enforcement)
-rootdetection

# ---- Enhanced Obfuscation ----
# Apply control flow obfuscation to critical packages
-obfuscatecode class com.example.interbank.feature.auth.** { *; }
-obfuscatecode class com.example.interbank.core.common.session.** { *; }
```

## Targeted Classes and Packages

| Package/Class | Protection | Rationale |
|---|---|---|
| `feature.auth.data.**` | String encryption + class encryption | Contains hardcoded credentials for mock validation |
| `core.common.session.**` | String encryption + code obfuscation | Session management logic and timeout constants |
| `feature.auth.presentation.**` | Code obfuscation | Login flow logic |
| `feature.accounts.data.**` | String encryption | Mock account data |

## Build Type Configuration

```kotlin
// app/build.gradle.kts (when DexGuard is available)
android {
    buildTypes {
        release {
            // DexGuard replaces R8 for release builds
            // isMinifyEnabled is handled by DexGuard
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

## Verification Checklist

When DexGuard becomes available:

1. [ ] Install DexGuard Gradle plugin with valid license
2. [ ] Create `dexguard-project.txt` with the configuration above
3. [ ] Build release APK with DexGuard: `./gradlew assembleRelease`
4. [ ] Verify the APK launches without crashes
5. [ ] Use `dexguard-report.txt` to verify string encryption and obfuscation applied
6. [ ] Test login flow works correctly after hardening
7. [ ] Verify tamper detection triggers on modified APK
