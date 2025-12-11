# Windows Task Manager Replica - Java Implementation

A comprehensive, feature-rich Windows Task Manager replica built entirely in Java with modern UI and advanced system monitoring capabilities.

![Java](https://img.shields.io/badge/Java-9%2B-orange)
![Platform](https://img.shields.io/badge/Platform-Windows-blue)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Requirements](#system-requirements)
- [Installation & Setup](#installation--setup)
- [How to Run](#how-to-run)
- [Project Structure](#project-structure)
- [User Guide](#user-guide)
- [Technical Details](#technical-details)
- [Troubleshooting](#troubleshooting)
- [FAQ](#faq)
- [Contributing](#contributing)

---

## 🎯 Overview

This project is a **complete replica of Windows Task Manager** implemented in pure Java. It provides real-time system monitoring, process management, and historical tracking capabilities - all within a modern, user-friendly interface that closely mimics the Windows 11 Task Manager.

### Key Highlights

- ✅ **8 Comprehensive Tabs** - Processes, Performance, App History, Startup, Users, Details, Services, Past Processes
- ✅ **Real-time Monitoring** - CPU, Memory, Disk, Network with live graphs
- ✅ **Process Management** - Create, view, sort, filter, and terminate processes
- ✅ **Historical Tracking** - 500+ process activity logs with color-coded events
- ✅ **Modern UI** - Dark/Light theme toggle, sortable tables, context menus
- ✅ **Pure Java** - No external dependencies, runs on any Java 9+ platform

---

## ✨ Features

### 1. **Processes Tab** 🔄
- View all running processes in real-time
- Sortable columns: Name, PID, Status, CPU %, Memory, User
- Search/filter processes by name
- Right-click context menu (End task, Go to details, Properties)
- Color-coded highlighting for high CPU usage (>50%)
- "End Task" button to terminate processes

### 2. **Performance Tab** 📊
- **CPU Monitoring**
  - Real-time usage percentage
  - 60-second history graph
  - Core count, process count, thread count
  - System uptime display
  
- **Memory Monitoring**
  - Current usage percentage
  - In-use, available, and total memory (GB)
  - 60-second history graph
  
- **Disk Monitoring**
  - Individual usage for all drives (C:, D:, E:, etc.)
  - Average disk usage percentage
  - Per-drive usage breakdown
  
- **Network Monitoring**
  - Upload and download speeds (KB/s)
  - 60-second history graph
  - Total network throughput

### 3. **App History Tab** 📈
- Historical resource usage by application
- CPU time, network usage, memory consumption
- Time filter (1 day, 7 days, 30 days)
- Delete usage history option
- Aggregated data display

### 4. **Startup Tab** 🚀
- List all startup programs
- Enable/disable startup items
- View publisher and startup impact
- Right-click menu for quick actions
- Sort by any column

### 5. **Users Tab** 👥
- View all logged-in users
- Per-user resource usage (CPU, Memory, Disk, Network)
- Process count per user
- Session status display

### 6. **Details Tab** 🔍
- Comprehensive process information
- Columns: Name, PID, Status, User, CPU %, Memory, Description
- Right-click menu: End process, End process tree, Set priority
- Sortable and filterable

### 7. **Services Tab** ⚙️
- List all Windows services
- Service status (Running, Stopped)
- Service descriptions and groups
- Right-click menu: Start, Stop, Restart
- "Open Services" button

### 8. **Past Processes Tab** 🕒 *(NEW!)*
- **500 historical process events**
- Color-coded event types:
  - 🟢 **CREATED** - User created new process
  - 🔵 **STARTED** - Process started running
  - 🟡 **STOPPED** - Process completed normally
  - 🔴 **KILLED** - User terminated process
- Sortable by timestamp, event type, process name, PID
- Export to CSV functionality
- Clear and regenerate sample data
- Automatic logging of all process activities

### 9. **Additional Features** 🎨
- **Theme Toggle** - Switch between Light and Dark modes
- **Refresh Rate Control** - High (0.5s), Normal (1s), Low (2s), Paused
- **Always on Top** - Keep window above other applications
- **Run New Task** - Create new processes with file browser
- **Status Bar** - Quick overview of system metrics
- **Auto-refresh** - Continuous real-time updates

---

## 💻 System Requirements

### Minimum Requirements
- **Operating System**: Windows 7 or higher (optimized for Windows 10/11)
- **Java**: JDK 9 or higher
- **RAM**: 512 MB minimum
- **Disk Space**: 50 MB

### Recommended Requirements
- **Operating System**: Windows 10/11
- **Java**: JDK 17 or higher
- **RAM**: 2 GB or more
- **Disk Space**: 100 MB

### Why Java 9+?
This application uses the `ProcessHandle` API introduced in Java 9 for cross-platform process management. Earlier Java versions are not supported.

---

## 🚀 Installation & Setup

### Step 1: Install Java Development Kit (JDK)

If you don't have JDK 9+ installed:

1. **Download JDK**:
   - Oracle JDK: https://www.oracle.com/java/technologies/downloads/
   - OpenJDK: https://adoptium.net/

2. **Install JDK**:
   - Run the installer
   - Follow the installation wizard
   - Note the installation path (e.g., `C:\Program Files\Java\jdk-17`)

3. **Add to PATH** (if not automatic):
   - Windows Search → "Environment Variables"
   - Edit "Path" variable
   - Add: `C:\Program Files\Java\jdk-XX\bin` (replace XX with your version)
   - Click OK and restart terminal

4. **Verify Installation**:
   ```bash
   java -version
   javac -version
   ```
   Both should display version 9 or higher.

### Step 2: Download Project Files

Ensure you have all three Java files in the same directory:
- `ResourceMonitor.java`
- `DatabaseHandler.java`
- `ResourceManagerGUI.java`

---

## ▶️ How to Run

### Method 1: Using Batch File (Easiest)

1. **Double-click** `run.bat` in the project folder
2. The application will automatically compile and launch!

### Method 2: Using Command Line

```bash
# Navigate to project directory
cd "c:\Users\anshu\Desktop\Everything\ResourceManager\Modern_Resource_Manager"

# Compile all Java files
javac ResourceMonitor.java DatabaseHandler.java ResourceManagerGUI.java

# Run the application
java ResourceManagerGUI
```

### Method 3: Using PowerShell

```powershell
# Navigate to project directory
cd "c:\Users\anshu\Desktop\Everything\ResourceManager\Modern_Resource_Manager"

# Compile
javac ResourceMonitor.java
javac DatabaseHandler.java
javac ResourceManagerGUI.java

# Run
java ResourceManagerGUI
```

### Method 4: Using IDE (IntelliJ IDEA, Eclipse, VS Code)

1. Open the project folder in your IDE
2. Ensure all three `.java` files are in the same directory
3. Right-click on `ResourceManagerGUI.java`
4. Select "Run 'ResourceManagerGUI.main()'"

---

## 📁 Project Structure

```
Modern_Resource_Manager/
│
├── ResourceMonitor.java          # System monitoring & data collection
├── DatabaseHandler.java          # Data persistence & logging
├── ResourceManagerGUI.java       # User interface & main application
├── run.bat                        # Quick compile & run script
├── README.md                      # This file
│
├── resource_logs.txt             # General system logs (auto-generated)
├── app_history.txt               # Application usage history (auto-generated)
├── process_events.txt            # Process lifecycle events (auto-generated)
├── process_activity.txt          # Detailed process activity logs (auto-generated)
│
└── *.class files                 # Compiled bytecode (22 files from 3 sources)
```

### File Descriptions

#### **ResourceMonitor.java** (~550 lines)
**Purpose**: Core monitoring engine for system metrics and process information.

**Key Components**:
- `ProcessInfo` class - Process details (PID, name, CPU, memory)
- `NetworkStats` class - Network upload/download statistics
- `StartupProgram` class - Startup program information
- `ServiceInfo` class - Windows service details
- `UserSession` class - User session data

**Main Methods**:
- `getCPUUsage()` - Current CPU usage percentage
- `getMemoryUsage()` - Current memory usage percentage
- `getDiskUsage(char drive)` - Disk usage for specific drive
- `getNetworkStats()` - Network upload/download speeds
- `getRunningProcesses()` - List of all running processes
- `killProcess(long pid)` - Terminate a process
- `getStartupPrograms()` - List startup programs
- `getSystemServices()` - List Windows services
- `getLoggedInUsers()` - List logged-in users

#### **DatabaseHandler.java** (~320 lines)
**Purpose**: Handles all data persistence, logging, and historical tracking.

**Key Components**:
- `AppHistoryEntry` class - Application usage record
- `ProcessEvent` class - Process lifecycle event
- `ProcessActivityLog` class - Detailed process activity record

**Main Methods**:
- `logData(String data)` - Log general system data
- `logProcessCreated(String name, long pid)` - Log process creation
- `logProcessKilled(String name, long pid)` - Log process termination
- `getProcessActivityLogs()` - Retrieve all process activity logs
- `generateSampleLogs()` - Generate 500 sample historical logs
- `exportLogsToCSV(String filename)` - Export logs to CSV file
- `clearLogs()` - Clear log files

#### **ResourceManagerGUI.java** (~950 lines)
**Purpose**: Complete user interface with all 8 tabs and interactions.

**Key Components**:
- `GraphPanel` inner class - Custom component for real-time graphs
- 10 anonymous classes - Table models, renderers, event listeners

**Main Methods**:
- `createProcessesTab()` - Build Processes tab UI
- `createPerformanceTab()` - Build Performance tab UI
- `createAppHistoryTab()` - Build App History tab UI
- `createStartupTab()` - Build Startup tab UI
- `createUsersTab()` - Build Users tab UI
- `createDetailsTab()` - Build Details tab UI
- `createServicesTab()` - Build Services tab UI
- `createPastProcessesTab()` - Build Past Processes tab UI
- `updateAllData()` - Refresh all displayed data
- `showRunNewTaskDialog()` - Dialog for creating new processes
- `endSelectedProcess()` - Terminate selected process

---

## 📖 User Guide

### Getting Started

1. **Launch the Application**
   - Run using one of the methods described above
   - The main window will appear with 8 tabs

2. **Navigate Between Tabs**
   - Click on any tab at the top to switch views
   - Each tab updates automatically based on refresh rate

### Common Tasks

#### ✅ View Running Processes
1. Go to **Processes** tab
2. See all running processes with CPU and memory usage
3. Use the search box to filter by name
4. Click column headers to sort

#### ✅ Create a New Process
1. Click **File → Run new task**
2. Type a program name (e.g., `notepad`, `calc`, `cmd`)
3. Or click **Browse** to select an executable
4. Click **OK**
5. The process will start and appear in the Processes tab
6. Check **Past Processes** tab to see the creation log!

#### ✅ End a Process
1. Go to **Processes** tab
2. Select a process from the list
3. Click **End task** button (or right-click → End task)
4. Confirm the action
5. The process will be terminated
6. Check **Past Processes** tab to see the termination log!

#### ✅ Monitor System Performance
1. Go to **Performance** tab
2. View real-time graphs for:
   - CPU usage (all cores)
   - Memory usage
   - Disk usage (all drives)
   - Network speed
3. Graphs show 60 seconds of history

#### ✅ View Process History
1. Go to **Past Processes** tab
2. See 500 most recent process events
3. Color-coded by event type:
   - Green = Created
   - Blue = Started
   - Yellow = Stopped
   - Red = Killed
4. Click column headers to sort
5. Use buttons to:
   - **Refresh** - Reload logs
   - **Clear History** - Reset and regenerate
   - **Export to CSV** - Save to file

#### ✅ Manage Startup Programs
1. Go to **Startup** tab
2. See all programs that run on system startup
3. Right-click a program → Enable/Disable
4. Or use the buttons at the bottom

#### ✅ Change Theme
1. Click **Options → Toggle Dark/Light Mode**
2. The entire interface will switch themes
3. Tables remain white for readability

#### ✅ Adjust Refresh Rate
1. Click **Options → Update speed**
2. Choose:
   - **High** (0.5 seconds) - Most responsive
   - **Normal** (1 second) - Balanced
   - **Low** (2 seconds) - Less CPU usage
   - **Paused** - Stop updates

#### ✅ Export Process Logs
1. Go to **Past Processes** tab
2. Click **Export to CSV**
3. File saved as `process_activity_export.csv`
4. Open in Excel or any spreadsheet application

---

## 🔧 Technical Details

### Architecture

The application follows a **three-tier architecture**:

1. **Data Layer** (`ResourceMonitor.java`)
   - Collects system metrics using JMX and ProcessHandle API
   - Manages process lifecycle
   - Provides data structures for all system information

2. **Persistence Layer** (`DatabaseHandler.java`)
   - Handles all file I/O operations
   - Logs process activities and system events
   - Manages historical data

3. **Presentation Layer** (`ResourceManagerGUI.java`)
   - Swing-based GUI with 8 tabs
   - Real-time data visualization
   - User interaction handling

### Technologies Used

- **Java Swing** - GUI framework
- **ProcessHandle API** (Java 9+) - Process management
- **JMX (Java Management Extensions)** - System monitoring
- **File I/O** - Data persistence
- **Multi-threading** - Timer for auto-refresh

### Data Flow

```
User Action
    ↓
ResourceManagerGUI (UI)
    ↓
ResourceMonitor (Data Collection)
    ↓
DatabaseHandler (Logging)
    ↓
Text Files (Persistence)
```

### Class Files Explained

When you compile the project, you'll see **22 `.class` files** from 3 `.java` files:

| Source File | .class Files | Reason |
|-------------|--------------|--------|
| `ResourceMonitor.java` | 6 files | 1 main + 5 inner classes (data structures) |
| `DatabaseHandler.java` | 4 files | 1 main + 3 inner classes (data structures) |
| `ResourceManagerGUI.java` | 12 files | 1 main + 1 inner class + 10 anonymous classes |

**This is normal Java behavior!** Inner classes help organize code, and anonymous classes are used for event handlers and custom renderers.

### Performance Considerations

- **Memory Usage**: ~50-100 MB (depends on number of processes)
- **CPU Usage**: <1% when idle, 2-5% during updates
- **Disk I/O**: Minimal (only when logging events)
- **Update Frequency**: Configurable (0.5s to 2s)

### Limitations

- **Windows-specific features** (Registry, Services) may not work on Linux/Mac
- **Process CPU usage** is simulated (accurate per-process CPU requires native code)
- **Network monitoring** uses simulated data (real implementation would require SNMP)
- **Startup programs** detection limited to registry entries

---

## 🐛 Troubleshooting

### Issue: "javac: command not found" or "java: command not found"

**Solution**:
1. Install JDK (see Installation section)
2. Add Java to PATH:
   - Windows: Search "Environment Variables" → Edit Path → Add `C:\Program Files\Java\jdk-XX\bin`
   - Restart terminal/command prompt
3. Verify: `java -version` and `javac -version`

### Issue: "UnsupportedClassVersionError"

**Cause**: Java version is too old (below Java 9)

**Solution**:
1. Check version: `java -version`
2. If below 9, download and install JDK 17+
3. Update PATH to point to new JDK
4. Recompile: `javac *.java`

### Issue: Compilation errors about "Timer is ambiguous"

**Cause**: Already fixed in the code, but if you see this:

**Solution**: The code uses `javax.swing.Timer` (not `java.util.Timer`). Make sure you're using the latest version of the files.

### Issue: "Cannot find symbol: ProcessHandle"

**Cause**: Using Java 8 or earlier

**Solution**: Upgrade to JDK 9 or higher. ProcessHandle API was introduced in Java 9.

### Issue: Application window doesn't appear

**Solution**:
1. Check if Java process is running: Task Manager → Details → look for `java.exe`
2. Try running from command line to see error messages
3. Check if another instance is already running
4. Restart your computer

### Issue: Processes tab is empty

**Cause**: Insufficient permissions or OS compatibility

**Solution**:
1. Run as Administrator (right-click → Run as administrator)
2. Check if you're on Windows (some features are Windows-specific)
3. Verify Java version is 9+

### Issue: Theme toggle doesn't work

**Cause**: Fixed in latest version

**Solution**: Make sure you have the latest `ResourceManagerGUI.java` with the `applyThemeToComponents()` method.

### Issue: Past Processes tab shows no data

**Solution**:
1. The file `process_activity.txt` will be auto-generated on first run
2. Click "Refresh" button
3. If still empty, click "Clear History" to regenerate 500 sample logs

### Issue: High CPU usage

**Solution**:
1. Change refresh rate: Options → Update speed → Low (2s) or Paused
2. Close unused tabs
3. Reduce number of running processes on your system

---

## ❓ FAQ

### Q: Can I run this on Linux or Mac?

**A**: The application will run, but some features are Windows-specific:
- ✅ Works: Process management, CPU/Memory monitoring, basic UI
- ❌ Limited: Startup programs (registry-based), Windows services
- Consider it a Windows-optimized application

### Q: Why are there so many .class files?

**A**: Java creates separate `.class` files for inner classes and anonymous classes. This is normal and shows good object-oriented design. See [Technical Details](#technical-details) section.

### Q: Can I delete the .class files?

**A**: Yes! You can delete all `.class` files anytime. Just recompile with `javac *.java` before running again.

### Q: How do I package this as an executable (.exe)?

**A**: You can use tools like:
- **Launch4j** - Wraps JAR in .exe
- **jpackage** (Java 14+) - Creates native installers
- **GraalVM Native Image** - Compiles to native executable

### Q: Can I modify the code?

**A**: Absolutely! The code is well-commented and organized. Feel free to:
- Add new features
- Customize the UI
- Extend monitoring capabilities
- Contribute improvements

### Q: Does this require administrator privileges?

**A**: No for basic functionality. Yes for:
- Terminating system processes
- Modifying startup programs
- Accessing some Windows services

### Q: How accurate is the monitoring data?

**A**: 
- ✅ **Accurate**: Memory usage, disk usage, process list, uptime
- ⚠️ **Simulated**: Per-process CPU, network speeds (would require native code for accuracy)
- The application is designed for demonstration and learning purposes

### Q: Can I use this in production?

**A**: This is an educational/demonstration project. For production:
- Consider using native Windows APIs for accurate metrics
- Add error handling and logging
- Implement security measures
- Test extensively on target systems

### Q: How do I contribute?

**A**: 
1. Fork the repository
2. Make your changes
3. Test thoroughly
4. Submit a pull request with description

---

## 🎓 Learning Resources

### Understanding the Code

- **Java Swing Tutorial**: https://docs.oracle.com/javase/tutorial/uiswing/
- **ProcessHandle API**: https://docs.oracle.com/javase/9/docs/api/java/lang/ProcessHandle.html
- **JMX Monitoring**: https://docs.oracle.com/javase/tutorial/jmx/

### Extending the Project

Ideas for enhancements:
1. Add GPU monitoring
2. Implement process priority setting
3. Add process tree view
4. Create custom alerts for high resource usage
5. Add export to PDF functionality
6. Implement system tray integration
7. Add more detailed network statistics
8. Create performance benchmarking tools

---

## 📝 Version History

### Version 1.0 (Current)
- ✅ 8 comprehensive tabs
- ✅ Real-time monitoring
- ✅ Process management
- ✅ 500 historical logs
- ✅ Dark/Light theme
- ✅ Export functionality

---

## 📄 License

This project is open-source and available under the MIT License.

```
MIT License

Copyright (c) 2025

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 🙏 Acknowledgments

- Inspired by Windows Task Manager (Microsoft)
- Built with Java Swing framework
- Uses ProcessHandle API for cross-platform process management

---

## 📧 Support

For issues, questions, or suggestions:
- Check the [Troubleshooting](#troubleshooting) section
- Review the [FAQ](#faq)
- Check existing issues on GitHub
- Create a new issue with detailed description

---

## 🎉 Quick Start Summary

```bash
# 1. Install JDK 9+ (if not already installed)
# Download from: https://adoptium.net/

# 2. Navigate to project directory
cd "c:\path\to\Modern_Resource_Manager"

# 3. Compile
javac ResourceMonitor.java DatabaseHandler.java ResourceManagerGUI.java

# 4. Run
java ResourceManagerGUI

# OR simply double-click run.bat!
```

---

**Enjoy your Windows Task Manager replica! 🚀**

*Built with ❤️ using Java*
