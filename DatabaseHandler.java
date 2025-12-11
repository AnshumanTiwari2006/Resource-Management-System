import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DatabaseHandler {
    private static final String DB_FILE = "resource_logs.txt";
    private static final String APP_HISTORY_FILE = "app_history.txt";
    private static final String PROCESS_EVENTS_FILE = "process_events.txt";
    private static final String PROCESS_ACTIVITY_FILE = "process_activity.txt";
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ===== GENERAL LOGGING =====
    public static void logData(String data) {
        try (FileWriter fw = new FileWriter(DB_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String logEntry = String.format("[%s] %s", timestamp, data);

            bw.write(logEntry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> readLogs() {
        List<String> logs = new ArrayList<>();
        File file = new File(DB_FILE);

        if (!file.exists())
            return logs;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {
                logs.add(line);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return logs;
    }

    public static void clearLogs() {
        try (FileWriter fw = new FileWriter(DB_FILE, false)) {
            // Overwrites with empty file
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<String> getRecentLogs(int count) {
        List<String> allLogs = readLogs();
        if (allLogs.size() <= count) {
            return allLogs;
        }
        return allLogs.subList(allLogs.size() - count, allLogs.size());
    }

    public static Map<String, Object> getLogStatistics() {
        List<String> logs = readLogs();
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEntries", logs.size());
        stats.put("lastUpdated", logs.isEmpty() ? "Never" : logs.get(logs.size() - 1).split("]")[0].replace("[", ""));
        return stats;
    }

    // ===== APP HISTORY TRACKING =====
    public static class AppHistoryEntry {
        public String appName;
        public double cpuTime;
        public long memoryUsed;
        public long networkUsage;
        public String timestamp;

        public AppHistoryEntry(String appName, double cpuTime, long memoryUsed, long networkUsage, String timestamp) {
            this.appName = appName;
            this.cpuTime = cpuTime;
            this.memoryUsed = memoryUsed;
            this.networkUsage = networkUsage;
            this.timestamp = timestamp;
        }

        public String getCPUTimeFormatted() {
            int hours = (int) (cpuTime / 3600);
            int minutes = (int) ((cpuTime % 3600) / 60);
            int seconds = (int) (cpuTime % 60);
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        }

        public String getMemoryFormatted() {
            return ResourceMonitor.formatBytes(memoryUsed);
        }

        public String getNetworkFormatted() {
            return ResourceMonitor.formatBytes(networkUsage);
        }
    }

    public static void logAppUsage(String appName, double cpuTime, long memoryUsed, long networkUsage) {
        try (FileWriter fw = new FileWriter(APP_HISTORY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|%s|%.2f|%d|%d",
                    timestamp, appName, cpuTime, memoryUsed, networkUsage);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<AppHistoryEntry> getAppHistory() {
        List<AppHistoryEntry> history = new ArrayList<>();
        File file = new File(APP_HISTORY_FILE);

        if (!file.exists()) {
            // Return demo data
            history.add(
                    new AppHistoryEntry("Chrome", 3600, 500 * 1024 * 1024, 100 * 1024 * 1024, "2025-12-11 10:00:00"));
            history.add(new AppHistoryEntry("Visual Studio Code", 2400, 300 * 1024 * 1024, 50 * 1024 * 1024,
                    "2025-12-11 11:00:00"));
            history.add(
                    new AppHistoryEntry("Spotify", 1800, 200 * 1024 * 1024, 80 * 1024 * 1024, "2025-12-11 12:00:00"));
            return history;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    history.add(new AppHistoryEntry(
                            parts[1],
                            Double.parseDouble(parts[2]),
                            Long.parseLong(parts[3]),
                            Long.parseLong(parts[4]),
                            parts[0]));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return history;
    }

    public static Map<String, AppHistoryEntry> getAggregatedAppHistory() {
        Map<String, AppHistoryEntry> aggregated = new HashMap<>();
        List<AppHistoryEntry> history = getAppHistory();

        for (AppHistoryEntry entry : history) {
            if (aggregated.containsKey(entry.appName)) {
                AppHistoryEntry existing = aggregated.get(entry.appName);
                existing.cpuTime += entry.cpuTime;
                existing.memoryUsed += entry.memoryUsed;
                existing.networkUsage += entry.networkUsage;
            } else {
                aggregated.put(entry.appName, entry);
            }
        }

        return aggregated;
    }

    public static void clearAppHistory() {
        try (FileWriter fw = new FileWriter(APP_HISTORY_FILE, false)) {
            // Overwrites with empty file
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== PROCESS EVENT LOGGING =====
    public static class ProcessEvent {
        public String eventType;
        public String processName;
        public long pid;
        public String timestamp;

        public ProcessEvent(String eventType, String processName, long pid, String timestamp) {
            this.eventType = eventType;
            this.processName = processName;
            this.pid = pid;
            this.timestamp = timestamp;
        }
    }

    public static void logProcessEvent(String eventType, String processName, long pid) {
        try (FileWriter fw = new FileWriter(PROCESS_EVENTS_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|%s|%s|%d",
                    timestamp, eventType, processName, pid);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<ProcessEvent> getProcessEvents() {
        List<ProcessEvent> events = new ArrayList<>();
        File file = new File(PROCESS_EVENTS_FILE);

        if (!file.exists())
            return events;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    events.add(new ProcessEvent(
                            parts[1],
                            parts[2],
                            Long.parseLong(parts[3]),
                            parts[0]));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return events;
    }

    public static List<ProcessEvent> getRecentProcessEvents(int count) {
        List<ProcessEvent> allEvents = getProcessEvents();
        if (allEvents.size() <= count) {
            return allEvents;
        }
        return allEvents.subList(allEvents.size() - count, allEvents.size());
    }

    // ===== STATISTICS =====
    public static List<ResourceMonitor.ProcessInfo> getTopProcessesByCPU(int count) {
        List<ResourceMonitor.ProcessInfo> processes = ResourceMonitor.getRunningProcesses();
        processes.sort((a, b) -> Double.compare(b.cpuPercent, a.cpuPercent));
        return processes.subList(0, Math.min(count, processes.size()));
    }

    public static List<ResourceMonitor.ProcessInfo> getTopProcessesByMemory(int count) {
        List<ResourceMonitor.ProcessInfo> processes = ResourceMonitor.getRunningProcesses();
        processes.sort((a, b) -> Long.compare(b.memoryBytes, a.memoryBytes));
        return processes.subList(0, Math.min(count, processes.size()));
    }

    public static String getSystemUptime() {
        return ResourceMonitor.getSystemUptime();
    }

    // ===== DATA EXPORT =====
    public static boolean exportLogsToCSV(String filename) {
        try (FileWriter fw = new FileWriter(filename);
                BufferedWriter bw = new BufferedWriter(fw)) {

            // Write header
            bw.write("Timestamp,Type,Data");
            bw.newLine();

            // Write resource logs
            List<String> logs = readLogs();
            for (String log : logs) {
                bw.write("\"" + log.replace("\"", "\"\"") + "\",Resource,Log");
                bw.newLine();
            }

            // Write app history
            List<AppHistoryEntry> history = getAppHistory();
            for (AppHistoryEntry entry : history) {
                bw.write(String.format("\"%s\",App,\"%s|%.2f|%d|%d\"",
                        entry.timestamp, entry.appName, entry.cpuTime,
                        entry.memoryUsed, entry.networkUsage));
                bw.newLine();
            }

            // Write process events
            List<ProcessEvent> events = getProcessEvents();
            for (ProcessEvent event : events) {
                bw.write(String.format("\"%s\",Process,\"%s|%s|%d\"",
                        event.timestamp, event.eventType, event.processName, event.pid));
                bw.newLine();
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== PERFORMANCE SNAPSHOTS =====
    public static void savePerformanceSnapshot() {
        double cpu = ResourceMonitor.getCPUUsage();
        double memory = ResourceMonitor.getMemoryUsage();

        StringBuilder snapshot = new StringBuilder();
        snapshot.append("=== PERFORMANCE SNAPSHOT ===\n");
        snapshot.append(String.format("CPU: %.2f%%\n", cpu));
        snapshot.append(String.format("Memory: %.2f%%\n", memory));
        snapshot.append(String.format("Processes: %d\n", ResourceMonitor.getProcessCount()));
        snapshot.append(String.format("Threads: %d\n", ResourceMonitor.getThreadCount()));
        snapshot.append(String.format("Uptime: %s\n", ResourceMonitor.getSystemUptime()));

        // Top 5 processes by CPU
        snapshot.append("\nTop 5 Processes by CPU:\n");
        List<ResourceMonitor.ProcessInfo> topCPU = getTopProcessesByCPU(5);
        for (ResourceMonitor.ProcessInfo p : topCPU) {
            snapshot.append(String.format("  %s (PID %d): %.2f%%\n", p.name, p.pid, p.cpuPercent));
        }

        // Top 5 processes by Memory
        snapshot.append("\nTop 5 Processes by Memory:\n");
        List<ResourceMonitor.ProcessInfo> topMem = getTopProcessesByMemory(5);
        for (ResourceMonitor.ProcessInfo p : topMem) {
            snapshot.append(String.format("  %s (PID %d): %s\n", p.name, p.pid, p.getMemoryMB()));
        }

        logData(snapshot.toString());
    }

    // ===== PROCESS ACTIVITY LOGGING =====
    public static class ProcessActivityLog {
        public String timestamp;
        public String eventType;
        public String processName;
        public long pid;
        public String details;

        public ProcessActivityLog(String timestamp, String eventType, String processName, long pid, String details) {
            this.timestamp = timestamp;
            this.eventType = eventType;
            this.processName = processName;
            this.pid = pid;
            this.details = details;
        }
    }

    public static void logProcessCreated(String processName, long pid) {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|CREATED|%s|%d|User created new process",
                    timestamp, processName, pid);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void logProcessStarted(String processName, long pid) {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|STARTED|%s|%d|Process started running",
                    timestamp, processName, pid);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void logProcessStopped(String processName, long pid, String reason) {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|STOPPED|%s|%d|%s",
                    timestamp, processName, pid, reason);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void logProcessKilled(String processName, long pid) {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, true);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String timestamp = LocalDateTime.now().format(formatter);
            String entry = String.format("%s|KILLED|%s|%d|User terminated process",
                    timestamp, processName, pid);

            bw.write(entry);
            bw.newLine();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<ProcessActivityLog> getProcessActivityLogs() {
        List<ProcessActivityLog> logs = new ArrayList<>();
        File file = new File(PROCESS_ACTIVITY_FILE);

        if (!file.exists()) {
            // Generate sample logs if file doesn't exist
            generateSampleLogs();
        }

        try (BufferedReader br = new BufferedReader(new FileReader(PROCESS_ACTIVITY_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    logs.add(new ProcessActivityLog(
                            parts[0],
                            parts[1],
                            parts[2],
                            Long.parseLong(parts[3]),
                            parts[4]));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return logs;
    }

    public static void generateSampleLogs() {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, false);
                BufferedWriter bw = new BufferedWriter(fw)) {

            String[] processes = {
                    "chrome", "firefox", "explorer", "notepad", "calc", "cmd", "powershell",
                    "java", "javaw", "code", "msedge", "outlook", "excel", "word", "teams",
                    "discord", "spotify", "steam", "nvidia", "svchost", "dwm", "csrss",
                    "winlogon", "services", "lsass", "smss", "conhost", "taskmgr", "mmc",
                    "regedit", "mspaint", "winword", "acrobat", "photoshop", "illustrator"
            };

            String[] events = { "CREATED", "STARTED", "STOPPED", "KILLED" };
            String[] reasons = {
                    "User created new process",
                    "Process started running",
                    "Process completed normally",
                    "User terminated process",
                    "System terminated process",
                    "Process crashed",
                    "Insufficient memory",
                    "User requested shutdown",
                    "Application closed",
                    "Task completed successfully"
            };

            Random random = new Random();
            LocalDateTime now = LocalDateTime.now();

            // Generate 500 logs going back in time
            for (int i = 500; i > 0; i--) {
                LocalDateTime timestamp = now.minusMinutes(i * 5); // 5 minutes apart
                String process = processes[random.nextInt(processes.length)];
                String event = events[random.nextInt(events.length)];
                long pid = 1000 + random.nextInt(9000);
                String reason = reasons[random.nextInt(reasons.length)];

                String entry = String.format("%s|%s|%s|%d|%s",
                        timestamp.format(formatter), event, process, pid, reason);

                bw.write(entry);
                bw.newLine();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void clearProcessActivityLogs() {
        try (FileWriter fw = new FileWriter(PROCESS_ACTIVITY_FILE, false)) {
            // Overwrites with empty file
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}