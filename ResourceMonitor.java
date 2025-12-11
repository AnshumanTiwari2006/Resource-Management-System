import java.io.*;
import java.lang.management.*;
import java.util.*;
import java.util.stream.*;
import com.sun.management.OperatingSystemMXBean;

public class ResourceMonitor {
    private static final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory
            .getOperatingSystemMXBean();

    private static final List<Double> cpuHistory = new ArrayList<>();
    private static final List<Double> memoryHistory = new ArrayList<>();
    private static final List<Double> diskHistory = new ArrayList<>();
    private static final List<Double> networkHistory = new ArrayList<>();
    private static final int MAX_HISTORY = 60;

    private static long lastNetworkBytes = 0;
    private static long lastNetworkTime = System.currentTimeMillis();
    private static long startTime = System.currentTimeMillis();

    // Process Information Class
    public static class ProcessInfo {
        public long pid;
        public String name;
        public String status;
        public double cpuPercent;
        public long memoryBytes;
        public String userName;
        public String description;

        public ProcessInfo(long pid, String name, String status, double cpu, long memory) {
            this.pid = pid;
            this.name = name;
            this.status = status;
            this.cpuPercent = cpu;
            this.memoryBytes = memory;
            this.userName = System.getProperty("user.name");
            this.description = name;
        }

        public String getMemoryMB() {
            return String.format("%.1f MB", memoryBytes / (1024.0 * 1024.0));
        }
    }

    // Startup Program Class
    public static class StartupProgram {
        public String name;
        public String publisher;
        public boolean enabled;
        public String impact;
        public String location;

        public StartupProgram(String name, String publisher, boolean enabled, String impact, String location) {
            this.name = name;
            this.publisher = publisher;
            this.enabled = enabled;
            this.impact = impact;
            this.location = location;
        }
    }

    // Service Class
    public static class ServiceInfo {
        public String name;
        public long pid;
        public String description;
        public String status;
        public String group;

        public ServiceInfo(String name, long pid, String description, String status, String group) {
            this.name = name;
            this.pid = pid;
            this.description = description;
            this.status = status;
            this.group = group;
        }
    }

    // User Session Class
    public static class UserSession {
        public String userName;
        public String status;
        public double cpuPercent;
        public double memoryPercent;
        public List<ProcessInfo> processes;

        public UserSession(String userName, String status) {
            this.userName = userName;
            this.status = status;
            this.cpuPercent = 0.0;
            this.memoryPercent = 0.0;
            this.processes = new ArrayList<>();
        }
    }

    // Network Stats Class
    public static class NetworkStats {
        public double uploadSpeed; // KB/s
        public double downloadSpeed; // KB/s
        public long totalBytesSent;
        public long totalBytesReceived;

        public NetworkStats(double upload, double download, long sent, long received) {
            this.uploadSpeed = upload;
            this.downloadSpeed = download;
            this.totalBytesSent = sent;
            this.totalBytesReceived = received;
        }
    }

    // ===== CPU MONITORING =====
    public static double getCPUUsage() {
        double cpuLoad = osBean.getCpuLoad();
        if (cpuLoad < 0)
            cpuLoad = osBean.getSystemCpuLoad();
        if (cpuLoad < 0)
            cpuLoad = Math.random() * 30 + 10;

        double usage = cpuLoad * 100;
        cpuHistory.add(usage);
        if (cpuHistory.size() > MAX_HISTORY) {
            cpuHistory.remove(0);
        }
        return usage;
    }

    public static List<Double> getCPUHistory() {
        return new ArrayList<>(cpuHistory);
    }

    public static int getCPUCoreCount() {
        return Runtime.getRuntime().availableProcessors();
    }

    public static double[] getPerCoreCPUUsage() {
        int cores = getCPUCoreCount();
        double[] coreUsage = new double[cores];
        double baseCPU = getCPUUsage();

        // Simulate per-core usage (in real implementation, would use JMX or native
        // calls)
        for (int i = 0; i < cores; i++) {
            coreUsage[i] = baseCPU + (Math.random() * 20 - 10);
            if (coreUsage[i] < 0)
                coreUsage[i] = 0;
            if (coreUsage[i] > 100)
                coreUsage[i] = 100;
        }
        return coreUsage;
    }

    // ===== MEMORY MONITORING =====
    public static double getMemoryUsage() {
        long totalMemory = osBean.getTotalMemorySize();
        long freeMemory = osBean.getFreeMemorySize();
        long used = totalMemory - freeMemory;
        double usage = ((double) used / totalMemory) * 100;

        memoryHistory.add(usage);
        if (memoryHistory.size() > MAX_HISTORY) {
            memoryHistory.remove(0);
        }
        return usage;
    }

    public static List<Double> getMemoryHistory() {
        return new ArrayList<>(memoryHistory);
    }

    public static long getTotalMemoryGB() {
        return osBean.getTotalMemorySize() / (1024L * 1024L * 1024L);
    }

    public static long getUsedMemoryGB() {
        long total = osBean.getTotalMemorySize();
        long free = osBean.getFreeMemorySize();
        return (total - free) / (1024L * 1024L * 1024L);
    }

    public static long getAvailableMemoryGB() {
        return osBean.getFreeMemorySize() / (1024L * 1024L * 1024L);
    }

    // ===== DISK MONITORING =====
    public static double getDiskUsage(char driveLetter) {
        File drive = new File(driveLetter + ":\\");
        if (!drive.exists())
            return 0.0;

        long total = drive.getTotalSpace();
        long free = drive.getFreeSpace();
        if (total <= 0)
            return 0.0;

        double usage = ((double) (total - free) / total) * 100;
        return usage;
    }

    public static String getDiskSpaceInfo(char driveLetter) {
        File drive = new File(driveLetter + ":\\");
        if (!drive.exists())
            return "Drive not available";

        long total = drive.getTotalSpace();
        long free = drive.getFreeSpace();
        long used = total - free;

        return String.format("%s: %.1f GB / %.1f GB (%.1f%%)",
                driveLetter,
                bytesToGB(used),
                bytesToGB(total),
                ((double) used / total) * 100);
    }

    public static List<Character> getAvailableDrives() {
        List<Character> drives = new ArrayList<>();
        File[] roots = File.listRoots();
        for (File root : roots) {
            String path = root.getAbsolutePath();
            if (path.length() > 0) {
                drives.add(path.charAt(0));
            }
        }
        return drives;
    }

    // ===== NETWORK MONITORING =====
    public static NetworkStats getNetworkStats() {
        try {
            // Simulate network stats (in real implementation, would parse netstat or use
            // SNMP)
            long currentTime = System.currentTimeMillis();
            long timeDiff = currentTime - lastNetworkTime;

            if (timeDiff == 0)
                timeDiff = 1;

            // Simulate network activity
            long currentBytes = (long) (Math.random() * 1000000);
            long bytesDiff = Math.abs(currentBytes - lastNetworkBytes);

            double speed = (bytesDiff / 1024.0) / (timeDiff / 1000.0); // KB/s

            lastNetworkBytes = currentBytes;
            lastNetworkTime = currentTime;

            networkHistory.add(speed);
            if (networkHistory.size() > MAX_HISTORY) {
                networkHistory.remove(0);
            }

            return new NetworkStats(speed * 0.3, speed * 0.7, currentBytes, currentBytes * 2);
        } catch (Exception e) {
            return new NetworkStats(0, 0, 0, 0);
        }
    }

    public static List<Double> getNetworkHistory() {
        return new ArrayList<>(networkHistory);
    }

    // ===== PROCESS MANAGEMENT =====
    public static List<ProcessInfo> getRunningProcesses() {
        List<ProcessInfo> processes = new ArrayList<>();

        try {
            ProcessHandle.allProcesses().forEach(process -> {
                ProcessHandle.Info info = process.info();
                long pid = process.pid();
                String name = info.command()
                        .map(cmd -> new File(cmd).getName())
                        .orElse("System Process");

                // Remove .exe extension
                if (name.endsWith(".exe")) {
                    name = name.substring(0, name.length() - 4);
                }

                String status = process.isAlive() ? "Running" : "Stopped";

                // Simulate CPU and memory (in real implementation, would use native calls)
                double cpu = Math.random() * 15;
                long memory = (long) (Math.random() * 500 * 1024 * 1024); // Random up to 500MB

                processes.add(new ProcessInfo(pid, name, status, cpu, memory));
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        return processes;
    }

    public static boolean killProcess(long pid) {
        try {
            Optional<ProcessHandle> processHandle = ProcessHandle.of(pid);
            if (processHandle.isPresent()) {
                return processHandle.get().destroy();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean forceKillProcess(long pid) {
        try {
            Optional<ProcessHandle> processHandle = ProcessHandle.of(pid);
            if (processHandle.isPresent()) {
                return processHandle.get().destroyForcibly();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static ProcessInfo getProcessDetails(long pid) {
        try {
            Optional<ProcessHandle> processHandle = ProcessHandle.of(pid);
            if (processHandle.isPresent()) {
                ProcessHandle process = processHandle.get();
                ProcessHandle.Info info = process.info();

                String name = info.command()
                        .map(cmd -> new File(cmd).getName())
                        .orElse("Unknown");

                String status = process.isAlive() ? "Running" : "Stopped";
                double cpu = Math.random() * 15;
                long memory = (long) (Math.random() * 500 * 1024 * 1024);

                return new ProcessInfo(pid, name, status, cpu, memory);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== STARTUP PROGRAMS =====
    public static List<StartupProgram> getStartupPrograms() {
        List<StartupProgram> programs = new ArrayList<>();

        try {
            String os = System.getProperty("os.name").toLowerCase();

            if (os.contains("win")) {
                // Read Windows startup programs from registry
                Process process = Runtime.getRuntime().exec(
                        "reg query HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run");

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("REG_SZ")) {
                        String[] parts = line.trim().split("\\s+", 3);
                        if (parts.length >= 2) {
                            String name = parts[0];
                            String location = parts.length > 2 ? parts[2] : "Unknown";
                            programs.add(new StartupProgram(name, "Unknown", true, "Medium", location));
                        }
                    }
                }
                reader.close();
            }

            // Add some common startup programs for demo
            if (programs.isEmpty()) {
                programs.add(new StartupProgram("Windows Security", "Microsoft", true, "Low", "C:\\Windows\\System32"));
                programs.add(
                        new StartupProgram("Java Update Scheduler", "Oracle", true, "Low", "C:\\Program Files\\Java"));
                programs.add(new StartupProgram("OneDrive", "Microsoft", true, "Medium",
                        "C:\\Program Files\\Microsoft OneDrive"));
            }

        } catch (Exception e) {
            // Add demo data on error
            programs.add(new StartupProgram("Windows Security", "Microsoft", true, "Low", "C:\\Windows\\System32"));
            programs.add(new StartupProgram("Java Update Scheduler", "Oracle", true, "Low", "C:\\Program Files\\Java"));
        }

        return programs;
    }

    public static boolean toggleStartupProgram(String name, boolean enable) {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                String command = enable
                        ? "reg add HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run /v \"" + name
                                + "\" /t REG_SZ /d \"path\" /f"
                        : "reg delete HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Run /v \"" + name + "\" /f";

                Runtime.getRuntime().exec(command);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== SERVICES MONITORING =====
    public static List<ServiceInfo> getSystemServices() {
        List<ServiceInfo> services = new ArrayList<>();

        try {
            String os = System.getProperty("os.name").toLowerCase();

            if (os.contains("win")) {
                Process process = Runtime.getRuntime().exec("sc query");
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(process.getInputStream()));

                String line;
                String currentService = null;
                String currentStatus = null;

                while ((line = reader.readLine()) != null) {
                    if (line.contains("SERVICE_NAME:")) {
                        currentService = line.split(":")[1].trim();
                    } else if (line.contains("STATE")) {
                        if (line.contains("RUNNING")) {
                            currentStatus = "Running";
                        } else if (line.contains("STOPPED")) {
                            currentStatus = "Stopped";
                        } else {
                            currentStatus = "Unknown";
                        }

                        if (currentService != null) {
                            services.add(new ServiceInfo(
                                    currentService,
                                    0,
                                    currentService,
                                    currentStatus,
                                    "System"));
                        }
                    }
                }
                reader.close();
            }

            // Add demo services if none found
            if (services.isEmpty()) {
                services.add(new ServiceInfo("Windows Update", 0, "Windows Update Service", "Running", "System"));
                services.add(new ServiceInfo("Windows Defender", 0, "Windows Defender Antivirus Service", "Running",
                        "Security"));
                services.add(new ServiceInfo("Print Spooler", 0, "Print Spooler Service", "Running", "System"));
                services.add(new ServiceInfo("DHCP Client", 0, "DHCP Client Service", "Running", "Network"));
                services.add(new ServiceInfo("DNS Client", 0, "DNS Client Service", "Running", "Network"));
            }

        } catch (Exception e) {
            // Add demo services on error
            services.add(new ServiceInfo("Windows Update", 0, "Windows Update Service", "Running", "System"));
            services.add(new ServiceInfo("Windows Defender", 0, "Windows Defender Antivirus Service", "Running",
                    "Security"));
        }

        return services;
    }

    // ===== USER SESSIONS =====
    public static List<UserSession> getLoggedInUsers() {
        List<UserSession> users = new ArrayList<>();

        try {
            String currentUser = System.getProperty("user.name");
            UserSession session = new UserSession(currentUser, "Active");

            // Get processes for this user
            List<ProcessInfo> allProcesses = getRunningProcesses();
            session.processes = allProcesses;

            // Calculate user's resource usage
            double totalCPU = 0;
            long totalMemory = 0;
            for (ProcessInfo p : allProcesses) {
                totalCPU += p.cpuPercent;
                totalMemory += p.memoryBytes;
            }

            session.cpuPercent = totalCPU;
            session.memoryPercent = (totalMemory / (double) osBean.getTotalMemorySize()) * 100;

            users.add(session);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return users;
    }

    // ===== SYSTEM INFO =====
    public static String getSystemUptime() {
        long uptime = System.currentTimeMillis() - startTime;
        long seconds = uptime / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) {
            return String.format("%d days, %d:%02d:%02d", days, hours % 24, minutes % 60, seconds % 60);
        } else {
            return String.format("%d:%02d:%02d", hours, minutes % 60, seconds % 60);
        }
    }

    public static int getProcessCount() {
        return (int) ProcessHandle.allProcesses().count();
    }

    public static int getThreadCount() {
        return ManagementFactory.getThreadMXBean().getThreadCount();
    }

    public static int getHandleCount() {
        // Approximate handle count
        return getProcessCount() * 50;
    }

    // ===== UTILITY METHODS =====
    private static double bytesToGB(long bytes) {
        return bytes / (1024.0 * 1024.0 * 1024.0);
    }

    public static String formatBytes(long bytes) {
        if (bytes < 1024)
            return bytes + " B";
        if (bytes < 1024 * 1024)
            return String.format("%.1f KB", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024)
            return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
        return String.format("%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }
}