package local.hank.mindful;
import android.app.*;
import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.time.LocalDate;

class UI {
 static final String[] packages={"com.ss.android.ugc.aweme","com.xingin.xhs","tv.danmaku.bili","com.tencent.tmgp.sgame"};
 static final String[] names={"抖音","小红书","哔哩哔哩","王者荣耀"};
 static final String[] goals={"搜索信息","回复消息","收藏与分享","自由娱乐","下意识打开"};
 static final String[] check={"找到想查的内容了吗？","消息回完了吗？","还在看原来想看的内容吗？","还看得开心吗？","还想继续吗？"};
 static final int[] defaults={5,3,10,20,20};
 static final int ink=0xff322e29,orange=0xffaa440e,pale=0xfffaf6ef,white=0xfffffefb,gray=0xff696158;
 static final int paper=0xfffcf9f3, edge=0xffe6dcd0;
 static final int[] icons={R.drawable.search,R.drawable.message,R.drawable.save,R.drawable.play};
 final Context c; final SharedPreferences p;
 UI(Context c){this.c=c;p=c.getSharedPreferences("local",0);migrateDay();}
 boolean allowed(){return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;}
 int dp(int x){return Math.round(x*c.getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(18));return g;}
 LinearLayout box(int color,int d){LinearLayout l=new LinearLayout(c);l.setOrientation(1);l.setBackground(bg(color));l.setPadding(dp(d),dp(d),dp(d),dp(d));return l;}
 void add(LinearLayout l,View v,int space){LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.topMargin=dp(space);l.addView(v,q);}
 TextView label(LinearLayout l,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1);if(size>=18)t.setTypeface(null,1);add(l,t,5);return t;}
 void btn(LinearLayout l,String title,boolean primary,Runnable run){Button b=new Button(c);b.setAllCaps(false);b.setBackground(surface(primary?0xfffff1e2:pale,primary?0xffe5b58f:0x00000000));b.setTextColor(primary?orange:ink);b.setText(title);b.setTextSize(16);b.setMinHeight(dp(48));b.setPadding(dp(10),dp(6),dp(10),dp(6));b.setOnClickListener(v->run.run());add(l,b,7);}
 int mins(int i){return p.getInt("t"+i,defaults[i]);}
 int mode(int i){return p.getInt("m"+i,i<2?1:0);}
 void migrateDay(){
  String day=p.getString("day",null);
  if(day==null)return;
  SharedPreferences.Editor e=p.edit().remove("day");
  for(int i=0;i<=History.LEGACY_HOME;i++){
   int old=p.getInt("c"+i,0);
   if(old>0)e.putInt("h."+day+"."+i,old);
   e.remove("c"+i);
  }
  e.remove("c6").apply();
 }
 int[] totals(LocalDate date,int period){return History.totals(date,period,key->p.getInt(key,0));}
 void tick(SharedPreferences.Editor edit,int i){
  String key=History.key(LocalDate.now(),i);
  edit.putInt(key,p.getInt(key,0)+1).apply();
 }
 android.graphics.drawable.Drawable surface(int fill,int border){
  GradientDrawable shape=bg(fill);
  shape.setCornerRadius(dp(14));
  shape.setStroke(Math.max(1,dp(1)),border);
  return new android.graphics.drawable.RippleDrawable(
    android.content.res.ColorStateList.valueOf(0x26e48235),shape,null);
 }
 LinearLayout row(LinearLayout parent,int margin) {
  LinearLayout row=new LinearLayout(c);
  row.setOrientation(LinearLayout.HORIZONTAL);
  row.setGravity(Gravity.CENTER_VERTICAL);
  add(parent,row,margin);
  return row;
 }
 void cell(LinearLayout row,View child,int space) {
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);
  p.leftMargin=dp(space);
  row.addView(child,p);
 }
 void stats(LinearLayout row,String title,int count){
  LinearLayout col=box(0,0);
  label(col,title,13,gray).setGravity(Gravity.CENTER);
  label(col,String.valueOf(count),24,orange).setGravity(Gravity.CENTER);
  cell(row,col,0);
 }
 interface Pick {void choose(int k);}
 ScrollView prompt(String name,int goal,Pick pick){
  ScrollView scroll=new ScrollView(c);
  scroll.setBackground(bg(paper));
  scroll.setClickable(true);
  LinearLayout l=box(paper,18); l.setClickable(true);scroll.addView(l);
  label(l,c.getString(R.string.app_name)+"    /    "+name,14,orange);
  label(l,goal<0?"这次打开，想做什么？":check[goal],22,ink);
  if(goal<0){
   for(int r=0;r<2;r++){
    LinearLayout pair=row(l,10);
    pair.setBaselineAligned(false);
    for(int i=0;i<2;i++){
     final int k=r*2+i;
     LinearLayout tile=box(white,10);
     tile.setGravity(Gravity.CENTER);
     tile.setMinimumHeight(dp(102));
     tile.setBackground(surface(white,edge));
     TextView title=label(tile,goals[k],16,ink);
     title.setGravity(Gravity.CENTER);
     title.setCompoundDrawablesWithIntrinsicBounds(0,icons[k],0,0);
     title.setCompoundDrawablePadding(dp(5));
     label(tile,mins(k)+" 分钟",14,orange).setGravity(Gravity.CENTER);
     tile.setContentDescription(goals[k]+"，"+mins(k)+" 分钟后提醒");
     tile.setFocusable(true);
     tile.setOnClickListener(v->pick.choose(k));
     cell(pair,tile,i*10);
    }
   }
   btn(l,"下意识打开  ·  回桌面",true,()->pick.choose(4));
  }else{
   btn(l,"到这里，回桌面",true,()->pick.choose(4));
   btn(l,"再过 "+mins(goal)+" 分钟提醒",false,()->pick.choose(goal==4?5:goal));
  }
  return scroll;
 }
}
public class Main extends Activity {
 UI u; ScrollView scroll; LinearLayout page;
 protected void onCreate(Bundle b){super.onCreate(b);u=new UI(this);scroll=new ScrollView(this);scroll.setBackgroundColor(UI.paper);setContentView(scroll);
 scroll.setOnApplyWindowInsetsListener((v,w)->{v.setPadding(w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());return w;});
 getWindow().getDecorView().setSystemUiVisibility(8192|16);getWindow().setStatusBarColor(UI.paper);}
 final SharedPreferences.OnSharedPreferenceChangeListener listener=(prefs,key)->{
  if("lastWatch".equals(key)||"enabled".equals(key))scroll.post(this::render);
 };
 protected void onResume(){
  super.onResume();
  u.p.registerOnSharedPreferenceChangeListener(listener);
  if(u.p.getBoolean("enabled",false)){
   if(!Watch.on)startWatch();
   else if(Watch.issue!=0&&u.allowed()&&Settings.canDrawOverlays(this))startWatch();
  }
  render();
 }
 protected void onPause(){
  u.p.unregisterOnSharedPreferenceChangeListener(listener);
  super.onPause();
 }
 void startWatch(){startWatch(false);}
 void startWatch(boolean manual){
  try{
   startForegroundService(new Intent(this,Watch.class).putExtra("manual",manual));
   scroll.postDelayed(this::render,500);
  }catch(RuntimeException ex){toast("启动失败，请检查系统权限");}
 }
 String status(){
  if(!u.p.getBoolean("enabled",false))return "○  提醒已暂停";
  if(!Watch.on)return "○  等待恢复";
  if(Watch.issue==1)return "○  等待授权";
  if(Watch.issue==2)return "○  正在重试";
  return "●  提醒已开启";
 }
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void settings(String action,boolean uri){try{Intent i=new Intent(action);if(uri)i.setData(Uri.parse("package:"+getPackageName()));startActivity(i);}catch(Exception x){if(uri)settings(action,false);else toast("请在系统设置里搜索相应权限");}}
 LinearLayout section(String s){LinearLayout l=u.box(UI.white,16);u.add(page,l,15);u.label(l,s,19,UI.ink);return l;}
 void demo(int k){Dialog d=new Dialog(this);d.setContentView(u.prompt("预览 · 不计入统计",k,i->{d.dismiss();if(i>=0&&i<4&&k<0)demo(i);}));d.show();d.getWindow().setBackgroundDrawable(u.bg(UI.white));d.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels-u.dp(36),-2);}
 void edit(int k){NumberPicker n=new NumberPicker(this);n.setMinValue(1);n.setMaxValue(120);n.setValue(u.mins(k));new AlertDialog.Builder(this).setTitle("多少分钟后提醒？").setView(n).setPositiveButton("确定",(d,i)->{n.clearFocus();u.p.edit().putInt("t"+k,n.getValue()).apply();render();}).setNegativeButton("取消",null).show();}
 void render(){int pos=scroll.getScrollY();scroll.removeAllViews();page=u.box(0,18);scroll.addView(page);
 LinearLayout head=u.row(page,4);
 LinearLayout title=u.box(0,0);
 TextView brand=u.label(title,getString(R.string.app_name),29,UI.ink);
 brand.setMaxLines(1);
 brand.setAutoSizeTextTypeUniformWithConfiguration(16,29,1,android.util.TypedValue.COMPLEX_UNIT_SP);
 u.cell(head,title,0);
 LinearLayout control=u.box(0,0);
 u.label(control,status(),14,Watch.on?UI.orange:UI.gray).setGravity(Gravity.CENTER);
 u.cell(head,control,10);
 boolean enabled=u.p.getBoolean("enabled",false);
 u.btn(control,enabled?"暂停提醒":"开启提醒",false,()->{if(enabled){Watch.pause(u,"从首页");stopService(new Intent(this,Watch.class));scroll.postDelayed(this::render,300);return;}
 if(!u.allowed()||!Settings.canDrawOverlays(this)){toast("请先完成下方两项授权");return;}
 if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!u.p.getBoolean("asked",false)){u.p.edit().putBoolean("asked",true).apply();requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);toast("选择后，再点开启提醒");return;}
 u.p.edit().putBoolean("enabled",true).apply();startWatch(true);});
 if(enabled&&!Watch.on)u.btn(page,"尝试恢复提醒",true,this::startWatch);
 if(enabled&&Watch.issue==1)u.label(page,"请检查下方两项授权，恢复后会自动重试。",14,UI.orange);
 ImageView dawn=new ImageView(this);
 dawn.setImageResource(R.drawable.dawn);
 dawn.setAdjustViewBounds(true);
 dawn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
 u.add(page,dawn,4);
 LinearLayout top=section("今日选择");
 LinearLayout stats=u.row(top,6);
 int[] today=u.totals(LocalDate.now(),History.DAY);
 u.stats(stats,"有事要做",today[0]+today[1]+today[2]);
 u.stats(stats,"自由娱乐",today[3]);
 u.stats(stats,"下意识打开",today[4]);
 u.label(top,"到点后选择回桌面  "+History.homes(today)+" 次",13,UI.gray).setGravity(Gravity.CENTER);
 u.btn(top,"查看记录  ·  日 / 周 / 月",false,()->new Review(this,u).show());
 u.btn(page,"预览两步提醒  ·  无需授权",true,()->demo(-1));
 LinearLayout apps=section("哪些应用需要提醒？");
 u.label(apps,"A  打开时询问，点卡片外可暂缓一次，10 秒后再问。选好目的后，离开或锁屏仍计时。30 分钟内回来接着用，已到点就直接提醒。\nB  直接进入，连续使用到时再提醒。",14,UI.gray);
 String[] modes={"关闭","A  打开时询问","B  只在到时提醒"};
 for(int j=0;j<4;j++){final int k=j;int m=u.p.getInt("m"+k,k<2?1:0);u.btn(apps,UI.names[k]+"     ·     "+modes[m],false,()->new AlertDialog.Builder(this).setTitle(UI.names[k]).setItems(modes,(d,i)->{if(i!=m)u.p.edit().putInt("m"+k,i).remove("visit"+k).apply();render();}).show());}
 LinearLayout a=section("权限与运行状态");
 String lastWatch=u.p.getString("lastWatch",null);
 if(lastWatch!=null)u.label(a,lastWatch,14,UI.orange);
 u.label(a,"亮屏时检查应用切换，匹配下方应用后显示提醒。使用情况权限可访问其他应用的使用记录。本机仅保存设置、各应用最近一轮计时和每日汇总，不记录浏览内容，不联网。",14,UI.gray);
 u.btn(a,(u.allowed()?"已允许":"去设置")+"   ·   使用情况访问权限",false,()->settings(Settings.ACTION_USAGE_ACCESS_SETTINGS,true));
 u.btn(a,(Settings.canDrawOverlays(this)?"已允许":"去设置")+"   ·   显示在其他应用上层",false,()->settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true));
 LinearLayout tm=section("提醒间隔");for(int j=0;j<5;j++){final int k=j;u.btn(tm,(k==4?"B 模式":UI.goals[k])+"     ·     "+u.mins(k)+" 分钟",false,()->edit(k));}
 u.label(tm,"更改后从下次计时生效。暂停会结束本轮。重启手机后请打开想好了没恢复提醒。",14,UI.gray);
 u.label(page,getString(R.string.app_name)+"  0.2.0    ·    本地试用版",13,UI.gray);scroll.post(()->scroll.scrollTo(0,pos));}
}

