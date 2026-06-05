#!/usr/bin/env node

const API_BASE = process.env.API_BASE || "http://127.0.0.1:8085";

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, options);
  const text = await response.text();
  let body;
  try {
    body = JSON.parse(text);
  } catch {
    body = text;
  }
  return { response, body };
}

function assert(condition, message) {
  if (!condition) {
    throw new Error(message);
  }
}

async function expectOk(path, label) {
  const { response, body } = await request(path);
  assert(response.status === 200, `${label}: expected HTTP 200, got ${response.status}`);
  assert(body.code === 200, `${label}: expected code 200, got ${body.code}`);
  console.log(`OK ${label}`);
  return body;
}

await expectOk("/api/products/on-sale/list?page=1&size=3", "public product list");
await expectOk("/api/history/list?current=1&size=3", "public history list");
await expectOk("/api/activity/page?page=1&pageSize=3", "public activity list");
await expectOk("/api/news?page=1&size=3", "public news list");

const protectedResult = await request("/api/favorites/activity");
assert(protectedResult.response.status === 401, `favorites should require login, got ${protectedResult.response.status}`);
console.log("OK protected favorites require login");

const loginParams = new URLSearchParams({ username: "admin", password: "admin123" });
const login = await request("/api/auth/login", {
  method: "POST",
  headers: { "Content-Type": "application/x-www-form-urlencoded" },
  body: loginParams
});

assert(login.response.status === 200, `login: expected HTTP 200, got ${login.response.status}`);
assert(login.body.code === 200, `login: expected code 200, got ${login.body.code}`);
assert(login.body.data?.token, "login: missing token");
assert(!("password" in login.body.data.user), "login: password field leaked in user response");
console.log("OK login response is sanitized");

const admin = await request("/api/admin/dashboard/statistics", {
  headers: { Authorization: `Bearer ${login.body.data.token}` }
});

assert(admin.response.status === 200, `admin dashboard: expected HTTP 200, got ${admin.response.status}`);
assert(admin.body.code === 200, `admin dashboard: expected code 200, got ${admin.body.code}`);
console.log("OK admin dashboard with bearer token");

console.log("Smoke tests passed.");
