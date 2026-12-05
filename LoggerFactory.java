package org.slf4j;
import java.util.*;
public final class LoggerFactory {
    public static final List<String> CAPTURED = Collections.synchronizedList(new ArrayList<>());
    public static Logger getLogger(String n) {
        return new Logger() {
            String f(String m, Object[] a) { StringBuilder sb = new StringBuilder(); int i = 0, k = 0;
                while (i < m.length()) { int j = m.indexOf("{}", i); if (j < 0 || a == null || k >= a.length) { sb.append(m.substring(i)); break; } sb.append(m, i, j).append(a[k++]); i = j + 2; }
                return sb.toString(); }
            public void info(String m, Object... a) { CAPTURED.add("INFO " + f(m, a)); }
            public void warn(String m, Object... a) { CAPTURED.add("WARN " + f(m, a)); }
            public void error(String m, Throwable t) { CAPTURED.add("ERROR " + m + " " + t); }
        };
    }
}
