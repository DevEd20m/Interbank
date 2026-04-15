## ADDED Requirements

### Requirement: Release build enables ProGuard/R8 minification
The `app` module release build type SHALL set `isMinifyEnabled = true` and `isShrinkResources = true`.

#### Scenario: Release APK is obfuscated
- **WHEN** a release build is assembled
- **THEN** R8 SHALL process the code with minification and obfuscation enabled
- **THEN** unused code SHALL be removed

### Requirement: ProGuard rules cover only actually used libraries
The project SHALL include ProGuard/R8 keep rules only for libraries present in the dependency graph:
- Hilt: keep `@HiltViewModel`, `@AndroidEntryPoint`, `@Inject` annotated members
- Compose: R8 full-mode compatibility rules
- Kotlinx Serialization: keep `@Serializable` classes (if used for navigation args)

No generic "keep everything" or speculative rules for unused libraries SHALL be included.

#### Scenario: ProGuard rules match dependency graph
- **WHEN** `proguard-rules.pro` is reviewed
- **THEN** every keep rule SHALL correspond to a library that is in the project's dependency graph
- **THEN** no rules for Retrofit, OkHttp, Gson, or other unused libraries SHALL be present

### Requirement: DexGuard integration is documented if not executable
If DexGuard cannot be executed in the current environment (due to missing commercial license or tooling), the project SHALL include documentation specifying:
- The exact DexGuard Gradle plugin artifact and version
- The `dexguard-project.txt` configuration structure
- Which classes/packages are targeted for enhanced obfuscation
- The scope of string encryption and tamper detection

#### Scenario: DexGuard documentation exists when not executable
- **WHEN** DexGuard cannot run in the current environment
- **THEN** a documentation file or README section SHALL describe the exact intended integration
- **THEN** the documentation SHALL be specific enough for a developer with a DexGuard license to integrate without ambiguity

### Requirement: Release build compiles and runs correctly
The release build SHALL compile and launch without crashes after ProGuard/R8 processing.

#### Scenario: Release build does not crash on launch
- **WHEN** the release APK is installed and launched
- **THEN** it SHALL not crash due to missing classes caused by over-aggressive ProGuard rules
