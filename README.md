# Internship Repository

Structured repository for internship **practice problems** and **assignments**, organized by day (`day1`, `day2`, ...).

## Directory Structure

```text
.
├── practice-problems/
│   ├── day1/          # Day 1 practice problems (to be added)
│   ├── day2/          # Day 2: Java Servlet practice examples (Maven WAR project)
│   ├── day3/          # Day 3: JSP, EL, JSTL, and custom tags (Maven WAR project)
│   └── day4/          # Day 4: HTML, DOM, AJAX, and jQuery practice examples
├── assignments/
│   ├── day1/          # Day 1: LibraryManagementSystem
│   ├── day2/          # Day 2: bookStore (Maven WAR project)
│   ├── day3/          # Day 3: MarksCalculator & StudentRegistration
│   └── day4/          # Day 4: miniproject.html
├── .gitignore
└── README.md
```

## Day-by-Day Index

### Practice Problems
- **`practice-problems/day1/`** — Ready for Day 1 practice problem files.
- **`practice-problems/day2/`** — Jakarta Servlet 6.0 / Java 17 Maven WAR project (`ServletProject`) containing servlet examples (`HelloServlet`, `LifeCycleServlet`, `LoginServlet`, `RegisterServlet`, `ActiveUsersServlet`, `AppListener`, etc.), `web.xml`, `login.jsp`, and `register.html`.
- **`practice-problems/day3/`** — JSP, Expression Language, JSTL, custom tags (`welcome.tag`), `web.xml`, and `pom.xml`.
- **`practice-problems/day4/`** — HTML, DOM manipulation, events, AJAX, and jQuery practice pages (`index.html`, `dom.html`, `ajax.html`, `todolist.html`, etc.).

### Assignments
- **`assignments/day1/`** — `LibraryManagementSystem` (Java CLI application).
- **`assignments/day2/`** — `bookStore` (Maven WAR project with filters, listener, model, and servlets).
- **`assignments/day3/`** — `MarksCalculator` and `StudentRegistration` (Maven WAR projects).
- **`assignments/day4/`** — `miniproject.html`.

## Adding New Days

When starting a new internship day (for example, Day 5):

1. Create `practice-problems/day5/` and/or `assignments/day5/`.
2. Add your practice problem or assignment files inside the corresponding day folder.
3. Commit and push from your local clone:
   ```bash
   git add .
   git commit -m "Add day5 practice problems/assignments"
   git push
   ```
