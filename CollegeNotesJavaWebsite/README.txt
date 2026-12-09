COLLEGE NOTES SHARING PLATFORM — ONLINE-READY JAVA VERSION

For online deployment, follow README_DEPLOYMENT.txt.

This version uses:
- Java HTTP server for the website and API
- User and Student classes to demonstrate inheritance
- Overridden getRole() to demonstrate runtime polymorphism
- NoteRepository backed by PostgreSQL so notes persist after server restarts
- Maven and Docker for deployment to Render

LOCAL RUNNING NOTE
This online-ready version requires a PostgreSQL database and the JDBC_DATABASE_URL environment variable.
It is not the old RAM-only local demo. Follow README_DEPLOYMENT.txt to create the free Neon database and deploy.

SECURITY NOTE
The student login is still a demonstration only. It does not verify passwords or protect accounts. Do not use it for private or sensitive notes until proper authentication and authorization are added.
