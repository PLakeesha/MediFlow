// ---------- Data structures written by hand (no built-in collections for the logic) ----------
class LinkedList{constructor(){this.head=null;this.tail=null;this.size=0}
 insert(d){const n={d,next:null};if(!this.head){this.head=this.tail=n}else{this.tail.next=n;this.tail=n}this.size++}
 remove(f){let p=null,c=this.head;while(c){if(f(c.d)){if(p)p.next=c.next;else this.head=c.next;if(c===this.tail)this.tail=p;this.size--;return c.d}p=c;c=c.next}return null}
 find(f){let c=this.head;while(c){if(f(c.d))return c.d;c=c.next}return null}
 toArray(){const a=[];let c=this.head;while(c){a[a.length]=c.d;c=c.next}return a}}
class PriorityQueue{constructor(){this.head=null;this.size=0}
 before(a,b){return a.pri!==b.pri?a.pri<b.pri:a.seq<b.seq}
 enqueue(a){const n={d:a,next:null};if(!this.head||this.before(a,this.head.d)){n.next=this.head;this.head=n}
  else{let c=this.head;while(c.next&&!this.before(a,c.next.d))c=c.next;n.next=c.next;c.next=n}this.size++}
 dequeue(){if(!this.head)return null;const d=this.head.d;this.head=this.head.next;this.size--;return d}
 remove(num){let p=null,c=this.head;while(c){if(c.d.n===num){if(p)p.next=c.next;else this.head=c.next;this.size--;return c.d}p=c;c=c.next}return null}
 toArray(){const a=[];let c=this.head;while(c){a[a.length]=c.d;c=c.next}return a}}
class Stack{constructor(){this.top=null;this.size=0}
 push(d){this.top={d,next:this.top};this.size++}
 pop(){if(!this.top)return null;const d=this.top.d;this.top=this.top.next;this.size--;return d}
 peek(){return this.top?this.top.d:null}
 clear(){this.top=null;this.size=0}
 toArray(){const a=[];let c=this.top;while(c){a[a.length]=c.d;c=c.next}return a}}

// ---------- State ----------
let patients=new LinkedList(),registry=new LinkedList(),queue=new PriorityQueue(),undo=new Stack();
let pn=1,an=1,seq=1,served=null,confirmId=null,view='queue';
const PN=['','Emergency','Urgent','Normal'],$=s=>document.querySelector(s);
const pid=n=>'P'+String(n).padStart(3,'0'),aid=n=>'A'+String(n).padStart(3,'0');
const esc=s=>String(s).replace(/[&<>"]/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;'}[c]));
let tt;function toast(m,bad){const t=$('#toast');t.textContent=m;t.className='show'+(bad?' bad':'');clearTimeout(tt);tt=setTimeout(()=>t.className='',3200)}

// ---------- Business rules ----------
function register(name,dob,gender,contact,addr){
 name=name.trim().replace(/\s+/g,' ');addr=addr.trim().replace(/\s+/g,' ');
 if(!name)throw'Enter the patient’s name.';
 if(!/^[A-Za-z][A-Za-z .'-]{1,49}$/.test(name))throw'Names use letters, spaces and . ’ - only (2–50 characters).';
 if(!dob)throw'Enter the date of birth.';
 if(!validDate(dob,1900))throw'Pick a valid date of birth.';
 if(dob>todayStr())throw'Date of birth cannot be in the future.';
 if(ageOf(dob)>120)throw'Date of birth must be within the last 120 years.';
 if(!gender)throw'Select a gender.';
 if(!/^0\d{9}$/.test(contact))throw'Contact number needs 10 digits and must start with 0.';
 if(addr.length<3)throw'Enter an address.';
 if(patients.find(p=>p.name.toLowerCase()===name.toLowerCase()&&p.contact===contact))throw'This patient is already registered (same name and contact number).';
 const p={n:pn++,id:pid(pn-1),name,dob,gender,contact,address:addr};
 patients.insert(p);undo.push({t:'reg',p});return p}
const todayStr=()=>new Date().toLocaleDateString('en-CA');
function ageOf(dob){const t=new Date(),y=+dob.slice(0,4),m=+dob.slice(5,7),d=+dob.slice(8,10);let a=t.getFullYear()-y;if(t.getMonth()+1<m||(t.getMonth()+1===m&&t.getDate()<d))a--;return a}
function validDate(d,min=2000){const m=/^(\d{4})-(\d\d)-(\d\d)$/.exec(d);if(!m)return false;const y=+m[1],mo=+m[2],da=+m[3];
 return y>=min&&y<=2100&&mo>=1&&mo<=12&&da>=1&&da<=new Date(y,mo,0).getDate()}
const DEPTS=['General Practice','Internal Medicine','Cardiology','Pediatrics','Obstetrics & Gynecology','Orthopedics','Neurology','Dermatology','Gastroenterology','Pulmonology','Endocrinology','Urology','Dental & Oral Surgery','Emergency / Trauma'];
function book(pnum,date,time,reason,pri,dept){
 const p=patients.find(x=>x.n===pnum);if(!p)throw'Select a registered patient first.';
 reason=reason.trim().replace(/\s+/g,' ');
 if(!validDate(date))throw'Pick a valid date.';
 if(!/^([01]\d|2[0-3]):[0-5]\d$/.test(time))throw'Pick a valid time.';
 if(reason.length<3||reason.length>60)throw'Reason must be 3–60 characters.';
 if(![1,2,3].includes(pri))throw'Choose a priority.';
 if(!DEPTS.includes(dept))throw'Select a department.';
 if(queue.toArray().some(a=>a.p.n===pnum&&a.date===date&&a.time===time))throw'This patient already has a waiting appointment at that date and time.';
 const a={n:an++,id:aid(an-1),p,date,time,reason,dept,pri,seq:seq++,status:'Waiting'};
 registry.insert(a);queue.enqueue(a);undo.push({t:'book',a});return a}
function serveNext(){const a=queue.dequeue();if(!a)return null;a.status='Served';undo.clear();return a}
function cancel(n){const a=registry.find(x=>x.n===n);if(!a)throw'Appointment not found.';
 if(a.status==='Served')throw a.id+' has already been served and cannot be cancelled.';
 if(a.status==='Cancelled')throw a.id+' is already cancelled.';
 queue.remove(n);a.status='Cancelled';undo.push({t:'cancel',a});return a}
function undoLast(){const x=undo.peek();if(!x)throw'There is nothing to undo.';let msg;
 if(x.t==='reg'){if(queue.toArray().some(a=>a.p.n===x.p.n)){undo.pop();throw'Registration cannot be undone safely because the patient has waiting appointments. Entry discarded.'}
  patients.remove(p=>p.n===x.p.n);msg='Removed registration of '+x.p.id+' ('+x.p.name+').'}
 else if(x.t==='book'){if(!queue.remove(x.a.n)){undo.pop();throw'This booking is no longer waiting, so it cannot be undone safely. Entry discarded.'}
  registry.remove(a=>a.n===x.a.n);msg='Removed booking '+x.a.id+'.'}
 else{if(x.a.status!=='Cancelled'){undo.pop();throw'Cannot restore this appointment safely. Entry discarded.'}
  x.a.status='Waiting';queue.enqueue(x.a);msg='Restored '+x.a.id+' to queue position '+(queue.toArray().indexOf(x.a)+1)+'.'}
 undo.pop();return msg}

// ---------- Algorithms ----------
function linearSearchId(arr,n){const steps=[];for(let i=0;i<arr.length;i++){const m=arr[i].n===n;steps.push([arr[i].id+(m?' matches':' is not it'),m]);if(m)return{i,steps}}return{i:-1,steps}}
function binarySearchId(arr,n){const steps=[];let lo=0,hi=arr.length-1;while(lo<=hi){const mid=lo+((hi-lo)>>1),v=arr[mid].n;
 steps.push(['Range '+(lo+1)+'–'+(hi+1)+', middle is '+arr[mid].id+(v===n?' and it matches':v<n?': target is larger, go right':': target is smaller, go left'),v===n]);
 if(v===n)return{i:mid,steps};if(n<v)hi=mid-1;else lo=mid+1}return{i:-1,steps}}
function linearSearchName(arr,q){const steps=[],hits=[];q=q.toLowerCase();arr.forEach((p,i)=>{const m=p.name.toLowerCase().includes(q);steps.push([p.name+(m?' matches':' is not a match'),m]);if(m)hits.push(i)});return{hits,steps}}
function bubbleSortByName(a){let cmp=0,sw=0;for(let pass=0;pass<a.length-1;pass++){let sd=false;
 for(let i=0;i<a.length-1-pass;i++){cmp++;const x=a[i],y=a[i+1],c=x.name.toLowerCase().localeCompare(y.name.toLowerCase())||x.n-y.n;if(c>0){a[i]=y;a[i+1]=x;sw++;sd=true}}
 if(!sd)break}return{cmp,sw}}
function insertionSortBySchedule(a){let cmp=0,sh=0;const key=s=>s.a?s.a.date+' '+s.a.time:null;
 const gt=(x,y)=>{if(!x.a&&!y.a)return false;if(!x.a)return true;if(!y.a)return false;return key(x)>key(y)};
 for(let i=1;i<a.length;i++){const k=a[i];let j=i-1;while(j>=0){cmp++;if(gt(a[j],k)){a[j+1]=a[j];sh++;j--}else break}a[j+1]=k}return{cmp,sh}}

// ---------- Rendering (MediFlow interface) ----------
const P={dash:'<rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/>',
reg:'<circle cx="9" cy="8" r="4"/><path d="M2 21c0-4 3-6 7-6s7 2 7 6M19 8v6M16 11h6"/>',
book:'<rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4M12 13v5M9.5 15.5h5"/>',
queue:'<path d="M8 6h13M8 12h13M8 18h13M3 6h.01M3 12h.01M3 18h.01"/>',
serve:'<circle cx="12" cy="12" r="9"/><path d="M8 12.5l3 3 5-6"/>',
cancel:'<circle cx="12" cy="12" r="9"/><path d="M9 9l6 6M15 9l-6 6"/>',
pat:'<circle cx="9" cy="8" r="3.5"/><path d="M2 20c0-3.5 3-5.5 7-5.5s7 2 7 5.5M16 4.5a3.5 3.5 0 010 7M22 20c0-3-2-4.8-5-5.3"/>',
search:'<circle cx="11" cy="11" r="7"/><path d="M21 21l-4.3-4.3"/>',
undo:'<path d="M9 14L4 9l5-5"/><path d="M4 9h10a6 6 0 010 12h-3"/>',
bell:'<path d="M6 9a6 6 0 0112 0c0 6 2 7 2 7H4s2-1 2-7M10 20a2 2 0 004 0"/>',
emg:'<path d="M12 3l9 16H3z"/><path d="M12 10v4M12 17h.01"/>'};
const svg=n=>'<svg viewBox="0 0 24 24" width="21" height="21" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'+P[n]+'</svg>';
const VIEWS=[['dash','Dashboard','dash'],['reg','Register Patient','reg'],['book','Book Appointment','book'],['queue','Waiting List','queue'],['serve','Serve Next Patient','serve'],['cancel','Cancel Appointment','cancel'],['pat','All Patients','pat'],['find','Search & Sort','search'],['undo','Undo Last Action','undo']];
const cnt=k=>k==='queue'?queue.size:k==='pat'?patients.size:k==='undo'?undo.size:0;
function renderNav(){$('#nav').innerHTML=VIEWS.map(([k,l,i])=>'<button data-v="'+k+'" aria-current="'+(k===view)+'">'+svg(i)+'<span>'+l+'</span>'+(cnt(k)?'<b>'+cnt(k)+'</b>':'')+'</button>').join('')}
function show(v){view=v;document.querySelectorAll('.view').forEach(s=>s.classList.toggle('on',s.id==='v-'+v));renderNav();$('#site').classList.remove('open');$('#menuBtn').setAttribute('aria-expanded','false');window.scrollTo(0,0)}
const pill=p=>'<span class="pill p'+p+'">'+PN[p]+'</span>';
const empty=(t,m,b)=>'<div class="empty"><b>'+t+'</b><p>'+m+'</p>'+(b?'<button class="btn sm" data-v="'+b[0]+'">'+b[1]+'</button>':'')+'</div>';
function table(rows,heads,hl){return'<div class="card tbl"><table><tr>'+heads.map(h=>'<th>'+h+'</th>').join('')+'</tr>'+rows.map((r,i)=>'<tr'+(hl&&i===0?' class="next"':'')+'>'+r.map(c=>'<td>'+c+'</td>').join('')+'</tr>').join('')+'</table></div>'}
const patRow=p=>[p.id,esc(p.name),p.dob+' ('+ageOf(p.dob)+' yrs)',p.gender,p.contact,esc(p.address)],PH=['Patient ID','Name','Date of Birth','Gender','Contact','Address'];
function details(a){const p=a.p,r=[['Patient',p.id+' · '+esc(p.name)],['Date of birth',p.dob+' · '+ageOf(p.dob)+' yrs'],['Gender',p.gender],['Contact',p.contact],['Address',esc(p.address)],['Date and time',a.date+' at '+a.time],['Department',esc(a.dept)],['Reason',esc(a.reason)],['Priority',pill(a.pri)],['Status',a.status]];
 return'<dl class="dl">'+r.map(x=>'<div><dt>'+x[0]+'</dt><dd>'+x[1]+'</dd></div>').join('')+'</dl>'}
const uDesc=x=>x.t==='reg'?'Registered '+x.p.id+' ('+x.p.name+')':x.t==='book'?'Booked '+x.a.id+' for '+x.a.p.name:'Cancelled '+x.a.id+' for '+x.a.p.name;
function refresh(){
 const q=queue.toArray(),ps=patients.toArray(),today=new Date().toLocaleDateString('en-CA'),em=q.filter(a=>a.pri===1).length,nx=q[0];
 $('#stats').innerHTML=[['Total Patients',ps.length,'pat',''],['Today’s Appointments',q.filter(a=>a.date===today).length,'book','t2'],['Waiting Patients',q.length,'queue','t3'],['Emergency Patients',em,'emg','t4']]
  .map(c=>'<div class="stat '+c[3]+'"><div class="ico">'+svg(c[2])+'</div><div><div class="num">'+c[1]+'</div><div class="lbl">'+c[0]+'</div></div></div>').join('');
 const rec=registry.toArray().reverse().slice(0,6),stc=x=>'<span class="st '+(x==='Waiting'?'w':x==='Served'?'s':'')+'">'+x+'</span>';
 $('#recent').innerHTML='<div class="card"><div class="ch"><h3>Recent appointments</h3></div>'+(rec.length?'<div class="tw"><table><tr>'+['Appointment','Patient','Department','Date and time','Reason','Priority','Status'].map(h=>'<th>'+h+'</th>').join('')+'</tr>'+rec.map(a=>'<tr><td>'+a.id+'</td><td>'+esc(a.p.name)+'</td><td>'+esc(a.dept)+'</td><td>'+a.date+' · '+a.time+'</td><td>'+esc(a.reason)+'</td><td>'+pill(a.pri)+'</td><td>'+stc(a.status)+'</td></tr>').join('')+'</table></div>':empty('No appointments yet','Booked appointments will appear here.'))+'</div>';
 $('#wprev').innerHTML='<div class="card"><div class="ch"><h3>Waiting list</h3></div>'+(q.length?'<ul class="wl">'+q.slice(0,5).map((a,i)=>'<li'+(i===0?' class="nx"':'')+'><span class="no">'+(i+1)+'</span><div class="wi"><b>'+esc(a.p.name)+'</b><small>'+esc(a.dept)+' · '+esc(a.reason)+'</small></div>'+pill(a.pri)+'</li>').join('')+'</ul><button class="btn ghost sm" data-v="queue">View full waiting list</button>':empty('No patients are waiting','Register a patient and book an appointment to start the queue.',['book','Book an appointment']))+'</div>';
 $('#bell').innerHTML=svg('bell')+(em?'<b>'+em+'</b>':'');$('#bell').title=em?em+' emergency patient'+(em>1?'s':'')+' waiting':'No emergency patients waiting';
 $('#queue').innerHTML=q.length?table(q.map((a,i)=>[(i+1)+(i===0?'<span class="tag">Next</span>':''),a.id,a.p.id,esc(a.p.name),esc(a.dept),a.date+' · '+a.time,esc(a.reason),pill(a.pri)]),['Queue','Appointment','Patient ID','Patient','Department','Date and time','Reason','Priority'],true)
  :empty('The waiting list is empty','Book an appointment to add a patient to the queue.',['book','Book an appointment']);
 $('#serve-card').innerHTML=nx?'<div class="card"><h3>Next patient: '+esc(nx.p.name)+' '+pill(nx.pri)+'</h3>'+details(nx)+'<div class="row"><button class="btn big" data-act="serve">Serve Next Patient</button><span class="note">'+(q.length-1)+' more waiting after this patient</span></div></div>'
  :empty('Nobody is waiting','There are no patients to serve right now.',['book','Book an appointment']);
 $('#served').innerHTML=served?'<div class="card ok"><h3>Last served: '+esc(served.p.name)+'</h3>'+details(served)+'</div>':'';
 $('#pat').innerHTML=ps.length?table(ps.map(patRow),PH):empty('No patients registered yet','Register your first patient to see them here.',['reg','Register a patient']);
 const sel=$('#b-pat'),cur=sel.value;sel.innerHTML=ps.length?ps.map(p=>'<option value="'+p.n+'">'+p.id+' – '+esc(p.name)+'</option>').join(''):'<option value="">No patients registered</option>';if(cur)sel.value=cur;
 const u=undo.toArray();
 $('#undo').innerHTML=u.length?'<div class="card"><h3>Most recent action</h3><p class="big">'+esc(uDesc(u[0]))+'</p><button class="btn" data-act="undo">Undo Last Action</button></div>'+(u.length>1?'<div class="card"><h3>Earlier actions</h3><ol class="steps" start="2">'+u.slice(1).map(x=>'<li>'+esc(uDesc(x))+'</li>').join('')+'</ol></div>':'')
  :empty('Nothing to undo','Registering, booking and cancelling will appear here.');
 renderNav()}
function run(fn,ok){try{const r=fn();if(ok)toast(typeof ok==='function'?ok(r):ok);refresh();return r}catch(e){toast(typeof e==='string'?e:'Something went wrong.',true)}}
function ask(t,m,yes,cb){$('#dt').textContent=t;$('#dm').textContent=m;$('#dyes').textContent=yes;const d=$('#dlg');$('#dyes').onclick=()=>{d.close();cb()};$('#dno').onclick=()=>d.close();d.showModal()}
function doServe(){const had=undo.size,a=serveNext();if(!a){served=null;toast('No patients are waiting.',true)}else{served=a;toast('Now serving '+a.p.name+(had?'. Undo history cleared.':'.'))}refresh()}

// ---------- Events ----------
document.addEventListener('click',e=>{const t=e.target.closest('[data-v],[data-act]');if(!t)return;
 if(t.dataset.v){show(t.dataset.v);return}
 const a=t.dataset.act;
 if(a==='serve')doServe();
 else if(a==='cancelgo'){const n=+t.dataset.n,x=registry.find(r=>r.n===n);ask('Cancel this appointment?','Cancel '+x.id+' for '+x.p.name+'? You can restore it with Undo Last Action.','Yes, cancel',()=>{run(()=>cancel(n),r=>'Cancelled '+r.id+'.');$('#c-out').innerHTML='';$('#c-id').value=''})}
 else if(a==='undo'){const x=undo.peek();if(x)ask('Undo the last action?',uDesc(x)+'.','Yes, undo',()=>run(undoLast,r=>r))}});
$('#menuBtn').onclick=()=>{const o=$('#site').classList.toggle('open');$('#menuBtn').setAttribute('aria-expanded',o)};
$('#bell').onclick=()=>show('queue');
$('#f-reg').onsubmit=e=>{e.preventDefault();const p=run(()=>register($('#r-name').value,$('#r-dob').value,$('#r-gender').value,$('#r-contact').value,$('#r-addr').value),r=>'Registered '+r.name+' as '+r.id+'.');if(p)e.target.reset()};
$('#f-book').onsubmit=e=>{e.preventDefault();const a=run(()=>book(+$('#b-pat').value,$('#b-date').value,$('#b-time').value,$('#b-reason').value,+document.querySelector('input[name=pri]:checked').value,$('#b-dept').value),r=>'Booked '+r.id+'. Queue position '+(queue.toArray().indexOf(r)+1)+' of '+queue.size+'.');if(a){$('#b-reason').value='';$('#b-dept').value='';show('queue')}};
$('#f-cancel').onsubmit=e=>{e.preventDefault();const m=/^a?(\d{1,6})$/i.exec($('#c-id').value.trim()),o=$('#c-out');
 if(!m){toast('Enter an appointment ID such as A003.',true);return}
 const a=registry.find(x=>x.n===+m[1]);
 if(!a){o.innerHTML=empty('Appointment not found','No appointment has the ID '+esc($('#c-id').value.trim().toUpperCase())+'. Check the ID in the waiting list.',['queue','Open waiting list']);return}
 o.innerHTML='<div class="card"><h3>Appointment '+a.id+'</h3>'+details(a)+(a.status==='Waiting'?'<div class="row"><button class="btn danger" data-act="cancelgo" data-n="'+a.n+'">Cancel Appointment</button></div>':'<p class="note">This appointment is '+a.status.toLowerCase()+' and cannot be cancelled.</p>')+'</div>'};
$('#f-search').onsubmit=e=>{e.preventDefault();const out=$('#f-out'),mode=$('#s-mode').value,q=$('#s-q').value.trim(),arr=patients.toArray();
 if(!arr.length){out.innerHTML=empty('No patients registered yet','Register a patient before searching.',['reg','Register a patient']);return}
 if(!q){toast('Enter something to search for.',true);return}
 let steps,found=[];
 if(mode==='name'){const r=linearSearchName(arr,q);steps=r.steps;found=r.hits.map(i=>arr[i])}
 else{const m=/^p?(\d{1,6})$/i.exec(q);if(!m){toast('Enter an ID like P004.',true);return}const n=+m[1],r=mode==='lin'?linearSearchId(arr,n):binarySearchId(arr,n);steps=r.steps;if(r.i>=0)found=[arr[r.i]]}
 out.innerHTML='<div class="card"><h3>'+(mode==='bin'?'Binary':'Linear')+' search: '+steps.length+' comparison'+(steps.length===1?'':'s')+' for '+arr.length+' patients</h3><ol class="steps">'+steps.map(s=>'<li class="'+(s[1]?'hit':'')+'">'+esc(s[0])+'</li>').join('')+'</ol></div>'+(found.length?table(found.map(patRow),PH):empty('No match found','No patient matches “'+esc(q)+'”.'))};
$('#sort-go').onclick=()=>{const out=$('#f-out'),ps=patients.toArray();
 if(!ps.length){out.innerHTML=empty('No patients registered yet','Register a patient before sorting.',['reg','Register a patient']);return}
 if($('#o-mode').value==='name'){const s=bubbleSortByName(ps);out.innerHTML=table(ps.map(patRow),PH)+'<p class="note">Bubble sort: '+s.cmp+' comparisons and '+s.sw+' swaps. The registration order is unchanged.</p>';return}
 const w=queue.toArray(),sc=ps.map(p=>{let best=null;w.forEach(a=>{if(a.p.n===p.n&&(!best||a.date+' '+a.time<best.date+' '+best.time))best=a});return{p,a:best}});
 const s=insertionSortBySchedule(sc);
 out.innerHTML=table(sc.map(x=>[x.p.id,esc(x.p.name),x.a?x.a.id:'–',x.a?x.a.date:'No active appointment',x.a?x.a.time:'',x.a?pill(x.a.pri):'']),['Patient ID','Name','Appointment','Date','Time','Priority'])+
 '<p class="note">Insertion sort: '+s.cmp+' comparisons and '+s.sh+' shifts. A patient with several appointments is placed by the earliest one; patients without one come last.</p>'};
$('#demo').onclick=()=>{if(patients.size){toast('Sample data can only be loaded into an empty system.',true);return}
 const dd=n=>{const x=new Date();x.setDate(x.getDate()+n);return x.toLocaleDateString('en-CA')};
 [['Nimal Perera','1981-04-12','Male','0771234567','12 Lake Road, Negombo'],['Kamala Silva','1994-08-23','Female','0712345678','45 Main Street, Colombo'],['Ruwan Fernando','1998-02-09','Male','0753456789','7 Temple Lane, Kandy'],['Anusha de Mel','1965-11-30','Female','0764567890','88 Beach Road, Galle'],['amal jayasinghe','2007-06-17','Male','0705678901','23 Hill Street, Kurunegala'],['Chathuri Weerasinghe','1972-01-05','Female','0786789012','5 Park Avenue, Matara']].forEach(r=>register(...r));
 [[1,dd(1),'09:30','Routine check-up',3,'General Practice'],[2,dd(0),'10:00','High fever',2,'Internal Medicine'],[3,dd(0),'08:15','Chest pain',1,'Cardiology'],[4,dd(2),'11:00','Blood pressure test',3,'Cardiology'],[5,dd(0),'14:30','Severe accident injury',1,'Emergency / Trauma'],[2,dd(3),'09:00','Follow-up visit',3,'General Practice'],[6,dd(0),'15:45','Asthma attack',2,'Pulmonology']].forEach(r=>book(...r));
 undo.clear();toast('Loaded 6 patients and 7 appointments.');refresh()};
$('#r-dob').max=todayStr();
$('#b-dept').innerHTML='<option value="">Select a department</option>'+DEPTS.map(d=>'<option>'+esc(d)+'</option>').join('');
$('#today').textContent=new Date().toLocaleDateString('en-GB',{weekday:'long',day:'numeric',month:'long',year:'numeric'});
show('dash');refresh();
