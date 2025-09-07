# Smart Inventory & Billing System (Java Swing + SQLite)

A minimal desktop application demonstrating:
- Java Swing GUI
- JDBC + SQLite persistence
- Products, Customers CRUD
- Simple Billing / Invoice creation

## Requirements
- Java 11+ (JDK)
- sqlite-jdbc driver (the project uses the `org.sqlite.JDBC` driver)
  - Download the jar `sqlite-jdbc-3.36.0.3.jar` (or newer) and place it in the project folder or add to classpath.

## Run (simple)
Compile and run with command line:

```bash
# from project root
javac -cp ".:sqlite-jdbc-3.36.0.3.jar" src/com/inventory/*.java -d out
java -cp "out:sqlite-jdbc-3.36.0.3.jar" com.inventory.Main
```

On Windows replace `:` with `;` in classpath.

## GitHub
To add to your GitHub repo:

```bash
cd smart_inventory_project
git init
git add .
git commit -m "Initial Smart Inventory & Billing System"
git branch -M main
git remote add origin <YOUR_GIT_URL>
git push -u origin main
```

I can help prepare a GitHub Actions workflow or a build script if you want.

## Notes
- Login credentials: `admin` / `admin`
- Database file `inventory.db` will be created in the project directory upon first run.
