How to setup PostgreSQL Database for Backend

1. Install PostgreSQL with Postgis Extension and remember the username and password you chose
2. Enter in psql with your postgre user via terminal - default user is postgres

< psql -U <yourusernamehere> -h localhost -p 5432> --> this will prompt your postgre user password, enter it

3. When you are succesfully logged in, check what databases are available to you already by using the command < \l >
4. If no <match-me> exists, proceed to create it by writing <CREATE DATABASE "match-me";> it will return <CREATE DATABASE> if successful
5. Now that you have created the database, connect to it by writing <\c match-me>, this will connect you to the database directly enabling data manipulation
6. Once inside match-me database, write <CREATE EXTENSION postgis;> and if successful, this will return <CREATE EXTENSION>

That is it, your database is now prepared for backend.

Before running backend make sure your database server is running by either using linux command <sudo start postgresql service> or <sudo systemctl start postgresql>.
Once that is done you can start backend in skip users mode with <mvn spring-boot:run -Dspring-boot.run.profiles=dev -Dspring-boot.run.arguments="--mockUsers.skip=true">,
this will allow you to create the necessary entities via Postman and after the database is prepared - run <mvn spring-boot:run -Dspring-boot.run.profiles=dev> and it will
generate users until it has 100 in the repository.

If you need to wipe the database clean, first ensure backend is not running, and if you are already connected to match-me database, write <\c postgres> to connect to your user outside
of the database and proceed with the following instructions. If you were not connected, then log into your postgre user manually.
After entering as postgres user, instead of <CREATE DATABASE>, write <DROP DATABASE "match-me";> -- this will return <DROP DATABASE>
which means it has been successfully deleted.
After this proceed as normal with <CREATE DATABASE "match-me";> and inside it <CREATE EXTENSION postgis;> and prepare it again.
