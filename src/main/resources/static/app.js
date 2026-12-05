const $=id=>document.getElementById(id);
const api=async(path,options={})=>{const res=await fetch('/api'+path,{headers:{'Content-Type':'application/json'},...options});if(!res.ok){let msg='Something went wrong';try{msg=(await res.json()).error||msg}catch{}throw new Error(msg)}return res.status===204?null:res.json()};
const toast=msg=>{const el=$('toast');el.textContent=msg;el.classList.add('show');setTimeout(()=>el.classList.remove('show'),2600)};
function go(name){document.querySelectorAll('.page').forEach(p=>p.classList.toggle('active-page',p.id===name));document.querySelectorAll('.nav').forEach(b=>b.classList.toggle('active',b.dataset.target===name));$('pageTitle').innerHTML=({dashboard:'Good morning, learner <span>✦</span>',subjects:'Your learning subjects',sessions:'Your study history',coach:'Your personal AI coach',quiz:'Test your knowledge',analytics:'Your progress insights'})[name];document.body.dataset.page=name;requestAnimationFrame(()=>Object.values(charts).forEach(c=>c.resize()))}
document.querySelectorAll('.nav').forEach(b=>b.addEventListener('click',()=>go(b.dataset.target)));
document.querySelectorAll('[data-go]').forEach(b=>b.addEventListener('click',()=>go(b.dataset.go)));
const esc=s=>String(s??'').replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const subjectCard=s=>`<article class="subject-card"><div class="subject-top"><div class="subject-symbol">✧</div><button class="delete-btn" title="Delete subject" data-delete="${s.id}">✕</button></div><h4>${esc(s.name)}</h4><small>${esc(s.level)} · ${s.targetHours} target hours</small><div class="progress-line"><span style="width:${s.progress}%"></span></div><div class="progress-meta"><span>${s.progress}% completed</span><span>${100-s.progress}% to go</span></div></article>`;
const sessionCard=s=>`<article class="session-item"><div class="session-symbol">◷</div><div class="session-info"><b>${esc(s.topic)}</b><small>${esc(s.subjectName)}${s.studiedAt?' · '+new Date(s.studiedAt).toLocaleString():''}</small></div><div class="session-time">${s.minutes} min</div></article>`;
async function load(){try{const d=await api('/dashboard');$('statSubjects').textContent=d.subjects;$('statSessions').textContent=d.sessions;$('statMinutes').textContent=d.minutes>=60?Math.floor(d.minutes/60)+'h '+d.minutes%60+'m':d.minutes+'m';$('subjectPreview').innerHTML=d.subjectList.length?d.subjectList.slice(0,3).map(subjectCard).join(''):'<p class="muted">No subjects yet. Add your first subject to get started.</p>';$('allSubjects').innerHTML=d.subjectList.length?d.subjectList.map(subjectCard).join(''):'<p class="muted">Your subjects will appear here.</p>';$('recentPreview').innerHTML=d.recentSessions.length?d.recentSessions.slice(0,3).map(sessionCard).join(''):'<p class="muted">No study sessions recorded yet.</p>';$('allSessions').innerHTML=d.recentSessions.length?d.recentSessions.map(sessionCard).join(''):'<p class="muted">Log your first study session to see it here.</p>';subjectData=d.subjectList;loadAnalytics();$('subjectOptions').innerHTML=d.subjectList.map(s=>`<option value="${esc(s.name)}">`).join('');}catch(e){toast(e.message)}}
$('showSubjectForm').onclick=()=>$('subjectForm').classList.toggle('hidden');$('cancelSubject').onclick=()=>$('subjectForm').classList.add('hidden');
$('showSessionForm').onclick=()=>$('sessionForm').classList.toggle('hidden');$('cancelSession').onclick=()=>$('sessionForm').classList.add('hidden');
$('subjectCreate').onsubmit=async e=>{e.preventDefault();const f=new FormData(e.target);try{await api('/subjects',{method:'POST',body:JSON.stringify({name:f.get('name'),level:f.get('level'),progress:Number(f.get('progress')),targetHours:Number(f.get('targetHours'))})});e.target.reset();$('subjectForm').classList.add('hidden');toast('Subject added successfully');load()}catch(err){toast(err.message)}};
$('sessionCreate').onsubmit=async e=>{e.preventDefault();const f=new FormData(e.target);try{await api('/sessions',{method:'POST',body:JSON.stringify({subjectName:f.get('subjectName'),topic:f.get('topic'),minutes:Number(f.get('minutes')),notes:f.get('notes')})});e.target.reset();$('sessionForm').classList.add('hidden');toast('Study session saved');load()}catch(err){toast(err.message)}};
document.addEventListener('click',async e=>{const b=e.target.closest('[data-delete]');if(b&&confirm('Delete this subject?'))try{await api('/subjects/'+b.dataset.delete,{method:'DELETE'});toast('Subject deleted');load()}catch(err){toast(err.message)}});
// ---- AI chat: shared by the floating widget and the coach page ----
let chatHistory=[];
const fmt=t=>esc(t).replace(/\*\*(.+?)\*\*/g,'<b>$1</b>');
function addBubble(text,who,cls=''){document.querySelectorAll('.chat-feed').forEach(f=>{const b=document.createElement('div');b.className=('bubble '+who+' '+cls).trim();b.innerHTML=fmt(text);f.appendChild(b);f.scrollTop=f.scrollHeight})}
const clearTyping=()=>document.querySelectorAll('.typing').forEach(n=>n.remove());
async function askCoach(question){question=question.trim();if(!question)return;addBubble(question,'user');addBubble('Thinking…','bot','typing');
 try{const d=await api('/coach/ask',{method:'POST',body:JSON.stringify({question,history:chatHistory.slice(-10)})});chatHistory.push({role:'user',content:question},{role:'assistant',content:d.answer});clearTyping();addBubble(d.answer,'bot')}
 catch(e){clearTyping();addBubble('Sorry, I could not reach the coach: '+e.message,'bot')}}
document.querySelectorAll('.chat-form').forEach(f=>f.onsubmit=e=>{e.preventDefault();const i=f.querySelector('input');const q=i.value;i.value='';askCoach(q)});
document.querySelectorAll('.suggestion').forEach(b=>b.onclick=()=>askCoach(b.textContent));
$('fab').onclick=()=>$('chatWidget').classList.toggle('open');$('widgetClose').onclick=()=>$('chatWidget').classList.remove('open');
async function loadCoachStatus(){try{const s=await api('/coach/status');
 document.querySelectorAll('.ai-badge').forEach(n=>n.textContent=s.aiEnabled?'Claude AI online':'Local coach');
 document.querySelectorAll('.ai-note').forEach(n=>n.textContent=s.aiEnabled?'Powered by Claude ('+s.model+'). Answers use your subjects and study history.':'Local coach mode. Set the ANTHROPIC_API_KEY environment variable to enable full AI chat.')}catch(e){}}
loadCoachStatus();

// ---- Study scenes (calm backgrounds) and focus mode ----
function setScene(s){if(!['sky','forest','night','library'].includes(s))s='sky';document.body.dataset.scene=s;localStorage.setItem('learnlyScene',s);document.querySelectorAll('.sw').forEach(b=>b.classList.toggle('on',b.dataset.scene===s))}
document.querySelectorAll('.sw').forEach(b=>b.onclick=()=>setScene(b.dataset.scene));setScene(localStorage.getItem('learnlyScene')||'sky');
function setFocus(on){document.body.classList.toggle('focus',on);$('focusToggle').classList.toggle('on',on);$('focusToggle').textContent=on?'◉ Exit focus mode':'◉ Focus mode';localStorage.setItem('learnlyFocus',on?'1':'0')}
$('focusToggle').onclick=()=>setFocus(!document.body.classList.contains('focus'));setFocus(localStorage.getItem('learnlyFocus')==='1');

// ---- Charts (Chart.js) ----
const charts={};let subjectData=[];
const C={blue:'#397fc8',light:'#8fc1f2',palette:['#397fc8','#5fb3a1','#e3a857','#8e7bd6','#e07a8a','#6fb7e8','#9bb86a']};
const base={responsive:true,maintainAspectRatio:false,plugins:{legend:{display:false}}};
const grid={color:'#edf2f8'};
function mk(id,cfg){const el=$(id);if(!el)return;if(!window.Chart){el.parentElement.innerHTML='<p class="muted">Charts need an internet connection to load the chart library.</p>';return}
 if(charts[id])charts[id].destroy();charts[id]=new Chart(el,cfg)}
const empty=(id,on)=>{const el=$(id);if(el)el.parentElement.classList.toggle('is-empty',on)};
function drawWeek(id,a,type){const n=a.dailyMinutes.length;
 const ds=type==='line'?{borderColor:C.blue,backgroundColor:'#397fc82e',fill:true,tension:.35,pointBackgroundColor:C.blue,pointRadius:4}:{backgroundColor:a.dailyMinutes.map((v,i)=>i===n-1?C.blue:'#a9cdf2'),borderRadius:8};
 mk(id,{type,data:{labels:a.days,datasets:[{label:'Minutes',data:a.dailyMinutes,...ds}]},options:{...base,scales:{y:{beginAtZero:true,ticks:{precision:0},title:{display:true,text:'minutes'},grid},x:{grid:{display:false}}}}})}
function drawQuizChart(){const h=[...quizHistory].reverse();empty('chartQuiz',!h.length);
 mk('chartQuiz',{type:'line',data:{labels:h.map(x=>x.topic),datasets:[{label:'Score',data:h.map(x=>Math.round(x.score*100/x.total)),borderColor:'#5fb3a1',backgroundColor:'#5fb3a133',fill:true,tension:.3,pointRadius:5}]},options:{...base,scales:{y:{min:0,max:100,ticks:{callback:v=>v+'%'},grid},x:{grid:{display:false}}}}})}
async function loadAnalytics(){try{const a=await api('/analytics');
 $('weekTotal').textContent=a.weekMinutes+' min this week';
 $('streakText').textContent=a.streak>0?'🔥 '+a.streak+'-day streak. Keep it going!':'Log a session today to start a streak.';
 empty('chartWeekMini',!a.weekMinutes);empty('chartWeek',!a.weekMinutes);
 drawWeek('chartWeekMini',a,'bar');drawWeek('chartWeek',a,'line');
 empty('chartSubjectTime',!a.subjectNames.length);
 mk('chartSubjectTime',{type:'doughnut',data:{labels:a.subjectNames,datasets:[{data:a.subjectMinutes,backgroundColor:C.palette,borderWidth:2,borderColor:'#fff'}]},options:{responsive:true,maintainAspectRatio:false,cutout:'62%',plugins:{legend:{position:'bottom'}}}});
 empty('chartProgress',!subjectData.length);
 mk('chartProgress',{type:'bar',data:{labels:subjectData.map(s=>s.name),datasets:[{label:'Progress',data:subjectData.map(s=>s.progress),backgroundColor:C.light,borderRadius:8}]},options:{...base,indexAxis:'y',scales:{x:{min:0,max:100,ticks:{callback:v=>v+'%'},grid},y:{grid:{display:false}}}}});
 drawQuizChart()}catch(e){}}

load();

// Quiz module — subject and topic based advanced assessments
let activeQuiz=[];
let quizHistory=JSON.parse(localStorage.getItem('learnlyQuizHistory')||'[]');
async function loadQuizSubjects(){
 try{
  const subjects=await api('/quiz/subjects');
  $('quizSubject').innerHTML=subjects.map(s=>`<option value="${esc(s)}">${esc(s)}</option>`).join('');
  await loadQuizTopics();
 }catch(e){toast(e.message)}
}
async function loadQuizTopics(){
 const subject=$('quizSubject').value;
 if(!subject)return;
 try{
  const topics=await api('/quiz/topics?subject='+encodeURIComponent(subject));
  $('quizTopic').innerHTML=topics.map(t=>`<option value="${esc(t)}">${esc(t)}</option>`).join('');
  $('quizArea').innerHTML='<div class="quiz-empty"><div class="empty-icon">✎</div><h3>Ready when you are</h3><p>Choose a topic and start your advanced assessment.</p></div>';
 }catch(e){toast(e.message)}
}
$('quizSubject').addEventListener('change',loadQuizTopics);
$('startQuiz').onclick=async()=>{
 const subject=$('quizSubject').value,topic=$('quizTopic').value;
 if(!subject||!topic){toast('Please select a subject and topic');return}
 try{activeQuiz=await api('/quiz/questions?subject='+encodeURIComponent(subject)+'&topic='+encodeURIComponent(topic)+'&difficulty=Advanced');renderQuiz(subject,topic)}
 catch(e){toast(e.message)}
};
function renderQuiz(subject,topic){
 $('quizArea').innerHTML=`<form id="quizForm" class="quiz-form"><div class="quiz-top"><div><span class="assessment-kicker">ADVANCED ASSESSMENT</span><b>${esc(subject)} / ${esc(topic)}</b><p>${activeQuiz.length} questions · 1 mark each · Explanations included</p></div><span class="quiz-count">Single choice</span></div><div class="quiz-progress"><span id="quizProgress"></span></div>${activeQuiz.map((q,i)=>`<fieldset class="question"><legend><span class="question-number">${String(i+1).padStart(2,'0')}</span><span>${esc(q.question)}</span></legend><div class="answer-options">${q.options.map((o,k)=>`<label><input type="radio" name="q${i}" value="${k}" required><span class="option-letter">${String.fromCharCode(65+k)}</span><span>${esc(o)}</span></label>`).join('')}</div></fieldset>`).join('')}<div class="quiz-submit-row"><span class="muted">Review your selections before submitting.</span><button class="primary" type="submit">Submit assessment →</button></div></form>`;
 const form=$('quizForm');
 form.querySelectorAll('input[type=radio]').forEach(input=>input.addEventListener('change',()=>{
  const done=activeQuiz.filter((q,i)=>form.querySelector(`input[name="q${i}"]:checked`)).length;
  $('quizProgress').style.width=(done/activeQuiz.length*100)+'%';
 }));
 form.onsubmit=submitQuiz;
}
async function submitQuiz(e){
 e.preventDefault();
 const subject=$('quizSubject').value,topic=$('quizTopic').value;
 const answers=activeQuiz.map((q,i)=>Number(new FormData(e.target).get('q'+i)));
 try{
  const result=await api('/quiz/submit',{method:'POST',body:JSON.stringify({subject,topic,difficulty:'Advanced',answers})});
  quizHistory.unshift({subject:result.subject,topic:result.topic,score:result.score,total:result.total,at:new Date().toLocaleString()});
  quizHistory=quizHistory.slice(0,10);localStorage.setItem('learnlyQuizHistory',JSON.stringify(quizHistory));
  $('quizArea').innerHTML=`<div class="quiz-result"><div class="result-score">${result.percentage}%</div><h3>${result.score===result.total?'Excellent work — perfect score':result.score>=2?'Strong progress':'Keep building your understanding'}</h3><p>You scored ${result.score} out of ${result.total} in ${esc(result.subject)} · ${esc(result.topic)}.</p><div class="answer-review">${result.review.map((r,i)=>`<div class="review-item"><b>${String(i+1).padStart(2,'0')} · ${esc(r.question)}</b><p class="${r.correct?'right':'wrong'}">${r.correct?'✓ Your answer is correct':'✕ Correct answer: '+esc(r.correctAnswer)}</p><p class="explanation">${esc(r.explanation)}</p></div>`).join('')}</div><button class="primary" id="retryQuiz">Retake assessment</button></div>`;
  $('retryQuiz').onclick=()=>$('startQuiz').click();renderQuizHistory();drawQuizChart();toast('Assessment submitted');
 }catch(err){toast(err.message)}
}
function renderQuizHistory(){
 $('quizHistory').innerHTML=quizHistory.length?`<div class="section-head"><div><h3>Recent assessments</h3><p>Your latest quiz performance.</p></div></div>`+quizHistory.map(x=>`<div class="session-item"><div class="session-symbol">✓</div><div class="session-info"><b>${esc(x.subject)} · ${esc(x.topic)}</b><small>${esc(x.at)}</small></div><div class="session-time">${x.score}/${x.total}</div></div>`).join(''):'<p class="muted">Completed assessments will appear here.</p>';
}
loadQuizSubjects();renderQuizHistory();
drawQuizChart();
