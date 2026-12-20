---
name: similarity-connector
description: Use when working with connector similarity calculations - comparing connector MPNs, pitch, pin count, rows, gender, mounting, plating, TE, Samtec, JST or Harwin series, or why a connector pair scores 0.0, below 0.75 or is not decoded.
---

# Connector Similarity Calculator Skill

Guidance for `ConnectorSimilarityCalculator` and `ConnectorPartNumberDecoder` (S19, behaviour change). For the scoring
architecture see `/similarity-metadata` and `/similarity-calculator-architecture`.

## What it does now

The first part number is the original, the second the candidate replacement. `ConnectorPartNumberDecoder` knows a part
only from a cited document; the old `ConnectorHandler` classes are no longer consulted for scoring.

| Spec | Importance | Rule |
|------|-----------|------|
| pitch, pin count, row count | CRITICAL | exact: 2.0 mm against 3.81 mm, 10 against 12 positions, single against double row: 0.0 |
| gender, mounting type | CRITICAL | scored where a document states them (Samtec TSW male / SSW female, through-hole; Harwin M20 male; TE AMP CT pin header). The JST series pages state neither, so they are empty for JST and a JST part against a Samtec part is 0.0 |
| orientation | HIGH | straight against right angle (Samtec -RA, -RE, -NA) |
| plating | LOW | exact string; a plating-only difference stays above 0.75 (TSW -L against -F) |

Another series with the same pitch (TE 282838 against 282842, both 10 mm), another vendor and another variant (Samtec
lead style, JST prefix and tail, Harwin size/finish code) are held below 0.75: no document calls them interchangeable.
One part decoded and the other not: 0.0. Neither decoded: `UndecodedPartScore` (at most 0.4). Same text: 1.0.

## Decoded series

TE Buchanan 282836 (5.00 mm), 282837 (5.08), 282838 and 282842 (10.00), 284392 (3.81) and AMP CT 292161 (2.00 mm): the
number after the last dash is the position count, prefix `1-` adds ten (TE product pages). Samtec TSW and SSW (key:
series, centers, pins per row, lead style, plating, row option, other option). JST XH, PH, SH, GH, ZH (series page
tables). Harwin M20-999 (positions, size/finish).

Not decoded (stated plainly): Molex (Micro-Fit, Mini-Fit, KK, PicoBlade; molex.com did not answer) and Amphenol decode
nothing (#209), nor do Hirose, Wuerth WR-PHD (no document read) and other TE series. `MolexHandler` and `AmphenolHandler`
still type their numbers as connectors, but a pair of them has no readable spec, so it scores `UndecodedPartScore`
(at most 0.4; 43045-0212 / 43045-0412 measured 0.36, an Amphenol pair 0.0) and a Molex part against a decoded one scores 0.0. Add a series only after reading its page or catalog.

Measured through `MPNUtils.calculateSimilarity` on this repository's code (not on real BOMs): `1-292161-0` / `1-284392-0` 0.0;
TSW-110-07-L-S / TSW-110-07-F-S (plating only) about 0.99. The sensor and connector held-out documents also fed the decoder
tables (#205), so held-out figures for these two families say less about generalisation.

## Gotchas

- The TE trace: `1-292161-0` against `1-284392-0` was 1.000 because the TE handler read pitch of 292161 as unknown (the
  old calculator skipped unknown specs) and gave 284392 the pitch 2.54 mm; the TE pages say 2.00 mm AMP CT header and
  3.81 mm Buchanan terminal block. The handler tables were corrected as well.
- Truth labels are symmetric and a swapped pair is a duplicate row: one row per pair.
