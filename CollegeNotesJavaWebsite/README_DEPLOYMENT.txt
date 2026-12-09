COLLEGE NOTES SHARING WEBSITE — ONLINE DEPLOYMENT

WHAT CHANGED
- The website still uses Java, User/Student inheritance and runtime polymorphism.
- Notes are now saved in Neon PostgreSQL instead of Java RAM.
- The server listens on Render's PORT and 0.0.0.0.
- Dockerfile and render.yaml are included for Render deployment.

YOU NEED
- A GitHub account
- A Render account
- A Neon account

STEP 1 — CREATE THE CLOUD DATABASE
1. Sign in at https://neon.com/ and create a free PostgreSQL project.
2. Choose a region reasonably close to your users (for example, Singapore if available).
3. In the Neon dashboard, open Connect and choose the Java/JDBC connection string.
4. Copy the FULL JDBC URL. It should begin with jdbc:postgresql:// and include sslmode=require, username and password.
5. Keep this URL private. Do not paste it into GitHub, source files, screenshots or public chats.

STEP 2 — UPLOAD THIS PROJECT TO GITHUB
1. Extract the ZIP.
2. Create a NEW empty GitHub repository (for example: college-notes-sharing).
3. Upload the CONTENTS of the CollegeNotesJavaWebsite folder, including Dockerfile, pom.xml, render.yaml, src and public.
4. Make sure Dockerfile is at the repository root, not inside another nested folder.

STEP 3 — DEPLOY ON RENDER
1. Sign in at https://render.com/.
2. Choose New +, then Blueprint.
3. Connect GitHub and select your college-notes-sharing repository.
4. Render reads render.yaml and creates the web service.
5. When asked for JDBC_DATABASE_URL, paste the JDBC URL copied from Neon.
6. Choose the Free plan and deploy.
7. Wait for the build to finish. Open the *.onrender.com URL shown on the Render service page.

STEP 4 — TEST PERSISTENCE
1. Open the public URL and sign in with a demo name and student ID.
2. Upload a test note.
3. Open the same website in another browser/device and confirm the note appears.
4. In Render, manually restart/redeploy the service, then confirm the note is still present.

IMPORTANT LIMITATIONS / SECURITY
- Render free web services sleep after 15 minutes without inbound traffic. First visit after sleep can take about a minute.
- Neon Free currently has usage/storage limits and its database compute can scale to zero while idle. Notes remain stored, but database access may take a moment to wake.
- Free services are intended for hobby/testing projects, not critical production use. Check current provider quotas and terms.
- The current login is a DEMO identity form, not secure authentication. Anyone who can reach the public URL can enter a name/ID and upload notes. Do not upload private, personal, copyrighted or confidential material.
- This project stores note text in PostgreSQL. It does not upload arbitrary files.
- The database connection URL is a secret. Never commit it to GitHub or share it publicly.
