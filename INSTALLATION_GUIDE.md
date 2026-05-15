# 🚀 Complete Setup Guide - CodingAgent Frontend

## Step 1: Install Node.js

Node.js (which includes npm) is required to run the Angular frontend.

### Windows Installation

#### Option A: Download Installer (Recommended)
1. Visit: https://nodejs.org/
2. Download **LTS (Long Term Support)** version (recommended)
3. Run the installer
4. Follow the installation wizard (accept defaults)
5. Restart your computer or PowerShell

#### Option B: Using Chocolatey (if installed)
```powershell
choco install nodejs
```

#### Option C: Using Windows Package Manager
```powershell
winget install OpenJS.NodeJS
```

### Verify Installation

After installing, open a new PowerShell and run:
```powershell
node --version
npm --version
```

You should see version numbers like:
```
v18.17.0
9.6.7
```

---

## Step 2: Navigate to Frontend Folder

```powershell
cd D:\codes\dev_projects\codingagent\frontend
```

---

## Step 3: Install Dependencies

Run npm install to download all required packages:

```powershell
npm install
```

This will:
- Download all dependencies from package.json
- Install Angular, TypeScript, RxJS, Highlight.js, etc.
- Create a `node_modules` folder (will take 1-2 minutes)

**What to expect:** You'll see lots of package downloads and progress messages. This is normal!

---

## Step 4: Start Development Server

```powershell
npm start
```

**What happens:**
- Angular Dev Server starts
- Webpack compiles your code
- Opens http://localhost:4200 automatically
- You'll see: "✔ Compiled successfully" or similar message

---

## Step 5: Open in Browser

The dev server should open automatically, but if not:
1. Open your browser (Chrome, Edge, Firefox, Safari)
2. Go to: **http://localhost:4200**
3. You should see the CodingAgent chat interface!

---

## Step 6: Test the Backend Connection

### Make sure your backend is running:
```powershell
# In a separate PowerShell window at project root (D:\codes\dev_projects\codingagent)
./mvnw spring-boot:run
# or on Windows:
mvnw.cmd spring-boot:run
```

### Test the connection:
1. In the browser (http://localhost:4200), you should see:
   - ✅ A purple/gradient interface
   - ✅ A sidebar with workspace info
   - ✅ An empty chat area ready for messages
   - ✅ Backend status indicator

---

## Complete Setup Commands (Quick Reference)

### Terminal 1: Start Backend
```powershell
cd D:\codes\dev_projects\codingagent
./mvnw spring-boot:run
# Wait until you see: "Started CodingagentApplication"
```

### Terminal 2: Start Frontend
```powershell
cd D:\codes\dev_projects\codingagent\frontend
npm install    # (only first time)
npm start
# Wait until you see: "Compiled successfully"
```

### Then open in browser:
```
http://localhost:4200
```

---

## 📋 Troubleshooting

### "npm: The term 'npm' is not recognized"
- **Solution**: Node.js is not installed or not in PATH
  - Uninstall and reinstall Node.js from https://nodejs.org/
  - Restart PowerShell or computer after installation

### "npm ERR! ERR! code EACCES"
- **Solution**: Permission issue
  - Run PowerShell as Administrator
  - Try: `npm install --global npm@latest`

### "Port 4200 is already in use"
- **Solution**: Kill the existing process
  - `netstat -ano | findstr :4200`
  - `taskkill /PID <PID> /F`
  - Or change port: `npm start -- --port 4201`

### "Cannot find module or compilation errors"
- **Solution**: Clear cache and reinstall
  ```powershell
  rm node_modules -Recurse -Force
  npm cache clean --force
  npm install
  ```

### "Backend not connecting"
- **Check**: Is backend running on http://localhost:8080?
  - Test: `http://localhost:8080/api/agent/health` in browser
  - If not, start backend in separate terminal

### "Blank screen or nothing loads"
- **Check**: Browser console (F12 > Console tab) for errors
- **Try**: Hard refresh (Ctrl+F5)
- **Wait**: Give it 10-15 seconds to compile first time

---

## 🎯 What You'll See

### Frontend (http://localhost:4200)
```
┌─────────────────────────────────────────┐
│  [≡] CodingAgent Chat                   │
├──────────────────┬──────────────────────┤
│  SIDEBAR         │   CHAT AREA          │
│  ✓ Status        │                      │
│  ✓ Model         │   Ready for input!   │
│  ✓ Workspace     │                      │
│  [Actions]       │ [Input area]         │
│                  │ [Send button]        │
└──────────────────┴──────────────────────┘
```

### Test by typing:
"List the files in my workspace"

You should see:
1. Message appears in chat
2. Loading indicator spins
3. Agent response appears
4. Chat history updates in sidebar

---

## 💡 Useful Commands

```powershell
# Start dev server with different port
npm start -- --port 4201

# Build for production
npm run build
# Output: dist/codingagent-frontend/

# Run tests
npm test

# Check for dependency vulnerabilities
npm audit

# Update dependencies
npm update
```

## 🔗 Important URLs

- **Frontend**: http://localhost:4200
- **Backend API**: http://localhost:8080/api
- **Backend Health**: http://localhost:8080/api/agent/health
- **Angular DevTools**: https://chrome.google.com/webstore (extension)

---

## ✅ Success Checklist

- [ ] Node.js installed (check: `node -v`)
- [ ] npm installed (check: `npm -v`)
- [ ] Frontend folder exists: `D:\codes\dev_projects\codingagent\frontend`
- [ ] Dependencies installed: `npm install` completed
- [ ] Backend running on port 8080
- [ ] Frontend running on port 4200
- [ ] Can see chat interface in browser
- [ ] Can send a test message to agent
- [ ] Backend responds with data

---

## 🎉 You're All Set!

Once you see the chat interface and can send messages:
1. **Backend** is working ✅
2. **Frontend** is working ✅
3. **Integration** is working ✅

Enjoy using CodingAgent! 🚀
