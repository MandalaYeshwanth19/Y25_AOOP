CO2 – M3 CASE STUDY JAVA SOLUTIONS
=================================

Each folder contains a complete, runnable Java example for one case study.

Requirements:
- JDK 17 or later (Case Study 3 uses sealed classes).
- Save/keep the folder structure as provided.

Compile and run each case study from its own folder:

Case Study 1:
  javac *.java
  java ParkingContractTest

Case Study 2:
  javac BankingDemo.java
  java BankingDemo

Case Study 3:
  javac CourseRegistrationDemo.java
  java CourseRegistrationDemo

Case Study 4:
  javac PaymentContractDemo.java
  java PaymentContractDemo

Case Study 5:
  javac HospitalManagementDemo.java
  java HospitalManagementDemo

Notes:
- These are complete illustrative implementations for the five scenarios in the supplied
  CO2 case-study document. They include runnable main methods and contract tests where
  the question asks for testing.
- Case Study 1 and 4 include deliberately defective saboteur implementations to show
  how contract tests detect violations.
- Case Study 2 keeps FixedDepositAccount outside the ordinary BankAccount abstraction,
  because an account that cannot support ordinary withdrawal should not be forced into
  an abstraction that promises withdrawal.
