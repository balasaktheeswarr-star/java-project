@echo off
REM Run this ONCE to push SPICAS to GitHub
REM Replace YOUR_TOKEN_HERE with your GitHub Personal Access Token

set TOKEN=YOUR_TOKEN_HERE
set REPO=balasaktheeswarr-star/java-project

git remote set-url origin https://balasaktheeswarr-star:%TOKEN%@github.com/%REPO%.git
git push -f origin main

echo.
echo Done! Check: https://github.com/%REPO%
pause
