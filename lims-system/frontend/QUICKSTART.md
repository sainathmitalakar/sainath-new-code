# LIMS Frontend - Quick Start Guide

## Get Started in 3 Steps

### Step 1: Install Dependencies
```bash
cd /tmp/workspaces/2089199e-fe2f-4c02-a617-1e94ba303ea0/code/lims-system/frontend
npm install
```

### Step 2: Start the Development Server
```bash
npm start
```

The application will automatically open at `http://localhost:3000`

### Step 3: Login

Use any of these test credentials:

**Admin Account:**
- Username: `admin`
- Password: `admin123`
- Access: Full system access

**Lab Tech Account:**
- Username: `labtech`
- Password: `labtech123`
- Access: Can approve reports

**Receptionist Account:**
- Username: `reception`
- Password: `reception123`
- Access: Basic operations

## What's Included?

### Pages
- **Login** - JWT authentication
- **Dashboard** - System overview and statistics
- **Patients** - Full CRUD operations
- **Samples** - Sample management with status tracking
- **Tests** - Test management and results
- **Reports** - Report generation and approval
- **Users** - User management (Admin only)

### Features
- Role-based access control
- JWT token management
- Responsive design (mobile-friendly)
- Form validation
- Error handling
- Loading states
- Professional UI

## Requirements

- **Backend API** must be running on `http://localhost:8000`
- **Node.js** version 14 or higher
- **Modern browser** (Chrome, Firefox, Safari, Edge)

## Troubleshooting

**Cannot connect to backend?**
```bash
# Check if backend is running
curl http://localhost:8000/api/
```

**Port 3000 already in use?**
```bash
# Use a different port
PORT=3001 npm start
```

**Login not working?**
- Make sure backend is running and database is initialized
- Check browser console for errors
- Verify credentials are correct

## Next Steps

1. Explore the different pages
2. Try creating patients, samples, and tests
3. Generate and approve reports
4. Test different user roles
5. Check the full README.md for detailed documentation

## File Structure
```
frontend/
├── src/
│   ├── components/    # Reusable UI components
│   ├── pages/         # Page components
│   ├── services/      # API and authentication
│   └── utils/         # Helper functions
├── public/            # Static files
└── package.json       # Dependencies
```

## Key Technologies
- React 18 with Hooks
- React Router 6 for navigation
- Axios for API calls
- JWT authentication
- Vanilla CSS (no UI library needed)

## Production Build
```bash
npm run build
```

Creates an optimized production build in the `build/` folder.

---

For detailed documentation, see [README.md](./README.md)
