package local.hank.mindful;
import java.util.*;

public class ForegroundTest {
    static final int D=0, X=1, HOME=-1;
    final Foreground tracker=new Foreground();
    List<int[]> events=new ArrayList<>();
    int checks, entries, legacyEntries, legacyApp=-1, last;
    void event(int time,int app,boolean resumed,int reported) {
        events.add(new int[]{time,app,resumed?1:0,reported});
    }
    void resume(int time,int app){event(time,app,true,time);}
    void pause(int time,int app){event(time,app,false,time);}
    void poll(int now,int expected,int prompts) {
        int old=legacyApp;
        long from=tracker.begin(now);
        for(int[] e:events) {
            if(e[3]>now || e[0]>=now)continue;
            if(e[0]>=last) {
                if(e[2]==1)old=e[1];
                else if(old==e[1])old=-1;
            }
            if(e[0]>=from) tracker.event(e[0],e[1],e[2]==1);
        }
        if(old>=0 && old!=legacyApp)legacyEntries++;
        legacyApp=old;
        last=now;
        boolean change=tracker.finish();
        if(change&&tracker.app()>=0) entries++;
        checks++;
        if(tracker.app()!=expected||entries!=prompts)
            throw new AssertionError("time "+now+", app "+tracker.app()+", entries "+entries);
    }
    void run(){
        tracker.reset(0);
        resume(300,D);poll(900,D,1);
        pause(1010,D);resume(1100,HOME);resume(1350,D);poll(1800,D,2);
        if(legacyEntries!=1)throw new AssertionError();
        System.out.println("Fast home and reopen: 0.1="+legacyEntries+", fixed="+entries);
        pause(2050,D);resume(2100,HOME);event(2400,X,true,4250);
        poll(2700,HOME,2);poll(3600,HOME,2);poll(4500,X,3);
        if(legacyApp!=HOME)throw new AssertionError();
        System.out.println("Late XHS: 0.1 missed, fixed detected");
        pause(5300,X);poll(5400,X,3);
        if(!tracker.paused())throw new AssertionError();
        resume(5550,X);poll(6300,X,3);
        if(tracker.paused())throw new AssertionError();
        resume(6450,X);pause(6600,D);poll(7200,X,3);
        for(int t=8100;t<=90000;t+=900)poll(t,X,3);
        pause(90200,X);poll(90900,X,3);poll(91800,HOME,3);
        resume(92000,X);poll(92700,X,4);
        resume(92800,D);poll(93600,D,5);
        resume(93700,HOME);poll(94500,HOME,5);
        tracker.reset(95000);poll(95500,HOME,5);
        resume(96400,D);poll(96400,HOME,5);poll(97300,D,6);
        poll(130000,HOME,6);
        tracker.reset(130100);resume(130150,X);poll(131000,X,7);
        event(131010,HOME,true,132900);resume(131400,X);
        poll(131900,X,7);poll(133000,X,8);poll(134000,X,8);
        for(int i=0;i<40;i++){
            int start=134000+i*1800;
            pause(start+100,X);resume(start+200,HOME);resume(start+600,X);
            poll(start+900,X,9+i);poll(start+1800,X,9+i);
        }
        System.out.println("PASS: "+checks+" checks, "+entries+" entries");
    }
    public static void main(String[] args){new ForegroundTest().run();}
}
