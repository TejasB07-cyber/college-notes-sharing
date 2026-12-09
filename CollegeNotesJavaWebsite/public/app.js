let currentUser=null, allNotes=[], selectedNote=null;
const $=id=>document.getElementById(id);
function toast(msg){$('toast').textContent=msg;$('toast').classList.add('show');setTimeout(()=>$('toast').classList.remove('show'),2300)}
function formBody(obj){return new URLSearchParams(obj).toString()}
async function api(url,options={}){const r=await fetch(url,options);const data=await r.json();if(!r.ok)throw new Error(data.error||'Something went wrong');return data}
$('loginForm').addEventListener('submit',async e=>{
 e.preventDefault();const f=new FormData(e.target);
 try{currentUser=await api('/api/login',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:formBody({name:f.get('name'),studentId:f.get('studentId')})});
 $('loginScreen').classList.add('hidden');$('app').classList.remove('hidden');
 $('profileName').textContent=currentUser.name;$('profileId').textContent='ID: '+currentUser.studentId;$('welcomeName').textContent=currentUser.name;$('helloUser').textContent=currentUser.name;$('avatar').textContent=currentUser.name[0].toUpperCase();
 showPage('dashboard');await loadNotes();
 }catch(err){toast(err.message)}
});
function showPage(page){['dashboard','library','upload'].forEach(p=>$(p+'Page').classList.toggle('hidden',p!==page));document.querySelectorAll('.nav').forEach(b=>b.classList.toggle('active',b.dataset.page===page));$('pageTitle').textContent=page==='dashboard'?'Dashboard':page==='library'?'Notes library':'Upload notes';if(page==='library')renderNotes()}
document.addEventListener('click',e=>{const b=e.target.closest('[data-page]');if(b)showPage(b.dataset.page)});
$('logout').addEventListener('click',()=>{currentUser=null;$('app').classList.add('hidden');$('loginScreen').classList.remove('hidden');$('loginForm').reset()});
async function loadNotes(){try{allNotes=await api('/api/notes');renderNotes();renderDashboard()}catch(err){toast(err.message)}}
function noteCard(n){return `<article class="note-card"><span class="tag">${escapeHtml(n.subject)}</span><h4>${escapeHtml(n.topic)}</h4><p>${escapeHtml(n.content.slice(0,90))}</p><div class="note-foot"><span>By ${escapeHtml(n.uploadedBy)}</span><button class="open" data-open="${n.id}">Open →</button></div></article>`}
function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
function renderDashboard(){ $('totalNotes').textContent=allNotes.length;$('totalSubjects').textContent=new Set(allNotes.map(n=>n.subject.toLowerCase())).size;$('myUploads').textContent=allNotes.filter(n=>n.uploaderId===currentUser.studentId).length;const recent=allNotes.slice(-3).reverse();$('recentNotes').innerHTML=recent.length?recent.map(noteCard).join(''):'<div class="empty">No notes yet. Be the first to upload!</div>'}
function renderNotes(){const q=($('search').value||'').toLowerCase();const list=allNotes.filter(n=>[n.subject,n.topic,n.uploadedBy].some(v=>v.toLowerCase().includes(q))).slice().reverse();$('allNotes').innerHTML=list.length?list.map(noteCard).join(''):'<div class="empty">No notes found. Try another search or upload notes.</div>'}
$('search').addEventListener('input',renderNotes);
$('uploadForm').addEventListener('submit',async e=>{e.preventDefault();const f=new FormData(e.target);const data={subject:f.get('subject'),topic:f.get('topic'),content:f.get('content'),name:currentUser.name,studentId:currentUser.studentId};try{await api('/api/notes',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:formBody(data)});e.target.reset();toast('Notes uploaded successfully!');await loadNotes();showPage('dashboard')}catch(err){toast(err.message)}});
document.addEventListener('click',e=>{const b=e.target.closest('[data-open]');if(!b)return;selectedNote=allNotes.find(n=>n.id===Number(b.dataset.open));if(!selectedNote)return;$('modalTitle').textContent=selectedNote.topic;$('modalMeta').textContent=selectedNote.subject+' · Uploaded by '+selectedNote.uploadedBy;$('modalContent').textContent=selectedNote.content;$('modal').classList.remove('hidden')});
function closeModal(){$('modal').classList.add('hidden')}
$('close').addEventListener('click',closeModal);$('modal').addEventListener('click',e=>{if(e.target===$('modal'))closeModal()});
$('download').addEventListener('click',()=>{if(!selectedNote)return;const text=`${selectedNote.topic}\nSubject: ${selectedNote.subject}\nUploaded by: ${selectedNote.uploadedBy}\n\n${selectedNote.content}`;const a=document.createElement('a');const url=URL.createObjectURL(new Blob([text],{type:'text/plain'}));a.href=url;a.download=selectedNote.topic.replace(/[^a-z0-9]/gi,'_')+'.txt';a.click();URL.revokeObjectURL(url)});
