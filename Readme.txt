================================================================================================================================

make sure u have JDK 21 and maven 3.9+ versions installed on your pc.
also note that the program doesn't run in JDK 25 or higher versions. make sure u install and setup JDK 21.
for installation refer youtube videos.

================================================================================================================================


FOLDER STRUCTURE : 


open windows powershell and copy paste the following code as it is. the folder structure will be created in the D drive in the name Projects.



# --- PROJECT INITIALIZATION FOR ASHWIN (MACE) ---
# 1. Move to D Drive and set up the workspace
Set-Location -Path "D:\" -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path "Projects" -ErrorAction SilentlyContinue
Set-Location -Path "D:\Projects"

# 2. Create the Sovereign Cipher root folder
# Reference: SDG 16 Anonymous Crime Reporting System
$rootName = "sovereign-cipher"
New-Item -ItemType Directory -Path $rootName -Force
Set-Location -Path $rootName

# 3. Create the Java Package Structure (Java 21 / Spring Boot 3.4.x)
# Sub-folders: config, entity, repository, service, controller, dto, exception
$packagePath = "src/main/java/com/sovereigncipher"
$folders = "config", "entity", "repository", "service", "controller", "dto", "exception"

foreach ($f in $folders) {
    New-Item -ItemType Directory -Path "$packagePath/$f" -Force
}

# 4. Create Resources and Static Frontend directory (Tailwind CSS)
New-Item -ItemType Directory -Path "src/main/resources/static" -Force

# 5. Create basic placeholder files as per README
New-Item -ItemType File -Path "pom.xml"
New-Item -ItemType File -Path "src/main/resources/application.properties"

Write-Host "--------------------------------------------------------" -ForegroundColor Cyan
Write-Host "✅ DONE! Structure created at D:\Projects\sovereign-cipher" -ForegroundColor Green
Write-Host "Go get 'em, Ashwin! 🛡️" -ForegroundColor Yellow
Write-Host "--------------------------------------------------------" -ForegroundColor Cyan





===========================================================================================================
The powershell only creates the folder structure for u. its ur duty to insert the respective files in each folder.


### 📂 Folder-by-Folder File List

1. `config/'

This is the "brain" of your security and startup settings. 🧠

* `SecurityConfig.java` — Handles Spring Security and session authentication.
* `DataInitializer.java` — Seeds the initial admin data so you can actually log in.

2. `controller/`

The "traffic cops" that handle incoming HTTP requests. 👮‍♂️

* `PublicReportController.java` — Handles anonymous report submissions.
* `AdminController.java` — Handles all the `/api/admin/**` protected routes.
* `AuthController.java` — Manages login and logout functions.

3. `dto/` (Data Transfer Objects)

The "delivery trucks" that carry data between your frontend and backend. 🚚

* `ApiResponse.java` — The standard JSON wrapper for all responses.
* `ReportSubmitRequest.java` — A Java Record for new reports.
* `ReportResponse.java` — What the user or admin sees when viewing a report.
* `DashboardStats.java` — Carries the numbers for the admin charts.
* `StatusUpdateRequest.java` — Used when an admin changes a case status.
* `LoginRequest.java` — Specifically for handling those admin credentials.

4. `entity/`

The "database blueprints" for your Hibernate/JPA setup. 🗄️

* `CrimeReport.java` — Defines the table structure (Category, Severity, Token, etc.).

5. `exception/`

The "safety net" for when things go wrong. 

* `GlobalExceptionHandler.java` — Ensures your API returns clean JSON errors instead of ugly stack traces.

6. `repository/`

The "bridge" to your database (H2 or PostgreSQL). 🌉

* `CrimeReportRepository.java` — Extends `JpaRepository` to allow searching and saving reports.

7. `service/`

The "engine room" where the actual business logic happens. ⚙️

* `CrimeReportService.java` — Generates those unique `SC-YYYY-XXXXX` tokens.

---

⚠️ Don't Forget the "Lonely" Files!

Besides the folders in your screenshot, you also need these in the **parent folders**:

In `com/sovereigncipher/`**: `SovereignCipherApplication.java` (The entry point).

In `src/main/resources/`**: `application.properties`.

In `src/main/resources/static/`**: Your 4 HTML files (`index`, `reporter`, `admin-login`, `admin-dashboard`).

In D:\Projects\sovereign-cipher\** 'pom.xml' (it will have already created there by the powershell but will be empty)
copy paste the code in pom.xml file (from what i have shared)

while doing this If you see red lines in VS Code, don't panic. Just click 'Yes' to synchronize the Java classpath and run "mvn clean install"







============================================================================================================

TO RUN THE PROGRAM : 

copy paste the following code in windows powershell


# 1. Step into your project territory
Set-Location -Path "D:\Projects\sovereign-cipher"

# 2. Clear out the old 'target' folder and fire up the Spring Boot server
# Use 'clean' to ensure those Lombok getters/setters are freshly generated!
mvn clean spring-boot:run


===========================================================================================================

Now the application is running..
inorder to see the website, copy paste the following in google chrome.

http://localhost:8080/index.html

===========================================================================================================

inorder to login to your dashboard

The Manual Login Info:

Employee ID: EMP-10042

Password: sovereign2025

=============================================================================================================
system fully functional...