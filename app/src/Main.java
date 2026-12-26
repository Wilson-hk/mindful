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
 UI(Context c){this.c=c;p=c.getSharedPreferences("local",0);}
 boolean allowed(){return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==AppOpsManager.MODE_ALLOWED;}
 int dp(int x){return Math.round(x*c.getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(18));return g;}
 LinearLayout box(int color,int d){LinearLayout l=new LinearLayout(c);l.setOrientation(1);l.setBackground(bg(color));l.setPadding(dp(d),dp(d),dp(d),dp(d));return l;}
 void add(LinearLayout l,View v,int space){LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(-1,-2);q.topMargin=dp(space);l.addView(v,q);}
 TextView label(LinearLayout l,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setLineSpacing(dp(2),1);if(size>=18)t.setTypeface(null,1);add(l,t,5);return t;}
 void btn(LinearLayout l,String title,boolean primary,Runnable run){Button b=new Button(c);b.setAllCaps(false);b.setBackground(surface(primary?0xfffff1e2:pale,primary?0xffe5b58f:0x00000000));b.setTextColor(primary?orange:ink);b.setText(title);b.setTextSize(16);b.setMinHeight(dp(48));b.setPadding(dp(10),dp(6),dp(10),dp(6));b.setOnClickListener(v->run.run());add(l,b,7);}
 int mins(int i){return p.getInt("t"+i,defaults[i]);}
 int count(int i){return LocalDate.now().toString().equals(p.getString("day",""))?p.getInt("c"+i,0):0;}
 void tick(int i){SharedPreferences.Editor e=p.edit();for(int j=0;j<7;j++)e.putInt("c"+j,count(j)+(i==j?1:0));e.putString("day",LocalDate.now().toString()).apply();}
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
   btn(l,"本次不再提醒",false,()->pick.choose(-1));
  }
  return scroll;
 }
}
public class Main extends Activity {
 UI u; ScrollView scroll; LinearLayout page;
 protected void onCreate(Bundle b){super.onCreate(b);u=new UI(this);scroll=new ScrollView(this);scroll.setBackgroundColor(UI.paper);setContentView(scroll);
 scroll.setOnApplyWindowInsetsListener((v,w)->{v.setPadding(w.getSystemWindowInsetLeft(),w.getSystemWindowInsetTop(),w.getSystemWindowInsetRight(),w.getSystemWindowInsetBottom());return w;});
 getWindow().getDecorView().setSystemUiVisibility(8192|16);getWindow().setStatusBarColor(UI.paper);}
 protected void onResume(){super.onResume();render();}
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
 u.label(control,Watch.on?"●  提醒已开启":"○  提醒已暂停",14,Watch.on?UI.orange:UI.gray).setGravity(Gravity.CENTER);
 u.cell(head,control,10);
 u.btn(control,Watch.on?"暂停提醒":"开启提醒",false,()->{Intent it=new Intent(this,Watch.class);if(Watch.on){stopService(it);scroll.postDelayed(this::render,300);return;}
 if(!u.allowed()||!Settings.canDrawOverlays(this)){toast("请先完成下方两项授权");return;}
 if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&!u.p.getBoolean("asked",false)){u.p.edit().putBoolean("asked",true).apply();requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1);toast("选择后，再点开启提醒");return;}
 try{startForegroundService(it);scroll.postDelayed(this::render,500);}catch(Exception e){toast("启动失败，请检查系统权限");}});
 ImageView dawn=new ImageView(this);
 dawn.setImageResource(R.drawable.dawn);
 dawn.setAdjustViewBounds(true);
 dawn.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
 u.add(page,dawn,4);
 LinearLayout top=section("今日选择");
 LinearLayout stats=u.row(top,6);
 u.stats(stats,"有事要做",u.count(0)+u.count(1)+u.count(2));
 u.stats(stats,"自由娱乐",u.count(3));
 u.stats(stats,"下意识打开",u.count(4));
 u.label(top,"到时提醒后选择回桌面  "+u.count(5)+" 次",13,UI.gray).setGravity(Gravity.CENTER);
 u.btn(page,"预览两步提醒  ·  无需授权",true,()->demo(-1));
 LinearLayout apps=section("哪些应用需要提醒？");
 u.label(apps,"A  打开时询问，点卡片外可暂缓一次，10 秒后再问。\nB  直接进入，连续使用到时再提醒。",14,UI.gray);
 String[] modes={"关闭","A  打开时询问","B  只在到时提醒"};
 for(int j=0;j<4;j++){final int k=j;int m=u.p.getInt("m"+k,k<2?1:0);u.btn(apps,UI.names[k]+"     ·     "+modes[m],false,()->new AlertDialog.Builder(this).setTitle(UI.names[k]).setItems(modes,(d,i)->{u.p.edit().putInt("m"+k,i).apply();render();}).show());}
 LinearLayout a=section("使用前授权");
 u.label(a,"亮屏时检查应用切换，匹配下方应用后显示提醒。使用情况权限可访问其他应用的使用记录。本应用仅在本机保存设置和当日计数，不联网。",14,UI.gray);
 u.btn(a,(u.allowed()?"已允许":"去设置")+"   ·   使用情况访问权限",false,()->settings(Settings.ACTION_USAGE_ACCESS_SETTINGS,true));
 u.btn(a,(Settings.canDrawOverlays(this)?"已允许":"去设置")+"   ·   显示在其他应用上层",false,()->settings(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,true));
 LinearLayout tm=section("提醒间隔");for(int j=0;j<5;j++){final int k=j;u.btn(tm,(k==4?"B 模式":UI.goals[k])+"     ·     "+u.mins(k)+" 分钟",false,()->edit(k));}
 u.label(tm,"更改后下次进入生效。切换应用或锁屏后重新计时。重启手机后请手动开启。",14,UI.gray);
 u.label(page,getString(R.string.app_name)+"  0.1.3    ·    本地试用版",13,UI.gray);scroll.post(()->scroll.scrollTo(0,pos));}
}
