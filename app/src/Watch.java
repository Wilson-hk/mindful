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
 UI u;Handler h=new Handler(Looper.getMainLooper());WindowManager wm;View card;
 int app=-1;long lastCheck;
 final Reminder reminder=new Reminder();
 final Foreground tracker=new Foreground();
 int checks,errors,shown;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();u=new UI(this);wm=getSystemService(WindowManager.class);
 NotificationManager nm=getSystemService(NotificationManager.class);nm.createNotificationChannel(new NotificationChannel("watch","提醒运行状态",2));
 PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE);
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Watch.class).setAction("pause"),PendingIntent.FLAG_IMMUTABLE);
 startForeground(1,new Notification.Builder(this,"watch").setSmallIcon(R.drawable.status).setContentTitle(getString(R.string.app_name)+" · 提醒已开启").setContentText("轻触调整提醒").setOngoing(true).setContentIntent(open).addAction(new Notification.Action.Builder(null,"暂停",stop).build()).build());
 on=true;tracker.reset(System.currentTimeMillis());h.post(this::loop);}
 public int onStartCommand(Intent it,int flags,int id){if(it!=null&&"pause".equals(it.getAction())){stopSelf();return START_NOT_STICKY;}return START_STICKY;}
 void hide(){
  if(card==null)return;
  View old=card;card=null;
  try{wm.removeView(old);}catch(IllegalArgumentException alreadyRemoved){}
 }
 void reset(){hide();app=-1;reminder.reset();}
 int index(String name){
  for(int i=0;i<UI.packages.length;i++)if(UI.packages[i].equals(name))return i;
  return -1;
 }
 void loop(){
  try{
   if(!u.allowed()||!Settings.canDrawOverlays(this)){stopSelf();return;}
   long now=System.currentTimeMillis();
   if(!getSystemService(PowerManager.class).isInteractive()||getSystemService(KeyguardManager.class).isKeyguardLocked()){
    reset();tracker.reset(now);h.postDelayed(this::loop,1800);return;
   }
   long from=tracker.begin(now);
   UsageEvents es=getSystemService(UsageStatsManager.class).queryEvents(from,now);
   if(es==null){hide();h.postDelayed(this::loop,900);return;}
   UsageEvents.Event e=new UsageEvents.Event();
   while(es.hasNextEvent()&&es.getNextEvent(e)){
    int t=e.getEventType();
    if(t==UsageEvents.Event.ACTIVITY_RESUMED||t==UsageEvents.Event.ACTIVITY_PAUSED)
     tracker.event(e.getTimeStamp(),index(e.getPackageName()),t==UsageEvents.Event.ACTIVITY_RESUMED);
   }
   boolean changed=tracker.finish();
   checks++;lastCheck=SystemClock.elapsedRealtime();
   if(changed){
    reset();
    int j=tracker.app();
    if(j>=0){
     int m=u.p.getInt("m"+j,j<2?1:0);
     if(m!=0){app=j;reminder.start(m,SystemClock.elapsedRealtime(),u.mins(4));}
    }
   }
   if(tracker.paused())hide();
   else if(app>=0){
    int stage=reminder.current(SystemClock.elapsedRealtime());
    if(card==null&&stage!=Reminder.NONE)show(stage);
   }
   errors=0;h.postDelayed(this::loop,reminder.delay(SystemClock.elapsedRealtime()));
  }catch(RuntimeException ex){
   hide();
   if(!(ex instanceof SecurityException)&&++errors<3){h.postDelayed(this::loop,1800);return;}
   Toast.makeText(this,"提醒已暂停，请检查使用情况和悬浮窗权限",1).show();stopSelf();
  }
 }
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter out,String[] args){
  out.println("Mindful checks="+checks+" lastCheckMsAgo="+(lastCheck==0?-1:SystemClock.elapsedRealtime()-lastCheck)
   +" errors="+errors+" monitoringTarget="+(app>=0)+" timed="+reminder.timed()+" attached="+(card!=null&&card.isAttachedToWindow())+" shown="+shown);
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
   if(record>=0)u.tick(record);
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
 public void onDestroy(){on=false;h.removeCallbacksAndMessages(null);reset();super.onDestroy();}
}
