const { test } = require('node:test');
const assert = require('node:assert/strict');
// Deliberately loaded with --no-experimental-require-module: Vercel's loader
// cannot rely on Node's ESM require bridge (upstream issue #394).
const purifier = require('isomorphic-dompurify');
const options = { USE_PROFILES: { html: true }, FORBID_TAGS: ['style', 'form', 'input', 'iframe'], FORBID_ATTR: ['style'] };
test('preserves portfolio markup and safe image links', () => {
  const clean = purifier.sanitize('<h2>Heading</h2><p><strong>Content</strong></p><img src="https://api.ariadari.com/uimages/example">', options);
  assert.match(clean, /<strong>Content<\/strong>/);
  assert.match(clean, /https:\/\/api.ariadari.com/);
});
test('removes script, event handlers and unsafe protocols', () => {
  const clean = purifier.sanitize('<script>alert(1)</script><img src=x onerror="alert(1)"><a href="javascript:alert(1)">Link</a>', options);
  assert.doesNotMatch(clean, /<script|onerror|javascript:/i);
});
test('rejects embedded forms, frames and styling', () => {
  const clean = purifier.sanitize('<form><input></form><iframe src="https://example.org"></iframe><p style="color:red">Text</p>', options);
  assert.doesNotMatch(clean, /<form|<input|<iframe|style=/i);
  assert.match(clean, /Text/);
});
