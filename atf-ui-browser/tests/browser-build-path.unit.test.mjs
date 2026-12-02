import assert from "node:assert/strict";
import { spawnSync } from "node:child_process";
import { existsSync } from "node:fs";
import { resolve } from "node:path";
import test from "node:test";
import { fileURLToPath } from "node:url";

const checkout = fileURLToPath(new URL("../../", import.meta.url));
const source = resolve(checkout, "atf-ui-browser/src/main/java/ro/cardtable/browser/tool/BrowserBuild.java");
const java = process.env.JAVA_HOME
  ? resolve(process.env.JAVA_HOME, "bin", process.platform === "win32" ? "java.exe" : "java")
  : "java";

function buildError(work) {
  const result = spawnSync(java, [source, work, checkout, resolve(checkout, "README.md")], {
    encoding: "utf8",
    timeout: 60_000,
    windowsHide: true,
  });
  assert.ifError(result.error);
  assert.equal(result.status, 1, result.stderr);
  assert.equal(result.stdout, "");
  return result.stderr;
}

test("browser build rejects a work directory inside the checkout", () => {
  assert.match(buildError(resolve(checkout, "target/browser-build-path")), /Use an external browser work directory/);
});

test("browser build accepts an external path with an existing ancestor before checking sources", () => {
  assert.match(buildError(resolve(checkout, "../browser-build-path/work")), /No Java sources found/);
});

const unavailableDrive = process.platform === "win32"
  ? [..."ZYXWVUTSRQPONMLKJIHGFED"].find(letter => !existsSync(`${letter}:\\`))
  : undefined;

test("browser build diagnoses an unavailable Windows work volume", { skip: !unavailableDrive }, () => {
  const work = `${unavailableDrive}:\\browser-build-path`;
  const error = buildError(work);
  assert.match(error, /java\.io\.IOException: No accessible ancestor for browser work directory/);
  assert.ok(error.includes(work));
});
