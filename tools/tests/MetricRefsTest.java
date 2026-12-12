package ch.plum.re2recomp;
import java.nio.file.*;
import java.util.regex.*;

public class MetricRefsTest {
    static void check(String s, int expected) {
        String[] lines = MetricRefs.compact(s).split("\n", -1);
        int count = 0;
        Pattern p = Pattern.compile("\\[=L(\\d+)\\]$");
        for (int i=0; i<lines.length; i++) {
            Matcher m = p.matcher(lines[i]);
            if (m.find()) {
                lines[i] = lines[i].substring(0,m.start()) + lines[Integer.parseInt(m.group(1))-1];
                count++;
            }
        }
        if (count != expected || !String.join("\n",lines).equals(s)) throw new AssertionError(count);
        System.out.println("roundtrip PASS refs=" + count);
    }
    public static void main(String[] args) throws Exception {
        String a = "[dxgi] 30.0 fps max_present_gap_ms=220.0\n";
        String b = "[xaudio2] last 10s underruns 3\n";
        String s = a+a+b+"--- stderr / JIT ---\n"+a+"jit\n"+a+b;
        check(s+"=== logcat (recent process lines) ===\n00 I RE2Recomp: "+b,4);
        check(s+"[dxgi] 13.0 fps\n",0);
        check("=== stderr.log ===\n"+a,0);
        check(s+"=== crash.txt ===\n"+b,3);
        for(int i=0;i<args.length;i+=2) check(Files.readString(Path.of(args[i])), Integer.parseInt(args[i+1]));
    }
}
