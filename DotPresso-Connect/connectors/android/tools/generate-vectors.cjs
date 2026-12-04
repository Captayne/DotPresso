// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

// Independent DP1 vectors using Node's native OpenSSL scrypt and AES-GCM.
const {scryptSync, createCipheriv} = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const cases = [
  {name: 'unicode', password: 'Test-Grüße-密碼', channel: '##DP-Test',
   text: 'WhatsApp / Signal / WeChat / Telegram\nGrüße vom S26 Ultra! 你好 🌍'},
  {name: 'empty', password: 'leer', channel: '#test', text: ''},
  {name: 'fragmented', password: 'lang', channel: '##familie', text: 'Eine lange Nachricht mit äöü und 🌍.\n'.repeat(160)}
];
const b64 = s => Buffer.from(s, 'utf8').toString('base64');
const lines = cases.map((c, i) => {
  const ch = c.channel.toLowerCase();
  const nonce = Buffer.from(Array.from({length: 12}, (_, j) => i * 12 + j));
  const key = scryptSync(c.password, 'DotPresso-Online|' + ch, 32, {N:16384,r:8,p:1,maxmem:64*1024*1024});
  const cipher = createCipheriv('aes-256-gcm', key, nonce);
  cipher.setAAD(Buffer.concat([Buffer.from([0x10]), Buffer.from(ch)]));
  const ct = Buffer.concat([cipher.update(c.text, 'utf8'), cipher.final(), cipher.getAuthTag()]);
  const blob = Buffer.concat([Buffer.from([0x10]), nonce, ct]);
  return [c.name, b64(c.password), b64(c.channel), b64(c.text), nonce.toString('hex'), blob.toString('hex')].join('\t');
});
const output = path.join(__dirname, '../../../transport-kotlin/src/test/resources/dp1-vectors.tsv');
fs.mkdirSync(path.dirname(output), {recursive:true});
fs.writeFileSync(output, '# name passwordB64 channelB64 textB64 nonceHex blobHex\n' + lines.join('\n') + '\n');
console.log('Generated ' + lines.length + ' independent DP1 vectors.');
