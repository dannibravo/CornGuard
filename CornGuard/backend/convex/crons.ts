import { cronJobs } from "convex/server";
import { internal } from "./_generated/api";

const crons = cronJobs();

// 18:00 UTC = 2am Philippine time. Reports older than the 7-day window drop out of the
// heatmap's severity tiers even if nothing new is reported.
crons.daily("decay barangay disease stats", { hourUTC: 18, minuteUTC: 0 }, internal.barangayStats.recomputeAll);

// 18:30 UTC = 2:30am Philippine time. Verified Farmer applications: ID and document photos are deleted
// some days after the admin's decision (lib/farmerVerification FARMER_VERIFICATION_RULES.fileRetentionDays).
crons.cron("delete decided verification photos", "30 18 * * *", internal.verification.purgeDecidedFiles, {});

export default crons;
