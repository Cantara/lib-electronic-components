# Release notes for 26.12.20 (owner-facing, not part of the library API)

Prepared 2026-12-20 on branch `release/prep-26.12.20`. Docs only: no pom change, no tag, nothing pushed. Details are in CHANGELOG.md under 26.12.20.

## What this release is
PRs #191 to #209 since 26.12.0: documented-spec scoring for voltage regulators, op-amps, logic, LEDs, sensors and connectors; tolerance scoring; packaging-suffix rules; more type detection; pin-compatibility model and a pure `netcheck` package.

## API compatibility (javac + `javap -public`, 26.12.0 tag vs main)
Three compile-time breaks, all in rarely used classes:
- `OpAmpCharacteristics` public constructor removed (#192)
- `OpAmpCharacteristics.extractBaseFamily(String)` removed (#192)
- `CapacitorPartNumberDecoder.Decoded` constructor 4 to 5 arguments (#193)
Everything else is additive. Scores and detected types changed a lot for the affected families (CHANGELOG, "Behaviour changes"), so consumers with tests that pin old equivalences will see failures. Decide whether a 26.12.x version number is the right signal for that.

## Before you run the Jenkins release
1. CI on main: the run for e969741 was still in progress when I looked; the two before it were green. Wait for it.
2. Whole-test result: whole root `pkg:no.cantara` from this worktree (my javac and JUnit runner, not Maven): 16,122 found, 16,119 passed, 0 failed, 3 skipped. Run the real `mvn verify` in Jenkins or locally; I could not run Maven (no offline repo).
3. `kcp validate`: valid on this branch. `knowledge.yaml.sig` is re-signed by CI after each merge; check main has no pending `[skip-sign]` drift.
4. Merge this docs branch to main first if you want CHANGELOG and these notes in the tag. Releasing from main without it is also fine.
5. Check `git log lib-electronics-components-26.12.0..origin/main` has nothing new beyond #209 and the sig commits.

## Version
main is 26.12.1-SNAPSHOT, so the release plugin will propose release version 26.12.1. You want 26.12.20: set the release version in the Jenkins job parameters if the job offers one. I could not see the job or its parameters, so I have not verified that it does. Also set the next development version (for example 26.12.21-SNAPSHOT) if asked. I did not touch the pom.

## Open caveats
- All accuracy numbers are on the repo's own document-sourced truth set, not on real BOMs. Most rows were written by the same agents that built the decoders; for sensors and connectors the held-out documents also fed the decoder tables.
- Held-out recall is about 51% (173/338 at threshold 0.75, hard rows, after #209); held-out false equivalences 48/865. Held-out LED recall is 0/29.
- Manufacturers are not decoded for most vendors; unknown is scored as a mismatch (0.0), which lowers recall for unread vendors. Molex and Amphenol connectors decode nothing (#209).
- Several datasheets were read from third-party mirrors (#209: SparkFun, components101; AMS1117 over http). Treat the cited URLs as evidence to re-check.
- Maven and module-mode compile were not run in the PRs; CI is the check.
- The API comparison does not cover behaviour, annotations or resources.
