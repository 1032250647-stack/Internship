# Internship Repository

Structured repository for internship **assignments** and **projects**, organized by day (`day1`, `day2`, ...).

## Directory Structure

```text
.
├── assignments/
│   ├── day1/          # Day 1 assignments (to be added)
│   └── day2/          # Day 2: Java Servlet practice examples (Maven WAR project)
├── projects/
│   ├── day1/          # Day 1 projects
│   └── day2/          # Add future days as day2/, day3/, ...
├── .gitignore
└── README.md
```

## Day-by-Day Index

### Assignments
- **`assignments/day1/`** — Ready for Day 1 assignment files.
- **`assignments/day2/`** — Jakarta Servlet 6.0 / Java 17 Maven WAR project (`ServletProject`) containing servlet examples (`HelloServlet`, `LifeCycleServlet`, `LoginServlet`, `RegisterServlet`, `ActiveUsersServlet`, `AppListener`, etc.), `web.xml`, `login.jsp`, and `register.html`.

### Projects
- **`projects/day1/`** — Ready for Day 1 project files.

## Adding New Days

When starting a new internship day (for example, Day 3):

1. Create `assignments/day3/` and/or `projects/day3/`.
2. Add your project or assignment files inside the corresponding day folder.
3. Commit and push from your local clone:
   ```bash
   git add .
   git commit -m "Add day3 assignment/project"
   git push
   ```
