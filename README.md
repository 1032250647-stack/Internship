# Internship Repository

Structured repository for internship **assignments** and **projects**, organized by day (`day1`, `day2`, ...).

## Directory Structure

```text
.
├── assignments/
│   ├── day1/          # Day 1: Java Servlet practice examples (Maven WAR project)
│   └── day2/          # Add future days as day2/, day3/, ...
├── projects/
│   ├── day1/          # Day 1 projects
│   └── day2/          # Add future days as day2/, day3/, ...
├── .gitignore
└── README.md
```

## Day-by-Day Index

### Assignments
- **`assignments/day1/`** — Jakarta Servlet 6.0 / Java 17 Maven WAR project (`ServletProject`) containing servlet examples (`HelloServlet`, `LifeCycleServlet`, `LoginServlet`, `RegisterServlet`, `ActiveUsersServlet`, `AppListener`, etc.), `web.xml`, `login.jsp`, and `register.html`.

### Projects
- **`projects/day1/`** — Ready for Day 1 project files.

## Adding New Days

When starting a new internship day (for example, Day 2):

1. Create `assignments/day2/` and/or `projects/day2/`.
2. Add your project or assignment files inside the corresponding day folder.
3. Commit and push from your local clone:
   ```bash
   git add .
   git commit -m "Add day2 assignment/project"
   git push
   ```
