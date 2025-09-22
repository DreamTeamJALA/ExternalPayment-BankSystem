# External Payments Module
![Banking_System_External_Payment_Module](src/main/resources/images/Bank_System_illustration.png)

This project was developed by Jala University students for the subject 'Software Development 2'.

## Project Description
### 🌟 Vision

The **External Payment Module** aims to transform the way users interact with their financial obligations beyond traditional banking services. By integrating third-party payment capabilities into the core banking platform, users gain a seamless, secure, and centralized solution for handling external payments such as utilities, subscriptions, or government fees.

Our vision is to **deliver a smart and intuitive financial ecosystem** where users can manage all their payment needs from a single, trusted interface, reducing friction, increasing control, and promoting financial autonomy.

---
### 🎯 Objectives
To fulfill this vision, the module is built around the following key objectives:

- 🔐 **1. Enable Secure Transactions:**
  Ensure that all external payments are handled with robust security mechanisms including authentication, authorization, and encrypted data transmission.

- 🔄 **2. Support Recurring and One-Time Payments:**
  Provide flexible options for users to schedule recurring payments or initiate immediate one-time payments to external service providers.

- 🛠️ **3. Simplify Service Management:**
  Allow users to register, update, and delete third-party services in a user-friendly interface that keeps all external interactions organized and accessible.

- 📈 **4. Offer Full Transaction Traceability:**
  Maintain detailed logs for all payment operations, including success or failure statuses, timestamps, and service details, promoting accountability and transparency.
- 📊 **5. Enhance User Experience:**
  Design an intuitive and responsive interface that supports users in completing their tasks efficiently while reducing the learning curve.

---
### ✅ Summary

The External Payment Module is a strategic component of the Banking System, designed to provide users with greater financial control by enabling smooth and secure interaction with external entities. Through its focused objectives, it ensures operational reliability, security, and a user-centered experience.

## Technologies Used
The project is developed using the following technologies:
- **Java** - the main language for the API’s logic.
- **ORM (Object Relational Mapping)** - is a programming technique that simplifies the interaction between relational databases and object-oriented programming languages.
- **MySQL (Workbench)** - database used to store information on users, properties, and other entities.


## Installation and Configuration
### 📋 Table of Contents
1. [Prerequisites](#Prerequisites)
    1. [Java Version and Maven Version](#Java-Version-and-Maven-Version)
    2. [Repositories Downloads](#Repositories-Downloads)
    3. [IntelliJ IDEA Settings](#IntelliJ-IDEA-Settings)
2. [MySQL Workbench Setup](#MySQL-Workbench-Setup)
    1. [MySQL Server](#MySQL-Server)
    2. [MySQL Workbench](#MySQL-Workbench)
    3. [Environment Settings](#Environment-Settings)
3. [Useful tools](#Useful-tools)
    1. [JSON Generator](#JSON-Generator)
    2. [Consult and Modify queries](#Consult-and-Modify-queries)
---
### Prerequisites
#### Java Version and Maven Version
1. Instalar java 17
   - You can download Java 17 [here.](https://www.oracle.com/java/technologies/downloads/#java17)
   - Verify the correct installation in git bash
   ```bash
    java --version 
    ```
2. Instalar maven 3.9.6
   - You can download Maven 3.9.6 [here.](https://maven.apache.org/download.cgi)
   - Verify the correct installation in git bash
   ```bash
     mvn --version
   ```

---
#### Repositories Downloads
Clone the following repositories:
1. Commons Module
   ```bash
   git clone https://gitlab.com/jala-university1/cohort-4/oficial-es-desarrollo-de-software-2-cssd-125.ga.t1.25.m2/secci-n-e/capstone/commons/commons-module.git
   ```
2. Accounts Module
   ```bash
   git clone https://gitlab.com/jala-university1/cohort-4/oficial-es-desarrollo-de-software-2-cssd-125.ga.t1.25.m2/secci-n-e/capstone/g-accounts/account-module.git
   ```
3. External Payments Module
   ```bash
   git clone https://gitlab.com/jala-university1/cohort-4/oficial-es-desarrollo-de-software-2-cssd-125.ga.t1.25.m2/secci-n-e/capstone/external-payment/external-payment-module.git
   ```

---
#### IntelliJ IDEA Settings
1. Open IntelliJ IDEA and navigate to the directory where you cloned the two repositories.
2. Go to `File > New > Project from Existing Sources`.
3. Select the folder containing the repositories.
4. In the **Import Project** window, choose **Import project from external model > Maven**.
5. Click **Create**.
6. Ensure both repositories are recognized as Maven modules.
7. Go to `File > Project Structure`.
    * **Platform Settings > SDK**: Make sure JDK 17 is selected.
    * **Project Settings > Project**: Ensure the SDK is set to JDK 17.
    * **Project Settings > Modules**: You should see a list of loaded modules, such as `commons-module` and your team's module. (In some cases, the parent directory containing both modules may appear instead.)
---

##### If Modules Are Not Visible

If the modules are not listed, follow these steps for each required module:

1. Click the **"+"** button and select **Import Module**.
2. Choose the module folder (e.g., `commons-module`) and click **OK**.
3. In the **Import Module** window, select **Import module from external model > Maven**.
4. Click **Create**.

For each module:

* In the **Sources** tab: Set *Language Level* to **Project Default**.
* In the **Dependencies** tab: Set *Module SDK* to **Project SDK (17)**.

Click **Apply** and then **OK**.

---

##### Maven Settings

1. Go to `File > Settings`.
2. Navigate to: `Build, Execution, Deployment > Build Tools > Maven`.
3. **Maven home path**: Set this to the path where Maven is installed.
   *(Example: `C:\apache-maven-3.9.4`)*

---

##### Download Maven Dependencies

In the IntelliJ IDEA terminal:

1. Navigate to the `commons-module` folder:

   ```bash
   cd commons-module
   ```

2. Run:

   ```bash
   mvn clean install -U
   ```

   > This command cleans, compiles, and updates the module's dependencies.
   > Wait for the process to finish and verify that it ends with **"BUILD SUCCESS"**.

3. Navigate to the `external-payment-module` folder:

   ```bash
   cd ../{external-payment-module}-module
   ```

4. Run the same command:

   ```bash
   mvn clean install -U
   ```

   > Again, wait for the **"BUILD SUCCESS"** message.

---

### Running the Project

In the terminal, run:

```bash
mvn clean javafx:run
```

---
### MySQL Workbench Setup
#### MySQL Server
1. **Download MySQL Server**:
- Visit the [official MySQL website](https://dev.mysql.com/downloads/mysql/).
- Chose your operating system and download the appropriate installer.

2. **Install MySQL Server**:
- Follow yhe installation wizard:
    1. Select "Developer Default" setup type (recommended)
    2. Configure the server as needed, setting the root password during the installation.
       Tip: Keep your root password secure as you'll need it to connect later.

3. **Set Up MySQL as a Service** (optional but recommended):
- During installation, ensure the option to run MySQL as a service is checked. This allows the server to start automatically with your system.

4. **Verify Installation**:
- Open the terminal (or command prompt) and type:
    ```bash
    mysql --version 
    ```
- If installed correctly, this will display the MySQL version number

5. **Start MySQL Server**:
    - If MySQL does not start automatically, you can start it manually:
    1. On **Linux**
   ```bash
   sudo service mysql start
   ```
    2. On **Windows**:
    - Open the **MySQL Workbench** or the **MySQL Command Line Client**.

---

#### MySQL Workbench
6. **Download and Install MySQL Workbench**:
- You can download MySQL Workbench from the official website: [MySQL Workbench Download](https://dev.mysql.com/downloads/workbench/).
- Follow the installation instructions for your operating system.

7. **Create a New MySQL Connection**:
- Open MySQL Workbench.
- Click on the "Database" menu and select "Connect to Database".
- In the "Setup New Connection" dialog, enter your MySQL server's connection details (e.g., host, port, username, and password).
- Test the connection and click "OK" to save the connection.

#### Environment Settings
8. **Load the Initial Database**:
- In the folder **tools**, locate the file named `db.sql`. This file contains the initial SQL script to set up the database.
- Open MySQL Workbench and select the connection you created earlier.
- Open the `db.sql` file:
    1. Click on the "File" menu and select "Open SQL Script".
    2. Navigate to the `db.sql` file and open it.
- Execute the SQL script:
    1. Click the lightning bolt icon ("Execute the selected portion of the script") to run the script.
    2. The script will create the database.

9. **Verify the Database**:
- After running the script, you can verify that the database was created successfully:
    1. In MySQL Workbench, go to the "Schemas" tab on the left panel.
    2. You should see a new schema (database) created with the name "bank_system".
    3. You initialize the program to create the necessary tables.

10. **Setting the `persistence.xml` file**
- To start running the project, is necessary to set the persistance file with the correct data so it can create succesfully all the tables using ORM.
- In order to run successfully our project, please follow the next steps:
    1. Open the `persistence.xml.example` file located in `src/main/resources/META-INF`.
  2. Copy the content.
  3. Create a file **IN THE SAME FOLDER** named **EXACTLY** `persistence.xml`.
  4. Paste the content.
  5. Modify the following lines:
     - `<property name="jakarta.persistence.jdbc.user" value="root"/>` - change `root` value if necessary.
     - `<property name="jakarta.persistence.jdbc.password" value="password"/>` - change `password` value to the password used.

---
### Useful tools
In the folder **tools**, you can find the following files that may boost your experience since it's a demo version.

---
#### JSON generator
1. You can find the file `JSON_rates.html` that helps with the creation of JSON, required to create Services.
2. To use it, run it with any browser and select the type of rate, complete the fields and copy the generated JSON.
3. Paste it in the "rates" field while creating a service.

---
#### Consult and Modify queries
You can find the following files:
- `consult.sql`
- `modify.sql`

Those are queries to find the clients accounts and modify balances to start operating, since it's a demo. 
1. First run `consult.sql` and locate the accountNumber you want to modify. Copy it.
2. Then change in `modify.sql` in the 4th line, changing between the apostrophes ( ' ' ) with the account number:
    - It should look similar to this: `WHERE accountNumber = '01011234010000000003'`;