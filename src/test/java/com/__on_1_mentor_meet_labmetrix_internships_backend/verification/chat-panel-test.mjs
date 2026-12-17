import assert from 'node:assert/strict';
import { SessionChat, validateDraft } from '../mentormeet-frontend/static/js/session-chat.js';
const SID='a5dd2cd9-b128-4c0e-89b5-519018699f1e';
const MID='27fe496b-51d2-4baf-9176-44b30c50c44d';
const STU='c13e5d94-70ee-42e8-ada6-c2a7dc809291';
class Node {
    children=[]; textContent=''; hidden=false; disabled=false; value=''; scrollTop=0; scrollHeight=0; clientHeight=100;
    classList={toggle(){}};
    constructor(tag){this.tag=tag;}
    append(...nodes){this.children.push(...nodes); if(this.tag==='select' && !this.value)this.value=nodes[0].value;}
    replaceChildren(...nodes){this.children=nodes;}
    addEventListener(){}
    setAttribute(){}
}
globalThis.document={createElement:t=>new Node(t),createDocumentFragment:()=>new Node('fragment')};
globalThis.sessionStorage={getItem:k=>k==='accessToken'?['e30',btoa(JSON.stringify({role:'MENTOR',userId:MID,exp:Date.now()/1000+1000})),'sig'].join('.'):null};
const rows=[];
let loseAck=false;
const calls=[];
const fakeRequest=async(path,payload)=>{
    calls.push([path,payload]);
    if(payload){
        let row=rows.find(r=>r.clientMsgId===payload.clientMsgId);
        if(!row){row={...payload,id:'message-'+(rows.length+1),senderId:MID,senderRole:'MENTOR',sequence:rows.length+1,createdAt:new Date().toISOString()};rows.push(row);}
        if(loseAck){loseAck=false;throw new Error('Connection lost');}
        return row;
    }
    const params=new URLSearchParams(path.split('?')[1]), after=params.get('after'),before=params.get('before');
    return rows.filter(r=>after!==null?r.sequence>Number(after):before===null||r.sequence<Number(before)).sort((a,b)=>after!==null?a.sequence-b.sequence:b.sequence-a.sequence).slice(0,50);
};
const wait=()=>new Promise(resolve=>setImmediate(resolve));
assert.equal(validateDraft('Hello','TEXT',null),true);
assert.equal(validateDraft('😀'.repeat(5001),'TEXT',null),false);
assert.equal(validateDraft('x','CODE',null),false);
assert.equal(validateDraft('x','CODE','JAVA'),true);
const panel=new SessionChat(new Node('div'),SID,{request:fakeRequest});
try{
    await wait();
    assert.equal(panel.initialized,true);
    assert.equal(panel.cursor,0);
    // Receive a remote message before a local POST acknowledgement to check no cursor gap.
    rows.push({sessionId:SID,clientMsgId:crypto.randomUUID(),id:'remote',senderId:STU,senderRole:'STUDENT',sequence:1,type:'TEXT',language:null,content:'Remote <script>alert(1)</script>',createdAt:new Date().toISOString()});
    panel.input.value='Hello';panel.type.value='TEXT';
    loseAck=true;
    await panel.submit();
    assert.equal(rows.length,2);
    const pending=panel.pending.clientMsgId;
    assert.equal(panel.input.value,'Hello');
    await panel.submit();
    await wait();
    assert.equal(rows.length,2);
    assert.equal(rows[1].clientMsgId,pending);
    assert.equal(panel.messages.size,2);
    assert.equal(panel.cursor,2);
    assert(calls.some(([url])=>url.includes('after=0')));
    assert.equal(panel.pending,null);
    assert.equal(panel.input.value,'');
    const flatten=n=>[n,...n.children.flatMap(flatten)];
    assert(flatten(panel.list).some(n=>n.textContent==='Remote <script>alert(1)</script>'&&n.tag==='p'));
    assert(!flatten(panel.list).some(n=>n.tag==='script'));
    const history=new SessionChat(new Node('div'),SID,{readOnly:true,request:fakeRequest});
    await wait();
    assert.equal(history.messages.size,2);assert.equal(history.form,undefined);
    history.close();assert.equal(history.container.hidden,true);
    console.log('PASS: validation, send, lost ACK retry, no cursor gap, text-only rendering, history and cleanup (mock DOM/API).');
}finally{panel.close();}
