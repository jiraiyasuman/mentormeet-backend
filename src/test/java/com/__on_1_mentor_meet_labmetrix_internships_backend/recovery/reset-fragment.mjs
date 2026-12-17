import assert from 'node:assert/strict';
import fs from 'node:fs';
import vm from 'node:vm';
const raw='11111111-1111-4111-8111-111111111111';
for (const role of ['mentor','student']) {
 const source=fs.readFileSync(new URL('../frontend/static/js/'+role+'-reset-password.js',import.meta.url),'utf8');
 const start=source.indexOf('function initializeToken()');
 const end=source.indexOf('\n    }',start)+6;
 const code=source.slice(start,end)+'\ninitializeToken();';
 const pathname='/template/'+role+'-reset-password.html';
 for (const [suffix,valid] of [['#token='+raw,true],['?token='+raw,true],['?token='+raw+'#token='+raw,false],['#token=not-a-uuid',false],['',false]]) {
  let removed='';
  const tokenInput={value:''};
  const context={URL,URLSearchParams,tokenInput,UUID_REGEX:/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i,
    window:{location:{href:'http://localhost:3000'+pathname+suffix},history:{replaceState:(a,b,c)=>removed=c}},
    showMessage(){},resetPasswordBtn:{},newPassword:{},confirmPassword:{}};
  assert.equal(vm.runInNewContext(code,context),valid);
  assert.equal(tokenInput.value,valid?raw:'');
  if(suffix) assert.equal(removed,pathname);
 }
}
console.log('PASS: both reset-page parsers accept fragment and legacy query, reject duplicate/malformed/missing tokens, populate hidden input, and scrub visible URL.');
