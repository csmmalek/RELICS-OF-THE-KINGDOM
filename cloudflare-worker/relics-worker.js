// ===== RELICS Worker: runtime (Firestore REST client + Firebase ID-token verification) =====
// No Firebase Admin SDK and no billing plan required: talks to Firestore through its REST API
// using a service-account key stored as the Worker secret SA_JSON.

const enc = new TextEncoder();
const dec = new TextDecoder();
const b64u = (buf) =>
  btoa(String.fromCharCode(...new Uint8Array(buf))).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
const b64uToBytes = (s) => {
  s = s.replace(/-/g, "+").replace(/_/g, "/");
  while (s.length % 4) s += "=";
  const bin = atob(s);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
};

const CFG = { projectId: "", databaseId: "", sa: null };
const FieldValue = {
  serverTimestamp: () => ({ __sentinel: "serverTimestamp" }),
  increment: (n) => ({ __sentinel: "increment", n }),
};
const FieldPath = { documentId: () => ({ __docId: true }) };

function encodeValue(v) {
  if (v === null) return { nullValue: null };
  if (typeof v === "boolean") return { booleanValue: v };
  if (typeof v === "number") {
    if (!Number.isFinite(v)) throw new Error("UNENCODABLE_NUMBER");
    return Number.isInteger(v) ? { integerValue: String(v) } : { doubleValue: v };
  }
  if (typeof v === "string") return { stringValue: v };
  if (v instanceof Date) return { timestampValue: v.toISOString() };
  if (Array.isArray(v)) return { arrayValue: { values: v.filter((x) => x !== undefined).map(encodeValue) } };
  if (typeof v === "object") {
    if (v.__sentinel) throw new Error("NESTED_SENTINEL_UNSUPPORTED");
    return { mapValue: { fields: encodeFields(v) } };
  }
  throw new Error("UNENCODABLE_VALUE");
}
function encodeFields(o) {
  const f = {};
  for (const [k, v] of Object.entries(o)) if (v !== undefined) f[k] = encodeValue(v);
  return f;
}
function decodeValue(v) {
  if ("nullValue" in v) return null;
  if ("booleanValue" in v) return v.booleanValue;
  if ("integerValue" in v) return Number(v.integerValue);
  if ("doubleValue" in v) return Number(v.doubleValue);
  if ("stringValue" in v) return v.stringValue;
  if ("timestampValue" in v) return v.timestampValue;
  if ("referenceValue" in v) return v.referenceValue;
  if ("arrayValue" in v) return (v.arrayValue.values || []).map(decodeValue);
  if ("mapValue" in v) return decodeFields(v.mapValue.fields || {});
  return null;
}
function decodeFields(f) {
  const o = {};
  for (const [k, v] of Object.entries(f || {})) o[k] = decodeValue(v);
  return o;
}

const seg = (s) => (/^[A-Za-z_][A-Za-z0-9_]*$/.test(s) ? s : "`" + s.replace(/\\/g, "\\\\").replace(/`/g, "\\`") + "`");
const fp = (parts) => parts.map(seg).join(".");

function buildWrite(ref, data, mode) {
  const fields = {};
  const mask = [];
  const transforms = [];
  for (const [key, value] of Object.entries(data)) {
    const parts = mode === "update" ? key.split(".") : [key];
    if (value && value.__sentinel) {
      if (value.__sentinel === "serverTimestamp") {
        transforms.push({ fieldPath: fp(parts), setToServerValue: "REQUEST_TIME" });
      } else {
        const n = value.n;
        transforms.push({
          fieldPath: fp(parts),
          increment: Number.isInteger(n) ? { integerValue: String(n) } : { doubleValue: n },
        });
      }
      continue;
    }
    if (value === undefined) continue;
    let cur = fields;
    for (let i = 0; i < parts.length - 1; i++) {
      const k = parts[i];
      if (!cur[k]) cur[k] = { mapValue: { fields: {} } };
      cur = cur[k].mapValue.fields;
    }
    cur[parts[parts.length - 1]] = encodeValue(value);
    mask.push(fp(parts));
  }
  const w = { update: { name: ref.name, fields } };
  if (mode === "merge" || mode === "update") w.updateMask = { fieldPaths: mask };
  if (transforms.length) w.updateTransforms = transforms;
  if (mode === "update") w.currentDocument = { exists: true };
  if (mode === "create") w.currentDocument = { exists: false };
  return w;
}

function autoId() {
  const chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
  const bytes = crypto.getRandomValues(new Uint8Array(20));
  let s = "";
  for (const b of bytes) s += chars[b % chars.length];
  return s;
}

function makeSnap(ref, found) {
  const data = found ? decodeFields(found.fields || {}) : undefined;
  return { id: ref.id, ref, exists: !!found, data: () => data };
}

class DocRef {
  constructor(db, path) {
    this.db = db;
    this.path = path;
    this.id = path.split("/").pop();
    this.name = `${db.root}/${path}`;
  }
  collection(name) { return new CollectionRef(this.db, `${this.path}/${name}`); }
  async get() { return (await this.db.batchGet([this]))[0]; }
  async set(data, opts) { await this.db.commitWrites([buildWrite(this, data, opts && opts.merge ? "merge" : "set")]); }
  async update(data) { await this.db.commitWrites([buildWrite(this, data, "update")]); }
  async create(data) { await this.db.commitWrites([buildWrite(this, data, "create")]); }
}

class Query {
  constructor(db, path, orders, n, after) { this.db = db; this.path = path; this.orders = orders; this.n = n; this.after = after; }
  limit(n) { return new Query(this.db, this.path, this.orders, n, this.after); }
  startAfter(id) { return new Query(this.db, this.path, this.orders, this.n, id); }
  async get() {
    const parts = this.path.split("/");
    const collectionId = parts.pop();
    const sq = {
      from: [{ collectionId }],
      orderBy: this.orders.map((o) => ({
        field: { fieldPath: o.field && o.field.__docId ? "__name__" : o.field },
        direction: o.dir === "desc" ? "DESCENDING" : "ASCENDING",
      })),
    };
    if (this.n) sq.limit = this.n;
    if (this.after) sq.startAt = { values: [{ referenceValue: `${this.db.root}/${this.path}/${this.after}` }], before: false };
    const res = await this.db.call("runQuery", { structuredQuery: sq }, parts.join("/"));
    const docs = res.filter((r) => r.document).map((r) => {
      const data = decodeFields(r.document.fields || {});
      return { id: r.document.name.split("/").pop(), data: () => data };
    });
    return { docs, empty: docs.length === 0, size: docs.length };
  }
}

class CollectionRef {
  constructor(db, path) { this.db = db; this.path = path; }
  doc(id) { return new DocRef(this.db, `${this.path}/${id || autoId()}`); }
  async add(data) { const r = this.doc(); await r.create(data); return r; }
  orderBy(field, dir) { return new Query(this.db, this.path, [{ field, dir: dir || "asc" }], 0, null); }
}

class Transaction {
  constructor(db, id) { this.db = db; this.id = id; this.writes = []; }
  async get(ref) { return (await this.db.batchGet([ref], this.id))[0]; }
  set(ref, data, opts) { this.writes.push(buildWrite(ref, data, opts && opts.merge ? "merge" : "set")); return this; }
  update(ref, data) { this.writes.push(buildWrite(ref, data, "update")); return this; }
}

class WriteBatch {
  constructor(db) { this.db = db; this.writes = []; }
  set(ref, data, opts) { this.writes.push(buildWrite(ref, data, opts && opts.merge ? "merge" : "set")); return this; }
  update(ref, data) { this.writes.push(buildWrite(ref, data, "update")); return this; }
  async commit() { if (this.writes.length) await this.db.commitWrites(this.writes); }
}

function pemToDer(pem) {
  const b64 = pem.replace(/-----[^-]+-----/g, "").replace(/\s+/g, "");
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

class Firestore {
  constructor() { this.tok = null; this.tokExp = 0; }
  get root() { return `projects/${CFG.projectId}/databases/${CFG.databaseId}/documents`; }
  async token() {
    const now = Math.floor(Date.now() / 1000);
    if (this.tok && this.tokExp - 60 > now) return this.tok;
    const sa = CFG.sa;
    const header = b64u(enc.encode(JSON.stringify({ alg: "RS256", typ: "JWT" })));
    const claim = b64u(enc.encode(JSON.stringify({
      iss: sa.client_email,
      scope: "https://www.googleapis.com/auth/datastore",
      aud: "https://oauth2.googleapis.com/token",
      iat: now,
      exp: now + 3600,
    })));
    const key = await crypto.subtle.importKey("pkcs8", pemToDer(sa.private_key), { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["sign"]);
    const sig = await crypto.subtle.sign("RSASSA-PKCS1-v1_5", key, enc.encode(`${header}.${claim}`));
    const res = await fetch("https://oauth2.googleapis.com/token", {
      method: "POST",
      headers: { "content-type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({ grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer", assertion: `${header}.${claim}.${b64u(sig)}` }),
    });
    if (!res.ok) throw new Error("SA_TOKEN_FAILED");
    const j = await res.json();
    this.tok = j.access_token;
    this.tokExp = now + (j.expires_in || 3600);
    return this.tok;
  }
  async call(method, body, parentPath) {
    const url = `https://firestore.googleapis.com/v1/${this.root}${parentPath ? "/" + parentPath : ""}:${method}`;
    const res = await fetch(url, {
      method: "POST",
      headers: { authorization: `Bearer ${await this.token()}`, "content-type": "application/json" },
      body: JSON.stringify(body),
    });
    const text = await res.text();
    let json = null;
    try { json = JSON.parse(text); } catch { /* non-JSON error body */ }
    if (!res.ok) {
      const e = new Error("FIRESTORE_" + ((json && json.error && json.error.status) || res.status));
      e.status = res.status;
      e.detail = text.slice(0, 500);
      throw e;
    }
    return json;
  }
  collection(path) { return new CollectionRef(this, path); }
  batch() { return new WriteBatch(this); }
  async commitWrites(writes, transaction) {
    const body = { writes };
    if (transaction) body.transaction = transaction;
    return this.call("commit", body);
  }
  async batchGet(refs, transaction) {
    const body = { documents: refs.map((r) => r.name) };
    if (transaction) body.transaction = transaction;
    const res = await this.call("batchGet", body);
    const found = new Map();
    for (const item of res) if (item.found) found.set(item.found.name, item.found);
    return refs.map((r) => makeSnap(r, found.get(r.name)));
  }
  async runTransaction(fn) {
    for (let attempt = 0; attempt < 5; attempt++) {
      const { transaction } = await this.call("beginTransaction", { options: { readWrite: {} } });
      const tx = new Transaction(this, transaction);
      try {
        const result = await fn(tx);
        await this.commitWrites(tx.writes, transaction);
        return result;
      } catch (e) {
        if (e.status === 409 && attempt < 4) continue; // aborted by contention: retry
        try { await this.call("rollback", { transaction }); } catch { /* already ended */ }
        throw e;
      }
    }
  }
}

let db = null;

function configure(env) {
  if (!CFG.sa) {
    if (!env.SA_JSON) throw new Error("SERVER_NOT_CONFIGURED");
    CFG.sa = JSON.parse(env.SA_JSON);
  }
  CFG.projectId = env.FIREBASE_PROJECT_ID || CFG.sa.project_id;
  CFG.databaseId = env.FIRESTORE_DATABASE_ID || FIRESTORE_DATABASE_ID;
  if (!db) db = new Firestore();
}

let jwkCache = { keys: null, exp: 0 };
async function getJwks() {
  if (jwkCache.keys && jwkCache.exp > Date.now()) return jwkCache.keys;
  const res = await fetch("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com");
  if (!res.ok) throw new Error("JWKS_FETCH_FAILED");
  const j = await res.json();
  jwkCache = { keys: j.keys, exp: Date.now() + 3_600_000 };
  return j.keys;
}

async function verifyIdToken(token) {
  const bad = () => new Error("UNAUTHENTICATED");
  const parts = token.split(".");
  if (parts.length !== 3) throw bad();
  let header, claims;
  try {
    header = JSON.parse(dec.decode(b64uToBytes(parts[0])));
    claims = JSON.parse(dec.decode(b64uToBytes(parts[1])));
  } catch { throw bad(); }
  if (header.alg !== "RS256") throw bad();
  const jwk = (await getJwks()).find((k) => k.kid === header.kid);
  if (!jwk) throw bad();
  const key = await crypto.subtle.importKey("jwk", jwk, { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" }, false, ["verify"]);
  const ok = await crypto.subtle.verify("RSASSA-PKCS1-v1_5", key, b64uToBytes(parts[2]), enc.encode(`${parts[0]}.${parts[1]}`));
  const now = Math.floor(Date.now() / 1000);
  if (!ok || claims.aud !== CFG.projectId || claims.iss !== `https://securetoken.google.com/${CFG.projectId}` ||
      !claims.sub || !(claims.exp > now) || claims.iat > now + 300) throw bad();
  return { ...claims, uid: claims.sub };
}
// ===== Domain: economy, identity, passes, album (ported from economyAndIdentity.ts) =====
const FIRESTORE_DATABASE_ID = "ai-studio-android-relicsof-fd909a88-e621-416f-ab6b-ac65fb623a43";
const MAX_SAFE_BALANCE = 100_000_000;
const ECONOMY_SCHEMA_VERSION = 2;
const SEASON_01_ID = "season_01_save_the_king";
const PASS_TOTAL_TIERS = 50;
const PASS_XP_PER_TIER = 1000;
const PASS_XP_WIN = 300;
const PASS_XP_LOSS = 100;
const DEFEAT_MIN_INTERVAL_MS = 20_000;
const DEFEAT_MAX_PER_HOUR = 60;
const PASS_PREMIUM_PRICE_RS = 500;
const DAILY_TRADE_CAP = 5;

function isSevenDigitNumericCode(code) {
  return typeof code === "string" && /^[1-9][0-9]{6}$/.test(code.trim());
}

async function generateSevenDigitPlayerCode(seed, attempt = 0) {
  const digest = new Uint8Array(await crypto.subtle.digest("SHA-256", new TextEncoder().encode(`${seed.trim()}:${attempt}`)));
  const num = ((digest[0] << 24) | (digest[1] << 16) | (digest[2] << 8) | digest[3]) >>> 0;
  return String(1_000_000 + (num % 9_000_000));
}

function clampNonNegativeInt(val, max = MAX_SAFE_BALANCE) {
  if (typeof val !== "number" || !Number.isFinite(val)) return 0;
  return Math.max(0, Math.min(max, Math.floor(val)));
}

function assertPositiveInt(val, label, max = MAX_SAFE_BALANCE) {
  if (typeof val !== "number" || !Number.isInteger(val) || val <= 0 || val > max) {
    throw new Error(`INVALID_POSITIVE_INT:${label}`);
  }
  return val;
}

function computeCoinsToRaMigration(input) {
  const safeCoins = clampNonNegativeInt(input.coins ?? 0, MAX_SAFE_BALANCE);
  const safeRa = clampNonNegativeInt(input.raBalance ?? 0, MAX_SAFE_BALANCE);
  const safeRs = clampNonNegativeInt(input.rsBalance ?? 0, MAX_SAFE_BALANCE);
  const currentSchema = clampNonNegativeInt(input.economySchemaVersion ?? 1, 100);
  const idempotencyKey = `mig_v2_${input.uid}`;
  if (currentSchema >= ECONOMY_SCHEMA_VERSION) {
    return {
      migratedNow: false, raBalance: safeRa, rsBalance: safeRs, coinsMirror: safeRa,
      economySchemaVersion: currentSchema,
      legacyCoinsMigrated: clampNonNegativeInt(input.legacyCoinsMigrated ?? safeCoins, MAX_SAFE_BALANCE),
      idempotencyKey, ledgerDeltaRa: 0,
    };
  }
  const targetRa = Math.min(MAX_SAFE_BALANCE, Math.max(safeRa, safeCoins));
  return {
    migratedNow: true, raBalance: targetRa, rsBalance: safeRs, coinsMirror: targetRa,
    economySchemaVersion: ECONOMY_SCHEMA_VERSION, legacyCoinsMigrated: safeCoins,
    idempotencyKey, ledgerDeltaRa: Math.max(0, targetRa - safeRa),
  };
}

function buildSeason01PassTiers() {
  const powerUps = ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"];
  const tiers = [];
  for (let tier = 1; tier <= PASS_TOTAL_TIERS; tier++) {
    const pu = powerUps[(tier - 1) % powerUps.length];
    const freePack = tier % 10 === 0 ? "SILVER" : tier % 5 === 0 ? "BRONZE" : null;
    const premiumPack = tier === 50 ? "LEGENDS" : tier % 10 === 0 ? "ROYAL" : tier % 5 === 0 ? "SILVER" : tier % 2 === 0 ? "BRONZE" : null;
    const premiumFrameId = tier === 25 ? "WINGED_SAPPHIRE" : tier === 50 ? "GOLDEN_AMETHYST" : null;
    tiers.push({
      tier, freeRa: 60 + tier * 8, freePowerUp: tier % 3 === 0 ? pu : "NONE", freePack,
      premiumRa: 120 + tier * 14, premiumRs: tier % 5 === 0 ? 25 : 10, premiumPowerUp: pu, premiumPack, premiumFrameId,
    });
  }
  return tiers;
}

const ALBUM_SET_IDS = ["set_01", "set_02", "set_03", "set_04", "set_05", "set_06", "set_07", "set_08", "set_09", "set_10", "set_11", "set_12"];

const SHARDS_BY_RARITY = {
  COMMON: { duplicateGain: 5, craftCost: 20 },
  RARE: { duplicateGain: 12, craftCost: 45 },
  EPIC: { duplicateGain: 25, craftCost: 90 },
  LEGENDARY: { duplicateGain: 50, craftCost: 180 },
  ROYAL: { duplicateGain: 90, craftCost: 350 },
};

function buildAlbum72CardsMeta() {
  const pattern = ["COMMON", "COMMON", "RARE", "EPIC", "LEGENDARY", "ROYAL"];
  const cards = [];
  ALBUM_SET_IDS.forEach((setId, setIdx) => {
    for (let slot = 1; slot <= 6; slot++) {
      const rarity = setIdx >= 10 && slot === 5 ? "LEGENDARY" : pattern[slot - 1];
      cards.push({ cardId: `${setId}_c0${slot}`, setId, rarity });
    }
  });
  return cards;
}

const PACK_SPECS = {
  BRONZE: { cardCount: 3, guaranteedMinRarity: "COMMON", weights: { COMMON: 64, RARE: 24, EPIC: 9, LEGENDARY: 2, ROYAL: 1 }, priceRa: 250, priceRs: 0 },
  SILVER: { cardCount: 5, guaranteedMinRarity: "RARE", weights: { COMMON: 45, RARE: 30, EPIC: 16, LEGENDARY: 6, ROYAL: 3 }, priceRa: 600, priceRs: 0 },
  ROYAL: { cardCount: 7, guaranteedMinRarity: "EPIC", weights: { COMMON: 25, RARE: 30, EPIC: 25, LEGENDARY: 14, ROYAL: 6 }, priceRa: 0, priceRs: 65 },
  LEGENDS: { cardCount: 5, guaranteedMinRarity: "LEGENDARY", weights: { COMMON: 10, RARE: 22, EPIC: 30, LEGENDARY: 26, ROYAL: 12 }, priceRa: 0, priceRs: 110 },
};

const RARITY_ORDER = ["COMMON", "RARE", "EPIC", "LEGENDARY", "ROYAL"];
const rarityRank = (r) => RARITY_ORDER.indexOf(r);
const secureRng = () => crypto.getRandomValues(new Uint32Array(1))[0] / 4294967296;

function drawWeightedRarity(weights, minRarity = "COMMON", rng = secureRng) {
  const minRank = rarityRank(minRarity);
  const eligible = RARITY_ORDER.filter((r) => rarityRank(r) >= minRank);
  const total = eligible.reduce((acc, r) => acc + (weights[r] ?? 0), 0);
  if (total <= 0) return minRarity;
  let roll = rng() * total;
  for (const r of eligible) {
    roll -= weights[r] ?? 0;
    if (roll <= 0) return r;
  }
  return eligible[eligible.length - 1];
}

function simulateOpenAlbumPack(packType, currentOwnedCounts, allCards = buildAlbum72CardsMeta(), rng = secureRng) {
  const spec = PACK_SPECS[packType];
  const updated = { ...currentOwnedCounts };
  const pulledCards = [];
  let totalShardsAwarded = 0;
  for (let i = 0; i < spec.cardCount; i++) {
    const minRarity = i === spec.cardCount - 1 ? spec.guaranteedMinRarity : "COMMON";
    const rarity = drawWeightedRarity(spec.weights, minRarity, rng);
    const pool = allCards.filter((c) => c.rarity === rarity);
    const pick = pool[Math.floor(rng() * pool.length) % pool.length];
    const prev = clampNonNegativeInt(updated[pick.cardId] ?? 0, 999);
    const isNew = prev === 0;
    updated[pick.cardId] = prev + 1;
    const shardsAwarded = isNew ? 0 : SHARDS_BY_RARITY[pick.rarity].duplicateGain;
    totalShardsAwarded += shardsAwarded;
    pulledCards.push({ cardId: pick.cardId, rarity: pick.rarity, isNew, shardsAwarded });
  }
  return { pulledCards, totalShardsAwarded, updatedOwnedCounts: updated };
}

function validateTradeEligibility(p) {
  if (!p.sameClan) return { ok: false, reason: "NOT_IN_SAME_CLAN" };
  if (p.offeredCardRarity === "ROYAL") return { ok: false, reason: "ROYAL_CARD_NON_TRADEABLE" };
  if (p.proposerOwnedCount < 2) return { ok: false, reason: "NO_DUPLICATE_AVAILABLE" };
  if (p.proposerDailyTrades >= DAILY_TRADE_CAP) return { ok: false, reason: "DAILY_TRADE_CAP_REACHED" };
  return { ok: true };
}

function validateLevelBatch(levels) {
  const errors = [];
  if (!Array.isArray(levels) || levels.length === 0) return { valid: false, errors: ["BATCH_EMPTY"] };
  const seen = new Set();
  for (const lv of levels) {
    if (!Number.isInteger(lv.number) || lv.number < 1 || lv.number > 2000) errors.push(`INVALID_LEVEL_NUMBER:${lv.number}`);
    if (seen.has(lv.number)) errors.push(`DUPLICATE_LEVEL_NUMBER:${lv.number}`);
    seen.add(lv.number);
    if (!Number.isInteger(lv.rows) || lv.rows < 6 || lv.rows > 9 || !Number.isInteger(lv.cols) || lv.cols < 6 || lv.cols > 9) errors.push(`INVALID_GRID:${lv.number}`);
    if (!Number.isInteger(lv.moves) || lv.moves < 5 || lv.moves > 80) errors.push(`INVALID_MOVES:${lv.number}`);
    if (!Array.isArray(lv.goals) || lv.goals.length === 0 || lv.goals.some((g) => !Number.isInteger(g.targetCount) || g.targetCount <= 0)) errors.push(`INVALID_GOALS:${lv.number}`);
    if (lv.starThresholds) {
      const t = lv.starThresholds;
      if (t.length !== 3 || !(t[0] > 0 && t[0] < t[1] && t[1] < t[2])) errors.push(`INVALID_THRESHOLDS:${lv.number}`);
    }
  }
  return { valid: errors.length === 0, errors };
}
// ===== Game server logic (ported from functions/src/index.ts) =====
const DEVELOPER_EMAILS = new Set(["zmalqpgg77@gmail.com", "zmalqpgg7777@gmail.com"]);

function isVerifiedAdmin(token) {
  if (token.admin === true) return true;
  if (token.staffRole === "OWNER" || token.staffRole === "ADMIN") return true;
  const email = (token.email || "").toLowerCase();
  return token.email_verified === true && DEVELOPER_EMAILS.has(email);
}

const RELIC_SPECS = {
  relic_crown_regent: { id: "relic_crown_regent", unlockAtLevel: 1, restoreCostBase: 120 },
  relic_frost_chalice: { id: "relic_frost_chalice", unlockAtLevel: 4, restoreCostBase: 160 },
  relic_golden_compass: { id: "relic_golden_compass", unlockAtLevel: 8, restoreCostBase: 170 },
  relic_storm_blade: { id: "relic_storm_blade", unlockAtLevel: 12, restoreCostBase: 210 },
  relic_emerald_scepter: { id: "relic_emerald_scepter", unlockAtLevel: 16, restoreCostBase: 230 },
  relic_iron_bastion: { id: "relic_iron_bastion", unlockAtLevel: 20, restoreCostBase: 260 },
  relic_astral_orb: { id: "relic_astral_orb", unlockAtLevel: 24, restoreCostBase: 290 },
  relic_sun_diadem: { id: "relic_sun_diadem", unlockAtLevel: 28, restoreCostBase: 340 },
  relic_ruby_gauntlet: { id: "relic_ruby_gauntlet", unlockAtLevel: 45, restoreCostBase: 420 },
  relic_sapphire_aegis: { id: "relic_sapphire_aegis", unlockAtLevel: 80, restoreCostBase: 520 },
  relic_galaxy_crown: { id: "relic_galaxy_crown", unlockAtLevel: 125, restoreCostBase: 640 },
  relic_emperor_seal: { id: "relic_emperor_seal", unlockAtLevel: 175, restoreCostBase: 820 },
};

const MILESTONE_SPECS = {
  5: { ra: 250, powerUps: { ROYAL_HAMMER: 1 } },
  10: { ra: 400, powerUps: { SIEGE_BOMB: 1, ROYAL_HAMMER: 1 } },
  15: { ra: 500, powerUps: { LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 } },
  20: { ra: 650, powerUps: { KINGS_SEAL: 1, ROYAL_HAMMER: 1 } },
  30: { ra: 900, powerUps: { KINGS_SEAL: 1, LIGHTNING_SWORD: 1, SIEGE_BOMB: 1 } },
  40: { ra: 1100, powerUps: { SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 } },
  50: { ra: 1500, powerUps: { ROYAL_HAMMER: 2, SIEGE_BOMB: 2, KINGS_SEAL: 1 } },
  60: { ra: 1400, powerUps: { LIGHTNING_SWORD: 2, ROYAL_HAMMER: 2 } },
  75: { ra: 1850, powerUps: { KINGS_SEAL: 2, SIEGE_BOMB: 2, LIGHTNING_SWORD: 1 } },
  90: { ra: 1700, powerUps: { ROYAL_HAMMER: 2, LIGHTNING_SWORD: 2 } },
  100: { ra: 2500, powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 2, LIGHTNING_SWORD: 2, KINGS_SEAL: 2 } },
  120: { ra: 2100, powerUps: { SIEGE_BOMB: 3, KINGS_SEAL: 1 } },
  140: { ra: 2300, powerUps: { LIGHTNING_SWORD: 3, KINGS_SEAL: 2 } },
  160: { ra: 2600, powerUps: { ROYAL_HAMMER: 3, SIEGE_BOMB: 3, LIGHTNING_SWORD: 2 } },
  180: { ra: 2900, powerUps: { KINGS_SEAL: 3, LIGHTNING_SWORD: 3 } },
  200: { ra: 3500, powerUps: { ROYAL_HAMMER: 4, SIEGE_BOMB: 4, LIGHTNING_SWORD: 4, KINGS_SEAL: 3 } },
};

const FRAME_REQUIRED_SHARDS = {
  GOLD_CROWN: 10, ARCANE_VIOLET: 12, ICE_CRYSTAL: 12, NATURE_BLOSSOM: 10, FLAME_DRAGON: 15,
  LUNAR_CRESCENT: 12, WINGED_SAPPHIRE: 14, CYBER_PRISM: 12, COSMIC_VORTEX: 16, GOLDEN_AMETHYST: 18,
};

const sh = (claimId, frameId, shards, kind, target) => ({ claimId, frameId, shards, kind, target });
const SHARD_SOURCES = [
  sh("shard_gold_lvl_5", "GOLD_CROWN", 3, "LEVEL_MILESTONE", 5),
  sh("shard_gold_stars_15", "GOLD_CROWN", 3, "STARS_MILESTONE", 15),
  sh("shard_gold_stars_45", "GOLD_CROWN", 4, "STARS_MILESTONE", 45),
  sh("shard_nature_quests_2", "NATURE_BLOSSOM", 3, "QUESTS_CLAIMED", 2),
  sh("shard_nature_quests_5", "NATURE_BLOSSOM", 3, "QUESTS_CLAIMED", 5),
  sh("shard_nature_lvl_20", "NATURE_BLOSSOM", 4, "LEVEL_MILESTONE", 20),
  sh("shard_ice_weekly_{WEEK}_top20", "ICE_CRYSTAL", 6, "WEEKLY_RANK_TIER", 20),
  sh("shard_ice_stars_30", "ICE_CRYSTAL", 3, "STARS_MILESTONE", 30),
  sh("shard_ice_lvl_35", "ICE_CRYSTAL", 3, "LEVEL_MILESTONE", 35),
  sh("shard_arcane_event_1", "ARCANE_VIOLET", 4, "SEASON_EVENTS_CLAIMED", 1),
  sh("shard_arcane_nightmare_2", "ARCANE_VIOLET", 4, "NIGHTMARE_CLEAR", 2),
  sh("shard_arcane_stars_75", "ARCANE_VIOLET", 4, "STARS_MILESTONE", 75),
  sh("shard_flame_nightmare_4", "FLAME_DRAGON", 5, "NIGHTMARE_CLEAR", 4),
  sh("shard_flame_monthly_{MONTH}_top10", "FLAME_DRAGON", 5, "MONTHLY_RANK_TIER", 10),
  sh("shard_flame_lvl_60", "FLAME_DRAGON", 5, "LEVEL_MILESTONE", 60),
  sh("shard_lunar_lvl_12", "LUNAR_CRESCENT", 4, "LEVEL_MILESTONE", 12),
  sh("shard_lunar_quests_4", "LUNAR_CRESCENT", 4, "QUESTS_CLAIMED", 4),
  sh("shard_lunar_stars_60", "LUNAR_CRESCENT", 4, "STARS_MILESTONE", 60),
  sh("shard_winged_rescue_1", "WINGED_SAPPHIRE", 4, "NIGHTMARE_CLEAR", 1),
  sh("shard_winged_lvl_25", "WINGED_SAPPHIRE", 5, "LEVEL_MILESTONE", 25),
  sh("shard_winged_stars_90", "WINGED_SAPPHIRE", 5, "STARS_MILESTONE", 90),
  sh("shard_cyber_quests_6", "CYBER_PRISM", 4, "QUESTS_CLAIMED", 6),
  sh("shard_cyber_events_2", "CYBER_PRISM", 4, "SEASON_EVENTS_CLAIMED", 2),
  sh("shard_cyber_lvl_45", "CYBER_PRISM", 4, "LEVEL_MILESTONE", 45),
  sh("shard_cosmic_weekly_{WEEK}_top10", "COSMIC_VORTEX", 6, "WEEKLY_RANK_TIER", 10),
  sh("shard_cosmic_stars_120", "COSMIC_VORTEX", 5, "STARS_MILESTONE", 120),
  sh("shard_cosmic_lvl_80", "COSMIC_VORTEX", 5, "LEVEL_MILESTONE", 80),
  sh("shard_amethyst_rescue_6", "GOLDEN_AMETHYST", 6, "NIGHTMARE_CLEAR", 6),
  sh("shard_amethyst_monthly_{MONTH}_top5", "GOLDEN_AMETHYST", 6, "MONTHLY_RANK_TIER", 5),
  sh("shard_amethyst_lvl_100", "GOLDEN_AMETHYST", 6, "LEVEL_MILESTONE", 100),
];

function isoWeekKey(d) {
  const t = new Date(Date.UTC(d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate()));
  const day = t.getUTCDay() || 7;
  t.setUTCDate(t.getUTCDate() + 4 - day);
  const yearStart = Date.UTC(t.getUTCFullYear(), 0, 1);
  const week = Math.ceil(((t.getTime() - yearStart) / 86_400_000 + 1) / 7);
  return `${t.getUTCFullYear()}-W${String(week).padStart(2, "0")}`;
}
const monthKeyOf = (d) => `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, "0")}`;

async function serverLeaderboardRank(uid) {
  const snap = await db.collection("players").orderBy("totalStars", "desc").limit(200).get();
  const list = snap.docs
    .filter((d) => d.data().publicVisible === true)
    .map((d) => ({
      id: d.id,
      stars: clampNonNegativeInt(d.data().totalStars ?? 0),
      best: clampNonNegativeInt(d.data().bestScore ?? 0, Number.MAX_SAFE_INTEGER),
      lvl: clampNonNegativeInt(d.data().highestUnlockedLevel ?? 1, 2000),
    }))
    .sort((a, b) => b.stars - a.stars || b.best - a.best || b.lvl - a.lvl)
    .slice(0, 100);
  const idx = list.findIndex((x) => x.id === uid);
  return idx >= 0 ? idx + 1 : null;
}

const q = (id, metric, target, rewardRa, powerUp) => [id, { id, metric, target, rewardRa, powerUp }];
const QUEST_SPECS = Object.fromEntries([
  q("q_match_80", "PIECES", 80, 90, "ROYAL_HAMMER"),
  q("q_special_10", "SPECIALS", 10, 120, "LIGHTNING_SWORD"),
  q("q_obs_20", "OBSTACLES", 20, 140, "SIEGE_BOMB"),
  q("q_win_3", "WINS", 3, 150, "KINGS_SEAL"),
  q("q_match_250", "PIECES", 250, 220, "SIEGE_BOMB"),
  q("q_obs_60", "OBSTACLES", 60, 280, "KINGS_SEAL"),
  q("q_win_15", "WINS", 15, 420, "LIGHTNING_SWORD"),
  q("q_special_40", "SPECIALS", 40, 500, "KINGS_SEAL"),
  q("q_match_800", "PIECES", 800, 650, "SIEGE_BOMB"),
]);

const a = (id, metric, target, rewardRa, rewardRs) => [id, { id, metric, target, rewardRa, rewardRs }];
const ACHIEVEMENT_SPECS = Object.fromEntries([
  a("ach_stars_15", "STARS", 15, 150, 5), a("ach_stars_45", "STARS", 45, 350, 10),
  a("ach_stars_150", "STARS", 150, 700, 15), a("ach_stars_300", "STARS", 300, 1200, 25),
  a("ach_stars_500", "STARS", 500, 2200, 40), a("ach_lvl_10", "LEVEL", 11, 200, 5),
  a("ach_lvl_20", "LEVEL", 21, 320, 10), a("ach_lvl_30", "LEVEL", 30, 500, 15),
  a("ach_lvl_50", "LEVEL", 51, 750, 20), a("ach_lvl_100", "LEVEL", 101, 1400, 35),
  a("ach_lvl_150", "LEVEL", 151, 1900, 50), a("ach_lvl_200", "LEVEL", 200, 2500, 80),
  a("ach_nightmare_4", "RESCUES", 4, 340, 10), a("ach_nightmare_12", "RESCUES", 8, 950, 20),
]);

const DAILY_REWARDS = [
  { day: 1, ra: 80, powerUp: null }, { day: 2, ra: 120, powerUp: "ROYAL_HAMMER" },
  { day: 3, ra: 170, powerUp: null }, { day: 4, ra: 220, powerUp: "SIEGE_BOMB" },
  { day: 5, ra: 280, powerUp: "LIGHTNING_SWORD" }, { day: 6, ra: 380, powerUp: null },
  { day: 7, ra: 600, powerUp: "KINGS_SEAL" },
];

const BUILT_IN_STORE_OFFERS = {
  shop_hammer: { offerId: "shop_hammer", currency: "RA", price: 120, powerUp: "ROYAL_HAMMER", quantity: 1 },
  shop_bomb: { offerId: "shop_bomb", currency: "RA", price: 160, powerUp: "SIEGE_BOMB", quantity: 1 },
  shop_lightning: { offerId: "shop_lightning", currency: "RA", price: 180, powerUp: "LIGHTNING_SWORD", quantity: 1 },
  shop_seal: { offerId: "shop_seal", currency: "RA", price: 240, powerUp: "KINGS_SEAL", quantity: 1 },
  shop_bundle: { offerId: "shop_bundle", currency: "RA", price: 540, isBundle: true, quantity: 1 },
  shop_mega_bundle: { offerId: "shop_mega_bundle", currency: "RA", price: 1450, isBundle: true, quantity: 3 },
  rs_bundle_royal_chest: { offerId: "rs_bundle_royal_chest", currency: "RS", price: 90, isBundle: true, quantity: 3 },
  rs_pass_premium: { offerId: "rs_pass_premium", currency: "RS", price: PASS_PREMIUM_PRICE_RS, grantsPassPremium: true },
  rs_ra_pouch: { offerId: "rs_ra_pouch", currency: "RS", price: 45, grantsRa: 900 },
  pack_bronze_ra: { offerId: "pack_bronze_ra", currency: "RA", price: PACK_SPECS.BRONZE.priceRa, packType: "BRONZE" },
  pack_silver_ra: { offerId: "pack_silver_ra", currency: "RA", price: PACK_SPECS.SILVER.priceRa, packType: "SILVER" },
  pack_royal_rs: { offerId: "pack_royal_rs", currency: "RS", price: PACK_SPECS.ROYAL.priceRs, packType: "ROYAL" },
  pack_legends_rs: { offerId: "pack_legends_rs", currency: "RS", price: PACK_SPECS.LEGENDS.priceRs, packType: "LEGENDS" },
};

const ALL_72_CARDS = buildAlbum72CardsMeta();
const CARDS_BY_ID = Object.fromEntries(ALL_72_CARDS.map((c) => [c.cardId, c]));
const PASS_50_TIERS = buildSeason01PassTiers();

const todayEpochDay = () => Math.floor(Date.now() / 86_400_000);
const defaultPowerUps = (starter = true) =>
  starter ? { ROYAL_HAMMER: 2, SIEGE_BOMB: 1, LIGHTNING_SWORD: 1, KINGS_SEAL: 1 }
          : { ROYAL_HAMMER: 0, SIEGE_BOMB: 0, LIGHTNING_SWORD: 0, KINGS_SEAL: 0 };

function asStringMap(raw) {
  if (!raw || typeof raw !== "object" || Array.isArray(raw)) return {};
  const out = {};
  for (const [k, v] of Object.entries(raw)) out[k] = clampNonNegativeInt(v);
  return out;
}
const asStringArray = (raw) => (Array.isArray(raw) ? raw.filter((v) => typeof v === "string") : []);
const asIntArray = (raw) => (Array.isArray(raw) ? raw.filter((v) => typeof v === "number" && Number.isInteger(v)) : []);

async function allocateUniquePlayerCode(tx, uid, preferred) {
  if (isSevenDigitNumericCode(preferred)) {
    const snap = await tx.get(db.collection("playerCodes").doc(preferred));
    if (!snap.exists || (snap.data() || {}).uid === uid) return preferred;
  }
  for (let attempt = 0; attempt < 24; attempt++) {
    const candidate = await generateSevenDigitPlayerCode(uid, attempt);
    const snap = await tx.get(db.collection("playerCodes").doc(candidate));
    if (!snap.exists || (snap.data() || {}).uid === uid) return candidate;
  }
  throw new Error("PLAYER_CODE_ALLOCATION_EXHAUSTED");
}

function writeLedgerTx(tx, uid, txId, entry) {
  const ref = db.collection("users").doc(uid).collection("transactions").doc(txId);
  tx.set(ref, {
    txId, uid, type: entry.type, currency: entry.currency, amount: entry.amount,
    balanceAfterRa: entry.balanceAfterRa, balanceAfterRs: entry.balanceAfterRs,
    reason: entry.reason, metadata: entry.metadata ?? {}, createdAt: FieldValue.serverTimestamp(),
  });
}

function computeUnlockedAvatarsServer(d) {
  const unlocked = ["avatar_prince"];
  if (d.nightmaresCleared >= 1) unlocked.push("avatar_queen");
  if (d.highestUnlockedLevel >= 5) unlocked.push("avatar_knight");
  if (d.highestUnlockedLevel >= 12) unlocked.push("avatar_sorceress");
  if (d.highestUnlockedLevel >= 18) unlocked.push("avatar_wizard");
  if (d.nightmaresCleared >= 3) unlocked.push("avatar_dragon");
  if (d.totalStars >= 25) unlocked.push("avatar_guardian");
  if (d.totalStars >= 45) unlocked.push("avatar_adventurer");
  if (d.nightmaresCleared >= 5) unlocked.push("avatar_wolf");
  if (d.highestUnlockedLevel >= 30) unlocked.push("avatar_shadow");
  return unlocked;
}

function makeTxId(prefix, uid, key) {
  const raw = key ? `${prefix}_${uid}_${key}` : `${prefix}_${uid}_${Date.now()}_${Math.floor(Math.random() * 10000)}`;
  return raw.replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 120);
}

async function handleBootstrapPlayerProfile(uid, token, payload) {
  const requestedName =
    typeof payload.displayName === "string" && payload.displayName.trim().length >= 2
      ? payload.displayName.trim().slice(0, 40)
      : (token.name || "الأمير الملكي").slice(0, 40);

  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const playerRef = db.collection("players").doc(uid);
    const userSnap = await tx.get(userRef);

    if (!userSnap.exists) {
      const code = await allocateUniquePlayerCode(tx, uid);
      const codeRef = db.collection("playerCodes").doc(code);
      const starterRa = 250;
      tx.set(userRef, {
        userId: uid, playerCode: code, legacyPlayerCode: "", displayName: requestedName, nameLocked: true,
        nameChangeCards: 0, bannedUntilEpochMs: 0, banReason: "", readPublicMailIds: [], claimedPublicMailIds: [],
        redeemedGiftCodes: [], equippedAvatarId: "avatar_prince", equippedFrameId: "", xp: 0, unlockedFrames: [],
        frameShards: {}, claimedFrameRewardIds: [], publicVisible: true, blockedUids: [], highestUnlockedLevel: 1,
        coins: starterRa, raBalance: starterRa, rsBalance: 0, earnedCoins: starterRa, purchasedCoins: 0,
        economySchemaVersion: ECONOMY_SCHEMA_VERSION, legacyCoinsMigrated: 0, totalStars: 0, bestScore: 0,
        nightmaresCleared: 0, totalPiecesMatched: 0, totalSpecialsForged: 0, totalObstaclesBroken: 0, totalLevelsWon: 0,
        dailyStreakDay: 1, lastDailyClaimEpochDay: 0, accountStatus: "ACTIVE", powerUps: defaultPowerUps(true),
        levelStars: {}, levelBestScores: {}, relicLevels: {}, equippedRelicIds: [], unlockedAvatars: ["avatar_prince"],
        claimedQuestIds: [], claimedAchievementIds: [], claimedEventIds: [], skippedLevels: [], clearedNightmares: [],
        claimedMilestoneLevels: [], relicShards: 0,
        passState: { seasonId: SEASON_01_ID, xp: 0, premiumOwned: false, claimedFreeTiers: [], claimedPremiumTiers: [] },
        albumState: { seasonId: SEASON_01_ID, ownedCounts: {}, claimedSetIds: [], grandRewardClaimed: false, dailyTradesCount: 0, dailyTradesEpochDay: 0 },
        clanId: "", clanName: "", createdAt: FieldValue.serverTimestamp(), updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(playerRef, {
        userId: uid, playerCode: code, displayName: requestedName, equippedAvatarId: "avatar_prince", equippedFrameId: "",
        xp: 0, totalStars: 0, bestScore: 0, highestUnlockedLevel: 1, nightmaresCleared: 0, accountStatus: "ACTIVE",
        publicVisible: true, clanId: "", clanName: "", createdAt: FieldValue.serverTimestamp(), updatedAt: FieldValue.serverTimestamp(),
      });
      tx.set(codeRef, { uid, playerCode: code, displayName: requestedName, createdAt: FieldValue.serverTimestamp() });
      writeLedgerTx(tx, uid, `bootstrap_${uid}`, {
        type: "STARTER_GRANT", currency: "RA", amount: starterRa, balanceAfterRa: starterRa, balanceAfterRs: 0,
        reason: "Initial royal account creation starter RA",
      });
      return { playerCode: code, raBalance: starterRa, rsBalance: 0, migratedNow: false };
    }

    const data = userSnap.data() || {};
    const existingCode = typeof data.playerCode === "string" ? data.playerCode : "";
    let finalCode = existingCode;
    let legacyCode = typeof data.legacyPlayerCode === "string" ? data.legacyPlayerCode : "";
    let codeMigrated = false;
    if (!isSevenDigitNumericCode(existingCode)) {
      legacyCode = existingCode;
      finalCode = await allocateUniquePlayerCode(tx, uid);
      codeMigrated = true;
    }

    const migration = computeCoinsToRaMigration({
      uid, coins: clampNonNegativeInt(data.coins ?? 0), raBalance: clampNonNegativeInt(data.raBalance ?? 0),
      rsBalance: clampNonNegativeInt(data.rsBalance ?? 0),
      economySchemaVersion: clampNonNegativeInt(data.economySchemaVersion ?? 1, 100),
      legacyCoinsMigrated: clampNonNegativeInt(data.legacyCoinsMigrated ?? 0),
    });
    const idempRef = db.collection("idempotencyKeys").doc(migration.idempotencyKey);
    const idempSnap = await tx.get(idempRef);
    const updates = { updatedAt: FieldValue.serverTimestamp() };

    if (codeMigrated) {
      updates.playerCode = finalCode;
      updates.legacyPlayerCode = legacyCode;
      tx.set(db.collection("playerCodes").doc(finalCode), {
        uid, playerCode: finalCode, legacyPlayerCode: legacyCode, displayName: data.displayName || requestedName,
        migratedAt: FieldValue.serverTimestamp(),
      });
    } else {
      const codeDocRef = db.collection("playerCodes").doc(finalCode);
      const codeDocSnap = await tx.get(codeDocRef);
      if (!codeDocSnap.exists) {
        tx.set(codeDocRef, { uid, playerCode: finalCode, displayName: data.displayName || requestedName, createdAt: FieldValue.serverTimestamp() });
      }
    }

    if (migration.migratedNow && !idempSnap.exists) {
      updates.raBalance = migration.raBalance;
      updates.rsBalance = migration.rsBalance;
      updates.coins = migration.coinsMirror;
      updates.economySchemaVersion = migration.economySchemaVersion;
      updates.legacyCoinsMigrated = migration.legacyCoinsMigrated;
      tx.set(idempRef, { uid, action: "ECONOMY_MIGRATION_V2", createdAt: FieldValue.serverTimestamp() });
      writeLedgerTx(tx, uid, migration.idempotencyKey, {
        type: "COINS_TO_RA_MIGRATION", currency: "RA", amount: migration.ledgerDeltaRa,
        balanceAfterRa: migration.raBalance, balanceAfterRs: migration.rsBalance,
        reason: "100% legacy Coins migration to RA balance", metadata: { legacyCoins: migration.legacyCoinsMigrated },
      });
    }
    if (!data.passState) updates.passState = { seasonId: SEASON_01_ID, xp: 0, premiumOwned: false, claimedFreeTiers: [], claimedPremiumTiers: [] };
    if (!data.albumState) updates.albumState = { seasonId: SEASON_01_ID, ownedCounts: {}, claimedSetIds: [], grandRewardClaimed: false, dailyTradesCount: 0, dailyTradesEpochDay: 0 };

    tx.update(userRef, updates);
    tx.set(playerRef, {
      userId: uid, playerCode: finalCode, displayName: data.displayName || requestedName,
      equippedAvatarId: data.equippedAvatarId || "avatar_prince", equippedFrameId: data.equippedFrameId || "",
      xp: clampNonNegativeInt(data.xp ?? 0), totalStars: clampNonNegativeInt(data.totalStars ?? 0, 6000),
      bestScore: clampNonNegativeInt(data.bestScore ?? 0),
      highestUnlockedLevel: Math.max(1, clampNonNegativeInt(data.highestUnlockedLevel ?? 1, 2000)),
      nightmaresCleared: clampNonNegativeInt(data.nightmaresCleared ?? 0, 100),
      accountStatus: data.accountStatus || "ACTIVE", publicVisible: data.publicVisible !== false,
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });

    return {
      playerCode: finalCode, legacyPlayerCode: legacyCode, raBalance: migration.raBalance,
      rsBalance: migration.rsBalance, migratedNow: migration.migratedNow && !idempSnap.exists,
    };
  });
}

const NAME_CHANGE_COST_RA_DEFAULT = 3000;

async function handleUpdateDisplayName(uid, token, payload) {
  const newName = typeof payload.displayName === "string"
    ? payload.displayName.replace(/[\u0000-\u001f\u007f]/g, "").replace(/\s+/g, " ").trim().slice(0, 40) : "";
  if (newName.length < 2) throw new Error("INVALID_DISPLAY_NAME");
  const payWith = payload.payWith === "RA" ? "RA" : "CARD";
  const admin = isVerifiedAdmin(token);

  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const [snap, cfgSnap] = await Promise.all([tx.get(userRef), tx.get(db.collection("config").doc("gameSettings"))]);
    if (!snap.exists) throw new Error("USER_NOT_FOUND");
    const data = snap.data();
    if (data.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");
    const curName = typeof data.displayName === "string" ? data.displayName : "";
    const nameLocked = data.nameLocked === true;
    let cards = clampNonNegativeInt(data.nameChangeCards ?? 0, 999);
    const costRaRaw = cfgSnap.exists ? (cfgSnap.data() || {}).nameChangeCostRa : undefined;
    const costRa = typeof costRaRaw === "number" && costRaRaw >= 1 && costRaRaw <= 1_000_000 ? Math.trunc(costRaRaw) : NAME_CHANGE_COST_RA_DEFAULT;
    const ra0 = clampNonNegativeInt(data.raBalance ?? data.coins ?? 0);
    const rs0 = clampNonNegativeInt(data.rsBalance ?? 0);
    let ra1 = ra0;
    if (newName === curName) return { displayName: newName, nameChangeCards: cards, nameLocked, raBalance: ra0, costRa, changed: false };

    let ledgerType = "FREE";
    if (nameLocked && !admin) {
      if (payWith === "RA") {
        if (ra0 < costRa) throw new Error("INSUFFICIENT_RA");
        ra1 = ra0 - costRa;
        ledgerType = "RA";
      } else {
        if (cards <= 0) throw new Error("NAME_LOCKED_NO_CARD");
        cards -= 1;
        ledgerType = "CARD";
      }
    } else if (nameLocked) {
      ledgerType = "ADMIN";
    }

    const upd = { displayName: newName, nameLocked: true, nameChangeCards: cards, updatedAt: FieldValue.serverTimestamp() };
    if (ra1 !== ra0) { upd.raBalance = ra1; upd.coins = ra1; }
    tx.update(userRef, upd);
    tx.set(db.collection("players").doc(uid), { displayName: newName, updatedAt: FieldValue.serverTimestamp() }, { merge: true });
    if (isSevenDigitNumericCode(data.playerCode)) {
      tx.set(db.collection("playerCodes").doc(data.playerCode), { displayName: newName, updatedAt: FieldValue.serverTimestamp() }, { merge: true });
    }
    if (ledgerType === "CARD" || ledgerType === "RA") {
      writeLedgerTx(tx, uid, makeTxId("rename", uid), {
        type: "NAME_CHANGE", currency: ledgerType === "RA" ? "RA" : "ITEM", amount: ledgerType === "RA" ? -costRa : -1,
        balanceAfterRa: ra1, balanceAfterRs: rs0, reason: `Renamed profile to ${newName} (${ledgerType})`,
      });
    }
    return { displayName: newName, nameChangeCards: cards, nameLocked: true, raBalance: ra1, costRa, changed: true };
  });
}

const VICTORY_MAX_PIECES = 600;
const VICTORY_MAX_SPECIALS = 80;
const VICTORY_MAX_OBSTACLES = 200;
const VICTORY_MIN_INTERVAL_MS = 8_000;
const VICTORY_MAX_PER_HOUR = 80;

async function handleRecordLevelVictory(uid, payload) {
  const levelNumber = assertPositiveInt(payload.levelNumber, "levelNumber", 2000);
  const stars = assertPositiveInt(payload.stars, "stars", 3);
  const score = clampNonNegativeInt(payload.score ?? 0, 5_000_000);
  const piecesMatched = clampNonNegativeInt(payload.piecesMatched ?? 0, VICTORY_MAX_PIECES);
  const specialsForged = clampNonNegativeInt(payload.specialsForged ?? 0, VICTORY_MAX_SPECIALS);
  const obstaclesBroken = clampNonNegativeInt(payload.obstaclesBroken ?? 0, VICTORY_MAX_OBSTACLES);
  const relicBonusPct = clampNonNegativeInt(payload.coinBonusPercent ?? 0, 60);
  const nightmareScenario = typeof payload.nightmareScenario === "string" ? payload.nightmareScenario : null;
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!idempotencyKey) throw new Error("MISSING_IDEMPOTENCY_KEY");
  const fullIdempKey = `${uid}_win_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const [userSnap, cfgSnap] = await Promise.all([tx.get(userRef), tx.get(db.collection("config").doc("gameSettings"))]);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    const unlockedNow = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) || 1;
    if (levelNumber > unlockedNow) throw new Error("LEVEL_NOT_UNLOCKED");

    const nowMs = Date.now();
    const lastWinMs = clampNonNegativeInt(u.lastVictoryAtMs ?? 0, Number.MAX_SAFE_INTEGER);
    if (nowMs - lastWinMs < VICTORY_MIN_INTERVAL_MS) throw new Error("VICTORY_TOO_FAST");
    const win = u.victoryWindow || {};
    let winStart = clampNonNegativeInt(win.startMs ?? 0, Number.MAX_SAFE_INTEGER);
    let winCount = clampNonNegativeInt(win.count ?? 0, 100_000);
    if (nowMs - winStart >= 3_600_000) { winStart = nowMs; winCount = 0; }
    if (winCount >= VICTORY_MAX_PER_HOUR) throw new Error("VICTORY_RATE_LIMIT");

    const globalMult = cfgSnap.exists
      ? Math.max(1, Math.min(5, clampNonNegativeInt((cfgSnap.data() || {}).globalCoinMultiplier ?? 1, 5))) : 1;
    const baseLevelReward = 45 + Math.min(levelNumber, 300) * 2;
    const raEarned = Math.min(50_000, Math.floor((baseLevelReward + stars * 20) * (1 + relicBonusPct / 100) * globalMult));
    const xpEarned = 40 + stars * 15 + (nightmareScenario ? 35 : 0);
    const passXpEarned = PASS_XP_WIN;

    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    const nextRa = Math.min(MAX_SAFE_BALANCE, curRa + raEarned);
    const nextXp = Math.min(MAX_SAFE_BALANCE, clampNonNegativeInt(u.xp ?? 0) + xpEarned);

    const levelStars = asStringMap(u.levelStars);
    const isFirstLv10 = levelNumber === 10 && !levelStars["10"];
    const prevStars = levelStars[String(levelNumber)] ?? 0;
    levelStars[String(levelNumber)] = Math.max(prevStars, stars);
    const totalStars = Math.min(6000, Object.values(levelStars).reduce((x, y) => x + y, 0));

    const levelBestScores = asStringMap(u.levelBestScores);
    levelBestScores[String(levelNumber)] = Math.max(levelBestScores[String(levelNumber)] ?? 0, score);
    const bestScore = Math.min(MAX_SAFE_BALANCE, Object.values(levelBestScores).reduce((x, y) => x + y, 0));
    const nextHighest = Math.max(clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000), Math.min(2000, levelNumber + 1));

    const clearedNightmares = asStringArray(u.clearedNightmares);
    if (nightmareScenario && !clearedNightmares.includes(nightmareScenario)) clearedNightmares.push(nightmareScenario);

    const powerUps = asStringMap(u.powerUps);
    let bonusPowerUp = null;
    if (stars >= 2 || levelNumber % 10 === 0) {
      const pool = ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"];
      bonusPowerUp = pool[levelNumber % pool.length];
      const qty = levelNumber % 25 === 0 ? 2 : 1;
      powerUps[bonusPowerUp] = Math.min(9999, (powerUps[bonusPowerUp] ?? 0) + qty);
    }

    const nameCards = clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + (isFirstLv10 ? 1 : 0);
    const unlockedAvatars = computeUnlockedAvatarsServer({ highestUnlockedLevel: nextHighest, totalStars, nightmaresCleared: clearedNightmares.length });
    const passState = u.passState || { seasonId: SEASON_01_ID, xp: 0, premiumOwned: false, claimedFreeTiers: [], claimedPremiumTiers: [] };
    const nextPassXp = clampNonNegativeInt(passState.xp ?? 0, 50_000) + passXpEarned;

    tx.update(userRef, {
      highestUnlockedLevel: nextHighest, levelStars, levelBestScores, totalStars, bestScore,
      nightmaresCleared: clearedNightmares.length, clearedNightmares, raBalance: nextRa, coins: nextRa, xp: nextXp,
      powerUps, nameChangeCards: nameCards, unlockedAvatars,
      totalPiecesMatched: clampNonNegativeInt(u.totalPiecesMatched ?? 0) + piecesMatched,
      totalSpecialsForged: clampNonNegativeInt(u.totalSpecialsForged ?? 0) + specialsForged,
      totalObstaclesBroken: clampNonNegativeInt(u.totalObstaclesBroken ?? 0) + obstaclesBroken,
      totalLevelsWon: clampNonNegativeInt(u.totalLevelsWon ?? 0) + 1,
      "passState.xp": nextPassXp, lastVictoryAtMs: nowMs, victoryWindow: { startMs: winStart, count: winCount + 1 },
      updatedAt: FieldValue.serverTimestamp(),
    });
    tx.set(db.collection("players").doc(uid), {
      totalStars, bestScore, highestUnlockedLevel: nextHighest, nightmaresCleared: clearedNightmares.length,
      xp: nextXp, updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
    writeLedgerTx(tx, uid, makeTxId("win", uid, idempotencyKey), {
      type: "LEVEL_VICTORY", currency: "RA", amount: raEarned, balanceAfterRa: nextRa, balanceAfterRs: curRs,
      reason: `Cleared Level #${levelNumber} (${stars}★)`, metadata: { levelNumber, stars, xpEarned, passXpEarned, bonusPowerUp },
    });
    const result = {
      raEarned, raBalance: nextRa, rsBalance: curRs, xp: nextXp, passXp: nextPassXp, highestUnlockedLevel: nextHighest,
      totalStars, bonusPowerUp, firstLevel10Card: isFirstLv10,
    };
    tx.set(idempRef, { uid, action: "LEVEL_VICTORY", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleClaimReward(uid, payload) {
  const rewardType = typeof payload.rewardType === "string" ? payload.rewardType : "";
  const targetId = typeof payload.targetId === "string" ? payload.targetId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!rewardType || !idempotencyKey) throw new Error("INVALID_CLAIM_ARGS");
  const fullIdempKey = `${uid}_claim_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    let raDelta = 0, rsDelta = 0, xpDelta = 0, nameCardDelta = 0, shardsGain = 0;
    let pulledCards = [];
    const powerUps = asStringMap(u.powerUps);
    const updates = { updatedAt: FieldValue.serverTimestamp() };

    const grantPack = (packType) => {
      if (!packType) return;
      const albumState = u.albumState || { ownedCounts: {} };
      const owned = updates["albumState.ownedCounts"] ?? asStringMap(albumState.ownedCounts);
      const packRes = simulateOpenAlbumPack(packType, owned, ALL_72_CARDS);
      pulledCards = pulledCards.concat(packRes.pulledCards);
      shardsGain += packRes.totalShardsAwarded;
      updates["albumState.ownedCounts"] = packRes.updatedOwnedCounts;
    };

    if (rewardType === "DAILY") {
      const today = todayEpochDay();
      const last = clampNonNegativeInt(u.lastDailyClaimEpochDay ?? 0);
      if (today <= last) throw new Error("DAILY_ALREADY_CLAIMED");
      const streak = Math.max(1, Math.min(7, clampNonNegativeInt(u.dailyStreakDay ?? 1, 7)));
      const spec = DAILY_REWARDS[streak - 1];
      raDelta = spec.ra;
      xpDelta = 25;
      if (spec.powerUp) powerUps[spec.powerUp] = (powerUps[spec.powerUp] ?? 0) + 1;
      updates.dailyStreakDay = streak >= 7 ? 1 : streak + 1;
      updates.lastDailyClaimEpochDay = today;
    } else if (rewardType === "QUEST") {
      const qs = QUEST_SPECS[targetId];
      if (!qs) throw new Error("QUEST_NOT_FOUND");
      const claimed = asStringArray(u.claimedQuestIds);
      if (claimed.includes(qs.id)) throw new Error("ALREADY_CLAIMED");
      const val = qs.metric === "PIECES" ? clampNonNegativeInt(u.totalPiecesMatched ?? 0)
        : qs.metric === "SPECIALS" ? clampNonNegativeInt(u.totalSpecialsForged ?? 0)
        : qs.metric === "OBSTACLES" ? clampNonNegativeInt(u.totalObstaclesBroken ?? 0)
        : clampNonNegativeInt(u.totalLevelsWon ?? 0);
      if (val < qs.target) throw new Error("QUEST_NOT_COMPLETED");
      raDelta = qs.rewardRa;
      xpDelta = 35;
      if (qs.powerUp) powerUps[qs.powerUp] = (powerUps[qs.powerUp] ?? 0) + 1;
      updates.claimedQuestIds = [...claimed, qs.id];
    } else if (rewardType === "ACHIEVEMENT") {
      const ac = ACHIEVEMENT_SPECS[targetId];
      if (!ac) throw new Error("ACHIEVEMENT_NOT_FOUND");
      const claimed = asStringArray(u.claimedAchievementIds);
      if (claimed.includes(ac.id)) throw new Error("ALREADY_CLAIMED");
      const val = ac.metric === "STARS" ? clampNonNegativeInt(u.totalStars ?? 0)
        : ac.metric === "LEVEL" ? clampNonNegativeInt(u.highestUnlockedLevel ?? 1)
        : clampNonNegativeInt(u.nightmaresCleared ?? 0);
      if (val < ac.target) throw new Error("ACHIEVEMENT_NOT_UNLOCKED");
      raDelta = ac.rewardRa;
      rsDelta = ac.rewardRs;
      xpDelta = 50;
      updates.claimedAchievementIds = [...claimed, ac.id];
    } else if (rewardType === "GIFT_CODE") {
      const code = targetId.toUpperCase().replace(/\s+/g, "");
      const redeemed = asStringArray(u.redeemedGiftCodes);
      if (redeemed.includes(code)) throw new Error("CODE_ALREADY_REDEEMED");
      const codeRef = db.collection("giftCodes").doc(code);
      const codeSnap = await tx.get(codeRef);
      if (!codeSnap.exists) throw new Error("CODE_NOT_FOUND");
      const c = codeSnap.data();
      const usedCount = clampNonNegativeInt(c.usedCount ?? 0);
      const maxUses = clampNonNegativeInt(c.maxUses ?? 1);
      const expiresAtMs = clampNonNegativeInt(c.expiresAtMs ?? 0, Number.MAX_SAFE_INTEGER);
      if (!c.active || usedCount >= maxUses || (expiresAtMs > 0 && Date.now() > expiresAtMs)) throw new Error("CODE_EXPIRED_OR_EXHAUSTED");
      raDelta = clampNonNegativeInt(c.rewardCoins ?? c.rewardRa ?? 0, 500_000);
      rsDelta = clampNonNegativeInt(c.rewardRs ?? 0, 50_000);
      nameCardDelta = clampNonNegativeInt(c.rewardNameChangeCards ?? 0, 20);
      for (const [k, qty] of Object.entries(asStringMap(c.rewardPowerUps))) if (qty > 0) powerUps[k] = (powerUps[k] ?? 0) + qty;
      shardsGain += clampNonNegativeInt(c.rewardRelicShards ?? 0, 1000);
      xpDelta += clampNonNegativeInt(c.rewardXp ?? 0, 100_000);
      const codePassXp = clampNonNegativeInt(c.rewardPassXp ?? 0, 5000);
      if (codePassXp > 0) {
        const ps = u.passState || {};
        updates["passState.xp"] = Math.min(50_000, clampNonNegativeInt(ps.xp ?? 0, 50_000) + codePassXp);
      }
      const codeFrame = typeof c.rewardFrameId === "string" ? c.rewardFrameId.trim() : "";
      if (codeFrame) {
        if (!FRAME_REQUIRED_SHARDS[codeFrame]) throw new Error("FRAME_NOT_FOUND");
        const uf = asStringArray(u.unlockedFrames);
        if (!uf.includes(codeFrame)) updates.unlockedFrames = [...uf, codeFrame];
      }
      const codePack = typeof c.rewardPackType === "string" ? c.rewardPackType : "";
      if (codePack === "BRONZE" || codePack === "SILVER" || codePack === "ROYAL" || codePack === "LEGENDS") grantPack(codePack);
      tx.update(codeRef, { usedCount: usedCount + 1, updatedAt: FieldValue.serverTimestamp() });
      updates.redeemedGiftCodes = [...redeemed, code].slice(-200);
    } else if (rewardType === "MAIL_GIFT") {
      const mailSnap = await tx.get(db.collection("publicMail").doc(targetId));
      if (!mailSnap.exists) throw new Error("MAIL_NOT_FOUND");
      const m = mailSnap.data();
      const claimedMail = asStringArray(u.claimedPublicMailIds);
      if (claimedMail.includes(targetId)) throw new Error("MAIL_ALREADY_CLAIMED");
      raDelta = clampNonNegativeInt(m.rewardCoins ?? 0, 100_000);
      rsDelta = clampNonNegativeInt(m.rewardRs ?? 0, 10_000);
      nameCardDelta = clampNonNegativeInt(m.rewardNameChangeCards ?? 0, 10);
      const pu = typeof m.rewardPowerUp === "string" ? m.rewardPowerUp : "NONE";
      const qty = clampNonNegativeInt(m.rewardPowerUpCount ?? 0, 20);
      if (pu !== "NONE" && qty > 0) powerUps[pu] = (powerUps[pu] ?? 0) + qty;
      updates.readPublicMailIds = Array.from(new Set([...asStringArray(u.readPublicMailIds), targetId])).slice(-200);
      updates.claimedPublicMailIds = [...claimedMail, targetId].slice(-200);
    } else if (rewardType === "EVENT") {
      const evtSnap = await tx.get(db.collection("events").doc(targetId));
      if (!evtSnap.exists) throw new Error("EVENT_NOT_FOUND");
      const ev = evtSnap.data();
      const claimedEv = asStringArray(u.claimedEventIds);
      if (claimedEv.includes(targetId)) throw new Error("ALREADY_CLAIMED");
      raDelta = clampNonNegativeInt(ev.rewardRa ?? ev.rewardCoins ?? 0, 100_000);
      rsDelta = clampNonNegativeInt(ev.rewardRs ?? 0, 10_000);
      xpDelta = 55;
      const pu = typeof ev.rewardPowerUp === "string" ? ev.rewardPowerUp : "NONE";
      if (pu !== "NONE") powerUps[pu] = (powerUps[pu] ?? 0) + 1;
      updates.claimedEventIds = [...claimedEv, targetId].slice(-200);
    } else if (rewardType === "PASS_TIER" || rewardType === "PASS_TIER_PREMIUM") {
      const tierNum = assertPositiveInt(Number(targetId), "tier", PASS_TOTAL_TIERS);
      const spec = PASS_50_TIERS[tierNum - 1];
      const passState = u.passState || {};
      const passXp = clampNonNegativeInt(passState.xp ?? 0, 50_000);
      if (passXp < tierNum * PASS_XP_PER_TIER) throw new Error("PASS_TIER_LOCKED");
      if (rewardType === "PASS_TIER") {
        const freeClaimed = asIntArray(passState.claimedFreeTiers);
        if (freeClaimed.includes(tierNum)) throw new Error("ALREADY_CLAIMED");
        raDelta = spec.freeRa;
        if (spec.freePowerUp !== "NONE") powerUps[spec.freePowerUp] = (powerUps[spec.freePowerUp] ?? 0) + 1;
        grantPack(spec.freePack);
        updates["passState.claimedFreeTiers"] = [...freeClaimed, tierNum];
      } else {
        if (passState.premiumOwned !== true) throw new Error("PASS_PREMIUM_NOT_OWNED");
        const premClaimed = asIntArray(passState.claimedPremiumTiers);
        if (premClaimed.includes(tierNum)) throw new Error("ALREADY_CLAIMED");
        raDelta = spec.premiumRa;
        rsDelta = spec.premiumRs;
        powerUps[spec.premiumPowerUp] = (powerUps[spec.premiumPowerUp] ?? 0) + 1;
        grantPack(spec.premiumPack);
        if (spec.premiumFrameId) {
          const unlockedFrames = asStringArray(u.unlockedFrames);
          if (!unlockedFrames.includes(spec.premiumFrameId)) updates.unlockedFrames = [...unlockedFrames, spec.premiumFrameId];
        }
        updates["passState.claimedPremiumTiers"] = [...premClaimed, tierNum];
      }
    } else if (rewardType === "ALBUM_SET") {
      if (!ALBUM_SET_IDS.includes(targetId)) throw new Error("INVALID_SET_ID");
      const albumState = u.albumState || {};
      const owned = asStringMap(albumState.ownedCounts);
      const claimedSets = asStringArray(albumState.claimedSetIds);
      if (claimedSets.includes(targetId)) throw new Error("ALREADY_CLAIMED");
      if (!ALL_72_CARDS.filter((c) => c.setId === targetId).every((c) => (owned[c.cardId] ?? 0) >= 1)) throw new Error("SET_INCOMPLETE");
      raDelta = 450;
      rsDelta = 20;
      powerUps.SIEGE_BOMB = (powerUps.SIEGE_BOMB ?? 0) + 2;
      updates["albumState.claimedSetIds"] = [...claimedSets, targetId];
    } else if (rewardType === "ALBUM_GRAND") {
      const albumState = u.albumState || {};
      if (albumState.grandRewardClaimed === true) throw new Error("ALREADY_CLAIMED");
      const owned = asStringMap(albumState.ownedCounts);
      if (!ALL_72_CARDS.every((c) => (owned[c.cardId] ?? 0) >= 1)) throw new Error("ALBUM_INCOMPLETE");
      raDelta = 5000;
      rsDelta = 250;
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (!unlockedFrames.includes("GOLDEN_AMETHYST")) updates.unlockedFrames = [...unlockedFrames, "GOLDEN_AMETHYST"];
      updates["albumState.grandRewardClaimed"] = true;
    } else if (rewardType === "MILESTONE") {
      const lvl = assertPositiveInt(Number(targetId), "level", 2000);
      const spec = MILESTONE_SPECS[lvl];
      if (!spec) throw new Error("MILESTONE_NOT_FOUND");
      const claimedMs = asIntArray(u.claimedMilestoneLevels);
      if (claimedMs.includes(lvl)) throw new Error("ALREADY_CLAIMED");
      const levelStars = asStringMap(u.levelStars);
      const highestLvl = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000);
      if ((levelStars[String(lvl)] ?? 0) <= 0 && highestLvl <= lvl) throw new Error("MILESTONE_LOCKED");
      raDelta = spec.ra;
      xpDelta = 60;
      for (const [pu, qty] of Object.entries(spec.powerUps)) powerUps[pu] = (powerUps[pu] ?? 0) + qty;
      updates.claimedMilestoneLevels = [...claimedMs, lvl].sort((x, y) => x - y);
    } else if (rewardType === "FRAME_UNLOCK") {
      const reqShards = FRAME_REQUIRED_SHARDS[targetId];
      if (!reqShards) throw new Error("FRAME_NOT_FOUND");
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (unlockedFrames.includes(targetId)) throw new Error("ALREADY_UNLOCKED");
      if ((asStringMap(u.frameShards)[targetId] ?? 0) < reqShards) throw new Error("INSUFFICIENT_FRAME_SHARDS");
      xpDelta = 120;
      updates.unlockedFrames = [...unlockedFrames, targetId];
    } else if (rewardType === "FRAME_SHARD") {
      const now = new Date();
      const resolvedId = targetId;
      const src = SHARD_SOURCES.find((x) => x.claimId.replace("{WEEK}", isoWeekKey(now)).replace("{MONTH}", monthKeyOf(now)) === resolvedId);
      if (!src) throw new Error("SHARD_SOURCE_NOT_FOUND");
      const claimedFrameIds = asStringArray(u.claimedFrameRewardIds);
      if (claimedFrameIds.includes(resolvedId)) throw new Error("ALREADY_CLAIMED");
      const reqShards = FRAME_REQUIRED_SHARDS[src.frameId];
      if (!reqShards) throw new Error("FRAME_NOT_FOUND");
      let progress = 0;
      switch (src.kind) {
        case "STARS_MILESTONE": progress = clampNonNegativeInt(u.totalStars ?? 0); break;
        case "LEVEL_MILESTONE": progress = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000); break;
        case "NIGHTMARE_CLEAR": progress = clampNonNegativeInt(u.nightmaresCleared ?? 0); break;
        case "QUESTS_CLAIMED": progress = asStringArray(u.claimedQuestIds).length; break;
        case "SEASON_EVENTS_CLAIMED": progress = asStringArray(u.claimedEventIds).length; break;
        case "WEEKLY_RANK_TIER":
        case "MONTHLY_RANK_TIER": {
          const rank = await serverLeaderboardRank(uid);
          progress = rank !== null && rank <= src.target ? src.target : 0;
          break;
        }
        default: throw new Error("SHARD_SOURCE_NOT_FOUND");
      }
      if (progress < src.target) throw new Error("SHARD_SOURCE_NOT_ELIGIBLE");
      const frameShards = asStringMap(u.frameShards);
      const nextFrameShards = Math.min(reqShards * 2, (frameShards[src.frameId] ?? 0) + src.shards);
      frameShards[src.frameId] = nextFrameShards;
      updates.frameShards = frameShards;
      updates.claimedFrameRewardIds = [...claimedFrameIds, resolvedId].slice(-200);
      const unlockedFrames = asStringArray(u.unlockedFrames);
      if (nextFrameShards >= reqShards && !unlockedFrames.includes(src.frameId)) updates.unlockedFrames = [...unlockedFrames, src.frameId];
      xpDelta = src.shards * 25;
    } else {
      throw new Error("UNSUPPORTED_REWARD_TYPE");
    }

    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    const nextRa = Math.min(MAX_SAFE_BALANCE, curRa + raDelta);
    const nextRs = Math.min(MAX_SAFE_BALANCE, curRs + rsDelta);
    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + shardsGain);

    updates.raBalance = nextRa;
    updates.coins = nextRa;
    updates.rsBalance = nextRs;
    updates.xp = Math.min(MAX_SAFE_BALANCE, clampNonNegativeInt(u.xp ?? 0) + xpDelta);
    updates.powerUps = powerUps;
    updates.relicShards = nextShards;
    if (nameCardDelta > 0) updates.nameChangeCards = Math.min(999, clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + nameCardDelta);

    tx.update(userRef, updates);
    writeLedgerTx(tx, uid, makeTxId("claim", uid, idempotencyKey), {
      type: `CLAIM_${rewardType}`, currency: rsDelta > 0 && raDelta === 0 ? "RS" : "RA",
      amount: rsDelta > 0 && raDelta === 0 ? rsDelta : raDelta, balanceAfterRa: nextRa, balanceAfterRs: nextRs,
      reason: `Claimed ${rewardType}:${targetId}`, metadata: { raDelta, rsDelta, shardsGain, pulledCount: pulledCards.length },
    });
    const result = {
      raBalance: nextRa, rsBalance: nextRs, relicShards: nextShards, pulledCards, raDelta, rsDelta, xp: updates.xp, powerUps,
      nameChangeCards: updates.nameChangeCards ?? clampNonNegativeInt(u.nameChangeCards ?? 0, 999), nameCardDelta,
    };
    tx.set(idempRef, { uid, action: `CLAIM_${rewardType}`, result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleRecordLevelDefeat(uid, payload) {
  const levelNumber = assertPositiveInt(payload.levelNumber, "levelNumber", 2000);
  return db.runTransaction(async (tx) => {
    const userRef = db.collection("users").doc(uid);
    const snap = await tx.get(userRef);
    if (!snap.exists) throw new Error("USER_NOT_FOUND");
    const u = snap.data();
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");
    const unlocked = clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) || 1;
    if (levelNumber > unlocked) throw new Error("LEVEL_NOT_UNLOCKED");
    const nowMs = Date.now();
    const lastMs = clampNonNegativeInt(u.lastDefeatAtMs ?? 0, Number.MAX_SAFE_INTEGER);
    if (nowMs - lastMs < DEFEAT_MIN_INTERVAL_MS) throw new Error("DEFEAT_TOO_FAST");
    const win = u.defeatWindow || {};
    let winStart = clampNonNegativeInt(win.startMs ?? 0, Number.MAX_SAFE_INTEGER);
    let winCount = clampNonNegativeInt(win.count ?? 0, 100_000);
    if (nowMs - winStart >= 3_600_000) { winStart = nowMs; winCount = 0; }
    if (winCount >= DEFEAT_MAX_PER_HOUR) throw new Error("DEFEAT_RATE_LIMIT");
    const passState = u.passState || {};
    const nextPassXp = Math.min(50_000, clampNonNegativeInt(passState.xp ?? 0, 50_000) + PASS_XP_LOSS);
    tx.update(userRef, {
      "passState.xp": nextPassXp,
      lastDefeatAtMs: nowMs,
      defeatWindow: { startMs: winStart, count: winCount + 1 },
      updatedAt: FieldValue.serverTimestamp(),
    });
    return { passXp: nextPassXp, passXpEarned: PASS_XP_LOSS };
  });
}

async function handleGiftPassPremium(uid, payload) {
  const targetCode = typeof payload.targetPlayerCode === "string" ? payload.targetPlayerCode.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!isSevenDigitNumericCode(targetCode) || !idempotencyKey) throw new Error("INVALID_GIFT_ARGS");
  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_giftpass_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };
    const codeSnap = await tx.get(db.collection("playerCodes").doc(targetCode));
    const targetUid = codeSnap.exists ? String((codeSnap.data() || {}).uid ?? "") : "";
    if (!targetUid) throw new Error("TARGET_NOT_FOUND");
    if (targetUid === uid) throw new Error("CANNOT_GIFT_SELF");
    const payerRef = db.collection("users").doc(uid);
    const targetRef = db.collection("users").doc(targetUid);
    const [payerSnap, targetSnap] = await Promise.all([tx.get(payerRef), tx.get(targetRef)]);
    if (!payerSnap.exists || !targetSnap.exists) throw new Error("TARGET_NOT_FOUND");
    const payer = payerSnap.data();
    const target = targetSnap.data();
    if (payer.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");
    if (target.accountStatus === "SUSPENDED") throw new Error("TARGET_NOT_FOUND");
    if ((target.passState || {}).premiumOwned === true) throw new Error("TARGET_ALREADY_OWNS_PASS");
    const rs0 = clampNonNegativeInt(payer.rsBalance ?? 0);
    if (rs0 < PASS_PREMIUM_PRICE_RS) throw new Error("INSUFFICIENT_RS");
    const rs1 = rs0 - PASS_PREMIUM_PRICE_RS;
    const ra = clampNonNegativeInt(payer.raBalance ?? payer.coins ?? 0);
    tx.update(payerRef, { rsBalance: rs1, updatedAt: FieldValue.serverTimestamp() });
    tx.update(targetRef, { "passState.premiumOwned": true, updatedAt: FieldValue.serverTimestamp() });
    writeLedgerTx(tx, uid, makeTxId("giftpass", uid, idempotencyKey), {
      type: "GIFT_PASS_SENT", currency: "RS", amount: -PASS_PREMIUM_PRICE_RS,
      balanceAfterRa: ra, balanceAfterRs: rs1, reason: `Gifted Royal Pass to ${targetCode}`, metadata: { targetUid },
    });
    writeLedgerTx(tx, targetUid, makeTxId("giftpass_in", targetUid, `${uid}_${idempotencyKey}`), {
      type: "GIFT_PASS_RECEIVED", currency: "ITEM", amount: 1,
      balanceAfterRa: clampNonNegativeInt(target.raBalance ?? target.coins ?? 0),
      balanceAfterRs: clampNonNegativeInt(target.rsBalance ?? 0),
      reason: "Received Royal Pass gift", metadata: { fromUid: uid },
    });
    const result = { rsBalance: rs1, giftedTo: targetCode };
    tx.set(idempRef, { uid, action: "GIFT_PASS", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handlePurchaseStoreOffer(uid, payload) {
  const offerId = typeof payload.offerId === "string" ? payload.offerId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  if (!offerId || !idempotencyKey) throw new Error("INVALID_PURCHASE_ARGS");
  const fullIdempKey = `${uid}_buy_${idempotencyKey}`;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(fullIdempKey);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const [userSnap, catalogSnap] = await Promise.all([tx.get(userRef), tx.get(db.collection("storeCatalog").doc(offerId))]);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    let offer;
    if (catalogSnap.exists) {
      const c = catalogSnap.data();
      offer = {
        offerId, currency: c.currency === "RS" ? "RS" : "RA", price: clampNonNegativeInt(c.price ?? 0),
        powerUp: c.powerUp, quantity: clampNonNegativeInt(c.quantity ?? 1, 50), isBundle: c.isBundle === true,
        packType: c.packType, grantsPassPremium: c.grantsPassPremium === true, grantsRa: clampNonNegativeInt(c.grantsRa ?? 0),
      };
    } else {
      offer = BUILT_IN_STORE_OFFERS[offerId];
    }
    if (!offer || offer.price <= 0) throw new Error("OFFER_NOT_FOUND");

    let curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    let curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    if (offer.currency === "RA") {
      if (curRa < offer.price) throw new Error("INSUFFICIENT_RA");
      curRa -= offer.price;
    } else {
      if (curRs < offer.price) throw new Error("INSUFFICIENT_RS");
      curRs -= offer.price;
    }

    const powerUps = asStringMap(u.powerUps);
    const updates = { updatedAt: FieldValue.serverTimestamp() };
    if (offer.isBundle && offer.quantity) {
      for (const pu of ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"]) {
        powerUps[pu] = Math.min(9999, (powerUps[pu] ?? 0) + offer.quantity);
      }
    } else if (offer.powerUp && offer.quantity) {
      powerUps[offer.powerUp] = Math.min(9999, (powerUps[offer.powerUp] ?? 0) + offer.quantity);
    }
    if (offer.grantsRa && offer.grantsRa > 0) curRa = Math.min(MAX_SAFE_BALANCE, curRa + offer.grantsRa);
    if (offer.grantsPassPremium) {
      if ((u.passState || {}).premiumOwned === true) throw new Error("PASS_ALREADY_OWNED");
      updates["passState.premiumOwned"] = true;
    }

    let pulledCards = [];
    let shardsGain = 0;
    if (offer.packType && PACK_SPECS[offer.packType]) {
      const owned = asStringMap((u.albumState || {}).ownedCounts);
      const packRes = simulateOpenAlbumPack(offer.packType, owned, ALL_72_CARDS);
      pulledCards = packRes.pulledCards;
      shardsGain = packRes.totalShardsAwarded;
      updates["albumState.ownedCounts"] = packRes.updatedOwnedCounts;
    }

    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + shardsGain);
    updates.raBalance = curRa;
    updates.coins = curRa;
    updates.rsBalance = curRs;
    updates.powerUps = powerUps;
    updates.relicShards = nextShards;
    tx.update(userRef, updates);
    writeLedgerTx(tx, uid, makeTxId("buy", uid, idempotencyKey), {
      type: "STORE_PURCHASE", currency: offer.currency, amount: -offer.price, balanceAfterRa: curRa, balanceAfterRs: curRs,
      reason: `Purchased ${offerId}`, metadata: { offerId, pulledCount: pulledCards.length, shardsGain },
    });
    const result = {
      offerId, raBalance: curRa, rsBalance: curRs, relicShards: nextShards, pulledCards,
      passPremiumOwned: offer.grantsPassPremium === true ? true : undefined,
    };
    tx.set(idempRef, { uid, action: "STORE_PURCHASE", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleUpgradeRelic(uid, payload) {
  const relicId = typeof payload.relicId === "string" ? payload.relicId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const spec = RELIC_SPECS[relicId];
  if (!spec || !idempotencyKey) throw new Error("INVALID_RELIC_UPGRADE");

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_relic_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    if (clampNonNegativeInt(u.highestUnlockedLevel ?? 1, 2000) < spec.unlockAtLevel) throw new Error("RELIC_LOCKED");
    const relicLevels = asStringMap(u.relicLevels);
    const curLv = relicLevels[relicId] ?? 0;
    if (curLv >= 3) throw new Error("RELIC_MAX_LEVEL");
    const cost = curLv === 0 ? spec.restoreCostBase : spec.restoreCostBase * curLv;
    const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    if (curRa < cost) throw new Error("INSUFFICIENT_RA");

    const nextRa = curRa - cost;
    const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    relicLevels[relicId] = curLv + 1;
    const equipped = asStringArray(u.equippedRelicIds);
    const nextEquipped = curLv === 0 && equipped.length < 2 && !equipped.includes(relicId) ? [...equipped, relicId] : equipped;
    tx.update(userRef, { raBalance: nextRa, coins: nextRa, relicLevels, equippedRelicIds: nextEquipped, updatedAt: FieldValue.serverTimestamp() });
    writeLedgerTx(tx, uid, makeTxId("relic", uid, idempotencyKey), {
      type: "RELIC_UPGRADE", currency: "RA", amount: -cost, balanceAfterRa: nextRa, balanceAfterRs: curRs,
      reason: `Upgraded ${relicId} to Lv.${curLv + 1}`,
    });
    const result = { relicId, newLevel: curLv + 1, raBalance: nextRa };
    tx.set(idempRef, { uid, action: "RELIC_UPGRADE", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleOpenAlbumPack(uid, payload) {
  const packType = typeof payload.packType === "string" ? payload.packType.toUpperCase() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const spec = PACK_SPECS[packType];
  if (!spec || !idempotencyKey) throw new Error("INVALID_PACK_ARGS");

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_pack_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    if (u.accountStatus === "SUSPENDED") throw new Error("ACCOUNT_SUSPENDED");

    let curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
    let curRs = clampNonNegativeInt(u.rsBalance ?? 0);
    if (spec.priceRa > 0) {
      if (curRa < spec.priceRa) throw new Error("INSUFFICIENT_RA");
      curRa -= spec.priceRa;
    }
    if (spec.priceRs > 0) {
      if (curRs < spec.priceRs) throw new Error("INSUFFICIENT_RS");
      curRs -= spec.priceRs;
    }
    const owned = asStringMap((u.albumState || {}).ownedCounts);
    const packRes = simulateOpenAlbumPack(packType, owned, ALL_72_CARDS);
    const nextShards = Math.min(10_000_000, clampNonNegativeInt(u.relicShards ?? 0) + packRes.totalShardsAwarded);
    tx.update(userRef, {
      raBalance: curRa, coins: curRa, rsBalance: curRs, relicShards: nextShards,
      "albumState.ownedCounts": packRes.updatedOwnedCounts, updatedAt: FieldValue.serverTimestamp(),
    });
    writeLedgerTx(tx, uid, makeTxId("pack", uid, idempotencyKey), {
      type: "ALBUM_PACK_OPEN", currency: spec.priceRs > 0 ? "RS" : "RA", amount: -(spec.priceRs > 0 ? spec.priceRs : spec.priceRa),
      balanceAfterRa: curRa, balanceAfterRs: curRs,
      reason: `Opened ${packType} Pack (${packRes.pulledCards.length} cards, +${packRes.totalShardsAwarded} shards)`,
    });
    const result = {
      packType, pulledCards: packRes.pulledCards, totalShardsAwarded: packRes.totalShardsAwarded,
      raBalance: curRa, rsBalance: curRs, relicShards: nextShards,
    };
    tx.set(idempRef, { uid, action: "ALBUM_PACK_OPEN", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleCraftAlbumCard(uid, payload) {
  const cardId = typeof payload.cardId === "string" ? payload.cardId.trim() : "";
  const idempotencyKey = typeof payload.idempotencyKey === "string" ? payload.idempotencyKey.trim() : "";
  const meta = CARDS_BY_ID[cardId];
  if (!meta || !idempotencyKey) throw new Error("CARD_NOT_FOUND");
  const cost = SHARDS_BY_RARITY[meta.rarity].craftCost;

  return db.runTransaction(async (tx) => {
    const idempRef = db.collection("idempotencyKeys").doc(`${uid}_craft_${idempotencyKey}`);
    const idempSnap = await tx.get(idempRef);
    if (idempSnap.exists) return (idempSnap.data() || {}).result ?? { alreadyProcessed: true };

    const userRef = db.collection("users").doc(uid);
    const userSnap = await tx.get(userRef);
    if (!userSnap.exists) throw new Error("USER_NOT_FOUND");
    const u = userSnap.data();
    const shards = clampNonNegativeInt(u.relicShards ?? 0);
    if (shards < cost) throw new Error("INSUFFICIENT_SHARDS");
    const owned = asStringMap((u.albumState || {}).ownedCounts);
    owned[cardId] = Math.min(999, (owned[cardId] ?? 0) + 1);
    const nextShards = shards - cost;
    tx.update(userRef, { relicShards: nextShards, "albumState.ownedCounts": owned, updatedAt: FieldValue.serverTimestamp() });
    writeLedgerTx(tx, uid, makeTxId("craft", uid, idempotencyKey), {
      type: "ALBUM_CARD_CRAFT", currency: "SHARDS", amount: -cost,
      balanceAfterRa: clampNonNegativeInt(u.raBalance ?? u.coins ?? 0), balanceAfterRs: clampNonNegativeInt(u.rsBalance ?? 0),
      reason: `Crafted ${cardId} (${meta.rarity})`,
    });
    const result = { cardId, newCount: owned[cardId], relicShards: nextShards };
    tx.set(idempRef, { uid, action: "ALBUM_CARD_CRAFT", result, createdAt: FieldValue.serverTimestamp() });
    return result;
  });
}

async function handleProposeCardTrade(uid, payload) {
  const recipientUid = typeof payload.recipientUid === "string" ? payload.recipientUid.trim() : "";
  const offeredCardId = typeof payload.offeredCardId === "string" ? payload.offeredCardId.trim() : "";
  const requestedCardId = typeof payload.requestedCardId === "string" ? payload.requestedCardId.trim() : "";
  const offeredMeta = CARDS_BY_ID[offeredCardId];
  const requestedMeta = CARDS_BY_ID[requestedCardId];
  if (!recipientUid || recipientUid === uid || !offeredMeta || !requestedMeta) throw new Error("INVALID_TRADE_REQUEST");

  return db.runTransaction(async (tx) => {
    const proposerRef = db.collection("users").doc(uid);
    const recipientRef = db.collection("users").doc(recipientUid);
    const [pSnap, rSnap] = await Promise.all([tx.get(proposerRef), tx.get(recipientRef)]);
    if (!pSnap.exists || !rSnap.exists) throw new Error("USER_NOT_FOUND");
    const p = pSnap.data();
    const r = rSnap.data();
    const pClan = typeof p.clanId === "string" ? p.clanId : "";
    const rClan = typeof r.clanId === "string" ? r.clanId : "";
    const sameClan = pClan.length > 0 && pClan === rClan;
    const pAlbum = p.albumState || {};
    const owned = asStringMap(pAlbum.ownedCounts);
    const today = todayEpochDay();
    const dailyCount = clampNonNegativeInt(pAlbum.dailyTradesEpochDay) === today ? clampNonNegativeInt(pAlbum.dailyTradesCount) : 0;
    const check = validateTradeEligibility({
      proposerOwnedCount: owned[offeredCardId] ?? 0, offeredCardRarity: offeredMeta.rarity, proposerDailyTrades: dailyCount, sameClan,
    });
    if (!check.ok) throw new Error(check.reason || "TRADE_NOT_ELIGIBLE");
    if (requestedMeta.rarity === "ROYAL") throw new Error("ROYAL_CARD_NON_TRADEABLE");

    owned[offeredCardId] = (owned[offeredCardId] ?? 0) - 1;
    tx.update(proposerRef, {
      "albumState.ownedCounts": owned, "albumState.dailyTradesCount": dailyCount + 1, "albumState.dailyTradesEpochDay": today,
      updatedAt: FieldValue.serverTimestamp(),
    });
    const tradeRef = db.collection("cardTrades").doc();
    tx.set(tradeRef, {
      tradeId: tradeRef.id, clanId: pClan, proposerUid: uid, proposerName: p.displayName || "Hero", recipientUid,
      recipientName: r.displayName || "Ally", memberUids: [uid, recipientUid], offeredCardId, offeredRarity: offeredMeta.rarity,
      requestedCardId, requestedRarity: requestedMeta.rarity, status: "PENDING",
      createdAt: FieldValue.serverTimestamp(), updatedAt: FieldValue.serverTimestamp(),
    });
    return { tradeId: tradeRef.id, status: "PENDING" };
  });
}

async function handleRespondCardTrade(uid, payload) {
  const tradeId = typeof payload.tradeId === "string" ? payload.tradeId.trim() : "";
  const accept = payload.accept === true;
  if (!tradeId) throw new Error("INVALID_TRADE_ID");

  return db.runTransaction(async (tx) => {
    const tradeRef = db.collection("cardTrades").doc(tradeId);
    const tradeSnap = await tx.get(tradeRef);
    if (!tradeSnap.exists) throw new Error("TRADE_NOT_FOUND");
    const t = tradeSnap.data();
    if (t.status !== "PENDING") throw new Error("TRADE_ALREADY_RESOLVED");
    if (t.recipientUid !== uid && (accept || t.proposerUid !== uid)) throw new Error("NOT_AUTHORIZED_FOR_TRADE");

    const proposerRef = db.collection("users").doc(t.proposerUid);
    const recipientRef = db.collection("users").doc(t.recipientUid);
    const [pSnap, rSnap] = await Promise.all([tx.get(proposerRef), tx.get(recipientRef)]);
    if (!pSnap.exists || !rSnap.exists) throw new Error("USER_NOT_FOUND");
    const pOwned = asStringMap((pSnap.data().albumState || {}).ownedCounts);
    const rOwned = asStringMap((rSnap.data().albumState || {}).ownedCounts);

    if (!accept) {
      pOwned[t.offeredCardId] = (pOwned[t.offeredCardId] ?? 0) + 1;
      tx.update(proposerRef, { "albumState.ownedCounts": pOwned, updatedAt: FieldValue.serverTimestamp() });
      tx.update(tradeRef, { status: uid === t.proposerUid ? "CANCELLED" : "DECLINED", updatedAt: FieldValue.serverTimestamp() });
      return { tradeId, status: "DECLINED" };
    }
    if ((rOwned[t.requestedCardId] ?? 0) < 2) throw new Error("RECIPIENT_MISSING_DUPLICATE");
    rOwned[t.requestedCardId] = (rOwned[t.requestedCardId] ?? 0) - 1;
    rOwned[t.offeredCardId] = (rOwned[t.offeredCardId] ?? 0) + 1;
    pOwned[t.requestedCardId] = (pOwned[t.requestedCardId] ?? 0) + 1;
    tx.update(proposerRef, { "albumState.ownedCounts": pOwned, updatedAt: FieldValue.serverTimestamp() });
    tx.update(recipientRef, { "albumState.ownedCounts": rOwned, updatedAt: FieldValue.serverTimestamp() });
    tx.update(tradeRef, { status: "COMPLETED", updatedAt: FieldValue.serverTimestamp() });
    return { tradeId, status: "COMPLETED" };
  });
}

async function handleAdminAction(uid, token, payload) {
  if (!isVerifiedAdmin(token)) throw new Error("ADMIN_REQUIRED");
  const subAction = typeof payload.subAction === "string" ? payload.subAction : "";
  const actorEmail = token.email || uid;

  if (subAction === "UPDATE_PLAYER_ECONOMY") {
    const targetUid = typeof payload.targetUid === "string" ? payload.targetUid.trim() : "";
    if (!targetUid) throw new Error("MISSING_TARGET_UID");
    const num = (v) => (typeof v === "number" ? Math.trunc(v) : 0);
    const raDelta = num(payload.raDelta), rsDelta = num(payload.rsDelta);
    const shardsDelta = num(payload.shardsDelta), nameCardsDelta = num(payload.nameCardsDelta);
    const adminReason = typeof payload.reason === "string" ? payload.reason.trim().slice(0, 200) : "";
    for (const d of [raDelta, rsDelta, shardsDelta]) if (Math.abs(d) > 10_000_000) throw new Error("DELTA_OUT_OF_RANGE");
    if (Math.abs(nameCardsDelta) > 999) throw new Error("DELTA_OUT_OF_RANGE");
    const puDeltasRaw = payload.powerUpDeltas && typeof payload.powerUpDeltas === "object" ? payload.powerUpDeltas : {};
    const puDeltas = {};
    for (const [k, v] of Object.entries(puDeltasRaw)) {
      if (!/^[A-Z_]{2,32}$/.test(k) || typeof v !== "number") throw new Error("BAD_POWERUP_DELTA");
      puDeltas[k] = Math.max(-999, Math.min(999, Math.trunc(v)));
    }

    return db.runTransaction(async (tx) => {
      const userRef = db.collection("users").doc(targetUid);
      const snap = await tx.get(userRef);
      if (!snap.exists) throw new Error("TARGET_NOT_FOUND");
      const u = snap.data();
      const curRa = clampNonNegativeInt(u.raBalance ?? u.coins ?? 0);
      const curRs = clampNonNegativeInt(u.rsBalance ?? 0);
      const curShards = clampNonNegativeInt(u.relicShards ?? 0);
      const nextRa = Math.max(0, Math.min(MAX_SAFE_BALANCE, curRa + raDelta));
      const nextRs = Math.max(0, Math.min(MAX_SAFE_BALANCE, curRs + rsDelta));
      const nextShards = Math.max(0, Math.min(10_000_000, curShards + shardsDelta));
      const updates = { raBalance: nextRa, coins: nextRa, rsBalance: nextRs, relicShards: nextShards, updatedAt: FieldValue.serverTimestamp() };
      if (typeof payload.accountStatus === "string" && ["ACTIVE", "VIP", "SUSPENDED"].includes(payload.accountStatus)) updates.accountStatus = payload.accountStatus;
      if (typeof payload.highestUnlockedLevel === "number") updates.highestUnlockedLevel = Math.max(1, Math.min(2000, Math.trunc(payload.highestUnlockedLevel)));
      if (typeof payload.bannedUntilEpochMs === "number") updates.bannedUntilEpochMs = Math.max(0, Math.trunc(payload.bannedUntilEpochMs));
      if (typeof payload.banReason === "string") updates.banReason = payload.banReason.slice(0, 200);
      if (typeof payload.displayName === "string") {
        const nm = payload.displayName.trim();
        if (nm.length < 1 || nm.length > 40) throw new Error("BAD_DISPLAY_NAME");
        updates.displayName = nm;
      }
      if (nameCardsDelta !== 0) updates.nameChangeCards = Math.max(0, Math.min(999, clampNonNegativeInt(u.nameChangeCards ?? 0, 999) + nameCardsDelta));
      if (Object.keys(puDeltas).length > 0) {
        const curPu = u.powerUps || {};
        const nextPu = {};
        for (const [k, v] of Object.entries(curPu)) nextPu[k] = clampNonNegativeInt(v ?? 0, 999999);
        for (const [k, d] of Object.entries(puDeltas)) nextPu[k] = Math.max(0, Math.min(999999, (nextPu[k] ?? 0) + d));
        updates.powerUps = nextPu;
      }
      tx.update(userRef, updates);
      const pubUpdates = { updatedAt: FieldValue.serverTimestamp() };
      for (const k of ["accountStatus", "highestUnlockedLevel", "displayName"]) if (k in updates) pubUpdates[k] = updates[k];
      if (Object.keys(pubUpdates).length > 1) tx.set(db.collection("players").doc(targetUid), pubUpdates, { merge: true });
      if (raDelta !== 0) {
        writeLedgerTx(tx, targetUid, makeTxId("adm_ra", targetUid), {
          type: "ADMIN_ADJUSTMENT", currency: "RA", amount: nextRa - curRa, balanceAfterRa: nextRa, balanceAfterRs: nextRs,
          reason: `Admin adjustment by ${actorEmail}`,
        });
      }
      if (rsDelta !== 0) {
        writeLedgerTx(tx, targetUid, makeTxId("adm_rs", targetUid), {
          type: "ADMIN_ADJUSTMENT", currency: "RS", amount: nextRs - curRs, balanceAfterRa: nextRa, balanceAfterRs: nextRs,
          reason: `Admin RS adjustment by ${actorEmail}`,
        });
      }
      tx.set(db.collection("adminAuditLogs").doc(), {
        actorUid: uid, actorEmail, targetUid, subAction, raDelta, rsDelta, shardsDelta, nameCardsDelta,
        powerUpDeltas: puDeltas, reason: adminReason, result: "OK", createdAt: FieldValue.serverTimestamp(),
      });
      return { targetUid, raBalance: nextRa, rsBalance: nextRs, relicShards: nextShards };
    });
  }

  if (subAction === "UPSERT_GIFT_CODE") {
    const code = typeof payload.code === "string" ? payload.code.trim().toUpperCase().replace(/\s+/g, "") : "";
    if (!/^[A-Z0-9_-]{3,24}$/.test(code)) throw new Error("BAD_GIFT_CODE");
    const cl = (v, mx) => clampNonNegativeInt(typeof v === "number" ? v : 0, mx);
    const rawPu = payload.rewardPowerUps && typeof payload.rewardPowerUps === "object" ? payload.rewardPowerUps : {};
    const pu = {};
    for (const [k, v] of Object.entries(rawPu)) {
      if (!/^[A-Z_]{2,32}$/.test(k) || typeof v !== "number") throw new Error("BAD_POWERUP");
      pu[k] = clampNonNegativeInt(v, 50);
    }
    const pack = typeof payload.rewardPackType === "string" ? payload.rewardPackType.trim().toUpperCase() : "";
    if (pack && !["BRONZE", "SILVER", "ROYAL", "LEGENDS"].includes(pack)) throw new Error("BAD_PACK");
    const frame = typeof payload.rewardFrameId === "string" ? payload.rewardFrameId.trim().slice(0, 50) : "";
    if (frame && !FRAME_REQUIRED_SHARDS[frame]) throw new Error("FRAME_NOT_FOUND");
    const str = (v, n) => (typeof v === "string" ? v.trim().slice(0, n) : "");
    const ref = db.collection("giftCodes").doc(code);
    const existing = await ref.get();
    const body = {
      code, rewardCoins: cl(payload.rewardCoins, 500_000), rewardPowerUps: pu,
      rewardNameChangeCards: cl(payload.rewardNameChangeCards, 20), rewardRs: cl(payload.rewardRs, 50_000),
      rewardRelicShards: cl(payload.rewardRelicShards, 1000), rewardXp: cl(payload.rewardXp, 100_000),
      rewardPassXp: cl(payload.rewardPassXp, 5000), rewardFrameId: frame, rewardPackType: pack,
      maxUses: Math.max(1, cl(payload.maxUses, 1_000_000)), active: payload.active !== false,
      expiresAtMs: cl(payload.expiresAtMs, Number.MAX_SAFE_INTEGER),
      noteAr: str(payload.noteAr, 120), noteEn: str(payload.noteEn, 120), createdBy: String(actorEmail).slice(0, 80),
      updatedAt: FieldValue.serverTimestamp(),
    };
    if (existing.exists) await ref.update(body);
    else await ref.set({ ...body, usedCount: 0, createdAt: FieldValue.serverTimestamp() });
    await db.collection("adminAuditLogs").add({ actorUid: uid, actorEmail, subAction, code, result: "OK", createdAt: FieldValue.serverTimestamp() });
    return { code, created: !existing.exists };
  }

  if (subAction === "DELETE_GIFT_CODE") {
    const code = typeof payload.code === "string" ? payload.code.trim().toUpperCase().replace(/\s+/g, "") : "";
    if (!/^[A-Z0-9_-]{3,24}$/.test(code)) throw new Error("BAD_GIFT_CODE");
    await db.commitWrites([{ delete: db.collection("giftCodes").doc(code).name }]);
    await db.collection("adminAuditLogs").add({ actorUid: uid, actorEmail, subAction, code, result: "OK", createdAt: FieldValue.serverTimestamp() });
    return { code, deleted: true };
  }

  if (subAction === "BROADCAST_GIFT") {
    const broadcastId = typeof payload.broadcastId === "string" ? payload.broadcastId.trim() : "";
    if (!/^[a-zA-Z0-9_\-]{8,64}$/.test(broadcastId)) throw new Error("BAD_BROADCAST_ID");
    const raBonus = Math.max(0, Math.min(100_000, typeof payload.raBonus === "number" ? Math.trunc(payload.raBonus) : 0));
    const cardBonus = Math.max(0, Math.min(10, typeof payload.nameCardBonus === "number" ? Math.trunc(payload.nameCardBonus) : 0));
    const puName = typeof payload.powerUpName === "string" && /^[A-Z_]{2,32}$/.test(payload.powerUpName) ? payload.powerUpName : "";
    const puQty = puName ? Math.max(0, Math.min(50, typeof payload.powerUpQty === "number" ? Math.trunc(payload.powerUpQty) : 0)) : 0;
    if (raBonus === 0 && cardBonus === 0 && puQty === 0) throw new Error("EMPTY_GIFT");

    const markerRef = db.collection("adminBroadcasts").doc(broadcastId);
    try {
      await markerRef.create({ actorUid: uid, actorEmail, raBonus, cardBonus, puName, puQty, startedAt: FieldValue.serverTimestamp() });
    } catch {
      throw new Error("BROADCAST_ALREADY_SENT");
    }

    let count = 0;
    let lastId = null;
    for (;;) {
      let query = db.collection("users").orderBy(FieldPath.documentId()).limit(150);
      if (lastId) query = query.startAfter(lastId);
      const page = await query.get();
      if (page.empty) break;
      const wb = db.batch();
      for (const d of page.docs) {
        const x = d.data();
        if (x.accountStatus === "SUSPENDED") continue;
        const ref = db.collection("users").doc(d.id);
        const ra0 = clampNonNegativeInt(x.raBalance ?? x.coins ?? 0);
        const ra1 = Math.min(MAX_SAFE_BALANCE, ra0 + raBonus);
        const upd = { updatedAt: FieldValue.serverTimestamp() };
        if (raBonus > 0) { upd.raBalance = ra1; upd.coins = ra1; }
        if (cardBonus > 0) upd.nameChangeCards = Math.min(999, clampNonNegativeInt(x.nameChangeCards ?? 0, 999) + cardBonus);
        if (puQty > 0) upd[`powerUps.${puName}`] = FieldValue.increment(puQty);
        wb.update(ref, upd);
        if (raBonus > 0) {
          writeLedgerTx(wb, d.id, `bc_${broadcastId}`, {
            type: "ADMIN_BROADCAST", currency: "RA", amount: ra1 - ra0, balanceAfterRa: ra1,
            balanceAfterRs: clampNonNegativeInt(x.rsBalance ?? 0), reason: `Broadcast ${broadcastId} by ${actorEmail}`,
          });
        }
        count++;
      }
      await wb.commit();
      lastId = page.docs[page.docs.length - 1].id;
      if (page.size < 150) break;
    }
    await markerRef.update({ recipients: count, finishedAt: FieldValue.serverTimestamp() });
    await db.collection("adminAuditLogs").add({
      actorUid: uid, actorEmail, subAction, broadcastId, raBonus, cardBonus, puName, puQty, recipients: count,
      result: "OK", createdAt: FieldValue.serverTimestamp(),
    });
    return { recipients: count };
  }

  if (subAction === "SEED_SEASON_01_ALL") {
    const seasonRef = db.collection("seasons").doc(SEASON_01_ID);
    const albumRef = db.collection("albumSeasons").doc(SEASON_01_ID);
    const writes = [];
    const w = (ref, data) => writes.push([ref, data]);
    w(seasonRef, {
      seasonId: SEASON_01_ID, titleAr: "الموسم 01: إنقاذ الملك", titleEn: "Season 01: Save the King", status: "ACTIVE",
      totalTiers: PASS_TOTAL_TIERS, premiumPriceRs: PASS_PREMIUM_PRICE_RS, updatedAt: FieldValue.serverTimestamp(),
    });
    for (const tier of PASS_50_TIERS) w(seasonRef.collection("passTiers").doc(`tier_${String(tier.tier).padStart(2, "0")}`), tier);
    w(albumRef, {
      seasonId: SEASON_01_ID, titleAr: "ألبوم الآثار — إنقاذ الملك", titleEn: "Relics Album — Save the King", status: "ACTIVE",
      totalCards: ALL_72_CARDS.length, totalSets: ALBUM_SET_IDS.length, updatedAt: FieldValue.serverTimestamp(),
    });
    for (const card of ALL_72_CARDS) w(albumRef.collection("cards").doc(card.cardId), card);
    for (const offer of Object.values(BUILT_IN_STORE_OFFERS)) {
      w(db.collection("storeCatalog").doc(offer.offerId), { ...offer, active: true, updatedAt: FieldValue.serverTimestamp() });
    }
    w(db.collection("adminAuditLogs").doc(), { actorUid: uid, actorEmail, subAction, createdAt: FieldValue.serverTimestamp() });
    for (let i = 0; i < writes.length; i += 200) {
      const b = db.batch();
      for (const [ref, data] of writes.slice(i, i + 200)) b.set(ref, data);
      await b.commit();
    }
    return { seededTiers: PASS_50_TIERS.length, seededCards: ALL_72_CARDS.length };
  }

  if (subAction === "PUBLISH_LEVEL_BATCH") {
    const batchId = typeof payload.batchId === "string" ? payload.batchId.trim() : `batch_${Date.now()}`;
    const levels = Array.isArray(payload.levels) ? payload.levels : [];
    const check = validateLevelBatch(levels);
    if (!check.valid) throw new Error(`INVALID_LEVEL_BATCH:${check.errors.join(",")}`);
    await db.collection("levelBatches").doc(batchId).set({
      batchId, status: "ACTIVE", levelCount: levels.length, levels, publishedBy: actorEmail, updatedAt: FieldValue.serverTimestamp(),
    });
    await db.collection("adminAuditLogs").add({ actorUid: uid, actorEmail, subAction, batchId, levelCount: levels.length, createdAt: FieldValue.serverTimestamp() });
    return { batchId, status: "ACTIVE", levelCount: levels.length };
  }

  if (subAction === "ROLLBACK_LEVEL_BATCH") {
    const batchId = typeof payload.batchId === "string" ? payload.batchId.trim() : "";
    if (!batchId) throw new Error("MISSING_BATCH_ID");
    await db.collection("levelBatches").doc(batchId).set({ status: "ROLLED_BACK", rolledBackBy: actorEmail, updatedAt: FieldValue.serverTimestamp() }, { merge: true });
    await db.collection("adminAuditLogs").add({ actorUid: uid, actorEmail, subAction, batchId, createdAt: FieldValue.serverTimestamp() });
    return { batchId, status: "ROLLED_BACK" };
  }

  throw new Error("UNSUPPORTED_ADMIN_ACTION");
}

const POWERUPS = ["ROYAL_HAMMER", "SIEGE_BOMB", "LIGHTNING_SWORD", "KINGS_SEAL"];

async function dispatch(action, uid, decoded, payload) {
  switch (action) {
    case "bootstrapPlayerProfile": return handleBootstrapPlayerProfile(uid, decoded, payload);
    case "updatePlayerDisplayName": return handleUpdateDisplayName(uid, decoded, payload);
    case "recordLevelVictory": return handleRecordLevelVictory(uid, payload);
    case "claimReward": return handleClaimReward(uid, payload);
    case "purchaseStoreOffer": return handlePurchaseStoreOffer(uid, payload);
    case "upgradeRelic": return handleUpgradeRelic(uid, payload);
    case "openAlbumPack": return handleOpenAlbumPack(uid, payload);
    case "craftAlbumCard": return handleCraftAlbumCard(uid, payload);
    case "proposeCardTrade": return handleProposeCardTrade(uid, payload);
    case "respondCardTrade": return handleRespondCardTrade(uid, payload);
    case "recordLevelDefeat": return handleRecordLevelDefeat(uid, payload);
    case "giftPassPremium": return handleGiftPassPremium(uid, payload);
    case "adminAction": return handleAdminAction(uid, decoded, payload);
    case "toggleEquipRelic": {
      const relicId = typeof payload.relicId === "string" ? payload.relicId.trim() : "";
      if (!RELIC_SPECS[relicId]) throw new Error("INVALID_RELIC");
      return db.runTransaction(async (tx) => {
        const userRef = db.collection("users").doc(uid);
        const snap = await tx.get(userRef);
        if (!snap.exists) throw new Error("USER_NOT_FOUND");
        const u = snap.data();
        if ((asStringMap(u.relicLevels)[relicId] ?? 0) <= 0) throw new Error("RELIC_NOT_RESTORED");
        const eq = asStringArray(u.equippedRelicIds);
        const nextEq = eq.includes(relicId) ? eq.filter((x) => x !== relicId) : [...(eq.length >= 2 ? eq.slice(1) : eq), relicId];
        tx.update(userRef, { equippedRelicIds: nextEq, updatedAt: FieldValue.serverTimestamp() });
        return { equippedRelicIds: nextEq };
      });
    }
    case "consumeGameplayPowerUp": {
      const pu = typeof payload.powerUp === "string" ? payload.powerUp.trim() : "";
      if (!POWERUPS.includes(pu)) throw new Error("INVALID_POWERUP");
      return db.runTransaction(async (tx) => {
        const userRef = db.collection("users").doc(uid);
        const snap = await tx.get(userRef);
        if (!snap.exists) throw new Error("USER_NOT_FOUND");
        const powerUps = asStringMap(snap.data().powerUps);
        const cur = powerUps[pu] ?? 0;
        if (cur <= 0) throw new Error("INSUFFICIENT_POWERUP");
        powerUps[pu] = cur - 1;
        tx.update(userRef, { powerUps, updatedAt: FieldValue.serverTimestamp() });
        return { powerUp: pu, remaining: powerUps[pu] };
      });
    }
    default: {
      const e = new Error(`UNKNOWN_ACTION:${action}`);
      e.httpStatus = 400;
      throw e;
    }
  }
}

export default {
  async fetch(request, env) {
    const cors = {
      "access-control-allow-origin": "*",
      "access-control-allow-headers": "authorization, content-type",
      "access-control-allow-methods": "POST, GET, OPTIONS",
      "access-control-max-age": "86400",
    };
    const json = (obj, status = 200) =>
      new Response(JSON.stringify(obj), {
        status,
        headers: { ...cors, "content-type": "application/json; charset=utf-8", "cache-control": "no-store", "x-content-type-options": "nosniff" },
      });

    if (request.method === "OPTIONS") return new Response(null, { status: 204, headers: cors });

    if (request.method === "GET") {
      let configured = true;
      try { configure(env); } catch { configured = false; }
      return json({ ok: true, service: "relics-rpc", configured, projectId: CFG.projectId || null, databaseId: configured ? CFG.databaseId : null });
    }
    if (request.method !== "POST") return json({ ok: false, error: "METHOD_NOT_ALLOWED" }, 405);

    try {
      configure(env);
    } catch (e) {
      console.error("config error", e && e.message);
      return json({ ok: false, error: "SERVER_NOT_CONFIGURED" }, 500);
    }

    try {
      const authHeader = request.headers.get("authorization") || "";
      const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
      if (!idToken) return json({ ok: false, error: "UNAUTHENTICATED" }, 401);
      let decoded;
      try {
        decoded = await verifyIdToken(idToken);
      } catch {
        return json({ ok: false, error: "UNAUTHENTICATED" }, 401);
      }

      if (Number(request.headers.get("content-length") || 0) > 1_000_000) return json({ ok: false, error: "PAYLOAD_TOO_LARGE" }, 413);
      let body = {};
      try { body = await request.json(); } catch { body = {}; }
      if (!body || typeof body !== "object") body = {};
      const action = typeof body.action === "string" ? body.action : "";
      const payload = body.payload && typeof body.payload === "object" ? body.payload : {};
      if (typeof body.idempotencyKey === "string" && !payload.idempotencyKey) payload.idempotencyKey = body.idempotencyKey;

      const data = await dispatch(action, decoded.uid, decoded, payload);
      return json({ ok: true, data });
    } catch (err) {
      const message = err instanceof Error ? err.message : "INTERNAL_ERROR";
      console.error("relicsRpc failed", message, err && err.detail);
      const status = err && err.httpStatus ? err.httpStatus
        : message === "ADMIN_REQUIRED" ? 403
        : message.startsWith("FIRESTORE_") || message.startsWith("SA_") ? 502 : 400;
      return json({ ok: false, error: message }, status);
    }
  },
};
