package local.hank.mindful;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.widget.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** A compact calendar view over local daily totals. */
final class Review {
    private final UI u;
    private final Dialog dialog;
    private final ScrollView scroll;
    private final LinearLayout content;
    private LocalDate anchor = LocalDate.now();
    private int period = History.WEEK;

    Review(Activity activity, UI ui) {
        u = ui;
        dialog = new Dialog(activity);
        scroll = new ScrollView(activity);
        content = u.box(UI.paper,16);
        scroll.addView(content);
        dialog.setContentView(scroll);
    }

    void show() {
        draw();
        dialog.show();
        dialog.getWindow().setBackgroundDrawable(u.bg(UI.paper));
        dialog.getWindow().setLayout(Math.min(u.dp(480), u.c.getResources().getDisplayMetrics().widthPixels-u.dp(24)), -2);
    }

    private void action(LinearLayout row, String title, boolean selected, Runnable run) {
        LinearLayout box = u.box(0,0);
        u.btn(box,title,selected,run);
        u.cell(row,box,row.getChildCount()==0?0:5);
    }

    private void line(LinearLayout parent,String name,String opened,String added,String home,boolean heading) {
        LinearLayout row = u.row(parent,heading?0:9);
        for(String value:new String[]{name,opened,added,home}){
            TextView t = new TextView(u.c);
            t.setText(value);
            t.setTextSize(heading?13:14);
            t.setTextColor(heading?UI.gray:UI.ink);
            boolean first = row.getChildCount()==0;
            t.setGravity(first?Gravity.START:Gravity.CENTER);
            row.addView(t,new LinearLayout.LayoutParams(0,-2,first?1.7f:1f));
        }
    }

    private void draw() {
        content.removeAllViews();
        LocalDate today = LocalDate.now();
        LocalDate from = History.start(anchor,period);
        LocalDate next = History.move(from,period,1);
        LocalDate end = next.minusDays(1);
        boolean current = next.isAfter(today);
        u.label(content,"选择记录",21,UI.ink);
        LinearLayout tabs = u.row(content,4);
        String[] names = {"日","周","月"};
        for(int i=0;i<3;i++){
            final int index=i;
            action(tabs,names[i],i==period,()->{period=index;draw();});
        }
        String label = period==History.DAY ? from.toString() :
            period==History.MONTH ? from.format(DateTimeFormatter.ofPattern("yyyy 年 M 月")) :
            from+" 至 "+end;
        u.label(content,label,15,UI.orange).setGravity(Gravity.CENTER);
        LinearLayout nav = u.row(content,0);
        action(nav,"上一"+names[period],false,()->{anchor=History.move(from,period,-1);draw();});
        action(nav,"今天",false,()->{anchor=LocalDate.now();draw();});
        if(!current)action(nav,"下一"+names[period],false,()->{anchor=next.isAfter(today)?today:next;draw();});
        int[] totals = u.totals(from,period);
        LinearLayout table = u.box(UI.white,12);
        u.add(content,table,14);
        line(table,"使用目的","选择","延长","回桌面",true);
        for(int i=0;i<5;i++){
            line(table,i==4?"B 模式":UI.goals[i],i==4?"—":String.valueOf(totals[i]),
                    String.valueOf(totals[History.EXTEND+i]),String.valueOf(totals[History.HOME+i]),false);
        }
        u.label(content,"下意识打开，直接回桌面  "+totals[4]+" 次",15,UI.orange);
        if(totals[History.LEGACY_HOME]>0)
            u.label(content,"另有旧版到点回桌面 "+totals[History.LEGACY_HOME]+" 次，未区分目的。",13,UI.gray);
        u.label(content,"按操作当天计数。延长和到点回桌面单独统计，接着用、暂缓和预览不增加选择次数。每周从周一开始。",13,UI.gray);
        u.btn(content,"完成",true,dialog::dismiss);
        scroll.scrollTo(0,0);
    }
}
