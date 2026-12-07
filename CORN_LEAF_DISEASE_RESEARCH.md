# Corn leaf diseases: how they work, show, spread, end and are managed

| | |
|---|---|
| Date | 2026-12-07 |
| Covers | The three diseases the model detects: Northern Leaf Blight, Common Rust (with southern rust), Gray Leaf Spot |
| Status | **Research.** Proposes no change to the app. Not yet checked by a plant pathologist. |
| Related | [docs/TREATMENT_SOURCES.md](docs/TREATMENT_SOURCES.md) (products, doses, Philippine registrations), [OUTBREAK_THRESHOLD_AND_DURATION.md](OUTBREAK_THRESHOLD_AND_DURATION.md) (when an outbreak starts and ends) |

## Summary

All three are fungal leaf diseases. They work the same way: a spore lands on a wet leaf, gets in, and after one to three
weeks makes a spot that produces new spores. Those spores start new spots on the same plant and on nearby plants, again
and again, for as long as the weather stays wet and the leaves stay green.

| | Northern Leaf Blight | Rust (common / southern) | Gray Leaf Spot |
|---|---|---|---|
| Fungus | *Exserohilum turcicum* | *Puccinia sorghi* / *Puccinia polysora* | *Cercospora zeae-maydis* (also *C. zeina*) |
| Lives between crops in | Old corn residue on the soil surface | **Only living green corn.** Not in residue. | Old corn residue on the soil surface, for more than a year |
| Favoured by | 18–27 °C, 6–18 h of wet leaves | Common: 16–25 °C, about 6 h dew. Southern: 25–31 °C, 4–6 h dew | 24–29 °C, humidity over 90% for 12 h or more |
| Infection to visible spot | 1–2 weeks | 3–4 days (common rust) | About 9 days to 2 weeks |
| One full cycle (infection to new spores) | 7–14 days; about 20 days on resistant hybrids | 7–14 days; southern rust as short as 9 days | 14–21 days; 21–28 days on tolerant hybrids |
| What it looks like | Long cigar-shaped grey-green to tan lesions, 2.5–18 cm | Small powdery brick-red (common) or orange (southern) pustules | Narrow rectangular tan to grey lesions between the veins, up to 5–7 cm |
| Starts on | Lower leaves | Anywhere, often upper leaves | Lower leaves |
| Stops when | Hot dry sunny weather; crop matures | Hot dry weather; leaves age; corn dies | Dry weather (it pauses, then resumes); crop matures |
| Main control | Resistant hybrid, rotation, burying residue, fungicide at tasseling | Resistant hybrid, fungicide at first pustules in high-value corn | Resistant (tolerant) hybrid, rotation, burying residue, fungicide at tasseling |

Four findings matter most for CornGuard:

1. **None of these can be cured on the leaf.** A lesion is dead tissue and stays dead. Fungicides protect leaf tissue
   that is not yet infected [9]. The goal is to keep the ear leaf and the leaves above it clean around tasseling. The
   app's treatment guides already say this.
2. **An epidemic in a field ends when the corn matures or dies**, or earlier if hot, dry weather arrives. The fungus does
   not go away. Blight and Gray Leaf Spot wait in the residue for the next crop. Rust moves to younger green corn nearby.
3. **Gray Leaf Spot cycles are slower than rust.** [OUTBREAK_THRESHOLD_AND_DURATION.md](OUTBREAK_THRESHOLD_AND_DURATION.md)
   §5.3 bases its 4 quiet weeks on two rust cycles and notes it had no source for the other two diseases. With these
   numbers, 4 weeks covers two cycles of rust and of blight on susceptible hybrids, but only one to two cycles of Gray Leaf
   Spot (section 6.1).
4. **The rust in Bukidnon may be southern rust, not common rust.** The DA corn guide names leaf rust as *Puccinia
   polysora* [14]. A Pacific plant-health fact sheet says southern rust is the more common rust in the tropics, especially
   at lower altitudes, and common rust is more common above 1,000 m [10]. The app's rust guide already mentions both.

---

## 1. How these diseases work

### 1.1 The infection cycle

All three follow the same cycle. It repeats many times in one season, which is why plant pathologists call these
diseases *polycyclic*.

```
spores on residue or blown in
        │  wind / rain splash
        ▼
spore lands on a leaf ──► needs hours of free water on the leaf at the right temperature
        │
        ▼
spore germinates and enters the leaf
        │  hidden period: 3 days to 3 weeks, depending on the disease
        ▼
spot or pustule appears ──► produces thousands of new spores
        │  wind / rain splash, up the plant and to other plants
        └──────────────► back to "spore lands on a leaf"
```

Two numbers decide how fast an epidemic grows:

- **How long the leaf must stay wet.** Dew, fog, drizzle and overcast mornings give the fungus the hours it needs. Low,
  sheltered fields and fields next to trees stay wet longer [2, 12].
- **How long one cycle takes.** A 7-day cycle can repeat four times in a month. A 21-day cycle repeats once or twice.

### 1.2 Why the upper leaves matter

Yield loss comes from leaf area lost while the ear is filling. The top eight to nine leaves above the ear supply at least
75% of the sugars in the ear [13]. Purdue's guides for Northern Leaf Blight and Gray Leaf Spot put the risk window at **the
two weeks before and after tasseling**: if lesions reach the ear leaf or higher in that window, yield is lost. If they reach
the upper leaves only late in grain fill, the loss is small [2, 12].

Badly damaged leaves also make the plant draw sugars from its stalk to feed the ear. The weakened stalk is more likely to
rot and fall over (stalk rot and lodging). All three diseases can lead to this [2, 7, 13].

### 1.3 Why "cure" is the wrong word

There is no treatment that makes a lesion disappear. What exists:

- **Protecting healthy tissue.** Fungicides "are effective at protecting uninfected leaf tissue" [9].
- **Stopping very recent infections.** Some products are sold as curative, meaning they can kill the fungus soon after it
  enters the leaf [13]. They do not repair tissue that already has a lesion.
- **Preventing the next crop's infection.** Rotation, burying residue and resistant hybrids lower the amount of fungus at
  the start of the next season.

So "mitigation" in this document means slowing the spread and protecting the leaves that still matter. The app's guides
already say "Damaged leaves will NOT recover" (Northern Leaf Blight) and "Spotted leaves will not recover" (Gray Leaf Spot).

### 1.4 Corn growth stages used in this document

| Stage | Meaning |
|---|---|
| V14 | 14 leaves with visible collars, shortly before the tassel appears |
| VT | Tassel fully out |
| R1 | Silks visible (silking) |
| R3 | Milk stage: kernels filled with milky liquid |
| R5 | Dent stage |
| R6 | Black layer: the plant is mature |

---

## 2. Northern Leaf Blight

### 2.1 Cause and survival

Caused by the fungus *Exserohilum turcicum* (sexual stage *Setosphaeria turcica*; old name *Helminthosporium turcicum*)
[1, 4, 14]. It survives between crops in infected corn residue on the soil surface, as fungal threads and spores, some of
which become thick-walled resting spores [3]. At the end of the season it goes dormant in the residue [4].

### 2.2 How infection happens

- As the weather warms, the fungus makes spores on old residue. Wind and rain carry them to the lower leaves of the new
  crop [2, 3].
- Infection needs **6 to 18 hours of free water on the leaf at 18–27 °C** [2, 3]. Laboratory work found infection
  between 15 and 30 °C, best at 20 °C [18].
- The spore forms an attachment structure and pushes directly into the leaf [4].
- Bright sunlight and warm temperatures hold infection back [4]. Making new spores needs a long dew period, about 14 hours
  at 20–25 °C [4].

### 2.3 How it shows

| Stage | What you see |
|---|---|
| 1–2 weeks after infection | Small light-green to greyish spots appear [3] |
| Early lesions | Long, narrow, tan streaks running along the leaf [2, 4] |
| Mature lesions | Long, elliptical "cigar-shaped" lesions, grey-green at first, then pale grey or tan [1]. **2.5 to 18 cm long** depending on the hybrid [2]. The DA Caraga guide describes them as about 20 mm by 5 mm [14]. |
| Sporulating lesions (humid weather) | Olive-green to black spores, mostly on the underside, give the lesion a dark "dirty" look. Visible with a hand lens [1, 2]. |
| Severe | Lesions join into large dead areas. Leaves turn grey-green and brittle, as if killed by frost [2, 3]. |

On **resistant hybrids** lesions look different. Partial resistance gives fewer, smaller lesions with fewer spores.
Single-gene (*Ht*) resistance gives small yellow lesions or streaks that produce almost no spores [1, 2].

Lesions can also appear on leaf sheaths and husks, but the kernels are not infected [1].

**Look-alikes:** Stewart's wilt and Goss's wilt (especially the streaks on resistant hybrids), southern corn leaf blight
and Diplodia leaf streak [2, 4].

### 2.4 How it spreads over time

1. **Start of season:** spores from residue in the same field, or from nearby fields, infect the lowest leaves [1, 3].
2. **Each cycle:** new spores appear on lesions within 7–12 days on susceptible hybrids [3]. One full cycle takes about
   10–14 days on susceptible plants and about 20 days on resistant ones [4].
3. **Upward and outward:** rain splash moves spores up the plant and to neighbouring plants. Wind carries them to other
   fields [3].
4. **Critical point:** if lesions reach the ear leaf or above in the two weeks before or after tasseling, yield is lost
   [2]. Losses can reach 30% if lesions are present at or before tasseling [2], and 30–50% in wet weather when the disease
   is established before tasseling [3]. If serious damage is delayed until about 6 weeks after silking, losses are minimal
   [3]. Purdue notes there is no clear link between the percentage of leaf area lost and the yield lost [2].

### 2.5 How it ends

- **In the season:** hot, dry weather restricts its development and spread [2]. Strong light and warm temperatures hold
  infection back [4].
- **In the field:** the epidemic stops when the crop matures and dies. Late in the season badly affected fields look
  frost-killed [4].
- **It does not leave:** the fungus survives in the residue and infects the next corn crop planted there. Leaving a lot of
  infected residue exposed and planting corn again "will promote disease progress" [4].

### 2.6 Mitigation

| When | Action | Evidence |
|---|---|---|
| Before planting | **Resistant hybrid.** Purdue recommends at least moderate resistance: lesions still form, but the disease is slowed enough to protect yield [2]. Single-gene (*Ht*) resistance can fail against some races of the fungus. Many-gene resistance works against all races but is only partial [1, 3]. | Established |
| Before planting | **Rotate away from corn** for one year, followed by tillage. In no-till fields with a history of the disease, two years may be needed [2, 3]. The DA guide suggests a non-host crop such as soybean [14]. | Established |
| Before planting | **Bury or break down residue** by tillage where soil erosion is not a risk [1, 14]. | Established |
| During the season | **Scout around V14** (just before the tassel appears) [2]. | Established |
| During the season | **Fungicide at tasseling to early silking (VT–R1)** gives the most consistent return when disease is present and wet weather is forecast [2, 3]. Ohio State suggests starting when the first lesions appear on the leaf below the ear on 50% of plants [3]. Purdue says there is no research-based threshold [2]. | Established |
| During the season | **Keep plants unstressed** with proper fertiliser and pest control [14]. | DA advice |
| After harvest | Bury or decompose residue, then rotate (as above). | Established |

The DA Caraga guide recommends resistant varieties for all farms, and fungicide sprays for Northern Leaf Blight
specifically in **seed production fields** [14]. Product names, doses and Philippine registrations are in
[docs/TREATMENT_SOURCES.md](docs/TREATMENT_SOURCES.md).

---

## 3. Rust: common rust and southern rust

### 3.1 Two rusts that look alike

The model has one class, "Common Rust". In the Philippines both rusts may occur.

| | Common rust | Southern rust |
|---|---|---|
| Fungus | *Puccinia sorghi* | *Puccinia polysora* |
| Temperature | Cool: 16–25 °C [8] | Warm: 25–31 °C [8], favoured around 27 °C [9] |
| Leaf wetness needed | About 6 h of dew [7, 8] | 4–6 h [8, 9] |
| Pustule colour | Brick-red to cinnamon-brown; black later [6, 8] | Orange to light tan or cinnamon [7, 9] |
| Pustule shape and size | Oval or elongated, about 3 mm long [6] | Round to oval, about 1.5 mm across [9] |
| Leaf surface | **Both** upper and lower [5, 7] | **Mostly upper**. The underside shows yellow flecks with few pustules [7]. |
| Density | Scattered [7, 9] | Densely clustered [7, 9] |
| Where in the tropics | More common above 1,000 m [10] | More common in the tropics, especially at lower altitudes [10] |
| Danger to yield | Rarely economic in field corn [6, 7] | Can be severe: up to 45% loss [9]; 80–84% in a 1953 outbreak in the Philippines [16] |

Both rusts can infect the same plant [7]. Telling them apart by eye is unreliable; a lab confirms it by looking at the
spores under a microscope [9].

### 3.2 Cause and survival

- Rust fungi **need living plant tissue**. "Once the corn plant dies, the fungus loses its host" [7]. They do not survive
  in residue [9].
- The spores made on corn (urediniospores) can reproduce indefinitely as long as there is living corn to infect [7].
- Common rust can complete its full life cycle on wood sorrel (*Oxalis*) species [5, 8]. For southern rust, the other
  spore stages are not important and no alternate host is known [8, 10].
- In the US, neither rust survives the winter; spores blow in from the tropics each year [5, 7]. **In the tropics, where
  corn is grown all year, spores pass from older to younger plantings in repeated cycles** [10]. This is how rust survives
  between crops in places like Bukidnon: on standing corn, including volunteer plants, not on residue.

### 3.3 How infection happens

Wind carries the spores, sometimes over long distances [6]. A spore needs only a short wet period, about 6 hours of dew
for common rust and 4–6 hours for southern rust, at the right temperature [7, 8, 9]. Cool nights with dew favour common
rust [7]. Frequent rain favours southern rust [9].

### 3.4 How it shows

| Stage | What you see |
|---|---|
| A few days after infection | Small yellow (chlorotic) flecks [6]. Symptoms appear within 3–4 days of infection [8]. |
| Pustules | Powdery raised spots that break through the leaf surface. Spores rub off as a brown or orange stain on fingers [7, 8]. A yellow halo is common [5, 9]. |
| Older pustules | Common rust pustules turn dark or black as a different spore type forms [6, 8]. |
| Severe | The tissue around pustules yellows and dies; whole leaves can die [6]. Husks, sheaths and stalks can be infected [6, 9]. |
| After hot, dry weather | Common rust pustules stop producing spores and leave small dead patches that can be **mistaken for Gray Leaf Spot**. A hand lens shows the torn leaf surface around a rust lesion [7]. |

Pustules may first show in the upper canopy, or in bands across a leaf from infections that happened while the leaf was
still rolled in the whorl [7].

Wisconsin estimates say it takes about 162 common rust pustules on a leaf to cover 1% of it, so a leaf with a few dozen
pustules is lightly affected [7].

### 3.5 How it spreads over time

1. **Arrival:** spores blow in from older corn nearby or far away [5, 6, 10].
2. **Each cycle:** new spores within 7–14 days [5, 8], in as few as 7 days for common rust [7] and 9 days for southern
   rust [9]. Each pustule releases thousands of spores [7]; southern rust pustules keep doing so for up to 8 days [9].
3. **Fast build-up:** because the cycle is short and spores travel by wind, "disease intensity can reach epidemic levels
   very quickly" [7].
4. **Young plants and late plantings are most at risk.** Young leaves are more susceptible than mature ones. Corn planted
   late meets the spores while its leaves are still young [7, 9].
5. **Damage:** rust takes nutrients the plant would send to the ear and tears the leaf surface, so the plant loses water
   as if mildly drought-stressed [7, 9]. Seed corn, sweet corn and popcorn suffer most [7].

### 3.6 How it ends

- **Hot, dry weather** slows or stops rust [8]. Common rust pustules become inactive [7].
- **Leaves age.** All corn has age-related resistance, so mature leaves are infected less [7].
- **The corn dies.** When corn matures or is no longer green, the rust fungus can no longer survive on it [9].
- **In an area it continues** while there is green corn nearby. In the tropics this means rust can move from field to
  field all year [10]. Destroying volunteer corn before planting removes one bridge [10].

### 3.7 Mitigation

| When | Action | Evidence |
|---|---|---|
| Before planting | **Resistant hybrid.** The most cost-effective control [5, 8]. Some hybrids carry single *Rpp* genes against southern rust, and a new race overcame the *Rpp9* gene in the US in 2008 [7, 9]. | Established |
| Before planting | **Plant early**, so leaves are older and less susceptible when spores arrive [7]. | Established (US) |
| Before planting | **Destroy volunteer corn** before the new crop [10]. | Fact-sheet advice |
| Before planting | Rotation and tillage **do not help** much, because the spores blow in on the wind [5, 9]. | Established |
| During the season | **Fungicide** mainly in high-value or very susceptible corn: at the first pustules, for example a few pustules on 50% of plants, repeated every 7–14 days if the weather stays favourable [7]. NC State suggests spraying when 80% of leaves have a pustule (common rust) or 50% (southern rust) [8]. For southern rust, spraying between R1 and R3 is most useful; within two weeks of black layer it will not pay [9]. | Established |
| During the season | In field corn a fungicide for common rust is rarely needed [6, 7]. Fungicides are generally less effective against southern rust and need higher rates [8]. | Established |

The DA Caraga guide recommends resistant varieties, and fungicides for leaf rust in **seed production fields** [14]. The
app prefers azoxystrobin or combination products over propiconazole alone, which is rated only Fair against southern rust
(see [docs/TREATMENT_SOURCES.md](docs/TREATMENT_SOURCES.md)).

### 3.8 Philippine notes

- **The DA corn guide names the leaf rust as *Puccinia polysora*** (southern rust) and describes small, round, brown
  blisters on both leaf surfaces with early leaf drying [14]. It does not mention *P. sorghi*.
- A 2000 study on biological control of *P. polysora* used **81 corn rust samples from the Visayas and Mindanao** [15].
  Its summary names only *P. polysora* and does not say whether common rust was looked for.
- Reviews of southern rust cite **80–84% yield loss in the Philippines in 1953** on susceptible varieties (Reyes, 1953)
  [16]. We did not read the original.
- Corn is also grown at high elevation in Bukidnon [17], where common rust is favoured [10]. Both rusts could therefore
  be present. We found no survey that checks this.

This is stronger evidence than the farm-advice website cited in [docs/TREATMENT_SOURCES.md](docs/TREATMENT_SOURCES.md),
which calls southern rust "unconfirmed". It is still not a survey of Bukidnon.

---

## 4. Gray Leaf Spot

### 4.1 Cause and survival

Caused by *Cercospora zeae-maydis* [11, 12, 13, 14]. A second species, *C. zeina*, also causes it and is important in
parts of Africa (the app's guide names both). We found no source on which species occurs in the Philippines.

The fungus survives in corn residue on the soil surface as small dense bodies (stromata) [13]. It does not compete well in
the soil and rarely survives once the residue is buried [13]. On the surface it **survives more than one year**: damaging
disease has been seen in fields with two-year-old corn residue [12].

### 4.2 How infection happens

- In moist, humid weather the residue releases spores. Wind and rain splash carry them to the lower leaves of the new crop,
  and wind can carry them to neighbouring fields [12, 13].
- Infection needs **long warm, humid periods: about 24–29 °C and humidity over 90%** [12], with **at least 12 hours** of
  free moisture [11, 13]. Dew, rain or irrigation all count [13].
- Spores enter through the leaf's pores (stomata) within 4 to 7 days of landing [13].
- **It can pause.** Spores stop developing when the air dries, wait on the leaf, and continue when humidity rises again
  [12, 13].

### 4.3 How it shows

| Stage | What you see |
|---|---|
| About 9 days to 2 weeks after infection | Yellowing (chlorosis) appears about 9 days after infection [13]; symptoms may not show for up to two weeks [12]. |
| Early lesions | Small pinpoint spots with yellow halos. **Hard to identify correctly at this stage** [12]. The halo shows best with light behind the leaf [13]. |
| Mature lesions | Narrow, **rectangular**, tan to grey lesions with blunt ends, held between the leaf veins [12, 13]. About 5 mm wide and 4–7 cm long [12, 13]. |
| Sporulating | Grey spores on mature lesions give the disease its name [13]. |
| Severe | Lesions join and whole leaves die. Badly affected areas dry down early [13]. |

On **partly resistant hybrids** lesions may stay small with round or jagged edges, not the typical long rectangles [12].
Lesions on sheaths and husks are usually oval and not diagnostic [13].

**Look-alikes:** anthracnose leaf blight, eyespot, and common rust [12, 13]. Inactive common rust after hot, dry weather is
the easiest to confuse (section 3.4).

### 4.4 How it spreads over time

1. **Start of season:** spores from surface residue infect the lowest leaves [12].
2. **Each cycle:** one cycle takes **14–21 days on a susceptible hybrid and 21–28 days on a more tolerant one**; under
   ideal greenhouse conditions it can be 7–10 days [13]. Lesions produce new spores repeatedly [13].
3. **Up the plant:** spores move to upper leaves, so the disease looks as if it is climbing [12]. Symptoms often appear two
   to four weeks before pollination in favourable weather [13].
4. **Critical point:** yield is lost when the leaves at and above the ear are diseased in the two weeks before and after
   tasseling [12, 13]. Ohio State estimates:

   | Ear leaf area affected by dent stage (R5) | Approximate yield loss |
   |---|---|
   | 5% or less | 0–2% |
   | 6–25% | 2–10% |
   | 25–75% | 5–20% |
   | 75–100% (leaf dead) | 15–50% |

   Source: Lipps 1998, reproduced by Purdue [12].
5. **Late-planted corn** is infected at an earlier growth stage, which raises infection and loss [12].

### 4.5 How it ends

- **Dry weather** restricts development and spread [12]. It can slow or stop an epidemic [13]. But because the fungus
  can pause and resume, a dry spell may only delay it.
- **The crop matures** and dries down.
- **It does not leave:** the fungus stays in surface residue for more than a year [12]. If residue covers 30% or more of a
  field that had Gray Leaf Spot, damaging levels are likely in favourable weather; even 10% cover can cause significant
  loss [13].

### 4.6 Mitigation

| When | Action | Evidence |
|---|---|---|
| Before planting | **Resistant (tolerant) hybrid.** No hybrid is immune; resistance comes from several genes [12, 13]. Some resistant hybrids yield less when the disease is absent, so use them where the risk is high [12]. | Established |
| Before planting | **Rotate away from corn** for one year, then till. Two years in no-till fields with a history of the disease [12]. | Established |
| Before planting | **Bury the residue.** The fungus cannot survive in residue buried under soil [13]. | Established |
| During the season | **Scout around V14** [12]. | Established |
| During the season | **Fungicide threshold (Iowa State):** consider spraying a susceptible or moderately susceptible hybrid when 50% of plants have lesions on the third leaf below the ear or higher **before tasseling**. For a moderately resistant hybrid, add the condition that residue or weather favours the disease [12]. These thresholds date from the 1990s and are not hard rules [12, 13]. | Established |
| During the season | **Spray at VT–R1.** Strobilurin and strobilurin + triazole products work best when applied in response to disease at tasseling to early silking [12]. | Established |
| After harvest | Bury or decompose residue; avoid corn after corn. | Established |

UNL's summary: the best management "incorporates a combination of residue management, hybrid tolerance, and fungicides"
[13]. The DA Caraga guide recommends resistant varieties and spraying the recommended fungicide [14].

---

## 5. Side by side over time

### 5.1 Timing of one cycle

| | Infection to visible symptom | Infection to new spores, or one full cycle | Source |
|---|---|---|---|
| Northern Leaf Blight | 7–12 days (favourable weather) to 2 weeks | New spores in 7–12 days on susceptible hybrids; full cycle about 10–14 days, about 20 days on resistant | [2, 3, 4] |
| Common rust | 3–4 days | 7–14 days | [5, 7, 8] |
| Southern rust | Not given | As short as 9 days | [9] |
| Gray Leaf Spot | About 9 days to 2 weeks | 14–21 days susceptible, 21–28 days tolerant | [12, 13] |

These figures come from US and greenhouse studies. In Bukidnon they will vary with elevation, season and hybrid.

### 5.2 One season

| Crop stage | Northern Leaf Blight | Rust | Gray Leaf Spot |
|---|---|---|---|
| Seedling to mid-vegetative | First lesions on lower leaves if residue is present and nights are wet | Pustules on young leaves if spores arrive; young leaves are most susceptible | Usually not visible yet; first cycles on lower leaves |
| Late vegetative (V14) | Moving up; scout now | Can build quickly in cool (common) or warm (southern) wet weather | Moving up; scout now |
| Tasseling and silking (VT–R1) | **Critical window.** Spray decision | High-value corn: spray at first pustules | **Critical window.** Spray decision |
| Grain fill (R2–R5) | Damage to upper leaves cuts yield less as fill progresses | Southern rust spray still useful to R3 | Damage cuts yield less as fill progresses |
| Maturity (R6) | Stops; fungus goes into residue | Stops; fungus needs green corn elsewhere | Stops; fungus goes into residue |

---

## 6. What this means for CornGuard

### 6.1 The outbreak end rule and cycle length

[OUTBREAK_THRESHOLD_AND_DURATION.md](OUTBREAK_THRESHOLD_AND_DURATION.md) §5.3 waits 4 quiet weeks, based on two rust
cycles of up to 14 days. It says that if another disease's cycle is longer, the wait should be twice that cycle. Using the
longest cycle in section 5.1:

| Disease | Longest cycle found | Two cycles | Does 4 weeks cover it? |
|---|---|---|---|
| Common / southern rust | 14 days | 28 days | Yes |
| Northern Leaf Blight, susceptible hybrid | 14 days | 28 days | Yes |
| Northern Leaf Blight, resistant hybrid | About 20 days (from Wikipedia only) | About 40 days | No: about 6 weeks |
| Gray Leaf Spot, susceptible hybrid | 21 days | 42 days | No: 6 weeks |
| Gray Leaf Spot, tolerant hybrid | 28 days | 56 days | No: 8 weeks |

Gray Leaf Spot also pauses in dry weather and resumes later (section 4.2), so a quiet spell can be a pause, not an end.
This is a question for the expert (section 8), not a change made here.

### 6.2 Scans see infections from one to three weeks ago

Lesions appear 3 days to 2 weeks after infection, depending on the disease. A rise in scans today reflects weather and
infections from one to three weeks earlier, and spores from those lesions are already spreading. This supports treating
an alert as a reason to scout nearby fields now, not to wait for more scans.

### 6.3 What the model may get wrong

These points come from the sources, not from testing the model:

- **Early symptoms differ from mature ones.** Small flecks (rust), pinpoint spots with halos (Gray Leaf Spot) and narrow
  streaks (blight) look unlike the textbook lesions. Purdue says early Gray Leaf Spot is hard to identify even for people
  [12].
- **Resistant hybrids produce atypical lesions:** small yellow streaks for blight, small round or jagged spots for Gray
  Leaf Spot [1, 2, 12].
- **Inactive common rust looks like Gray Leaf Spot** [7].
- **Diseases outside the four classes** can only be answered with one of the four, possibly with high confidence. The DA guide lists southern leaf blight, brown
  spot and others with similar leaf spots [14]. White leaf spot has been reported as an emerging disease in high-elevation
  Bukidnon since 2015 [17].
- **Southern rust** looks different from common rust (smaller, orange, mostly on the upper surface, densely clustered). If
  the training images were mostly common rust, southern rust photos may score lower. Worth checking with the ML owner.

### 6.4 Treatment guides

The guides already match these sources on the main points: no cure for existing lesions, spraying around tasseling,
residue and rotation for blight and Gray Leaf Spot, and a rust guide that covers both rusts. Two possible additions for
the expert to consider:

- The DA guide reserves fungicides for blight and rust mainly for **seed production fields** [14]. The app's guides
  suggest spraying on any farm when lesions spread toward the ear leaf around tasseling.
- Rotation and tillage do not help against rust [5, 9]; destroying volunteer corn might [10].

### 6.5 Bisaya terms from the DA guide

The DA Caraga guide [14] is written in Cebuano/Bisaya and uses English disease names. Terms that may help the open Bisaya
translation work:

| Bisaya | Meaning in the guide |
|---|---|
| *Hinungdan nga organismo* | Causal organism |
| *Mga timailhan* | Signs, symptoms |
| *Paagi sa pagsumpo* | Way of controlling |
| *Samad-samad* | Lesions |
| *Lig-on nga klase sa mais* | Resistant variety |
| *Pagpuli-puli ug tanum* | Crop rotation |

---

## 7. Limitations

- **Most sources are from the US.** Extension guides from Purdue, Ohio State, Nebraska and NC State give the cycle times,
  temperatures and thresholds. Bukidnon's elevation, hybrids and two-season cropping may change them.
- **Few Philippine sources.** The DA Caraga guide is general and gives no rates or timing. No DA, BPI or UPLB disease
  survey for Bukidnon was found.
- **Some figures have a single source.** The 20-day blight cycle on resistant hybrids is from Wikipedia only. The 1953
  Philippine rust loss was not read in the original.
- **Several sources could not be read:** the CIMMYT field guide (access denied), an APS feature on Gray Leaf Spot (403),
  and two journal reviews of southern rust (captcha and sign-in pages).
- **Not checked by an expert.** This needs review by a plant pathologist or DA-BPI crop protection officer, like the
  other proposals.

## 8. Questions for the expert

1. In Bukidnon, is the corn leaf rust mostly common rust, southern rust, or both, and does it depend on elevation?
2. How long does one infection cycle of Gray Leaf Spot and Northern Leaf Blight take in Bukidnon conditions? Should the
   outbreak end rule wait longer for Gray Leaf Spot (section 6.1)?
3. Is *Cercospora zeina* present in the Philippines, and does it behave differently from *C. zeae-maydis*?
4. Should the app suggest fungicide for blight and rust only above a threshold, as the US guides do, or only in seed
   production fields, as the DA guide does?
5. Is volunteer corn, or a neighbour's later planting, an important source of rust in Bukidnon?
6. Which other diseases with similar leaf spots (white leaf spot, southern leaf blight, brown spot) are common enough
   that the app should warn farmers it cannot recognise them?

## References

**Read** means the page or PDF text was read for this document. Extension guides are written for US conditions.

1. Crop Protection Network (2018). *Northern Corn Leaf Blight.* Disease encyclopedia.
   https://cropprotectionnetwork.org/encyclopedia/northern-corn-leaf-blight-of-corn. **Read.**
2. Wise, K. (2011). *Northern Corn Leaf Blight.* Purdue Extension, Diseases of Corn, BP-84-W.
   https://www.extension.purdue.edu/extmedia/bp/bp-84-w.pdf. **Read.**
3. Ohio State University Extension. *Northern Corn Leaf Blight.* Ohioline fact sheet PLPATH-CER-10.
   https://ohioline.osu.edu/factsheet/plpath-cer-10. **Read.**
4. Wikipedia. *Northern corn leaf blight.* https://en.wikipedia.org/wiki/Northern_corn_leaf_blight. **Read.** Lower
   authority; used only where the extension sources are silent.
5. University of Nebraska–Lincoln, CropWatch. *Common rust.* https://cropwatch.unl.edu/plant-disease/corn/common-rust/.
   **Read.**
6. Crop Protection Network (2018). *Common Rust of Corn.* Disease encyclopedia.
   https://cropprotectionnetwork.org/encyclopedia/common-rust-of-corn. **Read.**
7. Wise, K. (2010). *Common and Southern Rusts.* Purdue Extension, Diseases of Corn, BP-82-W.
   https://www.extension.purdue.edu/extmedia/BP/BP-82-W.pdf. **Read.**
8. NC State Extension (2018, reviewed 2023). *Corn Rusts: Common and Southern Rust.*
   https://content.ces.ncsu.edu/corn-rusts-common-and-southern-rust. **Read.**
9. Bradley, C. et al. (2019). *An Overview of Southern Rust.* Crop Protection Network, CPN-2009.
   https://cropprotectionnetwork.org/publications/an-overview-of-southern-rust. **Read.**
10. Jackson, G. (2023). *Maize common rust* (fact sheet 225). Pacific Pests, Pathogens and Weeds.
    https://apps.lucidcentral.org/pppw_v12/text/web_full/entities/maize_common_rust_225.htm. **Read.** Written for the
    Pacific islands; the closest tropical source found.
11. Crop Protection Network (2018). *Gray Leaf Spot of Corn.* Disease encyclopedia.
    https://cropprotectionnetwork.org/encyclopedia/gray-leaf-spot-of-corn. **Read.**
12. Wise, K. (2010). *Gray Leaf Spot.* Purdue Extension, Diseases of Corn, BP-56-W.
    https://www.extension.purdue.edu/extmedia/BP/BP-56-W.pdf. **Read.** Its yield-loss table is from Lipps, P. (1998),
    Ohio State C.O.R.N. newsletter 98-23.
13. Rees, J. M. and Jackson, T. A. (2008). *Gray Leaf Spot of Corn.* University of Nebraska–Lincoln, NebGuide G1902.
    https://extensionpubs.unl.edu/publication/g1902/html/view. **Read.** Some fungicide details are dated.
14. Department of Agriculture, Caraga Region, Corn Program (2021). *Mga Kasagarang Sakit sa Mais* (Technoguide No. 27).
    Technical reference: F. L. E. Parina. Sources listed: DA-BPI, FAO, UPLB.
    https://caraga.da.gov.ph/wp-content/uploads/Publication/CornProgram/cy2022/Mga-Kasagarang-Sakit-sa-Mais.pdf. **Read.**
    In Cebuano/Bisaya.
15. Paningbatan, R. A. and Bastasa, G. N. (2000). *Biological control of* Puccinia polysora *Underw. (corn rust) with*
    Sphaerellopsis *sp.* Philippine Journal of Crop Science 25 (suppl. 1). AGRIS record
    https://agris.fao.org/search/en/records/64723774e17b74d2224edc12. **Abstract read.**
16. Reyes (1953), as cited in reviews of southern corn rust, for example *Advances in Research on Southern Corn Rust, a
    Devasting Fungal Disease* (International Journal of Molecular Sciences, 2024, 25(24):13644,
    https://www.mdpi.com/1422-0067/25/24/13644). **Not read.** The figure was seen in search summaries only.
17. *White leaf spot: an emerging disease complexity in corn.* AGRIS record
    https://agris.fao.org/search/en/records/66d56f89028a9120ab954004. **Seen in search results only.** States that the
    disease affects corn grown at high elevation in Bukidnon and Misamis Oriental, first reported in Bukidnon in 2015.
18. *Phytopathology* 73:722 (1983), abstract on infection by *E. turcicum* at different temperatures and dew periods.
    https://apsnet.org/publications/phytopathology/backissues/Documents/1983Abstracts/Phyto73_722.htm. **Seen in search
    results only.**
