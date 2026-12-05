# CornGuard disease model v5: phone test with the frame-the-leaf step

What happened when the v5 model and the new frame-the-leaf step were tested together on a real phone.
Follows [`ML_V5_FIELD_RETRAINING.md`](ML_V5_FIELD_RETRAINING.md) (how v5 was trained, and its §9 verdict).

| | |
|---|---|
| Date | 2026-11-28 |
| Build tested | `develop` at `cae663a` (v5 model from `0738f88` + frame-the-leaf step from `86b897e`), app `0.2.5.2-debug` |
| Model | `cornguard_mobilenetv2_v5`, `model.tflite` SHA-256 `147b23cb…7526023db` |
| Compared with | `cornguard_mobilenetv2_v4` (the `model.tflite` from `0738f88^`) |
| Device | Android phone, API 35, over USB (`adb`) |

## Summary

- **On a fixed set of 45 labelled photos, v5 scores the same as v4 (35/45).** It is better on field common
  rust (9/9 vs 7/9) and slightly worse on lab gray leaf spot and field northern leaf blight (NLB). On
  field healthy photos it scores the same: 3/9, the same 6 photos wrong.
- **With the frame-the-leaf step, healthy leaves come back Healthy.** In 18 scans on the phone, every
  clearly healthy leaf where the box covered just that leaf came back Healthy (10/10, 73–92%). In the
  §9.4 phone scans before this step, none did.
- **Results are still wrong when the box holds a whole plant or scene.** Three such scans came back NLB
  at 54–87%, which is confident enough to be trusted. The step only helps if the farmer puts the box on a single leaf.
- **New failure: water drops.** A wet healthy leaf came back Common Rust (55%).
- **The app on the phone matches the PC run.** The installed app runs the v5 file, and its predictions
  agree with the PC run on 44 of the 45 photos.
- **One instrumented test is broken** (see [§4](#4-test-suite-status)). This predates v5.

---

## 1. Fixed photo set: v4 vs v5

### 1.1 Method

The 45 labelled photos from the 2026-11-27 model check (22 lab-style, 23 field; public web images, named
`<disease>__<lab|field>__<id>.jpg`) were run through both models with the app's own preprocessing:
centre square crop, bilinear resize to 224×224, `x / 127.5 - 1`. The corn gate score is shown for
reference; this table does not drop photos the gate would reject.

Run on the PC with `ai-edge-litert` (TF 2.16 cannot open v4), script
`.local-test/leaf-model-check-2026-11-27/scripts/run_models.py` (local only):

```
python run_models.py <photos dir> <assets dir with v4 model.tflite + labels + corn gate> <v5 model.tflite>
```

### 1.2 Results

| Set | Class | v4 | v5 |
|---|---|---|---|
| Lab | Northern leaf blight | 4/4 | 4/4 |
| Lab | Common rust | 4/4 | 4/4 |
| Lab | Gray leaf spot | 4/4 | 3/4 |
| Lab | Healthy | 10/10 | 10/10 |
| Field | Northern leaf blight | 3/4 | 2/4 |
| Field | Common rust | 7/9 | **9/9** |
| Field | Gray leaf spot | 0/1 | 0/1 |
| Field | Healthy | 3/9 | 3/9 |
| | **Total** | **35/45** | **35/45** |

Where the two models disagree:

| Photo | v4 | v5 |
|---|---|---|
| `common_rust__field__wm07` | GLS 65% ✗ | Rust 86% ✓ |
| `common_rust__field__wm11` | GLS 62% ✗ | Rust 77% ✓ |
| `gray_leaf_spot__lab__pv01` | GLS 36% ✓ | Rust 51% ✗ |
| `northern_leaf_blight__field__wm05` | NLB 56% ✓ | Rust 49% ✗ |

The 6 field healthy photos that fail are the same for both models. Most are whole plants or scenes
(iNaturalist shots). v5 is less sure about them (for example NLB 84% → 41%), but still gets them
wrong. Every row is in [Appendix A](#appendix-a-45-photo-results).

### 1.3 Phone matches PC

The same 45 photos were run on the phone through the app's own decode and classifier
(`EmulatorLeafImagesTest`, which also checks the installed `model.tflite` byte for byte). The phone got
34/45. It agreed with the PC on 44 photos; the odd one out was already a close call on the PC
(`common_rust__field__wm12`: Rust 46% on the PC, GLS on the phone).

The same test also tries the other input scalings. `zero_to_one` scored 38/45 against 34/45 for the
configured `minus_one_to_one`. v5 was trained with `[-1, 1]` (`ML_V5_FIELD_RETRAINING.md` §5.1), and
45 photos is too few to read anything into this, so **this is not a reason to change the scaling.**
It's noted here only so nobody is surprised by it later.

---

## 2. Phone scans with the frame-the-leaf step

### 2.1 Method

The debug APK from `cae663a` was installed over the existing app (`adb install -r`, app data kept).
The tester made 18 scans through the app's normal Scan flow, placing the frame box each time.
Afterwards the results were copied read-only from the phone's Room database (`databases/cornguard.db`,
table `diagnosis_records`) and the saved images (`files/scans/`, which hold the **cropped box**, the
same image the model saw). Nothing on the phone was changed.

The labels in the table below were judged **by eye from the images**. They are not
expert-confirmed. Whether each source photo came from the camera or the gallery was not recorded.

![Contact sheet of the 18 scans, labelled with scan number, v5 result, confidence and crop size in pixels](../CornGuard/ml/v5_field/phone_test_2026-11-28/contact_sheet.jpg)

Raw results: [`ml/v5_field/phone_test_2026-11-28/scan_results.csv`](../CornGuard/ml/v5_field/phone_test_2026-11-28/scan_results.csv).

### 2.2 Results

| Scan | What the crop shows | v5 result | Verdict |
|---|---|---|---|
| 2, 3, 5, 7, 8, 9, 10, 11, 15 | One healthy leaf filling the box (some dust, glare, small specks) | Healthy 73–92% | ✓ 9/9 |
| 6 | Healthy leaf with yellow-green striping | Healthy 85% | ✓ |
| 4 | Leaf with rust pustules and a tan elongated lesion | NLB 80% | ✓ diseased (both signs visible, so either label is fair) |
| 12 | Large tan dead areas on leaves | NLB 55% | ✓ plausible |
| 17 | Pale, yellowing leaf | Healthy 47% | ? likely nutrient yellowing; low confidence |
| 1 | Wide view: yellowing leaf with holes, plants behind | Rust 47% | ? box not on one leaf; low confidence |
| 13 | Whole healthy plant with tassel | NLB 77% | ✗ box covers the whole plant |
| 16 | Whole plant with a seed head (may not be corn) | NLB 54% | ✗ box covers the whole plant; also passed the corn gate |
| 18 | Wide view: yellow leaves and soil | NLB 87% | ✗ box covers a scene; looks like nutrient yellowing, not NLB |
| 14 | Healthy leaf covered in water drops | Rust 55% | ✗ drops read as rust pustules |

### 2.3 What this shows

1. **The framing fix works when it is used as intended.** Every healthy leaf that filled the box came
   back Healthy. This agrees with the crop test in `ML_V5_FIELD_RETRAINING.md` §9.4.
2. **Users don't always use it as intended.** In 3 of 18 scans the box held a whole plant or a scene,
   and all three came back NLB at 54–87%. Scans 13 (77%) and 18 (87%) are above the 0.60 auto-verify
   threshold, so scans like these could feed outbreak alerts. The step needs more guidance (a tighter starting box,
   clearer instructions, or a warning when the crop doesn't look like a single leaf).
3. **Wet leaves are a new failure.** The 45-photo set had none. It needs more examples before deciding
   on a fix (for example, telling users to photograph dry leaves).
4. **Yellowing has no correct class.** Nutrient yellowing (scans 17, 18) is not one of the four classes,
   so the model has to call it Healthy or a disease.
5. **Many crops were small** (about 230–260 px on a side for 9 of 18). If the source images were full-size
   camera photos, the box was very small relative to the image. This is worth checking, because
   anything under 224 px is upscaled before the model sees it.

---

## 3. Recommendation

- **Keep v5** for its field rust gain (and the field GLS gain measured in the training write-up). It
  does not fix healthy-leaf misreads by itself.
- **Next work on the healthy-leaf problem goes into the framing step, not the model.** The ✗ rows above
  are framing failures, not model failures.
- **Before deciding on auto-verify / alerts**, repeat this test with real field photos taken with the app's
  camera (not gallery images), with the photo source recorded for each scan.

---

## 4. Test suite status

| Check | Result |
|---|---|
| `assembleDebug`, `assembleDebugAndroidTest` | Build OK |
| Unit tests (`testDebugUnitTest`), including `LeafFrameTest` | 68 run, 0 failed |
| `TfliteCornLeafClassifierTest` (on the phone) | Pass: loads v5, version `cornguard_mobilenetv2_v5` |
| `ModelNormalizationCalibrationTest` | Skipped: no images in `androidTest/assets/calibration/` |
| `InternetLeafImagesTest` | Skipped: app cannot read files pushed by `adb` into its external files dir on API 35 |
| `EmulatorLeafImagesTest` | **Fails**: see below |

**`EmulatorLeafImagesTest` pins a stale model hash.** `EXPECTED_MODEL_SHA256` and `EXPECTED_MODEL_NAME`
([`EmulatorLeafImagesTest.kt:157-159`](../CornGuard/android/app/src/androidTest/java/com/cornguard/app/model/EmulatorLeafImagesTest.kt#L157-L159))
still describe `cornguard_v3_model.tflite` (`DFE14EFC…`). The v5 commit only bumped
`EXPECTED_MODEL_VERSION`, so the test has failed since v4 was bundled. For §1.3 the v5 hash
(`147B23CBBD87E76E6D30E1022ABFE6E76BBB5BA894CDB0867B4551D7526023DB`) was put in locally for one run and
the file was then restored. **Fix:** set the hash to that value and the name to `cornguard_mobilenetv2_v5`.

---

## 5. Reproducing

**Phone, 45-photo set** (from `CornGuard/android`, with `ANDROID_HOME` set):

```bash
bash gradlew assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell mkdir -p /sdcard/Pictures/CornGuard
adb push <photos>/. /sdcard/Pictures/CornGuard/
# index each file so MediaStore (which the test queries) can see it:
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d file:///sdcard/Pictures/CornGuard/<file>
adb shell pm grant com.cornguard.app.debug android.permission.READ_MEDIA_IMAGES
adb shell am instrument -w -e class com.cornguard.app.model.EmulatorLeafImagesTest \
  com.cornguard.app.debug.test/androidx.test.runner.AndroidJUnitRunner
adb logcat -d -s LeafImageTest:I
```

Use `adb install -r`, not `connectedAndroidTest`, which uninstalls the app (and its local scan
history) afterwards. Delete the pushed photos from `Pictures/CornGuard/` when done, or they stay in
the phone's gallery.

**Reading scans off the phone** (read-only; debug build only):

```bash
for f in cornguard.db cornguard.db-wal cornguard.db-shm; do
  adb exec-out run-as com.cornguard.app.debug cat databases/$f > $f
done
sqlite3 cornguard.db "select localId, diseaseCode, confidence, imageUriOrLocalPath, modelVersion from diagnosis_records"
adb exec-out run-as com.cornguard.app.debug cat files/scans/<scan_file>.jpg > <scan_file>.jpg
```

Copy the `-wal` file too; recent scans are only in it until SQLite merges it into the main file.

---

## Appendix A: 45-photo results

Gate = corn gate "corn" probability (%). Each model column: top class, its probability, OK/BAD against
the file name, and the Healthy probability.

```
photo                                       gate                            v4                            v5
common_rust__field__wm04.jpg                43.2      Rust  63.6% OK  H=  6.2%      Rust  76.7% OK  H= 17.1%
common_rust__field__wm06.jpg               100.0      Rust  75.0% OK  H=  5.6%      Rust  95.5% OK  H=  0.6%
common_rust__field__wm07.jpg                98.5       GLS  64.6% BAD H=  7.7%      Rust  86.4% OK  H=  2.0%
common_rust__field__wm08.jpg               100.0      Rust  67.6% OK  H=  5.0%      Rust  95.8% OK  H=  0.4%
common_rust__field__wm10.jpg                98.9      Rust  60.6% OK  H=  4.3%      Rust  94.0% OK  H=  2.0%
common_rust__field__wm11.jpg                99.4       GLS  62.1% BAD H=  4.2%      Rust  77.1% OK  H=  2.9%
common_rust__field__wm12.jpg               100.0      Rust  39.8% OK  H= 13.7%      Rust  46.1% OK  H=  7.1%
common_rust__field__wm17.jpg                98.8      Rust  38.8% OK  H=  8.8%      Rust  65.7% OK  H=  4.6%
common_rust__field__wm18.jpg               100.0      Rust  37.4% OK  H=  7.0%      Rust  87.6% OK  H=  2.0%
common_rust__lab__pv01.jpg                  90.7      Rust  80.6% OK  H=  8.3%      Rust  77.5% OK  H=  7.0%
common_rust__lab__pv02.jpg                 100.0      Rust  87.8% OK  H=  5.7%      Rust  84.8% OK  H=  5.0%
common_rust__lab__pv03.jpg                  99.9      Rust  85.7% OK  H=  6.6%      Rust  90.1% OK  H=  3.0%
common_rust__lab__pv04.jpg                 100.0      Rust  81.6% OK  H=  6.6%      Rust  95.3% OK  H=  1.2%
gray_leaf_spot__field__wm01.jpg             99.8      Rust  33.7% BAD H= 13.2%      Rust  62.4% BAD H=  5.4%
gray_leaf_spot__lab__pv01.jpg              100.0       GLS  35.9% OK  H= 13.3%      Rust  51.4% BAD H= 10.6%
gray_leaf_spot__lab__pv02.jpg               99.4       GLS  96.5% OK  H=  1.2%       GLS  97.8% OK  H=  0.4%
gray_leaf_spot__lab__pv03.jpg               99.8       GLS  90.0% OK  H=  1.3%       GLS  81.9% OK  H=  2.1%
gray_leaf_spot__lab__pv04.jpg              100.0       GLS  65.2% OK  H=  3.5%       GLS  78.9% OK  H=  1.5%
healthy__field__inat1.jpg                   57.4       NLB  88.4% BAD H=  1.4%       NLB  71.8% BAD H=  3.1%
healthy__field__inat2.jpg                   47.0       NLB  83.7% BAD H=  2.2%       NLB  40.5% BAD H= 27.6%
healthy__field__inat3.jpg                   30.5       NLB  93.8% BAD H=  0.6%       NLB  84.1% BAD H=  1.7%
healthy__field__wm01.jpg                    43.6       NLB  75.8% BAD H=  2.7%       NLB  55.9% BAD H=  5.3%
healthy__field__wm05.jpg                    98.9   Healthy  87.2% OK  H= 87.2%   Healthy  93.0% OK  H= 93.0%
healthy__field__wm06.jpg                    99.7      Rust  51.5% BAD H= 16.4%      Rust  48.7% BAD H= 33.5%
healthy__field__wm07.jpg                    98.2      Rust  45.2% BAD H= 20.2%      Rust  61.8% BAD H= 15.0%
healthy__field__wm12.jpg                    99.8   Healthy  57.6% OK  H= 57.6%   Healthy  67.2% OK  H= 67.2%
healthy__field__wm13.jpg                    99.8   Healthy  74.4% OK  H= 74.4%   Healthy  87.9% OK  H= 87.9%
healthy__lab__pv01.jpg                     100.0   Healthy  88.7% OK  H= 88.7%   Healthy  86.5% OK  H= 86.5%
healthy__lab__pv02.jpg                     100.0   Healthy  81.7% OK  H= 81.7%   Healthy  88.5% OK  H= 88.5%
healthy__lab__pv03.jpg                      98.5   Healthy  83.0% OK  H= 83.0%   Healthy  91.4% OK  H= 91.4%
healthy__lab__pv04.jpg                     100.0   Healthy  89.7% OK  H= 89.7%   Healthy  88.7% OK  H= 88.7%
healthy__lab__pv05.jpg                     100.0   Healthy  90.3% OK  H= 90.3%   Healthy  91.6% OK  H= 91.6%
healthy__lab__pv06.jpg                      90.2   Healthy  88.6% OK  H= 88.6%   Healthy  86.6% OK  H= 86.6%
healthy__lab__pv07.jpg                      99.8   Healthy  86.8% OK  H= 86.8%   Healthy  89.5% OK  H= 89.5%
healthy__lab__pv08.jpg                      99.9   Healthy  70.0% OK  H= 70.0%   Healthy  78.9% OK  H= 78.9%
healthy__lab__pv09.jpg                     100.0   Healthy  86.9% OK  H= 86.9%   Healthy  89.1% OK  H= 89.1%
healthy__lab__pv10.jpg                     100.0   Healthy  87.8% OK  H= 87.8%   Healthy  88.4% OK  H= 88.4%
northern_leaf_blight__field__wm01.jpg       97.8       NLB  97.2% OK  H=  0.1%       NLB  83.8% OK  H=  1.7%
northern_leaf_blight__field__wm03.jpg       98.8       NLB  71.3% OK  H=  3.0%       NLB  87.6% OK  H=  0.9%
northern_leaf_blight__field__wm04.jpg       13.2       GLS  38.8% BAD H= 20.9%       GLS  53.1% BAD H= 21.3%
northern_leaf_blight__field__wm05.jpg       86.7       NLB  55.7% OK  H=  6.3%      Rust  48.6% BAD H=  3.5%
northern_leaf_blight__lab__pv01.jpg         95.1       NLB  90.8% OK  H=  2.1%       NLB  91.5% OK  H=  1.9%
northern_leaf_blight__lab__pv02.jpg        100.0       NLB  92.9% OK  H=  1.8%       NLB  88.3% OK  H=  2.9%
northern_leaf_blight__lab__pv03.jpg        100.0       NLB  94.9% OK  H=  1.3%       NLB  87.3% OK  H=  3.6%
northern_leaf_blight__lab__pv04.jpg        100.0       NLB  79.3% OK  H=  3.6%       NLB  79.3% OK  H=  3.6%
```
