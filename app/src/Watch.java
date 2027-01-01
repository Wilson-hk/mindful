package local.hank.mindful;
import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.Toast;
import android.widget.FrameLayout;
public class Watch extends Service {
 static boolean on;
 static int issue; // 1 permission, 2 temporarily unavailable
 static void note(SharedPreferences.Editor edit, String message){
  edit.putString("lastWatch",java.time.LocalDateTime.now()
   .format(java.time.format.DateTimeFormatter.ofPattern("MM-dd HH:mm"))+"  "+message);
 }
 static void pause(UI ui,String where){
  SharedPreferences.Editor edit=ui.p.edit().putBoolean("enabled",false);
  for(int i=0;i<UI.packages.length;i++)edit.remove("visit"+i);
  note(edit,where+"暂停了提醒");
  edit.apply();
 }
 int boot;
 private static final int PROCESS_FALLBACK = -1-(int)(SystemClock.elapsedRealtime()%Integer.MAX_VALUE);
 Notification.Builder notice;
 NotificationManager nm;
 UI u;Handler h=new Handler(Looper.getMainLooper());WindowManager wm;View card;
 int app=-1;long lastCheck;
 final Reminder reminder=new Reminder();
 final Foreground tracker=new Foreground();
 int checks,errors,shown;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();u=new UI(this);wm=getSystemService(WindowManager.class);
 boot=PROCESS_FALLBACK;
 try{boot=Settings.Global.getInt(getContentResolver(),Settings.Global.BOOT_COUNT,PROCESS_FALLBACK);}
 catch(SecurityException ignored){}
 nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("watch","提醒运行状态",2));
 PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Watch.class).setAction("pause"),PendingIntent.FLAG_IMMUTABLE);
 notice=new Notification.Builder(this,"watch").setSmallIcon(R.drawable.status).setOngoing(true)
  .setContentIntent(open).addAction(new Notification.Action.Builder(null,"暂停",stop).build());
 issue=0;
 startForeground(1,status());
 tracker.reset(System.currentTimeMillis());
 }
 Notification status(){
  String title=issue==1?"等待授权":issue==2?"正在重试":"提醒已开启";
  return notice.setContentTitle(getString(R.string.app_name)+" · "+title)
   .setContentText(issue==1?"轻触检查使用情况和悬浮窗权限":issue==2?"暂时无法检测，稍后自动重试":"轻触调整提醒").build();
 }
 void setIssue(int value){
  if(issue==value)return;
  issue=value;
  try{nm.notify(1,status());}catch(RuntimeException ignored){}
  SharedPreferences.Editor edit=u.p.edit();
  note(edit,value==1?"授权检查未通过，等待恢复":value==2?"检测暂时中断，自动重试中":"检测已恢复");
  edit.apply();
 }
 public int onStartCommand(Intent it,int flags,int id){
  if(it!=null&&"pause".equals(it.getAction()))pause(u,"从通知栏");
  if(!u.p.getBoolean("enabled",false)){
   h.removeCallbacksAndMessages(null);
   stopSelf(id);
   return START_NOT_STICKY;
  }
  if(!on){
   if(it==null)tracker.reset(System.currentTimeMillis()-25_000);
   SharedPreferences.Editor edit=u.p.edit();
   note(edit,it==null?"系统已重启提醒服务":it.getBooleanExtra("manual",false)?"手动开启了提醒":"打开应用时恢复了提醒");
   edit.apply();
  }
  on=true;
  h.removeCallbacksAndMessages(null);
  h.post(this::loop);
  return START_STICKY;
 }
 void hide(){
  if(card==null)return;
  View old=card;card=null;
  try{wm.removeView(old);}catch(IllegalArgumentException alreadyRemoved){}
 }
 void saveVisit(SharedPreferences.Editor edit,long now){
  if(app<0)return;
  String state=u.mode(app)==1?reminder.snapshot(boot,now):null;
  edit.putString("visit"+app,state);
 }
 void leave(long now){
  hide();
  if(app<0)return;
  SharedPreferences.Editor edit=u.p.edit();
  saveVisit(edit,now);
  edit.apply();
  app=-1;reminder.reset();
 }
 void retry(int why){
  hide();
  setIssue(why);
  errors=Math.min(errors+1,6);
  h.postDelayed(this::loop,Math.min(60000L,2000L<<(errors-1)));
 }
 int index(String name){
  for(int i=0;i<UI.packages.length;i++)if(UI.packages[i].equals(name))return i;
  return -1;
 }
 void loop(){
  try{
   if(!u.p.getBoolean("enabled",false)){stopSelf();return;}
   if(!u.allowed()||!Settings.canDrawOverlays(this)){retry(1);return;}
   long now=System.currentTimeMillis();
   if(!getSystemService(PowerManager.class).isInteractive()||getSystemService(KeyguardManager.class).isKeyguardLocked()){
    leave(SystemClock.elapsedRealtime());tracker.reset(now);h.postDelayed(this::loop,1800);return;
   }
   long from=tracker.begin(now);
   UsageEvents es=getSystemService(UsageStatsManager.class).queryEvents(from,now);
   if(es==null){retry(2);return;}
   UsageEvents.Event e=new UsageEvents.Event();
   while(es.hasNextEvent()&&es.getNextEvent(e)){
    int t=e.getEventType();
    if(t==UsageEvents.Event.ACTIVITY_RESUMED||t==UsageEvents.Event.ACTIVITY_PAUSED)
     tracker.event(e.getTimeStamp(),index(e.getPackageName()),t==UsageEvents.Event.ACTIVITY_RESUMED);
   }
   boolean changed=tracker.finish();
   long elapsed=SystemClock.elapsedRealtime();
   checks++;
   if(changed){
    leave(lastCheck>0&&elapsed-lastCheck>30_000?lastCheck:elapsed);
    int j=tracker.app();
    if(j>=0){
     int m=u.mode(j);
     if(m!=0){
      app=j;
      reminder.enter(m,elapsed,u.mins(4),boot,u.p.getString("visit"+j,null));
      if(reminder.canDefer()&&u.p.contains("visit"+j))u.p.edit().remove("visit"+j).apply();
     }
    }
   }
   lastCheck=elapsed;
   if(tracker.paused())hide();
   else if(app>=0){
    int stage=reminder.current(SystemClock.elapsedRealtime());
    if(card==null&&stage!=Reminder.NONE)show(stage);
   }
   errors=0;setIssue(0);h.postDelayed(this::loop,reminder.delay(SystemClock.elapsedRealtime()));
  }catch(RuntimeException ex){
   retry(ex instanceof SecurityException?1:2);
  }
 }
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
  out.println("Mindful checks="+checks+" lastCheckMsAgo="+(lastCheck==0?-1:SystemClock.elapsedRealtime()-lastCheck)
   +" issue="+issue+" errors="+errors+" monitoringTarget="+(app>=0)+" timed="+reminder.timed()+" attached="+(card!=null&&card.isAttachedToWindow())+" shown="+shown);
 }
 void show(int stage){
  hide();
  boolean first=reminder.canDefer();
  FrameLayout root=new FrameLayout(this);
  int width=Math.min(u.dp(380),getResources().getDisplayMetrics().widthPixels-u.dp(32));
  View panel=u.prompt(UI.names[app],stage,k->{
   if(card!=root)return;
   hide();
   int minutes=(k>=0&&k!=4)?u.mins(k==5?4:k):0;
   int record=reminder.choose(stage,k,SystemClock.elapsedRealtime(),minutes);
   if(record<0)return;
   SharedPreferences.Editor edit=u.p.edit();
   saveVisit(edit,SystemClock.elapsedRealtime());
   u.tick(edit,record);
   if(k==4)home();
  });
  int bottom=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;
  FrameLayout.LayoutParams box=new FrameLayout.LayoutParams(first?width:-1,-2,bottom);
  if(first){
   // Consume the deferring tap here so it cannot also click the app underneath.
   root.setBackgroundColor(0x462a201b);
   box.bottomMargin=u.dp(18);
   root.setOnClickListener(v->{
    if(card==root && reminder.defer(SystemClock.elapsedRealtime()))hide();
   });
  }
  root.addView(panel,box);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(
    first?-1:width,first?-1:-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  lp.gravity=bottom;
  if(!first)lp.y=u.dp(18);
  wm.addView(root,lp);
  card=root;
  shown++;
 }
 void home(){try{startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}catch(Exception e){Toast.makeText(this,"请手动回桌面",0).show();}}
 public void onDestroy(){on=false;issue=0;h.removeCallbacksAndMessages(null);
  if(u.p.getBoolean("enabled",false)){
   leave(SystemClock.elapsedRealtime());
   SharedPreferences.Editor edit=u.p.edit();
   note(edit,"提醒服务中断，等待恢复");
   edit.apply();
  }else hide();
  super.onDestroy();}
}

