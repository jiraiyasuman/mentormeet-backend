// Run with Node and Playwright installed, against a local static server.
// Uses a simulated API; does not contact ZEGO, Redis or Supabase.
const assert=require('node:assert/strict');
const { chromium }=require(process.env.PLAYWRIGHT_MODULE||'playwright');
const ORIGIN=process.env.TEST_FRONTEND_URL||'http://127.0.0.1:8765';
const SID='a5dd2cd9-b128-4c0e-89b5-519018699f1e';
const MID='27fe496b-51d2-4baf-9176-44b30c50c44d';
const STU='c13e5d94-70ee-42e8-ada6-c2a7dc809291';
const rows=[];
let failAfterCommit=false;
async function run(){
 const browser=await chromium.launch({headless:true,...(process.env.CHROMIUM_PATH?{executablePath:process.env.CHROMIUM_PATH}:{}),args:['--no-sandbox']});
 try{
  async function setup(role,id){
   const page=await browser.newPage();
   await page.route('http://localhost:8081/api/v1/**',async route=>{
    const request=route.request(), url=new URL(request.url());
    const headers={'Access-Control-Allow-Origin':ORIGIN,'Access-Control-Allow-Headers':'authorization,content-type,accept','Access-Control-Allow-Methods':'GET,POST,OPTIONS'};
    const fulfill=(status,data)=>route.fulfill({status,headers,contentType:'application/json',body:JSON.stringify(data)});
    if(request.method()==='OPTIONS')return route.fulfill({status:204,headers});
    if(url.pathname.endsWith('/messages')){
     if(request.method()==='POST'){
      const data=request.postDataJSON();
      let row=rows.find(r=>r.clientMsgId===data.clientMsgId&&r.senderId===id);
      if(!row){row={...data,id:'row-'+(rows.length+1),senderRole:role,senderId:id,sequence:rows.length+1,createdAt:new Date().toISOString()};rows.push(row);}
      if(failAfterCommit){failAfterCommit=false;return route.abort('failed');}
      return fulfill(200,{status:'success',data:row});
     }
     let data=rows.slice(),after=url.searchParams.get('after'),before=url.searchParams.get('before');
     if(after!==null)data=data.filter(r=>r.sequence>Number(after));
     else data=data.filter(r=>before===null||r.sequence<Number(before)).reverse();
     return fulfill(200,{status:'success',data:data.slice(0,Number(url.searchParams.get('limit')||50))});
    }
    return fulfill(404,{status:'failed'});
   });
   // Serve a clean local fixture on the same origin, then load the actual module.
   await page.route(ORIGIN+'/chat-test-fixture',r=>r.fulfill({contentType:'text/html',body:'<!doctype html><html><body><div id="chat"></div><div id="archive"></div></body></html>'}));
   await page.goto(ORIGIN+'/chat-test-fixture');
   await page.evaluate(async ({role,id,SID})=>{
    const token=['e30',btoa(JSON.stringify({role,userId:id,exp:Math.floor(Date.now()/1000)+3600})),'sig'].join('.');
    sessionStorage.setItem('accessToken',token);
    const {SessionChat}=await import('/static/js/session-chat.js');
    window.testChat=new SessionChat(document.getElementById('chat'),SID);
   },{role,id,SID});
   await page.getByText('No saved messages yet.').waitFor();
   return page;
  }
  const mentor=await setup('MENTOR',MID);
  const student=await setup('STUDENT',STU);
  await mentor.getByRole('textbox',{name:'Chat message'}).fill('Hi from mentor <img src=x onerror=alert(1)>');
  await mentor.getByRole('button',{name:'Send',exact:true}).click();
  await mentor.getByText('Saved.',{exact:true}).waitFor();
  await student.getByText('Hi from mentor <img src=x onerror=alert(1)>',{exact:true}).waitFor({timeout:10000});
  assert.equal(await student.locator('#chat img').count(),0);
  failAfterCommit=true;
  await student.getByRole('textbox',{name:'Chat message'}).fill('Retry this message');
  await student.getByRole('button',{name:'Send',exact:true}).click();
  await student.getByText(/Your draft is retained/).waitFor();
  assert.equal(rows.length,2);
  await student.getByRole('button',{name:'Send',exact:true}).click();
  await student.getByText('Saved.',{exact:true}).waitFor();
  assert.equal(rows.length,2,'Retry must not generate a new client ID');
  await mentor.getByText('Retry this message',{exact:true}).waitFor({timeout:10000});
  await mentor.evaluate(async SID=>{
    window.testChat.close();
    const {SessionChat}=await import('/static/js/session-chat.js');
    window.archive=new SessionChat(document.getElementById('archive'),SID,{readOnly:true});
  },SID);
  await mentor.locator('#archive').getByText('Retry this message',{exact:true}).waitFor();
  assert.equal(await mentor.locator('#archive textarea').count(),0);
  assert.equal(await mentor.locator('#chat').isVisible(),false);
  assert.equal(rows[0].senderRole,'MENTOR');assert.equal(rows[1].senderRole,'STUDENT');
  console.log('PASS: browser chat sends, both participants receive, XSS text rendering, retry after lost acknowledgement, read-only history, close lifecycle (simulated API).');
 } finally {await browser.close();}
}
run().catch(e=>{console.error(e);process.exitCode=1});
