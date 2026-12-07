# CornGuard - GIS Data & Map Setup

CornGuard has no map server. The maps are Leaflet pages that read **bundled** boundary files and
**Convex** data, over **OpenStreetMap** tiles. This file explains where each GIS input comes from,
how to rebuild it, and what must stay in step. Credits and licences:
[`CornGuard/THIRD_PARTY_NOTICES.md`](../CornGuard/THIRD_PARTY_NOTICES.md).

## 1. Where the maps are

| Map | Code | Reads |
|---|---|---|
| App Outbreak Map (Heat \| Farms) | `android/app/src/main/assets/map/outbreak-map.html`, `ui/map/` (WebView) | Bundled boundaries, `barangayStats:getAllStats`, `diagnosisRecords:mapReports`, `users:communityFarms`, `demoFarmAreas:list` |
| App farm boundary walk / farm picker | `assets/map/farm-boundary.html`, `select-farm.html` | Bundled boundaries, the phone's GPS |
| Admin Outbreak Map | `admin-web/src/pages/MapPage.tsx` | Its own copy of the boundaries, `getAllStats` (`includeBaselines`), `admin:mapReports`, `admin:walkedFarms`, `demoFarmAreas:list` |

Leaflet 1.9.4 is bundled in `assets/map/leaflet/` so the map code needs no download.
Tiles are fetched at runtime: OpenStreetMap (`tile.openstreetmap.org`), and on the admin map an
optional Esri World Imagery satellite view. Neither needs an API key.

## 2. Data inputs

| Data | File(s) | Source | Built by |
|---|---|---|---|
| Bukidnon barangay outlines (464) | `android/app/src/main/assets/geo/bukidnon-barangays.json`, admin web's `src/assets/bukidnon-barangays.json` | philippines-json-maps v1.1.1 `hires` (OCHA COD-AB: NAMRIA, PSA), PSGC 3Q 2026, CC BY-IGO 3.0 | `admin-web/scripts/build-boundaries.mjs <folder>` |
| Barangay centroids | `backend/convex/lib/barangayCentroids.ts` | The outlines above | `backend/scripts/build-barangay-centroids.mjs` |
| Bordering barangays (alert reach) | `backend/convex/barangayNeighbors.ts` | The outlines above | `backend/scripts/build-barangay-neighbors.mjs` |
| Philippine place list (type-ahead) | `android/app/src/main/assets/geo/ph-places.txt` | PSGC via the PSGC API (2026-12-05); Bukidnon rows from the outlines | `gis/ph-places/build_ph_places.py` |
| Demo farm areas (D-13) | `gis/demo-farm-areas/out/` → Convex table `demoFarmAreas` | ESA WorldCover 2021 v200 (CC BY 4.0) + the NAMRIA/PSA outlines | `gis/demo-farm-areas/build_demo_farm_areas.py` |

## 3. Names must match exactly
Outbreak stats, baselines, alerts and search key on the **barangay and municipality names** (names
repeat across towns, so both are always used together). When the outlines are rebuilt:
1. Keep the names exactly as they are (`build-boundaries.mjs` does this).
2. Update both copies (app and admin web).
3. Regenerate the centroids and the neighbour table, and the place list's Bukidnon rows.
4. Re-run the demo farm area generator if the outlines changed, and re-import it.
5. Run `npm run test:rules` and the generator's tests.

## 4. Demo farm areas (D-13)
Made-up polygons, 3-5 per Bukidnon barangay that has farmland (1,736 areas in 446 of 464
barangays), labelled "Simulated farm area (demo)" everywhere. Never linked to a user, never
counted. Every tunable value is in `gis/demo-farm-areas/rules.py`; the method and limits are in
[`docs/DEMO_FARM_AREA_METHOD.md`](../docs/DEMO_FARM_AREA_METHOD.md).

```sh
cd CornGuard/gis/demo-farm-areas
python -m venv .venv
.venv/bin/python -m pip install -r requirements.txt    # Windows: .venv/Scripts/python
.venv/bin/python build_demo_farm_areas.py              # writes out/ only
.venv/bin/python -m pytest tests -q
```
The first run downloads its inputs into `.cache/` (git-ignored). The same inputs and `rules.py`
always give byte-identical output. Load into Convex from `CornGuard/backend/`:
`npx convex import --table demoFarmAreas --replace ../gis/demo-farm-areas/out/demo-farm-areas.convex.jsonl`
(shared deployment: ask first, see [CLAUDE.md](CLAUDE.md)).

## 5. Before a public release
- `tile.openstreetmap.org` is for development and light use under the OSM Tile Usage Policy. A
  release with many users needs a tile provider with a suitable plan. [TODO: decision.]
- Esri imagery is streamed only, never cached; check Esri's licensing for release traffic.
- Keep the on-map attributions (OpenStreetMap, Esri, ESA WorldCover) in place.
