package local.hank.mindful;
import static local.hank.mindful.Reminder.*;

public final class ReminderTest {
    static int checks;
    static void check(boolean condition) {
        if (!condition) throw new AssertionError("check " + (checks+1));
        checks++;
    }
    public static void main(String[] args) {
        Reminder r = new Reminder();
        r.start(1, 0, 20);
        check(r.current(0)==ASK && r.canDefer());
        check(r.choose(ASK,-1,10,0)==-1 && r.current(10)==ASK);
        check(r.defer(275));
        check(!r.canDefer() && !r.defer(301));
        check(r.current(10_274)==NONE && r.delay(10_274)==1);
        check(r.current(10_275)==ASK && !r.canDefer());
        check(!r.defer(10_300) && r.current(90_000)==ASK);
        check(r.choose(ASK,1,90_000,3)==1);
        check(r.choose(ASK,1,90_001,3)==-1);
        check(r.current(269_999)==NONE && r.current(270_000)==1);
        check(r.choose(1,1,270_000,3)==History.EXTEND+1);
        check(r.current(450_000)==1);
        check(r.choose(1,4,450_001,0)==History.HOME+1 && !r.timed());
        r.start(1,0,20);
        check(r.defer(55));
        r.reset();
        check(r.current(10_055)==NONE && !r.timed());
        r.start(1,12_000,20);
        check(r.canDefer() && r.choose(ASK,4,12_000,0)==4);
        check(!r.timed() && r.current(25_000)==NONE);
        r.start(1,0,20);
        check(r.defer(100));
        r.start(2,600,1);
        check(!r.canDefer() && r.current(10_100)==NONE);
        check(r.current(60_600)==4 && r.choose(4,5,60_600,1)==History.EXTEND+4);
        check(r.current(120_600)==4 && r.choose(4,-1,120_601,0)==-1);
        check(r.current(240_000)==4 && !r.timed());
        check(r.choose(4,4,240_000,0)==History.HOME+4 && r.current(240_001)==NONE);
        r.start(0,0,20);
        check(!r.canDefer() && !r.timed() && r.current(0)==NONE);
        for (int i=0; i<4; i++) {
            r.start(1,0,1);
            check(r.choose(ASK,i,5,2)==i);
            check(r.current(120_004)==NONE && r.current(120_005)==i);
        }
        System.out.println("PASS: "+checks+" reminder checks");
    }
}
