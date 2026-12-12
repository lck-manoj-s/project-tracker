# Tasks & MR Tracker

## Table of Contents

- [Overview](#overview)
- [Technology Stack](#technology-stack)
- [Features](#features)
- [Project Structure](#project-structure)
- [Installation](#installation)
- [Usage](#usage)

## Overview

Tasks & MR Tracker is a small Spring Boot web app for tracking engineering tasks and the merge requests (MRs) that close them. It records task and MR status changes over time, shows a dashboard of progress, and includes a time sheet for logging work.

The app has no separate frontend build. Pages are server-rendered JSPs that share one design system, so every page looks and behaves the same way.

## Technology Stack

- Java 17, Spring Boot 3.2.5 (Spring MVC, Spring Data JPA / Hibernate)
- MySQL (`mysql-connector-j`), with the schema managed by Hibernate (`ddl-auto=update`)
- JSP and JSTL views, Bootstrap 5 and Bootstrap Icons, and Chart.js (with the datalabels plugin) for charts
- Lombok
- Packaged as a WAR and deployed to Tomcat 10 for day-to-day ("live") use

## Features

- **Tasks:** each task has a description, priority (`Low`, `Medium`, `High`), an optional due date, and a status. Statuses are `Yet to Start` → `Identifying Issue` → `Fixing` → `MR Created` → `Done`, plus `Reworking`, `Halted`, and `Paused`. Every status change is recorded in the task history.
- **Task list tabs:** `Active`, `Completed` (Done), and `Parked` (Halted and Paused). Priority appears as a colored left-edge bar on each row, and linked MRs appear as product-colored pills.
- **Merge requests:** each MR belongs to a product (`Payroll`, `Books`, `Spend`, `Calculator`, `I18N`, `ZERP Entity Meta`, or `Edition Matrix`) and moves through one pipeline: `New` → `Reviewed` → `DI Completed` → `TU` → `GTM` → `RTM` → `Merged`. Every stage change is recorded in the MR history.
- **MR tabs:** `Payroll`, `Books`, and `Other MRs`. The Other tab lists every product without its own tab (currently Spend, Calculator, I18N, ZERP Entity Meta, and Edition Matrix) and shows a Product column. Filters cover status, linked state, and the Can Ignore flag.
- **TU approvals:** each MR can have approvers (managed on the `/approvers` page). TU is the thumbs-up step between DI and GTM. It is done once every assigned approver has approved, and GTM and later stages can't be set until then. Approvers are ticked off on the MR's edit page.
- **Can Ignore:** an MR can be flagged as ignorable. Ignorable MRs are counted separately on the dashboard and are left out of the active pipeline charts.
- **Deployment tracking:** each MR has a deployment status (`Not Deployed`, `Local`, `Pre`, `IDC`), with timestamps for each environment. The Activity page has a Deployment tab for these changes.
- **Multiple MRs per task:** a task can have any number of linked MRs in any product mix. An MR belongs to at most one task.
- **Parent MR chains:** an MR can link to a parent MR, for example a backport or follow-up. The chain icon opens the ancestor chain, and the children icon lists MRs that point to this one.
- **Dashboard (`/dashboard`):** one page with summary numbers, a tabbed status breakdown (Tasks, or Merge requests by status and by product), a grouped MR attention card, a monthly chart of tasks completed and MRs merged, and the time sheet charts.
- **MR attention card:** groups Not reviewed, Ready for GTM, and Ready for RTM MRs. Not reviewed and Ready for GTM rows can be selected and copied as `[MR number](link) - description`.
- **Activity (`/history`):** a filterable, paginated audit log with Tasks, Merge Requests, and Deployment tabs.
- **Time Sheet (`/timesheet`):** log an activity with start and end times, optionally linked to a task. Entries are grouped by day, with per-day, today, and this-week totals, plus a count of entries with a missing end time. The list is filterable by task and exportable to CSV.
- **Weekly Report (`/timesheet/report`):** week-by-week hours with a task breakdown, a daily chart, and a detailed log.
- **Search:** the top-bar search finds tasks and MRs by number, name, or description.

## Project Structure

```
TasksAndMR/
├── src/main/java/com/manoj/tasksmr/
│   ├── controller/      Spring MVC controllers (Task, Mr, Dashboard, History, TimeSheet,
│   │                    Search, Home, error) and ProductModelAdvice, which exposes the
│   │                    product list to every view
│   ├── model/           JPA entities: Task, MergeRequest, TaskStatusHistory, MrStatusHistory,
│   │                    DeploymentStatusHistory, TimeSheetEntry
│   ├── repository/      Spring Data repositories
│   ├── service/         Business logic (TaskService, MrService, TimeSheetService, implementations)
│   ├── specification/   JPA Specifications for dynamic filtering
│   ├── dto/             Filter DTOs and save-result wrappers
│   └── enums/           TaskStatus, MrStatus, DeploymentStatus, Priority, Product, MrLinked
├── src/main/resources/
│   ├── application.properties         Shared config (JPA, JSP, logging), default profile
│   ├── application-local.properties   Local dev datasource
│   └── application-live.properties    Live (Tomcat-deployed) datasource
├── src/main/webapp/
│   ├── css/                           Shared stylesheets: lists, task-list, timesheet, forms
│   └── WEB-INF/views/                 JSP views: tasks/, mr/, history/, timesheet/,
│                                      dashboard.jsp, layout/
└── deploy.sh                          Builds the WAR and deploys it to a local Homebrew Tomcat
```

Shared styles live in `src/main/webapp/css/`. `lists.css` holds pills, segmented tabs, filter bars, pager buttons, panel headers, and pipeline steps. `task-list.css` holds priority bars, `timesheet.css` holds day headers and log rows, and `forms.css` holds form layout. Page-specific logic stays in each JSP.

Products are defined in `Product.java`. Each product has a display name and a pill color. Tabs, dropdowns, filters, dashboard breakdowns, and pill colors all read from that list, so adding a product means adding one enum entry.

## Installation

### Prerequisites

- Java 17
- Maven
- MySQL running at `localhost:3306`, with a `root` user that has no password (or update `application.properties` to match your setup)

### Database profiles

The app uses Spring profiles so local development never touches live data:

- **`local`** (default, used by `mvn spring-boot:run`, an IDE, or a plain `java -jar`) uses the `project_tracker` database.
- **`live`** (used by the Tomcat-deployed instance) uses the `project_tracker_live` database.

Both databases are created on first connection, and Hibernate builds the schema from the entities, so nothing needs to be run by hand. To force the `live` profile outside Tomcat:

```
java -Dspring.profiles.active=live -jar target/tasks-mr-tracker-1.0.0.war
```

### Running locally

```
mvn spring-boot:run
```

The app starts on **http://localhost:8081** with the `local` profile.

### Deploying to live

`deploy.sh` builds the WAR, copies it into the Homebrew Tomcat 10 `webapps` folder, and sets the `live` profile in Tomcat's `setenv.sh` on first run.

```
./deploy.sh
```

## Usage

### Getting started

1. Start the app with `mvn spring-boot:run` and open http://localhost:8081. It opens on the Dashboard.
2. Create your first task from the sidebar's **New task** button or with `Ctrl+T`. Give it a description, a priority, and optionally a due date.
3. Add the MRs that close it with **New MR** (`Ctrl+M`). Pick the product, paste the MR link, and link it to the task. A task can have MRs from several products.
4. Move MRs through the pipeline (`New` → `Reviewed` → `DI Completed` → `GTM` → `RTM` → `Merged`) and update task status as work progresses. Each change is recorded automatically in the history.
5. Log time as you work with **Add time entry** (`Ctrl+L`). Entries can be linked to a task, and an entry without an end time is flagged until you close it.
6. Open the Dashboard to see where everything stands.

### What you get out of it

- **One place for task and MR status:** instead of checking each MR in its own tool, you see which tasks are waiting, which MRs need review, which are ready for GTM or RTM, and what is still unmerged, all on one page.
- **Less chasing:** the MR attention card lists MRs by stage, and you can select and copy the ones that need review or GTM in one click, formatted as `[MR number](link) - description` for posting.
- **A history you can trust:** every task and MR status change and every deployment move is logged, so you can answer "when did this move?" and see how long each stage took.
- **Time tracking tied to work:** time sheet entries link to tasks, so you can see hours per task, per day, and per week, and export them to CSV.
- **Early warnings:** missing end times on time entries are counted and flagged, and ignorable MRs are kept out of the active pipeline charts so they don't skew the numbers.
- **Fast navigation:** keyboard shortcuts cover search, every page, and creating tasks, MRs, and time entries.

### Keyboard shortcuts

Shortcuts use the Ctrl key alone, with no Shift, Alt, or Cmd.

- `Ctrl+K`: search
- `Ctrl+1` to `Ctrl+6`: Dashboard, Tasks, Merge Requests, Activity, Time Sheet, Reports
- `Ctrl+T`, `Ctrl+M`, `Ctrl+L`: create a task, an MR, or a time entry
- `Ctrl+Q`, `Ctrl+W`, `Ctrl+E`: first, second, and third sub-page of the current section (Tasks: Active, Completed, Parked; MRs: Payroll, Books, Other; Activity: Tasks, MRs, Deployment)

### Interface

- **Sidebar:** collapsible and collapsed by default, with a solid indigo logo tile. It holds the six page links, the search button, the three quick-create actions, and the weekly hours total. Expanding it shows labels and group headings, and the state is remembered in the browser.
- **Colors:** a light indigo background (`#eef0f8`) with white cards. Pills use a shared tinted palette: Payroll is green, Books is purple, Spend is pink, Calculator is amber, I18N is teal, ZERP Entity Meta is blue, and Edition Matrix is coral. Charts use blue for task and time series, teal for MR and daily-trend series, and indigo for hours by task.
