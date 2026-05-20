Personal Finance Manager (Java)

Beginner-friendly Personal Finance Manager.

Build & run (simple):

1. Build with Maven:

   mvn -q -DskipTests package

2. Run:

   java -jar target/personal-finance-manager-0.1.0.jar

Alternatively compile with `javac` and run `java`.

Files created:
- src/main/java/financemanager/model/Transaction.java
- src/main/java/financemanager/model/TransactionType.java
- src/main/java/financemanager/core/FinanceManager.java
- src/main/java/financemanager/App.java
- data/transactions.csv

Next: implement Swing GUI.

Expense Analytics (JFreeChart)
------------------------------
This project includes an Expense Analytics dialog that uses JFreeChart to render
an expense-category pie chart. To enable the feature, download the JFreeChart JAR
and its dependencies and place them in the `lib/` folder at the project root.

Recommended files to add to `lib/`:
- jfreechart-1.5.4.jar
- jcommon-1.0.23.jar (if required by the JFreeChart distribution)

Build & run (Windows CMD) using included helper script:
```bat
build_and_run.cmd
```

Manual compile example (Windows CMD):
```bat
javac -d out -cp lib/jfreechart-1.5.4.jar;lib/jcommon-1.0.23.jar @sources.txt
java -cp out;lib/jfreechart-1.5.4.jar;lib/jcommon-1.0.23.jar financemanager.App
```

If you don't add the jars the GUI will still run but the Expense Analytics button
will show instructions telling you how to add JFreeChart to the classpath.
