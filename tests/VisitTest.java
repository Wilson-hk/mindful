package local.hank.mindful;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import static local.hank.mindful.Reminder.*;

public final class VisitTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("visit check "+(checks+1));
        checks++;
    }
    private static final long M = 60_000;
    static void sessions() {
        Reminder r = new Reminder();
        r.enter(1,0,20,8,null);
        check(r.current(0)==ASK && r.snapshot(8,0)==null);
        check(r.defer(100) && r.snapshot(8,100)==null);
        r.enter(1,0,20,8,null);
        check(r.choose(ASK,3,0,20)==3);
        String douyin = r.snapshot(8,5*M);
        r.enter(1,5*M,20,8,null);
        check(r.current(5*M)==ASK && r.choose(ASK,1,5*M,3)==1);
        String xhs = r.snapshot(8,6*M);
        r = new Reminder();
        r.enter(1,7*M,20,8,douyin);
        check(r.current(7*M)==NONE && !r.canDefer());
        check(r.current(20*M-1)==NONE && r.delay(20*M-1)==1);
        check(r.current(20*M)==3);
        check(r.choose(3,-1,20*M,0)==-1 && r.current(20*M)==3);
        check(r.choose(3,0,20*M,1)==-1 && r.current(20*M)==3);
        check(r.choose(3,3,20*M,20)==History.EXTEND+3);
        check(r.choose(3,3,20*M,20)==-1);
        String again=r.snapshot(8,21*M);
        r.enter(1,22*M,20,8,xhs);
        check(r.current(22*M)==1);
        String overdue=r.snapshot(8,23*M);
        r.enter(1,24*M,20,8,overdue);
        check(r.current(24*M)==1 && r.choose(1,4,24*M,0)==History.HOME+1);
        check(r.snapshot(8,24*M)==null);
        r.enter(1,25*M,20,8,again);
        check(r.current(40*M-1)==NONE && r.current(40*M)==3);
        r.enter(1,35*M,20,8,douyin);
        check(r.current(35*M)==3);
        r.enter(1,35*M+1,20,8,douyin);
        check(r.current(35*M+1)==ASK);
        r.enter(1,6*M,20,9,douyin);
        check(r.current(6*M)==ASK);
        r.enter(1,4*M,20,8,douyin);
        check(r.current(4*M)==ASK);
        r.enter(1,6*M,20,8,"8:oops:0:0");
        check(r.current(6*M)==ASK);
        r.enter(2,6*M,20,8,douyin);
        check(r.snapshot(8,6*M)==null && r.current(25*M)==NONE && r.current(26*M)==4);
        r.enter(0,6*M,20,8,douyin);
        check(!r.timed() && r.current(6*M)==NONE);
        for(int i=0;i<=3;i++){
            r.start(1,0,20);
            check(r.choose(ASK,i,0,90)==i);
            String state = r.snapshot(8,M);
            for(int t=2;t<=90;t++){
                r.enter(1,t*M,20,8,state);
                check(r.current(t*M)==(t==90?i:NONE));
                state = r.snapshot(8,t*M);
            }
        }
    }

    static void reports(){
        LocalDate d = LocalDate.of(2027,1,1);
        Map<String,Integer> store = new HashMap<>();
        History.Read read=k->store.getOrDefault(k,0);
        store.put(History.key(d.minusDays(4),3),2);
        store.put(History.key(d.minusDays(5),3),100);
        store.put(History.key(d,3),1);
        store.put(History.key(d,History.EXTEND+3),2);
        store.put(History.key(d,History.HOME+3),1);
        store.put(History.key(d,History.LEGACY_HOME),2);
        store.put(History.key(d.plusDays(2),4),8);
        store.put(History.key(d.plusDays(3),3),4);
        int[] day = History.totals(d,History.DAY,read);
        check(day[3]==1 && day[History.EXTEND+3]==2 && History.homes(day)==3 && day[4]==0);
        int[] week = History.totals(d,History.WEEK,read);
        check(week[3]==3 && week[4]==8);
        check(History.totals(d,History.MONTH,read)[3]==5);
        check(History.totals(d.minusDays(1),History.MONTH,read)[3]==102);
        check(History.move(d,History.MONTH,-1).equals(d.minusMonths(1)));
        LocalDate leap = LocalDate.of(2028,2,29);
        store.put(History.key(leap,2),6);
        check(History.totals(leap.minusDays(28),History.MONTH,read)[2]==6);
        check(History.totals(leap.plusDays(1),History.MONTH,read)[2]==0);
    }

    public static void main(String[] args){
        sessions();
        reports();
        System.out.println("PASS: "+checks+" visit and history checks");
    }
}
