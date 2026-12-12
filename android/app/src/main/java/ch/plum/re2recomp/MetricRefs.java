package ch.plum.re2recomp;

import java.util.ArrayList;

// w64_log mirrors each sample to stderr and Logcat. Preserve timing and
// interleaving with JIT/errors by referring to 1-based lines of this export.
final class MetricRefs {
    private enum Section { RUNTIME, STDERR, LOGCAT, OTHER }
    private static boolean metric(String line) {
        return (line.startsWith("[dxgi] ") && line.contains(" fps")
                && Character.isDigit(line.charAt(7)))
            || (line.startsWith("[xaudio2] last ") && line.contains(" underruns "));
    }

    static String compact(String report) {
        String[] lines = report.split("\n", -1);
        ArrayList<Integer> runtime = new ArrayList<>();
        Section section = Section.RUNTIME;
        int start = 0;
        for (int i = 0; i <= lines.length; i++) {
            String line = i == lines.length ? "" : lines[i];
            if (i == lines.length || line.startsWith("=== ") || line.equals("--- stderr / JIT ---")) {
                boolean stderr = line.equals("=== stderr.log ===") || line.equals("--- stderr / JIT ---");
                boolean logcat = line.equals("=== logcat (recent process lines) ===");
                if (section == Section.STDERR || section == Section.LOGCAT) {
                    // Only match complete suffixes. A newer/partial sample or
                    // different session leaves the whole secondary series intact.
                    replace(lines, start, i, section == Section.LOGCAT, runtime);
                }
                if (stderr) section = Section.STDERR;
                else if (logcat) section = Section.LOGCAT;
                else if (section != Section.RUNTIME) section = Section.OTHER;
                start = i + 1;
            } else if (section == Section.RUNTIME && metric(line)) runtime.add(i);
        }
        return String.join("\n", lines);
    }

    private static void replace(String[] lines, int start, int end, boolean logcat, ArrayList<Integer> runtime) {
        int ref = runtime.size();
        ArrayList<Integer> copies = new ArrayList<>();
        for (int i = end - 1; i >= start; i--) {
            int offset = logcat ? lines[i].indexOf(" I RE2Recomp: ") : 0;
            if (offset < 0) continue;
            String body = lines[i].substring(logcat ? offset + " I RE2Recomp: ".length() : 0);
            if (!metric(body)) continue;
            if (--ref < 0 || !body.equals(lines[runtime.get(ref)])) return;
            copies.add(i);
        }
        for (int j = copies.size() - 1; j >= 0; j--) {
            int i = copies.get(j), original = runtime.get(ref++);
            lines[i] = lines[i].substring(0, lines[i].length() - lines[original].length())
                    + "[=L" + (original + 1) + "]";
        }
    }
}
