# Scan review threshold: which scans go to an admin

| | |
|---|---|
| Date | 2026-12-04 |
| Model | `cornguard_mobilenetv2_v5` |
| Review cutoff | **80%** since 2026-12-04 (60% before) |
| Corn check cutoff | 50%, no change recommended yet (section 5) |
| Status | **Built** (2026-12-04) as a development value. Expert or adviser approval (D-07) still pending. |

## Summary

- **Recommendation:** shared scans below 80% confidence go to an admin for review. Scans at 80% or higher are
  verified automatically, provided they also meet the photo and age rules in section 1.
- **Our data:** on 56 labelled images, raising the cutoff from 60% to 80% lowers the error rate among automatically
  verified scans from 10.2% to 2.9%. The share of scans needing review rises from 12% to 38%.
- **Published support:** a maize mobile app study uses 0.8 for classification, and a plant disease study that tested
  0.5 to 0.95 found 0.85 best.
- **Main limitation:** the sample is small and the phone scans were not labelled by an expert. The test should be
  repeated on new field photos before the figure is treated as final (section 8).
- **Corn check:** before any diagnosis, a photo scoring below 50% for corn is rejected. This is a separate cutoff with its
  own evidence (section 5).

## 1. How review works

The model has four classes, all for corn leaves: Northern Leaf Blight, Common Rust, Gray Leaf Spot and Healthy.
A separate corn/not-corn model checks each photo first and blocks those that score below 50% for corn (section 5).

A shared scan waits for an admin if **any** of these is true:

1. Its confidence is below the cutoff.
2. It has no photo.
3. It was captured more than 14 days before it was shared.

Otherwise it is verified automatically. Only verified scans count toward outbreak detection, so a wrong scan that is
verified automatically can affect outbreak levels. Admins can still reject a scan after automatic verification.

The rule is in `CornGuard/backend/convex/lib/scanReview.ts` (`AUTO_VERIFY_CONFIDENCE`).

### What the admin checks

| Disease | What to look for in the photo |
|---|---|
| Common Rust | Small, raised, reddish-brown bumps (pustules) with powdery spores |
| Northern Leaf Blight | Large, flat, tan, cigar-shaped lesions that cross the leaf veins |
| Gray Leaf Spot | Narrow, flat, rectangular lesions with straight edges, bounded by the leaf veins |

- **Verify** if the photo shows a corn leaf and the signs match the model's result.
- **Reject** if it is not a corn leaf or shows a different disease.
- **Leave it waiting**, or ask an agriculturist, if the photo is not clear enough to tell.

## 2. Why the 60% cutoff needs to change

The 60% cutoff was set on 2026-10-18, before v5. The code comment gives two reasons: about 5% of the scans that passed
were wrong, and the model's top score was about 92.5%. Neither describes v5. In the test below, 10.2% of the scans that
passed at 60% were wrong, and v5 scored as high as 97.8%.

## 3. Test on our own data

### 3.1 Images used

| Source | Total | Left out | Used | Wrong results |
|---|---|---|---|---|
| Labelled public web photos, lab and field (2026-11-27) | 45 | 5 that the corn check would block | 40 | 6 |
| Scans made in the app on a phone (2026-11-28) | 18 | 2 whose correct label was unclear (both 47%) | 16 | 4 |
| **Total** | 63 | 7 | **56** | **10** |

The confidence scores and labels come from `docs/ML_V5_PHONE_TEST.md` (section 2.2 and Appendix A). For each
cutoff, we counted the scans at or above it and how many of those were wrong.

### 3.2 Results

| Cutoff | Goes to review | Verified automatically | Wrong among those verified | 95% interval for the error rate | Wrong results caught by review |
|---|---|---|---|---|---|
| 60% (current) | 7 of 56 (12%) | 49 | 5 (10.2%) | 4–22% | 5 of 10 |
| 65% | 9 of 56 (16%) | 47 | 3 (6.4%) | 2–17% | 7 of 10 |
| 70% | 11 of 56 (20%) | 45 | 3 (6.7%) | 2–18% | 7 of 10 |
| 75% | 13 of 56 (23%) | 43 | 2 (4.7%) | 1–15% | 8 of 10 |
| **80% (recommended)** | **21 of 56 (38%)** | **35** | **1 (2.9%)** | **1–15%** | **9 of 10** |
| 85% | 28 of 56 (50%) | 28 | 1 (3.6%) | 1–18% | 9 of 10 |
| 90% | 45 of 56 (80%) | 11 | 0 (0%) | 0–26% | 10 of 10 |

Intervals are Wilson score intervals.

### 3.3 Why 80%

- It catches 9 of the 10 wrong results, compared with 5 of 10 at 60%.
- 85% catches no more errors, but sends half of all scans to review.
- 90% catches all 10, but leaves admins to check 80% of scans.
- 75% is the closest alternative. It needs less review (23%) but lets through one more wrong result.

The one wrong result still above 80% was a wide shot of yellow leaves and soil, read as Northern Leaf Blight at 87%.
The photo was not framed on a single leaf, so a higher cutoff is not the right fix for that kind of error.

## 4. Published studies

| Study | What it did | What it supports here |
|---|---|---|
| Singh et al. (2026) [1] | Maize pest and disease mobile app using field images. Used a 0.8 threshold for classification, to reduce false positives. | An 0.8 cutoff for classifying maize leaf images |
| Hasani et al. (2026) [2] | Tested thresholds from 0.5 to 0.95 on plant leaf images (including tomato, potato and pepper). 0.85 gave the best balance of precision and recall; predictions at or below it are rejected. | Choosing the cutoff by testing several values, and a result close to 0.8 |
| Geifman and El-Yaniv (2017) [3] | Set a confidence threshold from labelled data so that the error rate on accepted predictions stays under a chosen limit. | The method used in section 3 |
| Leibig et al. (2017) [4] | Referred the most uncertain eye disease predictions for further inspection, which improved accuracy on the rest. | Sending uncertain results to a person |

### What these studies do not show

- **None of them tests our exact rule**, which is sending plant scans below 80% to an admin. They support the cutoff and
  the idea of human review separately.
- **Singh et al. also use 0.6**, but for locating lesions in an image. CornGuard classifies the whole image, so their 0.8
  is the closer match. Their 0.8 applied to Common Rust versus fall armyworm, and the paper does not report how other
  values performed.
- **Leibig et al. found that ordinary softmax confidence did not give consistent improvements** when used for referral.
  Their gains came from a different uncertainty measure. CornGuard uses softmax confidence, so our own test matters
  more than this paper.

## 5. The corn / not-corn check (50%)

### 5.1 How it works

The disease model must choose one of its four classes for any photo, even a photo of a flower. So a separate two-class
model (`cornguard_corn_gate_v1`) first scores how likely the whole photo is to show corn.

| Corn score | What happens |
|---|---|
| 50% or higher | The area inside the frame box goes to the disease model |
| Below 50% | The farmer sees "This doesn't look like a corn leaf". There is no diagnosis, and nothing is saved or sent to an admin. |

The cutoff is `threshold` in `CornGuard/android/app/src/main/assets/corn_gate_config.json`.

### 5.2 Results at 50%

| Test | Result |
|---|---|
| The model's held-out test set (public, lab-style corn against flowers, people, other plants, objects and bad photos) | 99.68% of corn accepted, 99.67% of not-corn rejected |
| Our labelled corn photos, lab-style | 22 of 22 accepted |
| Our labelled corn photos, field | 18 of 23 accepted. **5 of 23 (22%) were wrongly blocked** (95% interval 10–42%). |

The 99% figures describe lab-style images and should not be quoted as field accuracy.

The five blocked field photos scored 13%, 31%, 43%, 44% and 47%. The disease model would have been wrong on four of them,
so lowering the cutoff would mostly let in photos that get a wrong diagnosis:

| Corn cutoff | Field corn photos blocked | Extra photos let in, compared with 50% | Of those, wrong diagnosis |
|---|---|---|---|
| **50% (current)** | 5 of 23 | – | – |
| 40% | 2 of 23 | 3 | 2 |
| 30% | 1 of 23 | 4 | 3 |

These 45 photos contain no non-corn images, so they cannot show how many non-corn photos a different cutoff would let in.

### 5.3 Published studies

| Study | What it found | What it supports here |
|---|---|---|
| Elkan (2001) [5] | Gives the formula for the best cutoff of a two-class model from the cost of each kind of error. Also notes that standard two-class classifiers implicitly use 0.5. | **The 50% cutoff.** When both errors cost the same, the formula gives 0.5. |
| Lyu et al. (2026) [6] | Rice disease classifiers give a disease label even to non-target images. The authors added a two-stage rejection step, which rejected 77.78% of non-rice images and kept 91.71% of real diseased leaves. | **Having a rejection step**, and the trade-off it brings: some real leaves are also blocked |
| Dong et al. (2024) [7] | Compared ways to reject unknown plant disease images using a score and a threshold. Found that a suitable threshold can be hard to find for some scores. | **Testing the cutoff on our own data** instead of copying a number from another study |

**Applying Elkan's formula to CornGuard.** With no cost for correct decisions, it simplifies to:

> cutoff = cost of accepting a non-corn photo ÷ (cost of accepting a non-corn photo + cost of blocking a corn photo)

- If both mistakes are equally bad, the cutoff is 1 ÷ (1 + 1) = **50%**.
- If accepting a non-corn photo is worse, the cutoff should be **above** 50%. This is arguably our case: a blocked farmer
  can retake the photo, while an accepted non-corn photo gets a false diagnosis that could be shared.

Neither argument supports going below 50%. The formula assumes the model's scores are accurate probabilities, which has
not been checked for this model on field photos.

### 5.4 What these studies do not show

- **No study found tests a 50% corn/not-corn cutoff on maize photos.** Elkan's paper is general theory, not about plants.
- **Lyu et al. use a different method**: a colour filter and a consistency check, not a two-class model. Their vegetation
  threshold of 0.35 is not comparable to our 50%. Their non-rice images were cats and dogs, which are easier to reject
  than other plants.
- **Dong et al. test unknown plant diseases**, not a corn/not-corn model. Their scores measure uncertainty, so their
  threshold values cannot be applied here.

### 5.5 Paper to check before citing

Bahaa et al. (2026) [8] describe a plant disease mobile app. According to a search summary, it uses the same two-step
design as CornGuard: a two-class model first checks whether the photo shows a leaf, and only leaf photos go on to the
disease model.

**Not verified.** The full text could not be opened, and the abstract does not mention this step. Before citing it, read
the paper and confirm:

- that the leaf / non-leaf step is there, and why the authors added it
- which cutoff it uses, if one is given
- how well it worked, and on what images

If confirmed, it would support the two-step design. It would support the 50% cutoff only if the paper states that value.

### 5.6 Recommendation

Keep 50% for now. Retest it with the new field photos, including non-corn plants that farmers may photograph, such as
grass, rice, sugarcane and banana leaves.

## 6. Limitations

These apply to the review cutoff in section 3. Section 5 covers the limits of the corn check.

- **Small sample.** Only 35 scans passed at 80%. The true error rate could be anywhere from about 1% to 15%.
- **Same data for choosing and measuring.** The cutoff was picked using the same 56 images that measured it, so the
  2.9% may be optimistic.
- **Labels not confirmed by an expert.** The phone scans were labelled by eye.
- **Mixed image sources.** Many of the images are lab-style web photos, which are easier than photos taken in a field.
- **No class for other problems.** Nutrient yellowing, insect damage and other diseases are forced into one of the four
  classes, sometimes with high confidence.

## 7. Likely questions and answers

**Why 80% for review?**
In our test it caught 9 of 10 wrong results, compared with 5 of 10 at 60%. Going to 85% caught no more but sent half of
all scans to review. A maize app study also uses 0.8 for classification [1].

**Why 50% for the corn check?**
It is the standard cutoff for a two-class model when both kinds of error cost the same [5]. It was not tuned on field
photos, and no study we found tests it on corn.

**Are both errors really equal in the corn check?**
Probably not. A blocked farmer can retake the photo, but an accepted non-corn photo gets a false diagnosis. That argues
for 50% or higher, not lower. The right value has to be measured with non-corn photos, which is a next step.

**Why are the two cutoffs different?**
They answer different questions. The corn check asks "is this corn?" and has two possible answers. The review cutoff asks
"is the model sure enough of this result to count it without a person checking?"

**Is the model 99% accurate at recognising corn?**
Only on lab-style test images. On our field photos, the check accepted 18 of 23 corn photos (78%).

**Is a 2.9% error rate proven?**
No. It is 1 wrong result out of 35, so the true rate could be about 1% to 15%. A larger, expert-labelled field test is
needed.

## 8. Next steps

1. **Collect new photos.** Take at least 100 to 200 with the app's camera in local fields, covering all four classes.
   Add photos of other plants to test the corn check.
2. **Have an agriculturist label them** without seeing the model's result.
3. **Repeat the tables in sections 3.2 and 5.2** on the new photos and confirm or adjust both cutoffs.
4. **Read Bahaa et al. (2026)** and either cite it or remove section 5.5 and reference 8.
5. **Agree on the cutoffs** with the team and adviser, then update the code.

### If 80% is approved

The design, the files to change, the risks and the approvals needed are in
[PROPOSED_FEATURE_UPDATE.md](PROPOSED_FEATURE_UPDATE.md). Decision gate D-07 requires an agricultural expert or the adviser
to approve this cutoff.

The outbreak score weights in `backend/convex/lib/outbreakRules.ts` (80% and above = 1.0, 60–79% = 0.6, below = 0.3)
can stay as they are. New scans below 80% would count only after an admin verifies them.

## References

1. Singh, N., Malik, M., Khokhar, M. K., Kumar, A., Choudhary, M., Kumar, M., Nayak, N., & Singh, A. K. (2026).
   Mobile-assisted deep learning framework for identification of insect pests and diseases of maize from field images.
   *Frontiers in Plant Science, 17*, 1803005. https://doi.org/10.3389/fpls.2026.1803005
2. Hasani, Z., Fondaj, J., Bytyqi, D., & Misini, S. (2026). Comparative evaluation of deep learning models for plant
   disease classification with edge-aware performance analysis. *PLOS ONE, 21*(6), e0349901.
   https://doi.org/10.1371/journal.pone.0349901
3. Geifman, Y., & El-Yaniv, R. (2017). Selective classification for deep neural networks. *Advances in Neural
   Information Processing Systems, 30*. https://arxiv.org/abs/1705.08500
4. Leibig, C., Allken, V., Ayhan, M. S., Berens, P., & Wahl, S. (2017). Leveraging uncertainty information from deep
   neural networks for disease detection. *Scientific Reports, 7*, 17816. https://doi.org/10.1038/s41598-017-17876-z
5. Elkan, C. (2001). The foundations of cost-sensitive learning. *Proceedings of the Seventeenth International Joint
   Conference on Artificial Intelligence (IJCAI-01)*, 973–978. https://cseweb.ucsd.edu/~elkan/rescale.pdf
6. Lyu, X., Bai, L., Yu, Y., & Liu, L. (2026). Knowledge-guided multi-task learning with cascade out-of-distribution
   rejection for rice leaf disease diagnosis. *PLOS ONE, 21*(11), e0362080. https://doi.org/10.1371/journal.pone.0362080
7. Dong, J., Fuentes, A., Zhou, H., Jeong, Y., Yoon, S., & Park, D. S. (2024). The impact of fine-tuning paradigms on
   unknown plant diseases recognition. *Scientific Reports, 14*, 17900. https://doi.org/10.1038/s41598-024-66958-2
8. *Not yet verified, see section 5.5.* Bahaa, M., Hesham, A., Ashraf, F., & Abdel-Hamid, L. (2026). A smart AIoT-based
   mobile application for plant disease detection and environment management in small-scale farms using MobileViT.
   *AgriEngineering, 8*(1), 11. https://doi.org/10.3390/agriengineering8010011
