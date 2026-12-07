**Where CornGuard comes from: the study, the proposal defense and its required changes**

Sources: the capstone manuscript (`docs/CORNGUARD_Real-Time_Corn_Disease_Detection (1).pdf`) and
the minutes of the proposal defense (`docs/CORNGUARD-Proposal-MINUTES (1).docx`). The panel's
comments are first in the priority order in [CLAUDE.md](CLAUDE.md).

# **The study as proposed**

**Title:** CORNGUARD: A Mobile Application for Real-Time Corn Disease Detection Using Convolutional
Neural Networks.

**Target users:** smallholder corn farmers in Bukidnon, many with limited digital literacy and
unreliable internet in the field.

**Proposed system:** an Android app that classifies a photographed corn leaf as Common Rust, Gray
Leaf Spot, Northern Leaf Blight or Healthy with a MobileNetV2 model running offline (TensorFlow
Lite), shows treatment and prevention guidance, keeps a scan history, and adds online community
discussion, a GIS disease map with heatmaps, and location-based notifications. Users: Farmer and
System Administrator (an Agricultural Technician role appears in one section only; see D-02).

**Proposed screens:** Home, Camera Capture, Diagnosis Result, Treatment Recommendation, GIS Disease
Map / Heat Map, Community / Notification Forum, Scan History.

# **Proposal defense: 2025-12-04**

**Examination committee:** Archie O. Pachica, Ph.D. (Adviser/Chair); Engr. Jay Noel N. Rojo, MSIT;
Ms. Charlane Vallar, MIT; Dr. Al-Vince Calo. Recorded by Washington M. Aguilar III (Documenter).

**Decision of the panel:** the proposal was **APPROVED**, taking into account all the suggestions
and recommendations below.

## Engr. Jay Noel N. Rojo, MSIT

1\. **Acceptance testing:** define the process; use qualified validators who can judge the
disease results, not only respondents with limited knowledge of corn diseases.

2\. **Disease verification:** define how a detected disease is verified and how a diagnosis is
judged correct; involve agricultural experts, technicians or experienced farmers.

3\. **Dataset:** identify every dataset source, explain how downloaded data was validated, include
preprocessing and augmentation.

4\. **Field validation:** test in real corn farms and compare app results with actual observations.

5\. **Database:** add farm information; link diagnosis records to farms and farm owners; store farm
locations. Allow many diagnosis records per farm.

6\. **Monitoring:** track disease occurrences across farm areas; report prevalent diseases in a farm
or locality.

7\. **Geolocation:** use latitude/longitude properly, link records to farm locations, support
disease mapping.

8\. **CNN discussion:** explain the architecture, each major layer, and training outputs.

9\. **Technology stack:** identify and justify every technology; keep it consistent with the requirements.

10\. **Internet dependency:** evaluate relying only on Firebase; consider local storage such as
SQLite so the app works with little or no connectivity.

11\. **Practical use:** address farmers' real needs, farm-level monitoring and intervention planning,
actionable information beyond detection.

## Ms. Charlane Vallar, MIT

1\. **Align title, objectives and scope;** decide whether the focus is detection or community-based
monitoring; emphasise outbreak prevention and information sharing.

2\. **Community feature:** go beyond a forum; inform farmers of disease in nearby areas; support
early outbreak awareness.

3\. **GIS:** present the GIS method clearly; explain how location data supports outbreak tracking.

4\. **Disease + location:** store diagnoses with coordinates and link them to farm locations;
let users see where outbreaks occur.

5\. **Mapping:** heat maps or location-based indicators; distribution across farms; spread over time.

6\. **Database relationships:** link diagnosis records, users, locations and farms properly; add
associative entities where needed.

7\. **Diagnosis records:** keep history per farm; track occurrences over time; feed monitoring and
outbreak analysis.

8\. **DFD:** processes must represent data, not actions; correct data stores and connections; add
Level 2 DFDs (disease detection, disease management, community management); keep the Context
Diagram, Level 1 and Level 2 consistent.

9\. **Literature:** replace outdated references; prefer sources from the last five years.

10\. **Corn diseases:** move descriptions and sample images to the Introduction/Background, out of
the objectives.

11\. **Solve the actual problem:** emphasise outbreak monitoring and prevention, not detection alone.

## Dr. Al-Vince Calo

1\. **Align with the approved concept:** community-based disease monitoring and alerting.

2\. **Focus on outbreak monitoring,** not classification alone; notify neighbouring farms of
possible spread; show the value of community reporting and surveillance.

3\. **Reporting and alerts:** a structured reporting feature, not only a forum; define how alerts
are generated and sent.

4\. **Safeguards against false reports and panic:** validate reports before public display;
consider confidence thresholds before alerts; confirm outbreaks through repeated detections,
reports or samples.

5\. **Outbreak declaration parameters:** define the metrics and conditions; consult experts on
thresholds; put the validation process in the methodology.

6\. **Expert validation:** seek agricultural experts and agencies such as the Department of
Agriculture for disease-related information and monitoring parameters.

7\. **Disease relevance:** confirm the four diseases are prevalent locally (climate, temperature,
region) with local references.

8\. **Methodology:** workflows for how reports are collected, verified and communicated; alert
generation; a clear reporting-to-notification flow.

9\. **Architecture:** present it clearly; show how components support community monitoring.

10\. **Technology stack:** frontend, backend, database, deployment, each justified.

11\. **Documentation:** describe every framework and tool; be ready to show mastery at the final defense.

12\. **Monitoring platform:** explore web-based monitoring for administrators and stakeholders,
with centralised tracking and analysis.

# **How the system answered the panel (as of 2026-12-07)**

| Panel requirement | Where it is in CornGuard |
|---|---|
| Works without internet; local storage | Offline scan, Room history and guides, offline share queue |
| Farms, owners, locations; records per farm | `farms` table (D-03), scans filed at a farm, GPS-walked boundaries |
| Disease + coordinates, mapping, heat maps | Shared reports at exact location, Outbreak Map (Heat \| Farms), D-13 demo layer |
| Notify nearby farms | Alerts to the barangay and its bordering barangays |
| Safeguards against false reports | Auto-verify only at 80%+ with a photo; admin review of scans; admin confirmation before any alert; baselines and minimum farm/farmer counts |
| Outbreak declaration parameters with experts | Development values in `lib/outbreakRules.ts`; **expert approval still open (D-07)**; proposals in `OUTBREAK_THRESHOLD_AND_DURATION.md` and `OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md` |
| Qualified validators, field validation | **Open (D-12)**: [TODO: validators, field test plan and results] |
| Dataset sources and validation | `CornGuard/ml/`, `docs/ML_V5_FIELD_RETRAINING.md`; [TODO: final dataset manifest and split (D-05)] |
| Web-based monitoring | Admin website (`CornGuard/admin-web/`); D-09 not yet recorded |
| Technology stack justified | Convex replaced Firebase (D-01); [TODO: justification text in the manuscript] |
| DFD / ERD revisions | [TODO: status]; guidance in `CornGuard/claude/16_UI_UX_AND_DIAGRAM_REVISION_GUIDE.md` |

# **Interviews and consultations**

[TODO: summaries of interviews with farmers, the Department of Agriculture, the Municipal
Agriculture Office or other experts, with dates.]
