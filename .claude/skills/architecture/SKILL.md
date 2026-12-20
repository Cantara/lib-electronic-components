---
name: architecture
description: Use when refactoring, cleaning up, or enhancing the lib-electronic-components codebase. Provides guidance on architecture patterns, known issues, duplication hotspots, and recommended improvements.
---

# Software Architecture Skill

This skill provides architectural guidance for enhancing and cleaning up the lib-electronic-components library.

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                    ComponentType (Enum)                         │
│                    309 component types                          │
│         Base types (RESISTOR) + Specific (RESISTOR_CHIP_VISHAY) │
└────────────────────────┬────────────────────────────────────────┘
                         │ matched by
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              ComponentManufacturer (Enum)                       │
│            ~130 manufacturers (enum entries)                    │
│         Each holds: regex pattern + ManufacturerHandler         │
└────────────────────────┬────────────────────────────────────────┘
                         │ delegates to
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│              ManufacturerHandler (Interface)                    │
│        one handler class per manufacturer (~138 classes)        │
│     initializePatterns(), extractPackageCode(), extractSeries() │
└────────────────────────┬────────────────────────────────────────┘
                         │ populates
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                PatternRegistry (Class)                          │
│     Map<ComponentType, Map<Class<?>, Set<Pattern>>>            │
│              Multi-handler pattern storage                      │
└────────────────────────┬────────────────────────────────────────┘
                         │ used by
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│          ComponentSimilarityCalculator (Interface)              │
│        13 registered in MPNUtils, first applicable wins         │
│  decoder (documented tables) + GatedSpecScore per component type │
└─────────────────────────────────────────────────────────────────┘
```

## Design Patterns In Use

| Pattern | Implementation | Location |
|---------|---------------|----------|
| Registry | `PatternRegistry` | Stores patterns by type and handler |
| Factory | `ManufacturerHandlerFactory` | Dynamic handler discovery |
| Strategy | `ComponentSimilarityCalculator` | Different algorithms per type |
| Enum Dispatch | `ComponentManufacturer` | Enum + handler association |
| Template Method | `ManufacturerHandler.matches()` | Default with override |
| Document-bound table | `PartFamilyTypes`, `PackagingSuffix`/`PackagingRules`, `PinSignatures`, every `*PartNumberDecoder` | One rule per family with the URL of the document it was read from; unknown is empty, never a guess |
| Gated scoring | `GatedSpecScore`, `UndecodedPartScore` | Unreadable spec = mismatch, CRITICAL mismatch = 0.0, directional rules |

### Layers since 26.12.20

1. **Type** - `PartFamilyTypes` (documented family rules) is read before the manufacturer handlers; the handler guess is only the fallback. See `/component-type-detection-hierarchy`.
2. **Decode** - `componentsimilaritycalculators/*PartNumberDecoder`, `ResistorValueExtractor`: tables with a document URL beside each, empty when unknown.
3. **Score** - one calculator per family through `GatedSpecScore`; first argument is the original, the second the replacement. See `/similarity` and `/similarity-calculator-architecture`.
4. **Pins** - `PinSignatures`, `PinCompatibility`, `netcheck/`: what a swap does on the board; no influence on scores (`PIN-COMPAT.md`).
5. **Evidence** - golden master (what the code answers) and truth set (whether the answers agree with documents). See the root `CLAUDE.md`, "How scoring works now".

---

## Critical Issues to Fix

### RESOLVED ISSUES (PR #74, #75)

The following issues have been fixed:

1. **TIHandler Pattern Duplication** - FIXED
   - Removed ~170 lines of duplicate COMPONENT_SERIES entries
   - Fixed LM35/LM358 pattern conflict (LM35 sensors use letter suffix A-D)

2. **No Base Handler Class** - FIXED
   - Created `AbstractManufacturerHandler` with shared helper methods
   - Methods: `extractSuffixAfterHyphen()`, `extractTrailingSuffix()`, `findFirstDigitIndex()`, `findLastDigitIndex()`

3. **Package Code Duplication** - FIXED
   - Created `PackageCodeRegistry` with centralized mappings
   - Includes standard codes (N→DIP, D→SOIC) and Atmel-specific (PU→PDIP, AU→TQFP)

4. **Flaky Tests** - FIXED
   - Changed `ManufacturerHandlerFactory` from `HashSet` to `TreeSet` with deterministic ordering
   - Handler iteration order is now consistent across all test runs

5. **ComponentType.getManufacturer() Fragile** - FIXED
   - Was using string matching on manufacturer names (fragile)
   - Fixed with explicit `MANUFACTURER_SUFFIX_MAP` for special cases (ON→ON_SEMI, AD→ANALOG_DEVICES)
   - Direct enum `valueOf()` lookup for standard cases

6. **TIHandlerPatterns.java Unused** - FIXED (deleted)
   - File existed but was never used after TIHandler consolidation
   - Safely deleted

---

## Package Code Registry (IMPLEMENTED)

The `PackageCodeRegistry` class has been created to centralize package code mappings:

```java
// Usage in handlers:
String resolvedCode = PackageCodeRegistry.resolve("PU");  // Returns "PDIP"
boolean isKnown = PackageCodeRegistry.isKnownCode("N");   // Returns true
boolean isPower = PackageCodeRegistry.isPowerPackage("TO-220"); // Returns true
```

**Supported codes include**:
- Standard: N→DIP, D→SOIC, PW→TSSOP, DGK→MSOP, DBV→SOT-23
- Power: T→TO-220, KC→TO-252, MP→SOT-223
- Atmel-specific: PU→PDIP, AU→TQFP, MU→QFN, SU→SOIC, XU→TSSOP

**Next step**: Migrate existing handlers to use the registry instead of inline maps.

---

## Test Coverage Status

Checked against the tree at 26.12.21-SNAPSHOT (counts drift: re-check before quoting):

- Handlers: tests live in `src/test/java/.../lib/handlers/`; `ManufacturerHandlerWiringTest` fails when a handler class is neither wired to the enum nor in its allow-list. Do not put handler tests in the `manufacturers` package (classpath shadowing).
- Similarity calculators: each registered calculator has a calculator test, and the decoded families also have decoder tests and `*HostilePairTest` (same prefix, other device) in `.../componentsimilaritycalculators/`.
- `PartFamilyTypesTest` (no two rules claim the same part), `PinSignatureTest`, `netcheck/` tests, `TypeTieBreakTest`.
- `GoldenMasterTest` (characterization over a committed corpus) and `truth/TruthSetTest` (measurement against document-sourced labels).

Gaps are no longer "untested": they are parts the corpus and truth set do not cover. Add a pair row or a truth row rather than a bare assertion.

---

## Refactoring Priorities

### COMPLETED (PR #74, #75)

- ~~Deduplicate TIHandler COMPONENT_SERIES~~ - Done, removed ~170 lines
- ~~Create AbstractManufacturerHandler~~ - Done
- ~~Create PackageCodeRegistry~~ - Done
- ~~Fix flaky tests (handler ordering)~~ - Done, uses TreeSet now

### Priority 1: High (Structural Improvements)

1. **Migrate handlers to use AbstractManufacturerHandler**
   - Many handlers still use duplicate helper methods
   - Files: `*Handler.java` in `manufacturers/`

2. **Migrate handlers to use PackageCodeRegistry**
   - Replace inline PACKAGE_CODES maps with registry calls
   - Files: `*Handler.java` in `manufacturers/`

3. ~~**Delete TIHandlerPatterns.java**~~ - DONE
   - Deleted unused file

### Priority 2: Medium (Quality Improvements)

4. ~~**Add Handler Unit Tests**~~ - DONE (see Test Coverage Status)

5. ~~**Fix ComponentType.getManufacturer()**~~ - DONE
   - Fixed with explicit MANUFACTURER_SUFFIX_MAP

6. ~~**Add Similarity Calculator Tests**~~ - DONE

### Priority 3: Low (Enhancements)

7. **Standardize Pattern Approaches**
   - Consistent regex style across handlers
   - All handlers in `manufacturers/`

---

## Technical Debt Inventory

Re-counted on the 26.12.21-SNAPSHOT tree (`grep` over `src/main`):

| Item | Count now | Note |
|------|-----------|------|
| `printStackTrace()` | 0 | Was 9; use `logger.error("message", exception)` |
| `System.out` | 4 | Debug output in production code: replace with SLF4J when touched |
| `new HashSet` in handler classes | 0 files | `getSupportedTypes()` uses `Set.of()` everywhere |

**Rule kept from earlier cleanups**: when you add a type to `getSupportedTypes()` you MUST also register its patterns in `initializePatterns()`; otherwise `matches()` returns false for a declared type.

**Scoring constants**: the old "magic numbers in every calculator" are replaced for the gated families by `SpecImportance` weights, `SimilarityProfile` and the shared helpers in `GatedSpecScore` (0.74 hold, 1.0 same part) and `UndecodedPartScore` (cap 0.4). Still open: `MCUSimilarityCalculator`, `PassiveComponentCalculator`, `DefaultSimilarityCalculator` and the default score in `MPNUtils` keep their own constants.

---

## Code Smell Indicators

When reviewing code, watch for:

| Smell | Example | Fix |
|-------|---------|-----|
| Duplicate Map.put() | Same key added twice | Remove duplicate |
| Hardcoded package codes | `return "TO-220"` | Use PackageCodeRegistry |
| Copy-pasted regex | Same pattern in 3 handlers | Extract to constant |
| Giant switch statement | 50+ cases | Use Map lookup |
| Unused ComponentSeriesInfo | Defined but never queried | Remove or use |

---

## File Reference Quick Guide

| Task | Primary Files |
|------|---------------|
| Add manufacturer | `ComponentManufacturer.java`, new `*Handler.java` |
| Add component type | `ComponentType.java` (and `getBaseType()`), handler `initializePatterns()`; for a documented family, a `PartFamilyTypes` rule |
| Fix pattern matching | Handler's `matches()` method |
| Add similarity logic | New `*PartNumberDecoder` + `*SimilarityCalculator.java` (via `GatedSpecScore`), register in `MPNUtils`, type rule in `PartFamilyTypes`, truth rows, golden regeneration (root `CLAUDE.md`, "Adding or extending a family") |
| Debug MPN detection | `ComponentManufacturer.fromMPN()`, handler patterns |

---

## Learnings & Quirks

### Architecture Decisions
- `ComponentManufacturer` enum tightly couples manufacturer identity with handler - this is intentional for performance (single lookup)
- `PatternRegistry` supports multi-handler per type but this feature is largely unused
- Similarity calculators are registered in the `calculators` list of `MPNUtils` (13 entries; order matters, first applicable wins)

### Critical Implementation Details

**Handler Ordering (PR #75)**:
- `ManufacturerHandlerFactory` MUST use `TreeSet` with deterministic comparator
- `HashSet` caused flaky tests because iteration order varied between runs
- First matching handler wins in `getManufacturerHandler()` - order is critical!

**Type Detection Specificity (PR #74)**:
- `MPNUtils.getComponentType()` uses specificity scoring via `getTypeSpecificityScore()`
- Manufacturer-specific types (OPAMP_TI) score +150, generic types (IC) score -50
- Without scoring, iteration order could return IC instead of OPAMP_TI

**ComponentType.getBaseType() Completeness**:
- All manufacturer-specific types MUST be in the switch statement
- Missing types fall through to `default -> this` (returns self, not base type)
- Fixed in PR #74: Added TRANSISTOR_VISHAY, TRANSISTOR_NXP, OPAMP_ON, OPAMP_NXP, OPAMP_ROHM

**ComponentType.getManufacturer() Mapping (PR #76)**:
- Uses explicit `MANUFACTURER_SUFFIX_MAP` for special cases (ON→ON_SEMI, AD→ANALOG_DEVICES, SILABS→SILICON_LABS, DIODES→DIODES_INC)
- Falls back to direct `ComponentManufacturer.valueOf(suffix)` for standard cases
- Much more reliable than previous string-contains matching

**Cross-Handler Pattern Matching (PR #90 - CRITICAL FIX)**:
- Default `ManufacturerHandler.matches()` was using `PatternRegistry.getPattern(type)` which returned the first pattern from ANY handler
- This caused false matches when handlers were tested in alphabetical order (e.g., CypressHandler before STHandler)
- Fix: Added `matchesForCurrentHandler()` to PatternRegistry that only checks patterns for the current handler
- **IMPORTANT**: 7 handlers had custom `matches()` overrides with the same bug (using `patterns.getPattern(type)` as fallback):
  - NXPHandler, FairchildHandler, OnSemiHandler, MaximHandler, KemetHandler, WinbondHandler, TIHandler
  - All fixed by replacing fallback with `patterns.matchesForCurrentHandler()`
- Key insight: If tests pass locally but fail in CI, check for HashMap iteration order differences

### Known Gotchas
- Handler order in `ComponentManufacturer` affects detection priority for ambiguous MPNs
- Some MPNs legitimately match multiple manufacturers (second-source parts)
- **Handlers with custom matches() overrides**: Must use `patterns.matchesForHandler(upperMpn, type, getClass())` (the older `matchesForCurrentHandler()` is deprecated) NOT `patterns.getPattern(type)` for fallback matching
- **CI vs Local differences**: Usually caused by HashMap/HashSet iteration order - always use deterministic collections

### Historical Context
- CI test failures (pre-PR #75) were caused by non-deterministic HashSet iteration
- Test stability now achieved via TreeSet with class name comparator
- PR #90: Fixed cross-handler pattern matching that caused STM32 MPNs to match CypressHandler
- Some handlers have commented-out patterns (e.g., `ComponentManufacturer.java` lines 45-53) - unclear if deprecated or WIP

---

## See Also

### Advanced Skills
- `/handler-pattern-design` - Handler patterns, anti-patterns, and cleanup checklists
- `/similarity-calculator-architecture` - Calculator ordering and architectural patterns
- `/component-type-detection-hierarchy` - Type system architecture and specificity
- `/manufacturer-detection-from-mpn` - Manufacturer detection patterns and ordering

### Documentation
- **HISTORY.md** - Technical debt history and completed work
- **.docs/history/** - Detailed analyses of architectural decisions

---

<!-- Add new learnings above this line -->
