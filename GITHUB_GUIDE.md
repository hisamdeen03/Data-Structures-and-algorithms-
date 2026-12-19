# Publish the project to GitHub

You said you will create the repository yourself. When you are ready:

1. Create an empty **public or private** GitHub repository according to your course's access requirements. Do not initialize it with a README, because this folder already has one.
2. From PowerShell in this project folder, after reviewing the files and replacing the name/ID placeholders, run:

   ```powershell
   git init
   git add README.md .gitignore network.csv src
   git commit -m "Add network and dispatch prototype"
   git add ASSIGNMENT_REPORT.md VIDEO_NARRATION.md GITHUB_GUIDE.md presentation.html
   git commit -m "Document ADTs, routing traces and presentation"
   git add results
   git commit -m "Record executed tests and benchmark results"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
   git push -u origin main
   ```

3. Replace the URL with the one GitHub shows for your own repository. Copy its web URL into the Part 3 placeholder of the report and submit that link with the assignment.
4. Make subsequent, truthful commits as you improve code and documents. These commands create commits at publication time; they do not prove work took place across earlier dates. Do not backdate commits. If your lecturer expects a development-period history, discuss your actual timeline honestly.
5. Upload your own narrated screen recording to the course submission location. If the repository is public and the video contains your voice or full student ID, decide separately whether you want it on GitHub.

If Git asks for your name/email, set `git config user.name "Your Name"` and `git config user.email "your-address"` in this repository. GitHub may ask you to sign in through the browser or a credential manager. Do not paste credentials into the project.
