'use strict';
// Checks that the browser engine can be hosted: Playwright can be loaded, and its Chromium
// starts. Used by the Gradle task vegaCheckPrerequisites before vegaJs / vegaWasm.
//
// usage: node check-playwright.js
//
// Prints one line, and exits with:
//   0  Playwright and Chromium are there ("playwright <version>, chromium <version>")
//   3  the playwright module cannot be loaded
//   4  Playwright is there, but its Chromium does not start (not downloaded, or missing libraries)
const { loadPlaywright } = require('../lib/browser-page');

(async () => {
  let pw;
  try {
    pw = loadPlaywright();
  } catch (e) {
    console.log('the playwright module cannot be loaded');
    process.exit(3);
  }
  let version = '?';
  try {
    version = require(require.resolve('playwright/package.json', { paths: [require.resolve('playwright')] })).version;
  } catch (e) {
    // the version is only informative
  }
  let browser;
  try {
    browser = await pw.chromium.launch({ headless: true });
  } catch (e) {
    console.log(`playwright ${version} is there, but Chromium does not start: `
      + String(e && e.message || e).split('\n')[0]);
    process.exit(4);
  }
  const chromium = browser.version();
  await browser.close();
  console.log(`playwright ${version}, chromium ${chromium}`);
  process.exit(0);
})();
