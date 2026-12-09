package id.fnatyx.musemulti;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Picture;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.StatFs;
import android.provider.MediaStore;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

public abstract class BaseAccountActivity extends Activity {
    private static final long ACC_NOTIFY_COOLDOWN_MS = 300000;
    private static final String ACC_WATCH_JS = "(function(){var out={sig:'',conv:'',login:false,cmap:[]};try{var path=(location.pathname||'').toLowerCase();if(path.indexOf('login')>=0||path.indexOf('signin')>=0||path.indexOf('sign-in')>=0||path.indexOf('/auth')>=0||document.querySelector('input[type=\"password\"]')){return JSON.stringify(out);}out.login=true;function clean(s,n){return (s||'').replace(/\\s+/g,' ').trim().substring(0,n);}function nodig(s){return s.replace(/[0-9]/g,'');}var seen={},parts=[],first='';var links=document.querySelectorAll('a[href]');for(var i=0;i<links.length&&parts.length<6;i++){var a=links[i];var href=a.getAttribute('href')||'';var m=href.match(/\\/(chat|c|conversation|conversations)\\/([A-Za-z0-9\\-_]+)/);if(!m||seen[m[2]])continue;var txt=clean(a.innerText||a.textContent||'',140);if(!txt)continue;seen[m[2]]=1;parts.push(m[2]+'='+nodig(txt));out.cmap.push([m[2],nodig(txt)]);if(!first)first=txt;}var unread='';var cand=document.querySelectorAll('[aria-label],[title]');for(var j=0;j<cand.length;j++){var lab=((cand[j].getAttribute('aria-label')||'')+' '+(cand[j].getAttribute('title')||'')).toLowerCase();if(lab.indexOf('unread')>=0||lab.indexOf('belum dibaca')>=0){unread=clean(cand[j].getAttribute('aria-label')||cand[j].textContent||'unread',40);break;}}var tail='';try{var bt=document.body?(document.body.innerText||''):'';tail=nodig(clean(bt.substring(Math.max(0,bt.length-200)),200));}catch(e){}out.sig='T:'+(document.title||'')+'|U:'+unread+'|C:'+parts.join(';;')+'|Z:'+tail;out.conv=clean(first,90);}catch(e){}return JSON.stringify(out);})()";
    public static final String ACTION_BROADCAST_RUN = "id.fnatyx.musemulti.BROADCAST_RUN";
    public static final String ACTION_CLOSE_SLOT = "id.fnatyx.musemulti.CLOSE_SLOT";
    private static final int AVATAR_SCORE_MIN = 5;
    private static final String BC_PRELUDE = "var BC={visible:function(el){if(!el)return false;var r=el.getBoundingClientRect();if(r.width<40||r.height<10)return false;var st=window.getComputedStyle(el);return st.display!=='none'&&st.visibility!=='hidden';},composer:function(){var sels=['textarea[data-testid*=\"composer\" i]','textarea[placeholder*=\"pesan\" i]','textarea[placeholder*=\"message\" i]','textarea[placeholder*=\"tulis\" i]','textarea[placeholder*=\"tanya\" i]','textarea[placeholder*=\"ask\" i]','textarea[aria-label*=\"pesan\" i]','textarea[aria-label*=\"message\" i]','[contenteditable=\"true\"][data-testid*=\"composer\" i]','[contenteditable=\"true\"][role=\"textbox\"]','[contenteditable=\"true\"][aria-label*=\"pesan\" i]','[contenteditable=\"true\"][aria-label*=\"message\" i]'];for(var i=0;i<sels.length;i++){var els=document.querySelectorAll(sels[i]);for(var j=0;j<els.length;j++){if(BC.visible(els[j]))return els[j];}}var tas=document.querySelectorAll('textarea'),best=null,bestY=-1;for(var k=0;k<tas.length;k++){if(!BC.visible(tas[k]))continue;var y=tas[k].getBoundingClientRect().top;if(y>bestY){bestY=y;best=tas[k];}}if(best)return best;var ces=document.querySelectorAll('[contenteditable=\"true\"]');best=null;bestY=-1;for(var m=0;m<ces.length;m++){if(!BC.visible(ces[m]))continue;var y2=ces[m].getBoundingClientRect().top;if(y2>bestY){bestY=y2;best=ces[m];}}return best;},isLogin:function(){var p=(location.pathname||'').toLowerCase();if(p.indexOf('login')>=0||p.indexOf('signin')>=0||p.indexOf('sign-in')>=0||p.indexOf('/auth')>=0)return true;if(document.querySelector('input[type=\"password\"]'))return true;var nodes=document.querySelectorAll('a,button');for(var i=0;i<nodes.length;i++){var t=(nodes[i].textContent||'').trim().toLowerCase();if(t==='masuk'||t==='login'||t==='log in'||t==='sign in')return true;}return false;},text:function(el){if(!el)return '';return (el.value!==undefined&&el.value!==null)?el.value:(el.textContent||'');},sendState:function(comp){function visAny(b){if(!b)return false;var r=b.getBoundingClientRect();if(r.width<=0||r.height<=0)return false;var st=window.getComputedStyle(b);return st.display!=='none'&&st.visibility!=='hidden';}function lab(b){return ((b.getAttribute('aria-label')||'')+' '+(b.getAttribute('title')||'')+' '+(b.getAttribute('data-testid')||'')+' '+(b.textContent||'')).toLowerCase();}var scopes=[];if(comp){var f=comp.closest('form');if(f)scopes.push(f);var c=comp.parentElement;for(var i=0;i<6&&c;i++){scopes.push(c);c=c.parentElement;}}else scopes.push(document);var disabled=false;for(var s=0;s<scopes.length;s++){var btns=scopes[s].querySelectorAll('button,[role=\"button\"],input[type=\"submit\"]');for(var j=0;j<btns.length;j++){var l=lab(btns[j]);var labelled=(l.indexOf('send')>=0||l.indexOf('kirim')>=0)||btns[j].getAttribute('type')==='submit';if(!labelled||!visAny(btns[j]))continue;if(!btns[j].disabled&&btns[j].getAttribute('aria-disabled')!=='true')return 'enabled';disabled=true;}}return disabled?'disabled':'missing';},report:function(o){try{MultimuseBroadcast.onEvent(JSON.stringify(o));}catch(e){}}};";
    private static final String BC_DETECT_JS = BC_PRELUDE + "(function(){var out={step:'detect',state:'unknown',url:location.href};try{var c=BC.composer();if(c&&!c.disabled&&!c.readOnly&&c.getAttribute('aria-disabled')!=='true'){out.state='composer';}else if(BC.isLogin()){out.state='login';}}catch(e){out.err=''+e;}BC.report(out);})()";
    private static final int BC_DETECT_MAX_ATTEMPTS = 40;
    private static final String BC_INSERT_CHECK_JS = BC_PRELUDE + "(function(){var out={step:'insertcheck',ok:false};try{var el=BC.composer();var text=__TEXT__;function norm(x){return (x||'').replace(/\\s+/g,' ').trim();}out.ok=!!el&&norm(BC.text(el)).indexOf(norm(text))>=0;if(!out.ok)out.reason=el?'notapplied':'nocomposer';}catch(e){out.reason='error';out.err=''+e;}BC.report(out);})()";
    private static final String BC_INSERT_JS = BC_PRELUDE + "(function(){var out={step:'insert',ok:false};try{var el=BC.composer();if(!el){out.reason='nocomposer';BC.report(out);return;}var text=__TEXT__;el.focus();if(el.tagName==='TEXTAREA'||el.tagName==='INPUT'){var proto=el.tagName==='TEXTAREA'?window.HTMLTextAreaElement.prototype:window.HTMLInputElement.prototype;var desc=Object.getOwnPropertyDescriptor(proto,'value');if(desc&&desc.set){desc.set.call(el,text);}else{el.value=text;}try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:text}));}catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}el.dispatchEvent(new Event('change',{bubbles:true}));}else{var done=false;try{var sel=window.getSelection();var range=document.createRange();range.selectNodeContents(el);sel.removeAllRanges();sel.addRange(range);done=document.execCommand('insertText',false,text);}catch(e){}if(!done){el.textContent=text;try{el.dispatchEvent(new InputEvent('input',{bubbles:true,cancelable:true,inputType:'insertText',data:text}));}catch(e){el.dispatchEvent(new Event('input',{bubbles:true}));}}}var now=BC.text(el);function norm(x){return (x||'').replace(/\\s+/g,' ').trim();}out.ok=norm(now).indexOf(norm(text))>=0;if(!out.ok)out.reason='notapplied';}catch(e){out.reason='error';out.err=''+e;}BC.report(out);})()";
    private static final int BC_INSERT_MAX_ATTEMPTS = 8;
    private static final long BC_INSERT_RETRY_MS = 1500;
    private static final int BC_PHASE_IDLE = 0;
    private static final int BC_PHASE_DETECT = 1;
    private static final int BC_PHASE_INSERT = 2;
    private static final int BC_PHASE_SEND = 3;
    private static final int BC_PHASE_VERIFY = 4;
    private static final String BC_SEND_JS = BC_PRELUDE + "(function(){var out={step:'send',ok:false,via:null,clicked:false};try{var allowClick=__ALLOW_CLICK__;var needle=__NEEDLE__;var clickedBefore=__CLICKED_BEFORE__;var comp=BC.composer();function norm(x){return (x||'').replace(/\\s+/g,' ').trim();}if(clickedBefore&&(!comp||norm(BC.text(comp)).indexOf(norm(needle))<0)){out.ok=true;out.via='already';BC.report(out);return;}function vis(b){return BC.visible(b)&&!b.disabled&&b.getAttribute('aria-disabled')!=='true';}function lab(b){return ((b.getAttribute('aria-label')||'')+' '+(b.getAttribute('title')||'')+' '+(b.getAttribute('data-testid')||'')+' '+(b.textContent||'')).toLowerCase();}var scopes=[];if(comp){var f=comp.closest('form');if(f)scopes.push(f);var c=comp.parentElement;for(var i=0;i<5&&c;i++){scopes.push(c);c=c.parentElement;}}scopes.push(document);var btn=null,disabledSeen=false;for(var s=0;s<scopes.length&&!btn;s++){var btns=scopes[s].querySelectorAll('button,[role=\"button\"],input[type=\"submit\"]');for(var j=0;j<btns.length;j++){var l=lab(btns[j]);var labelled=(l.indexOf('send')>=0||l.indexOf('kirim')>=0)||btns[j].getAttribute('type')==='submit';if(!labelled)continue;if(vis(btns[j])){btn=btns[j];break;}if(comp&&s<scopes.length-1&&BC.visible(btns[j])){disabledSeen=true;}}}if(btn&&allowClick){btn.click();out.ok=true;out.clicked=true;out.via='button';BC.report(out);return;}if(btn){out.reason='stillready';BC.report(out);return;}if(disabledSeen){out.reason='notready';BC.report(out);return;}if(comp&&allowClick){comp.focus();var opts={key:'Enter',code:'Enter',keyCode:13,which:13,bubbles:true,cancelable:true};comp.dispatchEvent(new KeyboardEvent('keydown',opts));comp.dispatchEvent(new KeyboardEvent('keypress',opts));comp.dispatchEvent(new KeyboardEvent('keyup',opts));out.ok=true;out.clicked=true;out.via='enter';}else if(comp){out.reason='stillready';}else{out.reason='nocomposer';}}catch(e){out.reason='error';out.err=''+e;}BC.report(out);})()";
    private static final int BC_SEND_MAX_ATTEMPTS = 18;
    private static final long BC_SEND_POLL_MS = 1200;
    private static final long BC_TIMEOUT_MS = 105000;
    private static final String BC_VERIFY_JS = BC_PRELUDE + "(function(){var out={step:'verify',found:false,composerPresent:false,composerClear:false,composerTextGone:false,sendState:'missing',isLogin:false,url:location.href};try{var needle=__NEEDLE__;var clickedBefore=__CLICKED_BEFORE__;out.clickedBefore=!!clickedBefore;function norm(x){return (x||'').replace(/\\s+/g,' ').trim().toLowerCase();}var comp=BC.composer();var ct=comp?BC.text(comp):'';var nNeedle=norm(needle);out.composerPresent=!!comp;out.composerClear=!!comp&&norm(ct)==='';out.composerTextGone=!!comp&&(nNeedle===''||norm(ct).indexOf(nNeedle)<0);out.sendState=BC.sendState(comp);out.isLogin=BC.isLogin();if(nNeedle&&document.body){var parts=[];var walker=document.createTreeWalker(document.body,NodeFilter.SHOW_TEXT);var n;while(n=walker.nextNode()){if(comp&&(n.parentNode===comp||comp.contains(n)))continue;if(n.nodeValue)parts.push(n.nodeValue);}var hay=norm(parts.join(' '));var probes=[nNeedle,nNeedle.substring(0,80),nNeedle.substring(0,48)];for(var i=0;i<probes.length;i++){if(probes[i]&&hay.indexOf(probes[i])>=0){out.found=true;break;}}}}catch(e){out.err=''+e;}BC.report(out);})()";
    private static final int BC_VERIFY_MAX_ATTEMPTS = 35;
    private static final long BC_VERIFY_POLL_MS = 1000;
    private static final int BLOB_CHUNK_BYTES = 262144;
    private static final String BLOB_HOOK_JS = "(function(){try{if(window.__musenatixBlobHook){return;}window.__musenatixBlobHook=true;window.__musenatixBlobStash={};window.__musenatixBlobOrder=[];var orig=URL.createObjectURL.bind(URL);URL.createObjectURL=function(obj){var u=orig(obj);try{if(obj instanceof Blob){var stash=window.__musenatixBlobStash;var order=window.__musenatixBlobOrder;stash[u]=obj;order.push(u);while(order.length>6){var old=order.shift();if(old!==u){delete stash[old];}}}}catch(e){}return u;};}catch(e){}})()";
    private static final long BLOB_MAX_BYTES = 2000000000L;
    public static final String EXTRA_BROADCAST_HIDDEN = "id.fnatyx.musemulti.BROADCAST_HIDDEN";
    public static final String EXTRA_BROADCAST_JOB = "id.fnatyx.musemulti.BROADCAST_JOB";
    public static final String EXTRA_BROADCAST_MESSAGE = "id.fnatyx.musemulti.BROADCAST_MESSAGE";
    public static final String EXTRA_CLOSE_SLOT = "id.fnatyx.musemulti.CLOSE_SLOT_N";
    public static final String EXTRA_PROBE_RETURN = "id.fnatyx.musemulti.PROBE_RETURN";
    public static final String EXTRA_PROBE_USAGE = "id.fnatyx.musemulti.PROBE_USAGE";
    public static final String EXTRA_RESET = "id.fnatyx.musemulti.RESET_SLOT";
    private static final String HOME_URL = "https://muse.ai";
    private static final String PROBE_JS = "(function(){var out={avatar:null,score:0};try{var imgs=document.querySelectorAll('img');var best=null;var excl=['logo','mascot','jolly','brand'];for(var i=0;i<imgs.length;i++){var im=imgs[i];var src=im.currentSrc||im.src||'';if(!src)continue;if(src.indexOf('data:')===0&&src.length>400000)continue;var r=im.getBoundingClientRect();if(r.width<16||r.height<16||r.width>110||r.height>110)continue;var ratio=r.width/r.height;if(ratio<0.7||ratio>1.43)continue;var hint=(src.length>300?src.substring(0,300):src);hint=(' '+hint+' '+(im.alt||'')+' '+((typeof im.className==='string')?im.className:'')).toLowerCase();var bad=false;for(var e=0;e<excl.length;e++){if(hint.indexOf(excl[e])>=0){bad=true;break;}}if(bad)continue;var clickable=!!(im.closest&&im.closest('button,a,[role=\"button\"]'));var inHeader=!!(im.closest&&im.closest('header,nav'));var topRight=r.top<140&&r.left>window.innerWidth*0.5;var sc=0;if(topRight&&clickable)sc+=10;else if(topRight)sc+=4;if(hint.indexOf('avatar')>=0)sc+=5;if(hint.indexOf('profile')>=0)sc+=4;if(inHeader)sc+=2;if(clickable)sc+=1;if(sc>0&&(!best||sc>best.sc))best={u:src,sc:sc};}if(best){out.avatar=best.u;out.score=best.sc;}}catch(e){}try{MultimuseBridge.onProbe(JSON.stringify(out));}catch(e){}})()";
    private static final int REQ_FILE_CHOOSER = 1001;
    private static final int REQ_PERMISSIONS = 1002;
    private static final long SAVED_SUPPRESS_WINDOW_MS = 300000;
    private static final int SLOT_TOTAL = 10;
    private static final long USAGE_NAV_INTERVAL_MS = 1400;
    private static final String USAGE_NAV_JS = "(function(){var TICK=__TICK__;var W=window.innerWidth||0,H=window.innerHeight||0;function bodyText(){try{return document.body?(document.body.innerText||''):'';}catch(e){return '';}}var t=bodyText();var low=t.toLowerCase();var D={len:t.length,fS:t.indexOf('Settings')>=0?1:0,fG:t.indexOf('General')>=0?1:0,fU:t.indexOf('Usage')>=0?1:0,fP:t.indexOf('plan')>=0?1:0,fPct:t.indexOf('% used')>=0?1:0,tick:TICK};function ret(o){for(var k in D){o[k]=D[k];}return JSON.stringify(o);}function vis(el){if(!el)return false;var r=el.getBoundingClientRect();if(r.width<8||r.height<8)return false;var st=window.getComputedStyle(el);return st.display!=='none'&&st.visibility!=='hidden';}function clean(s,n){return (s||'').replace(/\\s+/g,' ').trim().substring(0,n);}if(TICK===1){var sv=[];var sels=document.querySelectorAll('button,a,[role=\"button\"]');for(var si=0;si<sels.length&&sv.length<80;si++){var se=sels[si];if(!vis(se))continue;var sr=se.getBoundingClientRect();sv.push('label=<'+clean(se.getAttribute('aria-label')||se.getAttribute('title')||'',40)+'> text=<'+clean(se.innerText||se.textContent||'',30)+'> rect=<'+Math.round(sr.left)+','+Math.round(sr.top)+','+Math.round(sr.width)+','+Math.round(sr.height)+'>');}D.survey=sv;}var hasU=low.indexOf('usage')>=0&&(low.indexOf(' plan')>=0||low.indexOf('weekly limit resets on')>=0||low.indexOf('additional tokens')>=0||low.indexOf('% used')>=0);if(hasU){return ret({state:'found',url:location.href,text:t.substring(0,24000)});}function clickEl(el){var target=el;for(var up=0;up<5&&target;up++){var tag=target.tagName;if(tag==='BUTTON'||tag==='A'||target.getAttribute('role')==='button'||target.getAttribute('role')==='menuitem')break;target=target.parentElement;}try{(target||el).click();}catch(e){try{el.click();}catch(e2){}}}function clickRow(word){var els=document.querySelectorAll('a,button,[role=\"button\"],[role=\"menuitem\"],[role=\"tab\"],[role=\"link\"],li,div,span');var best=null,bestArea=1e18;for(var i=0;i<els.length;i++){var el=els[i];if(!vis(el))continue;var s=(el.textContent||'').trim().toLowerCase();if(s!==word)continue;var r=el.getBoundingClientRect();var area=r.width*r.height;if(area<bestArea){bestArea=area;best=el;}}if(!best)return false;clickEl(best);return true;}function findDialog(){var ds=document.querySelectorAll('[role=\"dialog\"],[role=\"alertdialog\"],dialog[open]');for(var i=0;i<ds.length;i++){if(vis(ds[i]))return ds[i];}var all=document.querySelectorAll('div,section,aside');var best=null;for(var j=0;j<all.length;j++){var el=all[j];if(!vis(el))continue;if(window.getComputedStyle(el).position!=='fixed')continue;var r=el.getBoundingClientRect();if(r.width>=W*0.5&&r.height>=H*0.25&&(r.width*r.height)<(W*H)*0.98&&(el.textContent||'').trim().length>0)best=el;}return best;}function dialogHeading(dlg){var hs=dlg.querySelectorAll('h1,h2,h3,[role=\"heading\"]');for(var i=0;i<hs.length;i++){var h=clean(hs[i].textContent||'',30);if(h)return h;}return clean((dlg.innerText||'').split('\\n')[0]||'',30);}function dismissDialog(dlg,hd){var cs=dlg.querySelectorAll('button,a,[role=\"button\"]');for(var i=0;i<cs.length;i++){var c=cs[i];if(!vis(c))continue;var lab=(c.getAttribute('aria-label')||'')+' '+(c.getAttribute('title')||'');var txt=(c.textContent||'').trim();if(/close|tutup/i.test(lab)||txt==='×'||txt==='✕'||txt==='✖'){window.__mmEsc=null;clickEl(c);return 'closebtn';}}if(window.__mmEsc!==hd){window.__mmEsc=hd;try{var ev=new KeyboardEvent('keydown',{key:'Escape',code:'Escape',keyCode:27,which:27,bubbles:true,cancelable:true});document.dispatchEvent(ev);window.dispatchEvent(ev);}catch(e){}return 'escape';}var dr=dlg.getBoundingClientRect();var px,py;if(dr.left<=4){px=Math.round(W*0.95);py=Math.round(H*0.50);}else if(dr.bottom>=H-4){px=Math.round(W*0.50);py=Math.round(H*0.04);}else if(dr.right>=W-4){px=Math.round(W*0.05);py=Math.round(H*0.50);}else{px=Math.round(W*0.50);py=Math.round(H*0.04);}var pt=null;try{pt=document.elementFromPoint(px,py);}catch(e){}if(pt){try{pt.click();}catch(e){}}window.__mmEsc=null;return 'scrim';}var hasAnchor=t.indexOf('Settings')>=0||t.indexOf('General')>=0||t.indexOf('Usage')>=0;if(!hasAnchor){var dlg=findDialog();if(dlg){var hd=dialogHeading(dlg);var dm=dismissDialog(dlg,hd);return ret({state:'acted',what:'closedialog',dlg:hd,dm:dm,url:location.href});}}if(clickRow('general')){return ret({state:'acted',what:'general',url:location.href});}if(clickRow('settings')){return ret({state:'acted',what:'settings',url:location.href});}function menuByBottomNav(){var els=document.querySelectorAll('button,a,[role=\"button\"],[role=\"tab\"],div,span');var cands=[];for(var i=0;i<els.length;i++){var el=els[i];if(!vis(el))continue;var r=el.getBoundingClientRect();if(r.bottom<H*0.90)continue;if(r.width>W*0.22||r.height>H*0.10)continue;cands.push({el:el,r:r});}if(!cands.length)return null;var maxB=-1;for(var j=0;j<cands.length;j++){if(cands[j].r.bottom>maxB)maxB=cands[j].r.bottom;}var best=null,bestLeft=-1,bestW=-1;for(var k=0;k<cands.length;k++){var c=cands[k];if(c.r.bottom<maxB-16)continue;if(c.r.left>bestLeft||(c.r.left===bestLeft&&c.r.width>bestW)){best=c;bestLeft=c.r.left;bestW=c.r.width;}}if(!best)return null;var d='label=<'+clean(best.el.getAttribute('aria-label')||best.el.getAttribute('title')||'',40)+'> text=<'+clean(best.el.innerText||best.el.textContent||'',30)+'> rect=<'+Math.round(best.r.left)+','+Math.round(best.r.top)+','+Math.round(best.r.width)+','+Math.round(best.r.height)+'>';clickEl(best.el);return d;}function menuByLabel(){var els=document.querySelectorAll('button,a,[role=\"button\"]');for(var i=0;i<els.length;i++){var el=els[i];if(!vis(el))continue;var lab=(el.getAttribute('aria-label')||'')+' '+(el.getAttribute('title')||'');if(/menu|tabs|navigasi|navigation/i.test(lab)){clickEl(el);return true;}}return false;}function menuByHeader(){var els=document.querySelectorAll('button,[role=\"button\"]');var best=null,bestLeft=1e18;for(var i=0;i<els.length;i++){var el=els[i];if(!vis(el))continue;var r=el.getBoundingClientRect();if(r.top<H*0.15&&r.left<bestLeft){bestLeft=r.left;best=el;}}if(best){clickEl(best);return true;}return false;}function menuByZone(){var els=document.querySelectorAll('button,[role=\"button\"]');var cands=[];for(var j=0;j<els.length;j++){var b=els[j];if(!vis(b))continue;var rb=b.getBoundingClientRect();if(rb.bottom>H*0.70&&rb.left<W*0.35){cands.push({el:b,left:rb.left});}}cands.sort(function(x,y){return x.left-y.left;});if(cands.length){var idx=TICK%cands.length;clickEl(cands[idx].el);return idx;}return -1;}var bn=menuByBottomNav();if(bn){return ret({state:'acted',what:'menubottomnav',mel:bn,url:location.href});}if(menuByLabel()){return ret({state:'acted',what:'menulabel',url:location.href});}if(menuByHeader()){return ret({state:'acted',what:'menuheader',url:location.href});}var zi=menuByZone();if(zi>=0){return ret({state:'acted',what:'menuzone'+zi,url:location.href});}return ret({state:'idle',url:location.href});})()";
    private static final int USAGE_NAV_MAX_TICKS = 25;
    private static final long USAGE_STALE_MS = 1800000;
    private static final long USAGE_TIMEOUT_MS = 60000;
    private static final String USER_AGENT = "Mozilla/5.0 (Linux; Android 15; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.6834.83 Mobile Safari/537.36";
    private static final int WARM_CAP = 3;
    private static final long WARM_HEARTBEAT_MS = 40000;
    private static boolean sSuffixConfigured = false;
    private boolean accForeground;
    private long accLastNotifyAt;
    private boolean bcActive;
    private boolean bcBackground;
    private int bcDetectAttempts;
    private boolean bcFinished;
    private int bcInsertAttempts;
    private long bcJobId;
    private long bcLastSendClickAt;
    private String bcMessage;
    private View bcOverlay;
    private TextView bcProgressText;
    private int bcSendAttempts;
    private int bcSendClicks;
    private String bcStartUrl;
    private int bcVerifyAttempts;
    private int bcVerifyClearStreak;
    private int bcVerifyFoundStreak;
    private int bcVerifySettledStreak;
    private int bestAvatarScore;
    private String bestAvatarUrl;
    private boolean closeReceiverRegistered;
    private ValueCallback<Uri[]> fileCallback;
    private boolean mainPausedForSync;
    private Bundle mainSavedState;
    private boolean mainStarted;
    private PermissionRequest pendingPermissionRequest;
    private WebView popupWebView;
    private String probeFailReason;
    private UsageParser.Result probeLastResult;
    private String probeLastText;
    private StringBuilder probeLogBuf;
    private boolean resetLaunch;
    private FrameLayout root;
    private View syncOverlay;
    private boolean usageForced;
    private int usageNavTicks;
    private boolean usageReturn;
    private boolean usageRunning;
    private boolean usageSkipped;
    private boolean usageStarted;
    private boolean usageTicking;
    private WebView usageView;
    private WebView webView;
    private final Handler bcHandler = new Handler(Looper.getMainLooper());
    private int bcPhase = BC_PHASE_IDLE;
    private String bcLastSendReason = "";
    private final Runnable bcOverlayTick = new Runnable() {
        @Override
        public void run() {
            if (BaseAccountActivity.this.bcOverlay == null) {
                return;
            }
            int[] progress = BroadcastStore.readProgress(BaseAccountActivity.this, BaseAccountActivity.this.bcJobId);
            if (progress != null && BaseAccountActivity.this.bcProgressText != null) {
                BaseAccountActivity.this.bcProgressText.setText(Lang.tr(BaseAccountActivity.this, progress[0] + " dari " + progress[1] + " terkirim"));
            }
            if (BaseAccountActivity.this.accForeground) {
                BroadcastStore.writePresence(BaseAccountActivity.this, BaseAccountActivity.this.bcJobId);
            }
            BaseAccountActivity.this.bcHandler.postDelayed(this, 500L);
        }
    };
    private final Runnable bcTimeoutRunnable = () -> {
        String reason = (this.bcPhase == BC_PHASE_SEND || this.bcPhase == BC_PHASE_VERIFY)
                ? "timeout sesudah kirim, tidak diulang agar tidak dobel"
                : "timeout sebelum kirim";
        bcFail(reason);
    };
    private final Runnable bcDetectTick = new Runnable() {
        @Override
        public void run() {
            if (!BaseAccountActivity.this.bcActive || BaseAccountActivity.this.bcFinished || BaseAccountActivity.this.bcPhase != BC_PHASE_DETECT) {
                return;
            }
            if (++BaseAccountActivity.this.bcDetectAttempts > BC_DETECT_MAX_ATTEMPTS) {
                BaseAccountActivity.this.bcFail("halaman/composer tidak siap");
            } else {
                BaseAccountActivity.this.evalBc(BC_DETECT_JS);
                BaseAccountActivity.this.bcHandler.postDelayed(this, 900L);
            }
        }
    };
    private final Runnable bcSendTick = new Runnable() {
        @Override
        public void run() {
            if (!BaseAccountActivity.this.bcActive || BaseAccountActivity.this.bcFinished || BaseAccountActivity.this.bcPhase != BC_PHASE_SEND) {
                return;
            }
            if (++BaseAccountActivity.this.bcSendAttempts <= BC_SEND_MAX_ATTEMPTS) {
                BaseAccountActivity.this.evalBc(BaseAccountActivity.this.bcSendJs());
                BaseAccountActivity.this.bcHandler.postDelayed(this, BC_SEND_POLL_MS);
                return;
            }
            BaseAccountActivity.this.bcFail(!BaseAccountActivity.this.bcLastSendReason.isEmpty() ? BaseAccountActivity.this.bcLastSendReason : "tombol kirim tidak aktif");
        }
    };
    private final Runnable bcVerifyTick = new Runnable() {
        @Override
        public void run() {
            if (!BaseAccountActivity.this.bcActive || BaseAccountActivity.this.bcFinished || BaseAccountActivity.this.bcPhase != BC_PHASE_VERIFY) {
                return;
            }
            if (++BaseAccountActivity.this.bcVerifyAttempts > BC_VERIFY_MAX_ATTEMPTS) {
                BaseAccountActivity.this.bcFail("terkirim belum terverifikasi, tidak diulang agar tidak dobel");
            } else {
                BaseAccountActivity.this.evalBc(BaseAccountActivity.this.bcVerifyJs());
                BaseAccountActivity.this.bcHandler.postDelayed(this, BC_VERIFY_POLL_MS);
            }
        }
    };
    private final Runnable warmTick = new Runnable() {
        @Override
        public void run() {
            SlotStore.touchWarm(BaseAccountActivity.this, BaseAccountActivity.this.accountNumber());
            BaseAccountActivity.this.bcHandler.postDelayed(this, WARM_HEARTBEAT_MS);
        }
    };
    private final Runnable accWatchTick = new Runnable() {
        @Override
        public void run() {
            BaseAccountActivity.this.accWatchProbe(false);
            BaseAccountActivity.this.bcHandler.postDelayed(this, BaseAccountActivity.this.accForeground ? 60000L : 90000L);
        }
    };
    private final BroadcastReceiver closeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int slot = intent.getIntExtra(EXTRA_CLOSE_SLOT, -1);
            if (ACTION_BROADCAST_RUN.equals(intent.getAction())) {
                if (slot == BaseAccountActivity.this.accountNumber() && BaseAccountActivity.this.webView != null && !BaseAccountActivity.this.isFinishing()) {
                    long jobId = intent.getLongExtra(EXTRA_BROADCAST_JOB, 0L);
                    if (BroadcastService.isActiveJob(context, jobId)) {
                        if (!BaseAccountActivity.this.bcActive || BaseAccountActivity.this.bcFinished) {
                            BaseAccountActivity.this.bcBackground = true;
                            BaseAccountActivity.this.bcJobId = jobId;
                            BaseAccountActivity.this.showBcOverlay();
                        }
                        BroadcastStore.writeAck(context, jobId, BaseAccountActivity.this.accountNumber());
                    }
                }
                return;
            }
            if (slot == 0 || slot == BaseAccountActivity.this.accountNumber()) {
                BaseAccountActivity.this.finish();
            }
        }
    };
    private final Map<String, BlobTransfer> blobTransfers = new ConcurrentHashMap<>();
    private final Map<String, Long> recentSavedDownloads = new ConcurrentHashMap<>();
    private final Runnable usageTimeoutRunnable = () -> {
        this.probeFailReason = "timeout (60s habis)";
        finishUsageProbe(false);
    };
    private final Runnable usageNavTick = new Runnable() {
        @Override
        public void run() {
            if (!BaseAccountActivity.this.usageRunning || BaseAccountActivity.this.usageView == null) {
                BaseAccountActivity.this.usageTicking = false;
                return;
            }
            if (++BaseAccountActivity.this.usageNavTicks > USAGE_NAV_MAX_TICKS) {
                BaseAccountActivity.this.probeFailReason = "batas langkah (25 poll) tercapai";
                BaseAccountActivity.this.finishUsageProbe(false);
                return;
            }
            BaseAccountActivity.this.bcHandler.postDelayed(this, USAGE_NAV_INTERVAL_MS);
            try {
                String js = USAGE_NAV_JS.replace("__TICK__", String.valueOf(BaseAccountActivity.this.usageNavTicks));
                BaseAccountActivity.this.usageView.evaluateJavascript(js, BaseAccountActivity.this::onUsageNavResult);
            } catch (Exception e) {
            }
        }
    };

    protected abstract int accountNumber();

    static void requestCloseSlot(Context context, int i) {
        Intent intent = new Intent(ACTION_CLOSE_SLOT);
        intent.putExtra(EXTRA_CLOSE_SLOT, i);
        intent.setPackage(context.getPackageName());
        context.sendBroadcast(intent);
    }

    @Override
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(AppTheme.pinnedContext(context));
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        boolean isReset = getIntent().getBooleanExtra(EXTRA_RESET, false);
        this.bcBackground = getIntent().getBooleanExtra(EXTRA_BROADCAST_HIDDEN, false);
        if (this.bcBackground) {
            overridePendingTransition(0, 0);
            this.bcJobId = getIntent().getLongExtra(EXTRA_BROADCAST_JOB, 0L);
        }
        if (!sSuffixConfigured) {
            WebView.setDataDirectorySuffix("acc" + accountNumber());
            sSuffixConfigured = true;
            if (isReset) {
                wipeDataDirectory();
                SlotStore.clear(this, accountNumber());
            }
        }
        if (!this.bcBackground) {
            SlotStore.markOpened(this, accountNumber());
        }
        if (bundle == null && !isReset && !this.bcBackground) {
            SlotStore.recordOpen(this, accountNumber());
        }
        SlotStore.markWarmStart(this, accountNumber());
        this.bcHandler.postDelayed(this.warmTick, WARM_HEARTBEAT_MS);
        this.bcHandler.postDelayed(this.accWatchTick, 20000L);
        registerCloseReceiver();
        if (SlotStore.hasAvatar(this, accountNumber())) {
            SlotStore.markHasAccount(this, accountNumber());
        }
        this.root = new FrameLayout(this);
        if (this.bcBackground) {
            getWindow().setBackgroundDrawable(new AuroraBackground(AppTheme.of(this), true));
            this.root.setBackground(new AuroraBackground(AppTheme.of(this), true));
        } else {
            this.root.setBackgroundColor(AppTheme.of(this).bg);
        }
        setContentView(this.root);
        AppTheme.applyChrome(this);
        AppTheme.applyHighRefresh(getWindow());
        if (this.bcBackground) {
            showBcOverlay();
        }
        this.webView = new WebView(this);
        this.webView.setBackgroundColor(AppTheme.of(this).bg);
        this.root.addView(this.webView, 0, new FrameLayout.LayoutParams(-1, -1));
        configureWebView(this.webView, false);
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(this.webView, true);
        this.resetLaunch = isReset;
        this.mainSavedState = bundle;
        Intent intent = getIntent();
        String bcMsg = intent.getStringExtra(EXTRA_BROADCAST_MESSAGE);
        boolean hasBc = bcMsg != null && !bcMsg.isEmpty();
        boolean forceProbe = intent.getBooleanExtra(EXTRA_PROBE_USAGE, false);
        boolean runProbeNow = false;
        if (forceProbe) {
            this.usageForced = true;
            this.usageReturn = intent.getBooleanExtra(EXTRA_PROBE_RETURN, false);
            this.usageStarted = true;
            runProbeNow = true;
        } else if (!isReset && !hasBc && (SlotStore.hasAccount(this, accountNumber()) || SlotStore.hasAvatar(this, accountNumber()))) {
            SlotStore.Usage usage = SlotStore.readUsage(this, accountNumber());
            if (usage == null || System.currentTimeMillis() - usage.at >= USAGE_STALE_MS) {
                this.usageStarted = true;
                runProbeNow = true;
            }
        }
        if (hasBc) {
            this.usageStarted = true;
        }
        if (!forceProbe && !hasBc && !isReset) {
            enforceWarmCap();
        }
        if (runProbeNow) {
            final boolean forced = this.usageForced;
            this.bcHandler.postDelayed(() -> startUsageProbe(forced), 300L);
        } else {
            startMainWebView();
        }
        startBroadcast(intent);
    }

    private void showBcOverlay() {
        if (this.root == null) {
            return;
        }
        if (this.bcOverlay != null) {
            this.bcOverlay.bringToFront();
            return;
        }
        AppTheme appTheme = AppTheme.of(this);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setBackground(new AuroraBackground(appTheme, true));
        linearLayout.setClickable(true);
        linearLayout.setFocusable(true);
        LoadingMark loadingMark = new LoadingMark(this);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(dp(84), dp(84));
        lp1.gravity = 1;
        loadingMark.setLayoutParams(lp1);
        linearLayout.addView(loadingMark);
        TextView title = new TextView(this);
        title.setText(Lang.tr(this, "Mengirim…"));
        title.setTextColor(appTheme.textPrimary);
        title.setTextSize(19.0f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(17);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
        lp2.topMargin = dp(22);
        lp2.gravity = 1;
        title.setLayoutParams(lp2);
        linearLayout.addView(title);
        this.bcProgressText = new TextView(this);
        this.bcProgressText.setTextColor(appTheme.textMuted);
        this.bcProgressText.setTextSize(14.5f);
        this.bcProgressText.setGravity(17);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-2, -2);
        lp3.topMargin = dp(8);
        lp3.gravity = 1;
        this.bcProgressText.setLayoutParams(lp3);
        linearLayout.addView(this.bcProgressText);
        int[] progress = BroadcastStore.readProgress(this, this.bcJobId);
        if (progress != null) {
            this.bcProgressText.setText(Lang.tr(this, progress[0] + " dari " + progress[1] + " terkirim"));
        }
        this.root.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        this.bcOverlay = linearLayout;
        this.bcHandler.removeCallbacks(this.bcOverlayTick);
        this.bcHandler.post(this.bcOverlayTick);
        try {
            ActivityManager am = (ActivityManager) getSystemService("activity");
            if (am != null) {
                for (ActivityManager.AppTask task : am.getAppTasks()) {
                    task.setExcludeFromRecents(true);
                }
            }
        } catch (Exception e) {
        }
    }

    private void hideBcOverlay() {
        this.bcHandler.removeCallbacks(this.bcOverlayTick);
        if (this.bcOverlay != null && this.root != null) {
            this.root.removeView(this.bcOverlay);
        }
        this.bcOverlay = null;
        this.bcProgressText = null;
        try {
            ActivityManager am = (ActivityManager) getSystemService("activity");
            if (am != null) {
                for (ActivityManager.AppTask task : am.getAppTasks()) {
                    task.setExcludeFromRecents(false);
                }
            }
        } catch (Exception e) {
        }
    }

    private void startMainWebView() {
        if (this.mainStarted || this.webView == null) {
            return;
        }
        this.mainStarted = true;
        if (this.resetLaunch) {
            clearWebStorage();
            this.webView.loadUrl(HOME_URL);
        } else if (this.mainSavedState == null) {
            this.webView.loadUrl(HOME_URL);
        } else {
            this.webView.restoreState(this.mainSavedState);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        boolean isSpecial = intent.getBooleanExtra(EXTRA_RESET, false)
                || intent.hasExtra(EXTRA_BROADCAST_MESSAGE)
                || intent.getBooleanExtra(EXTRA_PROBE_USAGE, false);
        if (!isSpecial) {
            SlotStore.markOpened(this, accountNumber());
            SlotStore.recordOpen(this, accountNumber());
        }
        if (intent.getBooleanExtra(EXTRA_RESET, false) && this.webView != null) {
            this.mainStarted = true;
            clearWebStorage();
            this.webView.loadUrl(HOME_URL);
        }
        if (intent.hasExtra(EXTRA_BROADCAST_MESSAGE) && this.webView != null) {
            this.bcBackground = intent.getBooleanExtra(EXTRA_BROADCAST_HIDDEN, false);
            if (this.bcBackground) {
                this.bcJobId = intent.getLongExtra(EXTRA_BROADCAST_JOB, 0L);
                showBcOverlay();
                overridePendingTransition(0, 0);
            }
            this.webView.loadUrl(HOME_URL);
            startBroadcast(intent);
        } else {
            this.bcBackground = false;
            hideBcOverlay();
        }
        if (intent.getBooleanExtra(EXTRA_PROBE_USAGE, false)) {
            this.usageForced = true;
            this.usageReturn = intent.getBooleanExtra(EXTRA_PROBE_RETURN, false);
            this.usageStarted = true;
            startUsageProbe(true);
        }
    }

    private void registerCloseReceiver() {
        if (this.closeReceiverRegistered) {
            return;
        }
        IntentFilter intentFilter = new IntentFilter(ACTION_CLOSE_SLOT);
        intentFilter.addAction(ACTION_BROADCAST_RUN);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(this.closeReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(this.closeReceiver, intentFilter);
        }
        this.closeReceiverRegistered = true;
    }

    private void enforceWarmCap() {
        List<Integer> warm = SlotStore.warmSlots(this, SLOT_TOTAL);
        int excess = warm.size() - WARM_CAP;
        if (excess <= 0) {
            return;
        }
        ArrayList<Integer> others = new ArrayList<>();
        for (Integer s : warm) {
            if (s != accountNumber()) {
                others.add(s);
            }
        }
        others.sort(Comparator.comparingLong(s -> SlotStore.warmSince(this, s)));
        for (int i = 0; i < excess && i < others.size(); i++) {
            requestCloseSlot(this, others.get(i));
        }
    }

    private void configureWebView(final WebView webView, boolean isPopup) {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        settings.setSafeBrowsingEnabled(true);
        settings.setBuiltInZoomControls(false);
        settings.setUserAgentString(USER_AGENT);
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        if (!isPopup) {
            settings.setOffscreenPreRaster(true);
        }
        setRendererPriority(webView, true);
        if (Build.VERSION.SDK_INT >= 35) {
            try {
                webView.setRequestedFrameRate(-4.0f);
            } catch (Exception e) {
            }
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.addJavascriptInterface(new AvatarBridge(this), "MultimuseBridge");
        webView.addJavascriptInterface(new BroadcastBridge(this), "MultimuseBroadcast");
        webView.addJavascriptInterface(new BlobBridge(this), "MultimuseBlob");
        webView.setWebViewClient(new AccountWebViewClient());
        webView.setWebChromeClient(new AccountChromeClient(isPopup));
        webView.setDownloadListener((url, ua, cd, mime, len) -> startDownload(webView, url, ua, cd, mime, len));
    }

    private void setRendererPriority(WebView webView, boolean important) {
        if (webView == null) return;
        try {
            webView.setRendererPriorityPolicy(important ? WebView.RENDERER_PRIORITY_IMPORTANT : WebView.RENDERER_PRIORITY_WAIVED, true);
        } catch (Exception e) {
        }
    }

    private class AccountWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest request) {
            return handleUrl(request.getUrl());
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView webView, String url) {
            return handleUrl(Uri.parse(url));
        }

        @Override
        public void onPageFinished(final WebView wv, String url) {
            super.onPageFinished(wv, url);
            injectBlobHook(wv);
            if (url != null && url.contains("muse.ai")) {
                checkSessionCookie();
                runProbe(wv);
                if (!SlotStore.hasAvatar(BaseAccountActivity.this, accountNumber())) {
                    wv.postDelayed(() -> runProbe(wv), 2500L);
                }
                maybeStartUsageProbe();
                if (wv == BaseAccountActivity.this.webView) {
                    wv.postDelayed(() -> accWatchProbe(false), 4000L);
                }
            }
        }
    }

    private class AccountChromeClient extends WebChromeClient {
        private final boolean isPopup;

        AccountChromeClient(boolean isPopup) {
            this.isPopup = isPopup;
        }

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
            if (this.isPopup || BaseAccountActivity.this.popupWebView != null) {
                return false;
            }
            WebView popup = new WebView(BaseAccountActivity.this);
            popup.setBackgroundColor(AppTheme.of(BaseAccountActivity.this).bg);
            BaseAccountActivity.this.root.addView(popup, new FrameLayout.LayoutParams(-1, -1));
            BaseAccountActivity.this.configureWebView(popup, true);
            BaseAccountActivity.this.popupWebView = popup;
            ((WebView.WebViewTransport) resultMsg.obj).setWebView(popup);
            resultMsg.sendToTarget();
            return true;
        }

        @Override
        public void onCloseWindow(WebView window) {
            if (window == BaseAccountActivity.this.popupWebView) {
                closePopup();
            }
        }

        @Override
        public boolean onShowFileChooser(WebView wv, ValueCallback<Uri[]> cb, WebChromeClient.FileChooserParams params) {
            if (BaseAccountActivity.this.fileCallback != null) {
                BaseAccountActivity.this.fileCallback.onReceiveValue(null);
                BaseAccountActivity.this.fileCallback = null;
            }
            BaseAccountActivity.this.fileCallback = cb;
            try {
                BaseAccountActivity.this.startActivityForResult(params.createIntent(), REQ_FILE_CHOOSER);
                return true;
            } catch (ActivityNotFoundException e) {
                BaseAccountActivity.this.fileCallback = null;
                return false;
            }
        }

        @Override
        public void onPermissionRequest(PermissionRequest request) {
            handlePermissionRequest(request);
        }
    }

    private void closePopup() {
        if (this.popupWebView != null) {
            this.root.removeView(this.popupWebView);
            this.popupWebView.destroy();
            this.popupWebView = null;
        }
    }

    private static class BlobTransfer {
        int chunks;
        boolean dead;
        final String fileName;
        final String logUrl;
        final String mimeType;
        final FileOutputStream out;
        final File temp;
        final long total;
        long written;

        BlobTransfer(String fileName, String mimeType, long total, File temp, FileOutputStream out, String logUrl) {
            this.fileName = fileName;
            this.mimeType = mimeType;
            this.total = total;
            this.temp = temp;
            this.out = out;
            this.logUrl = logUrl;
        }
    }

    private void noteDownloadSaved(String fileName) {
        if (fileName != null && !fileName.isEmpty()) {
            this.recentSavedDownloads.put(fileName, System.currentTimeMillis());
        }
    }

    private boolean savedRecently(String fileName) {
        if (fileName == null) return false;
        Long ts = this.recentSavedDownloads.get(fileName);
        return ts != null && System.currentTimeMillis() - ts <= SAVED_SUPPRESS_WINDOW_MS;
    }

    private String failureHasil(boolean dup, String detail) {
        if (dup) {
            return "DIABAIKAN — duplikat, berkas bernama sama sudah tersimpan barusan; sebab percobaan ini: " + detail;
        }
        return "GAGAL — " + detail;
    }

    private void injectBlobHook(WebView webView) {
        try {
            webView.evaluateJavascript(BLOB_HOOK_JS, null);
        } catch (Exception e) {
        }
    }

    private void startDownload(WebView webView, String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
        if (url != null && url.startsWith("blob:")) {
            startBlobDownload(webView, url, contentDisposition, mimeType);
            return;
        }
        if (url != null && url.startsWith("data:")) {
            startDataDownload(url, contentDisposition, mimeType);
            return;
        }
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            StringBuilder sb = new StringBuilder();
            sb.append("Jalur: tidak dikenal\n");
            sb.append("URL: ").append(DownloadLog.urlForLog(url)).append('\n');
            String fname = url == null ? "unduhan" : sanitizeFileName(URLUtil.guessFileName(url, contentDisposition, mimeType));
            String m = (mimeType == null || mimeType.isEmpty()) ? "-" : mimeType;
            sb.append("Berkas: ").append(fname).append(" · MIME: ").append(m).append('\n');
            sb.append("Hasil: GAGAL — skema URL tidak didukung untuk unduhan");
            DownloadLog.record(this, accountNumber(), sb.toString());
            Toast.makeText(this, Lang.tr(this, "Unduhan gagal dimulai"), Toast.LENGTH_SHORT).show();
            return;
        }
        startHttpDownload(webView, url, userAgent, contentDisposition, mimeType, contentLength);
    }

    private void startHttpDownload(WebView webView, final String urlStr, String ua, String contentDisposition, final String mimeType, final long contentLength) {
        final String referer = webView != null ? webView.getUrl() : null;
        final String finalUa = (ua == null || ua.isEmpty()) ? USER_AGENT : ua;
        final String initialFileName = sanitizeFileName(URLUtil.guessFileName(urlStr, contentDisposition, mimeType));
        toastOnMain("Mengunduh " + initialFileName);
        new Thread(() -> runHttpDownload(urlStr, initialFileName, mimeType, contentLength, finalUa, referer), "http-download").start();
    }

    private void runHttpDownload(String urlStr, String initialFileName, String initialMime, long reportedLen, String ua, String referer) {
        String logUrl = DownloadLog.urlForLog(urlStr);
        String fileName = initialFileName;
        String mime = initialMime == null ? "" : initialMime;
        long totalReported = reportedLen;
        long written = 0L;
        int redirects = 0;
        int responseCode = -1;
        String error = null;
        File tempFile = null;
        HttpURLConnection conn = null;

        try {
            tempFile = File.createTempFile("httpdl-", ".part", getCacheDir());
            String currentUrl = urlStr;
            while (true) {
                conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(60000);
                conn.setRequestProperty("User-Agent", ua);
                String cookie = CookieManager.getInstance().getCookie(currentUrl);
                if (cookie != null && !cookie.isEmpty()) {
                    conn.setRequestProperty("Cookie", cookie);
                }
                if (redirects == 0 && referer != null && !referer.isEmpty()) {
                    conn.setRequestProperty("Referer", referer);
                }
                responseCode = conn.getResponseCode();
                if (responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) {
                    String location = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (location == null || location.isEmpty()) {
                        error = "HTTP " + responseCode + " tanpa Location";
                        break;
                    }
                    redirects++;
                    if (redirects > 10) {
                        error = "terlalu banyak redirect (>10)";
                        break;
                    }
                    currentUrl = new URL(new URL(currentUrl), location).toString();
                } else {
                    break;
                }
            }

            if (error == null) {
                if (conn == null) {
                    error = "koneksi tidak terbentuk";
                } else if (responseCode < 200 || responseCode >= 300) {
                    error = "HTTP " + responseCode;
                } else {
                    String cd = conn.getHeaderField("Content-Disposition");
                    if (cd != null && !cd.isEmpty()) {
                        fileName = sanitizeFileName(URLUtil.guessFileName(currentUrl, cd, initialMime));
                    }
                    String ct = conn.getContentType();
                    if (ct != null && !ct.isEmpty()) {
                        int semi = ct.indexOf(';');
                        if (semi >= 0) ct = ct.substring(0, semi);
                        mime = ct.trim();
                    }
                    long cl = conn.getContentLengthLong();
                    if (cl >= 0) {
                        totalReported = cl;
                    }
                    try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(tempFile)) {
                        byte[] buf = new byte[65536];
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            out.write(buf, 0, n);
                            written += n;
                        }
                    }
                }
            }
        } catch (Exception e) {
            error = e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }

        if (error == null && tempFile != null) {
            String moveErr = moveFileToDownloads(tempFile, fileName, mime);
            if (moveErr != null) {
                error = "gagal menyimpan: " + moveErr;
            }
        }
        if (tempFile != null) {
            tempFile.delete();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Jalur: native-http\n");
        sb.append("URL: ").append(logUrl).append('\n');
        sb.append("Berkas: ").append(fileName)
                .append(" · MIME: ").append(mime.isEmpty() ? "-" : mime)
                .append(" · Panjang dilaporkan: ").append(DownloadLog.bytes(totalReported)).append('\n');
        if (error == null) {
            noteDownloadSaved(fileName);
            sb.append("Hasil: BERHASIL — HTTP ").append(responseCode)
                    .append(" · redirect ").append(redirects)
                    .append(" · tertulis ").append(DownloadLog.bytes(written));
            DownloadLog.record(this, accountNumber(), sb.toString());
            toastOnMain("Tersimpan di Unduhan: " + fileName);
        } else {
            boolean dup = savedRecently(fileName);
            sb.append("Hasil: GAGAL — ").append(error)
                    .append(" · HTTP terakhir ").append(responseCode)
                    .append(" · redirect ").append(redirects)
                    .append(" · tertulis ").append(DownloadLog.bytes(written));
            if (dup) {
                sb.append(" · DIABAIKAN di layar — duplikat, berkas bernama sama sudah tersimpan barusan");
            }
            DownloadLog.record(this, accountNumber(), sb.toString());
            if (!dup) {
                toastOnMain("Unduhan gagal: " + fileName);
            }
        }
    }

    private static String sanitizeFileName(String str) {
        if (str == null || str.trim().isEmpty()) {
            return "unduhan";
        }
        return str.replace('/', '_').replace('\\', '_').trim();
    }

    private void startBlobDownload(WebView webView, String url, String cd, String mime) {
        String fname = sanitizeFileName(URLUtil.guessFileName(url, cd, mime));
        if (webView == null) {
            recordBlobLog(DownloadLog.urlForLog(url), fname, mime == null ? "" : mime, -1L, -1, 0L, "GAGAL — tidak ada tampilan sumber untuk membaca blob");
            Toast.makeText(this, Lang.tr(this, "Unduhan gagal dimulai"), Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, Lang.tr(this, "Mengunduh " + fname), Toast.LENGTH_SHORT).show();
        String qName = JSONObject.quote(fname);
        String qMime = JSONObject.quote(mime == null ? "" : mime);
        String qUrl = JSONObject.quote(url);
        try {
            webView.evaluateJavascript("(function(){var id='';function fail(detail){try{MultimuseBlob.onBlobError(id," + qName + ",''+detail," + qUrl + "," + qMime + ");}catch(e){}}function findSource(){try{var fn=" + qName + ";var dot=fn.lastIndexOf('.');var ext=dot>=0?fn.substring(dot+1).toLowerCase():'';if(!ext){return '';}var es=performance.getEntriesByType('resource')||[];for(var i=es.length-1;i>=0;i--){var n=es[i].name||'';if(n.indexOf('http')!==0){continue;}var clean=n.split('?')[0].toLowerCase();if(clean.lastIndexOf('.'+ext)===clean.length-ext.length-1){return n;}}}catch(e){}return '';}function xhrFail(detail){var src=findSource();if(src){try{MultimuseBlob.onBlobSourceUrl(" + qName + "," + qMime + "," + qUrl + ",src,''+detail);return;}catch(e){}}fail(detail);}function stream(blob){try{var total=blob.size;id='b'+Date.now().toString(36)+Math.floor(Math.random()*1000000000);var mime=(blob.type&&blob.type.length)?blob.type:" + qMime + ";if(!MultimuseBlob.onBlobBegin(id," + qName + ",mime,total," + qUrl + ")){return;}var pos=0;function next(){try{if(pos>=total){MultimuseBlob.onBlobFinish(id);return;}var slice=blob.slice(pos,Math.min(pos+" + BLOB_CHUNK_BYTES + ",total));var r=new FileReader();r.onloadend=function(){try{if(typeof r.result!=='string'||!r.result.length){fail('reader result kosong di pos '+pos);return;}var res=r.result;var i=res.indexOf(',');if(!MultimuseBlob.onBlobChunk(id,i>=0?res.substring(i+1):res)){return;}pos+=slice.size;next();}catch(e){fail('exception saat baca potongan: '+(e&&e.message?e.message:e));}};r.onerror=function(){fail('reader error di pos '+pos+': '+(r.error?(r.error.name+' '+r.error.message):'?'));};r.readAsDataURL(slice);}catch(e){fail('exception di next(): '+(e&&e.message?e.message:e));}}next();}catch(e){fail('exception di stream(): '+(e&&e.message?e.message:e));}}try{var held=null;try{var stash=window.__musenatixBlobStash;held=stash?stash[" + qUrl + "]:null;}catch(e){}if(held){stream(held);return;}var xhr=new XMLHttpRequest();xhr.open('GET'," + qUrl + ",true);xhr.responseType='blob';xhr.onload=function(){try{if(xhr.status!==200&&xhr.status!==0){fail('xhr status '+xhr.status);return;}var blob=xhr.response;if(!blob){xhrFail('xhr response kosong, status '+xhr.status);return;}stream(blob);}catch(e){fail('exception di xhr.onload: '+(e&&e.message?e.message:e));}};xhr.onerror=function(){xhrFail('xhr error, status '+xhr.status);};xhr.send();}catch(e){fail('exception: '+(e&&e.message?e.message:e));}})()", null);
        } catch (Exception e) {
            recordBlobLog(DownloadLog.urlForLog(url), fname, mime == null ? "" : mime, -1L, -1, 0L, "GAGAL — evaluateJavascript melempar " + e.getClass().getSimpleName());
            Toast.makeText(this, Lang.tr(this, "Unduhan gagal dimulai"), Toast.LENGTH_SHORT).show();
        }
    }

    private void startDataDownload(String url, String cd, final String mime) {
        int comma = url.indexOf(',');
        if (comma < 0 || !url.substring(0, comma).toLowerCase().contains(";base64")) {
            Toast.makeText(this, Lang.tr(this, "Unduhan gagal dimulai"), Toast.LENGTH_SHORT).show();
            return;
        }
        final String fname = sanitizeFileName(URLUtil.guessFileName(url, cd, mime));
        Toast.makeText(this, Lang.tr(this, "Mengunduh " + fname), Toast.LENGTH_SHORT).show();
        final String b64 = url.substring(comma + 1);
        final String logUrl = DownloadLog.urlForLog(url);
        new Thread(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append("Jalur: data-uri\n");
            sb.append("URL: ").append(logUrl).append('\n');
            sb.append("Berkas: ").append(fname).append(" · MIME: ").append((mime == null || mime.isEmpty()) ? "-" : mime).append('\n');
            try {
                byte[] bytes = Base64.decode(b64, 0);
                sb.append("Hasil: ").append(saveDownloadedBytes(fname, mime, bytes) ? "BERHASIL" : "GAGAL — gagal menyimpan")
                        .append(" · tertulis ").append(DownloadLog.bytes(bytes.length));
            } catch (Exception e) {
                sb.append("Hasil: GAGAL — ").append(e.getClass().getSimpleName())
                        .append(e.getMessage() != null ? ": " + e.getMessage() : "");
                if (!savedRecently(fname)) {
                    toastOnMain("Unduhan gagal disimpan");
                }
            }
            DownloadLog.record(this, accountNumber(), sb.toString());
        }, "data-download").start();
    }

    public static class BlobBridge {
        private final BaseAccountActivity activity;

        BlobBridge(BaseAccountActivity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public boolean onBlobBegin(String id, String fileName, String mimeType, long total, String blobUrl) {
            return this.activity.onBlobBegin(id, fileName, mimeType, total, blobUrl);
        }

        @JavascriptInterface
        public boolean onBlobChunk(String id, String b64) {
            return this.activity.onBlobChunk(id, b64);
        }

        @JavascriptInterface
        public boolean onBlobFinish(String id) {
            return this.activity.onBlobFinish(id);
        }

        @JavascriptInterface
        public void onBlobError(String id, String fileName, String detail, String blobUrl, String mimeType) {
            this.activity.onBlobError(id, fileName, detail, blobUrl, mimeType);
        }

        @JavascriptInterface
        public void onBlobSourceUrl(String fileName, String mimeType, String blobUrl, String srcUrl, String detail) {
            this.activity.onBlobSourceUrl(fileName, mimeType, blobUrl, srcUrl, detail);
        }
    }

    private boolean onBlobBegin(String id, String rawName, String rawMime, long total, String blobUrl) {
        String fname = sanitizeFileName(rawName);
        String mime = rawMime == null ? "" : rawMime;
        String logUrl = DownloadLog.urlForLog(blobUrl);
        boolean dup = savedRecently(fname);
        if (id == null || id.isEmpty() || total < 0) {
            recordBlobLog(logUrl, fname, mime, total, -1, 0L, failureHasil(dup, "begin tidak valid (id/total)"));
            if (!dup) toastOnMain("Unduhan gagal: " + fname);
            return false;
        }
        if (total > BLOB_MAX_BYTES) {
            recordBlobLog(logUrl, fname, mime, total, -1, 0L, failureHasil(dup, "berkas terlalu besar (batas " + DownloadLog.bytes(BLOB_MAX_BYTES) + ")"));
            if (!dup) toastOnMain("Berkas terlalu besar: " + fname);
            return false;
        }
        try {
            File cacheDir = getCacheDir();
            long avail = new StatFs(cacheDir.getAbsolutePath()).getAvailableBytes();
            if (total > 0 && avail < (2L * total) + 8000000L) {
                recordBlobLog(logUrl, fname, mime, total, -1, 0L, failureHasil(dup, "penyimpanan tidak cukup (bebas " + DownloadLog.bytes(avail) + ")"));
                if (!dup) toastOnMain("Penyimpanan tidak cukup: " + fname);
                return false;
            }
            sweepStaleBlobTemps(cacheDir);
            File temp = new File(cacheDir, "blobdl-" + id.replaceAll("[^A-Za-z0-9_-]", "") + ".part");
            this.blobTransfers.put(id, new BlobTransfer(fname, mime, total, temp, new FileOutputStream(temp), logUrl));
            return true;
        } catch (Exception e) {
            String msg = e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
            recordBlobLog(logUrl, fname, mime, total, -1, 0L, failureHasil(dup, msg));
            if (!dup) toastOnMain("Unduhan gagal: " + fname);
            return false;
        }
    }

    private void recordBlobLog(String url, String fname, String mime, long total, int chunks, long written, String hasil) {
        StringBuilder sb = new StringBuilder();
        sb.append("Jalur: blob-chunked\n");
        sb.append("URL: ").append(url).append('\n');
        sb.append("Berkas: ").append(fname)
                .append(" · MIME: ").append((mime == null || mime.isEmpty()) ? "-" : mime)
                .append(" · Ukuran blob: ").append(DownloadLog.bytes(total)).append('\n');
        sb.append("Hasil: ").append(hasil);
        if (chunks >= 0) {
            sb.append(" · potongan ").append(chunks).append(" · tertulis ").append(DownloadLog.bytes(written));
        }
        DownloadLog.record(this, accountNumber(), sb.toString());
    }

    private void sweepStaleBlobTemps(File cacheDir) {
        try {
            File[] files = cacheDir.listFiles((dir, name) -> name.startsWith("blobdl-") && name.endsWith(".part"));
            if (files == null) return;
            for (File f : files) {
                boolean active = false;
                for (BlobTransfer bt : this.blobTransfers.values()) {
                    if (bt.temp.equals(f)) {
                        active = true;
                        break;
                    }
                }
                if (!active) {
                    f.delete();
                }
            }
        } catch (Exception e) {
        }
    }

    private boolean onBlobChunk(String id, String b64) {
        BlobTransfer bt = id == null ? null : this.blobTransfers.get(id);
        if (bt == null) return false;
        synchronized (bt) {
            if (bt.dead) return false;
            try {
                byte[] data = Base64.decode(b64, 0);
                bt.out.write(data);
                bt.written += data.length;
                bt.chunks++;
                if (bt.total > 0 && bt.written > bt.total) {
                    throw new IllegalStateException("chunk overflow");
                }
                return true;
            } catch (Exception e) {
                failBlobTransfer(id, bt, true, e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : ""));
                return false;
            }
        }
    }

    private boolean onBlobFinish(String id) {
        BlobTransfer bt = id == null ? null : this.blobTransfers.remove(id);
        if (bt == null) return false;
        boolean ok = false;
        synchronized (bt) {
            try {
                bt.out.close();
            } catch (Exception e) {
            }
            boolean dup = savedRecently(bt.fileName);
            if (bt.total > 0 && bt.written != bt.total) {
                recordBlobLog(bt.logUrl, bt.fileName, bt.mimeType, bt.total, bt.chunks, bt.written, failureHasil(dup, "ukuran tidak cocok (diharapkan " + DownloadLog.bytes(bt.total) + ")"));
                if (!dup) toastOnMain("Unduhan gagal: " + bt.fileName);
            } else {
                String moveErr = moveFileToDownloads(bt.temp, bt.fileName, bt.mimeType);
                ok = (moveErr == null);
                if (ok) {
                    noteDownloadSaved(bt.fileName);
                    recordBlobLog(bt.logUrl, bt.fileName, bt.mimeType, bt.total, bt.chunks, bt.written, "BERHASIL");
                    toastOnMain("Tersimpan di Unduhan: " + bt.fileName);
                } else {
                    recordBlobLog(bt.logUrl, bt.fileName, bt.mimeType, bt.total, bt.chunks, bt.written, failureHasil(dup, "gagal menyimpan: " + moveErr));
                    if (!dup) toastOnMain("Unduhan gagal disimpan");
                }
            }
            bt.temp.delete();
        }
        return ok;
    }

    private void onBlobError(String id, String rawName, String detail, String blobUrl, String mime) {
        BlobTransfer bt = id == null ? null : this.blobTransfers.remove(id);
        String msg = (detail == null || detail.isEmpty()) ? "(tanpa detail dari halaman)" : detail;
        if (bt != null) {
            synchronized (bt) {
                bt.dead = true;
                try {
                    bt.out.close();
                } catch (Exception e) {
                }
                bt.temp.delete();
                boolean dup = savedRecently(bt.fileName);
                recordBlobLog(bt.logUrl, bt.fileName, bt.mimeType, bt.total, bt.chunks, bt.written, failureHasil(dup, "JS: " + msg));
                if (!dup) toastOnMain("Unduhan gagal: " + bt.fileName);
            }
            return;
        }
        String fname = sanitizeFileName(rawName);
        boolean dup = savedRecently(fname);
        recordBlobLog(DownloadLog.urlForLog(blobUrl), fname, mime == null ? "" : mime, -1L, -1, 0L, failureHasil(dup, "JS: " + msg));
        if (!dup) toastOnMain("Unduhan gagal: " + fname);
    }

    private void onBlobSourceUrl(String rawName, String rawMime, String blobUrl, String srcUrl, String rawDetail) {
        String fname = sanitizeFileName(rawName);
        String mime = rawMime == null ? "" : rawMime;
        String detail = (rawDetail == null || rawDetail.isEmpty()) ? "(tanpa detail dari halaman)" : rawDetail;
        if (srcUrl == null || (!srcUrl.startsWith("https://") && !srcUrl.startsWith("http://"))) {
            boolean dup = savedRecently(fname);
            recordBlobLog(DownloadLog.urlForLog(blobUrl), fname, mime, -1L, -1, 0L, failureHasil(dup, "JS: " + detail + " (sumber https pengganti tidak valid)"));
            if (!dup) toastOnMain("Unduhan gagal: " + fname);
            return;
        }
        recordBlobLog(DownloadLog.urlForLog(blobUrl), fname, mime, -1L, -1, 0L, "dialihkan ke sumber https " + DownloadLog.urlForLog(srcUrl) + " — blob tidak terbaca dari halaman (JS: " + detail + ")");
        startHttpDownload(this.webView, srcUrl, USER_AGENT, null, mime, -1L);
    }

    private void failBlobTransfer(String id, BlobTransfer bt, boolean showToast, String reason) {
        bt.dead = true;
        this.blobTransfers.remove(id, bt);
        try {
            bt.out.close();
        } catch (Exception e) {
        }
        bt.temp.delete();
        boolean dup = savedRecently(bt.fileName);
        recordBlobLog(bt.logUrl, bt.fileName, bt.mimeType, bt.total, bt.chunks, bt.written, failureHasil(dup, "native: " + reason));
        if (showToast && !dup) {
            toastOnMain("Unduhan gagal: " + bt.fileName);
        }
    }

    private String moveFileToDownloads(File src, String fileName, String mimeType) {
        byte[] buf = new byte[65536];
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put("_display_name", fileName);
                if (mimeType != null && !mimeType.isEmpty()) {
                    cv.put("mime_type", mimeType);
                }
                cv.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                cv.put("is_pending", 1);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) {
                    return "MediaStore insert mengembalikan null";
                }
                try {
                    try (FileInputStream in = new FileInputStream(src);
                         OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) {
                            throw new IllegalStateException("no output stream");
                        }
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            out.write(buf, 0, n);
                        }
                    }
                    cv.clear();
                    cv.put("is_pending", 0);
                    getContentResolver().update(uri, cv, null, null);
                    return null;
                } catch (Exception e) {
                    getContentResolver().delete(uri, null, null);
                    return e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
                }
            }
            File dlDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dlDir == null) {
                return "direktori unduhan eksternal tidak tersedia";
            }
            if (!dlDir.exists()) {
                dlDir.mkdirs();
            }
            File dest = uniqueDownloadFile(dlDir, fileName);
            try (FileInputStream in = new FileInputStream(src);
                 FileOutputStream out = new FileOutputStream(dest)) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
            return null;
        } catch (Exception e) {
            return e.getClass().getSimpleName() + (e.getMessage() != null ? ": " + e.getMessage() : "");
        }
    }

    private void toastOnMain(final String str) {
        this.bcHandler.post(() -> Toast.makeText(this, Lang.tr(this, str), Toast.LENGTH_LONG).show());
    }

    private boolean saveDownloadedBytes(String fileName, String mimeType, byte[] data) {
        boolean ok = writeBytesToDownloads(this, fileName, mimeType, data);
        if (ok) {
            noteDownloadSaved(fileName);
            toastOnMain("Tersimpan di Unduhan: " + fileName);
        } else if (!savedRecently(fileName)) {
            toastOnMain("Unduhan gagal disimpan");
        }
        return ok;
    }

    static boolean writeBytesToDownloads(Context context, String fileName, String mimeType, byte[] data) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put("_display_name", fileName);
                if (mimeType != null && !mimeType.isEmpty()) {
                    cv.put("mime_type", mimeType);
                }
                cv.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                cv.put("is_pending", 1);
                Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return false;
                boolean ok;
                try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                    if (out == null) {
                        ok = false;
                    } else {
                        out.write(data);
                        ok = true;
                    }
                }
                cv.clear();
                cv.put("is_pending", 0);
                context.getContentResolver().update(uri, cv, null, null);
                if (!ok) {
                    context.getContentResolver().delete(uri, null, null);
                }
                return ok;
            }
            File dlDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (dlDir == null) return false;
            if (!dlDir.exists()) dlDir.mkdirs();
            try (FileOutputStream out = new FileOutputStream(uniqueDownloadFile(dlDir, fileName))) {
                out.write(data);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static File uniqueDownloadFile(File dir, String name) {
        File f = new File(dir, name);
        if (!f.exists()) return f;
        int dot = name.lastIndexOf('.');
        String stem = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 1; i < 100; i++) {
            File cand = new File(dir, stem + " (" + i + ")" + ext);
            if (!cand.exists()) return cand;
        }
        return f;
    }

    private boolean handleUrl(Uri uri) {
        String scheme = uri.getScheme();
        if (scheme == null || "http".equals(scheme) || "https".equals(scheme) || "about".equals(scheme) || "data".equals(scheme) || "blob".equals(scheme) || "javascript".equals(scheme)) {
            return false;
        }
        openExternal(uri);
        return true;
    }

    private void openExternal(Uri uri) {
        try {
            Intent intent;
            if ("intent".equals(uri.getScheme())) {
                intent = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                intent.addCategory("android.intent.category.BROWSABLE");
                intent.setComponent(null);
                intent.setSelector(null);
            } else {
                intent = new Intent("android.intent.action.VIEW", uri);
            }
            startActivity(intent);
        } catch (Exception e) {
        }
    }

    public static class AvatarBridge {
        private final BaseAccountActivity activity;

        AvatarBridge(BaseAccountActivity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public void onProbe(String json) {
            this.activity.onAvatarProbe(json);
        }
    }

    private void runProbe(WebView webView) {
        try {
            webView.evaluateJavascript(PROBE_JS, null);
        } catch (Exception e) {
        }
    }

    private void onAvatarProbe(String str) {
        try {
            JSONObject obj = new JSONObject(str);
            int score = obj.optInt("score", 0);
            String avatar = obj.optString("avatar", null);
            if ("null".equals(avatar)) avatar = null;
            if (score >= AVATAR_SCORE_MIN && avatar != null && !avatar.isEmpty()) {
                SlotStore.markHasAccount(this, accountNumber());
                if (this.bestAvatarUrl == null || score > this.bestAvatarScore) {
                    this.bestAvatarScore = score;
                    this.bestAvatarUrl = avatar;
                    downloadAvatar(avatar);
                }
            }
        } catch (Exception e) {
        }
    }

    private void checkSessionCookie() {
        try {
            String cookie = CookieManager.getInstance().getCookie(HOME_URL);
            if (cookie == null) return;
            String low = cookie.toLowerCase();
            if (low.contains("session") || low.contains("auth") || low.contains("token")) {
                SlotStore.markHasAccount(this, accountNumber());
            }
        } catch (Exception e) {
        }
    }

    private void downloadAvatar(final String urlStr) {
        new Thread(() -> {
            try {
                byte[] bytes;
                if (urlStr.startsWith("data:image")) {
                    int comma = urlStr.indexOf(',');
                    if (comma < 0) return;
                    bytes = Base64.decode(urlStr.substring(comma + 1), 0);
                } else {
                    HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                    conn.setConnectTimeout(10000);
                    conn.setReadTimeout(10000);
                    conn.setRequestProperty("User-Agent", USER_AGENT);
                    String cookie = CookieManager.getInstance().getCookie(urlStr);
                    if (cookie != null) conn.setRequestProperty("Cookie", cookie);
                    conn.connect();
                    if (conn.getResponseCode() / 100 != 2) return;
                    try (InputStream in = conn.getInputStream()) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        byte[] buf = new byte[8192];
                        int total = 0;
                        int n;
                        while ((n = in.read(buf)) != -1) {
                            total += n;
                            if (total > 2000000) return;
                            baos.write(buf, 0, n);
                        }
                        bytes = baos.toByteArray();
                    }
                }
                if (bytes != null && bytes.length > 0 && BitmapFactory.decodeByteArray(bytes, 0, bytes.length) != null) {
                    SlotStore.saveAvatarBytes(this, accountNumber(), bytes);
                }
            } catch (Exception e) {
            }
        }, "avatar-fetch").start();
    }

    private void accWatchProbe(final boolean baselineOnly) {
        if (this.webView == null || !this.mainStarted || this.usageRunning || this.bcActive) return;
        if (!SlotStore.hasAccount(this, accountNumber()) && !SlotStore.hasAvatar(this, accountNumber())) return;
        String url = this.webView.getUrl();
        if (url == null || !url.contains("muse.ai")) return;
        try {
            this.webView.evaluateJavascript(ACC_WATCH_JS, value -> onAccWatchResult(value, baselineOnly));
        } catch (Exception e) {
        }
    }

    private void onAccWatchResult(String raw, boolean baselineOnly) {
        String decoded = decodeJsText(raw);
        if (decoded == null) return;
        try {
            JSONObject obj = new JSONObject(decoded);
            if (!obj.optBoolean("login", false)) return;
            String sig = obj.optString("sig", "");
            if (sig.isEmpty()) return;
            LinkedHashMap<String, String> cmap = new LinkedHashMap<>();
            JSONArray arr = obj.optJSONArray("cmap");
            if (arr != null) {
                for (int i = 0; i < arr.length(); i++) {
                    JSONArray pair = arr.optJSONArray(i);
                    if (pair != null && pair.length() >= 2) {
                        cmap.put(pair.optString(0), pair.optString(1));
                    }
                }
            }
            String prev = SlotStore.readAccBaseline(this, accountNumber());
            if (prev == null) {
                SlotStore.writeAccBaseline(this, accountNumber(), sig);
                if (SlotStore.readAccSeen(this, accountNumber()) == null) {
                    SlotStore.writeAccSeen(this, accountNumber(), cmap);
                    SlotStore.setUnreadCount(this, accountNumber(), 0);
                }
                return;
            }
            if (!baselineOnly && !this.accForeground) {
                if (sig.equals(prev)) return;
                SlotStore.writeAccBaseline(this, accountNumber(), sig);
                Map<String, String> seen = SlotStore.readAccSeen(this, accountNumber());
                int diff = 0;
                for (Map.Entry<String, String> e : cmap.entrySet()) {
                    String oldVal = seen != null ? seen.get(e.getKey()) : null;
                    if (oldVal == null || !oldVal.equals(e.getValue())) {
                        diff++;
                    }
                }
                SlotStore.setUnreadCount(this, accountNumber(), diff == 0 ? 1 : diff);
                if (!SlotStore.accNotifyEnabled(this)) return;
                long now = System.currentTimeMillis();
                if (now - this.accLastNotifyAt < ACC_NOTIFY_COOLDOWN_MS) return;
                this.accLastNotifyAt = now;
                AccNotify.post(this, accountNumber(), slotDisplayName(), obj.optString("conv", ""));
                return;
            }
            SlotStore.writeAccBaseline(this, accountNumber(), sig);
            SlotStore.writeAccSeen(this, accountNumber(), cmap);
            SlotStore.setUnreadCount(this, accountNumber(), 0);
        } catch (Exception e) {
        }
    }

    private void maybeStartUsageProbe() {
        if (this.usageStarted) return;
        if (!SlotStore.hasAccount(this, accountNumber()) && !SlotStore.hasAvatar(this, accountNumber())) return;
        this.usageStarted = true;
        startUsageProbe(this.usageForced);
    }

    private void startUsageProbe(boolean force) {
        if (this.usageRunning || isFinishing()) return;
        if (!force) {
            SlotStore.Usage existing = SlotStore.readUsage(this, accountNumber());
            if (existing != null && System.currentTimeMillis() - existing.at < USAGE_STALE_MS) return;
        }
        if (this.usageView == null) {
            WebView wv = new WebView(this);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
            settings.setSafeBrowsingEnabled(true);
            settings.setBuiltInZoomControls(false);
            settings.setUserAgentString(USER_AGENT);
            settings.setSupportMultipleWindows(true);
            settings.setJavaScriptCanOpenWindowsAutomatically(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
                    String scheme = req.getUrl().getScheme();
                    return !("http".equals(scheme) || "https".equals(scheme) || "about".equals(scheme) || "data".equals(scheme) || "blob".equals(scheme));
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    if (BaseAccountActivity.this.usageRunning && !BaseAccountActivity.this.usageTicking) {
                        BaseAccountActivity.this.usageTicking = true;
                        BaseAccountActivity.this.bcHandler.postDelayed(BaseAccountActivity.this.usageNavTick, 2000L);
                    }
                }
            });
            DisplayMetrics dm = getResources().getDisplayMetrics();
            this.root.addView(wv, new FrameLayout.LayoutParams(-1, -1));
            wv.measure(View.MeasureSpec.makeMeasureSpec(dm.widthPixels, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(dm.heightPixels, View.MeasureSpec.EXACTLY));
            wv.layout(0, 0, dm.widthPixels, dm.heightPixels);
            this.usageView = wv;
        }
        this.usageRunning = true;
        WorkStatusStore.markProbeRunning(this, accountNumber());
        this.usageNavTicks = 0;
        this.usageTicking = false;
        this.usageSkipped = false;
        this.probeFailReason = null;
        this.probeLastResult = null;
        this.probeLastText = null;
        this.usageView.onResume();
        this.usageView.resumeTimers();
        probeLogStart(force);
        showSyncOverlay();
        this.bcHandler.removeCallbacks(this.usageTimeoutRunnable);
        this.bcHandler.postDelayed(this.usageTimeoutRunnable, USAGE_TIMEOUT_MS);
        this.usageView.loadUrl(HOME_URL);
    }

    private void showSyncOverlay() {
        if (this.syncOverlay != null || this.root == null) return;
        AppTheme appTheme = AppTheme.of(this);
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackground(new AuroraBackground(appTheme, false));
        overlay.setClickable(true);
        overlay.setFocusable(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(1);
        col.setGravity(1);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2);
        lp.gravity = 17;
        overlay.addView(col, lp);
        LoadingMark mark = new LoadingMark(this);
        mark.setLayoutParams(new LinearLayout.LayoutParams(dp(64), dp(64)));
        col.addView(mark);
        TextView tv1 = new TextView(this);
        tv1.setText(Lang.tr(this, "Menyinkronkan pemakaian…"));
        tv1.setTextColor(appTheme.textPrimary);
        tv1.setTextSize(16.0f);
        tv1.setTypeface(Typeface.DEFAULT_BOLD);
        tv1.setGravity(17);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
        lp2.topMargin = dp(18);
        col.addView(tv1, lp2);
        TextView tv2 = new TextView(this);
        tv2.setText(slotDisplayName());
        tv2.setTextColor(appTheme.textMuted);
        tv2.setTextSize(13.0f);
        tv2.setGravity(17);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-2, -2);
        lp3.topMargin = dp(4);
        col.addView(tv2, lp3);
        TextView skip = new TextView(this);
        skip.setText(Lang.tr(this, "Lewati"));
        skip.setTextColor(appTheme.textPrimary);
        skip.setTextSize(13.0f);
        skip.setTypeface(Typeface.DEFAULT_BOLD);
        skip.setGravity(17);
        skip.setPadding(dp(24), dp(9), dp(24), dp(9));
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(0);
        gd.setCornerRadius(dp(22));
        gd.setColor(appTheme.pillGlassFill);
        gd.setStroke(dp(1), appTheme.pillGlassStroke);
        skip.setBackground(gd);
        LinearLayout.LayoutParams lp4 = new LinearLayout.LayoutParams(-2, -2);
        lp4.topMargin = dp(28);
        col.addView(skip, lp4);
        skip.setOnClickListener(v -> skipUsageSync());
        this.root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        this.syncOverlay = overlay;
        if (this.mainStarted && this.webView != null) {
            this.webView.onPause();
            this.mainPausedForSync = true;
        }
    }

    private void hideSyncOverlay() {
        if (this.syncOverlay != null) {
            try {
                this.root.removeView(this.syncOverlay);
            } catch (Exception e) {
            }
            this.syncOverlay = null;
        }
        if (this.mainPausedForSync && this.webView != null) {
            this.webView.onResume();
            this.mainPausedForSync = false;
        }
    }

    private void skipUsageSync() {
        if (!this.usageRunning) return;
        this.usageSkipped = true;
        this.probeFailReason = "dilewati pengguna (tombol Lewati)";
        finishUsageProbe(false);
    }

    private String slotDisplayName() {
        return Lang.slotDisplay(this, getSharedPreferences("slot_names", 0).getString("name_" + accountNumber(), null), accountNumber());
    }

    private int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    private void onUsageNavResult(String str) {
        if (!this.usageRunning) return;
        try {
            JSONObject obj = new JSONObject(String.valueOf(new JSONTokener(str).nextValue()));
            probeLogStep(obj);
            if ("found".equals(obj.optString("state", ""))) {
                String url = obj.optString("url", "");
                String text = obj.optString("text", "");
                if (url.contains("muse.ai") && UsageParser.hasUsageSignal(text)) {
                    UsageParser.Result res = UsageParser.parse(text);
                    if (res.core()) {
                        this.probeLastResult = res;
                        this.probeLastText = text;
                        saveUsageResult(res);
                        finishUsageProbe(true);
                    }
                }
            }
        } catch (Exception e) {
        }
    }

    private void saveUsageResult(UsageParser.Result res) {
        SlotStore.Usage u = new SlotStore.Usage();
        u.plan = res.plan;
        u.weekly = res.weekly;
        u.reset = res.reset;
        u.extra = res.extra;
        u.expiry = res.expiry;
        u.at = System.currentTimeMillis();
        SlotStore.saveUsage(this, accountNumber(), u);
    }

    private void finishUsageProbe(boolean ok) {
        if (!this.usageRunning) return;
        this.usageRunning = false;
        WorkStatusStore.clearProbeRunning(this, accountNumber());
        this.usageTicking = false;
        this.bcHandler.removeCallbacks(this.usageTimeoutRunnable);
        this.bcHandler.removeCallbacks(this.usageNavTick);
        if (ok && this.probeLastResult != null) {
            probeLogLine("outcome: BERHASIL plan=" + dash(this.probeLastResult.plan) + " weekly=" + dash(this.probeLastResult.weekly) + " reset=" + dash(this.probeLastResult.reset) + " extra=" + dash(this.probeLastResult.extra) + " expiry=" + dash(this.probeLastResult.expiry));
        } else {
            probeLogLine("outcome: GAGAL " + (this.probeFailReason != null ? this.probeFailReason : "seksi Usage tidak ditemukan"));
        }
        captureProbeArtefacts();
        hideSyncOverlay();
        if (!this.mainStarted) {
            startMainWebView();
        }
        if (this.usageForced) {
            if (!this.usageSkipped) {
                Toast.makeText(this, Lang.tr(this, ok ? "Pemakaian diperbarui" : "Pemakaian belum terbaca dari halaman akun"), Toast.LENGTH_SHORT).show();
            }
            if (ok || this.usageReturn) {
                this.bcHandler.postDelayed(this::finish, this.usageReturn ? 1300L : 900L);
            }
        }
    }

    private static String dash(String str) {
        return str != null ? str : "-";
    }

    private void probeLogStart(boolean force) {
        SlotStore.probeShotFile(this, accountNumber()).delete();
        SlotStore.probeTextFile(this, accountNumber()).delete();
        this.probeLogBuf = new StringBuilder();
        int w = this.usageView != null ? this.usageView.getWidth() : 0;
        int h = this.usageView != null ? this.usageView.getHeight() : 0;
        probeLogLine("probe view: " + w + "x" + h + "px");
        probeLogLine("trigger: " + (force ? "Perbarui" : "slot-open auto"));
    }

    private void probeLogLine(String str) {
        if (this.probeLogBuf == null) return;
        this.probeLogBuf.append(str).append('\n');
        try (FileOutputStream out = new FileOutputStream(SlotStore.probeLogFile(this, accountNumber()))) {
            out.write(this.probeLogBuf.toString().getBytes("UTF-8"));
        } catch (Exception e) {
        }
    }

    private void probeLogStep(JSONObject obj) {
        JSONArray sv = obj.optJSONArray("survey");
        if (sv != null) {
            for (int i = 0; i < sv.length(); i++) {
                probeLogLine("el: " + sv.optString(i, ""));
            }
        }
        String action;
        String state = obj.optString("state", "");
        if ("found".equals(state)) {
            action = "extracted text";
        } else if ("acted".equals(state)) {
            String what = obj.optString("what", "");
            if ("general".equals(what)) action = "clicked General row";
            else if ("settings".equals(what)) action = "clicked Settings row";
            else if ("menubottomnav".equals(what)) {
                String mel = obj.optString("mel", "");
                action = "clicked menu via bottom-right nav" + (mel.isEmpty() ? "" : " el: " + mel);
            } else if ("menulabel".equals(what)) action = "clicked menu via label";
            else if ("menuheader".equals(what)) action = "clicked menu via header";
            else if (what.startsWith("menuzone")) action = "clicked menu via zone candidate " + what.substring(8);
            else if ("closedialog".equals(what)) {
                String dlg = obj.optString("dlg", "");
                String dm = obj.optString("dm", "");
                String via = "closebtn".equals(dm) ? " via close control" : ("escape".equals(dm) ? " via Escape" : ("scrim".equals(dm) ? " via scrim click" : ""));
                action = "closed stray dialog (" + (dlg.isEmpty() ? "?" : dlg) + ")" + via;
            } else if (what.startsWith("menu")) action = "clicked menu trigger candidate " + what.substring(4);
            else action = "clicked " + what;
        } else {
            action = "idle";
        }
        probeLogLine("step " + obj.optInt("tick", this.usageNavTicks)
                + " url=" + obj.optString("url", "")
                + " len=" + obj.optInt("len", -1)
                + " Settings=" + obj.optInt("fS", 0)
                + " General=" + obj.optInt("fG", 0)
                + " Usage=" + obj.optInt("fU", 0)
                + " plan=" + obj.optInt("fP", 0)
                + " %used=" + obj.optInt("fPct", 0)
                + " action=" + action);
    }

    private void captureProbeArtefacts() {
        final WebView wv = this.usageView;
        if (wv == null) return;
        captureProbeShot(wv);
        if (this.probeLastText != null) {
            writeProbeText(this.probeLastText);
        }
        try {
            wv.evaluateJavascript("(function(){try{return document.body?(document.body.innerText||''):'';}catch(e){return '';}})()", value -> {
                String txt = decodeJsText(value);
                if (txt != null && !txt.isEmpty()) {
                    writeProbeText(txt);
                }
                teardownUsageView(wv);
            });
            this.bcHandler.postDelayed(() -> teardownUsageView(wv), BC_INSERT_RETRY_MS);
        } catch (Exception e) {
            teardownUsageView(wv);
        }
    }

    @SuppressWarnings("deprecation")
    private void captureProbeShot(WebView wv) {
        try {
            int w = wv.getWidth();
            int h = wv.getHeight();
            if (w <= 0 || h <= 0) return;
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            wv.draw(new Canvas(bmp));
            if (bitmapBlank(bmp)) {
                Picture pic = wv.capturePicture();
                if (pic != null && pic.getWidth() > 0 && pic.getHeight() > 0) {
                    float scale = Math.min(1.0f, Math.min(2048.0f / pic.getWidth(), 8192.0f / pic.getHeight()));
                    Bitmap bmp2 = Bitmap.createBitmap(Math.max(1, Math.round(pic.getWidth() * scale)), Math.max(1, Math.round(pic.getHeight() * scale)), Bitmap.Config.ARGB_8888);
                    Canvas c = new Canvas(bmp2);
                    c.scale(scale, scale);
                    pic.draw(c);
                    if (!bitmapBlank(bmp2)) {
                        bmp = bmp2;
                    }
                }
            }
            try (FileOutputStream out = new FileOutputStream(SlotStore.probeShotFile(this, accountNumber()))) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            }
        } catch (Exception e) {
        }
    }

    private boolean bitmapBlank(Bitmap bmp) {
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int ref = bmp.getPixel(w / 2, h / 2);
        int dx = Math.max(1, w / 10);
        int dy = Math.max(1, h / 10);
        for (int x = 0; x < w; x += dx) {
            for (int y = 0; y < h; y += dy) {
                if (bmp.getPixel(x, y) != ref) return false;
            }
        }
        return true;
    }

    private void writeProbeText(String str) {
        try {
            if (str.length() > 6000) str = str.substring(0, 6000);
            try (FileOutputStream out = new FileOutputStream(SlotStore.probeTextFile(this, accountNumber()))) {
                out.write(str.getBytes("UTF-8"));
            }
        } catch (Exception e) {
        }
    }

    private String decodeJsText(String str) {
        if (str == null) return null;
        try {
            Object val = new JSONTokener(str).nextValue();
            return (val instanceof String) ? (String) val : null;
        } catch (Exception e) {
            return null;
        }
    }

    private void teardownUsageView(WebView wv) {
        if (wv == null) return;
        if (this.usageView == wv) this.usageView = null;
        try {
            this.root.removeView(wv);
        } catch (Exception e) {
        }
        try {
            wv.destroy();
        } catch (Exception e) {
        }
    }

    private void wipeDataDirectory() {
        deleteRecursive(new File(getApplicationInfo().dataDir, "app_webview_acc" + accountNumber()));
    }

    private void deleteRecursive(File file) {
        if (file == null || !file.exists()) return;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        file.delete();
    }

    private void clearWebStorage() {
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(null);
        cm.flush();
        WebStorage.getInstance().deleteAllData();
        if (this.webView != null) {
            this.webView.clearCache(true);
            this.webView.clearHistory();
            this.webView.clearFormData();
        }
        SlotStore.clear(this, accountNumber());
    }

    private void handlePermissionRequest(PermissionRequest req) {
        ArrayList<String> need = new ArrayList<>();
        for (String res : req.getResources()) {
            if ("android.webkit.resource.AUDIO_CAPTURE".equals(res) && checkSelfPermission("android.permission.RECORD_AUDIO") != 0) {
                need.add("android.permission.RECORD_AUDIO");
            } else if ("android.webkit.resource.VIDEO_CAPTURE".equals(res) && checkSelfPermission("android.permission.CAMERA") != 0) {
                need.add("android.permission.CAMERA");
            }
        }
        if (need.isEmpty()) {
            req.grant(req.getResources());
        } else {
            this.pendingPermissionRequest = req;
            requestPermissions(need.toArray(new String[0]), REQ_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int reqCode, String[] perms, int[] results) {
        super.onRequestPermissionsResult(reqCode, perms, results);
        if (reqCode != REQ_PERMISSIONS || this.pendingPermissionRequest == null) return;
        PermissionRequest req = this.pendingPermissionRequest;
        this.pendingPermissionRequest = null;
        ArrayList<String> granted = new ArrayList<>();
        for (String res : req.getResources()) {
            if ("android.webkit.resource.AUDIO_CAPTURE".equals(res)) {
                if (checkSelfPermission("android.permission.RECORD_AUDIO") == 0) granted.add(res);
            } else if ("android.webkit.resource.VIDEO_CAPTURE".equals(res)) {
                if (checkSelfPermission("android.permission.CAMERA") == 0) granted.add(res);
            } else {
                granted.add(res);
            }
        }
        if (granted.isEmpty()) {
            req.deny();
        } else {
            req.grant(granted.toArray(new String[0]));
        }
    }

    @Override
    protected void onActivityResult(int reqCode, int resCode, Intent data) {
        super.onActivityResult(reqCode, resCode, data);
        if (reqCode == REQ_FILE_CHOOSER && this.fileCallback != null) {
            Uri[] result = (resCode == RESULT_OK && data != null) ? WebChromeClient.FileChooserParams.parseResult(resCode, data) : null;
            this.fileCallback.onReceiveValue(result);
            this.fileCallback = null;
        }
    }

    public static class BroadcastBridge {
        private final BaseAccountActivity activity;

        BroadcastBridge(BaseAccountActivity activity) {
            this.activity = activity;
        }

        @JavascriptInterface
        public void onEvent(String json) {
            this.activity.onBroadcastEvent(json);
        }
    }

    private void startBroadcast(Intent intent) {
        if (intent == null) return;
        String msg = intent.getStringExtra(EXTRA_BROADCAST_MESSAGE);
        long jobId = intent.getLongExtra(EXTRA_BROADCAST_JOB, 0L);
        intent.removeExtra(EXTRA_BROADCAST_MESSAGE);
        intent.removeExtra(EXTRA_BROADCAST_JOB);
        intent.removeExtra(EXTRA_BROADCAST_HIDDEN);
        if (msg == null || msg.trim().isEmpty()) return;
        if (!BroadcastService.isActiveJob(this, jobId)) {
            this.bcBackground = false;
            hideBcOverlay();
            return;
        }
        if (!BroadcastStore.claimAttempt(this, jobId, accountNumber())) return;
        this.bcMessage = msg;
        this.bcJobId = jobId;
        this.bcActive = true;
        this.bcFinished = false;
        this.bcPhase = BC_PHASE_DETECT;
        this.bcStartUrl = null;
        this.bcDetectAttempts = 0;
        this.bcInsertAttempts = 0;
        this.bcSendAttempts = 0;
        this.bcVerifyAttempts = 0;
        this.bcSendClicks = 0;
        this.bcLastSendClickAt = 0L;
        this.bcLastSendReason = "";
        this.bcVerifyClearStreak = 0;
        this.bcVerifyFoundStreak = 0;
        this.bcVerifySettledStreak = 0;
        this.bcHandler.removeCallbacks(this.bcTimeoutRunnable);
        this.bcHandler.postDelayed(this.bcTimeoutRunnable, BC_TIMEOUT_MS);
        this.bcHandler.removeCallbacks(this.bcDetectTick);
        this.bcHandler.removeCallbacks(this.bcSendTick);
        this.bcHandler.removeCallbacks(this.bcVerifyTick);
        if (this.webView != null) {
            this.webView.onResume();
            this.webView.resumeTimers();
            setRendererPriority(this.webView, true);
        }
        this.bcHandler.postDelayed(this.bcDetectTick, BC_SEND_POLL_MS);
    }

    private void evalBc(String js) {
        if (this.webView == null) return;
        try {
            this.webView.evaluateJavascript(js, null);
        } catch (Exception e) {
        }
    }

    private String bcVerifyJs() {
        String firstLine = this.bcMessage == null ? "" : this.bcMessage.split("\n", 2)[0];
        return BC_VERIFY_JS
                .replace("__NEEDLE__", JSONObject.quote(firstLine))
                .replace("__CLICKED_BEFORE__", this.bcSendClicks > 0 ? "true" : "false");
    }

    private void runBcInsert() {
        if (!this.bcActive || this.bcFinished) return;
        evalBc(BC_INSERT_JS.replace("__TEXT__", JSONObject.quote(this.bcMessage)));
    }

    private String bcSendJs() {
        long now = System.currentTimeMillis();
        boolean clickedBefore = this.bcSendClicks > 0;
        boolean allowClick = this.bcSendClicks == 0 || (this.bcSendClicks < 2 && now - this.bcLastSendClickAt >= 7000L);
        if (allowClick) {
            this.bcSendClicks++;
            this.bcLastSendClickAt = now;
        }
        String firstLine = this.bcMessage == null ? "" : this.bcMessage.split("\n", 2)[0];
        return BC_SEND_JS
                .replace("__ALLOW_CLICK__", allowClick ? "true" : "false")
                .replace("__NEEDLE__", JSONObject.quote(firstLine))
                .replace("__CLICKED_BEFORE__", clickedBefore ? "true" : "false");
    }

    private void runBcInsertCheck() {
        if (!this.bcActive || this.bcFinished || this.bcPhase != BC_PHASE_INSERT) return;
        evalBc(BC_INSERT_CHECK_JS.replace("__TEXT__", JSONObject.quote(this.bcMessage)));
    }

    private void onBroadcastEvent(final String json) {
        this.bcHandler.post(() -> handleBcEvent(json));
    }

    private void handleBcEvent(String json) {
        if (!this.bcActive || this.bcFinished) return;
        try {
            JSONObject obj = new JSONObject(json);
            String step = obj.optString("step", "");
            if ("detect".equals(step) && this.bcPhase == BC_PHASE_DETECT) {
                String state = obj.optString("state", "");
                if ("login".equals(state)) {
                    bcFail("belum login");
                } else if ("composer".equals(state)) {
                    this.bcPhase = BC_PHASE_INSERT;
                    this.bcHandler.removeCallbacks(this.bcDetectTick);
                    this.bcStartUrl = obj.optString("url", "");
                    this.bcInsertAttempts = 0;
                    runBcInsert();
                }
                return;
            }
            if ("insert".equals(step) && this.bcPhase == BC_PHASE_INSERT) {
                if (obj.optBoolean("ok", false)) {
                    this.bcHandler.postDelayed(this::runBcInsertCheck, 450L);
                    return;
                }
                if (++this.bcInsertAttempts >= BC_INSERT_MAX_ATTEMPTS) {
                    bcFail("teks tidak masuk composer");
                } else {
                    this.bcHandler.postDelayed(this::runBcInsert, BC_INSERT_RETRY_MS);
                }
                return;
            }
            if ("insertcheck".equals(step) && this.bcPhase == BC_PHASE_INSERT) {
                if (obj.optBoolean("ok", false)) {
                    this.bcPhase = BC_PHASE_SEND;
                    this.bcSendAttempts = 0;
                    this.bcHandler.removeCallbacks(this.bcSendTick);
                    this.bcHandler.postDelayed(this.bcSendTick, 700L);
                    return;
                }
                if (++this.bcInsertAttempts >= BC_INSERT_MAX_ATTEMPTS) {
                    bcFail("teks tidak bertahan di composer");
                } else {
                    this.bcHandler.postDelayed(this::runBcInsert, BC_INSERT_RETRY_MS);
                }
                return;
            }
            if ("send".equals(step) && this.bcPhase == BC_PHASE_SEND) {
                if (!obj.optBoolean("clicked", false) && !"stillready".equals(obj.optString("reason", "")) && this.bcSendClicks > 0 && System.currentTimeMillis() - this.bcLastSendClickAt < 2000L) {
                    this.bcSendClicks--;
                }
                if (!obj.optBoolean("ok", false)) {
                    String r = obj.optString("reason", "");
                    if ("notready".equals(r)) this.bcLastSendReason = "tombol kirim belum aktif";
                    else if ("nocomposer".equals(r)) this.bcLastSendReason = "composer hilang sebelum kirim";
                    else if ("stillready".equals(r)) this.bcLastSendReason = "pesan belum terkirim";
                    else this.bcLastSendReason = "gagal mengirim";
                } else {
                    this.bcPhase = BC_PHASE_VERIFY;
                    this.bcHandler.removeCallbacks(this.bcSendTick);
                    this.bcVerifyAttempts = 0;
                    this.bcVerifyClearStreak = 0;
                    this.bcVerifyFoundStreak = 0;
                    this.bcVerifySettledStreak = 0;
                    this.bcHandler.postDelayed(this.bcVerifyTick, 900L);
                }
                return;
            }
            if ("verify".equals(step) && this.bcPhase == BC_PHASE_VERIFY) {
                boolean found = obj.optBoolean("found", false);
                boolean compPresent = obj.optBoolean("composerPresent", false);
                boolean compClear = obj.optBoolean("composerClear", false);
                boolean compGone = obj.optBoolean("composerTextGone", false);
                boolean isLogin = obj.optBoolean("isLogin", false);
                boolean sendNotEnabled = !"enabled".equals(obj.optString("sendState", "missing"));
                String url = obj.optString("url", "");
                boolean urlChanged = this.bcStartUrl != null && !this.bcStartUrl.isEmpty() && !url.isEmpty() && !url.equals(this.bcStartUrl);
                this.bcVerifyClearStreak = (compPresent && compClear && !isLogin) ? this.bcVerifyClearStreak + 1 : 0;
                this.bcVerifyFoundStreak = (found && !isLogin) ? this.bcVerifyFoundStreak + 1 : 0;
                this.bcVerifySettledStreak = (compPresent && compGone && sendNotEnabled && !isLogin) ? this.bcVerifySettledStreak + 1 : 0;
                boolean instantOk = !isLogin && ((found && (compClear || compGone || urlChanged)) || (compClear && urlChanged));
                boolean streakOk = !isLogin && ((this.bcVerifyClearStreak >= 2 && this.bcVerifySettledStreak >= 2) || (this.bcVerifyFoundStreak >= 2 && sendNotEnabled) || this.bcVerifyClearStreak >= 3);
                if (instantOk || streakOk) {
                    bcSuccess();
                }
            }
        } catch (Exception e) {
        }
    }

    private void bcSuccess() {
        bcFinish(true, null);
    }

    private void bcFail(String reason) {
        bcFinish(false, reason);
    }

    private void bcFinish(boolean ok, String reason) {
        if (this.bcFinished) return;
        this.bcFinished = true;
        this.bcHandler.removeCallbacks(this.bcTimeoutRunnable);
        this.bcHandler.removeCallbacks(this.bcDetectTick);
        this.bcHandler.removeCallbacks(this.bcSendTick);
        this.bcHandler.removeCallbacks(this.bcVerifyTick);
        BroadcastStore.writeResult(this, this.bcJobId, accountNumber(), ok, reason);
        this.bcActive = false;
        if (this.bcBackground) {
            final long jobId = this.bcJobId;
            this.bcHandler.postDelayed(() -> {
                if (this.bcBackground && this.bcFinished && !this.bcActive && this.bcJobId == jobId && this.accForeground) {
                    Intent intent = new Intent(this, BroadcastActivity.class);
                    intent.addFlags(805371904);
                    try {
                        startActivity(intent, ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle());
                    } catch (Exception e) {
                    }
                }
            }, 6000L);
        } else {
            this.bcHandler.postDelayed(this::finish, 600L);
        }
    }

    @Override
    public void finish() {
        super.finish();
        if (this.bcBackground) {
            overridePendingTransition(0, 0);
        } else {
            NavAnim.pop(this);
        }
    }

    @Override
    public void onBackPressed() {
        if (this.bcBackground && this.bcOverlay != null) {
            Intent intent = new Intent(this, BroadcastActivity.class);
            intent.addFlags(805371904);
            try {
                startActivity(intent, ActivityOptions.makeCustomAnimation(this, 0, 0).toBundle());
                return;
            } catch (Exception e) {
                moveTaskToBack(true);
                return;
            }
        }
        if (this.popupWebView != null) {
            if (this.popupWebView.canGoBack()) {
                this.popupWebView.goBack();
            } else {
                closePopup();
            }
            return;
        }
        if (this.webView != null && this.webView.canGoBack()) {
            this.webView.goBack();
            return;
        }
        SlotStore.markWarmSince(this, accountNumber());
        if (!moveTaskToBack(true)) {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        if (this.webView != null) {
            this.webView.saveState(bundle);
        }
    }

    @Override
    protected void onPause() {
        this.accForeground = false;
        this.bcHandler.postDelayed(() -> accWatchProbe(true), 6000L);
        this.bcHandler.postDelayed(() -> accWatchProbe(true), 25000L);
        if (this.webView != null) {
            if (!this.bcActive || this.bcFinished) {
                setRendererPriority(this.webView, false);
                this.webView.onPause();
            } else {
                this.webView.onResume();
                this.webView.resumeTimers();
                setRendererPriority(this.webView, true);
            }
        }
        if (this.popupWebView != null) {
            setRendererPriority(this.popupWebView, false);
            this.popupWebView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppTheme appTheme = AppTheme.of(this);
        AppTheme.applyChrome(this);
        if (this.root != null && !this.bcBackground) {
            this.root.setBackgroundColor(appTheme.bg);
        }
        if (this.webView != null) {
            this.webView.setBackgroundColor(appTheme.bg);
        }
        this.accForeground = true;
        if (this.bcBackground && this.bcActive && !this.bcFinished) {
            BroadcastStore.writeFrontAck(this, this.bcJobId, accountNumber());
            BroadcastStore.writePresence(this, this.bcJobId);
        } else if (this.bcOverlay != null && !this.bcActive) {
            this.bcBackground = false;
            hideBcOverlay();
        }
        this.bcHandler.postDelayed(() -> accWatchProbe(false), 3500L);
        if (this.webView != null) {
            setRendererPriority(this.webView, true);
            this.webView.onResume();
        }
        if (this.popupWebView != null) {
            setRendererPriority(this.popupWebView, true);
            this.popupWebView.onResume();
        }
    }

    @Override
    protected void onStop() {
        if (!isFinishing()) {
            SlotStore.markWarmSince(this, accountNumber());
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        this.bcHandler.removeCallbacksAndMessages(null);
        if (this.closeReceiverRegistered) {
            try {
                unregisterReceiver(this.closeReceiver);
            } catch (Exception e) {
            }
            this.closeReceiverRegistered = false;
        }
        SlotStore.clearWarm(this, accountNumber());
        if (this.usageView != null) {
            this.usageView.destroy();
            this.usageView = null;
        }
        this.usageRunning = false;
        WorkStatusStore.clearProbeRunning(this, accountNumber());
        closePopup();
        if (this.webView != null) {
            this.webView.destroy();
            this.webView = null;
        }
        super.onDestroy();
    }
}
